package com.xiaoliuren.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaoliuren.app.ui.theme.CrimsonBg
import com.xiaoliuren.app.ui.theme.InkText
import com.xiaoliuren.app.ui.theme.IvorySurface
import com.xiaoliuren.app.ui.theme.JadeBg
import com.xiaoliuren.app.ui.theme.JadeGood
import com.xiaoliuren.app.ui.theme.MutedInk
import com.xiaoliuren.app.ui.theme.PaperBackground
import com.xiaoliuren.app.ui.theme.SubtleBorder
import com.xiaoliuren.app.ui.theme.VermilionPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsState()
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(state.messages.size, state.isLoading) {
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.size - 1)
        }
    }

    if (state.showSettingsDialog) {
        SettingsDialog(
            currentSettings = state.settings,
            isTesting = state.isTestingConnection,
            testStatus = state.connectionTestStatus,
            onTestConnection = viewModel::testConnection,
            onSave = viewModel::saveSettings,
            onDismiss = viewModel::closeSettings
        )
    }

    Scaffold(
        containerColor = PaperBackground,
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = PaperBackground,
                        titleContentColor = InkText
                    ),
                    title = {
                        Column {
                            Text(
                                text = "小六壬 · 每日宜忌",
                                style = MaterialTheme.typography.titleLarge,
                                color = VermilionPrimary
                            )
                            Text(
                                text = if (state.settings.isConfigured) {
                                    "智谱 ${state.settings.model} · 工具排盘已就绪"
                                } else {
                                    "未配置智谱 Key（当前为本地即时排盘）"
                                },
                                fontSize = 11.sp,
                                color = MutedInk
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = viewModel::runLocalInstantDivination) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "即时排盘",
                                tint = VermilionPrimary
                            )
                        }
                        IconButton(onClick = viewModel::clearChat) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "清空对话",
                                tint = MutedInk
                            )
                        }
                        IconButton(onClick = viewModel::openSettings) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "接口设置",
                                tint = InkText
                            )
                        }
                    }
                )

                // Live Solar + Lunar + Shichen bar
                val cal = state.currentCalendar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFEFE8DA))
                        .clickable { viewModel.refreshCalendar() }
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = VermilionPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${cal.solarDateText} ${cal.weekdayText} · ${cal.lunarDate.shortText} · ${cal.shichen.name}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = InkText
                        )
                    }
                    Text(
                        text = "点此刷新",
                        fontSize = 11.sp,
                        color = MutedInk
                    )
                }
                HorizontalDivider(color = SubtleBorder)
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(IvorySurface)
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                HorizontalDivider(color = SubtleBorder)

                // Quick prompts
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val quickPrompts = listOf(
                        "今天帮我算一下",
                        "看看今天求财和方位",
                        "当前时辰适合谈合作吗",
                        "查一下今天农历和时辰"
                    )
                    quickPrompts.forEach { prompt ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = PaperBackground,
                            border = BorderStroke(1.dp, SubtleBorder),
                            modifier = Modifier.clickable(enabled = !state.isLoading) {
                                viewModel.sendUserMessage(prompt)
                            }
                        ) {
                            Text(
                                text = prompt,
                                fontSize = 12.sp,
                                color = InkText,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // Input row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = { Text("例如：今天帮我算一下", fontSize = 14.sp) },
                        modifier = Modifier.weight(1f),
                        maxLines = 4,
                        shape = RoundedCornerShape(22.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VermilionPrimary,
                            unfocusedBorderColor = SubtleBorder,
                            focusedContainerColor = PaperBackground,
                            unfocusedContainerColor = PaperBackground
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(
                                if (inputText.isNotBlank() && !state.isLoading) VermilionPrimary
                                else SubtleBorder
                            )
                            .clickable(enabled = inputText.isNotBlank() && !state.isLoading) {
                                val toSend = inputText
                                inputText = ""
                                viewModel.sendUserMessage(toSend)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "发送",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(state.messages, key = { it.id }) { msg ->
                ChatBubbleItem(msg)
            }
            if (state.isLoading) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = VermilionPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "正在查询日历、调用本地小六壬计算器并生成宜忌卡...",
                            fontSize = 12.sp,
                            color = MutedInk
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubbleItem(message: ChatMessage) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (message.isUser) Alignment.End else Alignment.Start
    ) {
        if (message.isUser) {
            Surface(
                shape = RoundedCornerShape(16.dp, 4.dp, 16.dp, 16.dp),
                color = VermilionPrimary,
                modifier = Modifier.widthIn(max = 300.dp)
            ) {
                Text(
                    text = message.text,
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        } else {
            if (message.toolLogs.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = JadeBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Build,
                                contentDescription = null,
                                tint = JadeGood,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "本地程序工具已精确计算（零幻觉）",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = JadeGood
                            )
                        }
                        message.toolLogs.forEach { log ->
                            Text(
                                text = "• $log",
                                fontSize = 11.sp,
                                color = InkText.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            if (message.divinationResult != null) {
                DivinationCard(
                    result = message.divinationResult,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            if (message.text.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(4.dp, 16.dp, 16.dp, 16.dp),
                    color = if (message.isError) CrimsonBg else IvorySurface,
                    border = BorderStroke(1.dp, SubtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = message.text,
                        color = InkText,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}
