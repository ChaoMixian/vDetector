package com.chaomixian.vdetector.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Intent
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast
import kotlin.math.abs

/**
 * 检测无障碍服务
 * 监听系统事件，检测自动化软件特征
 */
class DetectionAccessibilityService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())

    // 快速点击检测相关变量
    private val clickEvents = mutableListOf<Long>()
    private var clickCount = 0
    private val clickTimeWindow = 2000L // 2秒时间窗口
    private val rapidClickThreshold = 5 // 快速点击阈值（2秒内5次点击）

    // 模式检测相关变量
    private val eventSequence = mutableListOf<String>()
    private val maxSequenceSize = 20

    companion object {
        const val ACTION_DETECTION_RESULT = "com.chaomixian.vdetector.DETECTION_RESULT"
        const val EXTRA_RESULT_TYPE = "result_type"
        const val EXTRA_RESULT_MESSAGE = "result_message"
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return

        // 只处理本应用的事件
        if (event.packageName != "com.chaomixian.vdetector") {
            return
        }

        val currentTime = System.currentTimeMillis()

        // 检测点击事件
        when (event.eventType) {
            AccessibilityEvent.TYPE_VIEW_CLICKED -> {
                handleClickDetection(currentTime)
                detectPatterns("CLICK", event)
            }
            AccessibilityEvent.TYPE_VIEW_LONG_CLICKED -> {
                detectPatterns("LONG_CLICK", event)
            }
            AccessibilityEvent.TYPE_VIEW_SCROLLED -> {
                detectPatterns("SCROLL", event)
            }
            AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED -> {
                detectPatterns("TEXT_CHANGE", event)
            }
            AccessibilityEvent.TYPE_VIEW_TEXT_SELECTION_CHANGED -> {
                // 文本选择改变，可能是自动填充
                detectPatterns("TEXT_SELECTION", event)
            }
        }
    }

    /**
     * 检测快速连续点击
     */
    private fun handleClickDetection(timestamp: Long) {
        clickEvents.add(timestamp)
        clickCount++

        // 移除时间窗口外的事件
        clickEvents.removeAll { timestamp - it > clickTimeWindow }

        // 检测是否超过快速点击阈值
        if (clickEvents.size >= rapidClickThreshold) {
            val message = "检测到快速连续点击：${clickEvents.size}次点击在${clickTimeWindow / 1000}秒内（可疑行为）"
            showToast(message, false) // false表示不是危险，只是可疑
            broadcastResult("RAPID_CLICK_SUSPICIOUS", message)

            // 清空计数，避免重复提示
            clickEvents.clear()
        }

        // 定期清理旧事件
        handler.postDelayed({
            clickEvents.removeAll { timestamp - it > clickTimeWindow }
        }, clickTimeWindow)
    }

    /**
     * 检测异常模式
     * 记录事件序列，检测重复模式
     */
    private fun detectPatterns(eventType: String, event: AccessibilityEvent) {
        val className = event.className?.toString() ?: ""
        val lastDotIndex = className.lastIndexOf('.')
        val simpleClassName = if (lastDotIndex >= 0 && lastDotIndex < className.length - 1) {
            className.substring(lastDotIndex + 1)
        } else {
            className
        }
        val eventSignature = "$eventType:$simpleClassName"

        eventSequence.add(eventSignature)

        // 保持序列大小
        if (eventSequence.size > maxSequenceSize) {
            eventSequence.removeAt(0)
        }

        // 检测重复模式
        if (eventSequence.size >= 6) {
            // 检测是否有连续3次相同的操作
            val lastThree = eventSequence.takeLast(3)
            if (lastThree[0] == lastThree[1] && lastThree[1] == lastThree[2]) {
                val message = "检测到重复操作模式：${lastThree[0]} 重复3次（可疑行为）"
                showToast(message, false) // false表示不是危险，只是可疑
                broadcastResult("REPEAT_PATTERN_SUSPICIOUS", message)
                eventSequence.clear()
            }

            // 检测快速切换模式（例如：文本改变后立即点击）
            val lastSix = eventSequence.takeLast(6)
            if (lastSix.size == 6) {
                val pattern1 = lastSix[0] + "," + lastSix[1] + "," + lastSix[2]
                val pattern2 = lastSix[3] + "," + lastSix[4] + "," + lastSix[5]
                if (pattern1 == pattern2) {
                    val message = "检测到重复操作序列：$pattern1（可疑行为）"
                    showToast(message, false) // false表示不是危险，只是可疑
                    broadcastResult("SEQUENCE_PATTERN_SUSPICIOUS", message)
                    broadcastResult("SEQUENCE_PATTERN", message)
                    eventSequence.clear()
                }
            }
        }
    }

    /**
     * 显示Toast提示
     */
    private fun showToast(message: String, isWarning: Boolean) {
        handler.post {
            Toast.makeText(
                this@DetectionAccessibilityService,
                if (isWarning) "⚠️ $message" else message,
                Toast.LENGTH_LONG
            ).show()
        }
    }

    /**
     * 广播检测结果
     */
    private fun broadcastResult(type: String, message: String) {
        val intent = Intent(ACTION_DETECTION_RESULT).apply {
            putExtra(EXTRA_RESULT_TYPE, type)
            putExtra(EXTRA_RESULT_MESSAGE, message)
        }
        sendBroadcast(intent)
    }

    override fun onInterrupt() {
        // 服务被中断时的处理
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
        clickEvents.clear()
        eventSequence.clear()
    }

    /**
     * 执行手势（用于测试）
     */
    fun performGesture(path: Path, startTime: Long, duration: Long) {
        val gestureBuilder = GestureDescription.Builder()
        val stroke = GestureDescription.StrokeDescription(path, startTime, duration)
        gestureBuilder.addStroke(stroke)

        val result = dispatchGesture(gestureBuilder.build(), null, null)
        if (!result) {
            showToast("手势执行失败", false)
        }
    }
}
