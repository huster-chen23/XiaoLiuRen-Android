package com.xiaoliuren.app.ai

import com.xiaoliuren.app.core.AuspiciousDayFinder
import com.xiaoliuren.app.core.AuspiciousGoal
import com.xiaoliuren.app.core.DeepMarriageEngine
import com.xiaoliuren.app.core.DeepSpiritsAuditEngine
import com.xiaoliuren.app.core.DimuJingCatalog
import com.xiaoliuren.app.core.FengShuiEngine
import com.xiaoliuren.app.core.LateZiRule
import com.xiaoliuren.app.core.LifePalaceMode
import com.xiaoliuren.app.core.LunarCalendar
import com.xiaoliuren.app.core.NineStarsFateEngine
import com.xiaoliuren.app.core.OmenCategory
import com.xiaoliuren.app.core.Palace
import com.xiaoliuren.app.core.SolarTermEngine
import com.xiaoliuren.app.core.XiaoLiuRenCalculator
import com.xiaoliuren.app.core.XiaoLiuRenLiunianEngine
import com.xiaoliuren.app.core.XiaoLiuRenResult
import com.xiaoliuren.app.core.YuXiaJiAssetRepository
import com.xiaoliuren.app.core.YuXiaJiEngine
import com.xiaoliuren.app.core.ZhouGongDreamCatalog
import com.xiaoliuren.app.core.ZhugeTravelEngine
import com.xiaoliuren.app.core.ZodiacMatchEngine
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
    const val TOOL_FIND_AUSPICIOUS_DAYS = "find_auspicious_days"
    const val TOOL_QUERY_YUXIAJI = "query_yuxiaji_knowledge"
    const val TOOL_SEARCH_FULL_BOOK = "search_yuxiaji_fulltext"
    const val TOOL_READ_CHAPTER = "read_yuxiaji_chapter"
    const val TOOL_DIVINE_THREE_NUMBERS = "calculate_xiaoliuren_by_numbers"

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
                        "查询《玉匣记》卷四全部12类时辰生活杂占原典与白话：眼跳、耳热、耳鸣、嚏喷、心惊、鹊噪、面热、肉颤、衣留、犬嚎、釜鸣、火逸。"
                    )
                    putJsonObject("parameters") {
                        put("type", "object")
                        putJsonObject("properties") {
                            putJsonObject("category") {
                                put("type", "string")
                                put("description", "杂占类型：眼跳/耳热/耳鸣/嚏喷/心惊/鹊噪/面热/肉颤/衣留/犬嚎/釜鸣/火逸")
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
        add(
            buildJsonObject {
                put("type", "function")
                putJsonObject("function") {
                    put("name", TOOL_FIND_AUSPICIOUS_DAYS)
                    put(
                        "description",
                        "按《玉匣记》卷二规则筛选未来指定天数内的专项吉日：入职升迁、考试入学、开业开市、签约交易、搬家入宅、出行出差、买房置业、求财收账、装修安床、求医体检、婚嫁定亲、领养猫狗。"
                    )
                    putJsonObject("parameters") {
                        put("type", "object")
                        putJsonObject("properties") {
                            putJsonObject("goal") {
                                put("type", "string")
                                put("description", "要办的事项，如：搬家、开业、签约、入职、考试、出行、买房、求财、装修、求医、婚嫁、养猫、商贸、投资、动土上梁、安灶、祈福还愿、理发")
                            }
                            putJsonObject("scan_days") {
                                put("type", "integer")
                                put("description", "可选，向后扫描天数，默认 30 天（最大 90）")
                            }
                            putJsonObject("avoid_zodiac") {
                                put("type", "string")
                                put("description", "可选，本人属相（鼠牛虎兔龙蛇马羊猴鸡狗猪），自动排除冲克本人的日子")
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
                    put("name", TOOL_QUERY_YUXIAJI)
                    put(
                        "description",
                        "《玉匣记》全书知识与计算引擎。支持 topic：dream(周公解梦)、liunian(小六壬出生月宫/三宫定命宫排流年与12流月+九曜双轨+卷三东四西四命宫)、nine_stars(九曜星君流年)、zodiac_match(属相配婚/禁婚年/不将吉日/周堂)、feng_shui(八宅游年与紫白九星)、solar_term(二十四节气七十二候)、talisman(卷四道家符箓图鉴)、dimu_jing(六十年地母经岁运)、zhuge_travel(诸葛武侯出行图自动查表)、deep_spirits(卷二11项冷门深煞全神煞体检)。"
                    )
                    putJsonObject("parameters") {
                        put("type", "object")
                        putJsonObject("properties") {
                            putJsonObject("topic") {
                                put("type", "string")
                                put("description", "查询主题：dream / liunian / nine_stars / zodiac_match / feng_shui / solar_term / talisman / dimu_jing / zhuge_travel / deep_spirits")
                            }
                            putJsonObject("date") {
                                put("type", "string")
                                put("description", "可选，目标公历日期 YYYY-MM-DD（支持 zhuge_travel / deep_spirits / feng_shui / solar_term / zodiac_match 查任意指定日期，默认今天）")
                            }
                            putJsonObject("keyword") {
                                put("type", "string")
                                put("description", "可选，用于解梦或符箓搜索的关键词，如：蛇、掉牙、大水、恶梦、出行")
                            }
                            putJsonObject("birth_year") {
                                put("type", "integer")
                                put("description", "可选，liunian / nine_stars 用：出生农历或公历年份，如 1998")
                            }
                            putJsonObject("birth_month") {
                                put("type", "integer")
                                put("description", "可选，liunian 用：出生农历月份 1~12，默认 1")
                            }
                            putJsonObject("birth_day") {
                                put("type", "integer")
                                put("description", "可选，liunian 完整三宫用：出生农历日期 1~30，默认 1")
                            }
                            putJsonObject("birth_shichen") {
                                put("type", "integer")
                                put("description", "可选，liunian 完整三宫用：出生时辰序号 1(子)~12(亥)，默认 7(午)")
                            }
                            putJsonObject("mode") {
                                put("type", "string")
                                put("description", "可选，liunian 用：month_only(默认·出生月宫定命宫) 或 full_three(月→日→时完整三宫)")
                            }
                            putJsonObject("gender") {
                                put("type", "string")
                                put("description", "可选，nine_stars 用：男 或 女")
                            }
                            putJsonObject("male_zodiac") {
                                put("type", "string")
                                put("description", "可选，zodiac_match 用：男方生肖（鼠牛虎兔龙蛇马羊猴鸡狗猪）")
                            }
                            putJsonObject("female_zodiac") {
                                put("type", "string")
                                put("description", "可选，zodiac_match 用：女方生肖")
                            }
                            putJsonObject("house_direction") {
                                put("type", "string")
                                put("description", "可选，feng_shui 用：坐山卦或坐向，如 坎/坐北朝南/乾/离")
                            }
                            putJsonObject("year") {
                                put("type", "integer")
                                put("description", "可选，dimu_jing 用：公历年份，默认今年")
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
                    put("name", TOOL_SEARCH_FULL_BOOK)
                    put(
                        "description",
                        "在完整的《绘图全本玉匣记》四卷257页338节全本原文中进行全文关键词检索！凡是涉及诸佛圣诞日期、准提十斋日、人神所在日、鹤神日游、嫁娶不将/周堂、造作魇昧、猫眼定时辰、金符经、二十八宿占风雨、四离四绝等书内任何冷门或细节条文，必须调用此工具查原文！"
                    )
                    putJsonObject("parameters") {
                        put("type", "object")
                        putJsonObject("properties") {
                            putJsonObject("query") {
                                put("type", "string")
                                put("description", "检索关键词，可用空格分隔多个词，例如：鹤神 方位 / 观音 圣诞 / 嫁娶 周堂")
                            }
                            putJsonObject("volume") {
                                put("type", "string")
                                put("description", "可选，限定卷次：全部 / 卷一 / 卷二 / 卷三 / 卷四")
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
                    put("name", TOOL_READ_CHAPTER)
                    put(
                        "description",
                        "根据 search_yuxiaji_fulltext 返回的 chapter_id 精读该章节完整原典正文。"
                    )
                    putJsonObject("parameters") {
                        put("type", "object")
                        putJsonObject("properties") {
                            putJsonObject("chapter_id") {
                                put("type", "string")
                                put("description", "章节 ID，例如 ch_042")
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
                    put("name", TOOL_DIVINE_THREE_NUMBERS)
                    put(
                        "description",
                        "小六壬三数报数起卦器。当用户随口报出三个数字（如 3、8、15）问具体事项时，必须调用此工具精确推算初宫→中宫→末宫、五行生克、判词、方位、应期与三宫歌诀。"
                    )
                    putJsonObject("parameters") {
                        put("type", "object")
                        putJsonObject("properties") {
                            putJsonObject("n1") {
                                put("type", "integer")
                                put("description", "第一个正整数（起因/初宫）")
                            }
                            putJsonObject("n2") {
                                put("type", "integer")
                                put("description", "第二个正整数（过程/中宫）")
                            }
                            putJsonObject("n3") {
                                put("type", "integer")
                                put("description", "第三个正整数（结果/末宫）")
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
            TOOL_FIND_AUSPICIOUS_DAYS -> executeFindAuspiciousDays(args, nowProvider())
            TOOL_QUERY_YUXIAJI -> executeQueryYuXiaJi(args, nowProvider())
            TOOL_SEARCH_FULL_BOOK -> executeSearchFullBook(args)
            TOOL_READ_CHAPTER -> executeReadChapter(args)
            TOOL_DIVINE_THREE_NUMBERS -> executeDivineThreeNumbers(args, nowProvider(), lateZiRule)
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
                put("clash_zodiac", yxj.clashText)
                put("day_noble", yxj.dayNobleText)
                put("night_noble", yxj.nightNobleText)
                put("joy_god_mood", yxj.joyGodMood)
                put("jian_chu", "${yxj.jianChu.name}（${yxj.jianChu.summary}；白话：${yxj.jianChu.plainMeaning}）")
                put("mansion", "${yxj.mansion.name}（${if (yxj.mansion.isAuspicious) "吉" else "凶"} · ${yxj.mansion.poemCouple}）")
                put("peng_zu", yxj.pengZuFull)
                put("peng_zu_plain", yxj.pengZuPlainFull)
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
            rawCat.contains("耳鸣") -> OmenCategory.EAR_RING
            rawCat.contains("嚏") || rawCat.contains("喷嚏") -> OmenCategory.SNEEZE
            rawCat.contains("心") -> OmenCategory.HEART_STARTLE
            rawCat.contains("鹊") || rawCat.contains("鸟") -> OmenCategory.MAGPIE
            rawCat.contains("面") || rawCat.contains("脸") -> OmenCategory.FACE_HEAT
            rawCat.contains("肉") || rawCat.contains("颤") -> OmenCategory.FLESH_TWITCH
            rawCat.contains("衣") || rawCat.contains("勾") -> OmenCategory.CLOTH_SNAG
            rawCat.contains("犬") || rawCat.contains("狗") -> OmenCategory.DOG_HOWL
            rawCat.contains("釜") || rawCat.contains("锅") -> OmenCategory.POT_RING
            rawCat.contains("火") || rawCat.contains("灯") -> OmenCategory.FIRE_FLARE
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

    private fun executeFindAuspiciousDays(args: JsonObject, now: LocalDateTime): ToolExecutionOutput {
        val rawGoal = args["goal"]?.jsonPrimitive?.content.orEmpty()
        val scanDays = (args["scan_days"]?.jsonPrimitive?.intOrNull ?: 30).coerceIn(7, 90)
        val avoidZodiacStr = args["avoid_zodiac"]?.jsonPrimitive?.content.orEmpty()
        val avoidIdx = ZodiacMatchEngine.ZODIACS.indexOfFirst { avoidZodiacStr.contains(it) }.takeIf { it >= 0 }
        val goal = when {
            rawGoal.contains("搬") || rawGoal.contains("入宅") || rawGoal.contains("乔迁") -> AuspiciousGoal.MOVE_HOUSE
            rawGoal.contains("开") || rawGoal.contains("店") -> AuspiciousGoal.OPEN_BUSINESS
            rawGoal.contains("签") || rawGoal.contains("契") || rawGoal.contains("交易") || rawGoal.contains("合作") -> AuspiciousGoal.SIGN_CONTRACT
            rawGoal.contains("入职") || rawGoal.contains("升") || rawGoal.contains("官") -> AuspiciousGoal.JOB_PROMOTION
            rawGoal.contains("考") || rawGoal.contains("学") -> AuspiciousGoal.EXAM_STUDY
            rawGoal.contains("出") || rawGoal.contains("旅") || rawGoal.contains("差") -> AuspiciousGoal.TRAVEL
            rawGoal.contains("房") || rawGoal.contains("置业") -> AuspiciousGoal.BUY_PROPERTY
            rawGoal.contains("财") || rawGoal.contains("账") || rawGoal.contains("债") -> AuspiciousGoal.COLLECT_WEALTH
            rawGoal.contains("装") || rawGoal.contains("床") || rawGoal.contains("造") -> AuspiciousGoal.RENOVATE_BED
            rawGoal.contains("医") || rawGoal.contains("病") || rawGoal.contains("体检") -> AuspiciousGoal.MEDICAL
            rawGoal.contains("婚") || rawGoal.contains("嫁") || rawGoal.contains("亲") -> AuspiciousGoal.MARRIAGE
            rawGoal.contains("猫") || rawGoal.contains("狗") || rawGoal.contains("宠") -> AuspiciousGoal.ADOPT_PET
            rawGoal.contains("商") || rawGoal.contains("货") || rawGoal.contains("贩") -> AuspiciousGoal.COMMERCE_TRADE
            rawGoal.contains("投") || rawGoal.contains("贷") -> AuspiciousGoal.LEND_INVEST
            rawGoal.contains("动土") || rawGoal.contains("梁") -> AuspiciousGoal.GROUND_BEAM
            rawGoal.contains("灶") || rawGoal.contains("厨") -> AuspiciousGoal.KITCHEN_STOVE
            rawGoal.contains("祈") || rawGoal.contains("福") || rawGoal.contains("愿") -> AuspiciousGoal.PRAY_BLESSING
            rawGoal.contains("发") || rawGoal.contains("剃") || rawGoal.contains("冠") -> AuspiciousGoal.HAIRCUT_GROOM
            else -> AuspiciousGoal.SIGN_CONTRACT
        }
        val list = AuspiciousDayFinder.findBestDays(
            goal = goal,
            startDate = now.toLocalDate(),
            scanDays = scanDays,
            limit = 8,
            avoidZodiacIndex = avoidIdx
        )
        val obj = buildJsonObject {
            put("goal", goal.title)
            put("classic_name", goal.classicName)
            put("plain_tip", goal.plainTip)
            put("scan_days", scanDays)
            if (avoidIdx != null) put("avoid_zodiac", ZodiacMatchEngine.ZODIACS[avoidIdx])
            putJsonArray("best_dates") {
                list.forEach { c ->
                    add(
                        buildJsonObject {
                            put("solar_date", c.solarDateText)
                            put("weekday", c.weekdayText)
                            put("lunar_date", c.lunarShortText)
                            put("day_gan_zhi", c.dayGanZhi)
                            put("jian_chu", c.jianChuName)
                            put("clash", c.clashText)
                            put("xiaoliuren_day_palace", c.xiaoLiuRenDayPalace)
                            put("score", c.score)
                            put("reasons", c.reasons.joinToString("；"))
                        }
                    )
                }
            }
        }
        return ToolExecutionOutput(
            toolName = TOOL_FIND_AUSPICIOUS_DAYS,
            summary = "《玉匣记》专项择日「${goal.title}」：已筛选出 ${list.size} 个高分吉日",
            jsonResult = obj.toString()
        )
    }

    private fun executeQueryYuXiaJi(args: JsonObject, now: LocalDateTime): ToolExecutionOutput {
        val topic = args["topic"]?.jsonPrimitive?.content.orEmpty().lowercase()
        val keyword = args["keyword"]?.jsonPrimitive?.content.orEmpty()
        val dateParam = args["date"]?.jsonPrimitive?.content ?: args["solar_date"]?.jsonPrimitive?.content
        val targetDate = runCatching {
            if (!dateParam.isNullOrBlank()) LocalDate.parse(dateParam) else now.toLocalDate()
        }.getOrElse { now.toLocalDate() }
        val targetDateTime = if (targetDate == now.toLocalDate()) now else targetDate.atTime(12, 0, 0)
        val targetLunar = LunarCalendar.toLunar(targetDate)

        return when {
            topic.contains("dream") || topic.contains("梦") -> {
                val curated = ZhouGongDreamCatalog.search(keyword).take(5)
                val fullBookHits = YuXiaJiAssetRepository.searchFullDreams(keyword).take(8)
                val obj = buildJsonObject {
                    put("source", "《玉匣记·卷四·周公解梦全书（27大门类957条原典全本）》")
                    put("query", keyword)
                    putJsonArray("curated_with_plain_notes") {
                        curated.forEach { d ->
                            add(
                                buildJsonObject {
                                    put("category", d.category)
                                    put("keywords", d.keywords)
                                    put("original", d.original)
                                    put("plain_note", d.plainNote)
                                }
                            )
                        }
                    }
                    putJsonArray("full_book_authentic_clauses") {
                        fullBookHits.forEach { fd ->
                            add(
                                buildJsonObject {
                                    put("section", fd.sec)
                                    put("original_clause", fd.text)
                                    put("mood", fd.mood)
                                    put("plain_note", fd.plain)
                                }
                            )
                        }
                    }
                }
                ToolExecutionOutput(
                    toolName = TOOL_QUERY_YUXIAJI,
                    summary = "查《玉匣记·周公解梦全书》「$keyword」：命中 ${curated.size} 条精讲 + ${fullBookHits.size} 条全本原典",
                    jsonResult = obj.toString()
                )
            }
            topic.contains("liunian") || topic.contains("命宫") || topic.contains("流月") -> {
                val birthYear = args["birth_year"]?.jsonPrimitive?.intOrNull ?: 1998
                val birthMonth = (args["birth_month"]?.jsonPrimitive?.intOrNull ?: 1).coerceIn(1, 12)
                val birthDay = (args["birth_day"]?.jsonPrimitive?.intOrNull ?: 1).coerceIn(1, 30)
                val birthSc = (args["birth_shichen"]?.jsonPrimitive?.intOrNull ?: 7).coerceIn(1, 12)
                val gender = args["gender"]?.jsonPrimitive?.content.orEmpty()
                val isMale = !gender.contains("女")
                val modeStr = args["mode"]?.jsonPrimitive?.content.orEmpty().lowercase()
                val lifeMode = if (modeStr.contains("full") || modeStr.contains("三宫")) {
                    LifePalaceMode.FULL_THREE_PALACE
                } else {
                    LifePalaceMode.MONTH_ONLY
                }
                val targetYear = args["year"]?.jsonPrimitive?.intOrNull ?: targetLunar.year
                val rep = XiaoLiuRenLiunianEngine.calculate(
                    birthLunarYear = birthYear,
                    birthLunarMonth = birthMonth,
                    birthLunarDay = birthDay,
                    birthShichen = birthSc,
                    isMale = isMale,
                    mode = lifeMode,
                    targetLunarYear = targetYear,
                    currentLunarYear = targetLunar.year,
                    currentLunarMonth = targetLunar.month
                )
                val ay = rep.activeYear
                val obj = buildJsonObject {
                    put("source", "小六壬命宫流年法（月宫法延伸） × 《玉匣记》九曜星君 & 卷三p.159生年命宫")
                    put("mode", rep.mode.title)
                    put("birth_lunar", "${rep.birthLunarYear}年农历${rep.birthLunarMonth}月${LunarCalendar.formatLunarDay(rep.birthLunarDay)}")
                    put("life_palace", "${rep.lifePalace.displayName}(${rep.lifePalace.sixGod}/${rep.lifePalace.fiveElement})")
                    put("life_palace_trait", rep.lifePalaceTrait)
                    put("vol3_east_west_gua", "${rep.eastWestGua.groupName} · ${rep.eastWestGua.trigram}(${rep.eastWestGua.starName})")
                    put("best_directions", rep.eastWestGua.bestDirections)
                    put("target_year", ay.targetLunarYear)
                    put("target_year_ganzhi", ay.yearGanZhi)
                    put("virtual_age", ay.virtualAge)
                    put("liunian_palace", "${ay.palace.displayName}(${ay.palace.sixGod}/${ay.palace.fiveElement})")
                    put("nine_star", "${ay.nineStar.name}(${ay.nineStar.level})")
                    put("double_track_synergy", ay.synergyTag)
                    put("element_relation", ay.elementRelation)
                    put("combo_verdict", ay.comboVerdict)
                    put("focus_advice", ay.focusAdvice)
                    putJsonArray("twelve_lunar_months") {
                        rep.monthlyCurve.forEach { m ->
                            add(JsonPrimitive("${m.monthName}：${m.palace.displayName}(${m.moodTag})"))
                        }
                    }
                    putJsonArray("next_6_years") {
                        rep.twelveYearTimeline.take(6).forEach { t ->
                            add(JsonPrimitive("${t.targetLunarYear}${t.yearGanZhi}年(${t.virtualAge}岁)：${t.palace.displayName} × ${t.nineStar.name} [${t.synergyTag}]"))
                        }
                    }
                }
                ToolExecutionOutput(
                    toolName = TOOL_QUERY_YUXIAJI,
                    summary = "排小六壬流年(${rep.lifePalace.displayName}命宫 → ${ay.targetLunarYear}年「${ay.palace.displayName}」× ${ay.nineStar.name})",
                    jsonResult = obj.toString()
                )
            }
            topic.contains("nine") || topic.contains("星") || topic.contains("流年") -> {
                val birthYear = args["birth_year"]?.jsonPrimitive?.intOrNull ?: 1998
                val gender = args["gender"]?.jsonPrimitive?.content.orEmpty()
                val isMale = !gender.contains("女")
                val targetYear = args["year"]?.jsonPrimitive?.intOrNull ?: targetLunar.year
                val res = NineStarsFateEngine.calculate(birthYear, isMale, targetYear)
                val timeline = NineStarsFateEngine.nineYearTimeline(birthYear, isMale, targetYear)
                val obj = buildJsonObject {
                    put("source", "《玉匣记·卷一·九曜星君值男女命限图》")
                    put("birth_year", res.birthYear)
                    put("target_year", res.targetYear)
                    put("virtual_age", res.virtualAge)
                    put("gender", if (res.isMale) "男" else "女")
                    put("star_name", res.star.name)
                    put("level", res.star.level)
                    put("poem", res.star.poem)
                    put("original_summary", res.star.originalSummary)
                    put("descend_day", res.star.descendDay)
                    put("plain_advice", res.star.plainAdvice)
                    putJsonArray("next_5_years") {
                        timeline.take(5).forEach { t ->
                            add(JsonPrimitive("${t.targetYear}年(虚岁${t.virtualAge})：${t.star.name}(${t.star.level})"))
                        }
                    }
                }
                ToolExecutionOutput(
                    toolName = TOOL_QUERY_YUXIAJI,
                    summary = "算《玉匣记·九曜星君》${res.birthYear}年${if (isMale) "男" else "女"}(虚岁${res.virtualAge})：${res.star.name}",
                    jsonResult = obj.toString()
                )
            }
            topic.contains("zodiac") || topic.contains("婚") || topic.contains("属相") || topic.contains("不将") -> {
                val mStr = args["male_zodiac"]?.jsonPrimitive?.content.orEmpty()
                val fStr = args["female_zodiac"]?.jsonPrimitive?.content.orEmpty()
                val y = args["year"]?.jsonPrimitive?.intOrNull ?: targetLunar.year
                val mIdx = ZodiacMatchEngine.ZODIACS.indexOfFirst { mStr.contains(it) }.takeIf { it >= 0 } ?: 0
                val fIdx = ZodiacMatchEngine.ZODIACS.indexOfFirst { fStr.contains(it) }.takeIf { it >= 0 } ?: 1
                val res = ZodiacMatchEngine.evaluate(mIdx, fIdx)
                val yrAudit = DeepMarriageEngine.auditProhibitedYear(y, mIdx, fIdx)
                val buJiang = DeepMarriageEngine.findBuJiangDays(mIdx, fIdx, targetDate, scanDays = 60, limit = 6)
                val obj = buildJsonObject {
                    put("source", "《玉匣记·卷三·男女属相配婚 & 禁婚年 & 嫁娶不将图 & 周堂图》")
                    put("male_zodiac", res.maleZodiac)
                    put("female_zodiac", res.femaleZodiac)
                    put("relation_tag", res.relationTag)
                    put("score", res.score)
                    put("classic_basis", res.classicBasis)
                    put("bride_best_months", res.brideBestMonths)
                    put("bride_good_months", res.brideGoodMonths)
                    put("avoid_guest_zodiacs", res.avoidGuestZodiacs)
                    put("carriage_direction", res.carriageDirection)
                    put("bed_placement", res.bedPlacement)
                    put("male_prohibited_year_check", yrAudit.maleRuleText)
                    put("female_prohibited_year_check", yrAudit.femaleRuleText)
                    put("parent_in_law_taboo", yrAudit.parentInLawTabooText)
                    put("dang_liang_gou_jiao", yrAudit.dangLiangGouJiaoDays)
                    putJsonArray("next_60d_bujiang_dates") {
                        buJiang.forEach { b ->
                            add(JsonPrimitive("${b.solarDateText}(${b.lunarShortText} ${b.dayGanZhi}日 · 周堂${b.zhouTangPalace} · ${b.score}分)"))
                        }
                    }
                    put("plain_advice", res.plainAdvice)
                }
                ToolExecutionOutput(
                    toolName = TOOL_QUERY_YUXIAJI,
                    summary = "查《玉匣记·婚嫁深层算日》男${res.maleZodiac}×女${res.femaleZodiac}（含${buJiang.size}个不将吉日）",
                    jsonResult = obj.toString()
                )
            }
            topic.contains("zhuge") || topic.contains("武侯") || topic.contains("出行图") -> {
                val snap = LunarCalendar.snapshot(targetDateTime, if (targetDate == now.toLocalDate()) LateZiRule.TRADITIONAL_23 else LateZiRule.MODERN_00)
                val v = ZhugeTravelEngine.lookup(snap.lunarDate.month, snap.lunarDate.day)
                val obj = buildJsonObject {
                    put("source", "《玉匣记·卷二·诸葛武侯选择逐年出行图》")
                    put("solar_date", snap.effectiveSolarDateText)
                    put("lunar_date", snap.lunarDate.shortText)
                    put("general_group", v.generalGroup)
                    put("day_title", v.dayTitle)
                    put("level", v.levelTag)
                    put("original_text", v.originalText)
                    put("plain_advice", v.plainAdvice)
                }
                ToolExecutionOutput(
                    toolName = TOOL_QUERY_YUXIAJI,
                    summary = "查《诸葛武侯出行图》${snap.effectiveSolarDateText}(${snap.lunarDate.shortText})：${v.dayTitle}(${v.levelTag})",
                    jsonResult = obj.toString()
                )
            }
            topic.contains("deep") || topic.contains("spirit") || topic.contains("神煞") || topic.contains("体检") -> {
                val report = DeepSpiritsAuditEngine.audit(targetDate)
                val obj = buildJsonObject {
                    put("source", "《玉匣记·卷二·11项冷门深层凶煞全神煞体检》")
                    put("date", report.snapshot.effectiveSolarDateText)
                    put("lunar", report.snapshot.lunarDate.shortText)
                    put("summary", report.overallSummary)
                    putJsonArray("hit_deep_taboos") {
                        report.hitDeepTaboos.forEach { h ->
                            add(JsonPrimitive("${h.name}(${h.sourcePage})：${h.detailText}"))
                        }
                    }
                    put("safe_count", report.safeDeepTaboos.size)
                }
                ToolExecutionOutput(
                    toolName = TOOL_QUERY_YUXIAJI,
                    summary = "《玉匣记》全神煞深度体检(${report.snapshot.effectiveSolarDateText})：命中 ${report.hitDeepTaboos.size}/11 项冷门深煞",
                    jsonResult = obj.toString()
                )
            }
            topic.contains("feng") || topic.contains("宅") || topic.contains("紫白") -> {
                val hStr = args["house_direction"]?.jsonPrimitive?.content.orEmpty()
                val hIdx = when {
                    hStr.contains("乾") || hStr.contains("西北") -> 0
                    hStr.contains("坎") || hStr.contains("坐北") -> 1
                    hStr.contains("艮") || hStr.contains("东北") -> 2
                    hStr.contains("震") || hStr.contains("坐东") -> 3
                    hStr.contains("巽") || hStr.contains("东南") -> 4
                    hStr.contains("离") || hStr.contains("坐南") -> 5
                    hStr.contains("坤") || hStr.contains("西南") -> 6
                    hStr.contains("兑") || hStr.contains("坐西") -> 7
                    else -> 1
                }
                val sectors = FengShuiEngine.baZhaiSectors(hIdx)
                val yStar = FengShuiEngine.yearZiBai(targetLunar.year)
                val mStar = FengShuiEngine.monthZiBai(targetLunar.year, targetLunar.month)
                val dStar = FengShuiEngine.dayZiBai(targetDate)
                val spirits = FengShuiEngine.annualSpirits(targetLunar.year)
                val grid = FengShuiEngine.luoShuFlyingGrid(yStar.number)
                val obj = buildJsonObject {
                    put("source", "《玉匣记·卷三·大游年歌 & 洛书紫白九星 & 年家神煞》")
                    put("house_type", FengShuiEngine.HOUSE_TYPES[hIdx])
                    put("lunar_year", "${targetLunar.ganZhiYear}年")
                    put("year_zibai", "${yStar.name}（${yStar.plainNote}）")
                    put("month_zibai", "${mStar.name}（${mStar.plainNote}）")
                    put("day_zibai", "${dStar.name}（${dStar.plainNote}）")
                    put("annual_tai_sui", spirits.taiSuiDir)
                    put("annual_sui_po", spirits.suiPoDir)
                    put("annual_three_sha", spirits.threeShaDir)
                    put("annual_grand_general", spirits.grandGeneralDir)
                    putJsonArray("year_luoshu_9grid") {
                        grid.forEach { cell ->
                            add(JsonPrimitive("${cell.direction}：${cell.flyingStar.name}"))
                        }
                    }
                    putJsonArray("sectors") {
                        sectors.forEach { s ->
                            add(
                                buildJsonObject {
                                    put("direction", "${s.direction}方(${s.trigram}宫)")
                                    put("star", s.starName)
                                    put("auspicious", s.isAuspicious)
                                    put("note", s.plainNote)
                                }
                            )
                        }
                    }
                }
                ToolExecutionOutput(
                    toolName = TOOL_QUERY_YUXIAJI,
                    summary = "查《玉匣记·八宅洛书九星》${FengShuiEngine.HOUSE_TYPES[hIdx]} · ${targetLunar.ganZhiYear}年${yStar.name}",
                    jsonResult = obj.toString()
                )
            }
            topic.contains("solar") || topic.contains("节气") -> {
                val cur = SolarTermEngine.currentTerm(targetDate)
                val obj = buildJsonObject {
                    put("source", "《玉匣记·卷三·二十四节气七十二候》")
                    put("date", LunarCalendar.formatSolarDate(targetDate))
                    put("current_term", cur.name)
                    put("season", cur.season)
                    put("approx_date", "${cur.approxMonth}月${cur.approxDay}日")
                    put("three_pentads", cur.threePentads)
                    put("plain_note", cur.plainNote)
                }
                ToolExecutionOutput(
                    toolName = TOOL_QUERY_YUXIAJI,
                    summary = "查《玉匣记·二十四节气》当前：${cur.name}",
                    jsonResult = obj.toString()
                )
            }
            topic.contains("talisman") || topic.contains("符") -> {
                val auth = YuXiaJiAssetRepository.allTalismans()
                val hits = YuXiaJiAssetRepository.searchTalismans(keyword).take(6)
                val obj = buildJsonObject {
                    put("source", "《玉匣记·卷二/卷四·55道原图符箓典藏》")
                    put("total_catalog_count", auth.size)
                    putJsonArray("talismans") {
                        hits.forEach { t ->
                            add(
                                buildJsonObject {
                                    put("name", t.name)
                                    put("group", t.group)
                                    put("source", t.source)
                                    put("incantation", t.incantation)
                                    put("original_text", t.originalText)
                                    put("cultural_note", t.culturalNote)
                                }
                            )
                        }
                    }
                }
                ToolExecutionOutput(
                    toolName = TOOL_QUERY_YUXIAJI,
                    summary = "查《玉匣记·55道原图符箓》命中 ${hits.size} 项文献",
                    jsonResult = obj.toString()
                )
            }
            else -> { // dimu_jing (full 60 Jiazi!)
                val y = args["year"]?.jsonPrimitive?.intOrNull ?: targetLunar.year
                val fullRec = YuXiaJiAssetRepository.dimuForSolarYear(y)
                val summary = DimuJingCatalog.forYear(y)
                val obj = buildJsonObject {
                    put("source", "《玉匣记·卷四·六十年地母经全本》")
                    put("year", y)
                    put("gan_zhi", fullRec?.ganZhi ?: summary.ganZhi)
                    put("original_verse", fullRec?.verse ?: summary.verseExcerpt)
                    put("plain_note", summary.plainNote)
                }
                ToolExecutionOutput(
                    toolName = TOOL_QUERY_YUXIAJI,
                    summary = "查《玉匣记·六十年地母经全本》${y}年(${fullRec?.ganZhi ?: summary.ganZhi})",
                    jsonResult = obj.toString()
                )
            }
        }
    }

    private fun executeSearchFullBook(args: JsonObject): ToolExecutionOutput {
        val q = args["query"]?.jsonPrimitive?.content.orEmpty()
        val vol = args["volume"]?.jsonPrimitive?.content.orEmpty().ifBlank { "全部" }
        val hits = YuXiaJiAssetRepository.searchFullBook(q, vol, limit = 6)
        val obj = buildJsonObject {
            put("query", q)
            put("volume", vol)
            put("total_chapters_indexed", YuXiaJiAssetRepository.allChapters().size)
            putJsonArray("hits") {
                hits.forEach { h ->
                    add(
                        buildJsonObject {
                            put("chapter_id", h.chapter.id)
                            put("volume", h.chapter.volume)
                            put("title", h.chapter.title)
                            put("page", h.chapter.page)
                            put("snippet", h.snippet)
                        }
                    )
                }
            }
        }
        return ToolExecutionOutput(
            toolName = TOOL_SEARCH_FULL_BOOK,
            summary = "《玉匣记》全本257页检索「$q」：命中 ${hits.size} 篇原典",
            jsonResult = obj.toString()
        )
    }

    private fun executeReadChapter(args: JsonObject): ToolExecutionOutput {
        val id = args["chapter_id"]?.jsonPrimitive?.content.orEmpty()
        val ch = YuXiaJiAssetRepository.chapterById(id)
        val obj = if (ch != null) {
            buildJsonObject {
                put("chapter_id", ch.id)
                put("volume", ch.volume)
                put("title", ch.title)
                put("page", ch.page)
                put("content", ch.content.take(3500))
            }
        } else {
            buildJsonObject { put("error", "未找到章节 $id") }
        }
        return ToolExecutionOutput(
            toolName = TOOL_READ_CHAPTER,
            summary = if (ch != null) "精读《玉匣记·${ch.volume}》第${ch.page}页「${ch.title.take(20)}」" else "未找到章节 $id",
            jsonResult = obj.toString()
        )
    }

    private fun executeDivineThreeNumbers(
        args: JsonObject,
        now: LocalDateTime,
        lateZiRule: LateZiRule
    ): ToolExecutionOutput {
        val n1 = (args["n1"]?.jsonPrimitive?.intOrNull ?: 1).coerceAtLeast(1)
        val n2 = (args["n2"]?.jsonPrimitive?.intOrNull ?: 1).coerceAtLeast(1)
        val n3 = (args["n3"]?.jsonPrimitive?.intOrNull ?: 1).coerceAtLeast(1)
        val res = XiaoLiuRenCalculator.calculateByThreeNumbers(n1, n2, n3, now, lateZiRule)
        val obj = buildJsonObject {
            put("numbers", "$n1, $n2, $n3")
            put("gua_lu", res.guaLuText)
            put("first_palace", palaceToJson(res.monthPalace))
            put("middle_palace", palaceToJson(res.dayPalace))
            put("final_palace", palaceToJson(res.hourPalace))
            put("five_element_relation", res.fiveElementRelation)
            put("verdict", res.verdict)
            put("direction_hint", res.directionHint)
            putJsonArray("response_dates") {
                res.responseDates.forEach { entry ->
                    add(JsonPrimitive(entry.displayText))
                }
            }
        }
        return ToolExecutionOutput(
            toolName = TOOL_DIVINE_THREE_NUMBERS,
            summary = "小六壬三数报数起卦($n1,$n2,$n3)：${res.guaLuText}",
            jsonResult = obj.toString(),
            xiaoLiuRenResult = res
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
