package com.chaomixian.vdetector.utils

import android.view.InputDevice
import android.view.MotionEvent
import com.chaomixian.vdetector.model.RiskLevel

data class RegisteredInputDevice(
    val id: Int,
    val name: String,
    val isVirtual: Boolean,
    val sourceSummary: String
)

data class TouchEventSnapshot(
    val capturedAt: Long,
    val actionLabel: String,
    val deviceId: Int,
    val deviceName: String,
    val sourceValue: Int,
    val sourceSummary: String,
    val isVirtual: Boolean,
    val matchesKnownPhysicalDevice: Boolean,
    val riskLevel: RiskLevel
)

fun listRegisteredInputDevices(): List<RegisteredInputDevice> {
    return InputDevice.getDeviceIds()
        .toList()
        .mapNotNull { deviceId ->
            InputDevice.getDevice(deviceId)?.let { device ->
                RegisteredInputDevice(
                    id = device.id,
                    name = device.name,
                    isVirtual = device.isVirtual,
                    sourceSummary = describeSource(device.sources)
                )
            }
        }
        .sortedBy { it.id }
}

fun inspectTouchEvent(
    event: MotionEvent,
    registeredDevices: List<RegisteredInputDevice>
): TouchEventSnapshot {
    val device = event.device
    val deviceId = event.deviceId
    val isVirtual = device?.isVirtual ?: (deviceId < 0)
    val physicalDeviceIds = registeredDevices.filterNot { it.isVirtual }.map { it.id }.toSet()
    val matchesKnownPhysicalDevice = deviceId in physicalDeviceIds
    val isTouchscreenSource = event.isFromSource(InputDevice.SOURCE_TOUCHSCREEN)

    val riskLevel = when {
        deviceId < 0 || isVirtual -> RiskLevel.DANGER
        !isTouchscreenSource || !matchesKnownPhysicalDevice -> RiskLevel.SUSPICIOUS
        else -> RiskLevel.SAFE
    }

    return TouchEventSnapshot(
        capturedAt = System.currentTimeMillis(),
        actionLabel = describeAction(event.actionMasked),
        deviceId = deviceId,
        deviceName = device?.name ?: "未知设备",
        sourceValue = event.source,
        sourceSummary = describeSource(event.source),
        isVirtual = isVirtual,
        matchesKnownPhysicalDevice = matchesKnownPhysicalDevice,
        riskLevel = riskLevel
    )
}

private fun describeAction(action: Int): String {
    return when (action) {
        MotionEvent.ACTION_DOWN -> "ACTION_DOWN"
        MotionEvent.ACTION_UP -> "ACTION_UP"
        MotionEvent.ACTION_MOVE -> "ACTION_MOVE"
        MotionEvent.ACTION_CANCEL -> "ACTION_CANCEL"
        MotionEvent.ACTION_POINTER_DOWN -> "ACTION_POINTER_DOWN"
        MotionEvent.ACTION_POINTER_UP -> "ACTION_POINTER_UP"
        else -> "ACTION_$action"
    }
}

private fun describeSource(source: Int): String {
    val labels = buildList {
        if (source and InputDevice.SOURCE_TOUCHSCREEN == InputDevice.SOURCE_TOUCHSCREEN) {
            add("TOUCHSCREEN")
        }
        if (source and InputDevice.SOURCE_MOUSE == InputDevice.SOURCE_MOUSE) {
            add("MOUSE")
        }
        if (source and InputDevice.SOURCE_STYLUS == InputDevice.SOURCE_STYLUS) {
            add("STYLUS")
        }
        if (source and InputDevice.SOURCE_TOUCHPAD == InputDevice.SOURCE_TOUCHPAD) {
            add("TOUCHPAD")
        }
    }

    val sourceHex = "0x${source.toUInt().toString(16)}"
    return if (labels.isEmpty()) sourceHex else "${labels.joinToString("+")} ($sourceHex)"
}
