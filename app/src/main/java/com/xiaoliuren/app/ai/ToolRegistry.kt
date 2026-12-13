package com.xiaoliuren.app.ai

import com.xiaoliuren.app.core.LateZiRule
import com.xiaoliuren.app.core.LunarCalendar
import com.xiaoliuren.app.core.OmenCategory
import com.xiaoliuren.app.core.Palace
import com.xiaoliuren.app.core.XiaoLiuRenCalculator
import com.xiaoliuren.app.core.XiaoLiuRenResult
import com.xiaoliuren.app.core.YuXiaJiEngine
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject
import java.time.LocalDate
import java.time.LocalDateTime

data class ToolExecutionOutput(
    val toolName: String,
    val summary: String,
    val jsonResult: String,
    val xiaoLiuRenResult: XiaoLiuRenResult? = null
)

object ToolRegistry {

    private val json = Json { ignoreUnknownKeys = true }

    const val TOOL_GET_CALENDAR = "get_current_datetime_and_calendar"
    const val TOOL_CALC_XIAOLIUREN = "calculate_xiaoliuren"
    const val TOOL_CALC_MATH_DATE = "calculate_date_offset_or_math"
    const val TOOL_LOOKUP_OMEN = "lookup_yuxiaji_omen"

    fun buildToolsSchema(): JsonArray = buildJsonArray {
        add(
            buildJsonObject {
                put("type", "function")
                putJsonObject("function") {
                    put("name", TOOL_GET_CALENDAR)
                    put(
                        "description",
                        "查询当前设备的精确公历日期、时间、星期、对应农历年月日（含干支、生肖、闰月）以及当前十二时辰与时辰序号。也可传入指定公历日期(YYYY-MM-DD)和小时(0-23)查询日历。"
                    )
                    putJsonObject("parameters") {
                        put("type", "object")
                        putJsonObject("properties") {
                            putJsonObject("solar_date") {
                                put("type", "string")
                                put("description", "可选，公历日期，格式 YYYY-MM-DD，不传则使用今天")
                            }
                            putJsonObject("hour") {
                                put("type", "integer")
                                put("description", "可选，24小时制小时数 0~23，不传则使用当前小时")
                            }
                        }
                    }
                }
            }
        )
        add(
            buildJsonObject {
                put("type", "function")
                putJsonObject("function") {
                    put("name", TOOL_CALC_XIAOLIUREN)
                    put(
                        "description",
                        "小六壬确定性排盘计算器。使用本地程序精确计算月宫、日宫、时宫（含六神、五行、性格定位、8句歌诀）、日宫应期数字换算后的真实公历/农历日期、日宫方位以及日宫+时宫判词与宜忌参考。不传任何参数时默认按当前时间排盘。"
                    )
                    putJsonObject("parameters") {
                        put("type", "object")
                        putJsonObject("properties") {
                            putJsonObject("solar_date") {
                                put("type", "string")
                                put("description", "可选，公历日期 YYYY-MM-DD，默认今天")
                            }
                            putJsonObject("hour") {
                                put("type", "integer")
                                put("description", "可选，24小时制小时数 0~23，默认当前小时")
                            }
                            putJsonObject("lunar_month") {
                                put("type", "integer")
                                put("description", "可选，直接指定农历月份 1~12")
                            }
                            putJsonObject("lunar_day") {
                                put("type", "integer")
                                put("description", "可选，直接指定农历日期 1~30")
                            }
                            putJsonObject("shichen_number") {
                                put("type", "integer")
                                put("description", "可选，直接指定时辰序号 1~12（子=1,丑=2,...,亥=12）")
                            }
                        }
                    }
                }
            }
        )
        add(
            buildJsonObject {
                put("type", "function")
                putJsonObject("function") {
                    put("name", TOOL_CALC_MATH_DATE)
                    put(
                        "description",
                        "确定性日期加减与算术计算器。可计算基准日期加减天数后的真实公历/农历日期，或计算四则运算表达式，避免心算误差。"
                    )
                    putJsonObject("parameters") {
                        put("type", "object")
                        putJsonObject("properties") {
                            putJsonObject("base_date") {
                                put("type", "string")
                                put("description", "可选，基准公历日期 YYYY-MM-DD，默认今天")
                            }
                            putJsonObject("offset_days") {
                                put("type", "integer")
                                put("description", "可选，加减天数（正数往后，负数往前）")
                            }
                            putJsonObject("expression") {
                                put("type", "string")
                                put("description", "可选，四则运算表达式，例如 (11 + 5 - 1) % 6")
                            }
                        }
                    }
                }
            }
        )
        add(
            buildJsonObject {
                put("type", "function")
                putJsonObject("function") {
                    put("name", TOOL_LOOKUP_OMEN)
                    put(
                        "description",
                        "查询《玉匣记》卷四十二时辰生活杂占原典：眼跳、耳热、耳鸣、嚏喷、心惊、鹊噪、面热。不传时辰默认查当前时辰。"
                    )
                    putJsonObject("parameters") {
                        put("type", "object")
                        putJsonObject("properties") {
                            putJsonObject("category") {
                                put("type", "string")
                                put("description", "杂占类型：眼跳/耳热/耳鸣/嚏喷/心惊/鹊噪/面热")
                            }
                            putJsonObject("shichen_number") {
                                put("type", "integer")
                                put("description", "可选，时辰序号 1~12（子=1..亥=12），默认当前时辰")
                            }
                        }
                    }
                }
            }
        )
    }

    fun execute(
        toolName: String,
        argumentsJson: String,
        lateZiRule: LateZiRule = LateZiRule.TRADITIONAL_23,
        nowProvider: () -> LocalDateTime = { LocalDateTime.now() }
    ): ToolExecutionOutput {
        val args = runCatching {
            if (argumentsJson.isBlank()) JsonObject(emptyMap())
            else json.parseToJsonElement(argumentsJson) as? JsonObject ?: JsonObject(emptyMap())
        }.getOrElse { JsonObject(emptyMap()) }

        return when (toolName) {
            TOOL_GET_CALENDAR -> executeGetCalendar(args, nowProvider(), lateZiRule)
            TOOL_CALC_XIAOLIUREN -> executeCalculateXiaoLiuRen(args, nowProvider(), lateZiRule)
            TOOL_CALC_MATH_DATE -> executeMathOrDate(args, nowProvider())
            TOOL_LOOKUP_OMEN -> executeLookupOmen(args, nowProvider())
            else -> ToolExecutionOutput(
                toolName = toolName,
                summary = "未知工具: $toolName",
                jsonResult = buildJsonObject { put("error", "Unknown tool: $toolName") }.toString()
            )
        }
    }

    private fun executeGetCalendar(
        args: JsonObject,
        now: LocalDateTime,
        lateZiRule: LateZiRule
    ): ToolExecutionOutput {
        val targetDateTime = resolveDateTime(args, now)
        val snap = LunarCalendar.snapshot(targetDateTime, lateZiRule)
        val resultObj = buildJsonObject {
            put("civil_solar_date", snap.solarDateText)
            put("effective_solar_date", snap.effectiveSolarDateText)
            put("solar_time", snap.solarTimeText)
            put("weekday", snap.effectiveWeekdayText)
            put("civil_lunar_short", snap.civilLunarDate.shortText)
            put("lunar_full", snap.lunarDate.fullText)
            put("lunar_year", snap.lunarDate.year)
            put("lunar_month", snap.lunarDate.month)
            put("lunar_day", snap.lunarDate.day)
            put("day_gan_zhi", snap.dayGanZhi.text)
            put("day_nayin", snap.dayGanZhi.naYin)
            put("shichen_name", snap.shichen.name)
            put("shichen_number", snap.shichen.number)
            put("shichen_range", snap.shichen.rangeText)
            put("is_late_zi_hour", snap.isLateZiHour)
            put("late_zi_rule", snap.lateZiRule.title)
            if (!snap.lateZiNotice.isNullOrBlank()) {
                put("late_zi_notice", snap.lateZiNotice)
            }
        }
        return ToolExecutionOutput(
            toolName = TOOL_GET_CALENDAR,
            summary = "查询日历：${snap.effectiveSolarDateText} ${snap.effectiveWeekdayText} · ${snap.lunarDate.shortText}（${snap.dayGanZhi.text}日）${snap.shichen.name}",
            jsonResult = resultObj.toString()
        )
    }

    private fun executeCalculateXiaoLiuRen(
        args: JsonObject,
        now: LocalDateTime,
        lateZiRule: LateZiRule
    ): ToolExecutionOutput {
        val targetDateTime = resolveDateTime(args, now)
        val snap = LunarCalendar.snapshot(targetDateTime, lateZiRule)

        val lunarMonth = args["lunar_month"]?.jsonPrimitive?.intOrNull
        val lunarDay = args["lunar_day"]?.jsonPrimitive?.intOrNull
        val shichenNumber = args["shichen_number"]?.jsonPrimitive?.intOrNull

        val result = if (lunarMonth != null && lunarDay != null && shichenNumber != null) {
            XiaoLiuRenCalculator.calculateFromLunar(
                snapshot = snap,
                lunarMonth = lunarMonth.coerceIn(1, 12),
                lunarDay = lunarDay.coerceIn(1, 30),
                shichenNumber = shichenNumber.coerceIn(1, 12)
            )
        } else {
            XiaoLiuRenCalculator.calculate(targetDateTime, lateZiRule)
        }

        val yxj = result.yuXiaJi
        val resultObj = buildJsonObject {
            put("civil_solar_date", result.snapshot.solarDateText)
            put("effective_solar_date", result.snapshot.effectiveSolarDateText)
            put("solar_time", result.snapshot.solarTimeText)
            put("weekday", result.snapshot.effectiveWeekdayText)
            put("lunar_date", result.snapshot.lunarDate.fullText)
            put("day_gan_zhi", "${yxj.dayGanZhi.text}（${yxj.dayGanZhi.naYin}）")
            put("shichen", "${result.snapshot.shichen.name}(第${result.snapshot.shichen.number}时辰)")
            put("is_late_zi_hour", result.snapshot.isLateZiHour)
            if (!result.snapshot.lateZiNotice.isNullOrBlank()) {
                put("late_zi_notice", result.snapshot.lateZiNotice)
            }
            put("gua_lu", result.guaLuText)
            put("month_palace", palaceToJson(result.monthPalace))
            put("day_palace", palaceToJson(result.dayPalace))
            put("hour_palace", palaceToJson(result.hourPalace))
            put("five_element_relation", result.fiveElementRelation)
            put("reference_verdict", result.verdict)
            putJsonArray("reference_suitable") {
                result.suitableList.forEach { add(JsonPrimitive(it)) }
            }
            putJsonArray("reference_avoid") {
                result.avoidList.forEach { add(JsonPrimitive(it)) }
            }
            put("shichen_table_markdown", result.toShichenTableMarkdown())
            putJsonArray("hourly_schedule") {
                result.hourlySchedule.forEach { row ->
                    add(
                        buildJsonObject {
                            put("shichen", row.shichen.branch)
                            put("time_range", row.shichen.shortRange)
                            put("palace", row.palace.displayName)
                            put("six_god_and_response", row.sixGodAndResponse)
                            put("huang_dao_god", row.huangDao.godName)
                            put("is_huang_dao", row.huangDao.isAuspicious)
                            put("is_current", row.isCurrent)
                            put("star_level", row.starLevel)
                            put("suitable", row.conciseSuitable)
                            put("avoid", row.conciseAvoid)
                        }
                    )
                }
            }
            put("response_numbers_text", result.dayPalace.responseNumbersText)
            putJsonArray("response_dates") {
                result.responseDates.forEach { entry ->
                    add(
                        buildJsonObject {
                            put("offset_days", entry.offsetDays)
                            put("solar_date", entry.solarDateText)
                            put("weekday", entry.weekdayText)
                            put("lunar_date", entry.lunarShortText)
                            put("display", entry.displayText)
                        }
                    )
                }
            }
            put("direction_hint", result.directionHint)
            putJsonObject("yu_xia_ji") {
                put("wealth_god_direction", yxj.directions.wealthGod)
                put("joy_god_direction", yxj.directions.joyGod)
                put("fortune_god_direction", yxj.directions.fortuneGod)
                put("avoid_ghost_direction", yxj.directions.avoidGhost)
                put("jian_chu", "${yxj.jianChu.name}（${yxj.jianChu.summary}）")
                put("mansion", "${yxj.mansion.name}（${if (yxj.mansion.isAuspicious) "吉" else "凶"} · ${yxj.mansion.poemCouple}）")
                put("peng_zu", yxj.pengZuFull)
                putJsonArray("auspicious_tags") {
                    yxj.auspiciousTags.forEach { add(JsonPrimitive(it)) }
                }
                putJsonArray("taboo_warnings") {
                    yxj.tabooWarnings.forEach { add(JsonPrimitive(it)) }
                }
            }
        }

        return ToolExecutionOutput(
            toolName = TOOL_CALC_XIAOLIUREN,
            summary = "程序排盘完成（含全天12时辰与玉匣记择日）：${result.guaLuText}",
            jsonResult = resultObj.toString(),
            xiaoLiuRenResult = result
        )
    }

    private fun executeLookupOmen(args: JsonObject, now: LocalDateTime): ToolExecutionOutput {
        val rawCat = args["category"]?.jsonPrimitive?.content.orEmpty()
        val category = when {
            rawCat.contains("眼") -> OmenCategory.EYE_TWITCH
            rawCat.contains("耳热") || rawCat.contains("烫") -> OmenCategory.EAR_HEAT
            rawCat.contains("耳鸣") || rawCat.contains("鸣") -> OmenCategory.EAR_RING
            rawCat.contains("嚏") || rawCat.contains("喷嚏") -> OmenCategory.SNEEZE
            rawCat.contains("心") -> OmenCategory.HEART_STARTLE
            rawCat.contains("鹊") || rawCat.contains("鸟") -> OmenCategory.MAGPIE
            rawCat.contains("面") || rawCat.contains("脸") -> OmenCategory.FACE_HEAT
            else -> OmenCategory.EYE_TWITCH
        }
        val scNum = args["shichen_number"]?.jsonPrimitive?.intOrNull ?: LunarCalendar.getShichen(now.hour).number
        val sc = LunarCalendar.getShichenByNumber(scNum)
        val entry = YuXiaJiEngine.lookupOmenEntry(category, sc.number)
        val obj = buildJsonObject {
            put("category", category.title)
            put("shichen", "${sc.name}（${sc.rangeText}）")
            put("original_text", entry.original)
            put("plain_note", entry.plainNote)
            put("source", "《绘图全本玉匣记·卷四》")
        }
        return ToolExecutionOutput(
            toolName = TOOL_LOOKUP_OMEN,
            summary = "查《玉匣记·${category.title}》${sc.name}：${entry.original}",
            jsonResult = obj.toString()
        )
    }

    private fun executeMathOrDate(args: JsonObject, now: LocalDateTime): ToolExecutionOutput {
        val baseDateStr = args["base_date"]?.jsonPrimitive?.content
        val offsetDays = args["offset_days"]?.jsonPrimitive?.intOrNull
        val expression = args["expression"]?.jsonPrimitive?.content

        val obj = buildJsonObject {
            if (offsetDays != null) {
                val baseDate = runCatching {
                    if (!baseDateStr.isNullOrBlank()) LocalDate.parse(baseDateStr) else now.toLocalDate()
                }.getOrElse { now.toLocalDate() }
                val target = baseDate.plusDays(offsetDays.toLong())
                val lunar = LunarCalendar.toLunar(target)
                put("base_date", baseDate.toString())
                put("offset_days", offsetDays)
                put("target_solar_date", target.toString())
                put("target_weekday", LunarCalendar.weekdayText(target.dayOfWeek))
                put("target_lunar_date", lunar.fullText)
            }
            if (!expression.isNullOrBlank()) {
                val evaluated = runCatching { SafeExpressionEvaluator.evaluate(expression) }
                if (evaluated.isSuccess) {
                    val value = evaluated.getOrThrow()
                    put("expression", expression)
                    put("result", if (value % 1.0 == 0.0) value.toLong().toString() else value.toString())
                } else {
                    put("expression_error", evaluated.exceptionOrNull()?.message ?: "无法解析表达式")
                }
            }
        }
        return ToolExecutionOutput(
            toolName = TOOL_CALC_MATH_DATE,
            summary = "程序计算器执行完成",
            jsonResult = obj.toString()
        )
    }

    private fun resolveDateTime(args: JsonObject, now: LocalDateTime): LocalDateTime {
        val dateStr = args["solar_date"]?.jsonPrimitive?.content
        val hour = args["hour"]?.jsonPrimitive?.intOrNull
        val date = runCatching {
            if (!dateStr.isNullOrBlank()) LocalDate.parse(dateStr) else now.toLocalDate()
        }.getOrElse { now.toLocalDate() }
        return if (hour != null) {
            date.atTime(hour.coerceIn(0, 23), 0, 0)
        } else if (!dateStr.isNullOrBlank()) {
            date.atTime(now.hour, now.minute, now.second)
        } else {
            now
        }
    }

    private fun palaceToJson(palace: Palace): JsonObject = buildJsonObject {
        put("name", palace.displayName)
        put("five_element", palace.fiveElement)
        put("six_god", palace.sixGod)
        put("nature", palace.nature)
        put("response_numbers", palace.responseNumbersText)
        put("direction", palace.direction)
        put("poem", palace.poemJoined)
    }
}

/**
 * Simple recursive-descent evaluator for +, -, *, /, %, and parentheses.
 */
object SafeExpressionEvaluator {
    fun evaluate(input: String): Double {
        val tokens = tokenize(input)
        val parser = Parser(tokens)
        val result = parser.parseExpression()
        require(parser.isAtEnd()) { "存在多余字符: ${parser.peek()}" }
        return result
    }

    private class Parser(private val tokens: List<String>) {
        private var pos = 0

        fun isAtEnd(): Boolean = pos == tokens.size
        fun peek(): String = tokens[pos]

        fun parseExpression(): Double {
            var left = parseTerm()
            while (pos < tokens.size && (tokens[pos] == "+" || tokens[pos] == "-")) {
                val op = tokens[pos++]
                val right = parseTerm()
                left = if (op == "+") left + right else left - right
            }
            return left
        }

        private fun parseTerm(): Double {
            var left = parseFactor()
            while (pos < tokens.size && (tokens[pos] == "*" || tokens[pos] == "/" || tokens[pos] == "%")) {
                val op = tokens[pos++]
                val right = parseFactor()
                left = when (op) {
                    "*" -> left * right
                    "/" -> {
                        require(right != 0.0) { "除数不能为 0" }
                        left / right
                    }
                    else -> {
                        require(right != 0.0) { "取模除数不能为 0" }
                        left % right
                    }
                }
            }
            return left
        }

        private fun parseFactor(): Double {
            if (pos >= tokens.size) throw IllegalArgumentException("表达式不完整")
            val tok = tokens[pos]
            if (tok == "+") {
                pos++
                return parseFactor()
            }
            if (tok == "-") {
                pos++
                return -parseFactor()
            }
            if (tok == "(") {
                pos++
                val v = parseExpression()
                require(pos < tokens.size && tokens[pos] == ")") { "缺少右括号" }
                pos++
                return v
            }
            pos++
            return tok.toDoubleOrNull() ?: throw IllegalArgumentException("非法数字: $tok")
        }
    }

    private fun tokenize(input: String): List<String> {
        val list = mutableListOf<String>()
        var i = 0
        while (i < input.length) {
            val c = input[i]
            when {
                c.isWhitespace() -> i++
                c in "+-*/%()" -> {
                    list.add(c.toString())
                    i++
                }
                c.isDigit() || c == '.' -> {
                    val start = i
                    while (i < input.length && (input[i].isDigit() || input[i] == '.')) i++
                    list.add(input.substring(start, i))
                }
                else -> throw IllegalArgumentException("不支持的字符: $c")
            }
        }
        return list
    }
}
