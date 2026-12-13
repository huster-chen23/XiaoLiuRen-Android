package com.xiaoliuren.app.core

import java.time.LocalDate
import java.time.LocalDateTime

data class ResponseDateEntry(
    val offsetDays: Int,
    val solarDate: LocalDate,
    val solarDateText: String,
    val weekdayText: String,
    val lunarShortText: String
) {
    val displayText: String
        get() = "+${offsetDays}天 → $solarDateText($weekdayText · $lunarShortText)"
}

data class XiaoLiuRenResult(
    val snapshot: CalendarSnapshot,
    val monthPalace: Palace,
    val dayPalace: Palace,
    val hourPalace: Palace,
    val verdict: String,
    val suitableList: List<String>,
    val avoidList: List<String>,
    val responseDates: List<ResponseDateEntry>,
    val directionHint: String,
    val fiveElementRelation: String
) {
    val guaLuText: String
        get() = "${monthPalace.displayName}(${monthPalace.sixGod}/${monthPalace.fiveElement}) → " +
            "${dayPalace.displayName}(${dayPalace.sixGod}/${dayPalace.fiveElement}) → " +
            "${hourPalace.displayName}(${hourPalace.sixGod}/${hourPalace.fiveElement})"

    fun toFormattedCardText(): String = buildString {
        appendLine("【起卦时间】${snapshot.solarDateText} ${snapshot.weekdayText} ${snapshot.solarTimeText}（${snapshot.lunarDate.fullText} · ${snapshot.shichen.name}）")
        appendLine("【卦路】$guaLuText")
        appendLine("【判词】$verdict")
        appendLine("【宜忌卡】")
        appendLine("  宜：${suitableList.joinToString("；")}")
        appendLine("  忌：${avoidList.joinToString("；")}")
        appendLine("【应期】日宫「${dayPalace.displayName}」应期数字（${dayPalace.responseNumbersText}）：")
        responseDates.forEach { appendLine("  · ${it.displayText}") }
        append("【方位】$directionHint")
    }
}

object XiaoLiuRenCalculator {

    /**
     * Deterministic Xiao Liu Ren calculation:
     * 1. Month palace: start from 大安(0), count lunarMonth -> (lunarMonth - 1) % 6
     * 2. Day palace: start from month palace, count lunarDay -> (monthIdx + lunarDay - 1) % 6
     * 3. Hour palace: start from day palace, count shichenNumber(1..12) -> (dayIdx + shichenNumber - 1) % 6
     */
    fun calculate(dateTime: LocalDateTime = LocalDateTime.now()): XiaoLiuRenResult {
        val snapshot = LunarCalendar.snapshot(dateTime)
        return calculateFromLunar(
            snapshot = snapshot,
            lunarMonth = snapshot.lunarDate.month,
            lunarDay = snapshot.lunarDate.day,
            shichenNumber = snapshot.shichen.number
        )
    }

    fun calculateForDateAndShichen(
        solarDate: LocalDate,
        hour24: Int
    ): XiaoLiuRenResult {
        val dt = solarDate.atTime(hour24.coerceIn(0, 23), 0, 0)
        return calculate(dt)
    }

    fun calculateFromLunar(
        snapshot: CalendarSnapshot,
        lunarMonth: Int,
        lunarDay: Int,
        shichenNumber: Int
    ): XiaoLiuRenResult {
        require(lunarMonth in 1..12) { "农历月份必须在 1~12 之间" }
        require(lunarDay in 1..30) { "农历日期必须在 1~30 之间" }
        require(shichenNumber in 1..12) { "时辰序号必须在 1~12 之间" }

        val monthIdx = (lunarMonth - 1) % 6
        val dayIdx = (monthIdx + lunarDay - 1) % 6
        val hourIdx = (dayIdx + shichenNumber - 1) % 6

        val monthPalace = Palace.byIndex(monthIdx)
        val dayPalace = Palace.byIndex(dayIdx)
        val hourPalace = Palace.byIndex(hourIdx)

        val baseDate = snapshot.dateTime.toLocalDate()
        val responseDates = dayPalace.responseDays.map { offset ->
            val targetDate = baseDate.plusDays(offset.toLong())
            val targetLunar = LunarCalendar.toLunar(targetDate)
            ResponseDateEntry(
                offsetDays = offset,
                solarDate = targetDate,
                solarDateText = "%04d年%02d月%02d日".format(
                    targetDate.year,
                    targetDate.monthValue,
                    targetDate.dayOfMonth
                ),
                weekdayText = LunarCalendar.weekdayText(targetDate.dayOfWeek),
                lunarShortText = targetLunar.shortText
            )
        }

        val relation = evaluateFiveElementRelation(dayPalace.fiveElement, hourPalace.fiveElement)
        val verdict = buildVerdict(dayPalace, hourPalace, relation)
        val (suitable, avoid) = buildYiJi(dayPalace, hourPalace)
        val directionHint = if (dayPalace.direction == "—") {
            "日宫「空亡」无特定吉方（—），今日宜守静少动"
        } else {
            "日宫「${dayPalace.displayName}」方位提示：${dayPalace.direction}"
        }

        return XiaoLiuRenResult(
            snapshot = snapshot,
            monthPalace = monthPalace,
            dayPalace = dayPalace,
            hourPalace = hourPalace,
            verdict = verdict,
            suitableList = suitable,
            avoidList = avoid,
            responseDates = responseDates,
            directionHint = directionHint,
            fiveElementRelation = relation
        )
    }

    private fun evaluateFiveElementRelation(dayEl: String, hourEl: String): String {
        if (dayEl == hourEl) return "比和（$dayEl 与 $hourEl 同气相助）"
        val generates = mapOf("木" to "火", "火" to "土", "土" to "金", "金" to "水", "水" to "木")
        val overcomes = mapOf("木" to "土", "土" to "水", "水" to "火", "火" to "金", "金" to "木")
        return when {
            generates[dayEl] == hourEl -> "日生时（$dayEl 生 $hourEl，泄秀宜主动作为）"
            generates[hourEl] == dayEl -> "时生日（$hourEl 生 $dayEl，得助顺遂）"
            overcomes[dayEl] == hourEl -> "日克时（$dayEl 克 $hourEl，主控有成但费心）"
            overcomes[hourEl] == dayEl -> "时克日（$hourEl 克 $dayEl，外阻偏多须谨防）"
            else -> "$dayEl 与 $hourEl"
        }
    }

    private fun buildVerdict(day: Palace, hour: Palace, relation: String): String {
        return when (day to hour) {
            Palace.DA_AN to Palace.DA_AN -> "双安守静，百事稳妥顺遂，宜按既定节奏稳步前行。"
            Palace.DA_AN to Palace.LIU_LIAN -> "大局安稳而细节略显拖沓，耐住性子方能化滞为顺。"
            Palace.DA_AN to Palace.SU_XI -> "稳中见喜、文书得力，前期铺垫今日有望传来佳音。"
            Palace.DA_AN to Palace.CHI_KOU -> "根基虽稳但时逢白虎，谨防突发口舌破坏原有好局面。"
            Palace.DA_AN to Palace.XIAO_JI -> "青龙会六合，人际和合吉庆，宜守正交际、稳中生财。"
            Palace.DA_AN to Palace.KONG_WANG -> "大安逢空亡，宜守成自保，切忌盲目扩张以免徒劳落空。"

            Palace.LIU_LIAN to Palace.DA_AN -> "虽有牵绊纠缠，但终得大安托底，宜缓图稳进以待转机。"
            Palace.LIU_LIAN to Palace.LIU_LIAN -> "重重留连、进度偏缓，今日最宜减负复盘，切忌硬碰硬。"
            Palace.LIU_LIAN to Palace.SU_XI -> "先滞后通、云开见日，紧盯关键节点可迎来意外喜讯。"
            Palace.LIU_LIAN to Palace.CHI_KOU -> "玄武遇白虎，暗滞夹杂是非，务必低调留痕、远离争端。"
            Palace.LIU_LIAN to Palace.XIAO_JI -> "事虽磨蹭但有贵人相助，多协商沟通可化解僵局。"
            Palace.LIU_LIAN to Palace.KONG_WANG -> "久拖易生变数落空，与其纠缠无果不如及时止损整理。"

            Palace.SU_XI to Palace.DA_AN -> "喜讯落地、稳中有进，趁热打铁把好消息转化为长久成果。"
            Palace.SU_XI to Palace.LIU_LIAN -> "开局顺遂但收尾易拖延，关键事项需紧跟确认勿松懈。"
            Palace.SU_XI to Palace.SU_XI -> "双喜临门、贵时文书皆旺，宜果断推进核心目标与沟通。"
            Palace.SU_XI to Palace.CHI_KOU -> "喜中藏锋、火金相激，顺风时更要收敛言辞防小人口舌。"
            Palace.SU_XI to Palace.XIAO_JI -> "朱雀合六合，喜讯与人和兼得，极利谈判、合作与社交。"
            Palace.SU_XI to Palace.KONG_WANG -> "表面热闹而实质易虚，凡事须落到纸面与实处以防空欢喜。"

            Palace.CHI_KOU to Palace.DA_AN -> "外有口舌压力而内有定力化解，以静制动即可化险为夷。"
            Palace.CHI_KOU to Palace.LIU_LIAN -> "是非与拖延并见，切忌情绪化争执，凡事暂缓冷处理为上。"
            Palace.CHI_KOU to Palace.SU_XI -> "先遇小波折后见喜讯，把握沟通分寸可将争论转为突破。"
            Palace.CHI_KOU to Palace.CHI_KOU -> "双赤口白虎当令，口舌争斗风险高，今日以少言守静为第一要务。"
            Palace.CHI_KOU to Palace.XIAO_JI -> "虽有摩擦但得六合调停，主动示好与协商可化干戈为玉帛。"
            Palace.CHI_KOU to Palace.KONG_WANG -> "争执终归无益且易落空，与其消耗心力不如抽身避锋芒。"

            Palace.XIAO_JI to Palace.DA_AN -> "人和事顺、吉庆安康，适合稳固合作关系与推进日常要务。"
            Palace.XIAO_JI to Palace.LIU_LIAN -> "人情虽暖但落实偏慢，协议细节需耐心跟进以免久拖。"
            Palace.XIAO_JI to Palace.SU_XI -> "和合生喜、交关甚强，主动联系贵人或客户易得快速回音。"
            Palace.XIAO_JI to Palace.CHI_KOU -> "原本和顺却易因言语失当生隙，谈事重礼让、防口舌。"
            Palace.XIAO_JI to Palace.XIAO_JI -> "双小吉六合重叠，人和力极佳，宜合作签约、出行拜访。"
            Palace.XIAO_JI to Palace.KONG_WANG -> "情分虽在而事易落空，口头答应须落到具体时间与行动。"

            Palace.KONG_WANG to Palace.DA_AN -> "虽逢空亡少进益，幸得大安守底，安心修整即是今日之吉。"
            Palace.KONG_WANG to Palace.LIU_LIAN -> "空耗牵绊之象，切勿强求结果，专注清扫旧务与自我沉淀。"
            Palace.KONG_WANG to Palace.SU_XI -> "绝处逢喜、消息忽至，虽不宜贪大，但可把握眼前小确幸。"
            Palace.KONG_WANG to Palace.CHI_KOU -> "勾陈见白虎，既防计划落空又防无端是非，宜独处慎言。"
            Palace.KONG_WANG to Palace.XIAO_JI -> "事本虚浮但得人情补益，借助团队协作可化解部分落空风险。"
            Palace.KONG_WANG to Palace.KONG_WANG -> "双空亡宜静不宜动，今日最宜放空休养、复盘止损，静待新机。"

            else -> "日宫${day.displayName}配时宫${hour.displayName}（$relation），顺势而为、谨守分寸为佳。"
        }
    }

    private fun buildYiJi(day: Palace, hour: Palace): Pair<List<String>, List<String>> {
        val suitable = LinkedHashSet<String>()
        val avoid = LinkedHashSet<String>()

        suitable.addAll(day.defaultSuitable.take(2))
        suitable.addAll(hour.defaultSuitable.take(2))
        if (suitable.size < 3) {
            suitable.addAll(day.defaultSuitable)
        }

        avoid.addAll(day.defaultAvoid.take(2))
        avoid.addAll(hour.defaultAvoid.take(2))
        if (avoid.size < 3) {
            avoid.addAll(day.defaultAvoid)
        }

        return suitable.take(4) to avoid.take(4)
    }
}
