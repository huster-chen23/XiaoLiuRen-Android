package com.xiaoliuren.app.ai

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.UUID

@Serializable
data class PersistedChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val thinkingProcess: String = "",
    val toolLogs: List<String> = emptyList(),
    val isError: Boolean = false,
    val refGuaLu: String = "",
    val refDateText: String = ""
)

@Serializable
data class SavedDivinationRecord(
    val id: String = UUID.randomUUID().toString(),
    val createdAtText: String,
    val methodLabel: String, // e.g. "报数起卦(3,5,7)" or "每日时间盘"
    val question: String,
    val guaLu: String,
    val verdict: String,
    val directionHint: String,
    val responseSummary: String,
    val verificationStatus: String = "待验", // 待验 / 已应验 / 未应验
    val userNote: String = ""
)

/**
 * Local JSON file persistence for AI chat conversations and saved XiaoLiuRen divination logs.
 */
class HistoryRepository(private val baseDir: File) {

    constructor(context: Context) : this(context.filesDir)

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = false
    }

    private val chatFile: File get() = File(baseDir, "chat_history_v1.json")
    private val divinationFile: File get() = File(baseDir, "divination_history_v1.json")

    fun loadChatMessages(): List<PersistedChatMessage> = runCatching {
        if (!chatFile.exists()) return emptyList()
        json.decodeFromString<List<PersistedChatMessage>>(chatFile.readText(Charsets.UTF_8))
    }.getOrDefault(emptyList())

    fun saveChatMessages(messages: List<PersistedChatMessage>) {
        runCatching {
            val trimmed = messages.takeLast(80)
            chatFile.writeText(json.encodeToString(trimmed), Charsets.UTF_8)
        }
    }

    fun clearChatMessages() {
        runCatching {
            if (chatFile.exists()) chatFile.delete()
        }
    }

    fun loadDivinations(): List<SavedDivinationRecord> = runCatching {
        if (!divinationFile.exists()) return emptyList()
        json.decodeFromString<List<SavedDivinationRecord>>(divinationFile.readText(Charsets.UTF_8))
    }.getOrDefault(emptyList())

    fun saveDivinations(records: List<SavedDivinationRecord>) {
        runCatching {
            divinationFile.writeText(json.encodeToString(records.take(200)), Charsets.UTF_8)
        }
    }

    fun addDivination(record: SavedDivinationRecord): List<SavedDivinationRecord> {
        val updated = listOf(record) + loadDivinations()
        saveDivinations(updated)
        return updated
    }

    fun updateVerification(id: String, status: String, note: String): List<SavedDivinationRecord> {
        val updated = loadDivinations().map {
            if (it.id == id) it.copy(verificationStatus = status, userNote = note) else it
        }
        saveDivinations(updated)
        return updated
    }

    fun deleteDivination(id: String): List<SavedDivinationRecord> {
        val updated = loadDivinations().filterNot { it.id == id }
        saveDivinations(updated)
        return updated
    }
}
