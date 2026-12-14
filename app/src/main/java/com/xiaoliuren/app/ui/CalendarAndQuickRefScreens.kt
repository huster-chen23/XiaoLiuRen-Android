package com.xiaoliuren.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaoliuren.app.ai.SavedDivinationRecord
import com.xiaoliuren.app.core.CalendarSnapshot
import com.xiaoliuren.app.core.GanZhiAndMonthlySpiritsCatalog
import com.xiaoliuren.app.core.LateZiRule
import com.xiaoliuren.app.core.LunarCalendar
import com.xiaoliuren.app.core.YuXiaJiEngine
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
import com.xiaoliuren.app.ui.theme.PaperBackground
import com.xiaoliuren.app.ui.theme.SoftCardBg
import com.xiaoliuren.app.ui.theme.SubtleBorder
import com.xiaoliuren.app.ui.theme.VermilionPrimary
import java.time.LocalDate
import java.time.YearMonth

// ==================== 1. 首页交互式月历弹窗（含农历 + 黄道绿点 / 忌日红点） ====================

@Composable
fun MonthCalendarPickerDialog(
    selectedDate: LocalDate,
    onSelectDate: (LocalDate) -> Unit,
    onDismiss: () -> Unit
) {
    var displayMonth by remember(selectedDate) { mutableStateOf(YearMonth.from(selectedDate)) }
    val today = remember { LocalDate.now() }

    val dayCells = remember(displayMonth) {
        val firstOfMonth = displayMonth.atDay(1)
        // Sunday = 0 .. Saturday = 6
        val leadBlanks = firstOfMonth.dayOfWeek.value % 7
        val totalDays = displayMonth.lengthOfMonth()
        val list = mutableListOf<LocalDate?>()
        repeat(leadBlanks) { list.add(null) }
        for (d in 1..totalDays) {
            list.add(displayMonth.atDay(d))
        }
        while (list.size % 7 != 0) list.add(null)
        list
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PaperBackground,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { displayMonth = displayMonth.minusMonths(1) }) {
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = "上个月", tint = InkText)
                }
                Text(
                    text = "${displayMonth.year}年${displayMonth.monthValue}月",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = VermilionPrimary
                )
                IconButton(onClick = { displayMonth = displayMonth.plusMonths(1) }) {
                    Icon(Icons.Rounded.ChevronRight, contentDescription = "下个月", tint = InkText)
                }
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Weekday header
                Row(modifier = Modifier.fillMaxWidth()) {
                    listOf("日", "一", "二", "三", "四", "五", "六").forEach { w ->
                        Text(
                            text = w,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MutedInk,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))

                // Weeks grid
                dayCells.chunked(7).forEach { week ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp)
                    ) {
                        week.forEach { date ->
                            if (date == null) {
                                Spacer(modifier = Modifier.weight(1f))
                            } else {
                                val snap = remember(date) {
                                    LunarCalendar.snapshot(date.atTime(12, 0), LateZiRule.MODERN_00)
                                }
                                val yxj = remember(date) { YuXiaJiEngine.evaluate(snap) }
                                val isSel = date == selectedDate
                                val isToday = date == today
                                val hasMajorTaboo = yxj.tabooWarnings.any {
                                    it.contains("杨公忌") || it.contains("月忌日") || it.contains("十恶大败")
                                }
                                val lunarLabel = if (snap.lunarDate.day == 1) snap.lunarDate.monthText else snap.lunarDate.dayText

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            when {
                                                isSel -> VermilionPrimary
                                                isToday -> GoldBg
                                                else -> Color.Transparent
                                            }
                                        )
                                        .clickable { onSelectDate(date) }
                                        .padding(vertical = 5.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = date.dayOfMonth.toString(),
                                        fontSize = 13.sp,
                                        fontWeight = if (isSel || isToday) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSel) Color.White else InkText
                                    )
                                    Text(
                                        text = lunarLabel,
                                        fontSize = 9.sp,
                                        color = if (isSel) Color.White.copy(alpha = 0.9f) else MutedInk,
                                        maxLines = 1
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(4.5.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    isSel -> Color.White
                                                    hasMajorTaboo -> CrimsonBad
                                                    yxj.jianChu.isHuangDao -> JadeGood
                                                    else -> Color.Transparent
                                                }
                                            )
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(JadeGood))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("黄道吉日", fontSize = 10.5.sp, color = MutedInk)
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(CrimsonBad))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("杨公/月忌/大败慎日", fontSize = 10.5.sp, color = MutedInk)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSelectDate(today) }) {
                Text("跳回今天")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("关闭")
            }
        }
    )
}

// ==================== 2. 干支五行、逐月吉凶星与古法速查（全白话精解 + 零撞车网格排版 + 今日自动高亮） ====================

@Composable
fun GanZhiAndMonthlySpiritsPage(
    cal: CalendarSnapshot,
    onAskAi: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var tab by remember { mutableIntStateOf(0) } // 0=十干/十二支, 1=逐月吉凶星总表, 2=猫眼/金符/四柱古法
    var selectedMonth by remember(cal.lunarDate.month) { mutableIntStateOf(cal.lunarDate.month) }
    var showBasicGuide by remember { mutableStateOf(false) }

    val todayStem = cal.dayGanZhi.stem
    val todayBranch = cal.dayGanZhi.branch
    val todayStemInfo = remember(todayStem) {
        GanZhiAndMonthlySpiritsCatalog.TEN_STEMS.firstOrNull { it.stem == todayStem }
    }
    val todayBranchInfo = remember(todayBranch) {
        GanZhiAndMonthlySpiritsCatalog.TWELVE_BRANCHES.firstOrNull { it.branch == todayBranch }
    }
    val todayJinFu = remember(cal.lunarDate.month, cal.dayGanZhi.index) {
        YuXiaJiEngine.jinFuNineStar(cal.lunarDate.month, cal.dayGanZhi.index)
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Clean 3-segment tab bar (never clips or wraps)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("十干/十二支", "逐月吉凶星", "古法秘诀").forEachIndexed { idx, label ->
                val sel = tab == idx
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .clickable { tab = idx },
                    shape = RoundedCornerShape(10.dp),
                    color = if (sel) VermilionPrimary else IvorySurface,
                    border = BorderStroke(1.dp, if (sel) VermilionPrimary else SubtleBorder)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                            color = if (sel) Color.White else InkText,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            when (tab) {
                0 -> {
                    // Hero card explaining TODAY's Four Pillars & Day Stem/Branch
                    item {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = GoldBg),
                            border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.45f))
                        ) {
                            Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text("当前时刻四柱与今日干支解析", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                                Text(cal.fourPillarsText, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = InkText)
                                Text(
                                    text = "今日日柱「${cal.dayGanZhi.text}」（纳音：${cal.dayGanZhi.naYin}）：" +
                                        "天干属${todayStemInfo?.yinYangElement.orEmpty()}（${todayStemInfo?.combinesWith.orEmpty()}），" +
                                        "地支属${todayBranchInfo?.zodiac.orEmpty()}（${todayBranchInfo?.sixHarmony.orEmpty()} · ${todayBranchInfo?.clash.orEmpty()}）。",
                                    fontSize = 11.5.sp,
                                    lineHeight = 17.sp,
                                    color = InkText
                                )
                            }
                        }
                    }

                    // Authentic Five-Element & GanZhi Woodblock Diagrams (五行相生相克图 / 天干地支五行图 / 三合六合相穿 / 十干十二支插图)
                    item {
                        BookDiagramStripCard(
                            headerTitle = "原书五行与干支木刻古图",
                            items = listOf(
                                Triple("五行相生相克图", "yuxiaji_pages/page_141.webp", "卷三第141页：经典圆环《五行相生图》与五角星《五行相克图》双全图。"),
                                Triple("天干地支五行图", "yuxiaji_pages/page_140.webp", "卷三第140页：十天干五方配图与十二地支五行圆盘原图。"),
                                Triple("相穿与三合图", "yuxiaji_pages/page_154.webp", "卷三第154页：地支相穿(六害)连线图与地支三合局古图。"),
                                Triple("地支六合图", "yuxiaji_pages/page_155.webp", "卷三第155页：地支六合图与年上起月/日上起时口诀。"),
                                Triple("十干论插图", "yuxiaji_pages/page_142.webp", "卷三第142页：甲木/乙木古风木刻插画（全套5页见全书图谱馆）。"),
                                Triple("十二支论插图", "yuxiaji_pages/page_147.webp", "卷三第147页：子水/丑土古风木刻插画（全套6页见全书图谱馆）。")
                            )
                        )
                    }

                    // Expandable Beginner Guide for 五合/六合/三合/六冲/六害
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showBasicGuide = !showBasicGuide },
                            shape = RoundedCornerShape(12.dp),
                            color = SoftCardBg,
                            border = BorderStroke(1.dp, SubtleBorder)
                        ) {
                            Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("💡 新手速懂：什么是五合 / 六合 / 三合 / 六冲 / 六害？", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary, modifier = Modifier.weight(1f))
                                    Text(if (showBasicGuide) "收起 ▲" else "展开看白话 ▼", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = JadeGood)
                                }
                                if (showBasicGuide) {
                                    HorizontalDivider(color = SubtleBorder)
                                    Text("• 天干五合：甲己/乙庚/丙辛/丁壬/戊癸两两相合，象征合作互补、气场融洽。", fontSize = 11.5.sp, lineHeight = 16.5.sp, color = InkText)
                                    Text("• 地支六合：如子丑合、寅亥合，表示一对一默契极佳，择日逢本人六合日主贵人助力。", fontSize = 11.5.sp, lineHeight = 16.5.sp, color = InkText)
                                    Text("• 地支三合：如申子辰(水)、寅午戌(火)、巳酉丑(金)、亥卯未(木)，主团队同频、事半功倍。", fontSize = 11.5.sp, lineHeight = 16.5.sp, color = InkText)
                                    Text("• 地支六冲：相差 6 位的对冲（如子午冲/鼠马冲），黄历「冲煞」即指此，重要大事尽量避开冲自己属相的日子。", fontSize = 11.5.sp, lineHeight = 16.5.sp, color = InkText)
                                    Text("• 地支六害（穿心害）：传统配婚提醒易生小误会，日常多坦诚沟通即可化解。", fontSize = 11.5.sp, lineHeight = 16.5.sp, color = InkText)
                                }
                            }
                        }
                    }

                    item {
                        Text("一、十天干五行与五合（卷三 p.140-146 · 已高亮今日天干）", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                    }

                    items(GanZhiAndMonthlySpiritsCatalog.TEN_STEMS) { st ->
                        val isToday = st.stem == todayStem
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = if (isToday) HighlightRowBg else IvorySurface,
                            border = BorderStroke(if (isToday) 1.3.dp else 1.dp, if (isToday) VermilionPrimary else SubtleBorder)
                        ) {
                            Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(shape = RoundedCornerShape(8.dp), color = if (isToday) VermilionPrimary else GoldBg) {
                                        Text(
                                            text = st.stem,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isToday) Color.White else VermilionPrimary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${st.yinYangElement} · ${st.directionSeason}" + if (isToday) "  ⬅ 今日天干" else "",
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = InkText
                                        )
                                        Text("天干五合：${st.combinesWith}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = JadeGood)
                                    }
                                }
                                Text("象意解读：${st.classicNote}", fontSize = 12.sp, lineHeight = 17.5.sp, color = MutedInk)
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("二、十二地支生肖冲合害全表（卷三 p.147-155 · 已高亮今日地支）", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                    }

                    items(GanZhiAndMonthlySpiritsCatalog.TWELVE_BRANCHES) { br ->
                        val isToday = br.branch == todayBranch
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = if (isToday) HighlightRowBg else IvorySurface,
                            border = BorderStroke(if (isToday) 1.3.dp else 1.dp, if (isToday) VermilionPrimary else SubtleBorder)
                        ) {
                            Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(shape = RoundedCornerShape(8.dp), color = if (isToday) VermilionPrimary else GoldBg) {
                                        Text(
                                            text = "${br.branch}·${br.zodiac}",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isToday) Color.White else VermilionPrimary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${br.yinYangElement} · ${br.monthAndHour}" + if (isToday) "  ⬅ 今日地支" else "",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = InkText
                                        )
                                    }
                                }
                                // Clean 2x2 structured pills — zero horizontal text collision
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Surface(modifier = Modifier.weight(1f), shape = RoundedCornerShape(7.dp), color = JadeBg) {
                                        Text("吉 · ${br.sixHarmony}", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = JadeGood, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                                    }
                                    Surface(modifier = Modifier.weight(1f), shape = RoundedCornerShape(7.dp), color = JadeBg) {
                                        Text("吉 · ${br.threeHarmony}", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = JadeGood, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                                    }
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Surface(modifier = Modifier.weight(1f), shape = RoundedCornerShape(7.dp), color = CrimsonBg) {
                                        Text("避 · ${br.clash}", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = CrimsonBad, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                                    }
                                    Surface(modifier = Modifier.weight(1f), shape = RoundedCornerShape(7.dp), color = CrimsonBg) {
                                        Text("慎 · ${br.sixHarm}", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = CrimsonBad, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // Month selector auto-located to current lunar month
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "已自动定位当前农历「${cal.lunarDate.monthText}」（可横滑切换任意月份查看）",
                                fontSize = 11.sp,
                                color = MutedInk
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                GanZhiAndMonthlySpiritsCatalog.MONTHLY_SPIRITS.forEach { ms ->
                                    val isCurMonth = ms.monthNumber == cal.lunarDate.month
                                    FilterChip(
                                        selected = selectedMonth == ms.monthNumber,
                                        onClick = { selectedMonth = ms.monthNumber },
                                        label = {
                                            Text(
                                                text = if (isCurMonth) "${ms.monthName}(今)" else ms.monthName,
                                                fontSize = 11.5.sp
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }

                    val curMs = GanZhiAndMonthlySpiritsCatalog.MONTHLY_SPIRITS[(selectedMonth - 1).coerceIn(0, 11)]
                    val isViewingCurrentMonth = curMs.monthNumber == cal.lunarDate.month

                    // Today live hit summary when viewing current month
                    if (isViewingCurrentMonth) {
                        val todayHitsGood = buildList {
                            val tdKey = curMs.tianDe.removeSuffix("日")
                            val ydKey = curMs.yueDe.removeSuffix("日")
                            val txKey = curMs.tianXi.removeSuffix("日")
                            val ycKey = curMs.yueCai.removeSuffix("日")
                            if (todayStem == tdKey || todayBranch == tdKey) add("天德吉日")
                            if (todayStem == ydKey) add("月德吉日")
                            if (todayBranch == txKey) add("天喜吉日")
                            if (todayBranch == ycKey) add("月财吉日")
                        }
                        val todayHitsBad = buildList {
                            if (todayBranch == curMs.xiaoHongSha.removeSuffix("日")) add("小红砂日")
                            if (todayBranch == curMs.tianZei.removeSuffix("日")) add("天贼日")
                            if (cal.lunarDate.dayText == curMs.wangWangDay) add("往亡忌日")
                        }
                        item {
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = GoldBg),
                                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f))
                            ) {
                                Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text("今日（${cal.lunarDate.shortText} · ${cal.dayGanZhi.text}日）本月月星核验", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                                    val verdict = when {
                                        todayHitsGood.isNotEmpty() && todayHitsBad.isEmpty() ->
                                            "✅ 大吉！今日恰好命中本月「${todayHitsGood.joinToString("、")}」，且未犯本月核心月煞。"
                                        todayHitsGood.isNotEmpty() && todayHitsBad.isNotEmpty() ->
                                            "⚖️ 吉凶并见：今日逢「${todayHitsGood.joinToString("、")}」可制化「${todayHitsBad.joinToString("、")}」，常规事务稳步可行。"
                                        todayHitsBad.isNotEmpty() ->
                                            "⚠️ 今日命中本月「${todayHitsBad.joinToString("、")}」，重大出行/动土/签约建议错开或选黄道吉时。"
                                        else ->
                                            "✨ 今日未犯本月小红砂、天贼与往亡，整体清净平稳，可直接按小六壬吉时行事。"
                                    }
                                    Text(verdict, fontSize = 12.sp, lineHeight = 17.5.sp, color = InkText)
                                }
                            }
                        }
                    }

                    // Detailed 8-star card WITH plain-language explanation for EVERY single star!
                    item {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = IvorySurface),
                            border = BorderStroke(1.2.dp, VermilionPrimary.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "${curMs.monthName}（月建：${curMs.monthBuild}）逐月八大吉凶星详解",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VermilionPrimary
                                )

                                val starValues = listOf(
                                    curMs.tianDe, curMs.yueDe, curMs.tianXi, curMs.yueCai,
                                    curMs.xiaoHongSha, curMs.tianZei, "农历${curMs.wangWangDay}", curMs.tianFanDiFu
                                )

                                Text("一、本月四大核心吉星（择日优先选）", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = JadeGood)
                                for (i in 0 until 4) {
                                    val (name, _, desc) = GanZhiAndMonthlySpiritsCatalog.MONTHLY_STAR_EXPLANATIONS[i]
                                    Surface(shape = RoundedCornerShape(9.dp), color = JadeBg) {
                                        Column(modifier = Modifier.fillMaxWidth().padding(9.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                Text(name, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = JadeGood)
                                                Surface(shape = RoundedCornerShape(5.dp), color = JadeGood) {
                                                    Text(starValues[i], fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp))
                                                }
                                            }
                                            Text(desc, fontSize = 11.sp, lineHeight = 16.sp, color = InkText)
                                        }
                                    }
                                }

                                HorizontalDivider(color = SubtleBorder)
                                Text("二、本月四大核心月煞（办大事宜避开）", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CrimsonBad)
                                for (i in 4 until 8) {
                                    val (name, _, desc) = GanZhiAndMonthlySpiritsCatalog.MONTHLY_STAR_EXPLANATIONS[i]
                                    Surface(shape = RoundedCornerShape(9.dp), color = CrimsonBg) {
                                        Column(modifier = Modifier.fillMaxWidth().padding(9.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                Text(name, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = CrimsonBad)
                                                Surface(shape = RoundedCornerShape(5.dp), color = CrimsonBad) {
                                                    Text(starValues[i], fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp))
                                                }
                                            }
                                            Text(desc, fontSize = 11.sp, lineHeight = 16.sp, color = InkText)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        BookDiagramStripCard(
                            headerTitle = "原书逐月吉凶星总图",
                            items = listOf(
                                Triple("逐月吉星总图", "yuxiaji_pages/page_079.webp", "卷一第79页：十二个月天德、月德、天喜、天富、天医、天马、地财吉星总表。"),
                                Triple("逐月凶星总图", "yuxiaji_pages/page_082.webp", "卷一第82页：十二个月天罡、天狱、月建转杀、天火、地火凶星总表。"),
                                Triple("赤口空亡总表", "yuxiaji_pages/page_093.webp", "卷二第93页：逐月赤口日、大小空亡日、天贼日古本总表。")
                            )
                        )
                    }

                    item {
                        Text("全年十二月速查总览（点击任意月份展开详解）", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                    }
                    items(GanZhiAndMonthlySpiritsCatalog.MONTHLY_SPIRITS) { m ->
                        val sel = m.monthNumber == selectedMonth
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedMonth = m.monthNumber },
                            shape = RoundedCornerShape(11.dp),
                            color = if (sel) HighlightRowBg else IvorySurface,
                            border = BorderStroke(1.dp, if (sel) VermilionPrimary else SubtleBorder)
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${m.monthName}（${m.monthBuild}）", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (sel) VermilionPrimary else InkText)
                                    Text(if (m.monthNumber == cal.lunarDate.month) "当前月 ⬅" else "点击看详解 ›", fontSize = 10.5.sp, color = JadeGood, fontWeight = FontWeight.SemiBold)
                                }
                                Text("吉：天德${m.tianDe} ｜ 月德${m.yueDe} ｜ 天喜${m.tianXi} ｜ 月财${m.yueCai}", fontSize = 11.5.sp, color = JadeGood)
                                Text("避：小红砂${m.xiaoHongSha} ｜ 天贼${m.tianZei} ｜ 往亡${m.wangWangDay} ｜ 翻覆${m.tianFanDiFu}", fontSize = 11.sp, color = MutedInk)
                            }
                        }
                    }
                }

                else -> {
                    // Tab 2: Interactive Cat-Eye Shichen + Complete JinFu 9-Star Table + Four Pillars Derivation
                    item {
                        val curB = cal.shichen.branch
                        val catShape = when (curB) {
                            "子", "午", "卯", "酉" -> "一条细线（子午卯酉一条线）"
                            "寅", "申", "巳", "亥" -> "正圆如镜（寅申巳亥圆如镜）"
                            else -> "椭圆枣核（辰戌丑未枣核形）"
                        }
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = GoldBg),
                            border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.45f))
                        ) {
                            Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text("交互速查 · 《猫眼定时辰歌》（卷一 p.74）", fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                                Text("当前「${cal.shichen.name}（${cal.shichen.rangeText}）」猫瞳形态：$catShape", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InkText)
                                HorizontalDivider(color = SubtleBorder)
                                Text("• 子/午/卯/酉时：瞳孔收成一条细线（中午强光最细）", fontSize = 11.5.sp, color = InkText)
                                Text("• 寅/申/巳/亥时：瞳孔呈满月圆镜状", fontSize = 11.5.sp, color = InkText)
                                Text("• 辰/戌/丑/未时：瞳孔呈枣核椭圆形", fontSize = 11.5.sp, color = InkText)
                                Text("💡 原理解释：古人无钟表，借猫咪瞳孔随日照强弱规律缩放的特征粗判时辰。", fontSize = 11.sp, color = MutedInk)
                            }
                        }
                    }

                    item {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = IvorySurface),
                            border = BorderStroke(1.dp, SubtleBorder)
                        ) {
                            Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("《金符经·九星值日》完整 9 星对照（卷一 p.76）", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                                Text(
                                    text = "今日（${cal.lunarDate.monthText} · ${cal.dayGanZhi.text}日）值日金符星：「${todayJinFu.name}」（${if (todayJinFu.isAuspicious) "大吉星" else "宜慎星"}）",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (todayJinFu.isAuspicious) JadeGood else CrimsonBad
                                )
                                HorizontalDivider(color = SubtleBorder)
                                GanZhiAndMonthlySpiritsCatalog.JINFU_ALL_NINE_STARS.forEach { (name, good, desc) ->
                                    val isTodayStar = name == todayJinFu.name
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(8.dp),
                                        color = when {
                                            isTodayStar -> HighlightRowBg
                                            good -> JadeBg
                                            else -> SoftCardBg
                                        },
                                        border = if (isTodayStar) BorderStroke(1.dp, VermilionPrimary) else null
                                    ) {
                                        Column(modifier = Modifier.padding(8.dp)) {
                                            Text(
                                                text = "$name（${if (good) "吉星" else "慎星"}）" + if (isTodayStar) "  ⬅ 今日值日" else "",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (good) JadeGood else CrimsonBad
                                            )
                                            Text(desc, fontSize = 11.sp, lineHeight = 16.sp, color = InkText)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        BookDiagramStripCard(
                            headerTitle = "原书五行与天文古图",
                            items = listOf(
                                Triple("五行相生相克图", "yuxiaji_pages/page_141.webp", "卷三第141页：五行相生圆环与五行相克五角星原书古图。"),
                                Triple("定太阳出没图", "yuxiaji_pages/page_075.webp", "卷一第75页：古本十二月昼夜日影出没圆盘天文图。"),
                                Triple("许真君圣像", "yuxiaji_pages/page_018.webp", "卷一第18页：东晋许逊真君开卷木刻圣像。")
                            )
                        )
                    }

                    items(GanZhiAndMonthlySpiritsCatalog.CLASSIC_MINI_GUIDES.drop(1)) { (title, body) ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = IvorySurface),
                            border = BorderStroke(1.dp, SubtleBorder)
                        ) {
                            Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                                HorizontalDivider(color = SubtleBorder)
                                Text(body, fontSize = 12.sp, lineHeight = 19.sp, color = InkText)
                            }
                        }
                    }

                    item {
                        OutlinedButton(
                            onClick = {
                                onAskAi("请结合我当前时刻四柱「${cal.fourPillarsText}」、今日金符星「${todayJinFu.name}」与本月逐月吉凶星，用通俗白话给我讲讲干支五行和今日怎么顺势而为。")
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("让 AI 结合今日干支五行给白话讲解", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

// ==================== 3. 卦例历史与复盘本（持久化 + 状态筛选 + 搜索 + 删除二次确认） ====================

@Composable
fun DivinationNotebookPage(
    records: List<SavedDivinationRecord>,
    onUpdateVerification: (String, String, String) -> Unit,
    onDelete: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var editingRecord by remember { mutableStateOf<SavedDivinationRecord?>(null) }
    var pendingDeleteRecord by remember { mutableStateOf<SavedDivinationRecord?>(null) }
    var statusFilter by remember { mutableStateOf("全部") }
    var searchQuery by remember { mutableStateOf("") }

    if (pendingDeleteRecord != null) {
        val rec = pendingDeleteRecord!!
        AlertDialog(
            onDismissRequest = { pendingDeleteRecord = null },
            containerColor = IvorySurface,
            title = { Text("确认删除这条卦例？", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = CrimsonBad) },
            text = {
                Text(
                    text = "${rec.methodLabel} · ${rec.createdAtText}\n${rec.question.ifBlank { rec.guaLu }}\n删除后不可恢复。",
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp,
                    color = InkText
                )
            },
            confirmButton = {
                Button(onClick = {
                    onDelete(rec.id)
                    pendingDeleteRecord = null
                }) { Text("确认删除") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteRecord = null }) { Text("取消") }
            }
        )
    }

    if (editingRecord != null) {
        val rec = editingRecord!!
        var status by remember(rec) { mutableStateOf(rec.verificationStatus) }
        var note by remember(rec) { mutableStateOf(rec.userNote) }
        AlertDialog(
            onDismissRequest = { editingRecord = null },
            containerColor = IvorySurface,
            title = { Text("复盘反馈标注", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("${rec.methodLabel} · ${rec.guaLu}", fontSize = 12.sp, color = MutedInk)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("待验", "已应验", "未应验").forEach { st ->
                            FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st, fontSize = 12.sp) })
                        }
                    }
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("事后复盘记录（选填）") },
                        placeholder = { Text("例如：第3天果然收到好消息...") },
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateVerification(rec.id, status, note.trim())
                    editingRecord = null
                }) { Text("保存复盘") }
            },
            dismissButton = {
                TextButton(onClick = { editingRecord = null }) { Text("取消") }
            }
        )
    }

    if (records.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize().padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("还没有保存过卦例", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = InkText)
                Text(
                    text = "在首页「今日排盘」点击「存复盘本」，或在「报数/自选起卦」点击「存复盘本」，即可永久保存在手机本地并记录日后是否应验。",
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = MutedInk,
                    textAlign = TextAlign.Center
                )
            }
        }
        return
    }

    val verifiedCount = records.count { it.verificationStatus == "已应验" }
    val filtered = remember(records, statusFilter, searchQuery) {
        val q = searchQuery.trim().lowercase()
        records.filter { rec ->
            val okStatus = statusFilter == "全部" || rec.verificationStatus == statusFilter
            val okQuery = q.isEmpty() ||
                rec.question.lowercase().contains(q) ||
                rec.guaLu.lowercase().contains(q) ||
                rec.methodLabel.lowercase().contains(q) ||
                rec.userNote.lowercase().contains(q) ||
                rec.verdict.lowercase().contains(q)
            okStatus && okQuery
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("搜已存卦例（如：面试、大安、速喜、复盘笔记）", fontSize = 12.sp) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = VermilionPrimary) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "清空", tint = MutedInk, modifier = Modifier.size(18.dp))
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(22.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = VermilionPrimary,
                unfocusedBorderColor = SubtleBorder,
                focusedContainerColor = IvorySurface,
                unfocusedContainerColor = IvorySurface
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("全部", "待验", "已应验", "未应验").forEach { st ->
                val cnt = if (st == "全部") records.size else records.count { it.verificationStatus == st }
                FilterChip(
                    selected = statusFilter == st,
                    onClick = { statusFilter = st },
                    label = { Text("$st($cnt)", fontSize = 11.5.sp) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Surface(shape = RoundedCornerShape(12.dp), color = GoldBg, border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f))) {
                    Text(
                        text = "本地已收藏 ${records.size} 条卦例（已应验 $verifiedCount 条） · 点击卡片即可更新复盘笔记",
                        fontSize = 11.5.sp,
                        color = InkText,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptySearchState(
                        query = searchQuery,
                        hint = "当前筛选条件下暂无卦例，点下方按钮可恢复显示全部。",
                        onClear = {
                            searchQuery = ""
                            statusFilter = "全部"
                        }
                    )
                }
            } else {
                items(filtered, key = { it.id }) { rec ->
                    val badgeColor = when (rec.verificationStatus) {
                        "已应验" -> JadeGood
                        "未应验" -> CrimsonBad
                        else -> GoldAccent
                    }
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { editingRecord = rec },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = IvorySurface),
                        border = BorderStroke(1.dp, SubtleBorder)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(rec.methodLabel, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                                    Text(rec.createdAtText, fontSize = 10.5.sp, color = MutedInk)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(shape = RoundedCornerShape(6.dp), color = badgeColor.copy(alpha = 0.14f)) {
                                        Text(
                                            text = rec.verificationStatus,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = badgeColor,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    IconButton(onClick = { pendingDeleteRecord = rec }, modifier = Modifier.size(32.dp)) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "删除", tint = MutedInk, modifier = Modifier.size(17.dp))
                                    }
                                }
                            }
                            if (rec.question.isNotBlank()) {
                                Text("所问：${rec.question}", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = InkText)
                            }
                            Text("卦路：${rec.guaLu}", fontSize = 12.sp, color = InkText)
                            Text("判词：${rec.verdict}", fontSize = 12.sp, color = MutedInk)
                            Text("应期：${rec.responseSummary}", fontSize = 11.sp, color = MutedInk)
                            if (rec.userNote.isNotBlank()) {
                                Surface(shape = RoundedCornerShape(6.dp), color = JadeBg) {
                                    Text("复盘笔记：${rec.userNote}", fontSize = 11.5.sp, color = InkText, modifier = Modifier.fillMaxWidth().padding(7.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
