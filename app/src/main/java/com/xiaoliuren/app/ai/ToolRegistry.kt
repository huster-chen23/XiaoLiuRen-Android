package com.xiaoliuren.app.ai

import com.xiaoliuren.app.core.LunarCalendar
import com.xiaoliuren.app.core.Palace
import com.xiaoliuren.app.core.XiaoLiuRenCalculator
import com.xiaoliuren.app.core.XiaoLiuRenResult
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
    }

    fun execute(
        toolName: String,
        argumentsJson: String,
        nowProvider: () -> LocalDateTime = { LocalDateTime.now() }
    ): ToolExecutionOutput {
        val args = runCatching {
            if (argumentsJson.isBlank()) JsonObject(emptyMap())
            else json.parseToJsonElement(argumentsJson) as? JsonObject ?: JsonObject(emptyMap())
        }.getOrElse { JsonObject(emptyMap()) }

        return when (toolName) {
            TOOL_GET_CALENDAR -> executeGetCalendar(args, nowProvider())
            TOOL_CALC_XIAOLIUREN -> executeCalculateXiaoLiuRen(args, nowProvider())
            TOOL_CALC_MATH_DATE -> executeMathOrDate(args, nowProvider())
            else -> ToolExecutionOutput(
                toolName = toolName,
                summary = "未知工具: $toolName",
                jsonResult = buildJsonObject { put("error", "Unknown tool: $toolName") }.toString()
            )
        }
    }

    private fun executeGetCalendar(args: JsonObject, now: LocalDateTime): ToolExecutionOutput {
        val targetDateTime = resolveDateTime(args, now)
        val snap = LunarCalendar.snapshot(targetDateTime)
        val resultObj = buildJsonObject {
            put("solar_date", snap.solarDateText)
            put("solar_date_iso", targetDateTime.toLocalDate().toString())
            put("solar_time", snap.solarTimeText)
            put("weekday", snap.weekdayText)
            put("lunar_full", snap.lunarDate.fullText)
            put("lunar_year", snap.lunarDate.year)
            put("lunar_month", snap.lunarDate.month)
            put("lunar_day", snap.lunarDate.day)
            put("lunar_is_leap_month", snap.lunarDate.isLeapMonth)
            put("shichen_name", snap.shichen.name)
            put("shichen_number", snap.shichen.number)
            put("shichen_range", snap.shichen.rangeText)
        }
        return ToolExecutionOutput(
            toolName = TOOL_GET_CALENDAR,
            summary = "查询当前时间与农历：${snap.solarDateText} ${snap.weekdayText} · ${snap.lunarDate.shortText} ${snap.shichen.name}",
            jsonResult = resultObj.toString()
        )
    }

    private fun executeCalculateXiaoLiuRen(args: JsonObject, now: LocalDateTime): ToolExecutionOutput {
        val targetDateTime = resolveDateTime(args, now)
        val snap = LunarCalendar.snapshot(targetDateTime)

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
            XiaoLiuRenCalculator.calculate(targetDateTime)
        }

        val resultObj = buildJsonObject {
            put("solar_date", result.snapshot.solarDateText)
            put("solar_time", result.snapshot.solarTimeText)
            put("weekday", result.snapshot.weekdayText)
            put("lunar_date", result.snapshot.lunarDate.fullText)
            put("lunar_month_num", result.snapshot.lunarDate.month)
            put("lunar_day_num", result.snapshot.lunarDate.day)
            put("shichen", "${result.snapshot.shichen.name}(第${result.snapshot.shichen.number}时辰)")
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
        }

        return ToolExecutionOutput(
            toolName = TOOL_CALC_XIAOLIUREN,
            summary = "程序排盘完成：${result.guaLuText}",
            jsonResult = resultObj.toString(),
            xiaoLiuRenResult = result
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
