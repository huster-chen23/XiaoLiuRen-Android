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

    /**
     * Traditional 3-number Xiao Liu Ren divination (三数报数起卦法):
     * Any 3 positive integers (n1, n2, n3) -> 初宫(n1) -> 中宫(n2) -> 末宫(n3).
     */
    fun calculateByThreeNumbers(
        n1: Int,
        n2: Int,
        n3: Int,
        baseDateTime: LocalDateTime = LocalDateTime.now(),
        lateZiRule: LateZiRule = LateZiRule.TRADITIONAL_23
    ): XiaoLiuRenResult {
        val a = n1.coerceAtLeast(1)
        val b = n2.coerceAtLeast(1)
        val c = n3.coerceAtLeast(1)
        val snap = LunarCalendar.snapshot(baseDateTime, lateZiRule)
        val m1 = ((a - 1) % 6) + 1
        val d2 = ((b - 1) % 6) + 1
        val h3 = ((c - 1) % 6) + 1
        return calculateFromLunar(
            snapshot = snap,
            lunarMonth = m1,
            lunarDay = d2,
            shichenNumber = h3,
            highlightCurrentShichen = false
        )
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
                Palace.DA_AN -> "安睡养神、睡前远离屏幕静心入眠" to "熬夜折腾、深夜临时做决定"
                Palace.LIU_LIAN -> "早睡放下、明日事留给明日再解" to "躺床翻旧账纠结、越想越失眠"
                Palace.SU_XI -> "随手记下突发灵感后安心睡觉" to "刷短视频熬夜、情绪亢奋晚睡"
                Palace.CHI_KOU -> "开启勿扰静卧息气、平复心情" to "深夜发消息争执、群聊抬杠"
                Palace.XIAO_JI -> "舒心道晚安后早早入眠养气色" to "深夜长聊透支精力、吃重口宵夜"
                Palace.KONG_WANG -> "放空大脑早点睡、减少精力内耗" to "胡思乱想焦虑未来、硬扛加班"
            }
            2 -> when (palace) { // 丑 01-03
                Palace.DA_AN -> "深度熟睡养肝血、保持安静休息" to "通宵熬夜、打乱生物钟"
                Palace.LIU_LIAN -> "安心睡觉、醒了也别看手机时间" to "半夜醒来反复纠结未完琐事"
                Palace.SU_XI -> "静睡蓄能，为白天好消息攒精神" to "凌晨冲动网购下单、情绪上头"
                Palace.CHI_KOU -> "踏实安眠、用睡眠化解白虎燥气" to "深夜情绪内耗、回忆不快旧事"
                Palace.XIAO_JI -> "香甜好眠、身心舒展自然修复" to "晚睡不歇、耗损次日好人缘"
                Palace.KONG_WANG -> "彻底沉睡休息、别勉强自己清醒" to "凌晨强撑赶工、效率低易出错"
            }
            3 -> when (palace) { // 寅 03-05
                Palace.DA_AN -> "安卧蓄能，自然醒可做轻度冥想" to "惊扰作息、急躁焦虑赶时间"
                Palace.LIU_LIAN -> "继续安睡补觉、不必急着起床" to "天未亮就开始提前担忧琐事"
                Palace.SU_XI -> "若早醒可速记灵感、构思今日要点" to "精力未满就急于猛冲高强度事"
                Palace.CHI_KOU -> "安睡独处、给身心留足缓冲空间" to "起夜烦躁动气、带火气开启一天"
                Palace.XIAO_JI -> "静心休养、迎接顺遂和合的一天" to "过早劳神费力、打破清静节奏"
                Palace.KONG_WANG -> "熟睡养神，醒后喝温水慢舒展" to "清晨空想忧虑、胡乱自我怀疑"
            }
            4 -> when (palace) { // 卯 05-07
                Palace.DA_AN -> "从容晨起、吃好早餐并列今日清单" to "赖床慌忙赶点、打乱全天节奏"
                Palace.LIU_LIAN -> "慢启动、核对通勤物品与日程" to "出门磨蹭纠结、临时到处找东西"
                Palace.SU_XI -> "早起读书学习、明确核心突破目标" to "急躁冒进、忽略细节仓促出发"
                Palace.CHI_KOU -> "独处晨练拉伸、听轻音乐稳情绪" to "一大早与家人/路人争论较真"
                Palace.XIAO_JI -> "温和问候重要的人、轻松开启一天" to "闷气不语、把小事憋成情绪隔阂"
                Palace.KONG_WANG -> "拉伸放空、清淡饮食先做小事热身" to "刚醒就硬啃高难度复杂大活"
            }
            5 -> when (palace) { // 辰 07-09
                Palace.DA_AN -> "${doublePrefix}稳步开局、排好前三优先级任务" to "临时大改计划、被突发杂事带偏"
                Palace.LIU_LIAN -> "核对旧邮件与遗留卡点、预留缓冲" to "一早就急躁催促他人立刻拍板"
                Palace.SU_XI -> "${doublePrefix}发关键消息、预约贵人与定主日程" to "犹豫拖延错失上午最佳响应窗口"
                Palace.CHI_KOU -> "用文字清单对齐需求、减少口头争辩" to "晨会抬杠、语气冲撞引发对立"
                Palace.XIAO_JI -> "${doublePrefix}轻协调：主动打招呼、对齐收尾与协作" to "闷头单干不沟通、积压信息差"
                Palace.KONG_WANG -> "清理收尾杂务、二次确认会议与消息" to "盲目开新坑、轻信未核实传闻"
            }
            6 -> when (palace) { // 巳 09-11
                Palace.DA_AN -> "${doublePrefix}深度专注核心主业、稳扎稳打定方案" to "频繁切屏分心、盲目跨界折腾"
                Palace.LIU_LIAN -> "逐项复核数据条款、耐心疏通堵点" to "面对僵局硬推硬撞、情绪失控"
                Palace.SU_XI -> "${doublePrefix}谈事首选：写文书、汇报、谈判签约" to "光说不练、只口头聊不落书面"
                Palace.CHI_KOU -> "独立专注干实事、沟通全程书面留痕" to "正面硬刚争输赢、卷入职场是非"
                Palace.XIAO_JI -> "${doublePrefix}约谈合作、拜访对接、推进团队共识" to "固执独断、拒绝他人善意建议"
                Palace.KONG_WANG -> "杂务清底、整理归档文件与邮箱" to "强攻核心大单、盲目立下重承诺"
            }
            7 -> when (palace) { // 午 11-13
                Palace.DA_AN -> "${doublePrefix}${if (isFriday) "本周收口、定下周计划与稳妥承诺" else "定关键方向、处理稳妥大事、安心午休"}" to "拖延观望、错过稳中求成良机"
                Palace.LIU_LIAN -> "好好午休缓一缓、复盘上午细节" to "带着疲惫急躁拍板做重大决定"
                Palace.SU_XI -> "${doublePrefix}联络贵人发好消息、趁热推进关键事" to "午间松懈拖拉、白白错失贵时"
                Palace.CHI_KOU -> "安静用餐午休、避开是非饭局与闲聊" to "饭桌上议论他人或谈崩敏感话题"
                Palace.XIAO_JI -> "${doublePrefix}约饭社交、温和谈合作、拉近人际" to "因小钱或小面子斤斤计较伤和气"
                Palace.KONG_WANG -> "彻底午休放空充电、不勉强求产出" to "带烦躁情绪硬干、徒劳无功"
            }
            8 -> when (palace) { // 未 13-15
                Palace.DA_AN -> "${doublePrefix}稳推主线交付、按部就班落实方案" to "东张西望三心二意、频繁换思路"
                Palace.LIU_LIAN -> "做限时小任务、清理积压收尾细节" to "新开周期长风险高的大活"
                Palace.SU_XI -> "${doublePrefix}对外沟通对接、冲刺输出阶段成果" to "犯困拖拉、把急事压到下班前"
                Palace.CHI_KOU -> "闭门做事、逐字核对合同与关键条款" to "情绪化争辩甩锅、放大分歧"
                Palace.XIAO_JI -> "${doublePrefix}协商破冰、资源互换、二次沟通促成" to "闭门造车、错过合作补救窗口"
                Palace.KONG_WANG -> "轻度整理资料、防消息漏看与衔接空档" to "做大额花钱或高风险投资决策"
            }
            9 -> when (palace) { // 申 15-17
                Palace.DA_AN -> "${doublePrefix}稳妥收口交付、确认成果与明日衔接" to "临近收尾突然推翻重来、自乱阵脚"
                Palace.LIU_LIAN -> "耐心追进进度、补齐遗漏附件与反馈" to "语气焦躁连环催促反遭抵触"
                Palace.SU_XI -> "${doublePrefix}${if (isFriday) "发周报、推进落地、主动要关键反馈" else "发汇报、推落地、主动联系客户贵人"}" to "憋着不说、把好成果藏着掖着"
                Palace.CHI_KOU -> "就事论事沟通、所有结论留书面纪要" to "扯皮推诿、因口快得罪关键人"
                Palace.XIAO_JI -> "${doublePrefix}团队协同收尾、约见合作方或朋友" to "孤立单干、拒绝配合他人节奏"
                Palace.KONG_WANG -> "二次核对防遗漏、及时止损减负" to "轻信对方口头画饼、当场草率答应"
            }
            10 -> when (palace) { // 酉 17-19
                Palace.DA_AN -> "${doublePrefix}平稳下班交接、回家安顿享受生活" to "无意义盲目加班、透支身心"
                Palace.LIU_LIAN -> "收好手头尾项、慢步通勤切换状态" to "把白天烦心事带回家反复咀嚼"
                Palace.SU_XI -> "${doublePrefix}查收好消息、轻快收尾或约良师益友" to "拖泥带水、错失晚间好心情"
                Palace.CHI_KOU -> "独处下班听歌放松、少说话避拥堵争执" to "下班路上或回家抬杠发脾气"
                Palace.XIAO_JI -> "${doublePrefix}朋友小聚用餐、温和交流增进感情" to "冷场疏远、敷衍真心待你的人"
                Palace.KONG_WANG -> "按时下班精简晚间安排、省心省力" to "勉强凑无效社交局、花钱又累心"
            }
            11 -> when (palace) { // 戌 19-21
                Palace.DA_AN -> "${doublePrefix}陪伴家人、静心复盘今日与规划明天" to "折腾大变动、刷负面消息扰心神"
                Palace.LIU_LIAN -> "散步拉伸、泡澡泡脚释放一天压力" to "反复内耗纠结、拿别人标准逼自己"
                Palace.SU_XI -> "${doublePrefix}联络亲友、阅读学习充电、记好点子" to "浮躁刷屏、过度兴奋影响入睡"
                Palace.CHI_KOU -> "独处看书追剧、远离群聊争辩与是非" to "家庭拌嘴、网上与人对线抬杠"
                Palace.XIAO_JI -> "${doublePrefix}约明天！社交布局、温馨相聚促和合" to "玩得太晚熬夜、破坏规律作息"
                Palace.KONG_WANG -> "断舍离整理房间、早早洗漱准备休息" to "直播间冲动消费、买用不上的东西"
            }
            else -> when (palace) { // 亥 21-23
                Palace.DA_AN -> "23点前安睡、听白噪音养精蓄锐" to "深夜折腾杂事、睡前吃太饱"
                Palace.LIU_LIAN -> "放下手机调暗灯光、冥想助眠放松" to "越想未完之事越清醒睡不着"
                Palace.SU_XI -> "写下明日3件重点后安心早睡" to "情绪亢奋刷手机到半夜"
                Palace.CHI_KOU -> "手机静音勿扰、平和心态安心入睡" to "深夜发情绪化消息引发争吵"
                Palace.XIAO_JI -> "温馨睡前聊天、心怀喜悦早点休息" to "熬夜透支消耗次日好状态"
                Palace.KONG_WANG -> "23点准时睡觉、彻底放空休整" to if (isFriday || isWeekend) "深夜狂欢熬大夜、透支周末精力" else "熬夜硬撑、明日头昏效率低"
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
