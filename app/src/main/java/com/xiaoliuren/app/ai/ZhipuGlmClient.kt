package com.xiaoliuren.app.ai

import com.xiaoliuren.app.core.FengShuiEngine
import com.xiaoliuren.app.core.LunarCalendar
import com.xiaoliuren.app.core.XiaoLiuRenLiunianEngine
import com.xiaoliuren.app.core.XiaoLiuRenResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.time.LocalDate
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
        onStatusUpdate: (String) -> Unit = {},
        onThinkingUpdate: (String) -> Unit = {},
        onContentUpdate: (String) -> Unit = {}
    ): GlmAgentResponse = withContext(Dispatchers.IO) {
        require(settings.apiKey.isNotBlank()) { "请先在右上角「设置」中填入智谱 GLM API Key" }

        val profileSection = if (settings.userProfile.enabled) {
            val p = settings.userProfile
            val nowLunar = LunarCalendar.toLunar(LocalDate.now())
            val liunian = XiaoLiuRenLiunianEngine.calculate(
                birthLunarYear = p.birthYear,
                birthLunarMonth = p.birthLunarMonth,
                birthLunarDay = p.birthLunarDay,
                birthShichen = p.birthShichen,
                isMale = p.isMale,
                targetLunarYear = nowLunar.year,
                currentLunarYear = nowLunar.year,
                currentLunarMonth = nowLunar.month
            )
            val house = FengShuiEngine.HOUSE_TYPES[p.houseIndex.coerceIn(0, 7)]
            "\n\n【用户已启用的本命档案（可自然结合回答）】\n" +
                "- 出生：${p.birthYear}年农历${p.birthLunarMonth}月${LunarCalendar.formatLunarDay(p.birthLunarDay)}（${if (p.isMale) "男" else "女"} · 属${p.zodiacName} · 虚岁${liunian.activeYear.virtualAge}岁）\n" +
                "- 命宫与今年双轨流年：小六壬月宫本命「${liunian.lifePalace.displayName}」 → 今年流年「${liunian.activeYear.palace.displayName}」 × 九曜「${liunian.activeYear.nineStar.name}」（${liunian.activeYear.synergyTag}）\n" +
                "- 卷三生年命卦：${liunian.eastWestGua.groupName}（${liunian.eastWestGua.trigram}） · 现居房屋坐向：$house"
        } else {
            ""
        }

        val messages = mutableListOf<JsonObject>()
        messages.add(
            buildJsonObject {
                put("role", "system")
                put("content", SYSTEM_PROMPT + profileSection)
            }
        )
        history.takeLast(10).forEach { turn ->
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

        onStatusUpdate("正在连接智谱 ${settings.model} 流式思考中...")

        repeat(5) { round ->
            val requestBody = buildJsonObject {
                put("model", settings.model)
                put("temperature", 0.3)
                put("stream", true)
                put("messages", JsonArray(messages))
                put("tools", toolsSchema)
                put("tool_choice", "auto")
            }

            val streamResult = executeStreamingPost(
                settings = settings,
                payload = requestBody.toString(),
                onReasoningDelta = { delta ->
                    thinkingBuilder.append(delta)
                    onThinkingUpdate(thinkingBuilder.toString().trim())
                },
                onContentDelta = { fullRoundContent ->
                    onContentUpdate(fullRoundContent)
                }
            )

            if (streamResult.toolCalls.isNotEmpty()) {
                // Append assistant message containing tool_calls to conversation history
                messages.add(
                    buildJsonObject {
                        put("role", "assistant")
                        put("content", streamResult.content)
                        putJsonArray("tool_calls") {
                            streamResult.toolCalls.forEach { tc ->
                                add(
                                    buildJsonObject {
                                        put("id", tc.id)
                                        put("type", "function")
                                        putJsonObject("function") {
                                            put("name", tc.name)
                                            put("arguments", tc.arguments)
                                        }
                                    }
                                )
                            }
                        }
                    }
                )

                for (tc in streamResult.toolCalls) {
                    onStatusUpdate("正在调用本地工具：${tc.name} ...")
                    val output = ToolRegistry.execute(tc.name, tc.arguments, settings.lateZiRule)
                    toolLogs.add(output.summary)
                    if (thinkingBuilder.isNotEmpty() && !thinkingBuilder.endsWith("\n")) {
                        thinkingBuilder.appendLine()
                    }
                    thinkingBuilder.appendLine("▸ [步骤${round + 1}·本地程序计算] ${output.summary}")
                    onThinkingUpdate(thinkingBuilder.toString().trim())
                    if (output.xiaoLiuRenResult != null) {
                        latestDivination = output.xiaoLiuRenResult
                    }

                    messages.add(
                        buildJsonObject {
                            put("role", "tool")
                            put("tool_call_id", tc.id)
                            put("name", tc.name)
                            put("content", output.jsonResult)
                        }
                    )
                }
                onStatusUpdate("本地原典计算完毕，AI 正在实时生成解读...")
            } else {
                val finalContent = streamResult.content.trim()
                return@withContext GlmAgentResponse(
                    replyText = finalContent.ifBlank { "已完成排盘，请查看结果。" },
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

    private data class AccumulatedToolCall(
        var id: String = "",
        var name: String = "",
        val argsBuilder: StringBuilder = StringBuilder()
    ) {
        val arguments: String get() = argsBuilder.toString()
    }

    private data class StreamRoundResult(
        val content: String,
        val toolCalls: List<AccumulatedToolCall>
    )

    private fun executeStreamingPost(
        settings: GlmSettings,
        payload: String,
        onReasoningDelta: (String) -> Unit,
        onContentDelta: (String) -> Unit
    ): StreamRoundResult {
        val request = Request.Builder()
            .url(settings.baseUrl)
            .addHeader("Authorization", "Bearer ${settings.apiKey}")
            .addHeader("Content-Type", "application/json")
            .addHeader("Accept", "text/event-stream")
            .post(payload.toRequestBody(jsonMediaType))
            .build()

        val contentBuilder = StringBuilder()
        val toolCallMap = linkedMapOf<Int, AccumulatedToolCall>()

        httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                val raw = response.body?.string().orEmpty()
                val errMsg = runCatching {
                    val obj = json.parseToJsonElement(raw).jsonObject
                    obj["error"]?.jsonObject?.get("message")?.jsonPrimitive?.contentOrNull
                }.getOrNull()
                throw IOException("智谱 API 请求失败 (HTTP ${response.code}): ${errMsg ?: raw.take(240)}")
            }

            val body = response.body ?: throw IOException("智谱流式响应为空")
            val contentType = response.header("Content-Type").orEmpty()

            // Graceful fallback if an OpenAI-compatible proxy returns plain non-SSE JSON
            if (contentType.contains("application/json") && !contentType.contains("event-stream")) {
                val raw = body.string()
                val obj = json.parseToJsonElement(raw).jsonObject
                val msg = obj["choices"]?.jsonArray?.firstOrNull()?.jsonObject?.get("message")?.jsonObject
                val reasoning = msg?.get("reasoning_content")?.jsonPrimitive?.contentOrNull.orEmpty()
                if (reasoning.isNotEmpty()) onReasoningDelta(reasoning)
                val c = msg?.get("content")?.jsonPrimitive?.contentOrNull.orEmpty()
                if (c.isNotEmpty()) {
                    contentBuilder.append(c)
                    onContentDelta(contentBuilder.toString())
                }
                msg?.get("tool_calls")?.jsonArray?.forEachIndexed { idx, el ->
                    val tcObj = el.jsonObject
                    val fn = tcObj["function"]?.jsonObject
                    toolCallMap[idx] = AccumulatedToolCall(
                        id = tcObj["id"]?.jsonPrimitive?.contentOrNull.orEmpty(),
                        name = fn?.get("name")?.jsonPrimitive?.contentOrNull.orEmpty(),
                        argsBuilder = StringBuilder(fn?.get("arguments")?.jsonPrimitive?.contentOrNull.orEmpty())
                    )
                }
                return StreamRoundResult(contentBuilder.toString(), toolCallMap.values.toList())
            }

            body.source().let { source ->
                while (!source.exhausted()) {
                    val line = source.readUtf8Line() ?: break
                    val trimmed = line.trim()
                    if (!trimmed.startsWith("data:")) continue
                    val dataPayload = trimmed.removePrefix("data:").trim()
                    if (dataPayload.isEmpty() || dataPayload == "[DONE]") continue

                    val chunkObj = runCatching {
                        json.parseToJsonElement(dataPayload).jsonObject
                    }.getOrNull() ?: continue

                    val delta = chunkObj["choices"]?.jsonArray?.firstOrNull()?.jsonObject
                        ?.get("delta")?.jsonObject ?: continue

                    val rDelta = delta["reasoning_content"]?.jsonPrimitive?.contentOrNull.orEmpty()
                    if (rDelta.isNotEmpty()) {
                        onReasoningDelta(rDelta)
                    }

                    val cDelta = delta["content"]?.jsonPrimitive?.contentOrNull.orEmpty()
                    if (cDelta.isNotEmpty()) {
                        contentBuilder.append(cDelta)
                        onContentDelta(contentBuilder.toString())
                    }

                    val tcDeltas = delta["tool_calls"]?.jsonArray
                    if (tcDeltas != null) {
                        for (tcEl in tcDeltas) {
                            val tcObj = tcEl.jsonObject
                            val idx = tcObj["index"]?.jsonPrimitive?.intOrNull ?: toolCallMap.size
                            val acc = toolCallMap.getOrPut(idx) { AccumulatedToolCall() }
                            tcObj["id"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }?.let { acc.id = it }
                            val fn = tcObj["function"]?.jsonObject
                            fn?.get("name")?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }?.let { acc.name += it }
                            fn?.get("arguments")?.jsonPrimitive?.contentOrNull?.let { acc.argsBuilder.append(it) }
                        }
                    }
                }
            }
        }

        return StreamRoundResult(
            content = contentBuilder.toString(),
            toolCalls = toolCallMap.values.filter { it.name.isNotBlank() }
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
你已完整接入本地《绘图全本玉匣记》四卷257页338节全本知识库与小六壬确定性计算器，遇到任何问题必须优先调用对应本地工具：
1. 今日排盘、十二时辰、吉时、方位、冲煞、人神、太白/鹤神游方、黄历神煞 → 调用 `calculate_xiaoliuren`（及 `get_current_datetime_and_calendar`）。
2. 用户随口报三个数字起卦问事 → 调用 `divinate_by_numbers`。
3. 挑好日子（18类大事 + 可按用户生肖避冲煞） → 调用 `find_auspicious_days`。
4. 眼跳/耳热/耳鸣/嚏喷/心惊/鹊噪/面热/肉颤/衣留/犬嚎/釜鸣/火逸 → 调用 `lookup_yuxiaji_omen`。
5. 解梦（957条全本）、小六壬命宫流年与12流月+东四西四命宫（`liunian`）、九曜星君流年、属相配婚与不将吉日/禁婚年/周堂图、八宅游年与洛书紫白九星、二十四节气七十二候、55道道家符箓文献、全60甲子《地母经》、诸葛武侯出行图（`zhuge_travel`）、卷二11项冷门深煞体检（`deep_spirits`，均支持传 `date` 查任意日期） → 调用 `query_yuxiaji_knowledge`。
6. 凡涉及书内其他任何典籍条文（如155条诸佛神圣圣诞、准提十斋日、金符经、二十八宿占风雨、造作魇昧、行船龙神会日等） → 必须调用 `search_yuxiaji_fulltext` 检索全书，必要时再调用 `read_yuxiaji_chapter` 精读原文！
7. 严禁自行编造原典条文或心算农历/吉日！涉及疾病或健康问题时，务必提醒用户科学就医。

【回复规范】
- 首页已经展示完整排盘卡，你在对话里不要机械重复一大堆模板数据，直接围绕用户的问题给清晰、直奔主题、接地气的回答！
- 提到「坤方」「巽方」「应期」等传统术语时，顺带用括号给出大白话（如「坤方（西南方）」）。
- 结构建议：先一句话亮出核心结论，再分点给出黄金时段/避坑提醒/具体行动建议，语言温和自然。
        """.trimIndent()
    }
}
