package com.chaomixian.vdetector.detection.accessibility_blocked

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chaomixian.vdetector.model.InteractionEvent
import com.chaomixian.vdetector.model.RiskLevel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 阻止无障碍检测ViewModel
 * 管理交互日志状态
 */
class AccessibilityBlockedViewModel : ViewModel() {

    private val _logs = MutableStateFlow<List<InteractionEvent>>(emptyList())
    val logs: StateFlow<List<InteractionEvent>> = _logs.asStateFlow()

    private val _currentRiskLevel = MutableStateFlow<RiskLevel>(RiskLevel.SAFE)
    val currentRiskLevel: StateFlow<RiskLevel> = _currentRiskLevel.asStateFlow()

    // 检测到危险时禁用所有控件
    private val _controlsEnabled = MutableStateFlow(true)
    val controlsEnabled: StateFlow<Boolean> = _controlsEnabled.asStateFlow()

    /**
     * 检测到无障碍服务尝试点击
     * 这意味着点击明确来自无障碍服务
     */
    fun onAccessibilityClickAttempt() {
        addEvent(
            InteractionEvent(
                eventType = "ACCESSIBILITY_CLICK_BLOCKED",
                componentType = "Security",
                description = "拦截无障碍服务点击",
                details = "阻止了来自无障碍服务的点击操作",
                riskLevel = RiskLevel.DANGER  // 红色危险级别
            )
        )
    }

    /**
     * 添加新的交互事件
     */
    fun addEvent(event: InteractionEvent) {
        viewModelScope.launch {
            val currentLogs = _logs.value.toMutableList()
            currentLogs.add(0, event) // 添加到列表开头
            _logs.value = currentLogs
            updateRiskLevel()
        }
    }

    /**
     * 更新风险级别
     * 基于日志中的事件判断当前风险级别
     */
    private fun updateRiskLevel() {
        val hasDanger = _logs.value.any { it.riskLevel == RiskLevel.DANGER }
        val hasSuspicious = _logs.value.any { it.riskLevel == RiskLevel.SUSPICIOUS }

        _currentRiskLevel.value = when {
            hasDanger -> RiskLevel.DANGER
            hasSuspicious -> RiskLevel.SUSPICIOUS
            else -> RiskLevel.SAFE
        }

        // 检测到危险时禁用控件
        _controlsEnabled.value = !hasDanger
    }

    /**
     * 添加系统检测事件
     */
    fun addSystemEvent(description: String, riskLevel: RiskLevel = RiskLevel.SAFE) {
        addEvent(
            InteractionEvent(
                eventType = "SYSTEM",
                componentType = "System",
                description = description,
                details = "",
                riskLevel = riskLevel
            )
        )
    }

    /**
     * 清空所有日志
     */
    fun clearLogs() {
        viewModelScope.launch {
            _logs.value = emptyList()
            _currentRiskLevel.value = RiskLevel.SAFE
            _controlsEnabled.value = true
        }
    }

    /**
     * 记录按钮点击事件
     */
    fun onButtonClick(buttonName: String) {
        addEvent(
            InteractionEvent(
                eventType = "CLICK",
                componentType = "Button",
                description = "点击按钮",
                details = buttonName
            )
        )
    }

    /**
     * 记录文本改变事件
     */
    fun onTextChanged(text: String, fieldName: String) {
        addEvent(
            InteractionEvent(
                eventType = "TEXT_CHANGE",
                componentType = "TextField",
                description = "文本改变",
                details = "$fieldName: $text"
            )
        )
    }

    /**
     * 记录开关切换事件
     */
    fun onSwitchChanged(isChecked: Boolean, switchName: String) {
        addEvent(
            InteractionEvent(
                eventType = "SWITCH",
                componentType = "Switch",
                description = "开关切换",
                details = "$switchName: ${if (isChecked) "开启" else "关闭"}"
            )
        )
    }

    /**
     * 记录复选框事件
     */
    fun onCheckboxChanged(isChecked: Boolean, checkboxName: String) {
        addEvent(
            InteractionEvent(
                eventType = "CHECKBOX",
                componentType = "Checkbox",
                description = "复选框改变",
                details = "$checkboxName: ${if (isChecked) "选中" else "未选中"}"
            )
        )
    }

    /**
     * 记录单选框事件
     */
    fun onRadioButtonChanged(option: String) {
        addEvent(
            InteractionEvent(
                eventType = "RADIO_BUTTON",
                componentType = "RadioButton",
                description = "单选框选择",
                details = option
            )
        )
    }

    /**
     * 记录滑块事件
     */
    fun onSliderChanged(value: Float, sliderName: String) {
        addEvent(
            InteractionEvent(
                eventType = "SLIDER",
                componentType = "Slider",
                description = "滑块拖动",
                details = "$sliderName: ${value.toInt()}"
            )
        )
    }
}
