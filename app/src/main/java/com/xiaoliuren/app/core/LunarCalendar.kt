package com.xiaoliuren.app.core

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

enum class LateZiRule(
    val code: String,
    val title: String,
    val description: String
) {
    TRADITIONAL_23(
        code = "traditional_23",
        title = "23:00 子初换日（传统主流）",
        description = "23:00–23:59 晚子时即入次日，如初五 23:14 按初六子时起卦"
    ),
    MODERN_00(
        code = "modern_00",
        title = "00:00 子正换日（现代习惯）",
        description = "23:00–23:59 仍按当日农历与日柱起卦，过零点才换次日"
    );

    companion object {
        fun fromCode(code: String?): LateZiRule =
            entries.firstOrNull { it.code == code } ?: TRADITIONAL_23
    }
}

data class GanZhi(
    val index: Int,
    val stemIndex: Int,
    val branchIndex: Int,
    val stem: String,
    val branch: String,
    val naYin: String
) {
    val text: String get() = "$stem$branch"
}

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
    val rangeText: String, // 23:00-00:59
    val shortRange: String // 23-01 .. 21-23
)

data class CalendarSnapshot(
    val dateTime: LocalDateTime,
    val civilDate: LocalDate,
    val effectiveDate: LocalDate,
    val solarDateText: String,
    val effectiveSolarDateText: String,
    val solarTimeText: String,
    val weekdayText: String,
    val effectiveWeekdayText: String,
    val civilLunarDate: LunarDate,
    val lunarDate: LunarDate,
    val shichen: ShichenInfo,
    val yearGanZhi: GanZhi,
    val monthGanZhi: GanZhi,
    val dayGanZhi: GanZhi,
    val hourGanZhi: GanZhi,
    val monthBranchIndex: Int,
    val isLateZiHour: Boolean,
    val lateZiRule: LateZiRule,
    val lateZiNotice: String?
) {
    val fourPillarsText: String
        get() = "${yearGanZhi.text}年 · ${monthGanZhi.text}月 · ${dayGanZhi.text}日 · ${hourGanZhi.text}时"
}

object LunarCalendar {

    private val BASE_SOLAR_DATE: LocalDate = LocalDate.of(1900, 1, 31)
    private val JIAZI_ANCHOR_DATE: LocalDate = LocalDate.of(2024, 1, 1)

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

    val STEMS = arrayOf("甲", "乙", "丙", "丁", "戊", "己", "庚", "辛", "壬", "癸")
    val BRANCHES = arrayOf("子", "丑", "寅", "卯", "辰", "巳", "午", "未", "申", "酉", "戌", "亥")
    private val ZODIACS = arrayOf("鼠", "牛", "虎", "兔", "龙", "蛇", "马", "羊", "猴", "鸡", "狗", "猪")
    private val NAYIN_30 = arrayOf(
        "海中金", "炉中火", "大林木", "路旁土", "剑锋金",
        "山头火", "涧下水", "城头土", "白蜡金", "杨柳木",
        "泉中水", "屋上土", "霹雳火", "松柏木", "长流水",
        "沙中金", "山下火", "平地木", "壁上土", "金箔金",
        "覆灯火", "天河水", "大驿土", "钗钏金", "桑柘木",
        "大溪水", "沙中土", "天上火", "石榴木", "大海水"
    )
    private val LUNAR_MONTHS = arrayOf(
        "正月", "二月", "三月", "四月", "五月", "六月",
        "七月", "八月", "九月", "十月", "冬月", "腊月"
    )
    private val DAY_PREFIX = arrayOf("初", "十", "廿", "三")
    private val DAY_DIGITS = arrayOf("十", "一", "二", "三", "四", "五", "六", "七", "八", "九")

    val ALL_SHICHEN: List<ShichenInfo> = listOf(
        ShichenInfo(1, "子时", "子", "23:00-00:59", "23-01"),
        ShichenInfo(2, "丑时", "丑", "01:00-02:59", "01-03"),
        ShichenInfo(3, "寅时", "寅", "03:00-04:59", "03-05"),
        ShichenInfo(4, "卯时", "卯", "05:00-06:59", "05-07"),
        ShichenInfo(5, "辰时", "辰", "07:00-08:59", "07-09"),
        ShichenInfo(6, "巳时", "巳", "09:00-10:59", "09-11"),
        ShichenInfo(7, "午时", "午", "11:00-12:59", "11-13"),
        ShichenInfo(8, "未时", "未", "13:00-14:59", "13-15"),
        ShichenInfo(9, "申时", "申", "15:00-16:59", "15-17"),
        ShichenInfo(10, "酉时", "酉", "17:00-18:59", "17-19"),
        ShichenInfo(11, "戌时", "戌", "19:00-20:59", "19-21"),
        ShichenInfo(12, "亥时", "亥", "21:00-22:59", "21-23")
    )

    private fun leapMonth(year: Int): Int = LUNAR_INFO[year - 1900] and 0xf

    private fun leapMonthDays(year: Int): Int {
        return if (leapMonth(year) != 0) {
            if ((LUNAR_INFO[year - 1900] and 0x10000) != 0) 30 else 29
        } else {
            0
        }
    }

    fun lunarMonthDays(year: Int, month: Int): Int {
        val y = year.coerceIn(1900, 2100)
        val m = month.coerceIn(1, 12)
        return if ((LUNAR_INFO[y - 1900] and (0x10000 shr m)) != 0) 30 else 29
    }

    fun isBigLunarMonth(year: Int, month: Int): Boolean = lunarMonthDays(year, month) == 30

    private fun monthDays(year: Int, month: Int): Int = lunarMonthDays(year, month)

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

    fun ganZhiFromStemBranch(stemIdx: Int, branchIdx: Int): GanZhi {
        val s = ((stemIdx % 10) + 10) % 10
        val b = ((branchIdx % 12) + 12) % 12
        // Find unique index in 0..59 matching s and b (same parity)
        val idx = (0 until 60).firstOrNull { it % 10 == s && it % 12 == b } ?: 0
        return GanZhi(
            index = idx,
            stemIndex = s,
            branchIndex = b,
            stem = STEMS[s],
            branch = BRANCHES[b],
            naYin = NAYIN_30[idx / 2]
        )
    }

    /** 卷三 p.155《年上起月》（五虎遁）：甲己之年丙作首，乙庚之岁戊为头，丙辛必定寻庚起，丁壬壬位顺行流，戊癸甲寅好追求 */
    fun monthGanZhi(lunarYear: Int, lunarMonth: Int): GanZhi {
        val yearStem = ((lunarYear - 4) % 10 + 10) % 10
        val firstMonthStem = when (yearStem % 5) {
            0 -> 2 // 甲己 -> 丙(2)
            1 -> 4 // 乙庚 -> 戊(4)
            2 -> 6 // 丙辛 -> 庚(6)
            3 -> 8 // 丁壬 -> 壬(8)
            else -> 0 // 戊癸 -> 甲(0)
        }
        val mStem = (firstMonthStem + (lunarMonth - 1)) % 10
        val mBranch = (lunarMonth + 1) % 12 // 正月建寅(2)
        return ganZhiFromStemBranch(mStem, mBranch)
    }

    /** 卷三 p.155《日上起时》（五鼠遁）：甲己还加甲，乙庚丙作初，丙辛从戊起，丁壬庚子居，戊癸何方发，壬子是真途 */
    fun hourGanZhi(dayStemIndex: Int, shichenNumber: Int): GanZhi {
        val ziStem = (dayStemIndex % 5) * 2 // 甲己->0(甲), 乙庚->2(丙), 丙辛->4(戊), 丁壬->6(庚), 戊癸->8(壬)
        val hBranch = (shichenNumber - 1).coerceIn(0, 11)
        val hStem = (ziStem + hBranch) % 10
        return ganZhiFromStemBranch(hStem, hBranch)
    }

    fun dayGanZhi(solarDate: LocalDate): GanZhi {
        val diff = ChronoUnit.DAYS.between(JIAZI_ANCHOR_DATE, solarDate)
        val idx = (((diff % 60) + 60) % 60).toInt()
        val stemIdx = idx % 10
        val branchIdx = idx % 12
        return GanZhi(
            index = idx,
            stemIndex = stemIdx,
            branchIndex = branchIdx,
            stem = STEMS[stemIdx],
            branch = BRANCHES[branchIdx],
            naYin = NAYIN_30[idx / 2]
        )
    }

    fun formatLunarDay(day: Int): String = when (day.coerceIn(1, 30)) {
        10 -> "初十"
        20 -> "二十"
        30 -> "三十"
        else -> "${DAY_PREFIX[day.coerceIn(1, 30) / 10]}${DAY_DIGITS[day.coerceIn(1, 30) % 10]}"
    }

    fun getShichen(hour24: Int): ShichenInfo {
        val h = ((hour24 % 24) + 24) % 24
        val idx = ((h + 1) / 2) % 12
        return ALL_SHICHEN[idx]
    }

    fun getShichenByNumber(number: Int): ShichenInfo {
        val clamped = ((number - 1) % 12 + 12) % 12
        return ALL_SHICHEN[clamped]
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

    fun formatSolarDate(date: LocalDate): String =
        "%04d年%02d月%02d日".format(date.year, date.monthValue, date.dayOfMonth)

    fun snapshot(
        dateTime: LocalDateTime = LocalDateTime.now(),
        lateZiRule: LateZiRule = LateZiRule.TRADITIONAL_23
    ): CalendarSnapshot {
        val civilDate = dateTime.toLocalDate()
        val isLateZi = dateTime.hour == 23
        val effectiveDate = if (isLateZi && lateZiRule == LateZiRule.TRADITIONAL_23) {
            civilDate.plusDays(1)
        } else {
            civilDate
        }
        val civilLunar = toLunar(civilDate)
        val effectiveLunar = if (effectiveDate == civilDate) civilLunar else toLunar(effectiveDate)
        val shichen = getShichen(dateTime.hour)
        val yStem = ((effectiveLunar.year - 4) % 10 + 10) % 10
        val yBranch = ((effectiveLunar.year - 4) % 12 + 12) % 12
        val yearGz = ganZhiFromStemBranch(yStem, yBranch)
        val monthGz = monthGanZhi(effectiveLunar.year, effectiveLunar.month)
        val ganZhi = dayGanZhi(effectiveDate)
        val hourGz = hourGanZhi(ganZhi.stemIndex, shichen.number)
        val monthBranchIndex = (effectiveLunar.month + 1) % 12

        val lateZiNotice = when {
            isLateZi && lateZiRule == LateZiRule.TRADITIONAL_23 ->
                "当前处于晚子时（23:00–23:59），已按传统「子初换日」入次日起盘：公历为${formatSolarDate(civilDate)}（${civilLunar.shortText}），实际起盘日为 ${effectiveLunar.shortText}（${ganZhi.text}日·子时）。"
            isLateZi && lateZiRule == LateZiRule.MODERN_00 ->
                "当前处于晚子时（23:00–23:59），已按设置「零点换日」沿用当日 ${effectiveLunar.shortText}（${ganZhi.text}日·子时）起盘。"
            else -> null
        }

        return CalendarSnapshot(
            dateTime = dateTime,
            civilDate = civilDate,
            effectiveDate = effectiveDate,
            solarDateText = formatSolarDate(civilDate),
            effectiveSolarDateText = formatSolarDate(effectiveDate),
            solarTimeText = "%02d:%02d:%02d".format(
                dateTime.hour,
                dateTime.minute,
                dateTime.second
            ),
            weekdayText = weekdayText(civilDate.dayOfWeek),
            effectiveWeekdayText = weekdayText(effectiveDate.dayOfWeek),
            civilLunarDate = civilLunar,
            lunarDate = effectiveLunar,
            shichen = shichen,
            yearGanZhi = yearGz,
            monthGanZhi = monthGz,
            dayGanZhi = ganZhi,
            hourGanZhi = hourGz,
            monthBranchIndex = monthBranchIndex,
            isLateZiHour = isLateZi,
            lateZiRule = lateZiRule,
            lateZiNotice = lateZiNotice
        )
    }
}
