package com.xiaoliuren.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.xiaoliuren.app.core.DeepMarriageEngine
import com.xiaoliuren.app.core.DeepSpiritsAuditEngine
import com.xiaoliuren.app.core.LunarCalendar
import com.xiaoliuren.app.core.ZhugeTravelEngine
import com.xiaoliuren.app.core.ZodiacMatchEngine
import com.xiaoliuren.app.ui.theme.CrimsonBad
import com.xiaoliuren.app.ui.theme.CrimsonBg
import com.xiaoliuren.app.ui.theme.GoldAccent
import com.xiaoliuren.app.ui.theme.GoldBg
import com.xiaoliuren.app.ui.theme.InkText
import com.xiaoliuren.app.ui.theme.IvorySurface
import com.xiaoliuren.app.ui.theme.JadeBg
import com.xiaoliuren.app.ui.theme.JadeGood
import com.xiaoliuren.app.ui.theme.MutedInk
import com.xiaoliuren.app.ui.theme.SubtleBorder
import com.xiaoliuren.app.ui.theme.VermilionPrimary
import java.time.LocalDate

// ==================== 1. 「全神煞深度体检」独立工具箱模块（支持月历选任意日） ====================

@Composable
fun FullSpiritsAuditPage(
    cal: CalendarSnapshot,
    onInspectDateOnBoard: (LocalDate) -> Unit = {},
    onAskAi: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var targetDate by remember(cal.effectiveDate) { mutableStateOf(cal.effectiveDate) }
    var showMonthPicker by remember { mutableStateOf(false) }
    val report = remember(targetDate) { DeepSpiritsAuditEngine.audit(targetDate) }

    if (showMonthPicker) {
        MonthCalendarPickerDialog(
            selectedDate = targetDate,
            onSelectDate = { picked ->
                targetDate = picked
                showMonthPicker = false
            },
            onDismiss = { showMonthPicker = false }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Date stepper + tap center to open Month Calendar Picker
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = IvorySurface,
                border = BorderStroke(1.dp, SubtleBorder)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = { targetDate = targetDate.minusDays(1) }) {
                        Icon(Icons.Rounded.ChevronLeft, contentDescription = "前一天", tint = InkText)
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f).clickable { showMonthPicker = true }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = VermilionPrimary, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${report.snapshot.effectiveSolarDateText} ${report.snapshot.effectiveWeekdayText}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkText
                            )
                            if (targetDate != cal.effectiveDate) {
                                Spacer(modifier = Modifier.width(5.dp))
                                Surface(
                                    shape = RoundedCornerShape(5.dp),
                                    color = VermilionPrimary.copy(alpha = 0.14f),
                                    modifier = Modifier.clickable { targetDate = cal.effectiveDate }
                                ) {
                                    Row(modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Today, contentDescription = null, tint = VermilionPrimary, modifier = Modifier.size(11.dp))
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Text("回今", fontSize = 10.sp, color = VermilionPrimary, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                        Text(
                            text = "${report.snapshot.lunarDate.shortText} · ${report.snapshot.dayGanZhi.text}日 · ${report.baseDaily.jianChu.name}日 · 宿值${report.baseDaily.mansion.name}（点选月历）",
                            fontSize = 10.5.sp,
                            color = MutedInk
                        )
                    }
                    IconButton(onClick = { targetDate = targetDate.plusDays(1) }) {
                        Icon(Icons.Rounded.ChevronRight, contentDescription = "后一天", tint = InkText)
                    }
                }
            }
        }

        // Overall verdict
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = GoldBg),
                border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("《玉匣记·卷二》当日全神煞深度体检", fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                        Text(
                            text = "首页看12时辰盘 ›",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = JadeGood,
                            modifier = Modifier.clickable { onInspectDateOnBoard(targetDate) }
                        )
                    }
                    Text(report.overallSummary, fontSize = 12.5.sp, lineHeight = 18.sp, color = InkText)
                    Text(
                        text = "高频吉神 ${report.baseDaily.auspiciousTags.size} 项 ｜ 常见忌日 ${report.baseDaily.tabooWarnings.size} 项 ｜ 11项冷门深煞命中 ${report.hitDeepTaboos.size} 项",
                        fontSize = 11.sp,
                        color = MutedInk
                    )
                    OutlinedButton(
                        onClick = {
                            val hitNames = report.hitDeepTaboos.joinToString("、") { it.name }.ifBlank { "无" }
                            onAskAi("请帮我解读 ${report.snapshot.effectiveSolarDateText}（${report.snapshot.lunarDate.shortText} ${report.snapshot.dayGanZhi.text}日）的《玉匣记》全神煞深度体检报告：命中冷门深煞【$hitNames】，今天日常工作和生活需要注意什么？")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("让 AI 解读当日神煞体检与化解建议", fontSize = 11.5.sp)
                    }
                }
            }
        }

        // Auspicious spirits
        if (report.baseDaily.auspiciousTags.isNotEmpty()) {
            item {
                Surface(shape = RoundedCornerShape(12.dp), color = JadeBg, border = BorderStroke(1.dp, JadeGood.copy(alpha = 0.3f))) {
                    Column(modifier = Modifier.fillMaxWidth().padding(11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("今日值日吉神（可制化部分小煞）", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = JadeGood)
                        report.baseDaily.auspiciousTags.forEach { tag ->
                            Text("• $tag", fontSize = 12.sp, color = InkText)
                        }
                    }
                }
            }
        }

        // Standard taboos
        if (report.baseDaily.tabooWarnings.isNotEmpty()) {
            item {
                Surface(shape = RoundedCornerShape(12.dp), color = CrimsonBg, border = BorderStroke(1.dp, CrimsonBad.copy(alpha = 0.3f))) {
                    Column(modifier = Modifier.fillMaxWidth().padding(11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("今日高频常规忌日", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = CrimsonBad)
                        report.baseDaily.tabooWarnings.forEach { w ->
                            Text("• $w", fontSize = 12.sp, color = InkText)
                        }
                    }
                }
            }
        }

        // All 11 Vol.2 deep taboos (hit first, then safe!)
        item {
            Text(
                text = "卷二 11 项冷门深层凶煞逐项核验（p.91–99）",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = VermilionPrimary
            )
        }

        val orderedChecks = report.hitDeepTaboos + report.safeDeepTaboos
        items(orderedChecks) { item ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(11.dp),
                color = if (item.isHit) CrimsonBg else IvorySurface,
                border = BorderStroke(1.dp, if (item.isHit) CrimsonBad.copy(alpha = 0.45f) else SubtleBorder)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = if (item.isHit) Icons.Rounded.WarningAmber else Icons.Rounded.CheckCircleOutline,
                        contentDescription = null,
                        tint = if (item.isHit) CrimsonBad else JadeGood,
                        modifier = Modifier.size(18.dp).padding(top = 2.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = "${item.name}（${item.sourcePage}）",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (item.isHit) CrimsonBad else InkText
                            )
                            Text(
                                text = if (item.isHit) "今日命中" else "安全无犯",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (item.isHit) CrimsonBad else JadeGood
                            )
                        }
                        Text("所忌范围：${item.tabooScope}", fontSize = 11.sp, color = MutedInk)
                        Text(item.detailText, fontSize = 11.5.sp, lineHeight = 16.5.sp, color = InkText)
                    }
                }
            }
        }
    }
}

// ==================== 2. 《诸葛武侯选择逐年出行图》自动查表卡片（支持与下方出行总诀同步） ====================

@Composable
fun ZhugeTravelInteractiveCard(
    lunarMonth: Int,
    lunarDay: Int,
    onMonthDayChange: (Int, Int) -> Unit,
    isToday: Boolean = true,
    onResetToday: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val verdict = remember(lunarMonth, lunarDay) { ZhugeTravelEngine.lookup(lunarMonth, lunarDay) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = if (verdict.isAuspicious) JadeBg else CrimsonBg),
        border = BorderStroke(1.2.dp, if (verdict.isAuspicious) JadeGood.copy(alpha = 0.45f) else CrimsonBad.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("《诸葛武侯出行图》自动查表", fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                    if (!isToday && onResetToday != null) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "回今日",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = VermilionPrimary,
                            modifier = Modifier.clickable { onResetToday() }
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (verdict.isAuspicious) JadeGood else CrimsonBad
                ) {
                    Text(
                        text = "${verdict.dayTitle} · ${verdict.levelTag}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Month/Day compact steppers (zero 64dp Material bloat — never crushes or wraps!)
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
                    CompactStepButton("-月", { onMonthDayChange(if (lunarMonth > 1) lunarMonth - 1 else 12, lunarDay) })
                    Text("农历${lunarMonth}月", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InkText, maxLines = 1, softWrap = false)
                    CompactStepButton("+月", { onMonthDayChange(if (lunarMonth < 12) lunarMonth + 1 else 1, lunarDay) })
                }
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    CompactStepButton("-日", { onMonthDayChange(lunarMonth, if (lunarDay > 1) lunarDay - 1 else 30) })
                    Text(LunarCalendar.formatLunarDay(lunarDay), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InkText, maxLines = 1, softWrap = false)
                    CompactStepButton("+日", { onMonthDayChange(lunarMonth, if (lunarDay < 30) lunarDay + 1 else 1) })
                }
            }

            Text(verdict.generalGroup, fontSize = 11.sp, color = MutedInk)
            HorizontalDivider(color = SubtleBorder)
            Text("原书断语：${verdict.originalText}", fontSize = 12.5.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium, color = InkText)
            Text("💡 白话出行建议：${verdict.plainAdvice}", fontSize = 11.5.sp, lineHeight = 16.5.sp, color = MutedInk)
        }
    }
}

// ==================== 3. 「婚嫁不将择日」独立专席模块（联动本命档案 + 原图 + 一键看该日12时辰盘） ====================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MarriageAlmanacPage(
    cal: CalendarSnapshot,
    userProfile: UserProfile,
    onInspectDateOnBoard: (LocalDate) -> Unit,
    onAskAi: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var maleIdx by remember(userProfile) {
        mutableIntStateOf(if (userProfile.enabled && userProfile.isMale) userProfile.zodiacIndex else 4)
    }
    var femaleIdx by remember(userProfile) {
        mutableIntStateOf(if (userProfile.enabled && !userProfile.isMale) userProfile.zodiacIndex else 9)
    }
    var zoomDiagram by remember { mutableStateOf<Pair<String, String>?>(null) }

    if (zoomDiagram != null) {
        ZoomableAssetViewerDialog(
            title = zoomDiagram!!.first,
            primaryAsset = zoomDiagram!!.second,
            onDismiss = { zoomDiagram = null }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = IvorySurface),
                border = BorderStroke(1.dp, SubtleBorder)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("新人双方生肖（自动避冲煞与女命当梁勾绞）", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                    Text("男方生肖", fontSize = 11.5.sp, color = MutedInk)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        ZodiacMatchEngine.ZODIACS.forEachIndexed { i, z ->
                            FilterChip(selected = maleIdx == i, onClick = { maleIdx = i }, label = { Text(z, fontSize = 12.sp) })
                        }
                    }
                    Text("女方生肖", fontSize = 11.5.sp, color = MutedInk)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        ZodiacMatchEngine.ZODIACS.forEachIndexed { i, z ->
                            FilterChip(selected = femaleIdx == i, onClick = { femaleIdx = i }, label = { Text(z, fontSize = 12.sp) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { zoomDiagram = "《玉匣记·嫁娶不将图》（p.160）" to "yuxiaji_pages/page_160.webp" },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                        ) { Text("原书嫁娶不将图", fontSize = 11.sp, maxLines = 1) }
                        OutlinedButton(
                            onClick = { zoomDiagram = "《玉匣记·嫁娶周堂图》（p.163）" to "yuxiaji_pages/page_163.webp" },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                        ) { Text("原书嫁娶周堂图", fontSize = 11.sp, maxLines = 1) }
                    }
                }
            }
        }

        item {
            DeepMarriageAutoColumn(
                maleZodiacIdx = maleIdx,
                femaleZodiacIdx = femaleIdx,
                currentCalendar = cal,
                onInspectDateOnBoard = onInspectDateOnBoard,
                onAskAi = onAskAi
            )
        }
    }
}

// ==================== 4. 婚嫁深层自动算日组件（禁婚年 / 翁姑禁忌 / 周堂图 / 60天不将吉日） ====================

@Composable
fun DeepMarriageAutoColumn(
    maleZodiacIdx: Int,
    femaleZodiacIdx: Int,
    currentCalendar: CalendarSnapshot,
    onInspectDateOnBoard: (LocalDate) -> Unit = {},
    onAskAi: ((String) -> Unit)? = null
) {
    // Use lunar year so Jan–Spring Festival stays aligned with the current Chinese year!
    var targetYear by remember(currentCalendar.lunarDate.year) { mutableIntStateOf(currentCalendar.lunarDate.year) }
    val initialBig = remember(currentCalendar.lunarDate.year, currentCalendar.lunarDate.month) {
        LunarCalendar.isBigLunarMonth(currentCalendar.lunarDate.year, currentCalendar.lunarDate.month)
    }
    var zhouTangBigMonth by remember(initialBig) { mutableStateOf(initialBig) }
    var zhouTangDay by remember(currentCalendar.lunarDate.day, initialBig) {
        mutableIntStateOf(currentCalendar.lunarDate.day.coerceIn(1, if (initialBig) 30 else 29))
    }
    val maxZtDay = if (zhouTangBigMonth) 30 else 29

    val yearAudit = remember(targetYear, maleZodiacIdx, femaleZodiacIdx) {
        DeepMarriageEngine.auditProhibitedYear(targetYear, maleZodiacIdx, femaleZodiacIdx)
    }
    val ztInfo = remember(zhouTangDay, zhouTangBigMonth) {
        DeepMarriageEngine.zhouTangForDay(zhouTangDay.coerceIn(1, maxZtDay), zhouTangBigMonth)
    }
    val buJiangDays = remember(maleZodiacIdx, femaleZodiacIdx, currentCalendar.effectiveDate) {
        DeepMarriageEngine.findBuJiangDays(maleZodiacIdx, femaleZodiacIdx, currentCalendar.effectiveDate, scanDays = 60, limit = 10)
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // 1. Prohibited years & Parent-in-law taboo
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = IvorySurface),
            border = BorderStroke(1.dp, SubtleBorder)
        ) {
            Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("禁婚年与翁姑天罡河魁（卷三 p.158-162 · 农历岁次）", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                YearInputStepper(
                    year = targetYear,
                    minYear = 1950,
                    maxYear = 2100,
                    suffixText = "年",
                    onYearChange = { targetYear = it }
                )
                Text(
                    text = yearAudit.maleRuleText,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = if (yearAudit.maleProhibited) CrimsonBad else JadeGood
                )
                Text(
                    text = yearAudit.femaleRuleText,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = if (yearAudit.femaleProhibited) CrimsonBad else JadeGood
                )
                HorizontalDivider(color = SubtleBorder)
                Text("翁姑天罡河魁：${yearAudit.parentInLawTabooText}", fontSize = 11.5.sp, lineHeight = 16.5.sp, color = InkText)
                Text("当梁勾绞避忌：${yearAudit.dangLiangGouJiaoDays}", fontSize = 11.5.sp, lineHeight = 16.5.sp, color = MutedInk)
            }
        }

        // 2. Interactive 《嫁娶周堂图》 8-palace daily wheel (exact 29/30 clamping)
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = if (ztInfo.isAuspicious) JadeBg else GoldBg),
            border = BorderStroke(1.dp, if (ztInfo.isAuspicious) JadeGood.copy(alpha = 0.4f) else GoldAccent.copy(alpha = 0.4f))
        ) {
            Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("《嫁娶周堂图》逐日查表（卷三 p.163）", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                // Stacked cleanly into 2 spacious rows — zero horizontal crushing!
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = zhouTangBigMonth,
                        onClick = { zhouTangBigMonth = true },
                        label = { Text("大月 (30天)", fontSize = 12.sp) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = !zhouTangBigMonth,
                        onClick = {
                            zhouTangBigMonth = false
                            if (zhouTangDay > 29) zhouTangDay = 29
                        },
                        label = { Text("小月 (29天)", fontSize = 12.sp) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CompactStepButton(
                        label = "-5日",
                        onClick = { zhouTangDay = ((zhouTangDay - 6 + maxZtDay) % maxZtDay) + 1 }
                    )
                    CompactStepButton(
                        label = "-1日",
                        onClick = { zhouTangDay = if (zhouTangDay > 1) zhouTangDay - 1 else maxZtDay }
                    )
                    Surface(
                        modifier = Modifier.weight(1f).height(38.dp),
                        shape = RoundedCornerShape(9.dp),
                        color = IvorySurface,
                        border = BorderStroke(1.dp, SubtleBorder)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "农历${LunarCalendar.formatLunarDay(zhouTangDay.coerceIn(1, maxZtDay))}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkText,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                    CompactStepButton(
                        label = "+1日",
                        onClick = { zhouTangDay = if (zhouTangDay < maxZtDay) zhouTangDay + 1 else 1 }
                    )
                    CompactStepButton(
                        label = "+5日",
                        onClick = { zhouTangDay = ((zhouTangDay + 4) % maxZtDay) + 1 }
                    )
                }
                Text(
                    text = ztInfo.verdictText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (ztInfo.isAuspicious) JadeGood else CrimsonBad
                )
                Text("原诀：大月从夫向姑顺数，小月从妇向灶逆数；遇堂、厨、灶、弟四位大吉。", fontSize = 11.sp, color = MutedInk)
            }
        }

        // 3. Auto-filtered next 60 days 《嫁娶不将图》吉日
        Text(
            text = "未来 60 天《嫁娶不将图》自动精选吉日（男${ZodiacMatchEngine.ZODIACS[maleZodiacIdx]} × 女${ZodiacMatchEngine.ZODIACS[femaleZodiacIdx]}）",
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            color = VermilionPrimary
        )

        if (buJiangDays.isEmpty()) {
            Text("未来 60 天内同时避开月厌/厌对/当梁勾绞/新人冲煞的高分不将日较少，可结合双方八字再放宽筛选。", fontSize = 12.sp, color = MutedInk)
        } else {
            buJiangDays.forEach { c ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = IvorySurface,
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${c.solarDateText} ${c.weekdayText}", fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = InkText)
                            Surface(shape = RoundedCornerShape(6.dp), color = JadeBg) {
                                Text(
                                    text = "不将 ${c.score} 分",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = JadeGood,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text("${c.lunarShortText} · ${c.dayGanZhi}日 · ${c.jianChuName}日 · 周堂「${c.zhouTangPalace}」", fontSize = 12.sp, color = VermilionPrimary)
                        Text("合吉依据：${c.highlights.joinToString("；")}", fontSize = 11.sp, lineHeight = 16.sp, color = MutedInk)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "首页看该日12时辰全盘 ›",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = JadeGood,
                                modifier = Modifier.clickable { onInspectDateOnBoard(c.solarDate) }
                            )
                            if (onAskAi != null) {
                                Text(
                                    text = "让 AI 细算迎亲吉时 ›",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = VermilionPrimary,
                                    modifier = Modifier.clickable {
                                        onAskAi("男属${ZodiacMatchEngine.ZODIACS[maleZodiacIdx]}、女属${ZodiacMatchEngine.ZODIACS[femaleZodiacIdx]}，打算在 ${c.solarDateText}（${c.lunarShortText} ${c.dayGanZhi}日）办婚嫁喜事，请结合《玉匣记》不将与周堂帮我们细算当日迎亲吉时与注意事项。")
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
