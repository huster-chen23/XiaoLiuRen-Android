package com.xiaoliuren.app.core

import java.time.LocalDate
import java.time.MonthDay

// ==================== 1. 专项选吉日（卷二 p.111-138） ====================

enum class AuspiciousGoal(
    val title: String,
    val classicName: String,
    val preferredGanZhi: Set<String>,
    val preferredJianChu: Set<String>,
    val plainTip: String
) {
    JOB_PROMOTION(
        "入职 / 升迁",
        "上官赴任 · 袭爵受封吉日",
        setOf("甲子", "丙寅", "丁卯", "庚午", "丙子", "戊寅", "甲申", "戊子", "辛卯", "癸巳", "丁酉", "壬午", "己亥", "庚子", "壬寅", "癸卯", "辛亥", "壬子", "丁巳", "戊午", "庚申"),
        setOf("定", "成", "开", "除"),
        "宜报到入职、履新述职、提交晋升材料；尽量避开破、闭、杨公忌日。"
    ),
    EXAM_STUDY(
        "考试 / 入学",
        "应试赴举 · 入学技艺吉日",
        setOf("甲戌", "乙亥", "丙子", "癸未", "甲申", "丁亥", "庚寅", "辛卯", "壬辰", "乙未", "丙申", "癸卯", "甲辰", "乙巳", "丙午", "丁未", "甲寅", "乙卯", "丙辰", "庚申", "辛酉"),
        setOf("定", "成", "开", "满"),
        "宜报名、开学、拜师学艺、开启备考计划，取黄道定成开之气。"
    ),
    OPEN_BUSINESS(
        "开业 / 开市",
        "开张店肆吉日",
        setOf("甲子", "乙丑", "丙寅", "己巳", "庚午", "辛未", "甲戌", "乙亥", "丙子", "乙卯", "壬午", "癸未", "甲申", "庚寅", "辛卯", "乙未", "己亥", "庚子", "癸卯", "丙午", "壬子", "甲寅", "己未", "庚申", "辛酉"),
        setOf("成", "满", "开"),
        "宜门店开张、新项目上线、发布新品、开启副业；避赤口、十恶大败与破日。"
    ),
    SIGN_CONTRACT(
        "签约 / 交易",
        "立契交易吉日",
        setOf("辛未", "丙子", "丁丑", "壬午", "癸未", "甲申", "辛卯", "乙未", "壬辰", "庚子", "戊申", "壬子", "癸卯", "丁未", "甲寅", "乙卯", "辛酉"),
        setOf("执", "成", "定", "开"),
        "宜签合同、敲定合作条款、大宗交易；优先叠加天德、月德与小六壬吉宫。"
    ),
    MOVE_HOUSE(
        "搬家 / 入宅",
        "入宅移居吉日",
        setOf("甲子", "乙丑", "丙寅", "戊辰", "庚午", "丁丑", "戊寅", "乙酉", "庚寅", "壬辰", "癸巳", "乙未", "壬寅", "癸卯", "甲辰", "丙午", "辛亥", "癸丑", "丙辰", "丁巳", "壬戌"),
        setOf("定", "成", "开", "除"),
        "宜搬新家、入伙安顿、租房乔迁；优先避开破日、闭日与杨公忌。"
    ),
    TRAVEL(
        "出行 / 出差",
        "出行通用吉日",
        setOf("甲子", "乙丑", "丙寅", "丁卯", "庚午", "辛未", "甲戌", "乙亥", "丁丑", "己卯", "甲申", "丙戌", "庚寅", "辛卯", "甲午", "庚子", "辛丑", "壬寅", "癸卯", "丙午", "丁未", "己酉", "癸丑", "甲寅", "乙卯", "庚申"),
        setOf("满", "成", "开", "建"),
        "宜长途出差、旅游启程；原书注：每月巳日出行多留心，四离四绝日慎远行。"
    ),
    BUY_PROPERTY(
        "买房 / 置业",
        "买田地房产吉日",
        setOf("辛未", "丙子", "丁丑", "壬午", "癸未", "甲申", "辛卯", "壬辰", "乙未", "庚子", "癸卯", "丁未", "戊申", "壬子", "甲寅", "乙卯", "己未", "辛酉"),
        setOf("收", "满", "成", "定"),
        "宜看房下定、购置不动产或大件资产，取天月德与收满稳固之象。"
    ),
    COLLECT_WEALTH(
        "求财 / 收账",
        "纳财收债吉日",
        setOf("乙丑", "丙寅", "壬午", "庚寅", "庚子", "乙巳", "丙午", "甲寅", "辛酉"),
        setOf("满", "成", "收", "开"),
        "宜财务结算、催收回款、开户理财；若叠加月财日/天富日更佳。"
    ),
    RENOVATE_BED(
        "装修 / 安床",
        "起造 · 安床吉日",
        setOf("甲子", "乙丑", "丙寅", "戊辰", "庚午", "辛未", "甲戌", "乙亥", "丁丑", "己卯", "庚寅", "辛卯", "甲午", "庚子", "癸卯", "丙午", "己酉", "甲寅", "庚申"),
        setOf("定", "危", "成", "开", "除"),
        "宜开工动土、换新床铺、调整卧室格局；申日按彭祖百忌尽量避开安床。"
    ),
    MEDICAL(
        "求医 / 体检",
        "求医治病 · 合药吉日",
        setOf("戊辰", "己巳", "庚午", "壬申", "乙亥", "戊寅", "甲申", "丙戌", "辛卯", "丙午", "己酉", "丙辰", "壬辰"),
        setOf("除", "执", "开", "破"),
        "宜预约体检、看诊调理、复查配药（急症请随时就医，切勿因择日延误！）。"
    ),
    MARRIAGE(
        "婚嫁 / 定亲",
        "纳征定亲 · 嫁娶吉日",
        setOf("甲子", "乙丑", "丙寅", "丁卯", "庚午", "辛未", "甲戌", "乙亥", "丁丑", "壬午", "癸未", "甲申", "庚寅", "辛卯", "乙未", "庚子", "癸卯", "丙午", "甲寅", "庚申"),
        setOf("成", "定", "开", "收"),
        "宜订婚、领证、摆喜宴；叠加天喜/天德/月德吉神且避开亥日（彭祖百忌）。"
    ),
    ADOPT_PET(
        "领养猫狗",
        "纳猫吉日 · 纳犬吉日",
        setOf("甲子", "丙午", "丙辰", "壬午", "庚子", "庚午", "壬子", "乙丑", "庚寅", "辛卯"),
        setOf("定", "成", "开", "满"),
        "趣味彩蛋！《玉匣记·相猫法》云：「猫儿身短最为良，眼用金银尾用长，面似虎威声振喊」。"
    ),
    COMMERCE_TRADE(
        "商贸 / 进货",
        "商贾兴贩吉日",
        setOf("己卯", "丙戌", "壬寅", "丁未", "己酉", "甲寅", "甲子", "庚午", "壬午", "辛酉"),
        setOf("成", "开", "满"),
        "宜商业采购、铺货谈渠、跨境贸易与外地跑单，取成开满三吉气。"
    ),
    LEND_INVEST(
        "放贷 / 投资",
        "出财放债吉日",
        setOf("丁丑", "乙酉", "庚辰", "辛亥", "乙卯", "辛酉", "庚午", "己巳"),
        setOf("满", "成", "收", "定"),
        "宜审慎做资金出借、定投或资产配置；原书注忌天贼、伏断、大空亡日。"
    ),
    GROUND_BEAM(
        "动土 / 上梁",
        "动土开基 · 上梁吉日",
        setOf("甲子", "乙丑", "丙寅", "丁卯", "戊辰", "己巳", "庚午", "辛未", "甲戌", "乙亥", "丙子", "戊寅", "庚寅", "壬辰", "甲午", "庚子", "癸卯", "甲寅"),
        setOf("定", "成", "开", "危"),
        "宜开工动土、封顶上梁；卷二注忌大红砂日与上梁忌宿（角亢奎娄牛星等）。"
    ),
    KITCHEN_STOVE(
        "安灶 / 修厨",
        "作灶 · 修作厨房吉日",
        setOf("甲子", "乙丑", "丙寅", "戊辰", "己巳", "庚午", "壬申", "甲戌", "丁丑", "己卯", "庚辰", "壬午", "癸未", "甲申", "庚寅", "辛卯", "丙午", "壬子"),
        setOf("定", "成", "开", "满"),
        "宜安装厨具、改装厨房灶台；彭祖百忌提示丙日不宜修灶。"
    ),
    PRAY_BLESSING(
        "祈福 / 还愿",
        "许真君《玉匣记》作福吉日",
        setOf("甲子", "乙丑", "丁卯", "戊辰", "己巳", "壬申", "己卯", "庚辰", "甲申", "乙酉", "丙戌", "丁亥", "戊子", "己丑"),
        setOf("定", "成", "开", "除"),
        "源自卷一开篇《许真君玉匣记日期》：诸神在地或降临人间之日，祈福还愿最吉。"
    ),
    HAIRCUT_GROOM(
        "理发 / 冠带",
        "冠带 · 剃头整容吉日",
        setOf("甲子", "丙寅", "丁卯", "戊辰", "辛未", "壬申", "丙子", "戊寅", "壬午", "丙戌", "辛卯", "壬辰", "癸卯", "甲辰", "乙巳", "丙午", "甲寅", "辛酉"),
        setOf("定", "成", "开", "除"),
        "宜理发换造型、添置新衣、拍形象照；彭祖百忌提示「丁不剃头」宜避丁日。"
    )
}

data class AuspiciousDayCandidate(
    val solarDate: LocalDate,
    val solarDateText: String,
    val weekdayText: String,
    val lunarShortText: String,
    val dayGanZhi: String,
    val jianChuName: String,
    val xiaoLiuRenDayPalace: String,
    val clashText: String,
    val score: Int,
    val reasons: List<String>
)

object AuspiciousDayFinder {

    fun findBestDays(
        goal: AuspiciousGoal,
        startDate: LocalDate = LocalDate.now(),
        scanDays: Int = 30,
        limit: Int = 10,
        avoidZodiacIndex: Int? = null,
        sortByDate: Boolean = false
    ): List<AuspiciousDayCandidate> {
        val candidates = mutableListOf<AuspiciousDayCandidate>()
        for (offset in 0 until scanDays) {
            val d = startDate.plusDays(offset.toLong())
            val snap = LunarCalendar.snapshot(d.atTime(12, 0), LateZiRule.MODERN_00)
            // If user selected their own zodiac, skip days whose branch clashes with their zodiac!
            if (avoidZodiacIndex != null && ((snap.dayGanZhi.branchIndex + 6) % 12) == avoidZodiacIndex) {
                continue
            }
            val yxj = YuXiaJiEngine.evaluate(snap)
            val xlr = XiaoLiuRenCalculator.calculate(d.atTime(12, 0), LateZiRule.MODERN_00, false)

            var score = 48
            val reasons = mutableListOf<String>()

            if (snap.dayGanZhi.text in goal.preferredGanZhi) {
                score += 24
                reasons.add("命中《玉匣记》${goal.classicName}专属干支「${snap.dayGanZhi.text}」")
            }
            if (yxj.jianChu.name in goal.preferredJianChu) {
                score += 14
                reasons.add("建除「${yxj.jianChu.name}日」相宜")
            }
            if (yxj.jianChu.isHuangDao) {
                score += 7
                reasons.add("黄道吉日")
            }
            if (yxj.auspiciousTags.isNotEmpty()) {
                score += 9
                reasons.add("吉神：${yxj.auspiciousTags.take(2).joinToString("·") { it.substringBefore("（") }}")
            }
            if (xlr.dayPalace.isAuspicious) {
                score += 7
                reasons.add("小六壬日宫「${xlr.dayPalace.displayName}」")
            }
            if (yxj.mansion.isAuspicious) {
                score += 4
            }

            // Goal-specific classical bonuses & taboos so each of the 18 goals produces distinct, accurate picks
            when (goal) {
                AuspiciousGoal.TRAVEL -> {
                    val zhuge = ZhugeTravelEngine.lookup(snap.lunarDate.month, snap.lunarDate.day)
                    if (zhuge.isAuspicious) {
                        score += 12
                        reasons.add("《诸葛武侯出行图》${zhuge.dayTitle}(${zhuge.levelTag})")
                    } else {
                        score -= 16
                    }
                    if (snap.dayGanZhi.branch == "巳") score -= 18
                    if (yxj.tabooWarnings.any { it.contains("往亡") }) score -= 22
                }
                AuspiciousGoal.MARRIAGE -> {
                    if (yxj.auspiciousTags.any { it.contains("天喜") }) {
                        score += 12
                        reasons.add("逢「天喜」极利喜庆姻缘")
                    }
                    if (snap.dayGanZhi.branch == "亥") score -= 24
                    if (yxj.tabooWarnings.any { it.contains("大红砂") || it.contains("四正废") }) score -= 26
                }
                AuspiciousGoal.COLLECT_WEALTH, AuspiciousGoal.OPEN_BUSINESS, AuspiciousGoal.COMMERCE_TRADE -> {
                    if (yxj.auspiciousTags.any { it.contains("月财") || it.contains("天富") || it.contains("地财") }) {
                        score += 12
                        reasons.add("叠财星照临利进财开市")
                    }
                    if (yxj.tabooWarnings.any { it.contains("天贼") }) score -= 18
                }
                AuspiciousGoal.SIGN_CONTRACT, AuspiciousGoal.LEND_INVEST -> {
                    if (snap.dayGanZhi.stem == "己") score -= 16 // 己不破券
                    if (yxj.tabooWarnings.any { it.contains("天贼") || it.contains("大空亡") }) score -= 20
                }
                AuspiciousGoal.MEDICAL -> {
                    if (yxj.jianChu.name == "除") {
                        score += 12
                        reasons.add("「除日」原典首推疗病体检")
                    }
                    if (yxj.jianChu.name == "满" || snap.dayGanZhi.branch == "未") score -= 20
                }
                AuspiciousGoal.GROUND_BEAM, AuspiciousGoal.RENOVATE_BED -> {
                    if (goal == AuspiciousGoal.RENOVATE_BED && snap.dayGanZhi.branch == "申") score -= 22
                    if (yxj.tabooWarnings.any { it.contains("大红砂") }) score -= 25
                }
                AuspiciousGoal.KITCHEN_STOVE -> {
                    if (snap.dayGanZhi.stem == "丙") score -= 22
                }
                AuspiciousGoal.HAIRCUT_GROOM -> {
                    if (snap.dayGanZhi.stem == "丁") score -= 22
                }
                AuspiciousGoal.PRAY_BLESSING -> {
                    val xu = YuXiaJiAssetRepository.xuZhenjunForGanZhi(snap.dayGanZhi.text)
                    if (xu?.tag?.contains("大吉") == true) {
                        score += 12
                        reasons.add("《许真君作福》${xu.tag}")
                    }
                }
                else -> Unit
            }

            if (yxj.tabooWarnings.any { it.contains("杨公忌") }) score -= 45
            if (yxj.tabooWarnings.any { it.contains("十恶大败") }) score -= 25
            if (yxj.tabooWarnings.any { it.contains("月忌日") }) score -= 18
            if (yxj.tabooWarnings.any { it.contains("赤口日") }) score -= 15
            if (yxj.tabooWarnings.any { it.contains("大空亡") }) score -= 16
            if (yxj.jianChu.name == "破" && goal != AuspiciousGoal.MEDICAL) score -= 25
            if (yxj.jianChu.name == "闭") score -= 20

            if (score >= 68) {
                candidates.add(
                    AuspiciousDayCandidate(
                        solarDate = d,
                        solarDateText = LunarCalendar.formatSolarDate(d),
                        weekdayText = LunarCalendar.weekdayText(d.dayOfWeek),
                        lunarShortText = snap.lunarDate.shortText,
                        dayGanZhi = snap.dayGanZhi.text,
                        jianChuName = yxj.jianChu.name,
                        xiaoLiuRenDayPalace = xlr.dayPalace.displayName,
                        clashText = yxj.clashText,
                        score = score.coerceAtMost(99),
                        reasons = reasons.ifEmpty { listOf("整体平稳无大忌") }
                    )
                )
            }
        }
        val sorted = if (sortByDate) {
            candidates.sortedWith(compareBy<AuspiciousDayCandidate> { it.solarDate }.thenByDescending { it.score })
        } else {
            candidates.sortedWith(compareByDescending<AuspiciousDayCandidate> { it.score }.thenBy { it.solarDate })
        }
        return sorted.take(limit)
    }
}

// ==================== 2. 九曜星君流年命限（卷一 p.51-56） ====================

data class NineStarInfo(
    val name: String,
    val alias: String,
    val level: String,      // 大吉 / 中吉 / 平 / 慎行
    val poem: String,
    val originalSummary: String,
    val descendDay: String,
    val plainAdvice: String
)

data class NineStarResult(
    val birthYear: Int,
    val targetYear: Int,
    val virtualAge: Int,
    val isMale: Boolean,
    val star: NineStarInfo
)

object NineStarsFateEngine {

    private val STARS = mapOf(
        "太阳" to NineStarInfo(
            "太阳星", "光辉正照之星", "男大吉 / 女平稳",
            "行年值太阳，终岁得安康。男子重重喜，女人宜防烦。",
            "名曰太阳星，光辉天下，主远行有财，长辈见喜，添丁和合。",
            "每月二十七日下界",
            "今年整体气场明亮向上，极利出差拓展、展示才华、争取晋升与人脉合作；女生留意劳逸结合、莫过度操劳。"
        ),
        "太阴" to NineStarInfo(
            "太阴星", "注阳清雅之星", "大吉",
            "行年值太阴，诸事遂其心。求名并求利，前程宜远行。",
            "名曰注阳星，宜求名求利、凡事遂心，女生多留意气血与健康保养。",
            "每月二十六日下界",
            "今年温和顺遂、谋事称心，利考学进修、拓展新机会与稳步理财；同时保持规律体检与充足睡眠。"
        ),
        "木星" to NineStarInfo(
            "木星", "朝元岁星", "中吉",
            "行年值木星，人口保安宁。虽见微小劳，婚姻和合成。",
            "名曰朝元星，主婚姻和合、人口平安；提醒注意护眼与防小磕碰。",
            "每月二十五日下界",
            "今年人际和合、感情与家宅较安稳；日常注意少熬夜伤眼、运动时做好防护即可顺风顺水。"
        ),
        "水星" to NineStarInfo(
            "水星", "福禄顺财之星", "中吉",
            "行年值水星，财喜主重兴。男子福禄至，女子防口舌。",
            "名曰福禄星，主长辈见喜、远行有财；涉水出行留神、沟通防误会。",
            "每月二十一日下界",
            "今年财运与喜讯活跃，适合跑动交流、拓展收入渠道；沟通时注意表达分寸，涉水旅游注意安全。"
        ),
        "金星" to NineStarInfo(
            "金星", "朝阳变动之星", "平（先劳后得）",
            "行年值金星，凡事莫急心。贵人虽见喜，小处须提防。",
            "名曰朝阳星，主贵人见喜，亦提醒防肠胃不适与身边小人是非。",
            "每月十五日下界",
            "今年机会与挑战并存，有贵人赏识但过程偏费心；注意饮食规律护肠胃，重要合作签好书面条款。"
        ),
        "土星" to NineStarInfo(
            "土星", "沉稳历练之星", "慎行",
            "行年值土星，守静莫轻行。出入多留步，提防小人惊。",
            "名曰厄星，原书提醒防家宅琐碎、夜多杂梦与远行波折。",
            "每月十九日下界",
            "今年适合「以守代攻」，重在打牢基础、攒钱储蓄、少换赛道、少掺和是非，稳住就是赢。"
        ),
        "火星" to NineStarInfo(
            "火星", "荧惑守旧之星", "慎行",
            "行年值火星，守旧且安身。凡事宜收敛，平安福自临。",
            "名曰灾星，原书主提醒防急躁上火、突发冲突与冲动决策。",
            "每月二十九日下界",
            "今年最忌脾气急躁与高风险盲冲！凡事慢半拍、守住本业、注意清淡降火与出行安全，自然安稳度过。"
        ),
        "罗睺" to NineStarInfo(
            "罗睺星", "口舌是非之星", "慎行",
            "行年值罗睺，凡事莫焦忧。谨言防口舌，低调最无愁。",
            "名曰口舌星，原书提醒防是非纠纷、眼目疲劳与情绪烦闷。",
            "每月初八日下界",
            "今年核心关键词是「管住嘴、留好痕」：不参与八卦拉扯、合同看清条款、保护视力与情绪，平安顺心。"
        ),
        "计都" to NineStarInfo(
            "计都星", "豹尾远行之星", "平（动中求财）",
            "行年值计都，凡事细推谋。远行反有财，静守莫多忧。",
            "名曰豹尾星，原书云宜出入远行有财，在家易生暗昧口舌。",
            "每月十八日下界",
            "今年「宜动不宜闷」：多出门见世面、出差学习、换环境反而生财顺心，避免宅家胡思乱想或陷入小是非。"
        )
    )

    // Verified directly against 《玉匣记·卷一》 p.51 男女值年表
    private val MALE_CYCLE = arrayOf("罗睺", "土星", "水星", "金星", "太阳", "火星", "计都", "太阴", "木星")
    private val FEMALE_CYCLE = arrayOf("计都", "火星", "木星", "太阴", "土星", "罗睺", "太阳", "金星", "水星")

    fun calculate(birthYear: Int, isMale: Boolean, targetYear: Int = LocalDate.now().year): NineStarResult {
        val virtualAge = (targetYear - birthYear + 1).coerceAtLeast(1)
        val idx = (virtualAge - 1) % 9
        val starKey = if (isMale) MALE_CYCLE[idx] else FEMALE_CYCLE[idx]
        return NineStarResult(
            birthYear = birthYear,
            targetYear = targetYear,
            virtualAge = virtualAge,
            isMale = isMale,
            star = STARS.getValue(starKey)
        )
    }

    fun nineYearTimeline(birthYear: Int, isMale: Boolean, startYear: Int = LocalDate.now().year): List<NineStarResult> =
        (0 until 9).map { offset -> calculate(birthYear, isMale, startYear + offset) }
}

// ==================== 3. 属相配婚与冲合（卷三 p.153-165） ====================

data class ZodiacMatchResult(
    val maleZodiac: String,
    val femaleZodiac: String,
    val relationTag: String,
    val score: Int,
    val classicBasis: String,
    val brideBestMonths: String,
    val brideGoodMonths: String,
    val avoidGuestZodiacs: String,
    val carriageDirection: String,
    val bedPlacement: String,
    val plainAdvice: String
)

object ZodiacMatchEngine {

    val ZODIACS = listOf("鼠", "牛", "虎", "兔", "龙", "蛇", "马", "羊", "猴", "鸡", "狗", "猪")

    private val LIU_HE = setOf(0 to 1, 2 to 11, 3 to 10, 4 to 9, 5 to 8, 6 to 7)
    private val SAN_HE_GROUPS = listOf(setOf(8, 0, 4), setOf(2, 6, 10), setOf(5, 9, 1), setOf(11, 3, 7))
    private val LIU_CHONG = setOf(0 to 6, 1 to 7, 2 to 8, 3 to 9, 4 to 10, 5 to 11)
    private val LIU_HAI = mapOf(
        setOf(6, 1) to "从来白马怕青牛（午丑相害）",
        setOf(7, 0) to "羊鼠相逢一旦休（未子相害）",
        setOf(5, 2) to "蛇见猛虎如刀断（巳寅相害）",
        setOf(11, 8) to "猪遇猿猴不到头（亥申相害）",
        setOf(4, 3) to "龙逢兔儿云端去（辰卯相害）",
        setOf(9, 10) to "金鸡见犬泪交流（酉戌相害）"
    )

    // 卷三 p.158《女命行嫁大利月》
    fun brideAuspiciousMonths(femaleZodiacIndex: Int): Pair<String, String> = when (femaleZodiacIndex) {
        3, 9 -> "正月、七月" to "四月、十月"     // 正七迎鸡兔
        2, 8 -> "二月、八月" to "五月、十一月"   // 二八虎合猴
        5, 11 -> "三月、九月" to "六月、十二月"  // 三九蛇共猪
        4, 10 -> "四月、十月" to "正月、七月"    // 四十龙合狗
        1, 7 -> "五月、十一月" to "二月、八月"   // 牛羊五十一
        else -> "六月、十二月" to "三月、九月"   // 鼠马六十二
    }

    fun evaluate(maleIdx: Int, femaleIdx: Int): ZodiacMatchResult {
        val m = maleIdx.coerceIn(0, 11)
        val f = femaleIdx.coerceIn(0, 11)
        val pairSorted = minOf(m, f) to maxOf(m, f)
        val setPair = setOf(m, f)
        val (bestM, goodM) = brideAuspiciousMonths(f)

        val isLiuHe = pairSorted in LIU_HE
        val isSanHe = m != f && SAN_HE_GROUPS.any { m in it && f in it }
        val isChong = pairSorted in LIU_CHONG
        val haiVerse = LIU_HAI[setPair]

        val (tag, score, basis, advice) = when {
            isLiuHe -> Quad(
                "上等 · 六合天作", 95,
                "《玉匣记·地支六合》：${ZODIACS[m]}(${LunarCalendar.BRANCHES[m]})与${ZODIACS[f]}(${LunarCalendar.BRANCHES[f]})构成六合，气场天然相吸。",
                "两人性格互补度高、默契容易培养，遇事能彼此兜底，是非常舒适的长久组合。"
            )
            isSanHe -> Quad(
                "上等 · 三合良缘", 90,
                "《玉匣记·地支三合》：${ZODIACS[m]}与${ZODIACS[f]}同属三合局，志同道合、彼此助益。",
                "价值观和生活节奏容易同频，共同目标感强，适合一起打拼小家与长期规划。"
            )
            haiVerse != null -> Quad(
                "磨合 · 穿心六害", 65,
                "《玉匣记·男女属相配婚》传统歌诀提示：「$haiVerse」。",
                "传统认为思维习惯容易错频、小事易憋闷；现代相处只需「有话直说、别猜心、多给对方空间」，完全可以过得很幸福！"
            )
            isChong -> Quad(
                "磨合 · 地支六冲", 68,
                "《玉匣记·地支相冲》：${ZODIACS[m]}与${ZODIACS[f]}地支对冲，精力碰撞感较强。",
                "两人性格往往都很鲜明，吵起来快、和好也快；遇分歧时错开情绪高峰再沟通，互补火花反而很有活力。"
            )
            m == f -> Quad(
                "平稳 · 同属相伴", 80,
                "同属${ZODIACS[m]}，性情与偏好相近，相处容易理解对方想法。",
                "彼此懂对方的点，平时多增加一点生活新鲜感与分工默契会更甜蜜。"
            )
            else -> Quad(
                "中上 · 平和相宜", 82,
                "《玉匣记》干支无冲无害，属于平稳踏实的常规吉配。",
                "没有天然冲克压力，感情好坏主要看日常用心经营与互相尊重，细水长流最难得。"
            )
        }

        // 卷三 p.164《娶送女客忌三相》：申子辰忌蛇鸡牛，巳酉丑忌虎马狗，寅午戌忌猪兔羊，亥卯未忌鼠龙猴
        val avoidGuests = when (f % 4) {
            0 -> "蛇、鸡、牛（申子辰年女命）"
            1 -> "虎、马、狗（巳酉丑年女命）"
            2 -> "猪、兔、羊（寅午戌年女命）"
            else -> "鼠、龙、猴（亥卯未年女命）"
        }
        // 卷三 p.165《上下车轿方》&《安床坐帐方》
        val (carriage, bed) = when (f) {
            2, 3, 4 -> "上下车宜面向东南方（辰龙位）" to "堂房西间 / 南房东间，坐南向北(丙向壬)"
            5, 6, 7 -> "上下车宜面向正北方" to "东房北间 / 西房南间，坐西向东(庚向甲)"
            8, 9, 10 -> "上下车宜面向正东方" to "堂房西间 / 南房东间，坐北向南(壬向丙)"
            else -> "上下车宜面向正南方" to "东房北间 / 西房南间，坐东向西(甲向庚)"
        }

        return ZodiacMatchResult(
            maleZodiac = ZODIACS[m],
            femaleZodiac = ZODIACS[f],
            relationTag = tag,
            score = score,
            classicBasis = basis,
            brideBestMonths = bestM,
            brideGoodMonths = goodM,
            avoidGuestZodiacs = avoidGuests,
            carriageDirection = carriage,
            bedPlacement = bed,
            plainAdvice = advice
        )
    }

    private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
}

// ==================== 4. 阳宅八宅游年与紫白九星（卷三 p.168-174） ====================

data class BaZhaiSector(
    val trigram: String,
    val direction: String,
    val starName: String,
    val isAuspicious: Boolean,
    val plainNote: String
)

data class ZiBaiStarInfo(
    val number: Int,
    val name: String,
    val element: String,
    val isAuspicious: Boolean,
    val plainNote: String
)

object FengShuiEngine {

    val HOUSE_TYPES = listOf(
        "乾宅（坐西北朝东南）",
        "坎宅（坐正北朝正南）",
        "艮宅（坐东北朝西南）",
        "震宅（坐正东朝正西）",
        "巽宅（坐东南朝西北）",
        "离宅（坐正南朝正北）",
        "坤宅（坐西南朝东北）",
        "兑宅（坐正西朝正东）"
    )

    private val TRIGRAMS = listOf(
        "乾" to "西北", "坎" to "正北", "艮" to "东北", "震" to "正东",
        "巽" to "东南", "离" to "正南", "坤" to "西南", "兑" to "正西"
    )

    private val STAR_META = mapOf(
        "生气" to (true to "上吉·贪狼木：旺事业活力、财运与书房办公位"),
        "天医" to (true to "次吉·巨门土：旺健康睡眠、贵人运，极宜主卧"),
        "延年" to (true to "次吉·武曲金：旺感情和合、家庭稳定，宜客厅/卧室"),
        "伏位" to (true to "小吉·左辅木：平稳安守之方，宜书桌或静思区"),
        "祸害" to (false to "次凶·禄存土：易生琐碎烦忧，宜作储物/卫生间"),
        "六煞" to (false to "次凶·文曲水：防情绪杂乱与口舌，宜保持整洁通风"),
        "五鬼" to (false to "慎用·廉贞火：易急躁失眠，不宜放床头，宜清爽收纳"),
        "绝命" to (false to "慎用·破军金：气场偏冲，宜作卫浴或储物区化解")
    )

    // Exact mapping from 《玉匣记·卷三·大游年歌》 p.170
    private val BAZHAI_MAP: List<Map<String, String>> = listOf(
        // 0 乾宅: 乾六天五祸绝延生
        mapOf("乾" to "伏位", "坎" to "六煞", "艮" to "天医", "震" to "五鬼", "巽" to "祸害", "离" to "绝命", "坤" to "延年", "兑" to "生气"),
        // 1 坎宅: 坎五天生延绝祸六
        mapOf("坎" to "伏位", "艮" to "五鬼", "震" to "天医", "巽" to "生气", "离" to "延年", "坤" to "绝命", "兑" to "祸害", "乾" to "六煞"),
        // 2 艮宅: 艮六绝祸生延天五
        mapOf("艮" to "伏位", "震" to "六煞", "巽" to "绝命", "离" to "祸害", "坤" to "生气", "兑" to "延年", "乾" to "天医", "坎" to "五鬼"),
        // 3 震宅: 震延生祸绝五天六
        mapOf("震" to "伏位", "巽" to "延年", "离" to "生气", "坤" to "祸害", "兑" to "绝命", "乾" to "五鬼", "坎" to "天医", "艮" to "六煞"),
        // 4 巽宅: 巽天五六祸生绝延
        mapOf("巽" to "伏位", "离" to "天医", "坤" to "五鬼", "兑" to "六煞", "乾" to "祸害", "坎" to "生气", "艮" to "绝命", "震" to "延年"),
        // 5 离宅: 离六五绝延祸生天
        mapOf("离" to "伏位", "坤" to "六煞", "兑" to "五鬼", "乾" to "绝命", "坎" to "延年", "艮" to "祸害", "震" to "生气", "巽" to "天医"),
        // 6 坤宅: 坤天延绝生祸五六
        mapOf("坤" to "伏位", "兑" to "天医", "乾" to "延年", "坎" to "绝命", "艮" to "生气", "震" to "祸害", "巽" to "五鬼", "离" to "六煞"),
        // 7 兑宅: 兑生祸延绝六五天
        mapOf("兑" to "伏位", "乾" to "生气", "坎" to "祸害", "艮" to "延年", "震" to "绝命", "巽" to "六煞", "离" to "五鬼", "坤" to "天医")
    )

    fun baZhaiSectors(houseIndex: Int): List<BaZhaiSector> {
        val m = BAZHAI_MAP[houseIndex.coerceIn(0, 7)]
        return TRIGRAMS.map { (tri, dir) ->
            val star = m.getValue(tri)
            val (good, note) = STAR_META.getValue(star)
            BaZhaiSector(tri, dir, star, good, note)
        }
    }

    private val ZIBAI_STARS = listOf(
        ZiBaiStarInfo(1, "一白贪狼", "水", true, "旺人缘、桃花、文昌与出差流动财，利社交拓展。"),
        ZiBaiStarInfo(2, "二黑巨门", "土", false, "称病符星，中宫宜保持干净整洁、规律作息护健康。"),
        ZiBaiStarInfo(3, "三碧禄存", "木", false, "是非星，提醒心态平和、减少家居杂物堆砌防口舌。"),
        ZiBaiStarInfo(4, "四绿文曲", "木", true, "文昌星，极利读书学习、考证写方案与创意灵感。"),
        ZiBaiStarInfo(5, "五黄廉贞", "土", false, "宜静不宜动，居家核心区保持清净舒朗，忌大拆大改。"),
        ZiBaiStarInfo(6, "六白武曲", "金", true, "偏财与驿马星，利职场晋升、副业进财与贵人助力。"),
        ZiBaiStarInfo(7, "七赤破军", "金", false, "提醒守好财务预算、谨防口快生隙，低调生财。"),
        ZiBaiStarInfo(8, "八白左辅", "土", true, "正财吉星，利置业储蓄、稳步涨薪与家庭兴旺。"),
        ZiBaiStarInfo(9, "九紫右弼", "火", true, "喜庆当旺星，主感情升温、名气提升与喜事临门。")
    )

    fun yearZiBai(solarYear: Int): ZiBaiStarInfo {
        val r = ((11 - (solarYear % 9)) % 9 + 9) % 9
        val starNum = if (r == 0) 9 else r
        return ZIBAI_STARS[starNum - 1]
    }

    // 卷三 p.173《三元月白歌》：子午卯酉起八白，辰戌丑未起五黄，寅申巳亥起二黑，逐月逆飞
    fun monthZiBai(lunarYear: Int, lunarMonth: Int): ZiBaiStarInfo {
        val yearBranch = ((lunarYear - 4) % 12 + 12) % 12
        val start = when (yearBranch) {
            0, 6, 3, 9 -> 8  // 子午卯酉
            4, 10, 1, 7 -> 5 // 辰戌丑未
            else -> 2        // 寅申巳亥
        }
        val num = ((start - (lunarMonth - 1) - 1) % 9 + 9) % 9 + 1
        return ZIBAI_STARS[num - 1]
    }

    // 卷三 p.173《三元日白法》：冬至后阳遁顺飞（冬至甲子起1白、雨水起7赤、谷雨起4绿）；夏至后阴遁逆飞（夏至起9紫、处暑起3碧、霜降起6白）
    fun dayZiBai(solarDate: LocalDate): ZiBaiStarInfo {
        val md = MonthDay.from(solarDate)
        val gzIdx = LunarCalendar.dayGanZhi(solarDate).index
        val isYangDun = md >= MonthDay.of(12, 21) || md < MonthDay.of(6, 21)
        val starNum = if (isYangDun) {
            val base = when {
                md >= MonthDay.of(12, 21) || md < MonthDay.of(2, 19) -> 1 // 冬至~雨水 上元起一白
                md < MonthDay.of(4, 20) -> 7                               // 雨水~谷雨 中元起七赤
                else -> 4                                                  // 谷雨~夏至 下元起四绿
            }
            ((base + gzIdx - 1) % 9 + 9) % 9 + 1
        } else {
            val base = when {
                md < MonthDay.of(8, 23) -> 9                               // 夏至~处暑 上元起九紫
                md < MonthDay.of(10, 23) -> 3                              // 处暑~霜降 中元起三碧
                else -> 6                                                  // 霜降~冬至 下元起六白
            }
            ((base - gzIdx - 1) % 9 + 9) % 9 + 1
        }
        return ZIBAI_STARS[starNum - 1]
    }

    // 卷三 p.174《三元时白歌》：冬至后子午卯酉起一白、辰戌丑未起七赤、寅申巳亥起四绿顺行；夏至后九紫、三碧、六白逆行
    fun hourZiBai(solarDate: LocalDate, shichenNumber: Int): ZiBaiStarInfo {
        val md = MonthDay.from(solarDate)
        val dayBranch = LunarCalendar.dayGanZhi(solarDate).branchIndex
        val step = (shichenNumber - 1).coerceIn(0, 11)
        val isYangDun = md >= MonthDay.of(12, 21) || md < MonthDay.of(6, 21)
        val starNum = if (isYangDun) {
            val base = when (dayBranch) {
                0, 6, 3, 9 -> 1  // 子午卯酉
                4, 10, 1, 7 -> 7 // 辰戌丑未
                else -> 4        // 寅申巳亥
            }
            ((base + step - 1) % 9 + 9) % 9 + 1
        } else {
            val base = when (dayBranch) {
                0, 6, 3, 9 -> 9  // 子午卯酉
                4, 10, 1, 7 -> 3 // 辰戌丑未
                else -> 6        // 寅申巳亥
            }
            ((base - step - 1) % 9 + 9) % 9 + 1
        }
        return ZIBAI_STARS[starNum - 1]
    }

    /**
     * Exact 3x3 LuoShu Flying Star square (卷三 p.172 《洛书》九宫顺行图):
     * Display order (traditional south-top):
     * Row 0: 东南(巽4) | 正南(离9) | 西南(坤2)
     * Row 1: 正东(震3) | 中宫(5)   | 正西(兑7)
     * Row 2: 东北(艮8) | 正北(坎1) | 西北(乾6)
     */
    data class LuoShuCell(
        val direction: String,
        val basePalaceNum: Int,
        val flyingStar: ZiBaiStarInfo
    )

    private val LUOSHU_LAYOUT = listOf(
        "东南·巽" to 4, "正南·离" to 9, "西南·坤" to 2,
        "正东·震" to 3, "中宫·心" to 5, "正西·兑" to 7,
        "东北·艮" to 8, "正北·坎" to 1, "西北·乾" to 6
    )

    fun luoShuFlyingGrid(centerStarNum: Int): List<LuoShuCell> {
        return LUOSHU_LAYOUT.map { (dir, baseNum) ->
            val starNum = ((centerStarNum + (baseNum - 5) - 1) % 9 + 9) % 9 + 1
            LuoShuCell(dir, baseNum, ZIBAI_STARS[starNum - 1])
        }
    }

    data class AnnualFengShuiSpirits(
        val yearGanZhi: String,
        val taiSuiDir: String,
        val suiPoDir: String,
        val threeShaDir: String,
        val grandGeneralDir: String,
        val plainSummary: String
    )

    // 卷三 p.174-178 年家吉神凶煞：太岁、岁破、三煞、大将军方位
    fun annualSpirits(solarYear: Int): AnnualFengShuiSpirits {
        val stemIdx = ((solarYear - 4) % 10 + 10) % 10
        val branchIdx = ((solarYear - 4) % 12 + 12) % 12
        val gz = "${LunarCalendar.STEMS[stemIdx]}${LunarCalendar.BRANCHES[branchIdx]}"
        val dir12 = arrayOf(
            "正北(子)", "东北(丑)", "东北(寅)", "正东(卯)", "东南(辰)", "东南(巳)",
            "正南(午)", "西南(未)", "西南(申)", "正西(酉)", "西北(戌)", "西北(亥)"
        )
        val taiSui = dir12[branchIdx]
        val suiPo = dir12[(branchIdx + 6) % 12]
        val threeSha = when (branchIdx % 4) {
            0 -> "正南方（申子辰年三煞在南）"
            1 -> "正东方（巳酉丑年三煞在东）"
            2 -> "正北方（寅午戌年三煞在北）"
            else -> "正西方（亥卯未年三煞在西）"
        }
        val grandGeneral = when (branchIdx) {
            11, 0, 1 -> "正西方（亥子丑年坐西）"
            2, 3, 4 -> "正北方（寅卯辰年坐北）"
            5, 6, 7 -> "正东方（巳午未年坐东）"
            else -> "正南方（申酉戌年坐南）"
        }
        return AnnualFengShuiSpirits(
            yearGanZhi = "${gz}年",
            taiSuiDir = taiSui,
            suiPoDir = suiPo,
            threeShaDir = threeSha,
            grandGeneralDir = grandGeneral,
            plainSummary = "原书《年家吉神凶煞之最》提示：太岁与岁破方位宜保持整洁安静，三煞方可向不可坐，装修动土尽量避开这三个方位。"
        )
    }
}

// ==================== 5B. 卷三气象占候（p.197-202 占天云风日虹雾电） ====================

data class WeatherOmenSection(
    val title: String,
    val items: List<Pair<String, String>>
)

object WeatherOmenCatalog {
    val SECTIONS: List<WeatherOmenSection> = listOf(
        WeatherOmenSection(
            "占云与占天（卷三 p.201）",
            listOf(
                "朝霞不出门，暮霞行千里" to "早晨满天红霞多主有雨，傍晚晚霞满天多主次日晴好。",
                "云行东，车马通；云行西，雨凄凄" to "云向东飘天气晴朗利出行，云向西涌易转阴雨。",
                "乌云接日，明朝不如今日" to "傍晚乌云遮住落日，第二天往往转阴雨降温。"
            )
        ),
        WeatherOmenSection(
            "占风与占日（卷三 p.201-202）",
            listOf(
                "春东风雨祖宗，夏南风一场空" to "春季持续东风易生春雨，盛夏南风大则多闷热少雨。",
                "日晕三更雨，月晕午时风" to "太阳周围起光晕预示夜间易雨，月亮起晕次日中午前后多起风。",
                "日出早，雨淋脑；日出晏，晒杀雁" to "清晨看似早亮泛红往往变天，日出温和沉稳则主晴。"
            )
        ),
        WeatherOmenSection(
            "占虹、占雾与占电（卷三 p.202）",
            listOf(
                "东虹日头西虹雨" to "彩虹出现在东边多转晴，出现在西边则仍有阵雨。",
                "重雾三日，必有大雨" to "大雾连日不散，往往伴随暖湿气流积聚、后续转雨；晨雾速散则主晴。",
                "东闪无半滴，西闪雨淋淋" to "雷电在东多是晴闪，在西/北打闪往往雨云正压过来。"
            )
        )
    )
}

// ==================== 7B. 卷四 p.212 占鸦鸣鹊噪交互方位矩阵 ====================

object CrowOmenMatrix {
    val DIRECTIONS = listOf("正东", "东南", "正南", "西南", "正西", "西北", "正北", "东北")
    val PERIODS = listOf("寅卯时(03-07)", "辰巳时(07-11)", "午时(11-13)", "未申时(13-17)", "酉时(17-19)")

    private val MATRIX: Map<String, List<String>> = mapOf(
        "正东" to listOf("送物来喜，主有小财礼上门", "主风雨天气变化，出门带伞", "防口舌争竞，退一步海阔天空", "主小阻滞，大事宜缓不宜急", "公事慎行，书面留痕防纠纷"),
        "东南" to listOf("防无谓争竞，沟通保持温和", "主有女性亲友或女客来访", "主有客至联络，适合接待交流", "留心突发消息，遇事沉着核实", "宜安守内务，少管外界闲事"),
        "正南" to listOf("大吉！顺心喜庆，利开启正事", "主有人请客邀约，口福人缘佳", "午间防口舌争执，静心用餐", "主远方佳音或期待回复将至", "主故人老友相逢联络"),
        "西南" to listOf("大吉！谋事顺遂，利求财合作", "主有人请客相聚，人际和合", "午间心绪微浮，宜短暂休息", "主天降雨泽，行程注意天气", "主有人诚意相约，利温和商议"),
        "正西" to listOf("利财喜与贵人消息上门", "主远行或出差顺利通达", "防口舌小摩擦，谨言慎行", "主得财利或工作推进见成", "主亲友团聚或下班好消息"),
        "西北" to listOf("主贵人长辈关照，宜虚心请教", "主有喜讯文书或好方案敲定", "午间宜静守，避开情绪化争论", "主合作契机，适合主动沟通", "主家宅安顺，心情舒畅"),
        "正北" to listOf("宜稳守本业，忌急躁冒进", "主有远客或意外消息联络", "主有聚餐饮食之喜", "防小额破财，转账消费多核对", "宜早归安歇，平和静心"),
        "东北" to listOf("主有喜庆吉兆，利规划新事", "主财喜相逢，利商务对接", "主友人来访或收到好消息", "宜耐心跟进细节，防拖延", "主诸事平安顺遂")
    )

    fun lookup(direction: String, periodIndex: Int): String =
        MATRIX[direction]?.getOrElse(periodIndex.coerceIn(0, 4)) { "心态平和，顺势而为。" }
            ?: "心态平和，顺势而为。"
}

// ==================== 5. 二十四节气与七十二候（卷三 p.184-196） ====================

data class SolarTermInfo(
    val name: String,
    val approxMonth: Int,
    val approxDay: Int,
    val season: String,
    val threePentads: String,
    val plainNote: String
)

object SolarTermEngine {

    val ALL_TERMS: List<SolarTermInfo> = listOf(
        SolarTermInfo("立春", 2, 4, "春", "一候东风解冻 · 二候蛰虫始振 · 三候鱼陟负冰", "阳气初生万物复苏，宜早睡早起、踏青舒肝、少吃生冷。"),
        SolarTermInfo("雨水", 2, 19, "春", "一候獭祭鱼 · 二候鸿雁来 · 三候草木萌动", "降雨渐多湿气上升，宜调理脾胃、注意防倒春寒。"),
        SolarTermInfo("惊蛰", 3, 5, "春", "一候桃始华 · 二候仓庚鸣 · 三候鹰化为鸠", "春雷始鸣生机勃发，宜顺势开启新计划、多吃梨与清润蔬果。"),
        SolarTermInfo("春分", 3, 20, "春", "一候玄鸟至 · 二候雷乃发声 · 三候始电", "昼夜平分阴阳均衡，宜饮食寒热平衡、规律作息；前一日为传统四离日。"),
        SolarTermInfo("清明", 4, 5, "春", "一候桐始华 · 二候田鼠化为鴽 · 三候虹始见", "天清地明，宜踏青远足、祭祖思亲、舒展身心。"),
        SolarTermInfo("谷雨", 4, 20, "春", "一候萍始生 · 二候鸣鸠拂其羽 · 三候戴胜降于桑", "春季收尾雨润百谷，宜祛湿防敏、喝春茶养肝明目。"),
        SolarTermInfo("立夏", 5, 5, "夏", "一候蝼蝈鸣 · 二候蚯蚓出 · 三候王瓜生", "入夏气温升高，重在养心安神，午间适当小憩。"),
        SolarTermInfo("小满", 5, 21, "夏", "一候苦菜秀 · 二候靡草死 · 三候麦秋至", "物致于此小得盈满，提醒处事留余地，饮食宜清苦祛湿。"),
        SolarTermInfo("芒种", 6, 5, "夏", "一候螳螂生 · 二候鹏始鸣 · 三候反舌无声", "忙有所获的时节，适合埋头实干，防暑湿困倦。"),
        SolarTermInfo("夏至", 6, 21, "夏", "一候鹿角解 · 二候蜩始鸣 · 三候半夏生", "白昼最长阳极阴生，忌贪凉猛灌冰饮，宜清补健脾。"),
        SolarTermInfo("小暑", 7, 7, "夏", "一候温风至 · 二候蟋蟀居宇 · 三候鹰始鸷", "暑气渐盛，心静自然凉，避免正午剧烈消耗。"),
        SolarTermInfo("大暑", 7, 22, "夏", "一候腐草为萤 · 二候土润溽暑 · 三候大雨时行", "一年最热时段，多补水、防中暑、少动肝火。"),
        SolarTermInfo("立秋", 8, 7, "秋", "一候凉风至 · 二候白露生 · 三候寒蝉鸣", "暑去凉来进入收敛期，宜润肺滋阴、减少熬夜。"),
        SolarTermInfo("处暑", 8, 23, "秋", "一候鹰乃祭鸟 · 二候天地始肃 · 三候禾乃登", "出暑秋高气爽，宜早睡防秋乏、少辛多酸。"),
        SolarTermInfo("白露", 9, 7, "秋", "一候鸿雁来 · 二候玄鸟归 · 三候群鸟养羞", "昼夜温差拉大，注意腹部与足部保暖，多食银耳百合。"),
        SolarTermInfo("秋分", 9, 23, "秋", "一候雷始收声 · 二候蛰虫坯户 · 三候水始涸", "平分秋色收获满满，适合复盘收口与温润进补。"),
        SolarTermInfo("寒露", 10, 8, "秋", "一候鸿雁来宾 · 二候雀入大水为蛤 · 三候菊有黄华", "露水渐寒，宜添衣护膝、登高望远、预防秋燥。"),
        SolarTermInfo("霜降", 10, 23, "秋", "一候豺乃祭兽 · 二候草木黄落 · 三候蛰虫咸俯", "秋季最后一节气，宜温补脾胃、早晚保暖迎冬。"),
        SolarTermInfo("立冬", 11, 7, "冬", "一候水始冰 · 二候地始冻 · 三候雉入大水为蜃", "万物收藏入冬，宜藏精蓄锐、温补饮食、减少透支。"),
        SolarTermInfo("小雪", 11, 22, "冬", "一候虹藏不见 · 二候天气上升地气下降 · 三候闭塞而成冬", "寒潮渐频，宜晒背取暖、温热饮食、保持心情明亮。"),
        SolarTermInfo("大雪", 12, 7, "冬", "一候鹖鴠不鸣 · 二候虎始交 · 三候荔挺出", "仲冬寒盛，最宜早睡晚起、温补御寒、静心复盘全年。"),
        SolarTermInfo("冬至", 12, 21, "冬", "一候蚯蚓结 · 二候麋角解 · 三候水泉动", "白昼最短、一阳初生，宜吃饺子汤圆团聚，静待新机。"),
        SolarTermInfo("小寒", 1, 5, "冬", "一候雁北乡 · 二候鹊始巢 · 三候雉始鸲", "严寒已至，注意防寒护颈、泡脚暖身、稳守节奏。"),
        SolarTermInfo("大寒", 1, 20, "冬", "一候鸡乳 · 二候征鸟厉疾 · 三候水泽腹坚", "岁末终章，宜大扫除辞旧迎新、盘点成果迎接新春。")
    )

    fun currentTerm(date: LocalDate = LocalDate.now()): SolarTermInfo {
        val md = MonthDay.from(date)
        val sortedByCalendar = ALL_TERMS.sortedBy { MonthDay.of(it.approxMonth, it.approxDay) }
        var matched = sortedByCalendar.last()
        for (term in sortedByCalendar) {
            if (!md.isBefore(MonthDay.of(term.approxMonth, term.approxDay))) {
                matched = term
            }
        }
        return matched
    }

    /** Returns the upcoming Solar Term and approximate days remaining from `date`. */
    fun nextTermCountdown(date: LocalDate = LocalDate.now()): Pair<SolarTermInfo, Int> {
        val sorted = ALL_TERMS.sortedBy { MonthDay.of(it.approxMonth, it.approxDay) }
        for (term in sorted) {
            val candidate = LocalDate.of(date.year, term.approxMonth, term.approxDay)
            if (candidate.isAfter(date)) {
                val days = java.time.temporal.ChronoUnit.DAYS.between(date, candidate).toInt()
                return term to days
            }
        }
        val firstNextYear = sorted.first()
        val nextDate = LocalDate.of(date.year + 1, firstNextYear.approxMonth, firstNextYear.approxDay)
        val days = java.time.temporal.ChronoUnit.DAYS.between(date, nextDate).toInt()
        return firstNextYear to days
    }
}

// ==================== 6. 扩展杂占：占灯花 / 响卜 / 相猫 / 相宅要诀（卷四 & 卷三） ====================

data class SpecialOmenGuide(
    val title: String,
    val source: String,
    val rules: List<Pair<String, String>>,
    val plainNote: String
)

object SpecialOmenCatalog {
    val GUIDES: List<SpecialOmenGuide> = listOf(
        SpecialOmenGuide(
            title = "鬼谷子先生响卜法",
            source = "卷四 · 第 213 页（听声辨兆趣诀）",
            rules = listOf(
                "核心做法" to "心有疑惑时，静夜出门不回头，将第一句无意中听到的旁人言语作为启示（忌黑道日）。",
                "听言断意" to "听见欢笑、喜庆、顺成之语主事可成；听见催促、抱怨、叹息则主宜暂缓再议。"
            ),
            plainNote = "类似心理学中的「投射启发」：当你纠结时，借外界偶然一句话照见自己内心真正倾向的答案。"
        ),
        SpecialOmenGuide(
            title = "占灯花报喜法",
            source = "卷四 · 第 212 页（古俗观灯火花报兆）",
            rules = listOf(
                "子丑寅时结灯花" to "主有远亲佳音、文书顺意或财喜临门之象。",
                "卯辰巳午时灯跳" to "多主日中宾客相邀、口福聚会，宜热情温和待人。",
                "申酉戌亥时灯爆" to "提示留心居家琐事与用火用电安全，早些安歇守静。"
            ),
            plainNote = "古人夜读点油灯，灯芯爆花视为「灯花报喜」的温馨民俗；现代也可当作提醒关注家里灯光氛围与电路安全。"
        ),
        SpecialOmenGuide(
            title = "传统相猫口诀",
            source = "卷二 · 第 138 页（《相猫法》与纳猫趣谈）",
            rules = listOf(
                "相猫总诀" to "猫儿身短最为良，眼用金银尾用长，面似虎威声振喊，老鼠闻之立便亡。",
                "护宠要旨" to "原书选「纳猫吉日」多取甲子、丙午、壬午、庚寅等平顺吉日，重在安顿新环境减少应激。"
            ),
            plainNote = "《玉匣记》里极有烟火气的民间生活智慧，领养小猫小狗前也可到「专项选吉日 → 领养猫狗」查个好日子。"
        ),
        SpecialOmenGuide(
            title = "居家入宅与修造避忌要诀",
            source = "卷三 · 阳宅与修造杂论",
            rules = listOf(
                "开门见喜" to "玄关与入户门保持明亮通透、少堆杂物，象征纳气清吉。",
                "动土先查" to "大件装修或改水电前，宜先避开「年家三煞方」「太岁岁破方」及「大红砂日」。"
            ),
            plainNote = "把古人「藏风聚气」的经验落到现代居住体验里，就是采光通风、动线舒畅、施工有序。"
        )
    )
}

// ==================== 7. 六十年《地母经》流年岁运（卷四 p.241-257 · 全60甲子专属白话） ====================

data class DimuYearInfo(
    val ganZhi: String,
    val sampleYears: String,
    val verseExcerpt: String,
    val plainNote: String
)

object DimuJingCatalog {

    private val FEATURED: Map<String, DimuYearInfo> = mapOf(
        "甲辰" to DimuYearInfo("甲辰年", "2024 / 1964", "春夏多变动，秋冬渐趋稳，高田早谋获收成。", "龙年节奏前紧后缓，重在提前布局与守住核心现金流。"),
        "乙巳" to DimuYearInfo("乙巳年", "2025 / 1965", "春寒须防疾，勤耕倍收全，巧思得利顺风行。", "蛇年宜精细化运作、以智取胜，注意春季换季保健。"),
        "丙午" to DimuYearInfo("丙午年", "2026 / 1966", "丙午赤马阳气旺，宜防急躁与旱火，务实稳进自有丰收。", "2026 火马年精力旺盛、春夏防急流波动，务实稳进、提前布局反而脱颖而出！"),
        "丁未" to DimuYearInfo("丁未年", "2027 / 1967", "丁未温和土火相生，春夏雨水调、秋冬宜早收，耕耘见实效。", "羊年气场趋于柔和务实，前期顺畅但后期宜早收口、落袋为安。"),
        "戊申" to DimuYearInfo("戊申年", "2028 / 1968", "戊申土生金旺，变中求新，勤劳筹谋自见收成。", "猴年利技术创新与提前抢跑，原诗强调「高下偏宜早」，早布局占先机。"),
        "己酉" to DimuYearInfo("己酉年", "2029 / 1969", "己酉秋实金成，收成渐显，谨防琐碎口舌即可安享。", "鸡年利于前期项目验收收获，百物易波动，低调务实最聚财。"),
        "庚戌" to DimuYearInfo("庚戌年", "2030 / 1970", "庚戌刚健守成，根基稳固，严冬防寒则百事顺。", "狗年贵在信守承诺、深耕核心基本盘，注意换季健康与稳健配置。"),
        "甲子" to DimuYearInfo("甲子年", "1984 / 2044", "潦损田畴，春夏多淹浸，秋冬少滴流，高田宜早种。", "六十甲子之首，象征新周期开启，春夏防波动、秋冬防偏干，早做预案最稳妥。")
    )

    fun forYear(solarYear: Int): DimuYearInfo {
        val stem = LunarCalendar.STEMS[((solarYear - 4) % 10 + 10) % 10]
        val branch = LunarCalendar.BRANCHES[((solarYear - 4) % 12 + 12) % 12]
        val gz = "$stem$branch"
        val featured = FEATURED[gz]
        if (featured != null) return featured
        val fullRec = YuXiaJiAssetRepository.dimuForSolarYear(solarYear)
        val verse = fullRec?.verse.orEmpty()
        return DimuYearInfo(
            ganZhi = "${gz}年",
            sampleYears = fullRec?.sampleYears ?: "$solarYear",
            verseExcerpt = verse.ifBlank { "《地母经》以六十甲子察岁时冷暖丰歉，${gz}年宜顺时应候、量入为出。" },
            plainNote = buildPlainNoteFromVerse(gz, verse)
        )
    }

    fun buildPlainNoteFromVerse(ganZhi: String, verse: String): String {
        val cleanGz = ganZhi.removeSuffix("年")
        FEATURED[cleanGz]?.let { return it.plainNote }
        if (verse.isBlank()) {
            return "《地母经》借六十甲子提醒观时顺候，${cleanGz}年宜提前做好财务缓冲与作息健康管理。"
        }
        val notes = mutableListOf<String>()
        when {
            verse.contains("淹没") || verse.contains("淹浸") || verse.contains("水流洪") || verse.contains("漂流") ->
                notes.add("原诗提示春夏易有雨水偏多或外界波澜，行事宜提前留足安全边际")
            verse.contains("旱") || verse.contains("少甘泉") || verse.contains("少雨水") || verse.contains("滴流") ->
                notes.add("原诗提示阶段性易偏旱或资源紧平衡，适合精打细算、避免盲目铺摊子")
            verse.contains("雨匀调") || verse.contains("甘雨") || verse.contains("雨水调") ->
                notes.add("原诗云节候较调匀，大环境整体趋于顺畅温和")
            else ->
                notes.add("原诗提示岁时冷暖交替有度，适合按节奏稳步推进计划")
        }
        when {
            verse.contains("大丰") || verse.contains("尽皆丰") || verse.contains("五谷有盈余") || verse.contains("快乐") || verse.contains("快活") || verse.contains("不用忧") || verse.contains("丰年") ->
                notes.add("年景底色偏丰饶顺心，利踏实耕耘见成效")
            verse.contains("一半空") || verse.contains("半收") || verse.contains("五分") || verse.contains("高田") ->
                notes.add("收获呈结构分化，宜选准高确定性方向「早布局、抓重点」")
            else ->
                notes.add("重在稳守主业、量入为出，切忌贪高求快")
        }
        if (verse.contains("瘟") || verse.contains("疾") || verse.contains("瘴") || verse.contains("严冻") || verse.contains("霜雪")) {
            notes.add("换季与冬季多注意防寒保暖、规律作息护健康")
        } else if (verse.contains("价例高") || verse.contains("贵如金") || verse.contains("无定价")) {
            notes.add("留意物价与行情波动，重要消费与投资多做比价")
        }
        return "${cleanGz}年白话要点：${notes.joinToString("；")}。（《地母经》原为古代农谚歌诀，现代重在提醒未雨绸缪。）"
    }

    fun featuredYears(): List<DimuYearInfo> = listOf("丙午", "丁未", "戊申", "己酉", "庚戌", "乙巳", "甲辰", "甲子")
        .map { FEATURED.getValue(it) }
}

// ==================== 9. 六十甲子全能速查台（卷一 p.18-21 + 卷二/卷三） ====================

data class SixtyJiaziProfile(
    val index: Int,
    val ganZhi: GanZhi,
    val xuZhenjunTag: String,
    val xuZhenjunText: String,
    val directions: GodDirections,
    val clashText: String,
    val dayNoble: String,
    val nightNoble: String,
    val joyMood: String,
    val heShenDir: String,
    val pengZuOriginal: String,
    val pengZuPlain: String,
    val specialTags: List<String>
)

object SixtyJiaziLookupEngine {

    private val NAYIN_30 = arrayOf(
        "海中金", "炉中火", "大林木", "路旁土", "剑锋金",
        "山头火", "涧下水", "城头土", "白蜡金", "杨柳木",
        "泉中水", "屋上土", "霹雳火", "松柏木", "长流水",
        "沙中金", "山下火", "平地木", "壁上土", "金箔金",
        "覆灯火", "天河水", "大驿土", "钗钏金", "桑柘木",
        "大溪水", "沙中土", "天上火", "石榴木", "大海水"
    )

    fun all60Names(): List<String> = (0 until 60).map { i ->
        "${LunarCalendar.STEMS[i % 10]}${LunarCalendar.BRANCHES[i % 12]}"
    }

    fun searchIndices(query: String): List<Int> {
        val q = SmartChineseSearch.normalize(query)
        if (q.isEmpty()) return (0 until 60).toList()
        return (0 until 60).mapNotNull { i ->
            val name = "${LunarCalendar.STEMS[i % 10]}${LunarCalendar.BRANCHES[i % 12]}"
            val nayin = NAYIN_30[i / 2]
            val xu = YuXiaJiAssetRepository.xuZhenjunForGanZhi(name)
            val score = SmartChineseSearch.scoreRecord(
                rawQuery = q,
                primaryTitle = name,
                keywords = listOf(nayin, xu?.tag.orEmpty()),
                originalText = xu?.text.orEmpty()
            )
            if (score > 0) i to score else null
        }
            .sortedWith(compareByDescending<Pair<Int, Int>> { it.second }.thenBy { it.first })
            .map { it.first }
    }

    fun profile(index0To59: Int): SixtyJiaziProfile {
        val idx = ((index0To59 % 60) + 60) % 60
        val sIdx = idx % 10
        val bIdx = idx % 12
        val gz = GanZhi(
            index = idx,
            stemIndex = sIdx,
            branchIndex = bIdx,
            stem = LunarCalendar.STEMS[sIdx],
            branch = LunarCalendar.BRANCHES[bIdx],
            naYin = NAYIN_30[idx / 2]
        )
        val xu = YuXiaJiAssetRepository.xuZhenjunForGanZhi(gz.text)
        val (pzOrig, pzPlain) = YuXiaJiEngine.pengZuForStemAndBranch(sIdx, bIdx)
        val tags = mutableListOf<String>()
        if (YuXiaJiEngine.isTianEn(gz.text)) tags.add("天恩吉日")
        if (YuXiaJiEngine.isShiEDaBai(gz.text)) tags.add("十恶大败日(慎大额投资)")
        if (YuXiaJiEngine.isTanBingTaboo(gz.text)) tags.add("探病忌日")

        return SixtyJiaziProfile(
            index = idx,
            ganZhi = gz,
            xuZhenjunTag = xu?.tag ?: "常规择用",
            xuZhenjunText = xu?.text ?: "${gz.text}日：依当日建除与小六壬择用。",
            directions = YuXiaJiEngine.godDirections(sIdx),
            clashText = YuXiaJiEngine.clashInfoPublic(bIdx),
            dayNoble = YuXiaJiEngine.dayNoblePublic(sIdx),
            nightNoble = YuXiaJiEngine.nightNoblePublic(sIdx),
            joyMood = YuXiaJiEngine.joyGodMoodPublic(sIdx),
            heShenDir = YuXiaJiEngine.heShenDirectionPublic(idx),
            pengZuOriginal = pzOrig,
            pengZuPlain = pzPlain,
            specialTags = tags
        )
    }
}

// ==================== 10. 卷二出行择吉全攻略（p.115-119） ====================

data class TravelAlmanacSnapshot(
    val lunarMonthText: String,
    val monthBestBranches: String,
    val tianFanDiFuHours: String,
    val biYuJingTaboo: String,
    val dragonGodDays: String,
    val shichenDirections: List<Pair<String, String>>
)

object TravelAlmanacEngine {

    // 卷二 p.117《出行诀法》
    private val MONTH_TRAVEL_GOOD = arrayOf(
        "子、午日吉（忌巳日）", "申、丑、未日吉（忌巳日）", "寅、申日吉（忌巳日）",
        "子、卯日吉（忌巳日）", "寅、申、午日吉（忌巳日）", "未日吉（忌巳日）",
        "午、申日最强（忌巳日）", "未、酉、亥、甲日吉（忌巳日）", "子、午日吉（忌巳日）",
        "子、亥、酉日吉（忌巳日）", "子、寅日昌（忌巳日）", "亥日吉（忌巳日）"
    )

    // 卷二 p.118《天翻地覆时》（出行忌避时辰）
    private val TIAN_FAN_DI_FU = arrayOf(
        "巳时、亥时", "辰时、戌时", "申时、酉时", "巳时、申时",
        "丑时、卯时", "子时、午时", "亥时、酉时", "戌时、辰时",
        "卯时、酉时", "午时、辰时", "寅时、未时", "巳时、卯时"
    )

    // 卷二 p.119《许真君传授龙神会日》（忌行船涉水主风浪）
    private val DRAGON_GOD_DAYS = arrayOf(
        "初三、初八、十一", "初三、初九、十二、月底", "初三、初七、廿七",
        "初八、十二、十七、十九", "初五、十一、廿九", "初九、廿七",
        "初七、初九、十五、廿七", "初二、初八、廿七", "初八、十五、十七",
        "初八、十五、廿七", "初八、十五、廿五", "初八、十五、廿三"
    )

    // 卷二 p.117《出行十二时吉凶方向》
    private val SHICHEN_TRAVEL_DIRS = listOf(
        "子时(23-01)" to "西南吉 · 东北凶",
        "丑时(01-03)" to "西北吉 · 东南凶",
        "寅时(03-05)" to "四方皆吉",
        "卯时(05-07)" to "正南吉 · 余慎",
        "辰时(07-09)" to "正北吉 · 余慎",
        "巳时(09-11)" to "西南吉 · 东北凶",
        "午时(11-13)" to "正北吉 · 余慎",
        "未时(13-15)" to "西北吉 · 东南凶",
        "申时(15-17)" to "避正北 · 余三方吉",
        "酉时(17-19)" to "四方皆吉",
        "戌时(19-21)" to "西北吉 · 东南凶",
        "亥时(21-23)" to "四方皆吉"
    )

    fun forMonthAndDay(lunarMonth: Int, lunarDay: Int, monthText: String): TravelAlmanacSnapshot {
        val mIdx = (lunarMonth - 1).coerceIn(0, 11)
        val biYu = when (lunarDay) {
            1 -> "今日初一：《碧玉经》提示忌向正西方远行"
            8 -> "今日初八：《碧玉经》提示忌向正南方远行"
            15 -> "今日十五：《碧玉经》提示忌向正东方远行"
            29, 30 -> "今日月晦：《碧玉经》提示忌向正北方远行"
            else -> "今日无《碧玉经》初一/初八/十五/月晦方位禁忌；四顺诀：开宜行、成宜离、寅宜行、卯宜归。"
        }
        return TravelAlmanacSnapshot(
            lunarMonthText = monthText,
            monthBestBranches = MONTH_TRAVEL_GOOD[mIdx],
            tianFanDiFuHours = TIAN_FAN_DI_FU[mIdx],
            biYuJingTaboo = biYu,
            dragonGodDays = DRAGON_GOD_DAYS[mIdx],
            shichenDirections = SHICHEN_TRAVEL_DIRS
        )
    }
}

// ==================== 11. 干支五行、逐月吉凶星与古法速查（卷一 p.74-87 & 卷三 p.140-155） ====================

data class StemRefItem(
    val stem: String,
    val yinYangElement: String,
    val directionSeason: String,
    val combinesWith: String,
    val classicNote: String
)

data class BranchRefItem(
    val branch: String,
    val zodiac: String,
    val yinYangElement: String,
    val monthAndHour: String,
    val clash: String,
    val sixHarmony: String,
    val threeHarmony: String,
    val sixHarm: String
)

data class MonthlySpiritSummary(
    val monthNumber: Int,
    val monthName: String,
    val monthBuild: String,
    val tianDe: String,
    val yueDe: String,
    val tianXi: String,
    val yueCai: String,
    val tianZei: String,
    val xiaoHongSha: String,
    val wangWangDay: String,
    val tianFanDiFu: String
)

object GanZhiAndMonthlySpiritsCatalog {

    val TEN_STEMS: List<StemRefItem> = listOf(
        StemRefItem("甲", "阳木", "正东 · 春季", "甲己合化土", "参天栋梁之木，主仁厚上进、有担当与开创力。"),
        StemRefItem("乙", "阴木", "正东 · 春季", "乙庚合化金", "花草藤蔓之木，主柔和变通、善于借势与沟通协调。"),
        StemRefItem("丙", "阳火", "正南 · 夏季", "丙辛合化水", "太阳猛烈之火，主光明坦荡、热情行动力强。"),
        StemRefItem("丁", "阴火", "正南 · 夏季", "丁壬合化木", "灯烛文明之火，主细腻专注、利文书思考与温情。"),
        StemRefItem("戊", "阳土", "中央 · 四季末", "戊癸合化火", "城墙高山之土，主厚重守信、稳重抗压。"),
        StemRefItem("己", "阴土", "中央 · 四季末", "甲己合化土", "田园滋养之土，主包容务实、细心善收纳。"),
        StemRefItem("庚", "阳金", "正西 · 秋季", "乙庚合化金", "斧钺刚健之金，主果断讲义气、执行力锋利。"),
        StemRefItem("辛", "阴金", "正西 · 秋季", "丙辛合化水", "珠玉温润之金，主精致审美、重细节与口碑。"),
        StemRefItem("壬", "阳水", "正北 · 冬季", "丁壬合化木", "江海奔流之水，主格局宽广、机敏善变通。"),
        StemRefItem("癸", "阴水", "正北 · 冬季", "戊癸合化火", "雨露润物之水，主灵动柔和、洞察力强。")
    )

    val TWELVE_BRANCHES: List<BranchRefItem> = listOf(
        BranchRefItem("子", "鼠", "阳水", "冬月 · 23-01时", "冲马(午)", "六合牛(丑)", "申子辰三合水", "害羊(未)"),
        BranchRefItem("丑", "牛", "阴土", "腊月 · 01-03时", "冲羊(未)", "六合鼠(子)", "巳酉丑三合金", "害马(午)"),
        BranchRefItem("寅", "虎", "阳木", "正月 · 03-05时", "冲猴(申)", "六合猪(亥)", "寅午戌三合火", "害蛇(巳)"),
        BranchRefItem("卯", "兔", "阴木", "二月 · 05-07时", "冲鸡(酉)", "六合狗(戌)", "亥卯未三合木", "害龙(辰)"),
        BranchRefItem("辰", "龙", "阳土", "三月 · 07-09时", "冲狗(戌)", "六合鸡(酉)", "申子辰三合水", "害兔(卯)"),
        BranchRefItem("巳", "蛇", "阴火", "四月 · 09-11时", "冲猪(亥)", "六合猴(申)", "巳酉丑三合金", "害虎(寅)"),
        BranchRefItem("午", "马", "阳火", "五月 · 11-13时", "冲鼠(子)", "六合羊(未)", "寅午戌三合火", "害牛(丑)"),
        BranchRefItem("未", "羊", "阴土", "六月 · 13-15时", "冲牛(丑)", "六合马(午)", "亥卯未三合木", "害鼠(子)"),
        BranchRefItem("申", "猴", "阳金", "七月 · 15-17时", "冲虎(寅)", "六合蛇(巳)", "申子辰三合水", "害猪(亥)"),
        BranchRefItem("酉", "鸡", "阴金", "八月 · 17-19时", "冲兔(卯)", "六合龙(辰)", "巳酉丑三合金", "害狗(戌)"),
        BranchRefItem("戌", "狗", "阳土", "九月 · 19-21时", "冲龙(辰)", "六合兔(卯)", "寅午戌三合火", "害鸡(酉)"),
        BranchRefItem("亥", "猪", "阴水", "十月 · 21-23时", "冲蛇(巳)", "六合虎(寅)", "亥卯未三合木", "害猴(申)")
    )

    private val M_NAMES = arrayOf("正月", "二月", "三月", "四月", "五月", "六月", "七月", "八月", "九月", "十月", "十一月", "十二月")
    private val M_BUILD = arrayOf("建寅", "建卯", "建辰", "建巳", "建午", "建未", "建申", "建酉", "建戌", "建亥", "建子", "建丑")
    private val TIAN_DE = arrayOf("丁", "申", "壬", "辛", "亥", "甲", "癸", "寅", "丙", "乙", "己", "庚")
    private val YUE_DE = arrayOf("丙", "甲", "壬", "庚", "丙", "甲", "壬", "庚", "丙", "甲", "壬", "庚")
    private val TIAN_XI = arrayOf("戌", "亥", "子", "丑", "寅", "卯", "辰", "巳", "午", "未", "申", "酉")
    private val YUE_CAI = arrayOf("午", "巳", "巳", "未", "酉", "亥", "午", "巳", "巳", "未", "酉", "亥")
    private val TIAN_ZEI = arrayOf("辰", "酉", "寅", "未", "子", "巳", "戌", "卯", "申", "丑", "午", "亥")
    private val XIAO_HS = arrayOf("巳", "酉", "丑", "巳", "酉", "丑", "巳", "酉", "丑", "巳", "酉", "丑")
    private val WANG_WANG = arrayOf("初七", "十四", "廿一", "初八", "十六", "廿四", "初九", "十八", "廿七", "初十", "二十", "三十")
    private val TFDF = arrayOf("巳/亥时", "辰/戌时", "申/酉时", "巳/申时", "丑/卯时", "子/午时", "亥/酉时", "戌/辰时", "卯/酉时", "午/辰时", "寅/未时", "巳/卯时")

    val MONTHLY_SPIRITS: List<MonthlySpiritSummary> = (0 until 12).map { i ->
        MonthlySpiritSummary(
            monthNumber = i + 1,
            monthName = M_NAMES[i],
            monthBuild = M_BUILD[i],
            tianDe = "${TIAN_DE[i]}日",
            yueDe = "${YUE_DE[i]}日",
            tianXi = "${TIAN_XI[i]}日",
            yueCai = "${YUE_CAI[i]}日",
            tianZei = "${TIAN_ZEI[i]}日",
            xiaoHongSha = "${XIAO_HS[i]}日",
            wangWangDay = WANG_WANG[i],
            tianFanDiFu = TFDF[i]
        )
    }

    val MONTHLY_STAR_EXPLANATIONS: List<Triple<String, Boolean, String>> = listOf(
        Triple("天德吉日", true, "头号化煞大吉星！逢天德日办正事、签约、搬家、就医皆可逢凶化吉，能压制多数小凶煞。"),
        Triple("月德吉日", true, "当月福德贵人星，主温和顺遂、贵人相助，极利洽谈合作、入职与家宅安顿。"),
        Triple("天喜吉日", true, "喜庆和合吉星，主开心顺意，最利婚嫁定亲、约会表白、开业庆典与拓展人脉。"),
        Triple("月财吉日", true, "当月财气最旺之日，利商务开市、财务结算、收账催款与开启新收入渠道。"),
        Triple("小红砂日", false, "卷二常规小忌日，原书提示出行、嫁娶与重要启动宜避开或搭配强吉星化解。"),
        Triple("天贼日", false, "防疏漏失财之煞，提醒管好随身财物、核对合同金额，大额投资与远行宜慎。"),
        Triple("往亡忌日", false, "古籍出行与赴任忌日，主「去而难成」，远行出差、上官入职与新开工尽量错开。"),
        Triple("天翻地覆时", false, "当月出行最忌的两个时辰，临时赶路尽量避开这两个时段，留足交通安全提前量。")
    )

    val JINFU_ALL_NINE_STARS: List<Triple<String, Boolean, String>> = listOf(
        Triple("煞贡", true, "第一大吉星：百事大吉、诸事顺遂，极利签约、立项、出行与见贵人。"),
        Triple("直星", true, "中上吉星：直星行事可人心，利沟通推进、述职汇报与落实计划。"),
        Triple("人专", true, "温和吉星：人专诸事并清宁，利居家安顿、学习进修与感情和合。"),
        Triple("妖星", false, "偏凶星：忌贸然开工或草率决定，守静稳妥、少走捷径。"),
        Triple("惑星", false, "暗滞星：主犹豫拖延，重要决策多核实信息、别轻信口头承诺。"),
        Triple("禾刀", false, "防损星：防急躁摩擦与冲动消费，稳守预算与情绪。"),
        Triple("卜木", false, "凶星：原书注忌大兴动土与激进变动，宜常规守成。"),
        Triple("角己", false, "凶星：低调行事、远离是非口舌与高风险博弈。"),
        Triple("立早", false, "偏慎星：容易遇临时小变数，凡事提前做预案即可平稳化解。")
    )

    val CLASSIC_MINI_GUIDES: List<Pair<String, String>> = listOf(
        "《猫眼定时辰歌》（卷一 p.74）" to "子午卯酉一条线（瞳孔细如线），寅申巳亥圆如镜（瞳孔正圆），辰戌丑未枣核形（瞳孔椭圆如枣核）。古人看猫瞳随光线缩放辨别大致时辰！",
        "《五行相生相克》（卷三 p.141）" to "相生（彼此助益）：木生火 → 火生土 → 土生金 → 金生水 → 水生木；\n相克（互相制约）：木克土 → 土克水 → 水克火 → 火克金 → 金克木。\n💡 用法：小六壬里日宫生时宫主顺畅得助，时宫克日宫则提醒遇阻宜稳。",
        "《五虎遁 & 五鼠遁四柱起例》（卷三 p.155）" to "年上起月（五虎遁）：甲己之年丙作首，乙庚之岁戊为头，丙辛必定寻庚起，丁壬壬位顺行流，戊癸甲寅好追求。\n日上起时（五鼠遁）：甲己还加甲，乙庚丙作初，丙辛从戊起，丁壬庚子居，戊癸何方发，壬子是真途。"
    )
}
