package com.xiaoliuren.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaoliuren.app.ai.GlmSettings
import com.xiaoliuren.app.ui.theme.JadeGood
import com.xiaoliuren.app.ui.theme.MutedInk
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
    var showKey by remember { mutableStateOf(false) }

    val draft = GlmSettings(apiKey = apiKey.trim(), baseUrl = baseUrl.trim(), model = model.trim())

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "智谱 GLM 接口设置",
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
                    text = "填入你的智谱 GLM API Key 后，对话时 AI 会自动调用本地日历与小六壬计算器排盘，杜绝日期与排盘幻觉。",
                    fontSize = 12.sp,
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
                    label = { Text("模型名称（可自定义）") },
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
                        Text("恢复默认端点")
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
