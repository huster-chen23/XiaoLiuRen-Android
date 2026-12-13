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
        assertTrue(divOut.jsonResult.contains("response_dates"))

        assertEquals(2.0, SafeExpressionEvaluator.evaluate("(3 + 12 - 1) % 6"), 1e-6)
        assertEquals(14.0, SafeExpressionEvaluator.evaluate("2 + 3 * 4"), 1e-6)
    }
}
