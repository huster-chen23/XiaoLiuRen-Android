package com.xiaoliuren.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaoliuren.app.ai.GlmSettings
import com.xiaoliuren.app.core.LateZiRule
import com.xiaoliuren.app.ui.theme.InkText
import com.xiaoliuren.app.ui.theme.JadeGood
import com.xiaoliuren.app.ui.theme.MutedInk
import com.xiaoliuren.app.ui.theme.PaperBackground
import com.xiaoliuren.app.ui.theme.SubtleBorder
import com.xiaoliuren.app.ui.theme.VermilionPrimary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsDialog(
    currentSettings: GlmSettings,
    isTesting: Boolean,
    testStatus: String?,
    onTestConnection: (GlmSettings) -> Unit,
    onSave: (GlmSettings) -> Unit,
    onDismiss: () -> Unit
) {
    var apiKey by remember(currentSettings) { mutableStateOf(currentSettings.apiKey) }
    var model by remember(currentSettings) { mutableStateOf(currentSettings.model) }
    var baseUrl by remember(currentSettings) { mutableStateOf(currentSettings.baseUrl) }
    var lateZiRule by remember(currentSettings) { mutableStateOf(currentSettings.lateZiRule) }
    var showKey by remember { mutableStateOf(false) }

    val draft = GlmSettings(
        apiKey = apiKey.trim(),
        baseUrl = baseUrl.trim(),
        model = model.trim(),
        lateZiRule = lateZiRule
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "排盘规则与智谱 GLM 设置",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "一、晚子时（23:00–23:59）换日规则",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = VermilionPrimary
                )
                LateZiRule.entries.forEach { rule ->
                    val selected = lateZiRule == rule
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) PaperBackground else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (selected) 1.2.dp else 1.dp,
                            color = if (selected) VermilionPrimary else SubtleBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { lateZiRule = rule }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = { lateZiRule = rule }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = rule.title,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = InkText
                                )
                                Text(
                                    text = rule.description,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp,
                                    color = MutedInk
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = SubtleBorder)

                Text(
                    text = "二、智谱 GLM 接口（可选，仅「AI问事」用）",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = VermilionPrimary
                )
                Text(
                    text = "首页「今日排盘」与「玉匣杂占」纯本地离线秒开，无需 API Key；填入智谱 Key 后可在「AI问事」结合你的具体事情做场景解读。",
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    color = MutedInk
                )

                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    label = { Text("智谱 GLM API Key") },
                    placeholder = { Text("例如：xxxx.xxxxxxxx") },
                    singleLine = true,
                    visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showKey = !showKey }) {
                            Icon(
                                imageVector = if (showKey) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = "显示或隐藏 Key"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Text(text = "常用模型快捷选择：", fontSize = 12.sp, color = MutedInk)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    GlmSettings.MODEL_PRESETS.forEach { preset ->
                        FilterChip(
                            selected = model.trim() == preset,
                            onClick = { model = preset },
                            label = { Text(preset, fontSize = 12.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = model,
                    onValueChange = { model = it },
                    label = { Text("模型名称（默认 glm-5.3-flash）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = baseUrl,
                    onValueChange = { baseUrl = it },
                    label = { Text("API Endpoint URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { onTestConnection(draft) },
                        enabled = !isTesting && apiKey.isNotBlank()
                    ) {
                        Text(if (isTesting) "测试中..." else "测试连接")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    TextButton(
                        onClick = {
                            baseUrl = GlmSettings.DEFAULT_BASE_URL
                            model = GlmSettings.DEFAULT_MODEL
                        }
                    ) {
                        Text("恢复默认")
                    }
                }

                if (!testStatus.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = testStatus,
                        fontSize = 12.sp,
                        color = if (testStatus.startsWith("连接成功")) JadeGood else VermilionPrimary
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(draft) }) {
                Text("保存")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}
