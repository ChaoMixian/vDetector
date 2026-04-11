package com.chaomixian.vdetector.detection.accessibility_blocked

import android.view.accessibility.AccessibilityManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.chaomixian.vdetector.components.SetupAccessibilityInterception
import com.chaomixian.vdetector.model.RiskLevel

/**
 * 阻止无障碍检测Screen
 * 组合交互控件、日志显示和Accessibility检测提示
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccessibilityBlockedScreen(
    viewModel: AccessibilityBlockedViewModel = viewModel()
) {
    val context = LocalContext.current
    val riskLevel by viewModel.currentRiskLevel.collectAsState()
    var isAccessibilityEnabled by remember { mutableStateOf(false) }

    // 检测无障碍服务是否运行
    LaunchedEffect(Unit) {
        val accessibilityManager = context.getSystemService(AccessibilityManager::class.java)
        isAccessibilityEnabled = accessibilityManager?.isEnabled ?: false

        // 将无障碍服务检测结果添加到日志
        if (isAccessibilityEnabled) {
            viewModel.addSystemEvent(
                "检测到无障碍服务运行",
                RiskLevel.SUSPICIOUS
            )
        } else {
            viewModel.addSystemEvent(
                "未检测到无障碍服务运行",
                RiskLevel.SAFE
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("阻止无障碍")
                        Spacer(modifier = Modifier.size(8.dp))
                        RiskIndicator(riskLevel = riskLevel)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        SetupAccessibilityInterception(
            onAccessibilityClickAttempt = { viewModel.onAccessibilityClickAttempt() }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
            ) {
                Text(
                    text = "此页面的UI组件已设置为对无障碍服务隐藏。只有明确调用无障碍API时才标记为危险。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )

                Spacer(modifier = Modifier.height(16.dp))

                BlockedInteractionControls(
                    viewModel = viewModel,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.height(16.dp))

                BlockedLogDisplay(
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
private fun RiskIndicator(riskLevel: RiskLevel) {
    val color = when (riskLevel) {
        RiskLevel.SAFE -> Color(0xFF4CAF50)      // 绿色
        RiskLevel.SUSPICIOUS -> Color(0xFFFFC107) // 黄色
        RiskLevel.DANGER -> Color(0xFFF44336)     // 红色
    }

    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = riskLevel.displayName,
            style = MaterialTheme.typography.titleSmall,
            color = color
        )
        Spacer(modifier = Modifier.size(4.dp))
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(color, CircleShape)
        )
    }
}
