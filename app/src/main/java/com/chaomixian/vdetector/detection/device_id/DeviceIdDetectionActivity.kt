package com.chaomixian.vdetector.detection.device_id

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.chaomixian.vdetector.ui.theme.VDetectorTheme

/**
 * 设备ID检测Activity
 * 捕获触控事件的 source/deviceId 并记录注入痕迹。
 */
class DeviceIdDetectionActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            VDetectorTheme {
                DeviceIdDetectionScreen()
            }
        }
    }
}
