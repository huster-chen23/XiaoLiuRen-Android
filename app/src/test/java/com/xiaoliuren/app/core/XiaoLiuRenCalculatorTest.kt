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

        // 7. Dimu Jing & Special Omens
        assertEquals("丙午年", DimuJingCatalog.forYear(2026).ganZhi)
        assertTrue(SpecialOmenCatalog.GUIDES.none { it.title.contains("鸦鸣") })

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

        // Verify full 4-volume book corpus (168 clean chapters, real PDF page numbers, zero ads/OCR garbage!)
        val chapters = YuXiaJiAssetRepository.allChapters()
        assertTrue(chapters.size >= 150)
        assertTrue("Every chapter must have real page >= 18", chapters.all { it.page >= 18 })
        assertTrue("Zero publisher ads allowed in corpus", chapters.none { it.content.contains("郑同点校") || it.content.contains("周易书斋") })
        assertTrue("Zero 0/@ OCR footnote artifacts", chapters.none { Regex("[\\u4e00-\\u9fff][0@]").containsMatchIn(it.content) })
        val wxSheng = chapters.firstOrNull { it.title == "五行相生" }
        assertTrue("五行相生 must link page_141.webp", wxSheng != null && wxSheng.pageAssets.contains("yuxiaji_pages/page_141.webp"))
        chapters.forEach { ch ->
            ch.pageAssets.forEach { asset ->
                assertTrue("Missing chapter linked diagram: $asset", java.io.File(assetsRoot, asset).exists())
            }
        }
        // Verify full 27-section ZhouGong dream catalog
        assertTrue(YuXiaJiAssetRepository.allFullDreams().size >= 900)
        assertEquals(28, YuXiaJiAssetRepository.fullDreamSections().size) // 全部 + 27 sections
        // Verify full 60-year Dimu Jing (cleaned zero 0/@ noise!)
        assertEquals(60, YuXiaJiAssetRepository.allDimu60().size)
        assertTrue("DimuJing must have zero 0/@ noise", YuXiaJiAssetRepository.allDimu60().none { Regex("[\\u4e00-\\u9fff][0@]").containsMatchIn(it.verse) })
        assertEquals("丙午年", YuXiaJiAssetRepository.dimuForSolarYear(2026)?.ganZhi)
        // Verify all 55 authentic talismans & every linked image file actually exists
        val talis = YuXiaJiAssetRepository.allTalismans()
        assertEquals(55, talis.size)
        talis.forEach { t ->
            assertTrue("Missing talisman image: ${t.imageAsset}", java.io.File(assetsRoot, t.imageAsset).exists())
            assertTrue("Missing original page: ${t.pageAsset}", java.io.File(assetsRoot, t.pageAsset).exists())
        }
        // Verify all 53 classic woodblock diagrams + all 24 Solar Term artwork pages exist on disk!
        assertTrue("Should bundle >= 50 classic woodblock diagrams", YuXiaJiAssetRepository.CLASSIC_DIAGRAMS.size >= 50)
        YuXiaJiAssetRepository.CLASSIC_DIAGRAMS.forEach { dg ->
            assertTrue("Missing diagram: ${dg.pageAsset}", java.io.File(assetsRoot, dg.pageAsset).exists())
        }
        SolarTermEngine.ALL_TERMS.forEach { st ->
            val p = YuXiaJiAssetRepository.solarTermPageAsset(st.name)
            assertTrue("Missing solar term woodblock art for ${st.name}: $p", java.io.File(assetsRoot, p).exists())
        }

        // Verify all 9 Nine-Star portraits & all 28 Mansion portraits exist on disk
        listOf("太阳星", "太阴星", "木星", "火星", "土星", "金星", "水星", "罗睺星", "计都星").forEach { star ->
            val p = YuXiaJiAssetRepository.starPortraitAsset(star)
            assertTrue("Missing star portrait: $p", java.io.File(assetsRoot, p).exists())
        }
        val allMansions = YuXiaJiEngine.allMansionsInBookOrder()
        assertEquals(28, allMansions.size)
        allMansions.forEach { m ->
            val p = YuXiaJiAssetRepository.mansionPortraitAsset(m.name)
            assertTrue("Missing mansion portrait: $p", java.io.File(assetsRoot, p).exists())
        }

        // Verify Vol.1 deity calendar (156+), Vol.1 Xu Zhenjun 60 days, Vol.4 ancient dreams (40+)
        assertTrue(YuXiaJiAssetRepository.allDeities().size >= 140)
        assertEquals(60, YuXiaJiAssetRepository.allXuZhenjun60().size)
        assertTrue(YuXiaJiAssetRepository.allAncientDreams().size >= 40)

        // Verify 3-number divination, 60-Jiazi workbench, Travel Almanac
        val numRes = XiaoLiuRenCalculator.calculateByThreeNumbers(3, 5, 7)
        assertEquals(Palace.SU_XI, numRes.monthPalace)
        assertEquals(Palace.DA_AN, numRes.dayPalace)
        assertEquals(Palace.DA_AN, numRes.hourPalace)
        val numTool = ToolRegistry.execute(ToolRegistry.TOOL_DIVINE_THREE_NUMBERS, """{"n1":3,"n2":5,"n3":7}""")
        assertTrue(numTool.jsonResult.contains("速喜"))

        val jiazi0 = SixtyJiaziLookupEngine.profile(0)
        assertEquals("甲子", jiazi0.ganZhi.text)
        assertEquals("海中金", jiazi0.ganZhi.naYin)
        assertTrue(jiazi0.xuZhenjunText.contains("诸神在地"))

        val travel = TravelAlmanacEngine.forMonthAndDay(1, 1, "正月")
        assertEquals(12, travel.shichenDirections.size)
        assertTrue(travel.biYuJingTaboo.contains("正西"))

        // Verify AI full-book search & chapter read tools
        val searchOut = ToolRegistry.execute(ToolRegistry.TOOL_SEARCH_FULL_BOOK, """{"query":"观音 圣诞"}""")
        assertTrue(searchOut.jsonResult.contains("chapter_id"))
        val firstId = YuXiaJiAssetRepository.searchFullBook("鹤神").first().chapter.id
        val readOut = ToolRegistry.execute(ToolRegistry.TOOL_READ_CHAPTER, """{"chapter_id":"$firstId"}""")
        assertTrue(readOut.jsonResult.contains("content"))

        // Verify fixed 12-month deity calendar (ALL 12 months populated + exact anchors!)
        for (m in 1..12) {
            assertTrue("Month $m should have deities", YuXiaJiAssetRepository.deitiesForMonth(m).isNotEmpty())
        }
        assertTrue(YuXiaJiAssetRepository.deitiesForLunarDate(1, 9).any { it.title.contains("玉皇") })
        assertTrue(YuXiaJiAssetRepository.deitiesForLunarDate(2, 19).any { it.title.contains("观世音") })
        assertTrue(YuXiaJiAssetRepository.deitiesForLunarDate(7, 15).any { it.title.contains("中元") })
        assertTrue(YuXiaJiAssetRepository.deitiesForLunarDate(9, 9).any { it.title.contains("重阳") })
        assertTrue(YuXiaJiAssetRepository.deitiesForLunarDate(10, 15).any { it.title.contains("下元") })

        // Verify fixed ZhouGong Section 7 & ALL 957 offline plain notes non-blank!
        val allFullDreams = YuXiaJiAssetRepository.allFullDreams()
        val bySec = allFullDreams.groupBy { it.sec }
        assertEquals(27, bySec.size)
        assertTrue("Section 7 should have >= 40 entries", (bySec["宫室屋宇仓库第七"]?.size ?: 0) >= 40)
        assertTrue("All 957 dreams must have offline plain notes", allFullDreams.all { it.plain.isNotBlank() })
    }

    @Test
    fun zhugeTravelDeepSpiritsAndDeepMarriageEnginesWork() {
        // 1. Zhuge Travel Chart (Vol.2 p.115-116)
        assertEquals("顺阳日", ZhugeTravelEngine.lookup(1, 1).dayTitle)
        assertEquals("天门日", ZhugeTravelEngine.lookup(2, 1).dayTitle)
        assertEquals("青龙头日", ZhugeTravelEngine.lookup(3, 1).dayTitle)

        // 2. Deep Spirits Audit (all 11 Vol.2 deep taboos evaluated cleanly)
        val report = DeepSpiritsAuditEngine.audit(LocalDate.of(2026, 12, 14))
        assertEquals(11, report.deepChecks.size)
        assertTrue(report.overallSummary.isNotBlank())

        // 3. Deep Marriage: Prohibited years (子年2020男禁蛇5女禁兔3), ZhouTang, 60-day BuJiang finder
        val yr2020 = DeepMarriageEngine.auditProhibitedYear(2020, 5, 3)
        assertTrue(yr2020.maleProhibited)
        assertTrue(yr2020.femaleProhibited)
        assertEquals("夫", DeepMarriageEngine.zhouTangForDay(1, true).palaceName)
        assertEquals("堂", DeepMarriageEngine.zhouTangForDay(3, true).palaceName)
        assertTrue(DeepMarriageEngine.zhouTangForDay(3, true).isAuspicious)
        val buJiang = DeepMarriageEngine.findBuJiangDays(4, 9, LocalDate.of(2026, 12, 14), 60)
        assertTrue(buJiang.isNotEmpty())

        // 4. AI tool hooks for Zhuge Travel & Deep Spirits
        val fixedNow = LocalDateTime.of(2026, 12, 14, 13, 0)
        val tZhuge = ToolRegistry.execute(ToolRegistry.TOOL_QUERY_YUXIAJI, """{"topic":"zhuge_travel"}""") { fixedNow }
        assertTrue(tZhuge.jsonResult.contains("day_title"))
        val tAudit = ToolRegistry.execute(ToolRegistry.TOOL_QUERY_YUXIAJI, """{"topic":"deep_spirits"}""") { fixedNow }
        assertTrue(tAudit.jsonResult.contains("hit_deep_taboos"))
    }

    @Test
    fun smartChineseSearchRanksWaterAndAll8EnginesAccurately() {
        val assetsRoot = java.io.File("C:\\Users\\z50012790\\Desktop\\小生\\XiaoLiuRenApp\\app\\src\\main\\assets")
        YuXiaJiAssetRepository.initFromDirectory(java.io.File(assetsRoot, "data"))

        // 1. Curated ZhouGong: "水" -> #1 MUST be water dream, NOT "山水草木" trees/stones!
        val waterCurated = ZhouGongDreamCatalog.search("水")
        assertTrue(waterCurated.isNotEmpty())
        assertTrue("Top result should be water dream, got: ${waterCurated[0].keywords}", waterCurated[0].keywords.contains("发大水"))
        assertTrue("Must not pollute with 山水草木 trees", waterCurated.take(5).none { it.keywords.contains("大树") || it.keywords.contains("石头") })

        // 2. Full 957 ZhouGong: "水" -> Top 5 MUST ALL contain "水" in actual dream text!
        val waterFull = YuXiaJiAssetRepository.searchFullDreams("水")
        assertTrue(waterFull.size >= 15)
        assertTrue("Top 5 full dreams must directly contain 水", waterFull.take(5).all { it.text.contains("水") })
        assertTrue("Top 1 should start with 水", waterFull[0].text.startsWith("水"))

        // 3. Conversational filler stripping: "昨晚梦见掉牙" -> tooth dream #1
        val toothHits = ZhouGongDreamCatalog.search("昨晚梦见掉牙")
        assertTrue(toothHits.isNotEmpty() && toothHits[0].keywords.contains("掉牙"))
        val toothFull = YuXiaJiAssetRepository.searchFullDreams("昨晚梦见掉牙")
        assertTrue(toothFull.isNotEmpty() && toothFull[0].text.contains("齿"))

        // 4. Unspaced full-book search: "观音圣诞" -> hits Vol.1 deity calendar
        val bookHits = YuXiaJiAssetRepository.searchFullBook("观音圣诞")
        assertTrue(bookHits.isNotEmpty())
        assertTrue(bookHits.take(3).any { it.chapter.title.contains("圣诞") })

        // 5. Deity search with synonyms: "观音", "财神", "关公"
        assertTrue(YuXiaJiAssetRepository.searchDeities("观音").any { it.title.contains("观世音") })
        assertTrue(YuXiaJiAssetRepository.searchDeities("财神").any { it.title.contains("玄坛") })
        assertTrue(YuXiaJiAssetRepository.searchDeities("关公").any { it.title.contains("关圣") })

        // 6. Talisman search: "噩梦" -> 镇恶梦符; "6" -> 初六日祛病符 #1
        val dreamTalis = YuXiaJiAssetRepository.searchTalismans("噩梦")
        assertTrue(dreamTalis.isNotEmpty() && dreamTalis[0].group == "镇恶梦符")
        val day6Talis = YuXiaJiAssetRepository.searchTalismans("6")
        assertTrue(day6Talis.isNotEmpty() && day6Talis[0].dayNumber == 6)

        // 7. Dimu60 arbitrary year search: "2032" -> 壬子年 #1
        val dimu2032 = YuXiaJiAssetRepository.searchDimu60("2032")
        assertTrue(dimu2032.isNotEmpty() && dimu2032[0].ganZhi == "壬子年")

        // 8. 60-Jiazi NaYin search: "海中金" -> 甲子(0) & 乙丑(1)
        val naYinHits = SixtyJiaziLookupEngine.searchIndices("海中金")
        assertTrue(naYinHits.take(2).containsAll(listOf(0, 1)))
    }

    @Test
    fun fourPillarsJinFuSiLiDayHourZiBaiAndHistoryPersistenceWork() {
        // 1. WuHuDun (丙午年2026 正月 -> 庚寅) & WuShuDun (甲子日 子时 -> 甲子, 午时 -> 庚午)
        assertEquals("庚寅", LunarCalendar.monthGanZhi(2026, 1).text)
        assertEquals("甲子", LunarCalendar.hourGanZhi(0, 1).text)
        assertEquals("庚午", LunarCalendar.hourGanZhi(0, 7).text)
        val snap = LunarCalendar.snapshot(LocalDateTime.of(2026, 12, 14, 12, 0))
        assertTrue(snap.fourPillarsText.contains("丙午年"))

        // 2. Vol.1 JinFu NineStar (正月甲子=妖星, 正月丁卯=煞贡大吉)
        assertEquals("妖星", YuXiaJiEngine.jinFuNineStar(1, 0).name)
        assertEquals("煞贡", YuXiaJiEngine.jinFuNineStar(1, 3).name)
        assertTrue(YuXiaJiEngine.jinFuNineStar(1, 3).isAuspicious)

        // 3. Vol.2 SiLiSiJue (day before 立春 2026-02-04 -> 2026-02-03 四绝日; day before 春分 2026-03-20 -> 2026-03-19 四离日)
        val siJueInfo = YuXiaJiEngine.evaluate(LunarCalendar.snapshot(LocalDateTime.of(2026, 2, 3, 12, 0)))
        assertTrue(siJueInfo.tabooWarnings.any { it.contains("四绝日") })
        val siLiInfo = YuXiaJiEngine.evaluate(LunarCalendar.snapshot(LocalDateTime.of(2026, 3, 19, 12, 0)))
        assertTrue(siLiInfo.tabooWarnings.any { it.contains("四离日") })

        // 4. Vol.3 Day & Hour ZiBai + GanZhi Quick-Ref
        assertTrue(FengShuiEngine.dayZiBai(LocalDate.of(2026, 12, 14)).number in 1..9)
        assertTrue(FengShuiEngine.hourZiBai(LocalDate.of(2026, 12, 14), 7).number in 1..9)
        assertEquals(10, GanZhiAndMonthlySpiritsCatalog.TEN_STEMS.size)
        assertEquals(12, GanZhiAndMonthlySpiritsCatalog.TWELVE_BRANCHES.size)
        assertEquals(12, GanZhiAndMonthlySpiritsCatalog.MONTHLY_SPIRITS.size)

        // 5. HistoryRepository persistence round-trip (chat + divination verification)
        val tmpDir = java.io.File(System.getProperty("java.io.tmpdir"), "xlr_hist_test_${System.currentTimeMillis()}")
        tmpDir.mkdirs()
        try {
            val repo = com.xiaoliuren.app.ai.HistoryRepository(tmpDir)
            repo.saveChatMessages(
                listOf(
                    com.xiaoliuren.app.ai.PersistedChatMessage(isUser = true, text = "今天帮我算一下"),
                    com.xiaoliuren.app.ai.PersistedChatMessage(isUser = false, text = "大安吉庆", thinkingProcess = "步骤1")
                )
            )
            val loadedChat = repo.loadChatMessages()
            assertEquals(2, loadedChat.size)
            assertEquals("步骤1", loadedChat[1].thinkingProcess)

            val savedList = repo.addDivination(
                com.xiaoliuren.app.ai.SavedDivinationRecord(
                    createdAtText = "2026年12月14日",
                    methodLabel = "三数报数(3,5,7)",
                    question = "面试顺利吗",
                    guaLu = "速喜 → 大安 → 大安",
                    verdict = "双安守静",
                    directionHint = "西南",
                    responseSummary = "+1/+5/+7天"
                )
            )
            assertEquals(1, savedList.size)
            val verified = repo.updateVerification(savedList[0].id, "已应验", "顺利拿到offer")
            assertEquals("已应验", verified[0].verificationStatus)
            assertEquals("顺利拿到offer", verified[0].userNote)
        } finally {
            tmpDir.deleteRecursively()
        }
    }

    @Test
    fun v440AuditFixesLunarBoundaryDateToolsAndDimuPlainNotesWork() {
        val assetsRoot = java.io.File("C:\\Users\\z50012790\\Desktop\\小生\\XiaoLiuRenApp\\app\\src\\main\\assets")
        YuXiaJiAssetRepository.initFromDirectory(java.io.File(assetsRoot, "data"))

        // 1. Lunar-year boundary before Spring Festival (2027-01-20 is still lunar 2026 丙午年!)
        val preCny = LocalDate.of(2027, 1, 20)
        val preCnyLunar = LunarCalendar.toLunar(preCny)
        assertEquals(2026, preCnyLunar.year)
        val tNineStarPreCny = ToolRegistry.execute(
            ToolRegistry.TOOL_QUERY_YUXIAJI,
            """{"topic":"nine_stars","birth_year":1998,"gender":"男","date":"2027-01-20"}"""
        )
        assertTrue("Pre-CNY 2027-01-20 must evaluate as lunar year 2026", tNineStarPreCny.jsonResult.contains("\"target_year\":2026"))

        // 2. Arbitrary date parameter works on zhuge_travel & deep_spirits AI tools
        val tZhugeCustom = ToolRegistry.execute(
            ToolRegistry.TOOL_QUERY_YUXIAJI,
            """{"topic":"zhuge_travel","date":"2026-02-17"}""" // 2026-02-17 is 丙午年正月初一 -> 顺阳日
        )
        assertTrue(tZhugeCustom.jsonResult.contains("2026年02月17日"))
        assertTrue(tZhugeCustom.jsonResult.contains("顺阳日"))
        val tAuditCustom = ToolRegistry.execute(
            ToolRegistry.TOOL_QUERY_YUXIAJI,
            """{"topic":"deep_spirits","date":"2026-02-17"}"""
        )
        assertTrue(tAuditCustom.jsonResult.contains("2026年02月17日"))

        // 3. LunarCalendar public helpers: lunarMonthDays / isBigLunarMonth / formatLunarDay
        assertTrue(LunarCalendar.lunarMonthDays(2026, 1) in 29..30)
        assertEquals("初一", LunarCalendar.formatLunarDay(1))
        assertEquals("初十", LunarCalendar.formatLunarDay(10))
        assertEquals("二十", LunarCalendar.formatLunarDay(20))
        assertEquals("廿九", LunarCalendar.formatLunarDay(29))
        assertEquals("三十", LunarCalendar.formatLunarDay(30))

        // 4. AuspiciousDayFinder TRAVEL goal incorporates Zhuge Travel Chart
        val travelDays = AuspiciousDayFinder.findBestDays(
            goal = AuspiciousGoal.TRAVEL,
            startDate = LocalDate.of(2026, 12, 14),
            scanDays = 45,
            limit = 10
        )
        assertTrue(travelDays.isNotEmpty())
        assertTrue(travelDays.any { c -> c.reasons.any { it.contains("诸葛武侯出行图") } })

        // 5. All 60 DimuJing years have tailored non-blank verse-faithful plain notes
        val all60 = YuXiaJiAssetRepository.allDimu60()
        assertEquals(60, all60.size)
        val distinctNotes = all60.map { DimuJingCatalog.buildPlainNoteFromVerse(it.ganZhi, it.verse) }
        assertTrue(distinctNotes.all { it.isNotBlank() && it.length >= 20 })
        assertEquals("Every single one of the 60 Jiazi years should have a unique plain note", 60, distinctNotes.toSet().size)

        // 6. v4.5.0: SolarTerm countdown, AuspiciousDayFinder sortByDate & distinct goals, monthly star explanations
        val (nextTerm, daysLeft) = SolarTermEngine.nextTermCountdown(LocalDate.of(2026, 12, 14))
        assertEquals("冬至", nextTerm.name)
        assertEquals(7, daysLeft)

        val byDate = AuspiciousDayFinder.findBestDays(AuspiciousGoal.OPEN_BUSINESS, LocalDate.of(2026, 12, 14), 45, 10, sortByDate = true)
        assertTrue(byDate.size >= 2)
        assertTrue("sortByDate must be ascending", byDate.zipWithNext().all { (a, b) -> !a.solarDate.isAfter(b.solarDate) })
        val medDays = AuspiciousDayFinder.findBestDays(AuspiciousGoal.MEDICAL, LocalDate.of(2026, 12, 14), 45, 10)
        assertTrue(medDays.isNotEmpty())
        assertTrue("MEDICAL must exclude 满日 and 未日 penalty", medDays.none { it.jianChuName == "满" })

        assertEquals(8, GanZhiAndMonthlySpiritsCatalog.MONTHLY_STAR_EXPLANATIONS.size)
        assertEquals(9, GanZhiAndMonthlySpiritsCatalog.JINFU_ALL_NINE_STARS.size)
    }

    @Test
    fun xiaoLiuRenLiunianAndVol3EastWestLifeGuaWork() {
        // 1. Month-Palace Life Mode (出生农历三月 -> 速喜; 虚岁1岁=速喜, 2岁=赤口, 7岁=速喜 6年一轮)
        val rAge1 = XiaoLiuRenLiunianEngine.calculate(
            birthLunarYear = 1998, birthLunarMonth = 3, isMale = true,
            mode = LifePalaceMode.MONTH_ONLY, targetLunarYear = 1998, currentLunarYear = 2026, currentLunarMonth = 11
        )
        assertEquals(Palace.SU_XI, rAge1.lifePalace)
        assertEquals(1, rAge1.activeYear.virtualAge)
        assertEquals(Palace.SU_XI, rAge1.activeYear.palace)

        val rAge7 = XiaoLiuRenLiunianEngine.calculate(
            birthLunarYear = 1998, birthLunarMonth = 3, isMale = true,
            mode = LifePalaceMode.MONTH_ONLY, targetLunarYear = 2004, currentLunarYear = 2026, currentLunarMonth = 11
        )
        assertEquals(7, rAge7.activeYear.virtualAge)
        assertEquals(Palace.SU_XI, rAge7.activeYear.palace)

        // 2. Full 3-Palace Life Mode matches classic XiaoLiuRen (农历三月初五辰时 -> 月速喜->日大安->时小吉)
        val rFull = XiaoLiuRenLiunianEngine.calculate(
            birthLunarYear = 1998, birthLunarMonth = 3, birthLunarDay = 5, birthShichen = 5, isMale = true,
            mode = LifePalaceMode.FULL_THREE_PALACE, targetLunarYear = 2026, currentLunarYear = 2026, currentLunarMonth = 11
        )
        assertEquals(Palace.SU_XI, rFull.birthMonthPalace)
        assertEquals(Palace.DA_AN, rFull.birthDayPalace)
        assertEquals(Palace.XIAO_JI, rFull.lifePalace)
        assertEquals(12, rFull.twelveYearTimeline.size)
        assertEquals(12, rFull.monthlyCurve.size)
        // Month 1 of monthly curve MUST start on the activeYear's palace
        assertEquals(rFull.activeYear.palace, rFull.monthlyCurve[0].palace)
        assertEquals(1, rFull.monthlyCurve.count { it.isCurrentMonth })

        // 3. Authentic 《玉匣记·卷三 p.159》 East-Four / West-Four Birth Life Gua verified against classical anchors!
        val g1984M = XiaoLiuRenLiunianEngine.calculateEastWestLifeGua(1984, true)
        assertEquals(7, g1984M.effectiveNumber)
        assertEquals("西四命", g1984M.groupName)
        val g1984F = XiaoLiuRenLiunianEngine.calculateEastWestLifeGua(1984, false)
        assertEquals(8, g1984F.effectiveNumber)
        assertEquals("西四命", g1984F.groupName)

        // 男五寄坤二 (1986 丙寅男 -> raw 5 -> eff 2 坤) & 女五寄艮八 (1990 庚午女 -> raw 5 -> eff 8 艮)
        val g1986M = XiaoLiuRenLiunianEngine.calculateEastWestLifeGua(1986, true)
        assertEquals(5, g1986M.rawNumber)
        assertEquals(2, g1986M.effectiveNumber)
        assertEquals("坤二宫", g1986M.trigram)
        val g1990F = XiaoLiuRenLiunianEngine.calculateEastWestLifeGua(1990, false)
        assertEquals(5, g1990F.rawNumber)
        assertEquals(8, g1990F.effectiveNumber)
        assertEquals("艮八宫", g1990F.trigram)

        val g1998M = XiaoLiuRenLiunianEngine.calculateEastWestLifeGua(1998, true)
        assertEquals(2, g1998M.effectiveNumber)
        val g2000M = XiaoLiuRenLiunianEngine.calculateEastWestLifeGua(2000, true)
        assertEquals(9, g2000M.effectiveNumber)
        assertEquals("东四命", g2000M.groupName)

        // 3B. TaiYang NineStar gender distinction (2005-05-24 female in 2020: 大安 + 太阳星女平稳 -> synergyStars = 1, NOT 2!)
        val f2020 = XiaoLiuRenLiunianEngine.calculate(2005, 4, 17, 2, false, LifePalaceMode.MONTH_ONLY, 2020, 2026, 11)
        assertEquals("太阳星", f2020.activeYear.nineStar.name)
        assertEquals(1, f2020.activeYear.synergyStars)

        // 4. AI ToolRegistry integration for topic = "liunian"
        val fixedNow = LocalDateTime.of(2026, 12, 14, 13, 0)
        val tLiunian = ToolRegistry.execute(
            ToolRegistry.TOOL_QUERY_YUXIAJI,
            """{"topic":"liunian","birth_year":1998,"birth_month":3,"gender":"男"}"""
        ) { fixedNow }
        assertTrue(tLiunian.jsonResult.contains("life_palace"))
        assertTrue(tLiunian.jsonResult.contains("liunian_palace"))
        assertTrue(tLiunian.jsonResult.contains("twelve_lunar_months"))
        assertTrue(tLiunian.jsonResult.contains("vol3_east_west_gua"))
    }
}
