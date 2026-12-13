package com.xiaoliuren.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaoliuren.app.core.AuspiciousDayFinder
import com.xiaoliuren.app.core.AuspiciousGoal
import com.xiaoliuren.app.core.CalendarSnapshot
import com.xiaoliuren.app.core.DimuJingCatalog
import com.xiaoliuren.app.core.FengShuiEngine
import com.xiaoliuren.app.core.NineStarsFateEngine
import com.xiaoliuren.app.core.SolarTermEngine
import com.xiaoliuren.app.core.SpecialOmenCatalog
import com.xiaoliuren.app.core.TalismanCatalog
import com.xiaoliuren.app.core.TalismanItem
import com.xiaoliuren.app.core.ZhouGongDreamCatalog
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
import com.xiaoliuren.app.ui.theme.PaperBackground
import com.xiaoliuren.app.ui.theme.SubtleBorder
import com.xiaoliuren.app.ui.theme.VermilionPrimary

enum class ToolboxModule(
    val title: String,
    val shortDesc: String,
    val icon: ImageVector,
    val tint: Color,
    val bg: Color
) {
    AUSPICIOUS_DAYS("专项选吉日", "12类大事择吉", Icons.Rounded.EventAvailable, JadeGood, JadeBg),
    NINE_STARS("九曜流年", "男女值年星君", Icons.Rounded.AutoAwesome, GoldAccent, GoldBg),
    DREAM_DICT("周公解梦", "原典梦兆速查", Icons.Rounded.Bedtime, Color(0xFF4F468E), Color(0xFFF0EFFA)),
    ZODIAC_MATCH("属相配婚", "冲合与大利月", Icons.Rounded.Favorite, VermilionPrimary, CrimsonBg),
    FENG_SHUI("阳宅九星", "八宅游年紫白", Icons.Rounded.Explore, Color(0xFF1F6E75), Color(0xFFEAF5F6)),
    SOLAR_TERMS("二十四节气", "七十二候养生", Icons.Rounded.Eco, Color(0xFF3E7342), Color(0xFFEEF6EE)),
    SPECIAL_OMENS("奇门杂占", "鸦鸣响卜相猫", Icons.Rounded.Psychology, Color(0xFF8C5B2B), Color(0xFFF8F2E8)),
    TALISMANS("道家符箓", "卷四符印图鉴", Icons.Rounded.Verified, Color(0xFFA83228), Color(0xFFFDF0EE)),
    DIMU_JING("地母经岁运", "六十甲子流年", Icons.AutoMirrored.Rounded.MenuBook, Color(0xFF3F4E5A), Color(0xFFEDF1F4))
}

/**
 * 3x3 colorful icon grid popup opened from the TopAppBar toolbox button.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolboxGridSheet(
    onSelectModule: (ToolboxModule) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PaperBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 24.dp)
        ) {
            Text(
                text = "《玉匣记》全能工具箱",
                style = MaterialTheme.typography.titleLarge,
                color = VermilionPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "全书四卷精华离线工具，点击小图标进入对应页面（内置 AI 也可自动调用学习）",
                fontSize = 11.5.sp,
                color = MutedInk
            )
            Spacer(modifier = Modifier.height(14.dp))

            val rows = ToolboxModule.entries.chunked(3)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { mod ->
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onSelectModule(mod) },
                                shape = RoundedCornerShape(14.dp),
                                color = IvorySurface,
                                border = BorderStroke(1.dp, SubtleBorder),
                                shadowElevation = 1.dp
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(mod.bg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = mod.icon,
                                            contentDescription = mod.title,
                                            tint = mod.tint,
                                            modifier = Modifier.size(23.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(7.dp))
                                    Text(
                                        text = mod.title,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InkText,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = mod.shortDesc,
                                        fontSize = 10.sp,
                                        color = MutedInk,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ToolboxDetailScreen(
    module: ToolboxModule,
    currentCalendar: CalendarSnapshot,
    modifier: Modifier = Modifier
) {
    when (module) {
        ToolboxModule.AUSPICIOUS_DAYS -> AuspiciousDaysPage(currentCalendar, modifier)
        ToolboxModule.NINE_STARS -> NineStarsPage(currentCalendar, modifier)
        ToolboxModule.DREAM_DICT -> DreamDictionaryPage(modifier)
        ToolboxModule.ZODIAC_MATCH -> ZodiacMatchPage(modifier)
        ToolboxModule.FENG_SHUI -> FengShuiPage(currentCalendar, modifier)
        ToolboxModule.SOLAR_TERMS -> SolarTermsPage(currentCalendar, modifier)
        ToolboxModule.SPECIAL_OMENS -> SpecialOmensPage(modifier)
        ToolboxModule.TALISMANS -> TalismansPage(modifier)
        ToolboxModule.DIMU_JING -> DimuJingPage(currentCalendar, modifier)
    }
}

// ---------- 1. 专项选吉日 ----------
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AuspiciousDaysPage(cal: CalendarSnapshot, modifier: Modifier) {
    var selectedGoal by remember { mutableStateOf(AuspiciousGoal.MOVE_HOUSE) }
    val candidates = remember(selectedGoal, cal.effectiveDate) {
        AuspiciousDayFinder.findBestDays(selectedGoal, cal.effectiveDate, scanDays = 30, limit = 10)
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
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("选择要办的事情（自动扫描未来 30 天）", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        AuspiciousGoal.entries.forEach { goal ->
                            FilterChip(
                                selected = selectedGoal == goal,
                                onClick = { selectedGoal = goal },
                                label = { Text(goal.title, fontSize = 12.sp) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "原典依据：${selectedGoal.classicName}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = InkText
                    )
                    Text(
                        text = "白话提示：${selectedGoal.plainTip}",
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        color = MutedInk
                    )
                }
            }
        }

        if (candidates.isEmpty()) {
            item {
                Text("未来 30 天内无高分吉日，建议结合当日吉时稳妥推进。", fontSize = 13.sp, color = MutedInk)
            }
        } else {
            items(candidates) { item ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = IvorySurface,
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${item.solarDateText} ${item.weekdayText}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkText
                            )
                            Surface(shape = RoundedCornerShape(6.dp), color = JadeBg) {
                                Text(
                                    text = "吉度 ${item.score} 分",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = JadeGood,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "${item.lunarShortText} · ${item.dayGanZhi}日 · ${item.jianChuName}日 · 小六壬日宫「${item.xiaoLiuRenDayPalace}」",
                            fontSize = 12.sp,
                            color = VermilionPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "推荐理由：${item.reasons.joinToString("；")}",
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            color = MutedInk
                        )
                    }
                }
            }
        }
    }
}

// ---------- 2. 九曜星君流年命限 ----------
@Composable
private fun NineStarsPage(cal: CalendarSnapshot, modifier: Modifier) {
    var birthYear by remember { mutableIntStateOf(1998) }
    var isMale by remember { mutableStateOf(true) }
    val result = remember(birthYear, isMale, cal.effectiveDate.year) {
        NineStarsFateEngine.calculate(birthYear, isMale, cal.effectiveDate.year)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = IvorySurface),
                border = BorderStroke(1.dp, SubtleBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("设置出生年份与性别（按传统虚岁推算）", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = isMale, onClick = { isMale = true }, label = { Text("男命") })
                            FilterChip(selected = !isMale, onClick = { isMale = false }, label = { Text("女命") })
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(onClick = { if (birthYear > 1930) birthYear-- }, contentPadding = PaddingValues(horizontal = 10.dp)) {
                                Text("-1年")
                            }
                            Text("${birthYear}年", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = InkText)
                            OutlinedButton(onClick = { if (birthYear < cal.effectiveDate.year) birthYear++ }, contentPadding = PaddingValues(horizontal = 10.dp)) {
                                Text("+1年")
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(1985, 1990, 1995, 1998, 2000, 2002, 2005).forEach { y ->
                            FilterChip(
                                selected = birthYear == y,
                                onClick = { birthYear = y },
                                label = { Text("${y}年", fontSize = 11.5.sp) }
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = GoldBg),
                border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${result.targetYear}年值年：${result.star.name}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = VermilionPrimary
                        )
                        Surface(shape = RoundedCornerShape(6.dp), color = IvorySurface) {
                            Text(
                                text = result.star.level,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldAccent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(
                        text = "${if (result.isMale) "男命" else "女命"} · ${result.birthYear}年生 · 虚岁 ${result.virtualAge} 岁 · ${result.star.alias}",
                        fontSize = 12.sp,
                        color = MutedInk
                    )
                    HorizontalDivider(color = SubtleBorder)
                    Text(text = "原典诗诀：${result.star.poem}", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = InkText)
                    Text(text = "原书断语：${result.star.originalSummary}（${result.star.descendDay}）", fontSize = 12.sp, color = InkText.copy(alpha = 0.85f))
                    Text(
                        text = "💡 现代流年建议：${result.star.plainAdvice}",
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = MutedInk
                    )
                }
            }
        }
    }
}

// ---------- 3. 周公解梦全书 ----------
@Composable
private fun DreamDictionaryPage(modifier: Modifier) {
    var query by remember { mutableStateOf("") }
    var selectedCat by remember { mutableStateOf("全部") }
    val matches = remember(query, selectedCat) { ZhouGongDreamCatalog.search(query, selectedCat) }

    Column(modifier = modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("搜索梦境关键词，如：蛇、掉牙、大水、考试、飞...", fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = VermilionPrimary) },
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
                .padding(horizontal = 12.dp, vertical = 8.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ZhouGongDreamCatalog.CATEGORIES.forEach { cat ->
                FilterChip(
                    selected = selectedCat == cat,
                    onClick = { selectedCat = cat },
                    label = { Text(cat, fontSize = 12.sp) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (query.isBlank() && selectedCat == "全部") {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = GoldBg,
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f))
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("《玉匣记·占梦总论》心法", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                            ZhouGongDreamCatalog.GENERAL_THEORY.forEach { (k, v) ->
                                Text("• $k：$v", fontSize = 11.sp, lineHeight = 16.sp, color = MutedInk)
                            }
                        }
                    }
                }
            }

            items(matches) { item ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = IvorySurface,
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Column(modifier = Modifier.padding(11.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(item.keywords, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                            Text(item.category, fontSize = 10.5.sp, color = MutedInk)
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(item.original, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = InkText)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("白话：${item.plainNote}", fontSize = 11.5.sp, lineHeight = 16.5.sp, color = MutedInk)
                    }
                }
            }
        }
    }
}

// ---------- 4. 属相配婚与行嫁大利月 ----------
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ZodiacMatchPage(modifier: Modifier) {
    var maleIdx by remember { mutableIntStateOf(4) }   // 龙
    var femaleIdx by remember { mutableIntStateOf(9) } // 鸡
    val result = remember(maleIdx, femaleIdx) { ZodiacMatchEngine.evaluate(maleIdx, femaleIdx) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = IvorySurface),
                border = BorderStroke(1.dp, SubtleBorder)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("男方生肖", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        ZodiacMatchEngine.ZODIACS.forEachIndexed { i, z ->
                            FilterChip(selected = maleIdx == i, onClick = { maleIdx = i }, label = { Text(z, fontSize = 12.sp) })
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("女方生肖", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        ZodiacMatchEngine.ZODIACS.forEachIndexed { i, z ->
                            FilterChip(selected = femaleIdx == i, onClick = { femaleIdx = i }, label = { Text(z, fontSize = 12.sp) })
                        }
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = IvorySurface),
                border = BorderStroke(1.2.dp, VermilionPrimary.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "男${result.maleZodiac} × 女${result.femaleZodiac} · ${result.relationTag}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = VermilionPrimary
                        )
                        Surface(shape = RoundedCornerShape(6.dp), color = if (result.score >= 80) JadeBg else GoldBg) {
                            Text(
                                text = "契合度 ${result.score}",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (result.score >= 80) JadeGood else GoldAccent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(result.classicBasis, fontSize = 12.5.sp, color = InkText)
                    Text("💡 相处白话：${result.plainAdvice}", fontSize = 12.sp, lineHeight = 18.sp, color = MutedInk)
                    HorizontalDivider(color = SubtleBorder)
                    Text("女命行嫁大利月（属${result.femaleZodiac}）：农历 ${result.brideBestMonths}", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = JadeGood)
                    Text("备选小利月：农历 ${result.brideGoodMonths}（原出《玉匣记·卷三·女命行嫁大利月》）", fontSize = 11.sp, color = MutedInk)
                }
            }
        }
    }
}

// ---------- 5. 阳宅八宅游年与紫白九星 ----------
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FengShuiPage(cal: CalendarSnapshot, modifier: Modifier) {
    var houseIdx by remember { mutableIntStateOf(1) } // 默认坎宅（坐北朝南）
    val sectors = remember(houseIdx) { FengShuiEngine.baZhaiSectors(houseIdx) }
    val yearStar = remember(cal.effectiveDate.year) { FengShuiEngine.yearZiBai(cal.effectiveDate.year) }
    val monthStar = remember(cal.lunarDate.year, cal.lunarDate.month) {
        FengShuiEngine.monthZiBai(cal.lunarDate.year, cal.lunarDate.month)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = GoldBg),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("流年与流月紫白九星入中宫（《玉匣记·卷三》）", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                    Text("${cal.effectiveDate.year} 流年入中：${yearStar.name}（属${yearStar.element}）", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = InkText)
                    Text("白话：${yearStar.plainNote}", fontSize = 11.sp, color = MutedInk)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("${cal.lunarDate.monthText} 流月入中：${monthStar.name}（属${monthStar.element}）", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = InkText)
                    Text("白话：${monthStar.plainNote}", fontSize = 11.sp, color = MutedInk)
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = IvorySurface),
                border = BorderStroke(1.dp, SubtleBorder)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("选择房屋坐向（《大游年歌》八宅方位）", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        FengShuiEngine.HOUSE_TYPES.forEachIndexed { idx, label ->
                            FilterChip(
                                selected = houseIdx == idx,
                                onClick = { houseIdx = idx },
                                label = { Text(label.substringBefore("（"), fontSize = 12.sp) }
                            )
                        }
                    }
                    Text(
                        text = "当前：${FengShuiEngine.HOUSE_TYPES[houseIdx]}（坐山即房屋背后所靠方向，如最常见的坐北朝南选「坎宅」）",
                        fontSize = 11.sp,
                        color = MutedInk
                    )
                }
            }
        }

        items(sectors) { sec ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = if (sec.isAuspicious) JadeBg else CrimsonBg,
                border = BorderStroke(1.dp, if (sec.isAuspicious) JadeGood.copy(alpha = 0.25f) else CrimsonBad.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.width(68.dp)) {
                        Text("${sec.direction}方", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InkText)
                        Text("${sec.trigram}宫", fontSize = 10.5.sp, color = MutedInk)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${sec.starName}位（${if (sec.isAuspicious) "吉方" else "宜避/整洁"}）",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (sec.isAuspicious) JadeGood else CrimsonBad
                        )
                        Text(sec.plainNote, fontSize = 11.sp, lineHeight = 15.5.sp, color = MutedInk)
                    }
                }
            }
        }
    }
}

// ---------- 6. 二十四节气与七十二候 ----------
@Composable
private fun SolarTermsPage(cal: CalendarSnapshot, modifier: Modifier) {
    val current = remember(cal.effectiveDate) { SolarTermEngine.currentTerm(cal.effectiveDate) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = JadeBg),
                border = BorderStroke(1.2.dp, JadeGood.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("当前所处节气：${current.name}（${current.season}季 · 约 ${current.approxMonth}月${current.approxDay}日交节）", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = JadeGood)
                    Text(current.threePentads, fontSize = 12.5.sp, fontWeight = FontWeight.Medium, color = InkText)
                    Text("💡 养生与生活提示：${current.plainNote}", fontSize = 11.5.sp, lineHeight = 17.sp, color = MutedInk)
                }
            }
        }

        items(SolarTermEngine.ALL_TERMS) { term ->
            val isNow = term.name == current.name
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = if (isNow) Color(0xFFFDF0EA) else IvorySurface,
                border = BorderStroke(1.dp, if (isNow) VermilionPrimary else SubtleBorder)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            text = if (isNow) "${term.name} ⬅当前" else term.name,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isNow) VermilionPrimary else InkText
                        )
                        Text("${term.season} · 约${term.approxMonth}月${term.approxDay}日", fontSize = 11.sp, color = MutedInk)
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(term.threePentads, fontSize = 11.5.sp, color = InkText)
                    Text(term.plainNote, fontSize = 11.sp, lineHeight = 15.5.sp, color = MutedInk)
                }
            }
        }
    }
}

// ---------- 7. 奇门扩展杂占 ----------
@Composable
private fun SpecialOmensPage(modifier: Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(SpecialOmenCatalog.GUIDES) { g ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = IvorySurface),
                border = BorderStroke(1.dp, SubtleBorder)
            ) {
                Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(g.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                    Text(g.source, fontSize = 11.sp, color = MutedInk)
                    HorizontalDivider(color = SubtleBorder)
                    g.rules.forEach { (k, v) ->
                        Text("$k：$v", fontSize = 12.5.sp, lineHeight = 18.sp, color = InkText)
                    }
                    Text("💡 白话：${g.plainNote}", fontSize = 11.5.sp, lineHeight = 16.5.sp, color = MutedInk)
                }
            }
        }
    }
}

// ---------- 8. 道家符箓文化图鉴（含矢量朱砂符印） ----------
@Composable
private fun TalismansPage(modifier: Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = GoldBg,
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f))
            ) {
                Text(
                    text = "文化说明：以下整理自《绘图全本玉匣记》卷二与卷四传统道家符咒文献，仅供民俗文化欣赏与定心祈愿；如遇身体不适或疾病，请务必科学就医！",
                    fontSize = 11.5.sp,
                    lineHeight = 16.5.sp,
                    color = InkText,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        items(TalismanCatalog.ITEMS) { item ->
            TalismanCard(item)
        }
    }
}

@Composable
private fun TalismanCard(item: TalismanItem) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = IvorySurface),
        border = BorderStroke(1.dp, SubtleBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Stylized antique yellow-paper cinnabar seal preview
            Box(
                modifier = Modifier
                    .width(56.dp)
                    .height(126.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFFF6D97C)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = Stroke(width = 3f)
                    drawRoundRect(
                        color = Color(0xFFB3291F),
                        topLeft = Offset(6f, 6f),
                        size = Size(size.width - 12f, size.height - 12f),
                        cornerRadius = CornerRadius(6f, 6f),
                        style = stroke
                    )
                    // Three top Daoist "三清" ticks
                    drawLine(Color(0xFFB3291F), Offset(size.width * 0.28f, 16f), Offset(size.width * 0.28f, 26f), strokeWidth = 3f)
                    drawLine(Color(0xFFB3291F), Offset(size.width * 0.50f, 13f), Offset(size.width * 0.50f, 26f), strokeWidth = 3f)
                    drawLine(Color(0xFFB3291F), Offset(size.width * 0.72f, 16f), Offset(size.width * 0.72f, 26f), strokeWidth = 3f)
                    // Bottom auspicious cloud curl line
                    drawLine(Color(0xFFB3291F), Offset(14f, size.height - 18f), Offset(size.width - 14f, size.height - 18f), strokeWidth = 2.5f)
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.padding(top = 12.dp, bottom = 8.dp)
                ) {
                    item.sealChars.forEach { ch ->
                        Text(
                            text = ch,
                            fontSize = if (ch.length == 1) 14.sp else 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFB3291F)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(item.name, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                    Surface(shape = RoundedCornerShape(4.dp), color = CrimsonBg) {
                        Text(
                            text = item.category,
                            fontSize = 10.sp,
                            color = VermilionPrimary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(item.sourceChapter, fontSize = 10.5.sp, color = MutedInk)
                Text("敕咒：${item.incantation}", fontSize = 12.sp, lineHeight = 17.sp, fontWeight = FontWeight.Medium, color = InkText)
                Text(item.classicUsage, fontSize = 11.5.sp, lineHeight = 16.sp, color = InkText.copy(alpha = 0.85f))
                Text("💡 文化释义：${item.culturalNote}", fontSize = 11.sp, lineHeight = 15.5.sp, color = MutedInk)
            }
        }
    }
}

// ---------- 9. 六十年《地母经》流年岁运 ----------
@Composable
private fun DimuJingPage(cal: CalendarSnapshot, modifier: Modifier) {
    val thisYear = remember(cal.effectiveDate.year) { DimuJingCatalog.forYear(cal.effectiveDate.year) }
    val allFeatured = remember { DimuJingCatalog.featuredYears() }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = GoldBg),
                border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("今年岁运：${cal.effectiveDate.year} · ${thisYear.ganZhi}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                    Text(thisYear.verseExcerpt, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = InkText)
                    Text("💡 白话解读：${thisYear.plainNote}", fontSize = 12.sp, lineHeight = 17.sp, color = MutedInk)
                }
            }
        }

        item {
            Text("近年及代表干支年《地母经》速览（卷四）", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
        }

        items(allFeatured) { item ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = IvorySurface,
                border = BorderStroke(1.dp, SubtleBorder)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(item.ganZhi, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = InkText)
                        Text(item.sampleYears, fontSize = 11.sp, color = MutedInk)
                    }
                    Text(item.verseExcerpt, fontSize = 12.5.sp, color = InkText)
                    Text("白话：${item.plainNote}", fontSize = 11.sp, lineHeight = 16.sp, color = MutedInk)
                }
            }
        }
    }
}
