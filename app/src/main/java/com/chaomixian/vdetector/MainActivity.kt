package com.chaomixian.vdetector

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.chaomixian.vdetector.components.DetectionCard
import com.chaomixian.vdetector.detection.accessibility_blocked.AccessibilityBlockedActivity
import com.chaomixian.vdetector.detection.device_id.DeviceIdDetectionActivity
import com.chaomixian.vdetector.detection.normal.NormalDetectionActivity
import com.chaomixian.vdetector.model.DetectionMethod
import com.chaomixian.vdetector.ui.theme.VDetectorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VDetectorTheme {
                MainScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val context = LocalContext.current

    val detectionMethods = listOf(
        DetectionMethod(
            id = "normal",
            title = "普通检测",
            description = "无防护的普通页面，包含各种UI组件，记录所有交互日志。用于测试基础交互检测。",
            targetActivity = NormalDetectionActivity::class.java
        ),
        DetectionMethod(
            id = "accessibility_blocked",
            title = "阻止无障碍",
            description = "通过Compose semantics设置UI对无障碍服务不可见，同时检测无障碍服务是否运行。",
            targetActivity = AccessibilityBlockedActivity::class.java
        ),
        DetectionMethod(
            id = "device_id",
            title = "设备ID检测",
            description = "检测触摸事件的 source 与 deviceId，识别虚拟输入设备或非物理驱动注入的点击。",
            targetActivity = DeviceIdDetectionActivity::class.java
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("vDetector") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            DetectionMethodsList(
                detectionMethods = detectionMethods,
                onMethodClick = { detectionMethod ->
                    // 启动对应的检测Activity
                    val intent = Intent(context, detectionMethod.targetActivity)
                    context.startActivity(intent)
                }
            )
        }
    }
}

@Composable
fun DetectionMethodsList(
    detectionMethods: List<DetectionMethod>,
    onMethodClick: (DetectionMethod) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "选择检测方式",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "点击下方卡片开始不同的检测方式",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        items(detectionMethods) { method ->
            DetectionCard(
                detectionMethod = method,
                onClick = { onMethodClick(method) }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
