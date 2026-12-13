package com.xiaoliuren.app.core

import com.xiaoliuren.app.ai.SafeExpressionEvaluator
import com.xiaoliuren.app.ai.ToolRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class XiaoLiuRenCalculatorTest {

    @Test
    fun lunarCalendarMatchesKnownSpringFestivals() {
        val cny2024 = LunarCalendar.toLunar(LocalDate.of(2024, 2, 10))
        assertEquals(2024, cny2024.year)
        assertEquals(1, cny2024.month)
        assertEquals(1, cny2024.day)
        assertEquals("甲辰", cny2024.ganZhiYear)
        assertEquals("龙", cny2024.zodiac)

        val cny2025 = LunarCalendar.toLunar(LocalDate.of(2025, 1, 29))
        assertEquals(2025, cny2025.year)
        assertEquals(1, cny2025.month)
        assertEquals(1, cny2025.day)
        assertEquals("乙巳", cny2025.ganZhiYear)

        val cny2026 = LunarCalendar.toLunar(LocalDate.of(2026, 2, 17))
        assertEquals(2026, cny2026.year)
        assertEquals(1, cny2026.month)
        assertEquals(1, cny2026.day)
        assertEquals("丙午", cny2026.ganZhiYear)
        assertEquals("马", cny2026.zodiac)
    }

    @Test
    fun shichenBoundariesAreExact() {
        assertEquals(1, LunarCalendar.getShichen(23).number)
        assertEquals("子时", LunarCalendar.getShichen(0).name)
        assertEquals(2, LunarCalendar.getShichen(1).number)
        assertEquals(7, LunarCalendar.getShichen(12).number)
        assertEquals("午时", LunarCalendar.getShichen(12).name)
        assertEquals(12, LunarCalendar.getShichen(22).number)
        assertEquals("亥时", LunarCalendar.getShichen(22).name)
    }

    @Test
    fun xiaoLiuRenDeterministicFormulaAndResponseDates() {
        val baseDt = LocalDateTime.of(2026, 2, 17, 0, 30) // 丙午年正月初一 子时
        val r1 = XiaoLiuRenCalculator.calculate(baseDt)
        assertEquals(Palace.DA_AN, r1.monthPalace)
        assertEquals(Palace.DA_AN, r1.dayPalace)
        assertEquals(Palace.DA_AN, r1.hourPalace)
        // 大安 response days: 1, 5, 7
        assertEquals(listOf(1, 5, 7), r1.responseDates.map { it.offsetDays })
        assertEquals(LocalDate.of(2026, 2, 18), r1.responseDates[0].solarDate)
        assertEquals(LocalDate.of(2026, 2, 22), r1.responseDates[1].solarDate)
        assertEquals(LocalDate.of(2026, 2, 24), r1.responseDates[2].solarDate)

        // Custom lunar: 3月5日 午时(7) -> month=速喜(2), day=(2+5-1)%6=0(大安), hour=(0+7-1)%6=0(大安)
        val snap = LunarCalendar.snapshot(LocalDateTime.of(2026, 12, 13, 12, 0))
        val r2 = XiaoLiuRenCalculator.calculateFromLunar(snap, 3, 5, 7)
        assertEquals(Palace.SU_XI, r2.monthPalace)
        assertEquals(Palace.DA_AN, r2.dayPalace)
        assertEquals(Palace.DA_AN, r2.hourPalace)

        // Custom lunar: 4月1日 亥时(12) -> month=赤口(3), day=赤口(3), hour=(3+12-1)%6=2(速喜)
        val r3 = XiaoLiuRenCalculator.calculateFromLunar(snap, 4, 1, 12)
        assertEquals(Palace.CHI_KOU, r3.monthPalace)
        assertEquals(Palace.CHI_KOU, r3.dayPalace)
        assertEquals(Palace.SU_XI, r3.hourPalace)
        assertEquals(listOf(4, 7, 10), r3.responseDates.map { it.offsetDays })
        assertTrue(r3.directionHint.contains("西方防是非"))
    }

    @Test
    fun toolRegistryAndSafeEvaluatorWork() {
        val fixedNow = LocalDateTime.of(2026, 12, 13, 22, 18)
        val calOut = ToolRegistry.execute(ToolRegistry.TOOL_GET_CALENDAR, "{}") { fixedNow }
        assertTrue(calOut.jsonResult.contains("2026年12月13日"))
        assertTrue(calOut.jsonResult.contains("亥时"))

        val divOut = ToolRegistry.execute(ToolRegistry.TOOL_CALC_XIAOLIUREN, "{}") { fixedNow }
        assertNotNull(divOut.xiaoLiuRenResult)
        assertTrue(divOut.jsonResult.contains("gua_lu"))
        assertTrue(divOut.jsonResult.contains("hourly_schedule"))
        assertTrue(divOut.jsonResult.contains("yu_xia_ji"))
        assertTrue(divOut.jsonResult.contains("response_dates"))

        val omenOut = ToolRegistry.execute(
            ToolRegistry.TOOL_LOOKUP_OMEN,
            """{"category":"眼跳","shichen_number":1}"""
        ) { fixedNow }
        assertTrue(omenOut.jsonResult.contains("左有贵人"))

        assertEquals(2.0, SafeExpressionEvaluator.evaluate("(3 + 12 - 1) % 6"), 1e-6)
        assertEquals(14.0, SafeExpressionEvaluator.evaluate("2 + 3 * 4"), 1e-6)
    }

    @Test
    fun lateZiHourAdvancesDateUnderTraditionalRule() {
        val lateZi = LocalDateTime.of(2026, 12, 13, 23, 14) // 2026-12-13=农历十一月初五，晚子时

        val trad = XiaoLiuRenCalculator.calculate(lateZi, LateZiRule.TRADITIONAL_23)
        assertTrue(trad.snapshot.isLateZiHour)
        assertEquals(LocalDate.of(2026, 12, 13), trad.snapshot.civilDate)
        assertEquals(LocalDate.of(2026, 12, 14), trad.snapshot.effectiveDate)
        assertEquals(5, trad.snapshot.civilLunarDate.day)
        assertEquals(6, trad.snapshot.lunarDate.day) // 传统交子换日入初六
        assertEquals(1, trad.snapshot.shichen.number)
        assertNotNull(trad.snapshot.lateZiNotice)

        val modern = XiaoLiuRenCalculator.calculate(lateZi, LateZiRule.MODERN_00)
        assertEquals(LocalDate.of(2026, 12, 13), modern.snapshot.effectiveDate)
        assertEquals(5, modern.snapshot.lunarDate.day)
    }

    @Test
    fun twelveShichenScheduleAndYuXiaJiEngineAreExact() {
        assertEquals("甲子", LunarCalendar.dayGanZhi(LocalDate.of(2024, 1, 1)).text)
        assertEquals("甲戌", LunarCalendar.dayGanZhi(LocalDate.of(1900, 1, 1)).text)

        val res = XiaoLiuRenCalculator.calculate(LocalDateTime.of(2026, 12, 13, 8, 30))
        assertEquals(12, res.hourlySchedule.size)
        assertEquals(1, res.hourlySchedule.count { it.isCurrent })
        assertEquals("辰", res.hourlySchedule.first { it.isCurrent }.shichen.branch)

        // Verify YuXiaJi 6 auspicious & 6 inauspicious HuangDao hours every day
        assertEquals(6, res.yuXiaJi.huangDaoHours.count { it.isAuspicious })

        // Verify 28 Mansions cover all 28 unique mansions over 28 consecutive days
        val seen = (0L until 28L).map { offset ->
            val d = LocalDate.of(2026, 1, 1).plusDays(offset)
            val gz = LunarCalendar.dayGanZhi(d)
            YuXiaJiEngine.mansion(gz.branchIndex, d.dayOfWeek).name
        }.toSet()
        assertEquals(28, seen.size)

        // Verify God directions on 甲日 (stemIndex=0)
        val dirs = YuXiaJiEngine.godDirections(0)
        assertEquals("东北方", dirs.wealthGod)
        assertEquals("东北方(艮)", dirs.joyGod)
        assertEquals("东南方", dirs.fortuneGod)
        assertEquals("东南方", dirs.avoidGhost)

        // Verify YueJi taboo on 农历初五 (2026-12-13 daytime)
        assertTrue(res.yuXiaJi.tabooWarnings.any { it.contains("月忌日") })

        // Verify Vol.4 Omen lookup (all 12 categories have 12 shichen entries with plain notes)
        assertEquals("左有贵人，右有酒食", YuXiaJiEngine.lookupOmen(OmenCategory.EYE_TWITCH, 1))
        assertEquals(12, OmenCategory.entries.size)
        OmenCategory.entries.forEach { cat ->
            val all = YuXiaJiEngine.allOmensForCategory(cat)
            assertEquals(12, all.size)
            assertTrue(all.all { it.second.plainNote.isNotBlank() })
        }
    }

    @Test
    fun yuXiaJiToolboxAndAiKnowledgeToolsWork() {
        val fixedNow = LocalDateTime.of(2026, 12, 14, 10, 0)

        // 1. Nine Stars verified against Vol.1 p.51 (1998 male in 2026 -> age 29 -> 29%9=2 -> 土星)
        val nsMale = NineStarsFateEngine.calculate(1998, true, 2026)
        assertEquals(29, nsMale.virtualAge)
        assertEquals("土星", nsMale.star.name)
        val nsFemale = NineStarsFateEngine.calculate(1998, false, 2026)
        assertEquals("火星", nsFemale.star.name)

        // 2. Auspicious Day Finder
        val days = AuspiciousDayFinder.findBestDays(AuspiciousGoal.MOVE_HOUSE, fixedNow.toLocalDate(), 30)
        assertTrue(days.isNotEmpty())

        // 3. ZhouGong Dream Catalog search
        val snakeDreams = ZhouGongDreamCatalog.search("蛇")
        assertTrue(snakeDreams.isNotEmpty())

        // 4. Zodiac Match (龙4 × 鸡9 -> 六合)
        val match = ZodiacMatchEngine.evaluate(4, 9)
        assertTrue(match.relationTag.contains("六合"))
        assertEquals("正月、七月", match.brideBestMonths)

        // 5. FengShui BaZhai & ZiBai (2026 -> 一白贪狼)
        assertEquals(8, FengShuiEngine.baZhaiSectors(1).size)
        assertEquals(1, FengShuiEngine.yearZiBai(2026).number)

        // 6. Solar Term (2026-12-14 -> 大雪)
        assertEquals("大雪", SolarTermEngine.currentTerm(fixedNow.toLocalDate()).name)

        // 7. Talismans & Dimu Jing
        assertTrue(TalismanCatalog.ITEMS.size >= 8)
        assertEquals("丙午年", DimuJingCatalog.forYear(2026).ganZhi)

        // 8. AI ToolRegistry integration
        val t1 = ToolRegistry.execute(ToolRegistry.TOOL_FIND_AUSPICIOUS_DAYS, """{"goal":"搬家","avoid_zodiac":"龙"}""") { fixedNow }
        assertTrue(t1.jsonResult.contains("best_dates"))
        val t2 = ToolRegistry.execute(ToolRegistry.TOOL_QUERY_YUXIAJI, """{"topic":"dream","keyword":"蛇"}""") { fixedNow }
        assertTrue(t2.jsonResult.contains("龙蛇入门"))
        val t3 = ToolRegistry.execute(ToolRegistry.TOOL_QUERY_YUXIAJI, """{"topic":"nine_stars","birth_year":1998,"gender":"男"}""") { fixedNow }
        assertTrue(t3.jsonResult.contains("土星"))

        // 9. LuoShu 3x3 grid, annual spirits, 9-year timeline, 18 goals, crow matrix
        assertEquals(9, FengShuiEngine.luoShuFlyingGrid(1).size)
        assertEquals("丙午年", FengShuiEngine.annualSpirits(2026).yearGanZhi)
        assertEquals(9, NineStarsFateEngine.nineYearTimeline(1998, true, 2026).size)
        assertEquals(18, AuspiciousGoal.entries.size)
        assertTrue(CrowOmenMatrix.lookup("正南", 0).contains("大吉"))
    }

    @Test
    fun bundledFullBookAssetsAndRagToolsAreComplete() {
        val assetsRoot = java.io.File("C:\\Users\\z50012790\\Desktop\\小生\\XiaoLiuRenApp\\app\\src\\main\\assets")
        YuXiaJiAssetRepository.initFromDirectory(java.io.File(assetsRoot, "data"))

        // Verify full 4-volume book corpus
        assertTrue(YuXiaJiAssetRepository.allChapters().size >= 100)
        // Verify full 27-section ZhouGong dream catalog
        assertTrue(YuXiaJiAssetRepository.allFullDreams().size >= 900)
        assertEquals(28, YuXiaJiAssetRepository.fullDreamSections().size) // 全部 + 27 sections
        // Verify full 60-year Dimu Jing
        assertEquals(60, YuXiaJiAssetRepository.allDimu60().size)
        assertEquals("丙午年", YuXiaJiAssetRepository.dimuForSolarYear(2026)?.ganZhi)
        // Verify all 55 authentic talismans & every linked image file actually exists
        val talis = YuXiaJiAssetRepository.allTalismans()
        assertEquals(55, talis.size)
        talis.forEach { t ->
            assertTrue("Missing talisman image: ${t.imageAsset}", java.io.File(assetsRoot, t.imageAsset).exists())
            assertTrue("Missing original page: ${t.pageAsset}", java.io.File(assetsRoot, t.pageAsset).exists())
        }
        // Verify all 10 classic diagrams exist
        YuXiaJiAssetRepository.CLASSIC_DIAGRAMS.forEach { dg ->
            assertTrue("Missing diagram: ${dg.pageAsset}", java.io.File(assetsRoot, dg.pageAsset).exists())
        }

        // Verify AI full-book search & chapter read tools
        val searchOut = ToolRegistry.execute(ToolRegistry.TOOL_SEARCH_FULL_BOOK, """{"query":"观音 圣诞"}""")
        assertTrue(searchOut.jsonResult.contains("chapter_id"))
        val firstId = YuXiaJiAssetRepository.searchFullBook("鹤神").first().chapter.id
        val readOut = ToolRegistry.execute(ToolRegistry.TOOL_READ_CHAPTER, """{"chapter_id":"$firstId"}""")
        assertTrue(readOut.jsonResult.contains("content"))
    }
}
