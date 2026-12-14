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

// ==================== 2. 干支五行、逐月吉凶星与古法速查（第 5 项） ====================

@Composable
fun GanZhiAndMonthlySpiritsPage(
    cal: CalendarSnapshot,
    modifier: Modifier = Modifier
) {
    var tab by remember { mutableIntStateOf(0) } // 0=十干/十二支, 1=逐月吉凶星总表, 2=猫眼定时辰&金符经
    var selectedMonth by remember { mutableIntStateOf(cal.lunarDate.month) }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(selected = tab == 0, onClick = { tab = 0 }, label = { Text("十干/十二支论", fontSize = 12.sp) })
            FilterChip(selected = tab == 1, onClick = { tab = 1 }, label = { Text("逐月吉凶星总表", fontSize = 12.sp) })
            FilterChip(selected = tab == 2, onClick = { tab = 2 }, label = { Text("猫眼定时辰/金符经", fontSize = 12.sp) })
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            when (tab) {
                0 -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = GoldBg),
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(11.dp)) {
                                Text("当前时刻完整四柱（五虎遁/五鼠遁）", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(cal.fourPillarsText, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = InkText)
                            }
                        }
                    }
                    item {
                        Text("十天干论（卷三 p.140-146）", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                    }
                    items(GanZhiAndMonthlySpiritsCatalog.TEN_STEMS) { st ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = IvorySurface,
                            border = BorderStroke(1.dp, SubtleBorder)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${st.stem}（${st.yinYangElement} · ${st.directionSeason}）", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = InkText)
                                    Text(st.combinesWith, fontSize = 11.sp, color = JadeGood, fontWeight = FontWeight.SemiBold)
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(st.classicNote, fontSize = 11.5.sp, lineHeight = 16.sp, color = MutedInk)
                            }
                        }
                    }
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("十二地支冲合害全表（卷三 p.147-155）", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                    }
                    items(GanZhiAndMonthlySpiritsCatalog.TWELVE_BRANCHES) { br ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = IvorySurface,
                            border = BorderStroke(1.dp, SubtleBorder)
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${br.branch} · 属${br.zodiac}（${br.yinYangElement}）", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                                    Text(br.monthAndHour, fontSize = 11.sp, color = MutedInk)
                                }
                                Text("六合：${br.sixHarmony} ｜ 三合：${br.threeHarmony}", fontSize = 11.5.sp, color = JadeGood)
                                Text("相冲：${br.clash} ｜ 相害：${br.sixHarm}", fontSize = 11.5.sp, color = CrimsonBad)
                            }
                        }
                    }
                }
                1 -> {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            GanZhiAndMonthlySpiritsCatalog.MONTHLY_SPIRITS.forEach { ms ->
                                FilterChip(
                                    selected = selectedMonth == ms.monthNumber,
                                    onClick = { selectedMonth = ms.monthNumber },
                                    label = { Text(ms.monthName, fontSize = 11.5.sp) }
                                )
                            }
                        }
                    }
                    val curMs = GanZhiAndMonthlySpiritsCatalog.MONTHLY_SPIRITS[(selectedMonth - 1).coerceIn(0, 11)]
                    item {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = IvorySurface),
                            border = BorderStroke(1.2.dp, VermilionPrimary.copy(alpha = 0.45f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("${curMs.monthName}（月建：${curMs.monthBuild}）逐月吉凶星总览", fontSize = 15.5.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                                Surface(shape = RoundedCornerShape(8.dp), color = JadeBg) {
                                    Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text("本月核心吉星（宜择用）", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = JadeGood)
                                        Text("• 天德吉日：${curMs.tianDe} ｜ 月德吉日：${curMs.yueDe}", fontSize = 12.5.sp, color = InkText)
                                        Text("• 天喜吉日：${curMs.tianXi} ｜ 月财吉日：${curMs.yueCai}", fontSize = 12.5.sp, color = InkText)
                                    }
                                }
                                Surface(shape = RoundedCornerShape(8.dp), color = CrimsonBg) {
                                    Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text("本月核心凶煞（宜避忌）", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CrimsonBad)
                                        Text("• 小红砂日：${curMs.xiaoHongSha} ｜ 天贼日：${curMs.tianZei}", fontSize = 12.5.sp, color = InkText)
                                        Text("• 往亡忌日：农历${curMs.wangWangDay} ｜ 天翻地覆时：${curMs.tianFanDiFu}", fontSize = 12.5.sp, color = InkText)
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Text("全年十二月吉凶简表（卷一 p.79-87 & 卷二）", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                    }
                    items(GanZhiAndMonthlySpiritsCatalog.MONTHLY_SPIRITS) { m ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedMonth = m.monthNumber },
                            shape = RoundedCornerShape(10.dp),
                            color = if (m.monthNumber == selectedMonth) HighlightRowBg else IvorySurface,
                            border = BorderStroke(1.dp, if (m.monthNumber == selectedMonth) VermilionPrimary else SubtleBorder)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("${m.monthName}（${m.monthBuild}）：天德${m.tianDe} · 月德${m.yueDe} · 天喜${m.tianXi}", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = InkText)
                                Text("忌：小红砂${m.xiaoHongSha} · 天贼${m.tianZei} · 往亡${m.wangWangDay} · 翻覆${m.tianFanDiFu}", fontSize = 11.sp, color = MutedInk)
                            }
                        }
                    }
                }
                else -> {
                    items(GanZhiAndMonthlySpiritsCatalog.CLASSIC_MINI_GUIDES) { (title, body) ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = IvorySurface),
                            border = BorderStroke(1.dp, SubtleBorder)
                        ) {
                            Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(title, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                                HorizontalDivider(color = SubtleBorder)
                                Text(body, fontSize = 12.5.sp, lineHeight = 19.sp, color = InkText)
                            }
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
