package com.xiaoliuren.app.core

import java.time.LocalDate

// ==================== 1. 《诸葛武侯选择逐年出行图》自动查表（卷二 p.115-116） ====================

data class ZhugeTravelVerdict(
    val generalGroup: String,  // 上元将军(四孟月) / 中元将军(四仲月) / 下元将军(四季月)
    val dayTitle: String,      // 顺阳 / 天门 / 青龙头 / 白虎足 ...
    val isAuspicious: Boolean,
    val levelTag: String,      // 大吉 / 吉 / 大凶
    val originalText: String,  // 原书第115-116页逐字断语
    val plainAdvice: String
)

object ZhugeTravelEngine {

    private val UPPER_6 = listOf(
        ZhugeTravelVerdict("上元将军 · 四孟月(正/四/七/十月)", "顺阳日", true, "吉", "顺阳日出行者，去处通达，好人相逢，求财得意，争讼有理。", "今日出行顺畅通达，容易遇到友善靠谱的合作方，利洽谈与求财。"),
        ZhugeTravelVerdict("上元将军 · 四孟月(正/四/七/十月)", "堂房日", true, "大吉", "堂房日出行者，神道不在宅中，求财称意，贵人得遇，大吉。", "极佳的外出奔波日，外出跑单、拜访容易遇见关键贵人。"),
        ZhugeTravelVerdict("上元将军 · 四孟月(正/四/七/十月)", "金堂日", true, "大吉", "金堂日出行者，贵人相遇，财利通达，词讼有理，此日用之大吉。", "利出差签约、商务对接与讨回公道，财路与人脉双顺。"),
        ZhugeTravelVerdict("上元将军 · 四孟月(正/四/七/十月)", "金库日", false, "大凶", "金库日出行者，车马不成，求财反失，路逢贼盗，大有失误，大凶。", "传统出行慎日：易遇行程延误或钱财疏漏，若必须出行请提早出发并管好随身财物。"),
        ZhugeTravelVerdict("上元将军 · 四孟月(正/四/七/十月)", "宝仓日", true, "大吉", "宝仓日出行者，利见大人，求事遂心，百事如意，衣锦还乡，大吉。", "上等出行大吉日，非常适合见领导、大客户或开启重要差旅。"),
        ZhugeTravelVerdict("上元将军 · 四孟月(正/四/七/十月)", "贼盗日", false, "大凶", "贼盗日出行者，百事不利，枷锁临身，宜回避，不可用。", "出行防意外纠纷与财物失窃，长途远行建议改期或尽量保持低调稳妥。")
    )

    private val MIDDLE_7 = listOf(
        ZhugeTravelVerdict("中元将军 · 四仲月(二/五/八/十一月)", "天门日", true, "大吉", "天门日出行者，凡事遂心，所求和合，去处通达，此日用之大吉。", "开门大吉之象，出差、旅游、探亲皆顺风顺水、诸事和合。"),
        ZhugeTravelVerdict("中元将军 · 四仲月(二/五/八/十一月)", "天堂日", true, "大吉", "天堂日出行者，所求顺遂，贵人接引，买卖亨通，诸事如意，大吉。", "非常适合商业拜访、跑市场与合作洽谈，自带贵人接引好运。"),
        ZhugeTravelVerdict("中元将军 · 四仲月(二/五/八/十一月)", "天财日", true, "大吉", "天财日出行者，主通达，好人相逢，百事和顺，大吉（原书注慎强求横财）。", "行程顺心、人际友善，以平和稳健心态办事收获最佳。"),
        ZhugeTravelVerdict("中元将军 · 四仲月(二/五/八/十一月)", "天仓日", true, "大吉", "天仓日出行者，见官得喜，财谷丰盈，凡事顺和，此日用之大吉。", "利述职汇报、拜见前辈领导及推进财务收获类行程。"),
        ZhugeTravelVerdict("中元将军 · 四仲月(二/五/八/十一月)", "天阳日", true, "大吉", "天阳日出行者，求财得财，求婚得婚，百事和合，此日用之大吉。", "阳气明朗大吉，商务出行、相亲约会、访友皆相宜。"),
        ZhugeTravelVerdict("中元将军 · 四仲月(二/五/八/十一月)", "天候日", false, "大凶", "天候日出行者，吉少凶多，主有口舌是非，此日大凶。", "途中谨防情绪上头或路怒争执，重要远行尽量错开或预留缓冲。"),
        ZhugeTravelVerdict("中元将军 · 四仲月(二/五/八/十一月)", "天盗 / 天贼日", false, "大凶", "天盗、天贼日出行者，求财不成，主有失脱，官事无理，大凶。", "出门务必盯紧钱包、证件、行李与合同细节，防小失误与破财。")
    )

    private val LOWER_8 = listOf(
        ZhugeTravelVerdict("下元将军 · 四季月(三/六/九/十二月)", "青龙头日", true, "大吉", "青龙头日出行者，宜鸡鸣时或卯时出门，求财通达，百事大吉。", "上佳出行日！尤其适合早起趁清晨出发，全天一路绿灯。"),
        ZhugeTravelVerdict("下元将军 · 四季月(三/六/九/十二月)", "青龙胁日", true, "大吉", "青龙胁日出行者，求财遂心，凡事满意，东南西北任行，大吉。", "四方皆通的大吉出行日，方向不拘、办事称心。"),
        ZhugeTravelVerdict("下元将军 · 四季月(三/六/九/十二月)", "青龙足日", false, "大凶", "青龙足日出行者，求财不得，见官没理，凡事不宜用此日，大凶。", "出门容易跑空或遇沟通阻碍，重要出差建议提前/延后一天。"),
        ZhugeTravelVerdict("下元将军 · 四季月(三/六/九/十二月)", "白虎头日", true, "大吉", "白虎头日出行者，主宜远行，求财必得，去处通达，此日用之大吉。", "极利跨城长途出差与开拓外地新业务，行动力十足。"),
        ZhugeTravelVerdict("下元将军 · 四季月(三/六/九/十二月)", "白虎胁日", true, "大吉", "白虎胁日出行者，求财如意，东西任行，南北顺利，好人相逢，大吉。", "旅途顺遂、东南西北皆宜，容易结识有帮助的新朋友。"),
        ZhugeTravelVerdict("下元将军 · 四季月(三/六/九/十二月)", "白虎足日", false, "大凶", "白虎足日出行者，不宜远行，作事不成，求财不利，此日大凶。", "远行偏阻滞，适合就近处理事务；若需外出请放低预期稳步推进。"),
        ZhugeTravelVerdict("下元将军 · 四季月(三/六/九/十二月)", "朱雀日", false, "大凶", "朱雀日出行者，求财不得，主反失财，见官无理，此日用之大凶。", "出行防花冤枉钱与口舌纠纷，订票消费多比价核对。"),
        ZhugeTravelVerdict("下元将军 · 四季月(三/六/九/十二月)", "玄武日", false, "大凶", "玄武日出行者，主招口舌，百事不利，不可用之，此日大凶。", "易生行程暗滞或误会，出门留足提前量并书面确认行程细节。")
    )

    fun lookup(lunarMonth: Int, lunarDay: Int): ZhugeTravelVerdict {
        val m = lunarMonth.coerceIn(1, 12)
        val d = lunarDay.coerceIn(1, 30)
        return when (m) {
            1, 4, 7, 10 -> UPPER_6[(d - 1) % 6]
            2, 5, 8, 11 -> MIDDLE_7[(d - 1) % 7]
            else -> LOWER_8[(d - 1) % 8]
        }
    }
}

// ==================== 2. 「当日全神煞深度体检」（卷二全部11个冷门深层凶煞） ====================

data class DeepTabooCheckItem(
    val name: String,
    val sourcePage: String,
    val isHit: Boolean,
    val tabooScope: String,
    val detailText: String
)

data class FullSpiritsAuditReport(
    val snapshot: CalendarSnapshot,
    val baseDaily: YuXiaJiDailyInfo,
    val deepChecks: List<DeepTabooCheckItem>,
    val overallSummary: String
) {
    val hitDeepTaboos: List<DeepTabooCheckItem> get() = deepChecks.filter { it.isHit }
    val safeDeepTaboos: List<DeepTabooCheckItem> get() = deepChecks.filterNot { it.isHit }
}

object DeepSpiritsAuditEngine {

    // 卷二 p.95《伏断日》：日支对应二十八宿
    private val FUDUAN_MANSION_BY_BRANCH = arrayOf(
        "虚日鼠", "斗木獬", "室火猪", "女土蝠", "箕水豹", "房日兔",
        "角木蛟", "张月鹿", "鬼金羊", "觜火猴", "胃土雉", "壁水貐"
    )

    // 卷二 p.97《上朔日》：年干对应日干支
    private val SHANG_SHUO_BY_YEAR_STEM = arrayOf(
        "癸亥", "己巳", "乙亥", "辛巳", "丁亥", "癸巳", "己亥", "乙巳", "辛亥", "丁巳"
    )

    // 卷二 p.98《火星日》
    private val HUOXING_MENG = setOf("乙丑", "甲戌", "癸未", "壬辰", "辛丑", "庚戌", "己未")
    private val HUOXING_ZHONG = setOf("甲子", "癸酉", "壬午", "辛卯", "庚子", "己酉", "戊午")
    private val HUOXING_JI = setOf("壬申", "辛巳", "庚寅", "己亥", "戊申", "丁巳")

    // 卷二 p.98-99《九土鬼日》
    private val JIU_TU_GUI = setOf("乙酉", "癸巳", "甲午", "辛丑", "壬寅", "己酉", "庚戌", "丁巳", "戊午")

    // 卷二 p.92《枯焦日》：逐月对应地支
    private val KU_JIAO_BRANCH = arrayOf("辰", "丑", "戌", "未", "卯", "子", "酉", "午", "寅", "亥", "申", "巳")

    // 卷二 p.92 & p.98《长短星》：逐月对应农历日
    private val CHANG_DUAN_XING = arrayOf(
        setOf(7, 21), setOf(4, 19), setOf(1, 16), setOf(9, 25),
        setOf(15, 25), setOf(10, 20), setOf(8, 22), setOf(4, 5, 18, 19),
        setOf(3, 4, 16, 17), setOf(1, 14), setOf(11, 22), setOf(9, 25)
    )

    fun audit(date: LocalDate): FullSpiritsAuditReport {
        val snap = LunarCalendar.snapshot(date.atTime(12, 0), LateZiRule.MODERN_00)
        val base = YuXiaJiEngine.evaluate(snap)
        val gz = snap.dayGanZhi
        val m = snap.lunarDate.month.coerceIn(1, 12)
        val d = snap.lunarDate.day.coerceIn(1, 30)
        val mIdx = m - 1

        val checks = mutableListOf<DeepTabooCheckItem>()

        // 1. 伏断日 (p.95)
        val expectedFdMansion = FUDUAN_MANSION_BY_BRANCH[gz.branchIndex]
        val hitFuDuan = base.mansion.name == expectedFdMansion
        checks.add(
            DeepTabooCheckItem(
                "伏断日", "卷二 p.95", hitFuDuan,
                "宜断乳/除虫；忌嫁娶开启长期大事",
                if (hitFuDuan) "今日${gz.branch}日恰逢「${base.mansion.name}」，命中伏断日（宜断舍离/收尾，忌签长期新约）。"
                else "未犯（${gz.branch}日逢${expectedFdMansion}始为伏断，今日值为${base.mansion.name}）。"
            )
        )

        // 2. 上兀下兀日 (p.96-97: 阳年正月初一起小吉(4), 阴年正月初一起留连(1); 逢留连(1)/赤口(3)即上/下兀)
        val isYangYear = (snap.yearGanZhi.branchIndex % 2) == 0
        val startPalace = if (isYangYear) 4 else 1
        val wuIdx = (startPalace + (m - 1) + (d - 1)) % 6
        val hitShangWu = wuIdx == 1
        val hitXiaWu = wuIdx == 3
        checks.add(
            DeepTabooCheckItem(
                "上兀 / 下兀日", "卷二 p.96-97", hitShangWu || hitXiaWu,
                "忌上官赴任、临政亲民",
                when {
                    hitShangWu -> "命中「上兀日」（原书注对应留连暗滞），入职履新或重要汇报宜稳慎留痕。"
                    hitXiaWu -> "命中「下兀日」（原书注对应赤口口舌），职场对外沟通谨防言语摩擦。"
                    else -> "未犯上兀、下兀日，履职沟通无此忌。"
                }
            )
        )

        // 3. 上朔日 (p.97)
        val shangShuoGz = SHANG_SHUO_BY_YEAR_STEM[snap.yearGanZhi.stemIndex]
        val hitShangShuo = gz.text == shangShuoGz
        checks.add(
            DeepTabooCheckItem(
                "上朔日", "卷二 p.97", hitShangShuo,
                "忌宴会作乐与盛大庆典",
                if (hitShangShuo) "今日为${snap.yearGanZhi.stem}年之「${shangShuoGz}」上朔日（阴阳德尽），大型宴请庆典宜避。"
                else "未犯（${snap.yearGanZhi.stem}年仅忌${shangShuoGz}日）。"
            )
        )

        // 4. 火星日 (p.98)
        val huoSet = when (m) {
            1, 4, 7, 10 -> HUOXING_MENG
            2, 5, 8, 11 -> HUOXING_ZHONG
            else -> HUOXING_JI
        }
        val hitHuo = gz.text in huoSet
        checks.add(
            DeepTabooCheckItem(
                "火星日（打头火）", "卷二 p.98", hitHuo,
                "防急躁上火与动土修造；见水德则化",
                if (hitHuo) "命中${snap.lunarDate.monthText}火星日（${gz.text}），注意防火防燥、慎重大修造。"
                else "未犯本月火星日。"
            )
        )

        // 5. 九土鬼日 (p.98-99)
        val hitJiuTu = gz.text in JIU_TU_GUI
        checks.add(
            DeepTabooCheckItem(
                "九土鬼日", "卷二 p.98-99", hitJiuTu,
                "忌动土、入宅、交易（逢吉神可解）",
                if (hitJiuTu) {
                    val relief = if (base.auspiciousTags.isNotEmpty()) "，幸今日有吉神相并，原书云「有吉星相并则不忌」。" else "，且无强吉星化解，动土交易宜缓。"
                    "命中九土鬼日（${gz.text}）$relief"
                } else "未犯九土鬼日。"
            )
        )

        // 6. 灭没日 (p.99: 朔角/望亢/弦虚/晦娄)
        val hitMieMei = (d == 1 && base.mansion.name == "角木蛟") ||
            (d == 15 && base.mansion.name == "亢金龙") ||
            ((d == 7 || d == 8 || d == 22 || d == 23) && base.mansion.name == "虚日鼠") ||
            ((d == 29 || d == 30) && base.mansion.name == "娄金狗")
        checks.add(
            DeepTabooCheckItem(
                "灭没日", "卷二 p.99", hitMieMei,
                "忌造酒、合酱、开业大计",
                if (hitMieMei) "农历${snap.lunarDate.dayText}恰值「${base.mansion.name}」，合卷二灭没日诀，大事宜缓。"
                else "未犯灭没日。"
            )
        )

        // 7. 水痕日 (p.99)
        val firstOfMonth = date.minusDays((d - 1).toLong())
        val isBigMonth = LunarCalendar.toLunar(firstOfMonth.plusDays(29)).month == m
        val shuiHenSet = if (isBigMonth) setOf(1, 7, 11, 17, 23) else setOf(2, 7, 12, 18, 24)
        val hitShuiHen = d in shuiHenSet
        checks.add(
            DeepTabooCheckItem(
                "水痕日", "卷二 p.99", hitShuiHen,
                "忌行船、涉水、修池穿井",
                if (hitShuiHen) "本月为${if (isBigMonth) "大月" else "小月"}，农历${snap.lunarDate.dayText}命中水痕日，涉水出行与水电施工多留心。"
                else "未犯水痕日。"
            )
        )

        // 8. 枯焦日 (p.92)
        val hitKuJiao = gz.branch == KU_JIAO_BRANCH[mIdx]
        checks.add(
            DeepTabooCheckItem(
                "枯焦日", "卷二 p.92", hitKuJiao,
                "忌栽种与开启生发类事项",
                if (hitKuJiao) "${snap.lunarDate.monthText}逢${gz.branch}日为枯焦日，不宜种花栽树或强启新芽项目。"
                else "未犯枯焦日。"
            )
        )

        // 9. 长短星 (p.92 & p.98)
        val hitChangDuan = d in CHANG_DUAN_XING[mIdx]
        checks.add(
            DeepTabooCheckItem(
                "长短星", "卷二 p.92/98", hitChangDuan,
                "原书注忌裁衣、大额纳财与立契",
                if (hitChangDuan) "农历${snap.lunarDate.dayText}命中${snap.lunarDate.monthText}长短星，大额购置衣物或签合同多核对细节。"
                else "未犯长短星。"
            )
        )

        // 10. 重丧日 (p.91)
        val hitChongSang = when (m) {
            1, 7 -> gz.stem in setOf("庚", "甲")
            2, 8 -> gz.stem in setOf("乙", "辛")
            5, 11 -> gz.stem in setOf("丁", "癸")
            4, 10 -> gz.stem in setOf("丙", "壬")
            else -> gz.stem in setOf("戊", "己")
        }
        checks.add(
            DeepTabooCheckItem(
                "重丧日", "卷二 p.91", hitChongSang,
                "传统丧葬大忌日（日常工作影响极小）",
                if (hitChongSang) "今日天干「${gz.stem}」合${snap.lunarDate.monthText}重丧日，传统仅忌丧葬事，现代日常事务无需焦虑。"
                else "未犯重丧日。"
            )
        )

        // 11. 反支日 (p.91 & p.112: 按本月农历初一地支推算)
        val firstDayBranch = LunarCalendar.dayGanZhi(firstOfMonth).branchIndex
        val fanZhiStart = when (firstDayBranch) {
            10, 11 -> 1 // 戌亥 -> 初一反支
            8, 9 -> 2   // 申酉 -> 初二反支
            6, 7 -> 3   // 午未 -> 初三反支
            4, 5 -> 4   // 辰巳 -> 初四反支
            2, 3 -> 5   // 寅卯 -> 初五反支
            else -> 6   // 子丑 -> 初六反支
        }
        val hitFanZhi = d >= fanZhiStart && (d - fanZhiStart) % 6 == 0
        checks.add(
            DeepTabooCheckItem(
                "反支日", "卷二 p.91/112", hitFanZhi,
                "忌进表上疏、陈词讼（汇报申诉宜稳妥）",
                if (hitFanZhi) "本月朔日为${LunarCalendar.BRANCHES[firstDayBranch]}日，推得今日命中反支日，提交正式申诉或向上汇报宜再三润色。"
                else "未犯反支日。"
            )
        )

        val deepHitCount = checks.count { it.isHit }
        val summary = when {
            base.auspiciousTags.size >= 2 && deepHitCount <= 1 && base.tabooWarnings.isEmpty() ->
                "综合体检：上吉清宁！吉神汇聚且几乎无深层冷门凶煞干扰，极利推进重要事项。"
            deepHitCount == 0 && base.tabooWarnings.isEmpty() ->
                "综合体检：清净平稳！11 项深层冷门凶煞全部安全通过，放心按小六壬吉时行事。"
            deepHitCount >= 3 ->
                "综合体检：今日冷门神煞重叠较多（命中 $deepHitCount 项），古书讲究「吉神可制凶煞、避开所忌专事即可」，日常常规工作照常推进。"
            else ->
                "综合体检：命中 $deepHitCount 项专项冷门煞（多为单一事项避忌，例如涉水/动土/宴会等），只要不撞对应忌项即可平稳度过。"
        }

        return FullSpiritsAuditReport(
            snapshot = snap,
            baseDaily = base,
            deepChecks = checks,
            overallSummary = summary
        )
    }
}

// ==================== 3. 婚嫁深层自动算日（卷三 p.158-163：不将吉日 / 禁婚年 / 翁姑禁忌 / 周堂图） ====================

data class ProhibitedYearAudit(
    val targetYear: Int,
    val yearGanZhi: String,
    val maleProhibited: Boolean,
    val maleRuleText: String,
    val femaleProhibited: Boolean,
    val femaleRuleText: String,
    val parentInLawTabooText: String,
    val dangLiangGouJiaoDays: String
)

data class ZhouTangDayInfo(
    val lunarDay: Int,
    val isBigMonth: Boolean,
    val palaceName: String,     // 夫/姑/堂/厨/灶/妇/弟/翁
    val isAuspicious: Boolean,
    val verdictText: String
)

data class BuJiangCandidate(
    val solarDate: LocalDate,
    val solarDateText: String,
    val weekdayText: String,
    val lunarShortText: String,
    val dayGanZhi: String,
    val jianChuName: String,
    val zhouTangPalace: String,
    val score: Int,
    val highlights: List<String>
)

object DeepMarriageEngine {

    // 卷三 p.163《嫁娶周堂图》8宫环（大月从夫向姑顺数，小月从妇向灶逆数）
    private val ZHOUTANG_CLOCKWISE = arrayOf("夫", "姑", "堂", "厨", "灶", "妇", "弟", "翁")

    fun zhouTangForDay(lunarDay: Int, isBigMonth: Boolean): ZhouTangDayInfo {
        val d = lunarDay.coerceIn(1, 30)
        val palace = if (isBigMonth) {
            ZHOUTANG_CLOCKWISE[(d - 1) % 8]
        } else {
            // 小月从妇(5)向灶(4)逆数
            val idx = ((5 - (d - 1)) % 8 + 8) % 8
            ZHOUTANG_CLOCKWISE[idx]
        }
        val (good, text) = when (palace) {
            "堂", "厨", "灶", "弟" -> true to "值「$palace」位（周堂大吉！利嫁娶迎亲）"
            "翁", "姑" -> false to "值「$palace」位（传统忌妨公婆；原书注：若无翁姑亦可用）"
            else -> false to "值「$palace」位（周堂忌用日，建议另择堂/厨/灶/弟位吉日）"
        }
        return ZhouTangDayInfo(d, isBigMonth, palace, good, text)
    }

    // 卷三 p.158-159 & p.162：男命禁婚年 / 女命禁行嫁年 / 翁姑禁忌天罡河魁 / 女命当梁勾绞星
    fun auditProhibitedYear(
        targetYear: Int,
        maleZodiacIdx: Int,
        femaleZodiacIdx: Int
    ): ProhibitedYearAudit {
        val yStem = ((targetYear - 4) % 10 + 10) % 10
        val yBranch = ((targetYear - 4) % 12 + 12) % 12
        val gz = "${LunarCalendar.STEMS[yStem]}${LunarCalendar.BRANCHES[yBranch]}年"
        val zod = ZodiacMatchEngine.ZODIACS

        // 男娶婚所忌者，当年太岁前五相是也（子禁蛇5, 丑禁马6, ...）
        val maleForbiddenIdx = (yBranch + 5) % 12
        val maleHit = maleZodiacIdx == maleForbiddenIdx
        val maleText = if (maleHit) {
            "⚠️ ${targetYear}年($gz)传统男命禁婚年忌属「${zod[maleForbiddenIdx]}」，恰好命中男方属相（现代可结合八字与良辰吉日化解，不必过度拘泥）。"
        } else {
            "✅ ${targetYear}年($gz)男命禁婚仅忌属「${zod[maleForbiddenIdx]}」，男方属${zod[maleZodiacIdx]}无忌！"
        }

        // 女命禁行嫁年：从卯(3)上起子逆数至太岁 -> (3 - yBranch + 12) % 12
        val femaleForbiddenIdx = (3 - yBranch + 12) % 12
        val femaleHit = femaleZodiacIdx == femaleForbiddenIdx
        val femaleText = if (femaleHit) {
            "⚠️ ${targetYear}年($gz)传统女命禁行嫁年忌属「${zod[femaleForbiddenIdx]}」，恰好命中女方属相（宜择上等不将日与大利月调和）。"
        } else {
            "✅ ${targetYear}年($gz)女命禁行嫁仅忌属「${zod[femaleForbiddenIdx]}」，女方属${zod[femaleZodiacIdx]}无忌！"
        }

        // 卷三 p.158-159 翁姑禁忌天罡河魁（阳年翁方忌，阴年两无凶）
        val isYangYear = yBranch % 2 == 0
        val parentTaboo = if (!isYangYear) {
            "${gz}为阴年，原书云「阳年翁方忌，阴年两无凶」，公婆生肖无天罡河魁之忌。"
        } else {
            when (yBranch) {
                0 -> "子年（阳年）：公公天罡忌鼠/马，婆婆河魁忌鸡/兔（若无妨或选不将吉日即可）。"
                2 -> "寅年（阳年）：公公天罡忌牛/羊，婆婆河魁忌龙/狗。"
                4 -> "辰年（阳年）：公公天罡忌虎/猴，婆婆河魁忌蛇/猪。"
                6 -> "午年（阳年）：公公天罡忌兔/鸡，婆婆河魁忌鼠/马。"
                8 -> "申年（阳年）：公公天罡忌龙/狗，婆婆河魁忌牛/羊。"
                else -> "戌年（阳年）：公公天罡忌蛇/猪，婆婆河魁忌虎/猴。"
            }
        }

        // 卷三 p.162 女命嫁日犯当梁勾绞星
        val dl = (femaleZodiacIdx + 3) % 12
        val gj = (femaleZodiacIdx + 9) % 12
        val dlGjText = "属${zod[femaleZodiacIdx]}女命嫁日忌「${LunarCalendar.BRANCHES[dl]}日(当梁)」与「${LunarCalendar.BRANCHES[gj]}日(勾绞)」（下方不将吉日筛选已自动避开）。"

        return ProhibitedYearAudit(
            targetYear = targetYear,
            yearGanZhi = gz,
            maleProhibited = maleHit,
            maleRuleText = maleText,
            femaleProhibited = femaleHit,
            femaleRuleText = femaleText,
            parentInLawTabooText = parentTaboo,
            dangLiangGouJiaoDays = dlGjText
        )
    }

    /**
     * Exact Vol.3 p.160-162 《嫁娶不将图》 60-day automatic finder:
     * 1. Exclude 月厌((10-(m-1))%12), 厌对((月厌+6)%12), 丑日(1), 亥日(11)
     * 2. Exclude male/female zodiac clash ((z+6)%12) & harm, and female DangLiang/GouJiao ((f+3)%12, (f+9)%12)
     * 3. Prefer classical 干支比和 不将日 + 周堂吉位(堂/厨/灶/弟) + 天月德/天喜/黄道!
     */
    fun findBuJiangDays(
        maleZodiacIdx: Int,
        femaleZodiacIdx: Int,
        startDate: LocalDate = LocalDate.now(),
        scanDays: Int = 60,
        limit: Int = 10
    ): List<BuJiangCandidate> {
        val mClash = (maleZodiacIdx + 6) % 12
        val fClash = (femaleZodiacIdx + 6) % 12
        val fDangLiang = (femaleZodiacIdx + 3) % 12
        val fGouJiao = (femaleZodiacIdx + 9) % 12

        val results = mutableListOf<BuJiangCandidate>()
        for (offset in 0 until scanDays) {
            val d = startDate.plusDays(offset.toLong())
            val snap = LunarCalendar.snapshot(d.atTime(12, 0), LateZiRule.MODERN_00)
            val m = snap.lunarDate.month
            val dayNum = snap.lunarDate.day
            val b = snap.dayGanZhi.branchIndex
            val s = snap.dayGanZhi.stemIndex

            // Mandatory Vol.3 p.161 exclusions: 月厌、厌对、丑(1)、亥(11)
            val yueYan = ((10 - (m - 1)) % 12 + 12) % 12
            val yanDui = (yueYan + 6) % 12
            if (b == yueYan || b == yanDui || b == 1 || b == 11) continue
            // Exclude clash with bride/groom & female DangLiang/GouJiao
            if (b == mClash || b == fClash || b == fDangLiang || b == fGouJiao) continue

            val yxj = YuXiaJiEngine.evaluate(snap)
            if (yxj.tabooWarnings.any { it.contains("杨公忌") || it.contains("月忌日") || it.contains("四正废") || it.contains("大红砂") }) continue
            if (yxj.jianChu.name == "破" || yxj.jianChu.name == "闭") continue

            // Check classical 阴阳不将 dry-branch harmony (distance forward from 月厌)
            val distFromYan = ((b - yueYan) % 12 + 12) % 12
            val isYangStem = s % 2 == 0
            val isYangBranch = b % 2 == 0
            val isBuJiangHarmony = (distFromYan in 2..5) && (isYangStem == isYangBranch)

            val firstOfMonth = d.minusDays((dayNum - 1).toLong())
            val isBigMonth = LunarCalendar.toLunar(firstOfMonth.plusDays(29)).month == m
            val zt = zhouTangForDay(dayNum, isBigMonth)

            var score = 55
            val hl = mutableListOf<String>()
            if (isBuJiangHarmony) {
                score += 22
                hl.add("合《嫁娶不将图》干支比和不将")
            } else {
                hl.add("避月厌/厌对/当梁勾绞与新人冲煞")
            }
            if (zt.isAuspicious) {
                score += 12
                hl.add("周堂值「${zt.palaceName}」吉位")
            }
            if (yxj.jianChu.isHuangDao) {
                score += 8
                hl.add("黄道「${yxj.jianChu.name}日」")
            }
            if (yxj.auspiciousTags.isNotEmpty()) {
                score += 10
                hl.add("吉神：${yxj.auspiciousTags.first().substringBefore("（")}")
            }
            if (!zt.isAuspicious) score -= 12

            if (score >= 74) {
                results.add(
                    BuJiangCandidate(
                        solarDate = d,
                        solarDateText = LunarCalendar.formatSolarDate(d),
                        weekdayText = LunarCalendar.weekdayText(d.dayOfWeek),
                        lunarShortText = snap.lunarDate.shortText,
                        dayGanZhi = snap.dayGanZhi.text,
                        jianChuName = yxj.jianChu.name,
                        zhouTangPalace = zt.palaceName,
                        score = score.coerceAtMost(99),
                        highlights = hl
                    )
                )
            }
        }
        return results.sortedWith(compareByDescending<BuJiangCandidate> { it.score }.thenBy { it.solarDate }).take(limit)
    }
}
