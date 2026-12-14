package com.xiaoliuren.app.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaoliuren.app.ui.theme.CrimsonBad
import com.xiaoliuren.app.ui.theme.CrimsonBg
import com.xiaoliuren.app.ui.theme.InkText
import com.xiaoliuren.app.ui.theme.IvorySurface
import com.xiaoliuren.app.ui.theme.MutedInk
import com.xiaoliuren.app.ui.theme.PaperBackground
import com.xiaoliuren.app.ui.theme.SoftCardBg
import com.xiaoliuren.app.ui.theme.SubtleBorder
import com.xiaoliuren.app.ui.theme.VermilionPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsState()
    var inputText by remember { mutableStateOf("") }
    var showClearConfirm by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    // Scroll to newest message when message count or loading state changes
    LaunchedEffect(state.messages.size, state.isLoading, state.selectedTab) {
        if (state.selectedTab == AppTab.AI_CHAT) {
            val totalCount = state.messages.size + if (state.isLoading) 1 else 0
            if (totalCount > 0) {
                listState.animateScrollToItem(totalCount - 1)
            }
        }
    }

    // While tokens stream, follow bottom ONLY if user hasn't scrolled up to read earlier messages
    LaunchedEffect(state.streamingContent.length) {
        if (state.selectedTab == AppTab.AI_CHAT && state.isLoading && state.streamingContent.isNotEmpty()) {
            val targetIdx = state.messages.size
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: targetIdx
            if (lastVisible >= targetIdx - 1) {
                listState.scrollToItem(targetIdx)
            }
        }
    }

    if (state.activeToolboxModule != null) {
        BackHandler { viewModel.closeToolboxModule() }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = IvorySurface,
            title = { Text("确认清空全部对话记录？", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = CrimsonBad) },
            text = { Text("清空后当前「AI 问事」的本地历史聊天记录将被永久删除，无法找回。", fontSize = 13.sp, color = InkText) },
            confirmButton = {
                Button(onClick = {
                    showClearConfirm = false
                    viewModel.clearChat()
                }) { Text("确认清空") }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) { Text("取消") }
            }
        )
    }

    if (state.showSettingsDialog) {
        SettingsDialog(
            currentSettings = state.settings,
            initialTab = state.settingsInitialTab,
            isTesting = state.isTestingConnection,
            testStatus = state.connectionTestStatus,
            onTestConnection = viewModel::testConnection,
            onSave = viewModel::saveSettings,
            onDismiss = viewModel::closeSettings
        )
    }

    if (state.showToolboxSheet) {
        ToolboxGridSheet(
            recentModules = state.recentToolboxModules,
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
                            IconButton(onClick = { showClearConfirm = true }) {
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
                        IconButton(onClick = {
                            viewModel.openSettings(initialTab = if (state.selectedTab == AppTab.AI_CHAT) 1 else 0)
                        }) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "本命与接口设置",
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
                    val p = state.settings.userProfile
                    val nineStarPrompt = if (p.enabled) {
                        "${p.birthYear}年${if (p.isMale) "男生" else "女生"}今年九曜运势"
                    } else {
                        "1998年男生今年九曜运势"
                    }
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
                            "昨晚梦见大水怎么解？",
                            nineStarPrompt,
                            "帮我做一下今天的全神煞体检"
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
                        if (state.isLoading) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(CrimsonBad)
                                    .clickable { viewModel.cancelStreaming() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Stop,
                                    contentDescription = "停止生成",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (inputText.isNotBlank()) VermilionPrimary else SubtleBorder
                                    )
                                    .clickable(enabled = inputText.isNotBlank()) {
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
            key(state.assetsReady) {
                ToolboxDetailScreen(
                    module = activeModule,
                    currentCalendar = state.currentCalendar,
                    userProfile = state.settings.userProfile,
                    savedDivinations = state.savedDivinations,
                    onSaveDivination = viewModel::saveDivinationRecord,
                    onUpdateVerification = viewModel::updateDivinationVerification,
                    onDeleteDivination = viewModel::deleteDivinationRecord,
                    onInspectDateOnBoard = viewModel::jumpToDateAndShowBoard,
                    onOpenModule = viewModel::openToolboxModule,
                    onAskAi = viewModel::askAiFromToolbox,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        } else when (state.selectedTab) {
            AppTab.DAILY_BOARD -> DailyBoardScreen(
                result = state.boardResult,
                dayOffset = state.boardDayOffset,
                userProfile = state.settings.userProfile,
                profilePromptDismissed = state.profilePromptDismissed,
                onDismissProfilePrompt = viewModel::dismissProfilePrompt,
                onPrevDay = { viewModel.shiftBoardDay(-1) },
                onNextDay = { viewModel.shiftBoardDay(1) },
                onResetToday = viewModel::resetBoardToday,
                onJumpToDate = viewModel::jumpToBoardDate,
                onSaveToNotebook = {
                    val r = state.boardResult
                    viewModel.saveDivinationRecord(
                        methodLabel = "每日排盘(${r.snapshot.effectiveSolarDateText})",
                        question = "每日整体运势与时辰宜忌",
                        result = r
                    )
                },
                onOpenProfileSettings = { viewModel.openSettings(initialTab = 0) },
                onOpenToolboxModule = viewModel::openToolboxModule,
                onSwitchToAiChat = { viewModel.selectTab(AppTab.AI_CHAT) },
                modifier = Modifier.padding(innerPadding)
            )
            AppTab.OMEN_LOOKUP -> OmenLookupScreen(
                currentShichen = state.currentCalendar.shichen,
                onAskAi = viewModel::askAiFromToolbox,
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
                    val retryPrompt = remember(msg.id, state.messages) {
                        if (!msg.isError) null
                        else {
                            val idx = state.messages.indexOfFirst { it.id == msg.id }
                            if (idx > 0) state.messages.subList(0, idx).lastOrNull { it.isUser }?.text else null
                        }
                    }
                    ChatBubbleItem(
                        message = msg,
                        onJumpToBoard = { viewModel.selectTab(AppTab.DAILY_BOARD) },
                        onRetry = if (!state.isLoading && !retryPrompt.isNullOrBlank()) {
                            { viewModel.sendUserMessage(retryPrompt) }
                        } else null
                    )
                }
                if (state.isLoading) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ThinkingProcessCard(
                                title = state.thinkingStatusText.ifBlank { "AI 正在流式思考并调用本地排盘工具..." },
                                thinkingContent = state.streamingThinking,
                                isThinkingActive = true,
                                initiallyExpanded = state.streamingThinking.isNotBlank()
                            )
                            if (state.streamingContent.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp, 16.dp, 16.dp, 16.dp),
                                    color = IvorySurface,
                                    border = BorderStroke(1.dp, SubtleBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    FormattedMarkdownText(
                                        markdown = state.streamingContent + " ▍",
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubbleItem(
    message: ChatMessage,
    onJumpToBoard: () -> Unit,
    onRetry: (() -> Unit)? = null
) {
    val context = LocalContext.current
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

            val refGua = message.refGuaLu.ifBlank { message.divinationResult?.guaLuText.orEmpty() }
            val refDate = message.refDateText.ifBlank {
                message.divinationResult?.let { r ->
                    "${r.snapshot.effectiveSolarDateText} ${r.snapshot.lunarDate.shortText}（${r.snapshot.dayGanZhi.text}日）"
                }.orEmpty()
            }
            if (refGua.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SoftCardBg,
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
                                text = "参考卦路：$refGua",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = InkText
                            )
                            if (refDate.isNotBlank()) {
                                Text(
                                    text = refDate,
                                    fontSize = 10.5.sp,
                                    color = MutedInk
                                )
                            }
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
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                        FormattedMarkdownText(markdown = message.text)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (onRetry != null) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable { onRetry() }
                                        .padding(horizontal = 6.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "重试",
                                        tint = VermilionPrimary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("重试", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = VermilionPrimary)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cm.setPrimaryClip(ClipData.newPlainText("小六壬 AI 解读", message.text))
                                        Toast.makeText(context, "已复制回答全文", Toast.LENGTH_SHORT).show()
                                    }
                                    .padding(horizontal = 6.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = "复制",
                                    tint = MutedInk,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("复制全文", fontSize = 11.sp, color = MutedInk)
                            }
                        }
                    }
                }
            }
        }
    }
}
