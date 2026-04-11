package com.chaomixian.vdetector.detection.accessibility_blocked

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import com.chaomixian.vdetector.ui.theme.VDetectorTheme

/**
 * 阻止无障碍检测Activity
 * 通过Compose semantics设置UI对无障碍服务不可见
 */
class AccessibilityBlockedActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            VDetectorTheme {
                AccessibilityBlockedScreen()
            }
        }
    }
}
