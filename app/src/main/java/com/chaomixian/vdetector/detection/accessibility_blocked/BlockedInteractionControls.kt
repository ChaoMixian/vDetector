package com.chaomixian.vdetector.detection.accessibility_blocked

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * 阻止无障碍的交互控件组件
 * 与普通版本相同，但添加了semantics修饰符使UI对无障碍服务不可见
 * 注意：只通过AccessibilityDelegate拦截API调用，不拦截触摸事件
 * 因为触摸事件无法准确区分来源（用户还是自动化）
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun BlockedInteractionControls(
    viewModel: AccessibilityBlockedViewModel,
    modifier: Modifier = Modifier
) {
    var textFieldValue by remember { mutableStateOf("") }
    var switch1Checked by remember { mutableStateOf(false) }
    var switch2Checked by remember { mutableStateOf(false) }
    var checkbox1Checked by remember { mutableStateOf(false) }
    var checkbox2Checked by remember { mutableStateOf(false) }
    var selectedRadioOption by remember { mutableStateOf("选项1") }
    var sliderValue by remember { mutableStateOf(0.5f) }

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
                .verticalScroll(rememberScrollState())
                .semantics { hideFromAccessibility() }
        ) {
            Text(
                text = "交互控件",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 按钮组
            Text(
                text = "按钮",
                style = MaterialTheme.typography.labelMedium
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { viewModel.onButtonClick("按钮1") },
                    modifier = Modifier.semantics { hideFromAccessibility() }
                ) {
                    Text("按钮1")
                }
                Button(
                    onClick = { viewModel.onButtonClick("按钮2") },
                    modifier = Modifier.semantics { hideFromAccessibility() }
                ) {
                    Text("按钮2")
                }
                Button(
                    onClick = { viewModel.onButtonClick("按钮3") },
                    modifier = Modifier.semantics { hideFromAccessibility() }
                ) {
                    Text("按钮3")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 输入框
            Text(
                text = "输入框",
                style = MaterialTheme.typography.labelMedium
            )
            OutlinedTextField(
                value = textFieldValue,
                onValueChange = {
                    textFieldValue = it
                    viewModel.onTextChanged(it, "输入框1")
                },
                label = { Text("请输入文本") },
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { hideFromAccessibility() },
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 开关组
            Text(
                text = "开关",
                style = MaterialTheme.typography.labelMedium
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.semantics { hideFromAccessibility() }
            ) {
                Switch(
                    checked = switch1Checked,
                    onCheckedChange = {
                        switch1Checked = it
                        viewModel.onSwitchChanged(it, "开关1")
                    }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("开关1")
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.semantics { hideFromAccessibility() }
            ) {
                Switch(
                    checked = switch2Checked,
                    onCheckedChange = {
                        switch2Checked = it
                        viewModel.onSwitchChanged(it, "开关2")
                    }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("开关2")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 复选框组
            Text(
                text = "复选框",
                style = MaterialTheme.typography.labelMedium
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.semantics { hideFromAccessibility() }
            ) {
                Checkbox(
                    checked = checkbox1Checked,
                    onCheckedChange = {
                        checkbox1Checked = it
                        viewModel.onCheckboxChanged(it, "复选框1")
                    }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("复选框1")
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.semantics { hideFromAccessibility() }
            ) {
                Checkbox(
                    checked = checkbox2Checked,
                    onCheckedChange = {
                        checkbox2Checked = it
                        viewModel.onCheckboxChanged(it, "复选框2")
                    }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("复选框2")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 单选框组
            Text(
                text = "单选框",
                style = MaterialTheme.typography.labelMedium
            )
            Column(modifier = Modifier.semantics { hideFromAccessibility() }) {
                val radioOptions = listOf("选项1", "选项2", "选项3")
                radioOptions.forEach { option ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedRadioOption == option,
                            onClick = {
                                selectedRadioOption = option
                                viewModel.onRadioButtonChanged(option)
                            }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(option)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 滑块
            Text(
                text = "滑块: ${sliderValue.toInt()}",
                style = MaterialTheme.typography.labelMedium
            )
            Slider(
                value = sliderValue,
                onValueChange = {
                    sliderValue = it
                    viewModel.onSliderChanged(it, "滑块1")
                },
                valueRange = 0f..100f,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { hideFromAccessibility() }
            )
        }
    }
}
