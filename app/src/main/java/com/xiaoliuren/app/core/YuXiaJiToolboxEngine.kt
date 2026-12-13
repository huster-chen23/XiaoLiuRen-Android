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
    val score: Int,
    val reasons: List<String>
)

object AuspiciousDayFinder {

    fun findBestDays(
        goal: AuspiciousGoal,
        startDate: LocalDate = LocalDate.now(),
        scanDays: Int = 30,
        limit: Int = 8
    ): List<AuspiciousDayCandidate> {
        val candidates = mutableListOf<AuspiciousDayCandidate>()
        for (offset in 0 until scanDays) {
            val d = startDate.plusDays(offset.toLong())
            val snap = LunarCalendar.snapshot(d.atTime(12, 0), LateZiRule.MODERN_00)
            val yxj = YuXiaJiEngine.evaluate(snap)
            val xlr = XiaoLiuRenCalculator.calculate(d.atTime(12, 0), LateZiRule.MODERN_00, false)

            var score = 50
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
                score += 8
                reasons.add("黄道吉日")
            }
            if (yxj.auspiciousTags.isNotEmpty()) {
                score += 10
                reasons.add("吉神：${yxj.auspiciousTags.first().substringBefore("（")}")
            }
            if (xlr.dayPalace.isAuspicious) {
                score += 8
                reasons.add("小六壬日宫「${xlr.dayPalace.displayName}」")
            }
            if (yxj.mansion.isAuspicious) {
                score += 5
            }

            // Penalties for major taboos
            if (yxj.tabooWarnings.any { it.contains("杨公忌") }) score -= 45
            if (yxj.tabooWarnings.any { it.contains("十恶大败") }) score -= 25
            if (yxj.tabooWarnings.any { it.contains("月忌日") }) score -= 18
            if (yxj.tabooWarnings.any { it.contains("赤口日") }) score -= 15
            if (yxj.jianChu.name == "破" && goal != AuspiciousGoal.MEDICAL) score -= 25
            if (yxj.jianChu.name == "闭") score -= 20
            if (goal == AuspiciousGoal.MARRIAGE && snap.dayGanZhi.branch == "亥") score -= 20
            if (goal == AuspiciousGoal.RENOVATE_BED && snap.dayGanZhi.branch == "申") score -= 20

            if (score >= 72) {
                candidates.add(
                    AuspiciousDayCandidate(
                        solarDate = d,
                        solarDateText = LunarCalendar.formatSolarDate(d),
                        weekdayText = LunarCalendar.weekdayText(d.dayOfWeek),
                        lunarShortText = snap.lunarDate.shortText,
                        dayGanZhi = snap.dayGanZhi.text,
                        jianChuName = yxj.jianChu.name,
                        xiaoLiuRenDayPalace = xlr.dayPalace.displayName,
                        score = score.coerceAtMost(99),
                        reasons = reasons.ifEmpty { listOf("整体平稳无大忌") }
                    )
                )
            }
        }
        return candidates.sortedWith(compareByDescending<AuspiciousDayCandidate> { it.score }.thenBy { it.solarDate }).take(limit)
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
}

// ==================== 3. 属相配婚与冲合（卷三 p.153-160） ====================

data class ZodiacMatchResult(
    val maleZodiac: String,
    val femaleZodiac: String,
    val relationTag: String,
    val score: Int,
    val classicBasis: String,
    val brideBestMonths: String,
    val brideGoodMonths: String,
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

        return ZodiacMatchResult(
            maleZodiac = ZODIACS[m],
            femaleZodiac = ZODIACS[f],
            relationTag = tag,
            score = score,
            classicBasis = basis,
            brideBestMonths = bestM,
            brideGoodMonths = goodM,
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
}

// ==================== 6. 传统道家符箓文化图鉴（卷四 p.213-219, 231 & 卷二 p.118） ====================

data class TalismanItem(
    val id: String,
    val name: String,
    val category: String,
    val sourceChapter: String,
    val incantation: String,
    val classicUsage: String,
    val sealChars: List<String>, // 用于矢量朱砂符印预览的传统字头
    val culturalNote: String
)

object TalismanCatalog {

    val ITEMS: List<TalismanItem> = listOf(
        TalismanItem(
            id = "sihang",
            name = "出行四纵五横护行法",
            category = "出行平安",
            sourceChapter = "卷二 · 出行紧急不暇择日当作纵横法",
            incantation = "四纵五横，吾今出行，禹王卫道，蚩尤避兵，盗贼不得起，虎狼不得侵，行远归乡里。",
            classicUsage = "传统记载：若紧急出门来不及择日，立于门内以右手画四竖五横并默念口诀后出发，慎勿回头。",
            sealChars = listOf("敕", "四纵", "五横", "安行"),
            culturalNote = "源自道家「禹步」与奇门护身民俗，现代可作为出差远行前的心理定心仪式，同时务必做好交通安全检查。"
        ),
        TalismanItem(
            id = "bad_dream",
            name = "镇恶梦安神符",
            category = "安神助眠",
            sourceChapter = "卷四 · 镇恶梦符",
            incantation = "赫赫阳阳，日出东方。此符断却恶梦，拔除不祥。急急如律令，敕！",
            classicUsage = "原书载：黄纸朱书，佩戴或安贴于卧床附近，用以祈愿断除惊梦、一夜安眠。",
            sealChars = listOf("敕", "镇梦", "安神", "吉"),
            culturalNote = "古代面对频繁噩梦的心理慰藉民俗；现代若常做噩梦，建议睡前远离蓝光、放松减压并保持卧室通风。"
        ),
        TalismanItem(
            id = "tianshi_general",
            name = "张天师祛病敕符仪轨",
            category = "传统祛病文献",
            sourceChapter = "卷四 · 张天师祛病符法",
            incantation = "赫赫阳阳，日出东方。吾敕此符，普扫不祥。降伏妖怪，化为吉祥。急急如律令，敕！",
            classicUsage = "原书按初一至三十列有三十道祛病符图，传统用法多为佩带或贴于门户床头，并辅以仪轨祈安。",
            sealChars = listOf("敕", "天师", "扫厄", "康宁"),
            culturalNote = "⚠️ 传统文化文献图鉴：古代医疗条件匮乏时用于心理抚慰，现代身体不适请务必科学就医、遵医嘱治疗！"
        ),
        TalismanItem(
            id = "zhen_zong",
            name = "镇诸怪总符",
            category = "镇宅安家",
            sourceChapter = "卷四 · 镇诸怪符法",
            incantation = "赫赫阳阳，日出东方。吾敕此符，普扫不祥。捉怪使天蓬力士，化为吉祥。",
            classicUsage = "原书载：若遇居家异象受惊，黄纸朱书佩戴随身，祈愿定惊安宅。",
            sealChars = listOf("敕", "镇宅", "化吉", "安"),
            culturalNote = "反映古代民间「见怪不怪，以正气压惊」的宅居习俗，体现古人对居家安全感的重视。"
        ),
        TalismanItem(
            id = "zhen_bed",
            name = "镇床帐枕被符",
            category = "镇宅安家",
            sourceChapter = "卷四 · 镇诸怪符法",
            incantation = "日出东方，普扫不祥，卧榻安宁，百邪退藏。",
            classicUsage = "原书载：朱书此符佩带或安放床头，祈愿卧室清净、夜卧安稳。",
            sealChars = listOf("敕", "安榻", "清宁", "吉"),
            culturalNote = "对应现代居家「安睡」需求，日常保持卧室整洁与舒适灯光同样能带来极佳睡眠质量。"
        ),
        TalismanItem(
            id = "zhen_kitchen",
            name = "镇灶釜厨房符",
            category = "居家饮食",
            sourceChapter = "卷四 · 镇诸怪符法",
            incantation = "司命灶君，护佑家门，火德安平，衣食丰盈。",
            classicUsage = "原书载：朱书此符贴于厨房灶台近处，祈愿用火平安、家宅丰足。",
            sealChars = listOf("敕", "灶安", "丰足", "吉"),
            culturalNote = "古代厨房灶神信仰的延伸；现代厨房重在定期检查燃气阀门与电路安全。"
        ),
        TalismanItem(
            id = "zhen_travel",
            name = "镇舟车出行符",
            category = "出行平安",
            sourceChapter = "卷四 · 镇诸怪符法",
            incantation = "舟车利涉，四方清平，出入顺遂，平安归程。",
            classicUsage = "原书载：朱书此符安置于舟车处，祈愿水陆行程平安无虞。",
            sealChars = listOf("敕", "利涉", "舟车", "平"),
            culturalNote = "古代行船乘车求平安的民俗图鉴，相当于今天的车载平安挂件文化源头。"
        ),
        TalismanItem(
            id = "zhen_gate",
            name = "镇大门平安符",
            category = "镇宅安家",
            sourceChapter = "卷四 · 镇诸怪符法（镇禽鸟野兽入宅符）",
            incantation = "门神护卫，邪祟不入，家宅兴隆，四季安康。",
            classicUsage = "原书载：朱书贴于大门之上，祈愿门户清吉、外扰不侵。",
            sealChars = listOf("敕", "护门", "家安", "昌"),
            culturalNote = "与贴门神、春联同属中华门户祈福民俗文化，寄托家庭平安兴旺的美好愿望。"
        )
    )
}

// ==================== 7. 扩展杂占：占鸦鸣方位 / 灯花 / 响卜（卷四 p.212-213） ====================

data class SpecialOmenGuide(
    val title: String,
    val source: String,
    val rules: List<Pair<String, String>>,
    val plainNote: String
)

object SpecialOmenCatalog {
    val GUIDES: List<SpecialOmenGuide> = listOf(
        SpecialOmenGuide(
            title = "占鸦鸣鹊噪方位法",
            source = "卷四 · 第 212 页（按鸟鸣飞来方向查吉凶）",
            rules = listOf(
                "正东方鸣" to "寅卯时主送物、辰巳时主风雨、午时防争竞、未申酉时宜稳守",
                "东南方鸣" to "寅卯时防口舌、辰巳时有女客至、午时有客来访、酉时防琐事",
                "正南方鸣" to "寅卯时大吉、辰巳时有人邀约、午时防争论、未申有远信、酉时故人来",
                "西南方鸣" to "寅卯时大吉、辰巳时有人请客、未申主天雨、酉时有人相约"
            ),
            plainNote = "古人听喜鹊或乌鸦鸣叫，认为须结合飞来的方向与时辰综合看，整体朝南、西南方向鸣叫多主客来与邀约之喜。"
        ),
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
            title = "相猫法与出行十二时吉方",
            source = "卷二 · 第 117 & 138 页",
            rules = listOf(
                "相猫口诀" to "猫儿身短最为良，眼用金银尾用长，面似虎威声振喊，老鼠闻之立便亡。",
                "出行吉方" to "寅/酉/亥时四方皆吉；子/巳时利西南；丑/未/戌时利西北；卯时利南；辰/午时利北；申时避北余吉。"
            ),
            plainNote = "《玉匣记》里既实用又可爱的民间生活智慧，临时出门也可顺手对照时辰吉方。"
        )
    )
}

// ==================== 8. 六十年《地母经》流年岁运（卷四 p.241-257） ====================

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
        "丙午" to DimuYearInfo("丙午年", "2026 / 1966", "丙午赤马阳气旺，宜防急躁与旱火，务实稳进自有丰收。", "2026 火马年精力旺盛、行业变化快，忌盲目冒进，稳扎稳打反而脱颖而出！"),
        "丁未" to DimuYearInfo("丁未年", "2027 / 1967", "丁未温和土火相生，春夏顺遂、秋冬蓄势，耕耘见实效。", "羊年气场趋于柔和务实，利团队深耕、积累口碑与长线布局。"),
        "戊申" to DimuYearInfo("戊申年", "2028 / 1968", "戊申土生金旺，变中求新，勤劳筹谋自见收成。", "猴年利技术创新、灵活应变与跨界拓展，忌固步自封。"),
        "己酉" to DimuYearInfo("己酉年", "2029 / 1969", "己酉秋实金成，收成渐显，谨防琐碎口舌即可安享。", "鸡年利于前期项目验收收获，低调务实最聚财。"),
        "庚戌" to DimuYearInfo("庚戌年", "2030 / 1970", "庚戌刚健守成，根基稳固，防大起大落则百事顺。", "狗年贵在信守承诺、深耕老客户与长期资产稳健配置。"),
        "甲子" to DimuYearInfo("甲子年", "1984 / 2044", "潦损田畴，春夏多淹浸，秋冬少滴流，高田宜早种。", "六十甲子之首，象征新周期开启，重在防涝防波动、早做预案。")
    )

    fun forYear(solarYear: Int): DimuYearInfo {
        val stem = LunarCalendar.STEMS[((solarYear - 4) % 10 + 10) % 10]
        val branch = LunarCalendar.BRANCHES[((solarYear - 4) % 12 + 12) % 12]
        val gz = "$stem$branch"
        return FEATURED[gz] ?: DimuYearInfo(
            ganZhi = "${gz}年",
            sampleYears = "$solarYear",
            verseExcerpt = "《地母经》以六十甲子察岁时冷暖丰歉，${gz}年宜顺时应候、量入为出。",
            plainNote = "《地母经》原为古代农事丰歉预测歌诀，现代可借其提醒关注气候变化、提前做好财务与生活预案。"
        )
    }

    fun featuredYears(): List<DimuYearInfo> = listOf("丙午", "丁未", "戊申", "己酉", "庚戌", "乙巳", "甲辰", "甲子")
        .map { FEATURED.getValue(it) }
}
