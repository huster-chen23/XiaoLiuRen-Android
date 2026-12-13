package com.xiaoliuren.app.core

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

data class LunarDate(
    val year: Int,
    val month: Int,
    val day: Int,
    val isLeapMonth: Boolean,
    val ganZhiYear: String,
    val zodiac: String,
    val monthText: String,
    val dayText: String
) {
    val fullText: String
        get() = "${ganZhiYear}年(${zodiac}) ${if (isLeapMonth) "闰" else ""}${monthText}${dayText}"

    val shortText: String
        get() = "农历${if (isLeapMonth) "闰" else ""}${monthText}${dayText}"
}

data class ShichenInfo(
    val number: Int,       // 1..12 (子=1 .. 亥=12)
    val name: String,      // 子时 .. 亥时
    val branch: String,    // 子 .. 亥
    val rangeText: String  // 23:00-00:59
)

data class CalendarSnapshot(
    val dateTime: LocalDateTime,
    val solarDateText: String,
    val solarTimeText: String,
    val weekdayText: String,
    val lunarDate: LunarDate,
    val shichen: ShichenInfo
)

object LunarCalendar {

    private val BASE_SOLAR_DATE: LocalDate = LocalDate.of(1900, 1, 31)

    // Standard 1900-2100 Chinese Lunar calendar bitmask table
    // Bits 0..3: leap month (0 if none); Bits 4..15: months 12..1 (1=30 days, 0=29 days); Bit 16: leap month days (1=30, 0=29)
    private val LUNAR_INFO = intArrayOf(
        0x04bd8, 0x04ae0, 0x0a570, 0x054d5, 0x0d260, 0x0d950, 0x16554, 0x056a0, 0x09ad0, 0x055d2,
        0x04ae0, 0x0a5b6, 0x0a4d0, 0x0d250, 0x1d255, 0x0b540, 0x0d6a0, 0x0ada2, 0x095b0, 0x14977,
        0x04970, 0x0a4b0, 0x0b4b5, 0x06a50, 0x06d40, 0x1ab54, 0x02b60, 0x09570, 0x052f2, 0x04970,
        0x06566, 0x0d4a0, 0x0ea50, 0x06e95, 0x05ad0, 0x02b60, 0x186e3, 0x092e0, 0x1c8d7, 0x0c950,
        0x0d4a0, 0x1d8a6, 0x0b550, 0x056a0, 0x1a5b4, 0x025d0, 0x092d0, 0x0d2b2, 0x0a950, 0x0b557,
        0x06ca0, 0x0b550, 0x15355, 0x04da0, 0x0a5b0, 0x14573, 0x052b0, 0x0a9a8, 0x0e950, 0x06aa0,
        0x0aea6, 0x0ab50, 0x04b60, 0x0aae4, 0x0a570, 0x05260, 0x0f263, 0x0d950, 0x05b57, 0x056a0,
        0x096d0, 0x04dd5, 0x04ad0, 0x0a4d0, 0x0d4d4, 0x0d250, 0x0d558, 0x0b540, 0x0b6a0, 0x195a6,
        0x095b0, 0x049b0, 0x0a974, 0x0a4b0, 0x0b27a, 0x06a50, 0x06d40, 0x0af46, 0x0ab60, 0x09570,
        0x04af5, 0x04970, 0x064b0, 0x074a3, 0x0ea50, 0x06b58, 0x055c0, 0x0ab60, 0x096d5, 0x092e0,
        0x0c960, 0x0d954, 0x0d4a0, 0x0da50, 0x07552, 0x056a0, 0x0abb7, 0x025d0, 0x092d0, 0x0cab5,
        0x0a950, 0x0b4a0, 0x0baa4, 0x0ad50, 0x055d9, 0x04ba0, 0x0a5b0, 0x15176, 0x052b0, 0x0a930,
        0x07954, 0x06aa0, 0x0ad50, 0x05b52, 0x04b60, 0x0a6e6, 0x0a4e0, 0x0d260, 0x0ea65, 0x0d530,
        0x05aa0, 0x076a3, 0x096d0, 0x04afb, 0x04ad0, 0x0a4d0, 0x1d0b6, 0x0d250, 0x0d520, 0x0dd45,
        0x0b5a0, 0x056d0, 0x055b2, 0x049b0, 0x0a577, 0x0a4b0, 0x0aa50, 0x1b255, 0x06d20, 0x0ada0,
        0x14b63, 0x09370, 0x049f8, 0x04970, 0x064b0, 0x168a6, 0x0ea50, 0x06b20, 0x1a6c4, 0x0aae0,
        0x0a2e0, 0x0d2e3, 0x0c960, 0x0d557, 0x0d4a0, 0x0da50, 0x05d55, 0x056a0, 0x0a6d0, 0x055d4,
        0x052d0, 0x0a9b8, 0x0a950, 0x0b4a0, 0x0b6a6, 0x0ad50, 0x055a0, 0x0aba4, 0x0a5b0, 0x052b0,
        0x0b273, 0x06930, 0x07337, 0x06aa0, 0x0ad50, 0x14b55, 0x04b60, 0x0a570, 0x054e4, 0x0d160,
        0x0e968, 0x0d520, 0x0daa0, 0x16aa6, 0x056d0, 0x04ae0, 0x0a9d4, 0x0a2d0, 0x0d150, 0x0f252,
        0x0d520
    )

    private val STEMS = arrayOf("甲", "乙", "丙", "丁", "戊", "己", "庚", "辛", "壬", "癸")
    private val BRANCHES = arrayOf("子", "丑", "寅", "卯", "辰", "巳", "午", "未", "申", "酉", "戌", "亥")
    private val ZODIACS = arrayOf("鼠", "牛", "虎", "兔", "龙", "蛇", "马", "羊", "猴", "鸡", "狗", "猪")
    private val LUNAR_MONTHS = arrayOf(
        "正月", "二月", "三月", "四月", "五月", "六月",
        "七月", "八月", "九月", "十月", "冬月", "腊月"
    )
    private val DAY_PREFIX = arrayOf("初", "十", "廿", "三")
    private val DAY_DIGITS = arrayOf("十", "一", "二", "三", "四", "五", "六", "七", "八", "九")

    private val SHICHEN_LIST = listOf(
        ShichenInfo(1, "子时", "子", "23:00-00:59"),
        ShichenInfo(2, "丑时", "丑", "01:00-02:59"),
        ShichenInfo(3, "寅时", "寅", "03:00-04:59"),
        ShichenInfo(4, "卯时", "卯", "05:00-06:59"),
        ShichenInfo(5, "辰时", "辰", "07:00-08:59"),
        ShichenInfo(6, "巳时", "巳", "09:00-10:59"),
        ShichenInfo(7, "午时", "午", "11:00-12:59"),
        ShichenInfo(8, "未时", "未", "13:00-14:59"),
        ShichenInfo(9, "申时", "申", "15:00-16:59"),
        ShichenInfo(10, "酉时", "酉", "17:00-18:59"),
        ShichenInfo(11, "戌时", "戌", "19:00-20:59"),
        ShichenInfo(12, "亥时", "亥", "21:00-22:59")
    )

    private fun leapMonth(year: Int): Int = LUNAR_INFO[year - 1900] and 0xf

    private fun leapMonthDays(year: Int): Int {
        return if (leapMonth(year) != 0) {
            if ((LUNAR_INFO[year - 1900] and 0x10000) != 0) 30 else 29
        } else {
            0
        }
    }

    private fun monthDays(year: Int, month: Int): Int {
        return if ((LUNAR_INFO[year - 1900] and (0x10000 shr month)) != 0) 30 else 29
    }

    private fun yearDays(year: Int): Int {
        var sum = 348
        var mask = 0x8000
        while (mask > 0x8) {
            if ((LUNAR_INFO[year - 1900] and mask) != 0) sum += 1
            mask = mask shr 1
        }
        return sum + leapMonthDays(year)
    }

    fun toLunar(solarDate: LocalDate): LunarDate {
        require(!solarDate.isBefore(BASE_SOLAR_DATE) && solarDate.year <= 2100) {
            "仅支持 1900-01-31 至 2100-12-31 之间的日期转换"
        }

        var offset = ChronoUnit.DAYS.between(BASE_SOLAR_DATE, solarDate).toInt()
        var lunarYear = 1900
        while (lunarYear < 2101 && offset > 0) {
            val daysInYear = yearDays(lunarYear)
            if (offset < daysInYear) break
            offset -= daysInYear
            lunarYear++
        }

        val leap = leapMonth(lunarYear)
        var isLeap = false
        var lunarMonth = 1
        while (lunarMonth <= 12 && offset > 0) {
            val daysInMonth: Int
            if (leap > 0 && lunarMonth == leap + 1 && !isLeap) {
                --lunarMonth
                isLeap = true
                daysInMonth = leapMonthDays(lunarYear)
            } else {
                daysInMonth = monthDays(lunarYear, lunarMonth)
            }

            if (offset < daysInMonth) break
            offset -= daysInMonth

            if (isLeap && lunarMonth == leap) {
                isLeap = false
            }
            lunarMonth++
        }

        val lunarDay = offset + 1
        val ganZhi = "${STEMS[(lunarYear - 4) % 10]}${BRANCHES[(lunarYear - 4) % 12]}"
        val zodiac = ZODIACS[(lunarYear - 4) % 12]

        return LunarDate(
            year = lunarYear,
            month = lunarMonth,
            day = lunarDay,
            isLeapMonth = isLeap,
            ganZhiYear = ganZhi,
            zodiac = zodiac,
            monthText = LUNAR_MONTHS[lunarMonth - 1],
            dayText = formatLunarDay(lunarDay)
        )
    }

    private fun formatLunarDay(day: Int): String = when (day) {
        10 -> "初十"
        20 -> "二十"
        30 -> "三十"
        else -> "${DAY_PREFIX[day / 10]}${DAY_DIGITS[day % 10]}"
    }

    fun getShichen(hour24: Int): ShichenInfo {
        val h = ((hour24 % 24) + 24) % 24
        val idx = ((h + 1) / 2) % 12
        return SHICHEN_LIST[idx]
    }

    fun getShichenByNumber(number: Int): ShichenInfo {
        val clamped = ((number - 1) % 12 + 12) % 12
        return SHICHEN_LIST[clamped]
    }

    fun weekdayText(dayOfWeek: DayOfWeek): String = when (dayOfWeek) {
        DayOfWeek.MONDAY -> "周一"
        DayOfWeek.TUESDAY -> "周二"
        DayOfWeek.WEDNESDAY -> "周三"
        DayOfWeek.THURSDAY -> "周四"
        DayOfWeek.FRIDAY -> "周五"
        DayOfWeek.SATURDAY -> "周六"
        DayOfWeek.SUNDAY -> "周日"
    }

    fun snapshot(dateTime: LocalDateTime = LocalDateTime.now()): CalendarSnapshot {
        val lunar = toLunar(dateTime.toLocalDate())
        val shichen = getShichen(dateTime.hour)
        val solarDateText = "%04d年%02d月%02d日".format(
            dateTime.year,
            dateTime.monthValue,
            dateTime.dayOfMonth
        )
        val solarTimeText = "%02d:%02d:%02d".format(
            dateTime.hour,
            dateTime.minute,
            dateTime.second
        )
        return CalendarSnapshot(
            dateTime = dateTime,
            solarDateText = solarDateText,
            solarTimeText = solarTimeText,
            weekdayText = weekdayText(dateTime.dayOfWeek),
            lunarDate = lunar,
            shichen = shichen
        )
    }
}
