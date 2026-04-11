package com.chaomixian.vdetector.detection.normal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import com.chaomixian.vdetector.ui.theme.VDetectorTheme

/**
 * 普通检测Activity
 * 无防护的普通页面，记录所有交互日志
 */
class NormalDetectionActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            VDetectorTheme {
                NormalDetectionScreen()
            }
        }
    }
}
