package com.xiaoliuren.app.core

import java.time.LocalDate

enum class LifePalaceMode(
    val code: String,
    val title: String,
    val subtitle: String
) {
    MONTH_ONLY(
        code = "month_only",
        title = "出生月宫定命宫",
        subtitle = "月宫法自然延伸：大安起正月数至出生农历月即本命宫（无需记出生时辰）"
    ),
    FULL_THREE_PALACE(
        code = "full_three",
        title = "月→日→时完整三宫",
        subtitle = "完整生辰三步落宫：出生农历月起大安 → 顺数出生日 → 顺数出生时辰为命宫"
    )
}

/**
 * Authentic 《绘图全本玉匣记·卷三 p.159》 生年命宫（东四命 / 西四命九宫命卦）：
 * 一坎、三震、四巽、九离为东四命；二坤、六乾、七兑、八艮为西四命；男五寄坤二，女五寄艮八。
 */
data class EastWestLifeGua(
    val rawNumber: Int,
    val effectiveNumber: Int,
    val trigram: String,
    val starName: String,
    val groupName: String, // "东四命" | "西四命"
    val isEastFour: Boolean,
    val bestDirections: String,
    val plainNote: String
)

data class LiunianMonthEntry(
    val lunarMonth: Int,
    val monthName: String,
    val palace: Palace,
    val isCurrentMonth: Boolean,
    val moodTag: String, // "黄金冲刺" / "稳顺吉月" / "蓄力守成" / "谨言避坑"
    val briefAdvice: String
)

data class LiunianYearEntry(
    val targetLunarYear: Int,
    val yearGanZhi: String,
    val virtualAge: Int,
    val palace: Palace,
    val nineStar: NineStarInfo,
    val synergyStars: Int,   // 2=⭐⭐双吉大旺, 1=⭐偏吉顺进, 0=平衡历练, -1=双慎守成
    val synergyTag: String,
    val elementRelation: String,
    val comboVerdict: String,
    val focusAdvice: String
)

data class XiaoLiuRenLiunianReport(
    val mode: LifePalaceMode,
    val birthLunarYear: Int,
    val birthLunarMonth: Int,
    val birthLunarDay: Int,
    val birthShichen: Int,
    val isMale: Boolean,
    val birthMonthPalace: Palace,
    val birthDayPalace: Palace,
    val birthHourPalace: Palace,
    val lifePalace: Palace,
    val lifePalaceTrait: String,
    val eastWestGua: EastWestLifeGua,
    val activeYear: LiunianYearEntry,
    val twelveYearTimeline: List<LiunianYearEntry>,
    val monthlyCurve: List<LiunianMonthEntry>
)

/**
 * Deterministic Xiao Liu Ren Annual & Monthly Fortune Engine (小六壬定命宫排流年/流月)
 * seamlessly cross-referenced with 《玉匣记·卷一》 九曜星君 & 《玉匣记·卷三 p.159》 生年东四/西四命宫.
 */
object XiaoLiuRenLiunianEngine {

    private val LUNAR_MONTH_NAMES = arrayOf(
        "正月", "二月", "三月", "四月", "五月", "六月",
        "七月", "八月", "九月", "十月", "冬月", "腊月"
    )

    /**
     * Exact universal formula verified against 《玉匣记·卷三 p.159》 & 《时宪书》：
     * - Male:   raw = ((2000 - birthYear) % 9 + 9) % 9; if 0 -> 9; 5 -> 2 (男寄坤二宫)
     * - Female: raw = ((birthYear - 1994) % 9 + 9) % 9; if 0 -> 9; 5 -> 8 (女寄艮八宫)
     * Note invariant: (maleRaw + femaleRaw) ≡ 6 (mod 9) across all years!
     */
    fun calculateEastWestLifeGua(birthLunarYear: Int, isMale: Boolean): EastWestLifeGua {
        val rawMod = if (isMale) {
            ((2000 - birthLunarYear) % 9 + 9) % 9
        } else {
            ((birthLunarYear - 1994) % 9 + 9) % 9
        }
        val raw = if (rawMod == 0) 9 else rawMod
        val eff = when {
            raw == 5 && isMale -> 2 // 男寄坤二宫
            raw == 5 && !isMale -> 8 // 女寄艮八宫
            else -> raw
        }
        val (trigram, starName, east) = when (eff) {
            1 -> Triple("坎一宫", "一白贪狼", true)
            2 -> Triple("坤二宫", "二黑巨门", false)
            3 -> Triple("震三宫", "三碧禄存", true)
            4 -> Triple("巽四宫", "四绿文曲", true)
            6 -> Triple("乾六宫", "六白武曲", false)
            7 -> Triple("兑七宫", "七赤破军", false)
            8 -> Triple("艮八宫", "八白左辅", false)
            else -> Triple("离九宫", "九紫右弼", true)
        }
        val jiNote = if (raw == 5) {
            if (isMale) "（原落五宫，依卷三古法「男寄坤二宫」）" else "（原落五宫，依卷三古法「女寄艮八宫」）"
        } else ""
        val group = if (east) "东四命" else "西四命"
        val bestDirs = if (east) "正东、东南、正南、正北（宜选坎/离/震/巽宅）" else "正西、西北、西南、东北（宜选乾/坤/艮/兑宅）"
        val plain = if (east) {
            "《玉匣记·卷三 p.159》载：生年属「东四命」$jiNote，居住与办公桌优先借正东、东南、正南、正北四吉方，传统合婚亦喜东四相配。"
        } else {
            "《玉匣记·卷三 p.159》载：生年属「西四命」$jiNote，居住与办公桌优先借正西、西北、西南、东北四吉方，传统合婚亦喜西四相配。"
        }
        return EastWestLifeGua(
            rawNumber = raw,
            effectiveNumber = eff,
            trigram = trigram,
            starName = starName,
            groupName = group,
            isEastFour = east,
            bestDirections = bestDirs,
            plainNote = plain
        )
    }

    fun calculate(
        birthLunarYear: Int,
        birthLunarMonth: Int,
        birthLunarDay: Int = 1,
        birthShichen: Int = 7,
        isMale: Boolean = true,
        mode: LifePalaceMode = LifePalaceMode.MONTH_ONLY,
        targetLunarYear: Int = LunarCalendar.toLunar(LocalDate.now()).year,
        currentLunarYear: Int = LunarCalendar.toLunar(LocalDate.now()).year,
        currentLunarMonth: Int = LunarCalendar.toLunar(LocalDate.now()).month
    ): XiaoLiuRenLiunianReport {
        val m = birthLunarMonth.coerceIn(1, 12)
        val d = birthLunarDay.coerceIn(1, 30)
        val sc = birthShichen.coerceIn(1, 12)

        val monthIdx = (m - 1) % 6
        val dayIdx = (monthIdx + d - 1) % 6
        val hourIdx = (dayIdx + sc - 1) % 6

        val birthMonthPalace = Palace.byIndex(monthIdx)
        val birthDayPalace = Palace.byIndex(dayIdx)
        val birthHourPalace = Palace.byIndex(hourIdx)

        val lifePalace = if (mode == LifePalaceMode.MONTH_ONLY) birthMonthPalace else birthHourPalace
        val eastWest = calculateEastWestLifeGua(birthLunarYear, isMale)

        val activeYearEntry = buildYearEntry(lifePalace, birthLunarYear, targetLunarYear, isMale)

        // 12-year timeline (2 full 6-year XiaoLiuRen cycles starting from currentLunarYear)
        val timeline = (0 until 12).map { offset ->
            buildYearEntry(lifePalace, birthLunarYear, currentLunarYear + offset, isMale)
        }

        // 12-month curve for the inspected activeYear: start Month 1 from activeYear.palace, count forward!
        val monthlyCurve = (1..12).map { lunarM ->
            val pIdx = (activeYearEntry.palace.index + lunarM - 1) % 6
            val mp = Palace.byIndex(pIdx)
            val isNowMonth = (activeYearEntry.targetLunarYear == currentLunarYear && lunarM == currentLunarMonth)
            val (tag, advice) = monthlyAdvice(mp, activeYearEntry.palace)
            LiunianMonthEntry(
                lunarMonth = lunarM,
                monthName = LUNAR_MONTH_NAMES[lunarM - 1],
                palace = mp,
                isCurrentMonth = isNowMonth,
                moodTag = tag,
                briefAdvice = advice
            )
        }

        return XiaoLiuRenLiunianReport(
            mode = mode,
            birthLunarYear = birthLunarYear,
            birthLunarMonth = m,
            birthLunarDay = d,
            birthShichen = sc,
            isMale = isMale,
            birthMonthPalace = birthMonthPalace,
            birthDayPalace = birthDayPalace,
            birthHourPalace = birthHourPalace,
            lifePalace = lifePalace,
            lifePalaceTrait = lifePalaceTrait(lifePalace),
            eastWestGua = eastWest,
            activeYear = activeYearEntry,
            twelveYearTimeline = timeline,
            monthlyCurve = monthlyCurve
        )
    }

    private fun buildYearEntry(
        lifePalace: Palace,
        birthLunarYear: Int,
        targetLunarYear: Int,
        isMale: Boolean
    ): LiunianYearEntry {
        val virtualAge = (targetLunarYear - birthLunarYear + 1).coerceAtLeast(1)
        // 1岁(虚岁)起命宫，每增一岁顺行一宫（6年一轮）
        val yearPalaceIdx = (lifePalace.index + virtualAge - 1) % 6
        val yearPalace = Palace.byIndex(yearPalaceIdx)
        val yStem = ((targetLunarYear - 4) % 10 + 10) % 10
        val yBranch = ((targetLunarYear - 4) % 12 + 12) % 12
        val yearGz = "${LunarCalendar.STEMS[yStem]}${LunarCalendar.BRANCHES[yBranch]}"

        val nineStarRes = NineStarsFateEngine.calculate(birthLunarYear, isMale, targetLunarYear)
        val ns = nineStarRes.star
        val nineStarGood = if (ns.name == "太阳星") isMale else ns.level.contains("吉")
        val nineStarCaution = ns.level.contains("慎")

        val (synStars, synTag) = when {
            yearPalace.isAuspicious && nineStarGood -> 2 to "⭐⭐ 双吉大旺年"
            yearPalace.isAuspicious && !nineStarCaution -> 1 to "⭐ 偏吉顺进年"
            yearPalace.isAuspicious && nineStarCaution -> 0 to "⚖️ 六壬吉·九曜宜稳"
            !yearPalace.isAuspicious && nineStarGood -> 0 to "⚖️ 九曜助·六壬宜缓"
            !yearPalace.isAuspicious && nineStarCaution -> -1 to "🛡️ 双慎蓄力年"
            else -> 0 to "🌿 平稳沉淀年"
        }

        val elemRel = evaluateLiunianElementRelation(lifePalace.fiveElement, yearPalace.fiveElement)
        val (verdict, advice) = buildComboVerdictAndAdvice(lifePalace, yearPalace, elemRel)

        return LiunianYearEntry(
            targetLunarYear = targetLunarYear,
            yearGanZhi = yearGz,
            virtualAge = virtualAge,
            palace = yearPalace,
            nineStar = ns,
            synergyStars = synStars,
            synergyTag = synTag,
            elementRelation = elemRel,
            comboVerdict = verdict,
            focusAdvice = advice
        )
    }

    private fun lifePalaceTrait(p: Palace): String = when (p) {
        Palace.DA_AN -> "本命「大安（青龙木）」：天生底盘沉稳、重信守诺、喜静中生智，人生讲究细水长流、厚积薄发，越往后福泽越厚。"
        Palace.LIU_LIAN -> "本命「留连（玄武水）」：心思细腻、洞察力强、做事留有后手；人生忌急功近利，擅长打持久战与深耕专业领域。"
        Palace.SU_XI -> "本命「速喜（朱雀火）」：头脑灵光、反应迅捷、表达与感染力极佳，易抓时代风口与文书喜讯，人生讲究借势起飞。"
        Palace.CHI_KOU -> "本命「赤口（白虎金）」：个性果断干练、原则性强、执行力锋利；贵在收敛锋芒、化争竞为专业壁垒，越历练越成大器。"
        Palace.XIAO_JI -> "本命「小吉（六合木）」：人缘亲和、善促成合作、多遇贵人提携，一生常在交流与联动中迎来惊喜与转机。"
        Palace.KONG_WANG -> "本命「空亡（勾陈土）」：领悟力超群、不拘常规、有极佳的破局与创新视角；宜把灵感落到实处，戒半途而废。"
    }

    private fun evaluateLiunianElementRelation(lifeElem: String, yearElem: String): String {
        if (lifeElem == yearElem) return "比和（$lifeElem × $yearElem · 气场同频，顺水推舟）"
        val generates = mapOf("木" to "火", "火" to "土", "土" to "金", "金" to "水", "水" to "木")
        val controls = mapOf("木" to "土", "土" to "水", "水" to "火", "火" to "金", "金" to "木")
        return when {
            generates[yearElem] == lifeElem -> "流年生本命（${yearElem}生${lifeElem} · 天时滋养，贵人易助）"
            generates[lifeElem] == yearElem -> "本命生流年（${lifeElem}生${yearElem} · 才华输出，付出见成果）"
            controls[lifeElem] == yearElem -> "本命克流年（${lifeElem}克${yearElem} · 主动掌控，破局生财）"
            controls[yearElem] == lifeElem -> "流年克本命（${yearElem}克${lifeElem} · 外界考校，宜稳守借力）"
            else -> "$lifeElem × $yearElem"
        }
    }

    private fun buildComboVerdictAndAdvice(
        life: Palace,
        year: Palace,
        elemRel: String
    ): Pair<String, String> {
        val core = when (year) {
            Palace.DA_AN -> if (life == Palace.DA_AN) {
                "归命「双大安」：根基极其稳固，百事安泰、贵人暗助，是做长线置业、定局与夯实基本盘的上等好年。"
            } else {
                "流年行「大安」：今年气场从容安定，利稳健扩张、签约落定、家宅安康，不必焦虑求快，步步为营自有大成。"
            }
            Palace.LIU_LIAN -> if (life == Palace.LIU_LIAN) {
                "归命「双留连」：周期进入深度潜伏蓄力期，进度偏缓但最宜闭门修炼、攒钱储蓄、复盘打磨硬实力。"
            } else {
                "流年行「留连」：事务节奏容易拖沓拉扯，切忌盲目押注与急躁跳槽；把重点放在存量深耕、留足现金流与防小口舌。"
            }
            Palace.SU_XI -> if (life == Palace.SU_XI) {
                "归命「双速喜」：火运极旺、喜讯频传！极利晋升考证、品牌曝光、快速变现与拓展新局，抓住春夏与吉月乘势而上。"
            } else {
                "流年行「速喜」：全年亮点突出、易得文书喜讯与贵人点拨，非常利求职面试、发新项目与主动展示成果，唯防虎头蛇尾。"
            }
            Palace.CHI_KOU -> if (life == Palace.CHI_KOU) {
                "归命「双赤口」：锋芒碰撞之年，职场与合作易遇竞争与是非；最讲究「管住嘴、签白纸黑字、用专业实力说话」，反能绝地反击。"
            } else {
                "流年行「赤口」：外界易有口舌、竞争压力或突发变动；重要合同务必逐条审阅，少掺和八卦，把锐气用在攻克业务硬骨头上。"
            }
            Palace.XIAO_JI -> if (life == Palace.XIAO_JI) {
                "归命「双小吉」：六合人和大旺！人脉、合作、感情、贵人全线开花，极适合组队创业、谈大合作、相亲婚嫁与跨界联动。"
            } else {
                "流年行「小吉」：人缘与合作运显著走高，遇事多找靠谱伙伴商量更容易成；利商务对接、感情升温与稳健进财。"
            }
            Palace.KONG_WANG -> if (life == Palace.KONG_WANG) {
                "归命「双空亡」：旧周期清空重启之年！不适合强追虚幻高风险目标，极适合断舍离、转行重构、静心学习与养精蓄锐。"
            } else {
                "流年行「空亡」：原定计划易出现落空或改道，反而是「换视角、去冗余」的良机；忌大额借贷投机，稳守主业静待次年大安重启。"
            }
        }

        val action = when {
            year.isAuspicious && elemRel.contains("流年生本命") ->
                "行动建议：吉宫叠流年生身，全年顺风度拉满！核心目标放在流月逢「大安/速喜/小吉」的月份果断推进。"
            year.isAuspicious ->
                "行动建议：借流年「${year.displayName}」吉气主动出击，重点推进事业晋升、签约求财或人生大事，同步留意西南/正南吉方。"
            elemRel.contains("流年克本命") ->
                "行动建议：流年略带考校压力，核心策略是「降杠杆、留现金、重健康、留书面」，把今年当成升级内功的黄金蓄水期。"
            else ->
                "行动建议：今年宜守正稳进、不贪快钱，重大变动尽量安排在下方流月曲线里标注⭐的吉月出手，可最大程度趋吉避凶。"
        }
        return core to action
    }

    private fun monthlyAdvice(monthPalace: Palace, yearPalace: Palace): Pair<String, String> = when (monthPalace) {
        Palace.DA_AN -> (if (yearPalace.isAuspicious) "黄金稳进" else "顺遂安稳") to "气场安稳得助，利签约落地、定长远计划、居家安顿与稳步推进核心项目。"
        Palace.LIU_LIAN -> "蓄力缓行" to "沟通与回款易偏慢，宜收尾整理、复盘打磨方案，忌急躁硬催与冲动换赛道。"
        Palace.SU_XI -> (if (yearPalace.isAuspicious) "黄金冲刺" else "喜讯亮点") to "效率与喜讯双旺！极利面试汇报、发新品、谈合作、争取突破与展示成果。"
        Palace.CHI_KOU -> "谨言避坑" to "易生分歧或竞争摩擦，重要约定务必书面确认，控制情绪、注意作息防上火。"
        Palace.XIAO_JI -> (if (yearPalace.isAuspicious) "人和大吉" else "贵人和合") to "人缘与合作运极佳，适合拜访贵人、拓展渠道、团队协作、社交约会与聚财。"
        Palace.KONG_WANG -> "断舍休整" to "计划易生变数，不宜大额冒险或盲目借贷；适合休整充电、清理冗余与优化流程。"
    }
}
