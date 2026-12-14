package com.xiaoliuren.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaoliuren.app.ai.UserProfile
import com.xiaoliuren.app.core.CalendarSnapshot
import com.xiaoliuren.app.core.LifePalaceMode
import com.xiaoliuren.app.core.LunarCalendar
import com.xiaoliuren.app.core.XiaoLiuRenLiunianEngine
import com.xiaoliuren.app.ui.theme.CrimsonBad
import com.xiaoliuren.app.ui.theme.CrimsonBg
import com.xiaoliuren.app.ui.theme.GoldAccent
import com.xiaoliuren.app.ui.theme.GoldBg
import com.xiaoliuren.app.ui.theme.HighlightRowBg
import com.xiaoliuren.app.ui.theme.InkText
import com.xiaoliuren.app.ui.theme.IvorySurface
import com.xiaoliuren.app.ui.theme.JadeBg
import com.xiaoliuren.app.ui.theme.JadeGood
import com.xiaoliuren.app.ui.theme.MutedInk
import com.xiaoliuren.app.ui.theme.SoftCardBg
import com.xiaoliuren.app.ui.theme.SubtleBorder
import com.xiaoliuren.app.ui.theme.VermilionPrimary
import java.time.LocalDate

private val LUNAR_MONTH_LABELS = listOf(
    "正月", "二月", "三月", "四月", "五月", "六月",
    "七月", "八月", "九月", "十月", "冬月", "腊月"
)

/**
 * Dedicated XiaoLiuRen Annual & Monthly Fortune Workbench:
 * - Default: Birth Lunar Month -> Life Palace (月宫法自然延伸), with 1-tap toggle to Full 3-Palace (月→日→时)
 * - 36-combo Life × Annual Five-Element Verdict + Double-Track Cross-Check with 《玉匣记》 Nine Stars
 * - Interactive 12-Month Lunar Fortune Curve + Interactive 12-Year Timeline
 * - Authentic 《玉匣记·卷三 p.159》 East-Four / West-Four Birth Life Gua
 */
@Composable
fun XiaoLiuRenLiunianPage(
    cal: CalendarSnapshot,
    userProfile: UserProfile,
    onAskAi: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeLunarYear = cal.lunarDate.year
    val activeLunarMonth = cal.lunarDate.month

    var mode by remember { mutableStateOf(LifePalaceMode.MONTH_ONLY) }
    var birthYear by remember(userProfile) { mutableIntStateOf(userProfile.birthYear) }
    var birthMonth by remember(userProfile) { mutableIntStateOf(userProfile.birthLunarMonth) }
    var birthDay by remember(userProfile) { mutableIntStateOf(userProfile.birthLunarDay) }
    var birthShichen by remember(userProfile) { mutableIntStateOf(userProfile.birthShichen) }
    var isMale by remember(userProfile) { mutableStateOf(userProfile.isMale) }

    var previewYear by remember(activeLunarYear) { mutableIntStateOf(activeLunarYear) }
    var selectedFlowMonth by remember(activeLunarMonth) { mutableIntStateOf(activeLunarMonth) }
    var showSolarPicker by remember { mutableStateOf(false) }

    if (showSolarPicker) {
        val defaultSolar = remember(birthYear) {
            LocalDate.of(birthYear.coerceIn(1920, 2026), 6, 15)
        }
        MonthCalendarPickerDialog(
            selectedDate = defaultSolar,
            onSelectDate = { picked ->
                val l = LunarCalendar.toLunar(picked)
                birthYear = l.year
                birthMonth = l.month
                birthDay = l.day
                showSolarPicker = false
            },
            onDismiss = { showSolarPicker = false }
        )
    }

    val report = remember(
        birthYear, birthMonth, birthDay, birthShichen, isMale,
        mode, previewYear, activeLunarYear, activeLunarMonth
    ) {
        XiaoLiuRenLiunianEngine.calculate(
            birthLunarYear = birthYear,
            birthLunarMonth = birthMonth,
            birthLunarDay = birthDay,
            birthShichen = birthShichen,
            isMale = isMale,
            mode = mode,
            targetLunarYear = previewYear,
            currentLunarYear = activeLunarYear,
            currentLunarMonth = activeLunarMonth
        )
    }

    val focusedMonthEntry = report.monthlyCurve[(selectedFlowMonth - 1).coerceIn(0, 11)]
    val yr = report.activeYear

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        // 0. Birth & Mode Input Card
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = IvorySurface),
                border = BorderStroke(1.dp, SubtleBorder)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("定命宫方式（月宫法延伸 · 一键切换）", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LifePalaceMode.entries.forEach { m ->
                            val sel = mode == m
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp)
                                    .clickable { mode = m },
                                shape = RoundedCornerShape(9.dp),
                                color = if (sel) VermilionPrimary else SoftCardBg,
                                border = BorderStroke(1.dp, if (sel) VermilionPrimary else SubtleBorder)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = m.title,
                                        fontSize = 11.5.sp,
                                        fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                                        color = if (sel) Color.White else InkText,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                    Text(mode.subtitle, fontSize = 11.sp, lineHeight = 15.5.sp, color = MutedInk)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(selected = isMale, onClick = { isMale = true }, label = { Text("男命", fontSize = 12.sp) })
                            FilterChip(selected = !isMale, onClick = { isMale = false }, label = { Text("女命", fontSize = 12.sp) })
                        }
                        OutlinedButton(
                            onClick = { showSolarPicker = true },
                            contentPadding = PaddingValues(horizontal = 9.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(9.dp)
                        ) {
                            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("公历生日换农历", fontSize = 11.sp, maxLines = 1)
                        }
                    }

                    Text("出生农历年份：", fontSize = 11.sp, color = MutedInk)
                    YearInputStepper(
                        year = birthYear,
                        minYear = 1920,
                        maxYear = activeLunarYear,
                        suffixText = "年",
                        onYearChange = { birthYear = it }
                    )

                    // Birth Lunar Month (always needed)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("出生农历月：", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = InkText)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CompactStepButton("-月", { birthMonth = if (birthMonth > 1) birthMonth - 1 else 12 })
                            Text(
                                text = LUNAR_MONTH_LABELS[(birthMonth - 1).coerceIn(0, 11)],
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = VermilionPrimary,
                                maxLines = 1,
                                softWrap = false
                            )
                            CompactStepButton("+月", { birthMonth = if (birthMonth < 12) birthMonth + 1 else 1 })
                        }
                    }

                    // Birth Lunar Day & Shichen (shown cleanly in Full 3-Palace mode)
                    if (mode == LifePalaceMode.FULL_THREE_PALACE) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                CompactStepButton("-日", { birthDay = if (birthDay > 1) birthDay - 1 else 30 })
                                Text(
                                    text = LunarCalendar.formatLunarDay(birthDay),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkText,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                CompactStepButton("+日", { birthDay = if (birthDay < 30) birthDay + 1 else 1 })
                            }
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                CompactStepButton("-时", { birthShichen = if (birthShichen > 1) birthShichen - 1 else 12 })
                                Text(
                                    text = LunarCalendar.getShichenByNumber(birthShichen).name,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkText,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                CompactStepButton("+时", { birthShichen = if (birthShichen < 12) birthShichen + 1 else 1 })
                            }
                        }
                    }
                }
            }
        }

        // 1. Natal Life Palace + 《玉匣记·卷三 p.159》 East/West Life Gua Card
        item {
            Card(
                shape = RoundedCornerShape(15.dp),
                colors = CardDefaults.cardColors(containerColor = IvorySurface),
                border = BorderStroke(1.2.dp, VermilionPrimary.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("我的小六壬本命宫", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MutedInk)
                            Text(
                                text = "${report.lifePalace.displayName}（${report.lifePalace.sixGod} · 属${report.lifePalace.fiveElement}）",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (report.lifePalace.isAuspicious) JadeGood else VermilionPrimary
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (report.eastWestGua.isEastFour) JadeBg else GoldBg
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = report.eastWestGua.groupName,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (report.eastWestGua.isEastFour) JadeGood else GoldAccent
                                )
                                Text(
                                    text = report.eastWestGua.trigram,
                                    fontSize = 10.sp,
                                    color = MutedInk
                                )
                            }
                        }
                    }

                    if (mode == LifePalaceMode.FULL_THREE_PALACE) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                "早年·月宫" to report.birthMonthPalace,
                                "中年·日宫" to report.birthDayPalace,
                                "命宫·时宫" to report.birthHourPalace
                            ).forEachIndexed { i, (label, pal) ->
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (i == 2) HighlightRowBg else SoftCardBg,
                                    border = BorderStroke(1.dp, if (i == 2) VermilionPrimary.copy(alpha = 0.5f) else SubtleBorder)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(label, fontSize = 10.sp, color = MutedInk)
                                        Text(pal.displayName, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = if (pal.isAuspicious) JadeGood else CrimsonBad)
                                        Text("${pal.sixGod}/${pal.fiveElement}", fontSize = 10.sp, color = InkText)
                                    }
                                }
                            }
                        }
                    }

                    Text(report.lifePalaceTrait, fontSize = 12.sp, lineHeight = 17.5.sp, color = InkText)

                    HorizontalDivider(color = SubtleBorder)
                    Surface(shape = RoundedCornerShape(9.dp), color = SoftCardBg) {
                        Column(modifier = Modifier.fillMaxWidth().padding(9.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "《玉匣记·卷三 p.159》生年命宫：${report.eastWestGua.groupName} · ${report.eastWestGua.trigram}（${report.eastWestGua.starName}）",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = VermilionPrimary
                            )
                            Text("本命吉方：${report.eastWestGua.bestDirections}", fontSize = 11.sp, color = InkText)
                            Text(report.eastWestGua.plainNote, fontSize = 10.5.sp, lineHeight = 15.5.sp, color = MutedInk)
                        }
                    }
                }
            }
        }

        // 2. Active Year Double-Track Fortune Verdict (XiaoLiuRen 6-Yr × NineStars 9-Yr)
        item {
            val synBg = when {
                yr.synergyStars >= 2 -> JadeBg
                yr.synergyStars == 1 -> GoldBg
                yr.synergyStars < 0 -> CrimsonBg
                else -> SoftCardBg
            }
            val synColor = when {
                yr.synergyStars >= 2 -> JadeGood
                yr.synergyStars == 1 -> GoldAccent
                yr.synergyStars < 0 -> CrimsonBad
                else -> VermilionPrimary
            }
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = GoldBg),
                border = BorderStroke(1.3.dp, GoldAccent.copy(alpha = 0.55f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${yr.targetLunarYear} ${yr.yearGanZhi}年（虚岁 ${yr.virtualAge} 岁）",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = VermilionPrimary
                            )
                            if (previewYear != activeLunarYear) {
                                Text(
                                    text = "正在预览流年 · 点此切回今年(${activeLunarYear}年) ›",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = JadeGood,
                                    modifier = Modifier.clickable {
                                        previewYear = activeLunarYear
                                        selectedFlowMonth = activeLunarMonth
                                    }
                                )
                            }
                        }
                        Surface(shape = RoundedCornerShape(7.dp), color = synBg, border = BorderStroke(1.dp, synColor.copy(alpha = 0.4f))) {
                            Text(
                                text = yr.synergyTag,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = synColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Dual-Track Comparison Strip
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            color = if (yr.palace.isAuspicious) JadeBg else CrimsonBg,
                            border = BorderStroke(1.dp, SubtleBorder)
                        ) {
                            Column(modifier = Modifier.padding(9.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("小六壬流年（6年轮）", fontSize = 10.sp, color = MutedInk)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = yr.palace.displayName,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (yr.palace.isAuspicious) JadeGood else CrimsonBad
                                )
                                Text("${yr.palace.sixGod} · 属${yr.palace.fiveElement}", fontSize = 11.sp, color = InkText)
                            }
                        }
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            color = IvorySurface,
                            border = BorderStroke(1.dp, SubtleBorder)
                        ) {
                            Column(modifier = Modifier.padding(9.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("《玉匣记》九曜（9年轮）", fontSize = 10.sp, color = MutedInk)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = yr.nineStar.name,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (yr.nineStar.level.contains("吉")) JadeGood else GoldAccent
                                )
                                Text(yr.nineStar.level, fontSize = 11.sp, color = InkText)
                            }
                        }
                    }

                    Text("五行关系：${yr.elementRelation}", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = VermilionPrimary)
                    Text("【双宫合断】${yr.comboVerdict}", fontSize = 12.5.sp, lineHeight = 18.5.sp, color = InkText)
                    Text("💡 ${yr.focusAdvice}", fontSize = 11.5.sp, lineHeight = 17.sp, color = MutedInk)

                    Button(
                        onClick = {
                            val birthDesc = if (mode == LifePalaceMode.MONTH_ONLY) {
                                "${birthYear}年农历${LUNAR_MONTH_LABELS[(birthMonth - 1).coerceIn(0, 11)]}（月宫定命宫：${report.lifePalace.displayName}）"
                            } else {
                                "${birthYear}年农历${LUNAR_MONTH_LABELS[(birthMonth - 1).coerceIn(0, 11)]}${LunarCalendar.formatLunarDay(birthDay)}${LunarCalendar.getShichenByNumber(birthShichen).name}（三宫命宫：${report.lifePalace.displayName}）"
                            }
                            onAskAi("我出生在 $birthDesc（${if (isMale) "男命" else "女命"} · 卷三生年命宫为${report.eastWestGua.groupName}${report.eastWestGua.trigram}）。${yr.targetLunarYear}${yr.yearGanZhi}年虚岁${yr.virtualAge}岁，小六壬流年行「${yr.palace.displayName}」，叠加《玉匣记》九曜「${yr.nineStar.name}」（${yr.synergyTag}）。请结合我的本命宫、当年 12 流月吉凶和九曜星君，给我一份清晰落地的全年事业、财运、感情与节奏规划！")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(11.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("让 AI 结合双轨流年做 ${yr.targetLunarYear} 全年规划", fontSize = 12.sp)
                    }
                }
            }
        }

        // 3. Interactive 12-Month Lunar Curve for the Inspected Year (3x4 grid)
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = IvorySurface),
                border = BorderStroke(1.dp, SubtleBorder)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${yr.targetLunarYear} ${yr.yearGanZhi}年 · 全年 12 农历月流月曲线（点击月份看建议）",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = VermilionPrimary
                    )
                    Text(
                        text = "起法：从流年宫「${yr.palace.displayName}」起正月，顺数十二个月；⭐代表全年黄金发力月。",
                        fontSize = 11.sp,
                        color = MutedInk
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        report.monthlyCurve.chunked(4).forEach { rowMonths ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                rowMonths.forEach { mEntry ->
                                    val isSel = mEntry.lunarMonth == selectedFlowMonth
                                    val bg = when {
                                        isSel -> VermilionPrimary
                                        mEntry.isCurrentMonth -> HighlightRowBg
                                        mEntry.palace.isAuspicious -> JadeBg
                                        else -> SoftCardBg
                                    }
                                    val fg = when {
                                        isSel -> Color.White
                                        mEntry.palace.isAuspicious -> JadeGood
                                        else -> CrimsonBad
                                    }
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { selectedFlowMonth = mEntry.lunarMonth },
                                        shape = RoundedCornerShape(9.dp),
                                        color = bg,
                                        border = BorderStroke(
                                            width = if (isSel || mEntry.isCurrentMonth) 1.3.dp else 1.dp,
                                            color = if (isSel || mEntry.isCurrentMonth) VermilionPrimary else SubtleBorder
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(vertical = 7.dp, horizontal = 3.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = if (mEntry.isCurrentMonth) "${mEntry.monthName}今" else mEntry.monthName,
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (isSel) Color.White.copy(alpha = 0.92f) else MutedInk,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = if (mEntry.palace.isAuspicious) "${mEntry.palace.displayName}⭐" else mEntry.palace.displayName,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = fg,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Selected Month Detail Box
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = if (focusedMonthEntry.palace.isAuspicious) JadeBg else CrimsonBg,
                        border = BorderStroke(1.dp, SubtleBorder)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(
                                    text = "${yr.targetLunarYear}年农历${focusedMonthEntry.monthName} · 流月「${focusedMonthEntry.palace.displayName}」",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (focusedMonthEntry.palace.isAuspicious) JadeGood else CrimsonBad
                                )
                                Text(
                                    text = focusedMonthEntry.moodTag,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VermilionPrimary
                                )
                            }
                            Text(
                                text = "${focusedMonthEntry.palace.sixGod} · 属${focusedMonthEntry.palace.fiveElement}：${focusedMonthEntry.briefAdvice}",
                                fontSize = 11.5.sp,
                                lineHeight = 17.sp,
                                color = InkText
                            )
                        }
                    }
                }
            }
        }

        // 4. Interactive 12-Year Timeline (2 complete XiaoLiuRen cycles × 9-Year NineStars)
        item {
            Text(
                text = "未来 12 年完整双轨流年运势轴（点击任意年份切换详批与流月）",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = VermilionPrimary
            )
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = IvorySurface,
                border = BorderStroke(1.dp, SubtleBorder)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    report.twelveYearTimeline.forEachIndexed { idx, entry ->
                        val isSel = entry.targetLunarYear == previewYear
                        val isCur = entry.targetLunarYear == activeLunarYear
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    when {
                                        isSel -> HighlightRowBg
                                        entry.synergyStars >= 2 -> JadeBg.copy(alpha = 0.55f)
                                        else -> Color.Transparent
                                    }
                                )
                                .clickable { previewYear = entry.targetLunarYear }
                                .padding(horizontal = 11.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.width(86.dp)) {
                                Text(
                                    text = "${entry.targetLunarYear}年" + if (isCur) "(今)" else "",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSel) VermilionPrimary else InkText
                                )
                                Text("${entry.yearGanZhi}·${entry.virtualAge}岁", fontSize = 10.sp, color = MutedInk)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = entry.palace.displayName,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (entry.palace.isAuspicious) JadeGood else CrimsonBad
                                    )
                                    Text(
                                        text = "× ${entry.nineStar.name}",
                                        fontSize = 11.5.sp,
                                        color = InkText
                                    )
                                }
                                Text(entry.synergyTag, fontSize = 10.5.sp, color = MutedInk)
                            }
                            Text(
                                text = if (isSel) "当前详批" else "查看 ›",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSel) VermilionPrimary else JadeGood
                            )
                        }
                        if (idx < report.twelveYearTimeline.lastIndex) {
                            HorizontalDivider(color = SubtleBorder.copy(alpha = 0.7f))
                        }
                    }
                }
            }
        }

        // 5. Authentic reference diagrams strip
        item {
            BookDiagramStripCard(
                headerTitle = "原典参考书影（小六壬 · 九曜 · 五行相生相克）",
                items = listOf(
                    Triple("李淳风六壬时课", "yuxiaji_pages/page_220.webp", "卷四第220页：《李淳风六壬时课》六宫起例与八句断诀原页。"),
                    Triple("五行相生相克图", "yuxiaji_pages/page_141.webp", "卷三第141页：本命宫 × 流年宫五行生克必看原图。"),
                    Triple("男女值年星辰图", "yuxiaji_pages/page_051.webp", "卷一第51页：《看男女值年星辰属命之图》九曜原表。")
                )
            )
        }
    }
}
