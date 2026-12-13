package com.xiaoliuren.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.xiaoliuren.app.ai.GlmChatTurn
import com.xiaoliuren.app.ai.GlmSettings
import com.xiaoliuren.app.ai.SettingsRepository
import com.xiaoliuren.app.ai.ZhipuGlmClient
import com.xiaoliuren.app.core.CalendarSnapshot
import com.xiaoliuren.app.core.LunarCalendar
import com.xiaoliuren.app.core.XiaoLiuRenCalculator
import com.xiaoliuren.app.core.XiaoLiuRenResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val divinationResult: XiaoLiuRenResult? = null,
    val toolLogs: List<String> = emptyList(),
    val isError: Boolean = false
)

data class MainUiState(
    val messages: List<ChatMessage> = emptyList(),
    val currentCalendar: CalendarSnapshot = LunarCalendar.snapshot(),
    val settings: GlmSettings = GlmSettings(),
    val isLoading: Boolean = false,
    val showSettingsDialog: Boolean = false,
    val connectionTestStatus: String? = null,
    val isTestingConnection: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepo = SettingsRepository(application)
    private val glmClient = ZhipuGlmClient()

    private val _uiState = MutableStateFlow(
        MainUiState(
            settings = settingsRepo.load(),
            currentCalendar = LunarCalendar.snapshot(),
            messages = listOf(
                ChatMessage(
                    isUser = false,
                    text = "你好！我是你的小六壬每日宜忌顾问。\n直接问我「今天帮我算一下」，我会先调用本地日历与小六壬计算器精确排盘，再为你生成今日卦路、判词、两列宜忌卡、应期日期与方位提示。"
                )
            )
        )
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    fun refreshCalendar() {
        _uiState.update { it.copy(currentCalendar = LunarCalendar.snapshot()) }
    }

    fun openSettings() {
        _uiState.update { it.copy(showSettingsDialog = true, connectionTestStatus = null) }
    }

    fun closeSettings() {
        _uiState.update { it.copy(showSettingsDialog = false, connectionTestStatus = null) }
    }

    fun saveSettings(newSettings: GlmSettings) {
        settingsRepo.save(newSettings)
        _uiState.update {
            it.copy(
                settings = settingsRepo.load(),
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
        refreshCalendar()
        val result = XiaoLiuRenCalculator.calculate()
        val snap = result.snapshot
        val userMsg = ChatMessage(isUser = true, text = "立即按当前时间排盘")
        val assistantMsg = ChatMessage(
            isUser = false,
            text = "已通过本地小六壬计算器完成即时排盘（无需联网）。如需 AI 结合具体问题深度解读，可在右上角设置智谱 GLM API Key。",
            divinationResult = result,
            toolLogs = listOf(
                "本地日历：${snap.solarDateText} ${snap.weekdayText} · ${snap.lunarDate.shortText} ${snap.shichen.name}",
                "本地排盘：${result.guaLuText}"
            )
        )
        _uiState.update { state ->
            state.copy(
                currentCalendar = snap,
                messages = state.messages + userMsg + assistantMsg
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
            val localResult = XiaoLiuRenCalculator.calculate()
            val snap = localResult.snapshot
            val fallbackMsg = ChatMessage(
                isUser = false,
                text = "检测到尚未配置智谱 GLM API Key，已先为你调用本地小六壬程序完成今日排盘（见上方卡片）。\n点击右上角「设置」填入你的智谱 API Key 后，即可由 GLM 结合你的问题进行对话解读。",
                divinationResult = localResult,
                toolLogs = listOf(
                    "本地日历：${snap.solarDateText} ${snap.weekdayText} · ${snap.lunarDate.shortText} ${snap.shichen.name}",
                    "本地排盘：${localResult.guaLuText}"
                )
            )
            _uiState.update { state ->
                state.copy(
                    currentCalendar = snap,
                    messages = state.messages + userMessage + fallbackMsg
                )
            }
            return
        }

        val historyBefore = _uiState.value.messages.map {
            GlmChatTurn(role = if (it.isUser) "user" else "assistant", content = it.text)
        }

        _uiState.update { state ->
            state.copy(
                messages = state.messages + userMessage,
                isLoading = true
            )
        }

        viewModelScope.launch {
            try {
                val response = glmClient.chatWithTools(
                    settings = currentSettings,
                    history = historyBefore,
                    userMessage = text
                )
                val botMessage = ChatMessage(
                    isUser = false,
                    text = response.replyText,
                    divinationResult = response.xiaoLiuRenResult,
                    toolLogs = response.toolLogs
                )
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        currentCalendar = LunarCalendar.snapshot(),
                        messages = state.messages + botMessage
                    )
                }
            } catch (e: Exception) {
                val errMessage = ChatMessage(
                    isUser = false,
                    text = "请求智谱 GLM 出错：${e.message ?: "未知错误"}\n请检查网络、API Key 或模型名称设置；你也可以点击顶部「即时排盘」使用离线本地排盘。",
                    isError = true
                )
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        messages = state.messages + errMessage
                    )
                }
            }
        }
    }

    fun clearChat() {
        _uiState.update { state ->
            state.copy(
                currentCalendar = LunarCalendar.snapshot(),
                messages = listOf(
                    ChatMessage(
                        isUser = false,
                        text = "对话已清空。你可以随时对我说「今天帮我算一下」。"
                    )
                )
            )
        }
    }
}
