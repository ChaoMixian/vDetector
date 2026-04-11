package com.chaomixian.vdetector.detection.accessibility_blocked

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.invisibleToUser
import androidx.compose.ui.semantics.semantics
import com.chaomixian.vdetector.model.RiskLevel

/**
 * 阻止无障碍的日志显示组件
 * 同样添加semantics修饰符使日志对无障碍服务不可见
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun BlockedLogDisplay(
    viewModel: AccessibilityBlockedViewModel,
    modifier: Modifier = Modifier
) {
    val logs by viewModel.logs.collectAsState()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .semantics { hideFromAccessibility() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .semantics { hideFromAccessibility() }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "交互日志",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${logs.size}条",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Spacer(modifier = Modifier.size(8.dp))
                IconButton(
                    onClick = { viewModel.clearLogs() },
                    modifier = Modifier
                        .size(24.dp)
                        .semantics { hideFromAccessibility() }
                ) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = "清空日志",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (logs.isEmpty()) {
                Text(
                    text = "暂无日志记录",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 110.dp) // 限制最大高度
                        .semantics { hideFromAccessibility() },
                    reverseLayout = true
                ) {
                    items(logs) { event ->
                        BlockedLogItem(event = event)
                    }
                }
            }
        }
    }
}

@Composable
private fun BlockedLogItem(event: com.chaomixian.vdetector.model.InteractionEvent) {
    val riskColor = when (event.riskLevel) {
        RiskLevel.SAFE -> Color(0xFF4CAF50)
        RiskLevel.SUSPICIOUS -> Color(0xFFFFC107)
        RiskLevel.DANGER -> Color(0xFFF44336)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .semantics { hideFromAccessibility() },
        colors = CardDefaults.cardColors(
            containerColor = when (event.riskLevel) {
                RiskLevel.SAFE -> MaterialTheme.colorScheme.surface
                RiskLevel.SUSPICIOUS -> Color(0xFFFFF9C4)
                RiskLevel.DANGER -> Color(0xFFFFCDD2)
            }
        )
    ) {
        Column(
            modifier = Modifier
                .padding(8.dp)
                .semantics { hideFromAccessibility() }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = event.getDisplayText(),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = event.riskLevel.displayName,
                    style = MaterialTheme.typography.labelSmall,
                    color = riskColor
                )
            }
            Text(
                text = "类型: ${event.eventType} | 组件: ${event.componentType}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        }
    }
}
