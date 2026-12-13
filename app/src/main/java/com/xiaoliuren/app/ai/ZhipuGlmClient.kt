package com.xiaoliuren.app.ai

import com.xiaoliuren.app.core.XiaoLiuRenResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

data class GlmChatTurn(
    val role: String, // "user" | "assistant"
    val content: String
)

data class GlmAgentResponse(
    val replyText: String,
    val thinkingProcess: String,
    val toolLogs: List<String>,
    val xiaoLiuRenResult: XiaoLiuRenResult?
)

class ZhipuGlmClient {

    private val json = Json { ignoreUnknownKeys = true }
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun chatWithTools(
        settings: GlmSettings,
        history: List<GlmChatTurn>,
        userMessage: String,
        onStatusUpdate: (String) -> Unit = {}
    ): GlmAgentResponse = withContext(Dispatchers.IO) {
        require(settings.apiKey.isNotBlank()) { "请先在右上角「设置」中填入智谱 GLM API Key" }

        val messages = mutableListOf<JsonObject>()
        messages.add(
            buildJsonObject {
                put("role", "system")
                put("content", SYSTEM_PROMPT)
            }
        )
        history.takeLast(8).forEach { turn ->
            messages.add(
                buildJsonObject {
                    put("role", turn.role)
                    put("content", turn.content)
                }
            )
        }
        messages.add(
            buildJsonObject {
                put("role", "user")
                put("content", userMessage)
            }
        )

        val toolsSchema = ToolRegistry.buildToolsSchema()
        val toolLogs = mutableListOf<String>()
        val thinkingBuilder = StringBuilder()
        var latestDivination: XiaoLiuRenResult? = null

        onStatusUpdate("正在连接智谱 ${settings.model} 思考中...")

        repeat(5) { round ->
            val requestBody = buildJsonObject {
                put("model", settings.model)
                put("temperature", 0.3)
                put("messages", JsonArray(messages))
                put("tools", toolsSchema)
                put("tool_choice", "auto")
            }

            val responseJson = executePost(settings, requestBody.toString())
            val choice = responseJson["choices"]?.jsonArray?.firstOrNull()?.jsonObject
                ?: throw IOException("智谱接口返回格式异常：缺少 choices")
            val assistantMsg = choice["message"]?.jsonObject
                ?: throw IOException("智谱接口返回格式异常：缺少 message")

            val reasoning = assistantMsg["reasoning_content"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
            if (reasoning.isNotBlank()) {
                if (thinkingBuilder.isNotEmpty()) thinkingBuilder.appendLine()
                thinkingBuilder.appendLine(reasoning)
            }

            val toolCalls = assistantMsg["tool_calls"]?.jsonArray
            if (toolCalls != null && toolCalls.isNotEmpty()) {
                messages.add(assistantMsg)
                for (callElement in toolCalls) {
                    val callObj = callElement.jsonObject
                    val callId = callObj["id"]?.jsonPrimitive?.contentOrNull.orEmpty()
                    val fnObj = callObj["function"]?.jsonObject ?: continue
                    val fnName = fnObj["name"]?.jsonPrimitive?.contentOrNull.orEmpty()
                    val fnArgs = fnObj["arguments"]?.jsonPrimitive?.contentOrNull.orEmpty()

                    onStatusUpdate("正在调用本地工具：$fnName ...")
                    val output = ToolRegistry.execute(fnName, fnArgs, settings.lateZiRule)
                    toolLogs.add(output.summary)
                    if (thinkingBuilder.isNotEmpty()) thinkingBuilder.appendLine()
                    thinkingBuilder.appendLine("▸ [步骤${round + 1}·本地程序计算] ${output.summary}")
                    if (output.xiaoLiuRenResult != null) {
                        latestDivination = output.xiaoLiuRenResult
                    }

                    messages.add(
                        buildJsonObject {
                            put("role", "tool")
                            put("tool_call_id", callId)
                            put("name", fnName)
                            put("content", output.jsonResult)
                        }
                    )
                }
                onStatusUpdate("本地排盘已完成，AI 正在深度推理与组织建议...")
            } else {
                val content = assistantMsg["content"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
                return@withContext GlmAgentResponse(
                    replyText = content.ifBlank { "已完成排盘，请查看结果。" },
                    thinkingProcess = thinkingBuilder.toString().trim(),
                    toolLogs = toolLogs,
                    xiaoLiuRenResult = latestDivination
                )
            }
        }

        GlmAgentResponse(
            replyText = latestDivination?.toFormattedCardText() ?: "工具调用轮次已达上限，请重试。",
            thinkingProcess = thinkingBuilder.toString().trim(),
            toolLogs = toolLogs,
            xiaoLiuRenResult = latestDivination
        )
    }

    suspend fun testConnection(settings: GlmSettings): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            require(settings.apiKey.isNotBlank()) { "API Key 不能为空" }
            val body = buildJsonObject {
                put("model", settings.model)
                put("max_tokens", 16)
                put("messages", buildJsonArray {
                    add(
                        buildJsonObject {
                            put("role", "user")
                            put("content", "你好，请只回复两个字：正常")
                        }
                    )
                })
            }
            val resp = executePost(settings, body.toString())
            val reply = resp["choices"]?.jsonArray?.firstOrNull()?.jsonObject
                ?.get("message")?.jsonObject
                ?.get("content")?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
            "连接成功（模型 ${settings.model} 返回：${reply.ifBlank { "OK" }}）"
        }
    }

    private fun executePost(settings: GlmSettings, payload: String): JsonObject {
        val request = Request.Builder()
            .url(settings.baseUrl)
            .addHeader("Authorization", "Bearer ${settings.apiKey}")
            .addHeader("Content-Type", "application/json")
            .post(payload.toRequestBody(jsonMediaType))
            .build()

        httpClient.newCall(request).execute().use { response ->
            val raw = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                val errMsg = runCatching {
                    val obj = json.parseToJsonElement(raw).jsonObject
                    obj["error"]?.jsonObject?.get("message")?.jsonPrimitive?.contentOrNull
                }.getOrNull()
                throw IOException("智谱 API 请求失败 (HTTP ${response.code}): ${errMsg ?: raw.take(240)}")
            }
            return json.parseToJsonElement(raw).jsonObject
        }
    }

    companion object {
        private val SYSTEM_PROMPT = """
你是「小六壬与《玉匣记》私人顾问」，擅长结合传统小六壬（《李淳风六壬时课》）与《绘图全本玉匣记》择日体系，为用户具体生活与工作场景提供清晰、接地气、温和的行动建议。

【严禁幻觉与必须调用工具原则】
1. 凡是涉及当前时间、农历、晚子时换日、今日排盘、全天十二时辰或择日方位的问题，必须先调用 `calculate_xiaoliuren`（及必要时 `get_current_datetime_and_calendar`）。
2. 如用户问眼跳、耳热、耳鸣、嚏喷、心惊、鹊噪、面热等兆头，必须调用 `lookup_yuxiaji_omen` 查阅《玉匣记》卷四原文。
3. 严禁自行推算农历、时辰、宫位、应期或黄历神煞！所有卦路、十二时辰时宫、应期真实日期、方位与《玉匣记》数据必须严格采用工具返回值。

【回复规范】
- 首页已经展示完整排盘卡，你在对话里不要机械重复一大堆模板数据，直接围绕用户的问题给清晰、直奔主题、接地气的回答！
- 提到「坤方」「巽方」「应期」等传统术语时，顺带用括号给出大白话（如「坤方（西南方）」）。
- 结构建议：先一句话亮出核心结论，再分点给出黄金时段/避坑提醒/具体行动建议，语言温和自然。
        """.trimIndent()
    }
}
