package com.xiaoliuren.app.core

import java.time.DayOfWeek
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

data class ShichenScheduleEntry(
    val shichen: ShichenInfo,
    val palace: Palace,
    val huangDao: HuangDaoHourInfo,
    val isCurrent: Boolean,
    val starLevel: Int,          // 2 = ⭐⭐ 黄金吉时, 1 = ⭐ 推荐吉时, 0 = 普通
    val conciseSuitable: String, // ✅ 宜（精炼贴合时段与星期）
    val conciseAvoid: String     // ❌ 忌
) {
    val sixGodAndResponse: String
        get() = "${palace.sixGod}/${palace.responseNumbersText}"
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
    val fiveElementRelation: String,
    val hourlySchedule: List<ShichenScheduleEntry>,
    val yuXiaJi: YuXiaJiDailyInfo
) {
    val guaLuText: String
        get() = "${monthPalace.displayName}(${monthPalace.sixGod}/${monthPalace.fiveElement}) → " +
            "${dayPalace.displayName}(${dayPalace.sixGod}/${dayPalace.fiveElement}) → " +
            "${hourPalace.displayName}(${hourPalace.sixGod}/${hourPalace.fiveElement})"

    fun toShichenTableMarkdown(): String = buildString {
        appendLine("| 时辰 | 时间 | 时宫 | 六神/应期 | 黄道 | ✅ 宜 | ❌ 忌 |")
        appendLine("|------|------|------|-----------|------|-------|-------|")
        hourlySchedule.forEach { row ->
            val tags = buildString {
                if (row.starLevel == 2) append(" ⭐⭐")
                else if (row.starLevel == 1) append(" ⭐")
                if (row.isCurrent) append(" ⬅️当前")
            }
            val hd = if (row.huangDao.isAuspicious) "${row.huangDao.godName}(吉)" else row.huangDao.godName
            appendLine(
                "| ${row.shichen.branch}$tags | ${row.shichen.shortRange} | ${row.palace.displayName} | ${row.sixGodAndResponse} | $hd | ${row.conciseSuitable} | ${row.conciseAvoid} |"
            )
        }
    }

    fun toFormattedCardText(): String = buildString {
        appendLine("【起卦时间】${snapshot.effectiveSolarDateText} ${snapshot.effectiveWeekdayText}（${snapshot.lunarDate.fullText} · ${snapshot.dayGanZhi.text}日 · ${snapshot.shichen.name}）")
        if (!snapshot.lateZiNotice.isNullOrBlank()) {
            appendLine("【晚子时说明】${snapshot.lateZiNotice}")
        }
        appendLine("【卦路】$guaLuText")
        appendLine("【判词】$verdict")
        appendLine("【宜忌卡】")
        appendLine("  宜：${suitableList.joinToString("；")}")
        appendLine("  忌：${avoidList.joinToString("；")}")
        appendLine("【全天十二时辰排盘】")
        append(toShichenTableMarkdown())
        appendLine("【应期】日宫「${dayPalace.displayName}」应期数字（${dayPalace.responseNumbersText}）：")
        responseDates.forEach { appendLine("  · ${it.displayText}") }
        appendLine("【方位】$directionHint")
        append("【玉匣记择日】财神${yuXiaJi.directions.wealthGod} / 喜神${yuXiaJi.directions.joyGod} / 福神${yuXiaJi.directions.fortuneGod} / 避五鬼${yuXiaJi.directions.avoidGhost}；建除「${yuXiaJi.jianChu.name}」；宿值「${yuXiaJi.mansion.name}」")
    }
}

object XiaoLiuRenCalculator {

    /**
     * Deterministic Xiao Liu Ren calculation (consistent with 《玉匣记·李淳风六壬时课》):
     * 1. Month palace: start from 大安(0), count lunarMonth -> (lunarMonth - 1) % 6
     * 2. Day palace: start from month palace, count lunarDay -> (monthIdx + lunarDay - 1) % 6
     * 3. Hour palace: start from day palace, count shichenNumber(1..12) -> (dayIdx + shichenNumber - 1) % 6
     */
    fun calculate(
        dateTime: LocalDateTime = LocalDateTime.now(),
        lateZiRule: LateZiRule = LateZiRule.TRADITIONAL_23,
        highlightCurrentShichen: Boolean = true
    ): XiaoLiuRenResult {
        val snapshot = LunarCalendar.snapshot(dateTime, lateZiRule)
        return calculateFromLunar(
            snapshot = snapshot,
            lunarMonth = snapshot.lunarDate.month,
            lunarDay = snapshot.lunarDate.day,
            shichenNumber = snapshot.shichen.number,
            highlightCurrentShichen = highlightCurrentShichen
        )
    }

    fun calculateForDateAndShichen(
        solarDate: LocalDate,
        hour24: Int,
        lateZiRule: LateZiRule = LateZiRule.TRADITIONAL_23,
        highlightCurrentShichen: Boolean = true
    ): XiaoLiuRenResult {
        val dt = solarDate.atTime(hour24.coerceIn(0, 23), 0, 0)
        return calculate(dt, lateZiRule, highlightCurrentShichen)
    }

    fun calculateFromLunar(
        snapshot: CalendarSnapshot,
        lunarMonth: Int,
        lunarDay: Int,
        shichenNumber: Int,
        highlightCurrentShichen: Boolean = true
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

        val baseDate = snapshot.effectiveDate
        val responseDates = dayPalace.responseDays.map { offset ->
            val targetDate = baseDate.plusDays(offset.toLong())
            val targetLunar = LunarCalendar.toLunar(targetDate)
            ResponseDateEntry(
                offsetDays = offset,
                solarDate = targetDate,
                solarDateText = LunarCalendar.formatSolarDate(targetDate),
                weekdayText = LunarCalendar.weekdayText(targetDate.dayOfWeek),
                lunarShortText = targetLunar.shortText
            )
        }

        val yuXiaJi = YuXiaJiEngine.evaluate(snapshot)
        val hourlySchedule = buildHourlySchedule(
            dayIdx = dayIdx,
            dayPalace = dayPalace,
            currentShichenNumber = if (highlightCurrentShichen) shichenNumber else -1,
            dayOfWeek = snapshot.effectiveDate.dayOfWeek,
            yuXiaJi = yuXiaJi
        )

        val relation = evaluateFiveElementRelation(dayPalace.fiveElement, hourPalace.fiveElement)
        val verdict = buildVerdict(dayPalace, hourPalace, relation)
        val (suitable, avoid) = buildYiJi(dayPalace, hourPalace)
        val directionHint = if (dayPalace.direction == "—") {
            "日宫「空亡」无特定吉方（—），可参考玉匣记财神${yuXiaJi.directions.wealthGod}、喜神${yuXiaJi.directions.joyGod}"
        } else {
            "日宫「${dayPalace.displayName}」${dayPalace.direction}；玉匣记财神${yuXiaJi.directions.wealthGod} · 喜神${yuXiaJi.directions.joyGod}"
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
            fiveElementRelation = relation,
            hourlySchedule = hourlySchedule,
            yuXiaJi = yuXiaJi
        )
    }

    private fun buildHourlySchedule(
        dayIdx: Int,
        dayPalace: Palace,
        currentShichenNumber: Int,
        dayOfWeek: DayOfWeek,
        yuXiaJi: YuXiaJiDailyInfo
    ): List<ShichenScheduleEntry> {
        val isFriday = dayOfWeek == DayOfWeek.FRIDAY
        val isWeekend = dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY

        return LunarCalendar.ALL_SHICHEN.map { sc ->
            val pIdx = (dayIdx + sc.number - 1) % 6
            val palace = Palace.byIndex(pIdx)
            val hd = yuXiaJi.huangDaoForShichen(sc.number)
            val isDoubleGood = palace == dayPalace && palace.isAuspicious
            val isActiveWaking = sc.number in 5..11 // 辰(07-09) .. 戌(19-21)

            val starLevel = when {
                isActiveWaking && isDoubleGood -> 2
                isActiveWaking && palace.isAuspicious && hd.isAuspicious -> 2
                isActiveWaking && palace.isAuspicious -> 1
                else -> 0
            }

            val (yi, ji) = conciseAdviceForSlot(
                shichenNum = sc.number,
                palace = palace,
                dayPalace = dayPalace,
                isFriday = isFriday,
                isWeekend = isWeekend
            )

            ShichenScheduleEntry(
                shichen = sc,
                palace = palace,
                huangDao = hd,
                isCurrent = sc.number == currentShichenNumber,
                starLevel = starLevel,
                conciseSuitable = yi,
                conciseAvoid = ji
            )
        }
    }

    private fun conciseAdviceForSlot(
        shichenNum: Int,
        palace: Palace,
        dayPalace: Palace,
        isFriday: Boolean,
        isWeekend: Boolean
    ): Pair<String, String> {
        val doublePrefix = if (palace == dayPalace && palace.isAuspicious) {
            "双${palace.displayName}："
        } else {
            ""
        }

        return when (shichenNum) {
            1 -> when (palace) { // 子 23-01
                Palace.DA_AN -> "安睡养神" to "熬夜"
                Palace.LIU_LIAN -> "早睡放下" to "翻旧账纠结"
                Palace.SU_XI -> "记下灵感再睡" to "刷手机熬夜"
                Palace.CHI_KOU -> "静卧息气" to "夜间争执"
                Palace.XIAO_JI -> "舒心入眠" to "深夜闲聊"
                Palace.KONG_WANG -> "放空早睡" to "胡思乱想"
            }
            2 -> when (palace) { // 丑 01-03
                Palace.DA_AN -> "深睡" to "熬夜"
                Palace.LIU_LIAN -> "睡" to "纠结"
                Palace.SU_XI -> "静睡" to "深夜冲动下单"
                Palace.CHI_KOU -> "安眠" to "情绪内耗"
                Palace.XIAO_JI -> "好眠" to "晚睡"
                Palace.KONG_WANG -> "沉睡" to "强撑工作"
            }
            3 -> when (palace) { // 寅 03-05
                Palace.DA_AN -> "安卧蓄能" to "惊扰作息"
                Palace.LIU_LIAN -> "继续睡" to "提前焦虑"
                Palace.SU_XI -> "早起记灵感" to "猛冲"
                Palace.CHI_KOU -> "安睡独处" to "烦躁动气"
                Palace.XIAO_JI -> "静心休养" to "过早劳神"
                Palace.KONG_WANG -> "熟睡" to "空想"
            }
            4 -> when (palace) { // 卯 05-07
                Palace.DA_AN -> "从容晨起、理清单" to "仓促赶点"
                Palace.LIU_LIAN -> "慢启动、吃好早饭" to "纠结拖拉"
                Palace.SU_XI -> "早起学习、定目标" to "急躁冒进"
                Palace.CHI_KOU -> "独处晨练" to "争论"
                Palace.XIAO_JI -> "温和沟通、晨间问候" to "闷气"
                Palace.KONG_WANG -> "拉伸放空、轻食" to "硬啃难题"
            }
            5 -> when (palace) { // 辰 07-09
                Palace.DA_AN -> "${doublePrefix}稳步开局、排优先级" to "临时大改"
                Palace.LIU_LIAN -> "核对旧事、留缓冲" to "催促拍板"
                Palace.SU_XI -> "${doublePrefix}发重要消息、抓先机" to "犹豫拖延"
                Palace.CHI_KOU -> "文字对齐、少口头争执" to "早上抬杠"
                Palace.XIAO_JI -> "${doublePrefix}轻协调：打招呼、对齐事项" to "闷头"
                Palace.KONG_WANG -> "收尾杂务、确认消息" to "盲目开新坑"
            }
            6 -> when (palace) { // 巳 09-11
                Palace.DA_AN -> "${doublePrefix}深耕核心任务、定方案" to "频繁切屏"
                Palace.LIU_LIAN -> "逐项复核、跟进卡点" to "硬推僵局"
                Palace.SU_XI -> "${doublePrefix}写文书、核心汇报、签约" to "光说不练"
                Palace.CHI_KOU -> "独立专注、书面留痕" to "正面硬刚"
                Palace.XIAO_JI -> "${doublePrefix}约谈协作、拜访对接" to "独断专行"
                Palace.KONG_WANG -> "杂务清底、整理归档" to "大事硬攻"
            }
            7 -> when (palace) { // 午 11-13
                Palace.DA_AN -> "${doublePrefix}${if (isFriday) "本周收口、定下周、承诺类事项" else "定大方向、签稳妥事项、午休"}" to "拖延"
                Palace.LIU_LIAN -> "午休缓一缓、复盘细节" to "急躁做决定"
                Palace.SU_XI -> "${doublePrefix}联络贵人、推进关键喜讯" to "错失时机"
                Palace.CHI_KOU -> "安静用餐午休、避口舌" to "饭局议论是非"
                Palace.XIAO_JI -> "${doublePrefix}约饭社交、温和谈合作" to "斤斤计较"
                Palace.KONG_WANG -> "彻底午休放空、不强求" to "带情绪硬干"
            }
            8 -> when (palace) { // 未 13-15
                Palace.DA_AN -> "${doublePrefix}稳推主线、落实计划" to "东张西望"
                Palace.LIU_LIAN -> "限时任务、清理积压" to "开大活"
                Palace.SU_XI -> "${doublePrefix}对外沟通、出阶段成果" to "拖拉犹豫"
                Palace.CHI_KOU -> "闭门做事、核对条款" to "情绪争辩"
                Palace.XIAO_JI -> "${doublePrefix}协商破冰、资源互换" to "闭门造车"
                Palace.KONG_WANG -> "轻度整理、防信息遗漏" to "高风险决策"
            }
            9 -> when (palace) { // 申 15-17
                Palace.DA_AN -> "${doublePrefix}稳妥收口、确认交付" to "临阵变卦"
                Palace.LIU_LIAN -> "耐心追进度、补齐遗漏" to "催得太急"
                Palace.SU_XI -> "${doublePrefix}${if (isFriday) "发周报、推进落地、要反馈" else "发汇报、推进落地、对外联络"}" to "憋着"
                Palace.CHI_KOU -> "就事论事、留书面纪要" to "扯皮甩锅"
                Palace.XIAO_JI -> "${doublePrefix}团队收尾、约见合作方" to "孤立单干"
                Palace.KONG_WANG -> "二次核对、止损减负" to "轻信口头画饼"
            }
            10 -> when (palace) { // 酉 17-19
                Palace.DA_AN -> "${doublePrefix}平稳下班、回家安顿" to "无意义加班"
                Palace.LIU_LIAN -> "收好尾项、慢步通勤" to "把烦恼带回家"
                Palace.SU_XI -> "${doublePrefix}收好消息、轻快收尾" to "拖泥带水"
                Palace.CHI_KOU -> "独处下班、少说话" to "抬杠"
                Palace.XIAO_JI -> "${doublePrefix}朋友小聚、温和交流" to "冷场疏远"
                Palace.KONG_WANG -> "按时下班、精简晚间安排" to "强求应酬"
            }
            11 -> when (palace) { // 戌 19-21
                Palace.DA_AN -> "${doublePrefix}陪家人、静心复盘与规划" to "折腾变动"
                Palace.LIU_LIAN -> "散步放松、泡澡解乏" to "反复内耗"
                Palace.SU_XI -> "${doublePrefix}联络亲友、学习充电" to "浮躁刷屏"
                Palace.CHI_KOU -> "独处看书、远离争论" to "家庭或群聊抬杠"
                Palace.XIAO_JI -> "${doublePrefix}约明天！社交布局、和合相聚" to "熬夜"
                Palace.KONG_WANG -> "断舍离、早早洗漱准备睡" to "冲动消费"
            }
            else -> when (palace) { // 亥 21-23
                Palace.DA_AN -> "23点前安睡、养精蓄锐" to "深夜折腾"
                Palace.LIU_LIAN -> "放下手机、助眠放松" to "越想越睡不着"
                Palace.SU_XI -> "写明日三件事后早睡" to "亢奋晚睡"
                Palace.CHI_KOU -> "静音勿扰、平和入睡" to "深夜发消息吵架"
                Palace.XIAO_JI -> "温馨睡前聊天、早休息" to "熬夜透支"
                Palace.KONG_WANG -> "23点睡" to if (isFriday || isWeekend) "深夜狂欢" else "熬夜硬撑"
            }
        }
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
