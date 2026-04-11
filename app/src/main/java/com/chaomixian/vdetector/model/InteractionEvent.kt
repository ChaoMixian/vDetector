package com.chaomixian.vdetector.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 风险级别枚举
 */
enum class RiskLevel(val displayName: String, val colorHex: Long) {
    SAFE("安全", 0xFF4CAF50L),      // 绿色
    SUSPICIOUS("可疑", 0xFFFFC107L), // 黄色
    DANGER("危险", 0xFFF44336L)      // 红色
}

/**
 * 交互事件数据类
 * @param id 事件唯一标识
 * @param timestamp 事件时间戳
 * @param eventType 事件类型（点击、文本改变、开关切换等）
 * @param componentType 组件类型（按钮、输入框、开关等）
 * @param description 事件描述
 * @param details 事件详细信息
 * @param riskLevel 风险级别
 */
data class InteractionEvent(
    val id: String = generateId(),
    val timestamp: Long = System.currentTimeMillis(),
    val eventType: String,
    val componentType: String,
    val description: String,
    val details: String = "",
    val riskLevel: RiskLevel = RiskLevel.SAFE
) {
    companion object {
        private var counter = 0L

        fun generateId(): String {
            return "event_${System.currentTimeMillis()}_${counter++}"
        }
    }

    /**
     * 格式化时间戳为可读字符串
     */
    fun getFormattedTime(): String {
        val formatter = SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault())
        return formatter.format(Date(timestamp))
    }

    /**
     * 获取事件的完整显示文本
     */
    fun getDisplayText(): String {
        val formattedTime = getFormattedTime()
        return if (details.isNotEmpty()) {
            "$formattedTime - $description: $details"
        } else {
            "$formattedTime - $description"
        }
    }
}
