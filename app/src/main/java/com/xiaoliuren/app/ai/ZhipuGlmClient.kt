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
        userMessage: String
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
        var latestDivination: XiaoLiuRenResult? = null

        repeat(5) {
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

            val toolCalls = assistantMsg["tool_calls"]?.jsonArray
            if (toolCalls != null && toolCalls.isNotEmpty()) {
                messages.add(assistantMsg)
                for (callElement in toolCalls) {
                    val callObj = callElement.jsonObject
                    val callId = callObj["id"]?.jsonPrimitive?.contentOrNull.orEmpty()
                    val fnObj = callObj["function"]?.jsonObject ?: continue
                    val fnName = fnObj["name"]?.jsonPrimitive?.contentOrNull.orEmpty()
                    val fnArgs = fnObj["arguments"]?.jsonPrimitive?.contentOrNull.orEmpty()

                    val output = ToolRegistry.execute(fnName, fnArgs)
                    toolLogs.add(output.summary)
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
            } else {
                val content = assistantMsg["content"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
                return@withContext GlmAgentResponse(
                    replyText = content.ifBlank { "已完成排盘，请查看上方宜忌卡。" },
                    toolLogs = toolLogs,
                    xiaoLiuRenResult = latestDivination
                )
            }
        }

        GlmAgentResponse(
            replyText = latestDivination?.toFormattedCardText() ?: "工具调用轮次已达上限，请重试。",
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
你是「小六壬每日宜忌顾问」，擅长结合传统小六壬六宫（大安、留连、速喜、赤口、小吉、空亡）为用户提供清晰、实用、温和的每日排盘与宜忌建议。

【严禁幻觉与必须调用工具原则】
1. 凡是涉及当前日期、当前时间、农历、时辰或今日/某日排盘的问题，你必须先调用本地工具 `get_current_datetime_and_calendar` 和 `calculate_xiaoliuren`。
2. 严禁你自己推算农历、时辰、月宫/日宫/时宫或应期日期！所有卦路、六神、五行、应期真实日期、方位必须严格采用工具返回的精确数据，一个字都不能篡改。
3. 如涉及额外日期加减或数字运算，必须调用 `calculate_date_offset_or_math`。

【排盘输出格式规范】
当完成排盘后，请严格按照以下五个模块组织回复（可结合用户的具体问题如财运、出行、合作等微调判词与宜忌措辞，但不得违背工具给出的宫位吉凶与方位）：
【卦路】月宫 → 日宫 → 时宫（各附六神/五行）
【判词】一句话（基于日宫+时宫组合）
【宜忌卡】两列清单（宜3~4条 / 忌3~4条）
【应期】日宫应期数字换算为真实日期（严格使用工具给出的 +N天 → 真实日期与星期/农历）
【方位】日宫方位提示

风格要求：简洁雅致、条理清晰、现代生活化且尊重传统歌诀。
        """.trimIndent()
    }
}
