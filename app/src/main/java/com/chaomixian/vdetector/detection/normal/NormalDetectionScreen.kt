package com.chaomixian.vdetector.detection.normal

import androidx.compose.foundation.background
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.layout.Box
import com.chaomixian.vdetector.model.RiskLevel

/**
 * 普通检测Screen
 * 组合交互控件和日志显示
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NormalDetectionScreen(
    viewModel: NormalDetectionViewModel = viewModel()
) {
    val riskLevel by viewModel.currentRiskLevel.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("普通检测")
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text(
                text = "此页面包含各种UI组件，所有交互都会被记录到日志中。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            NormalInteractionControls(
                viewModel = viewModel,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            NormalLogDisplay(
                viewModel = viewModel
            )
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
