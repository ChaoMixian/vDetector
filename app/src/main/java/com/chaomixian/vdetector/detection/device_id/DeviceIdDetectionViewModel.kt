package com.chaomixian.vdetector.detection.device_id

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chaomixian.vdetector.model.InteractionEvent
import com.chaomixian.vdetector.model.RiskLevel
import com.chaomixian.vdetector.utils.RegisteredInputDevice
import com.chaomixian.vdetector.utils.TouchEventSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DeviceIdUiState(
    val registeredDevices: List<RegisteredInputDevice> = emptyList(),
    val latestEvent: TouchEventSnapshot? = null,
    val recentEvents: List<TouchEventSnapshot> = emptyList()
)

/**
 * 设备ID检测ViewModel
 * 管理触控事件元数据和检测日志。
 */
class DeviceIdDetectionViewModel : ViewModel() {

    private val _logs = MutableStateFlow<List<InteractionEvent>>(emptyList())
    val logs: StateFlow<List<InteractionEvent>> = _logs.asStateFlow()

    private val _currentRiskLevel = MutableStateFlow(RiskLevel.SAFE)
    val currentRiskLevel: StateFlow<RiskLevel> = _currentRiskLevel.asStateFlow()

    private val _uiState = MutableStateFlow(DeviceIdUiState())
    val uiState: StateFlow<DeviceIdUiState> = _uiState.asStateFlow()

    fun updateRegisteredDevices(devices: List<RegisteredInputDevice>) {
        _uiState.value = _uiState.value.copy(registeredDevices = devices)
    }

    fun onTouchEventCaptured(snapshot: TouchEventSnapshot) {
        _uiState.value = _uiState.value.copy(
            latestEvent = snapshot,
            recentEvents = listOf(snapshot) + _uiState.value.recentEvents.take(5)
        )

        val description = when (snapshot.riskLevel) {
            RiskLevel.SAFE -> "检测到物理触控事件"
            RiskLevel.SUSPICIOUS -> "检测到可疑触控事件"
            RiskLevel.DANGER -> "检测到虚拟/注入触控事件"
        }

        addEvent(
            InteractionEvent(
                eventType = snapshot.actionLabel,
                componentType = "TouchEvent",
                description = description,
                details = buildString {
                    append("source=${snapshot.sourceSummary}")
                    append(", deviceId=${snapshot.deviceId}")
                    append(", virtual=${snapshot.isVirtual}")
                    append(", physicalMatch=${snapshot.matchesKnownPhysicalDevice}")
                },
                riskLevel = snapshot.riskLevel
            )
        )
    }

    fun clearLogs() {
        viewModelScope.launch {
            _logs.value = emptyList()
            _currentRiskLevel.value = RiskLevel.SAFE
            _uiState.value = _uiState.value.copy(
                latestEvent = null,
                recentEvents = emptyList()
            )
        }
    }

    private fun addEvent(event: InteractionEvent) {
        viewModelScope.launch {
            val currentLogs = _logs.value.toMutableList()
            currentLogs.add(0, event)
            _logs.value = currentLogs
            updateRiskLevel()
        }
    }

    private fun updateRiskLevel() {
        val hasDanger = _logs.value.any { it.riskLevel == RiskLevel.DANGER }
        val hasSuspicious = _logs.value.any { it.riskLevel == RiskLevel.SUSPICIOUS }

        _currentRiskLevel.value = when {
            hasDanger -> RiskLevel.DANGER
            hasSuspicious -> RiskLevel.SUSPICIOUS
            else -> RiskLevel.SAFE
        }
    }
}
