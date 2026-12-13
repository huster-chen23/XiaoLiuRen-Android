package com.xiaoliuren.app.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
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

    LaunchedEffect(state.messages.size, state.isLoading, state.selectedTab) {
        if (state.selectedTab == AppTab.AI_CHAT && state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.size - 1)
        }
    }

    if (state.activeToolboxModule != null) {
        BackHandler { viewModel.closeToolboxModule() }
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

    if (state.showToolboxSheet) {
        ToolboxGridSheet(
            onSelectModule = viewModel::openToolboxModule,
            onDismiss = viewModel::closeToolboxSheet
        )
    }

    val activeModule = state.activeToolboxModule

    Scaffold(
        containerColor = PaperBackground,
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = PaperBackground,
                        titleContentColor = InkText
                    ),
                    navigationIcon = {
                        if (activeModule != null) {
                            IconButton(onClick = viewModel::closeToolboxModule) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "返回",
                                    tint = InkText
                                )
                            }
                        }
                    },
                    title = {
                        Column {
                            Text(
                                text = activeModule?.let { "玉匣工具 · ${it.title}" } ?: when (state.selectedTab) {
                                    AppTab.DAILY_BOARD -> "小六壬 · 今日排盘"
                                    AppTab.OMEN_LOOKUP -> "玉匣记 · 杂占速查"
                                    AppTab.AI_CHAT -> "AI 问事顾问"
                                },
                                style = MaterialTheme.typography.titleLarge,
                                color = VermilionPrimary
                            )
                            Text(
                                text = activeModule?.shortDesc ?: when (state.selectedTab) {
                                    AppTab.DAILY_BOARD -> "纯本地秒开 · 全天12时辰 + 《玉匣记》择日"
                                    AppTab.OMEN_LOOKUP -> "《绘图全本玉匣记·卷四》12类时辰原典"
                                    AppTab.AI_CHAT -> if (state.settings.isConfigured) {
                                        "智谱 ${state.settings.model} · 已接入玉匣全库工具"
                                    } else {
                                        "未填智谱 Key（点右上角设置配置 ${state.settings.model}）"
                                    }
                                },
                                fontSize = 11.sp,
                                color = MutedInk
                            )
                        }
                    },
                    actions = {
                        // 工具箱图标（位于刷新图标左侧，点击弹出 3×3 九宫格小图标抽屉）
                        IconButton(onClick = viewModel::openToolboxSheet) {
                            Icon(
                                imageVector = Icons.Rounded.Widgets,
                                contentDescription = "玉匣记工具箱",
                                tint = VermilionPrimary
                            )
                        }
                        if (activeModule == null && state.selectedTab == AppTab.AI_CHAT) {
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
                        } else if (activeModule == null) {
                            IconButton(onClick = viewModel::refreshCalendar) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "刷新当前时辰",
                                    tint = MutedInk
                                )
                            }
                        }
                        IconButton(onClick = viewModel::openSettings) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "规则与接口设置",
                                tint = InkText
                            )
                        }
                    }
                )
                HorizontalDivider(color = SubtleBorder)
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(IvorySurface)
                    .imePadding()
            ) {
                if (activeModule == null && state.selectedTab == AppTab.AI_CHAT) {
                    HorizontalDivider(color = SubtleBorder)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val quickPrompts = listOf(
                            "今天哪个时辰最适合谈事？",
                            "帮我挑未来30天搬家吉日",
                            "昨晚梦见蛇和大水怎么解？",
                            "1998年男生今年九曜运势",
                            "男龙女鸡属相配婚如何？"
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

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 12.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            placeholder = { Text("输入具体事项，如：申时谈报价合适吗", fontSize = 14.sp) },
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

                HorizontalDivider(color = SubtleBorder)
                NavigationBar(
                    containerColor = IvorySurface,
                    modifier = Modifier.navigationBarsPadding()
                ) {
                    NavigationBarItem(
                        selected = state.selectedTab == AppTab.DAILY_BOARD,
                        onClick = { viewModel.selectTab(AppTab.DAILY_BOARD) },
                        icon = { Icon(Icons.Rounded.CalendarMonth, contentDescription = null) },
                        label = { Text(AppTab.DAILY_BOARD.label, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = VermilionPrimary,
                            selectedTextColor = VermilionPrimary,
                            indicatorColor = VermilionPrimary.copy(alpha = 0.12f)
                        )
                    )
                    NavigationBarItem(
                        selected = state.selectedTab == AppTab.OMEN_LOOKUP,
                        onClick = { viewModel.selectTab(AppTab.OMEN_LOOKUP) },
                        icon = { Icon(Icons.Rounded.AutoStories, contentDescription = null) },
                        label = { Text(AppTab.OMEN_LOOKUP.label, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = VermilionPrimary,
                            selectedTextColor = VermilionPrimary,
                            indicatorColor = VermilionPrimary.copy(alpha = 0.12f)
                        )
                    )
                    NavigationBarItem(
                        selected = state.selectedTab == AppTab.AI_CHAT,
                        onClick = { viewModel.selectTab(AppTab.AI_CHAT) },
                        icon = { Icon(Icons.Rounded.Forum, contentDescription = null) },
                        label = { Text(AppTab.AI_CHAT.label, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = VermilionPrimary,
                            selectedTextColor = VermilionPrimary,
                            indicatorColor = VermilionPrimary.copy(alpha = 0.12f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        if (activeModule != null) {
            ToolboxDetailScreen(
                module = activeModule,
                currentCalendar = state.currentCalendar,
                onAskAi = viewModel::askAiFromToolbox,
                modifier = Modifier.padding(innerPadding)
            )
        } else when (state.selectedTab) {
            AppTab.DAILY_BOARD -> DailyBoardScreen(
                result = state.boardResult,
                dayOffset = state.boardDayOffset,
                onPrevDay = { viewModel.shiftBoardDay(-1) },
                onNextDay = { viewModel.shiftBoardDay(1) },
                onResetToday = viewModel::resetBoardToday,
                onOpenSettings = viewModel::openSettings,
                onSwitchToAiChat = { viewModel.selectTab(AppTab.AI_CHAT) },
                modifier = Modifier.padding(innerPadding)
            )
            AppTab.OMEN_LOOKUP -> OmenLookupScreen(
                currentShichen = state.currentCalendar.shichen,
                modifier = Modifier.padding(innerPadding)
            )
            AppTab.AI_CHAT -> LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.messages, key = { it.id }) { msg ->
                    ChatBubbleItem(
                        message = msg,
                        onJumpToBoard = { viewModel.selectTab(AppTab.DAILY_BOARD) }
                    )
                }
                if (state.isLoading) {
                    item {
                        ThinkingProcessCard(
                            title = state.thinkingStatusText.ifBlank { "AI 正在思考并调用本地排盘工具..." },
                            thinkingContent = "",
                            isThinkingActive = true
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubbleItem(
    message: ChatMessage,
    onJumpToBoard: () -> Unit
) {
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
            val combinedThinking = buildString {
                if (message.thinkingProcess.isNotBlank()) {
                    append(message.thinkingProcess)
                } else if (message.toolLogs.isNotEmpty()) {
                    message.toolLogs.forEach { appendLine("▸ $it") }
                }
            }.trim()

            if (combinedThinking.isNotBlank()) {
                ThinkingProcessCard(
                    title = if (message.toolLogs.isNotEmpty()) {
                        "已完成思考 · 本地程序精准排盘（${message.toolLogs.size} 步）"
                    } else {
                        "已完成深度思考"
                    },
                    thinkingContent = combinedThinking,
                    isThinkingActive = false,
                    initiallyExpanded = false,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }

            if (message.divinationResult != null) {
                val res = message.divinationResult
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFF5EFE4),
                    border = BorderStroke(1.dp, SubtleBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp)
                        .clickable { onJumpToBoard() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "参考卦路：${res.guaLuText}",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = InkText
                            )
                            Text(
                                text = "${res.snapshot.effectiveSolarDateText} ${res.snapshot.lunarDate.shortText}（${res.snapshot.dayGanZhi.text}日）",
                                fontSize = 10.5.sp,
                                color = MutedInk
                            )
                        }
                        Text(
                            text = "首页看全盘 ›",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = VermilionPrimary
                        )
                    }
                }
            }

            if (message.text.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(4.dp, 16.dp, 16.dp, 16.dp),
                    color = if (message.isError) CrimsonBg else IvorySurface,
                    border = BorderStroke(1.dp, SubtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FormattedMarkdownText(
                        markdown = message.text,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }
}
