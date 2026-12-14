package com.xiaoliuren.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.xiaoliuren.app.ai.GlmChatTurn
import com.xiaoliuren.app.ai.GlmSettings
import com.xiaoliuren.app.ai.HistoryRepository
import com.xiaoliuren.app.ai.PersistedChatMessage
import com.xiaoliuren.app.ai.SavedDivinationRecord
import com.xiaoliuren.app.ai.SettingsRepository
import com.xiaoliuren.app.ai.ZhipuGlmClient
import com.xiaoliuren.app.core.CalendarSnapshot
import com.xiaoliuren.app.core.LateZiRule
import com.xiaoliuren.app.core.LunarCalendar
import com.xiaoliuren.app.core.XiaoLiuRenCalculator
import com.xiaoliuren.app.core.XiaoLiuRenResult
import com.xiaoliuren.app.core.YuXiaJiAssetRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import java.util.UUID

enum class AppTab(val label: String) {
    DAILY_BOARD("今日排盘"),
    OMEN_LOOKUP("玉匣杂占"),
    AI_CHAT("AI问事")
}

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val thinkingProcess: String = "",
    val divinationResult: XiaoLiuRenResult? = null,
    val refGuaLu: String = "",
    val refDateText: String = "",
    val toolLogs: List<String> = emptyList(),
    val isError: Boolean = false
)

data class MainUiState(
    val selectedTab: AppTab = AppTab.DAILY_BOARD,
    val boardDayOffset: Int = 0,
    val boardResult: XiaoLiuRenResult,
    val messages: List<ChatMessage> = emptyList(),
    val savedDivinations: List<SavedDivinationRecord> = emptyList(),
    val currentCalendar: CalendarSnapshot,
    val settings: GlmSettings,
    val isLoading: Boolean = false,
    val thinkingStatusText: String = "",
    val streamingThinking: String = "",
    val streamingContent: String = "",
    val showSettingsDialog: Boolean = false,
    val settingsInitialTab: Int = 0,
    val showToolboxSheet: Boolean = false,
    val activeToolboxModule: ToolboxModule? = null,
    val recentToolboxModules: List<ToolboxModule> = emptyList(),
    val profilePromptDismissed: Boolean = false,
    val assetsReady: Boolean = false,
    val connectionTestStatus: String? = null,
    val isTestingConnection: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepo = SettingsRepository(application)
    private val historyRepo = HistoryRepository(application)
    private val glmClient = ZhipuGlmClient()
    private var activeChatJob: Job? = null

    private val _uiState: MutableStateFlow<MainUiState>

    init {
        val initialSettings = settingsRepo.load()
        val initialResult = computeBoard(0, initialSettings.lateZiRule)
        val recentMods = settingsRepo.loadRecentModules()
            .mapNotNull { name -> ToolboxModule.entries.firstOrNull { it.name == name } }
        val welcomeList = listOf(
            ChatMessage(
                isUser = false,
                text = "你好！我已完整接入本地《绘图全本玉匣记》四卷257页全本知识库、55道原图符箓、957条《周公解梦》、全60甲子《地母经》及小六壬排盘引擎（当前模型 ${initialSettings.model} · 支持真流式输出与对话自动保存）。\n直接问我任何排盘、报数起卦、挑吉日、解梦、风水、配婚或古籍条文问题，我会先翻原典计算再为你白话精讲。"
            )
        )
        _uiState = MutableStateFlow(
            MainUiState(
                selectedTab = AppTab.DAILY_BOARD,
                boardDayOffset = 0,
                boardResult = initialResult,
                messages = welcomeList,
                savedDivinations = emptyList(),
                currentCalendar = initialResult.snapshot,
                settings = initialSettings,
                recentToolboxModules = recentMods,
                profilePromptDismissed = settingsRepo.isProfilePromptDismissed()
            )
        )

        // Preload bundled JSON knowledge corpus & persisted history asynchronously off the main thread
        viewModelScope.launch(Dispatchers.IO) {
            YuXiaJiAssetRepository.init(application)
            val restoredChat = historyRepo.loadChatMessages().map { p ->
                ChatMessage(
                    id = p.id,
                    isUser = p.isUser,
                    text = p.text,
                    thinkingProcess = p.thinkingProcess,
                    refGuaLu = p.refGuaLu,
                    refDateText = p.refDateText,
                    toolLogs = p.toolLogs,
                    isError = p.isError
                )
            }
            val savedDivs = historyRepo.loadDivinations()
            _uiState.update { state ->
                val refreshedBoard = computeBoard(state.boardDayOffset, state.settings.lateZiRule)
                state.copy(
                    boardResult = refreshedBoard,
                    messages = if (restoredChat.isNotEmpty() && state.messages.size <= 1) restoredChat else state.messages,
                    savedDivinations = if (state.savedDivinations.isEmpty()) savedDivs else state.savedDivinations,
                    assetsReady = true
                )
            }
        }
    }

    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private fun persistMessagesAsync(list: List<ChatMessage>) {
        val snapshotList = list.map { m ->
            PersistedChatMessage(
                id = m.id,
                isUser = m.isUser,
                text = m.text,
                thinkingProcess = m.thinkingProcess,
                toolLogs = m.toolLogs,
                isError = m.isError,
                refGuaLu = m.refGuaLu.ifBlank { m.divinationResult?.guaLuText.orEmpty() },
                refDateText = m.refDateText.ifBlank {
                    m.divinationResult?.let { r ->
                        "${r.snapshot.effectiveSolarDateText} ${r.snapshot.lunarDate.shortText}（${r.snapshot.dayGanZhi.text}日）"
                    }.orEmpty()
                }
            )
        }
        viewModelScope.launch(Dispatchers.IO) {
            historyRepo.saveChatMessages(snapshotList)
        }
    }

    private fun computeBoard(dayOffset: Int, lateZiRule: LateZiRule): XiaoLiuRenResult {
        val now = LocalDateTime.now()
        return if (dayOffset == 0) {
            XiaoLiuRenCalculator.calculate(now, lateZiRule, highlightCurrentShichen = true)
        } else {
            val baseEffective = LunarCalendar.snapshot(now, lateZiRule).effectiveDate
            val targetDate = baseEffective.plusDays(dayOffset.toLong())
            val dt = targetDate.atTime(12, 0, 0)
            XiaoLiuRenCalculator.calculate(dt, LateZiRule.MODERN_00, highlightCurrentShichen = false)
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(selectedTab = tab, activeToolboxModule = null) }
    }

    fun openToolboxSheet() {
        _uiState.update { it.copy(showToolboxSheet = true) }
    }

    fun closeToolboxSheet() {
        _uiState.update { it.copy(showToolboxSheet = false) }
    }

    fun openToolboxModule(module: ToolboxModule) {
        val nextRecent = settingsRepo.recordRecentModule(module.name)
            .mapNotNull { name -> ToolboxModule.entries.firstOrNull { it.name == name } }
        _uiState.update {
            it.copy(
                showToolboxSheet = false,
                activeToolboxModule = module,
                recentToolboxModules = nextRecent
            )
        }
    }

    fun closeToolboxModule() {
        _uiState.update { it.copy(activeToolboxModule = null) }
    }

    fun dismissProfilePrompt() {
        settingsRepo.dismissProfilePrompt()
        _uiState.update { it.copy(profilePromptDismissed = true) }
    }

    fun askAiFromToolbox(prompt: String) {
        _uiState.update {
            it.copy(
                activeToolboxModule = null,
                showToolboxSheet = false,
                selectedTab = AppTab.AI_CHAT
            )
        }
        sendUserMessage(prompt)
    }

    fun shiftBoardDay(delta: Int) {
        _uiState.update { state ->
            val nextOffset = state.boardDayOffset + delta
            val nextResult = computeBoard(nextOffset, state.settings.lateZiRule)
            state.copy(
                boardDayOffset = nextOffset,
                boardResult = nextResult
            )
        }
    }

    fun jumpToBoardDate(targetDate: LocalDate) {
        _uiState.update { state ->
            val baseEffective = LunarCalendar.snapshot(LocalDateTime.now(), state.settings.lateZiRule).effectiveDate
            val nextOffset = ChronoUnit.DAYS.between(baseEffective, targetDate).toInt()
            val nextResult = computeBoard(nextOffset, state.settings.lateZiRule)
            state.copy(
                boardDayOffset = nextOffset,
                boardResult = nextResult
            )
        }
    }

    fun jumpToDateAndShowBoard(targetDate: LocalDate) {
        _uiState.update { state ->
            val baseEffective = LunarCalendar.snapshot(LocalDateTime.now(), state.settings.lateZiRule).effectiveDate
            val nextOffset = ChronoUnit.DAYS.between(baseEffective, targetDate).toInt()
            val nextResult = computeBoard(nextOffset, state.settings.lateZiRule)
            state.copy(
                activeToolboxModule = null,
                showToolboxSheet = false,
                selectedTab = AppTab.DAILY_BOARD,
                boardDayOffset = nextOffset,
                boardResult = nextResult
            )
        }
    }

    fun saveDivinationRecord(
        methodLabel: String,
        question: String,
        result: XiaoLiuRenResult
    ) {
        val nowSnap = LunarCalendar.snapshot(LocalDateTime.now(), _uiState.value.settings.lateZiRule)
        val rec = SavedDivinationRecord(
            createdAtText = "${nowSnap.solarDateText} ${nowSnap.solarTimeText.take(5)} · ${nowSnap.lunarDate.shortText}",
            methodLabel = methodLabel,
            question = question.trim(),
            guaLu = result.guaLuText,
            verdict = result.verdict,
            directionHint = result.directionHint,
            responseSummary = result.responseDates.joinToString(" / ") { "+${it.offsetDays}天(${it.solarDateText.substring(5)})" }
        )
        val nextList = (listOf(rec) + _uiState.value.savedDivinations).take(200)
        _uiState.update { it.copy(savedDivinations = nextList) }
        viewModelScope.launch(Dispatchers.IO) {
            historyRepo.saveDivinations(nextList)
        }
    }

    fun updateDivinationVerification(id: String, status: String, note: String) {
        val nextList = _uiState.value.savedDivinations.map {
            if (it.id == id) it.copy(verificationStatus = status, userNote = note) else it
        }
        _uiState.update { it.copy(savedDivinations = nextList) }
        viewModelScope.launch(Dispatchers.IO) {
            historyRepo.saveDivinations(nextList)
        }
    }

    fun deleteDivinationRecord(id: String) {
        val nextList = _uiState.value.savedDivinations.filterNot { it.id == id }
        _uiState.update { it.copy(savedDivinations = nextList) }
        viewModelScope.launch(Dispatchers.IO) {
            historyRepo.saveDivinations(nextList)
        }
    }

    fun resetBoardToday() {
        _uiState.update { state ->
            val todayResult = computeBoard(0, state.settings.lateZiRule)
            state.copy(
                boardDayOffset = 0,
                boardResult = todayResult,
                currentCalendar = todayResult.snapshot
            )
        }
    }

    fun refreshCalendar() {
        _uiState.update { state ->
            val nowSnap = LunarCalendar.snapshot(LocalDateTime.now(), state.settings.lateZiRule)
            val refreshedBoard = computeBoard(state.boardDayOffset, state.settings.lateZiRule)
            state.copy(
                currentCalendar = nowSnap,
                boardResult = refreshedBoard
            )
        }
    }

    fun openSettings(initialTab: Int = 0) {
        _uiState.update {
            it.copy(
                showSettingsDialog = true,
                settingsInitialTab = initialTab.coerceIn(0, 1),
                connectionTestStatus = null
            )
        }
    }

    fun closeSettings() {
        _uiState.update { it.copy(showSettingsDialog = false, connectionTestStatus = null) }
    }

    fun saveSettings(newSettings: GlmSettings) {
        settingsRepo.save(newSettings)
        val saved = settingsRepo.load()
        _uiState.update { state ->
            val refreshedBoard = computeBoard(state.boardDayOffset, saved.lateZiRule)
            val nowSnap = LunarCalendar.snapshot(LocalDateTime.now(), saved.lateZiRule)
            state.copy(
                settings = saved,
                boardResult = refreshedBoard,
                currentCalendar = nowSnap,
                showSettingsDialog = false,
                connectionTestStatus = null
            )
        }
    }

    fun testConnection(candidateSettings: GlmSettings) {
        viewModelScope.launch {
            _uiState.update { it.copy(isTestingConnection = true, connectionTestStatus = "正在测试智谱 GLM 连接...") }
            val result = glmClient.testConnection(candidateSettings)
            val status = result.fold(
                onSuccess = { it },
                onFailure = { "连接失败：${it.message}" }
            )
            _uiState.update { it.copy(isTestingConnection = false, connectionTestStatus = status) }
        }
    }

    fun runLocalInstantDivination() {
        val rule = _uiState.value.settings.lateZiRule
        val result = XiaoLiuRenCalculator.calculate(LocalDateTime.now(), rule)
        val snap = result.snapshot
        val userMsg = ChatMessage(isUser = true, text = "立即按当前时间排盘")
        val assistantMsg = ChatMessage(
            isUser = false,
            text = "已通过本地小六壬与《玉匣记》引擎完成今日全天 12 时辰即时排盘（0 延迟、无需联网）。",
            divinationResult = result,
            toolLogs = listOf(
                "本地日历：${snap.effectiveSolarDateText} ${snap.effectiveWeekdayText} · ${snap.lunarDate.shortText}（${snap.dayGanZhi.text}日）${snap.shichen.name}",
                "本地排盘：${result.guaLuText}"
            )
        )
        _uiState.update { state ->
            val updatedMsgs = state.messages + userMsg + assistantMsg
            persistMessagesAsync(updatedMsgs)
            state.copy(
                currentCalendar = snap,
                boardResult = if (state.boardDayOffset == 0) result else state.boardResult,
                messages = updatedMsgs
            )
        }
    }

    fun cancelStreaming() {
        activeChatJob?.cancel()
        activeChatJob = null
        _uiState.update { state ->
            if (!state.isLoading) return@update state
            val partial = state.streamingContent.trim()
            val updatedMsgs = if (partial.isNotEmpty()) {
                state.messages + ChatMessage(
                    isUser = false,
                    text = "$partial\n\n*（已手动停止生成）*",
                    thinkingProcess = state.streamingThinking
                )
            } else {
                state.messages + ChatMessage(
                    isUser = false,
                    text = "已手动停止本次思考生成。你可以继续提问或换个问法。"
                )
            }
            persistMessagesAsync(updatedMsgs)
            state.copy(
                isLoading = false,
                thinkingStatusText = "",
                streamingThinking = "",
                streamingContent = "",
                messages = updatedMsgs
            )
        }
    }

    fun sendUserMessage(rawInput: String) {
        val text = rawInput.trim()
        if (text.isEmpty() || _uiState.value.isLoading) return

        refreshCalendar()
        val userMessage = ChatMessage(isUser = true, text = text)
        val currentSettings = _uiState.value.settings

        if (!currentSettings.isConfigured) {
            val localResult = XiaoLiuRenCalculator.calculate(LocalDateTime.now(), currentSettings.lateZiRule)
            val snap = localResult.snapshot
            val fallbackMsg = ChatMessage(
                isUser = false,
                text = "检测到尚未配置智谱 GLM API Key，已为你调用本地小六壬与《玉匣记》引擎排好今日全天 12 时辰盘。\n点击右上角「设置 → AI 接口配置」填入智谱 API Key（默认 ${currentSettings.model}）即可开启流式 AI 场景问答。",
                divinationResult = localResult,
                refGuaLu = localResult.guaLuText,
                refDateText = "${snap.effectiveSolarDateText} ${snap.lunarDate.shortText}（${snap.dayGanZhi.text}日）",
                toolLogs = listOf(
                    "本地日历：${snap.effectiveSolarDateText} ${snap.effectiveWeekdayText} · ${snap.lunarDate.shortText}（${snap.dayGanZhi.text}日）${snap.shichen.name}",
                    "本地排盘：${localResult.guaLuText}"
                )
            )
            _uiState.update { state ->
                val updatedMsgs = state.messages + userMessage + fallbackMsg
                persistMessagesAsync(updatedMsgs)
                state.copy(
                    currentCalendar = snap,
                    messages = updatedMsgs
                )
            }
            return
        }

        val historyBefore = _uiState.value.messages.map {
            GlmChatTurn(role = if (it.isUser) "user" else "assistant", content = it.text)
        }

        _uiState.update { state ->
            val updatedMsgs = state.messages + userMessage
            persistMessagesAsync(updatedMsgs)
            state.copy(
                messages = updatedMsgs,
                isLoading = true,
                thinkingStatusText = "正在连接智谱 ${currentSettings.model} 流式思考中...",
                streamingThinking = "",
                streamingContent = ""
            )
        }

        activeChatJob = viewModelScope.launch {
            try {
                // Ensure asset corpus is initialized before any AI tool runs
                withContext(Dispatchers.IO) { YuXiaJiAssetRepository.init(getApplication()) }
                val response = glmClient.chatWithTools(
                    settings = currentSettings,
                    history = historyBefore,
                    userMessage = text,
                    onStatusUpdate = { status ->
                        _uiState.update { it.copy(thinkingStatusText = status) }
                    },
                    onThinkingUpdate = { liveThinking ->
                        _uiState.update { it.copy(streamingThinking = liveThinking) }
                    },
                    onContentUpdate = { liveContent ->
                        _uiState.update { it.copy(streamingContent = liveContent) }
                    }
                )
                val botMessage = ChatMessage(
                    isUser = false,
                    text = response.replyText,
                    thinkingProcess = response.thinkingProcess,
                    divinationResult = response.xiaoLiuRenResult,
                    refGuaLu = response.xiaoLiuRenResult?.guaLuText.orEmpty(),
                    refDateText = response.xiaoLiuRenResult?.let { r ->
                        "${r.snapshot.effectiveSolarDateText} ${r.snapshot.lunarDate.shortText}（${r.snapshot.dayGanZhi.text}日）"
                    }.orEmpty(),
                    toolLogs = response.toolLogs
                )
                _uiState.update { state ->
                    val updatedMsgs = state.messages + botMessage
                    persistMessagesAsync(updatedMsgs)
                    state.copy(
                        isLoading = false,
                        thinkingStatusText = "",
                        streamingThinking = "",
                        streamingContent = "",
                        currentCalendar = LunarCalendar.snapshot(LocalDateTime.now(), currentSettings.lateZiRule),
                        messages = updatedMsgs
                    )
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                val errMessage = ChatMessage(
                    isUser = false,
                    text = "请求智谱 GLM 出错：${e.message ?: "未知错误"}\n请检查网络、API Key 或模型名称（当前：${currentSettings.model}）；首页「今日排盘」无需联网可随时查看。",
                    isError = true
                )
                _uiState.update { state ->
                    val updatedMsgs = state.messages + errMessage
                    persistMessagesAsync(updatedMsgs)
                    state.copy(
                        isLoading = false,
                        thinkingStatusText = "",
                        streamingThinking = "",
                        streamingContent = "",
                        messages = updatedMsgs
                    )
                }
            } finally {
                activeChatJob = null
            }
        }
    }

    fun clearChat() {
        activeChatJob?.cancel()
        activeChatJob = null
        val model = _uiState.value.settings.model
        viewModelScope.launch(Dispatchers.IO) {
            historyRepo.clearChatMessages()
        }
        _uiState.update { state ->
            state.copy(
                isLoading = false,
                thinkingStatusText = "",
                streamingThinking = "",
                streamingContent = "",
                currentCalendar = LunarCalendar.snapshot(LocalDateTime.now(), state.settings.lateZiRule),
                messages = listOf(
                    ChatMessage(
                        isUser = false,
                        text = "对话已清空（当前模型 $model · 对话将自动保存在本地）。你可以问我具体事项，或对我说「今天帮我算一下」。"
                    )
                )
            )
        }
    }
}
