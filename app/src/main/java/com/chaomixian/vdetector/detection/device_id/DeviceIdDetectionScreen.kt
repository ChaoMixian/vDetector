package com.chaomixian.vdetector.detection.device_id

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.chaomixian.vdetector.model.InteractionEvent
import com.chaomixian.vdetector.model.RiskLevel
import com.chaomixian.vdetector.utils.RegisteredInputDevice
import com.chaomixian.vdetector.utils.TouchEventSnapshot
import com.chaomixian.vdetector.utils.inspectTouchEvent
import com.chaomixian.vdetector.utils.listRegisteredInputDevices
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 设备ID检测Screen
 * 捕获触摸事件元数据，检测 source/deviceId 是否暴露注入痕迹。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceIdDetectionScreen(
    viewModel: DeviceIdDetectionViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val logs by viewModel.logs.collectAsState()
    val riskLevel by viewModel.currentRiskLevel.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.updateRegisteredDevices(listRegisteredInputDevices())
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("设备ID检测")
                        Spacer(modifier = Modifier.size(8.dp))
                        DeviceIdRiskIndicator(riskLevel = riskLevel)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Text(
                    text = "在下方测试区点击，页面会读取 MotionEvent 的 source、deviceId 和 isVirtual，并与当前注册的物理输入设备比对。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )

                Spacer(modifier = Modifier.height(16.dp))

                RegisteredDevicesCard(
                    uiState = uiState,
                    onRefresh = {
                        viewModel.updateRegisteredDevices(listRegisteredInputDevices())
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                TouchProbeCard(
                    registeredDevices = uiState.registeredDevices,
                    latestEvent = uiState.latestEvent,
                    onTouchEventCaptured = viewModel::onTouchEventCaptured
                )

                Spacer(modifier = Modifier.height(16.dp))

                RecentDeviceEventsCard(
                    recentEvents = uiState.recentEvents
                )

                Spacer(modifier = Modifier.height(16.dp))

                DeviceIdLogDisplay(
                    logs = logs,
                    onClearLogs = viewModel::clearLogs
                )
            }
        }
    }
}

@Composable
private fun RegisteredDevicesCard(
    uiState: DeviceIdUiState,
    onRefresh: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "已注册输入设备",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (uiState.registeredDevices.isEmpty()) {
                Text(
                    text = "当前未读取到输入设备列表。",
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                uiState.registeredDevices.forEach { device ->
                    DeviceInfoRow(
                        label = "ID ${device.id}${if (device.isVirtual) " | 虚拟" else " | 物理"}",
                        value = "${device.name} | ${device.sourceSummary}"
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = onRefresh) {
                Text("刷新设备列表")
            }
        }
    }
}

@Composable
private fun DeviceInfoRow(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun TouchProbeCard(
    registeredDevices: List<RegisteredInputDevice>,
    latestEvent: TouchEventSnapshot?,
    onTouchEventCaptured: (TouchEventSnapshot) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "触控测试区",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .pointerInteropFilter { event ->
                        if (event.actionMasked == android.view.MotionEvent.ACTION_DOWN ||
                            event.actionMasked == android.view.MotionEvent.ACTION_UP
                        ) {
                            onTouchEventCaptured(inspectTouchEvent(event, registeredDevices))
                        }
                        true
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "点击这里采集原始触控事件",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (latestEvent == null) {
                Text(
                    text = "尚未捕获触控事件。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            } else {
                LatestDeviceBanner(latestEvent = latestEvent)
                Spacer(modifier = Modifier.height(12.dp))
                DeviceInfoRow(label = "最近动作", value = latestEvent.actionLabel)
                DeviceInfoRow(label = "source", value = latestEvent.sourceSummary)
                DeviceInfoRow(label = "deviceId", value = latestEvent.deviceId.toString())
                DeviceInfoRow(label = "设备名", value = latestEvent.deviceName)
                DeviceInfoRow(label = "虚拟设备", value = latestEvent.isVirtual.toString())
                DeviceInfoRow(
                    label = "匹配物理输入设备",
                    value = latestEvent.matchesKnownPhysicalDevice.toString()
                )
            }
        }
    }
}

@Composable
private fun RecentDeviceEventsCard(
    recentEvents: List<TouchEventSnapshot>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "最近点击设备",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (recentEvents.isEmpty()) {
                Text(
                    text = "还没有点击记录。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            } else {
                recentEvents.forEach { event ->
                    RecentDeviceEventRow(event = event)
                }
            }
        }
    }
}

@Composable
private fun LatestDeviceBanner(latestEvent: TouchEventSnapshot) {
    val bannerColor = when (latestEvent.riskLevel) {
        RiskLevel.SAFE -> Color(0xFFE8F5E9)
        RiskLevel.SUSPICIOUS -> Color(0xFFFFF8E1)
        RiskLevel.DANGER -> Color(0xFFFFEBEE)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = bannerColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Text(
                text = "本次点击输入设备",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${latestEvent.deviceName}  |  ID ${latestEvent.deviceId}",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = latestEvent.sourceSummary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun RecentDeviceEventRow(event: TouchEventSnapshot) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = formatEventTime(event.capturedAt),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.weight(0.8f)
        )
        Text(
            text = "ID ${event.deviceId}",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(0.8f)
        )
        Text(
            text = event.deviceName,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1.6f)
        )
        Text(
            text = event.riskLevel.displayName,
            style = MaterialTheme.typography.labelSmall,
            color = when (event.riskLevel) {
                RiskLevel.SAFE -> Color(0xFF4CAF50)
                RiskLevel.SUSPICIOUS -> Color(0xFFFFC107)
                RiskLevel.DANGER -> Color(0xFFF44336)
            },
            modifier = Modifier.weight(0.7f)
        )
    }
}

private fun formatEventTime(timestamp: Long): String {
    val formatter = SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault())
    return formatter.format(Date(timestamp))
}

@Composable
private fun DeviceIdLogDisplay(
    logs: List<InteractionEvent>,
    onClearLogs: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "检测日志",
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
                    onClick = onClearLogs,
                    modifier = Modifier.size(24.dp)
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
                        .heightIn(max = 180.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    reverseLayout = true
                ) {
                    items(logs) { event ->
                        DeviceIdLogItem(event = event)
                    }
                }
            }
        }
    }
}

@Composable
private fun DeviceIdLogItem(event: InteractionEvent) {
    val riskColor = when (event.riskLevel) {
        RiskLevel.SAFE -> Color(0xFF4CAF50)
        RiskLevel.SUSPICIOUS -> Color(0xFFFFC107)
        RiskLevel.DANGER -> Color(0xFFF44336)
    }

    Card(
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
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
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

@Composable
private fun DeviceIdRiskIndicator(riskLevel: RiskLevel) {
    val color = when (riskLevel) {
        RiskLevel.SAFE -> Color(0xFF4CAF50)
        RiskLevel.SUSPICIOUS -> Color(0xFFFFC107)
        RiskLevel.DANGER -> Color(0xFFF44336)
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = riskLevel.displayName,
            style = MaterialTheme.typography.titleSmall,
            color = color
        )
        Spacer(modifier = Modifier.size(4.dp))
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(color = color, shape = androidx.compose.foundation.shape.CircleShape)
        )
    }
}
