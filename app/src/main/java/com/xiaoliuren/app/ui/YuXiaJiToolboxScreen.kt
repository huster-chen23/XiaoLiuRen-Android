package com.xiaoliuren.app.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.rounded.LibraryBooks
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
import androidx.compose.material3.Button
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaoliuren.app.core.AuspiciousDayFinder
import com.xiaoliuren.app.core.AuspiciousGoal
import com.xiaoliuren.app.core.CalendarSnapshot
import com.xiaoliuren.app.core.CrowOmenMatrix
import com.xiaoliuren.app.core.DimuJingCatalog
import com.xiaoliuren.app.core.FengShuiEngine
import com.xiaoliuren.app.core.NineStarsFateEngine
import com.xiaoliuren.app.core.SolarTermEngine
import com.xiaoliuren.app.core.SpecialOmenCatalog
import com.xiaoliuren.app.core.WeatherOmenCatalog
import com.xiaoliuren.app.core.YuXiaJiAssetRepository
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
    AUSPICIOUS_DAYS("专项选吉日", "18类避冲择吉", Icons.Rounded.EventAvailable, JadeGood, JadeBg),
    TALISMANS("道家符箓馆", "55道原书真图", Icons.Rounded.Verified, Color(0xFFA83228), Color(0xFFFDF0EE)),
    DREAM_DICT("周公解梦", "27类958条全本", Icons.Rounded.Bedtime, Color(0xFF4F468E), Color(0xFFF0EFFA)),
    FENG_SHUI("阳宅九星", "洛书3×3飞星盘", Icons.Rounded.Explore, Color(0xFF1F6E75), Color(0xFFEAF5F6)),
    NINE_STARS("九曜流年", "9年星君运势轴", Icons.Rounded.AutoAwesome, GoldAccent, GoldBg),
    ZODIAC_MATCH("属相配婚", "冲合大利月车轿", Icons.Rounded.Favorite, VermilionPrimary, CrimsonBg),
    SOLAR_TERMS("节气与占候", "七十二候观天象", Icons.Rounded.Eco, Color(0xFF3E7342), Color(0xFFEEF6EE)),
    SPECIAL_OMENS("奇门杂占", "鸦鸣矩阵与响卜", Icons.Rounded.Psychology, Color(0xFF8C5B2B), Color(0xFFF8F2E8)),
    DIMU_JING("六十年地母经", "全60甲子原诗", Icons.AutoMirrored.Rounded.MenuBook, Color(0xFF3F4E5A), Color(0xFFEDF1F4)),
    FULL_BOOK("玉匣全书馆", "四卷257页+原图", Icons.AutoMirrored.Rounded.LibraryBooks, Color(0xFF7B3B2E), Color(0xFFF7ECE7))
}

/**
 * Multi-row colorful icon grid popup opened from the TopAppBar toolbox button.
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
                text = "《玉匣记》超级大师工具箱",
                style = MaterialTheme.typography.titleLarge,
                color = VermilionPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "全书 4 卷 257 页完整收录 · 55 道原书符图 · 10 大独立精品工具（内置 AI 全库同步学习）",
                fontSize = 11.sp,
                color = MutedInk
            )
            Spacer(modifier = Modifier.height(12.dp))

            val rows = ToolboxModule.entries.chunked(3)
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                rows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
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
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(mod.bg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = mod.icon,
                                            contentDescription = mod.title,
                                            tint = mod.tint,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = mod.title,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InkText,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1
                                    )
                                    Spacer(modifier = Modifier.height(1.dp))
                                    Text(
                                        text = mod.shortDesc,
                                        fontSize = 9.5.sp,
                                        color = MutedInk,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                        repeat(3 - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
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
    onAskAi: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    when (module) {
        ToolboxModule.AUSPICIOUS_DAYS -> AuspiciousDaysPage(currentCalendar, onAskAi, modifier)
        ToolboxModule.NINE_STARS -> NineStarsPage(currentCalendar, modifier)
        ToolboxModule.DREAM_DICT -> DreamDictionaryPage(onAskAi, modifier)
        ToolboxModule.ZODIAC_MATCH -> ZodiacMatchPage(modifier)
        ToolboxModule.FENG_SHUI -> FengShuiPage(currentCalendar, modifier)
        ToolboxModule.SOLAR_TERMS -> SolarTermsPage(currentCalendar, modifier)
        ToolboxModule.SPECIAL_OMENS -> SpecialOmensPage(modifier)
        ToolboxModule.TALISMANS -> AuthenticTalismansPage(currentCalendar, onAskAi, modifier)
        ToolboxModule.DIMU_JING -> DimuJingPage(currentCalendar, modifier)
        ToolboxModule.FULL_BOOK -> FullBookEncyclopediaPage(onAskAi, modifier)
    }
}

// ---------- 1. 专项选吉日大师（18类 + 避本人冲煞 + 30/60/90天） ----------
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AuspiciousDaysPage(
    cal: CalendarSnapshot,
    onAskAi: (String) -> Unit,
    modifier: Modifier
) {
    var selectedGoal by remember { mutableStateOf(AuspiciousGoal.MOVE_HOUSE) }
    var scanDays by remember { mutableIntStateOf(30) }
    var avoidZodiacIdx by remember { mutableIntStateOf(-1) } // -1 = 不限
    val candidates = remember(selectedGoal, scanDays, avoidZodiacIdx, cal.effectiveDate) {
        AuspiciousDayFinder.findBestDays(
            goal = selectedGoal,
            startDate = cal.effectiveDate,
            scanDays = scanDays,
            limit = 15,
            avoidZodiacIndex = if (avoidZodiacIdx >= 0) avoidZodiacIdx else null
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
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("① 选择要办的事情（《玉匣记·卷二》18 大专项）", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        AuspiciousGoal.entries.forEach { goal ->
                            FilterChip(
                                selected = selectedGoal == goal,
                                onClick = { selectedGoal = goal },
                                label = { Text(goal.title, fontSize = 11.5.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = SubtleBorder)
                    Spacer(modifier = Modifier.height(8.dp))

                    Text("② 扫描范围与避开本人冲煞生肖", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(30, 60, 90).forEach { days ->
                            FilterChip(
                                selected = scanDays == days,
                                onClick = { scanDays = days },
                                label = { Text("未来${days}天", fontSize = 11.5.sp) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        FilterChip(
                            selected = avoidZodiacIdx == -1,
                            onClick = { avoidZodiacIdx = -1 },
                            label = { Text("生肖不限", fontSize = 11.sp) }
                        )
                        ZodiacMatchEngine.ZODIACS.forEachIndexed { idx, z ->
                            FilterChip(
                                selected = avoidZodiacIdx == idx,
                                onClick = { avoidZodiacIdx = idx },
                                label = { Text("避冲$z", fontSize = 11.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text("原典依据：${selectedGoal.classicName}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = InkText)
                    Text("白话提示：${selectedGoal.plainTip}", fontSize = 11.sp, lineHeight = 16.sp, color = MutedInk)
                }
            }
        }

        if (candidates.isEmpty()) {
            item {
                Text("当前范围内未筛出高分吉日，可切换为「未来60/90天」查看。", fontSize = 13.sp, color = MutedInk)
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
                            text = "${item.lunarShortText} · ${item.dayGanZhi}日 · ${item.jianChuName}日 · 日宫「${item.xiaoLiuRenDayPalace}」 · ${item.clashText}",
                            fontSize = 11.5.sp,
                            color = VermilionPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "推荐理由：${item.reasons.joinToString("；")}",
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            color = MutedInk
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "让 AI 细算这一天的具体吉时与注意事项 ›",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = VermilionPrimary,
                            modifier = Modifier.clickable {
                                onAskAi("我计划在 ${item.solarDateText}（${item.lunarShortText} ${item.dayGanZhi}日）办理「${selectedGoal.title}」，请帮我算一下这一天最推荐的吉时和具体注意事项。")
                            }
                        )
                    }
                }
            }
        }
    }
}

// ---------- 2. 九曜星君流年命限（含未来9年完整运势轴） ----------
@Composable
private fun NineStarsPage(cal: CalendarSnapshot, modifier: Modifier) {
    var birthYear by remember { mutableIntStateOf(1998) }
    var isMale by remember { mutableStateOf(true) }
    val result = remember(birthYear, isMale, cal.effectiveDate.year) {
        NineStarsFateEngine.calculate(birthYear, isMale, cal.effectiveDate.year)
    }
    val timeline = remember(birthYear, isMale, cal.effectiveDate.year) {
        NineStarsFateEngine.nineYearTimeline(birthYear, isMale, cal.effectiveDate.year)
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
                        listOf(1980, 1985, 1990, 1995, 1998, 2000, 2002, 2005).forEach { y ->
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

        item {
            Text("未来 9 年完整九曜周期一览（卷一·九年一轮）", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = IvorySurface,
                border = BorderStroke(1.dp, SubtleBorder)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    timeline.forEachIndexed { idx, t ->
                        val isNow = idx == 0
                        val good = t.star.level.contains("吉")
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (isNow) Color(0xFFFDF0EA) else Color.Transparent)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.width(86.dp)) {
                                Text(
                                    text = if (isNow) "${t.targetYear}年 ⬅" else "${t.targetYear}年",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isNow) VermilionPrimary else InkText
                                )
                                Text("虚岁${t.virtualAge}岁", fontSize = 10.sp, color = MutedInk)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${t.star.name}（${t.star.level}）",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (good) JadeGood else GoldAccent
                                )
                                Text(
                                    text = t.star.poem,
                                    fontSize = 11.sp,
                                    color = MutedInk
                                )
                            }
                        }
                        if (idx < timeline.lastIndex) {
                            HorizontalDivider(color = SubtleBorder.copy(alpha = 0.7f))
                        }
                    }
                }
            }
        }
    }
}

// ---------- 3. 《周公解梦全书》双模式（精讲白话 + 原书27类958条全本 + AI联解） ----------
@Composable
private fun DreamDictionaryPage(
    onAskAi: (String) -> Unit,
    modifier: Modifier
) {
    var mode by remember { mutableIntStateOf(0) } // 0 = 精讲白话版, 1 = 原书全本958条
    var query by remember { mutableStateOf("") }
    var selectedCat by remember { mutableStateOf("全部") }
    var selectedFullSec by remember { mutableStateOf("全部") }

    val curatedMatches = remember(query, selectedCat) { ZhouGongDreamCatalog.search(query, selectedCat) }
    val fullSections = remember { YuXiaJiAssetRepository.fullDreamSections() }
    val fullMatches = remember(query, selectedFullSec) {
        YuXiaJiAssetRepository.searchFullDreams(query, selectedFullSec)
    }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = mode == 0,
                onClick = { mode = 0 },
                label = { Text("精讲白话版 (${ZhouGongDreamCatalog.ENTRIES.size})", fontSize = 12.sp) }
            )
            FilterChip(
                selected = mode == 1,
                onClick = { mode = 1 },
                label = { Text("原书全本27类 (${YuXiaJiAssetRepository.allFullDreams().size}条)", fontSize = 12.sp) }
            )
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("输入梦境关键词（如：蛇、掉牙、大水、考试、飞、亲人）", fontSize = 13.sp) },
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
                .padding(horizontal = 12.dp, vertical = 4.dp)
        )

        if (query.isNotBlank()) {
            Button(
                onClick = {
                    onAskAi("我昨晚梦见「${query.trim()}」，请帮我查《玉匣记·周公解梦全书》原典，并结合现代心理与今日小六壬给我温柔解读一下。")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("让 AI 结合原典深度解「${query.trim().take(10)}」之梦", fontSize = 12.5.sp)
            }
        }

        if (mode == 0) {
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

                items(curatedMatches) { item ->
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
        } else {
            // Full 958 authentic entries across all 27 chapters
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                fullSections.forEach { sec ->
                    FilterChip(
                        selected = selectedFullSec == sec,
                        onClick = { selectedFullSec = sec },
                        label = { Text(sec, fontSize = 11.5.sp) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(fullMatches) { rec ->
                    val moodColor = when (rec.mood) {
                        "吉兆" -> JadeGood
                        "慎防" -> CrimsonBad
                        else -> GoldAccent
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onAskAi("请用现代白话解读《玉匣记·周公解梦全书》原典这句：「${rec.text}」（所属类目：${rec.sec}）。")
                            },
                        shape = RoundedCornerShape(10.dp),
                        color = IvorySurface,
                        border = BorderStroke(1.dp, SubtleBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rec.text, fontSize = 13.5.sp, fontWeight = FontWeight.Medium, color = InkText)
                                Text("${rec.sec} · 点此让 AI 白话细讲", fontSize = 10.sp, color = MutedInk)
                            }
                            Surface(
                                shape = RoundedCornerShape(5.dp),
                                color = moodColor.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = rec.mood,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = moodColor,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------- 4. 属相配婚全书（冲合 + 行嫁大利月 + 忌三相 + 车轿与安床方） ----------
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
                    Text("备选媒人小利月：农历 ${result.brideGoodMonths}", fontSize = 11.5.sp, color = MutedInk)
                    HorizontalDivider(color = SubtleBorder)
                    Text("娶送女客忌三相（卷三 p.164）：${result.avoidGuestZodiacs}", fontSize = 12.sp, color = InkText)
                    Text("上下车轿朝向（卷三 p.165）：${result.carriageDirection}", fontSize = 12.sp, color = InkText)
                    Text("传统安床坐帐（卷三 p.165）：${result.bedPlacement}", fontSize = 12.sp, color = InkText)
                    Text("注：以上婚俗方位整理自《玉匣记·卷三》，现代办婚礼以双方舒心方便为主。", fontSize = 10.5.sp, color = MutedInk)
                }
            }
        }
    }
}

// ---------- 5. 阳宅风水与可视化 3×3 洛书九宫飞星盘 ----------
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FengShuiPage(cal: CalendarSnapshot, modifier: Modifier) {
    var houseIdx by remember { mutableIntStateOf(1) } // 默认坎宅（坐北朝南）
    var gridMode by remember { mutableIntStateOf(0) } // 0 = 流年飞星盘, 1 = 流月飞星盘
    val sectors = remember(houseIdx) { FengShuiEngine.baZhaiSectors(houseIdx) }
    val yearStar = remember(cal.effectiveDate.year) { FengShuiEngine.yearZiBai(cal.effectiveDate.year) }
    val monthStar = remember(cal.lunarDate.year, cal.lunarDate.month) {
        FengShuiEngine.monthZiBai(cal.lunarDate.year, cal.lunarDate.month)
    }
    val spirits = remember(cal.effectiveDate.year) { FengShuiEngine.annualSpirits(cal.effectiveDate.year) }
    val activeCenter = if (gridMode == 0) yearStar else monthStar
    val luoShuCells = remember(activeCenter.number) { FengShuiEngine.luoShuFlyingGrid(activeCenter.number) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Visual 3x3 LuoShu Flying Star Square (传统上南下北)
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = IvorySurface),
                border = BorderStroke(1.dp, SubtleBorder)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("《洛书》九宫飞星盘（上南下北）", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(selected = gridMode == 0, onClick = { gridMode = 0 }, label = { Text("${cal.effectiveDate.year}年盘", fontSize = 11.sp) })
                            FilterChip(selected = gridMode == 1, onClick = { gridMode = 1 }, label = { Text("${cal.lunarDate.monthText}盘", fontSize = 11.sp) })
                        }
                    }
                    Text(
                        text = "入中宫：${activeCenter.name}（属${activeCenter.element}）· ${activeCenter.plainNote}",
                        fontSize = 11.sp,
                        lineHeight = 15.5.sp,
                        color = MutedInk
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // 3x3 grid
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        luoShuCells.chunked(3).forEach { rowCells ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                rowCells.forEach { cell ->
                                    val star = cell.flyingStar
                                    val isCenter = cell.basePalaceNum == 5
                                    Surface(
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(10.dp),
                                        color = when {
                                            isCenter -> GoldBg
                                            star.isAuspicious -> JadeBg
                                            else -> CrimsonBg
                                        },
                                        border = BorderStroke(
                                            if (isCenter) 1.3.dp else 1.dp,
                                            if (isCenter) GoldAccent else SubtleBorder
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(cell.direction, fontSize = 10.sp, color = MutedInk)
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = star.name,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (star.isAuspicious) JadeGood else CrimsonBad
                                            )
                                            Text(
                                                text = "${star.element} · ${if (star.isAuspicious) "吉" else "慎"}",
                                                fontSize = 9.5.sp,
                                                color = InkText.copy(alpha = 0.75f)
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

        // Annual FengShui Spirits (太岁/岁破/三煞/大将军)
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = GoldBg),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("${cal.effectiveDate.year} ${spirits.yearGanZhi} 年家神煞方位（卷三 p.174-178）", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                    Text("• 太岁方：${spirits.taiSuiDir} ｜ 岁破方：${spirits.suiPoDir}", fontSize = 12.sp, color = InkText)
                    Text("• 三煞方：${spirits.threeShaDir}", fontSize = 12.sp, color = InkText)
                    Text("• 大将军方：${spirits.grandGeneralDir}", fontSize = 12.sp, color = InkText)
                    Text("💡 白话：${spirits.plainSummary}", fontSize = 11.sp, lineHeight = 16.sp, color = MutedInk)
                }
            }
        }

        // BaZhai selector
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = IvorySurface),
                border = BorderStroke(1.dp, SubtleBorder)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("选择房屋坐向（《大游年歌》八宅四吉四凶方）", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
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

// ---------- 6. 二十四节气七十二候 + 卷三气象占候 ----------
@Composable
private fun SolarTermsPage(cal: CalendarSnapshot, modifier: Modifier) {
    var mode by remember { mutableIntStateOf(0) } // 0=二十四节气, 1=气象占候
    val current = remember(cal.effectiveDate) { SolarTermEngine.currentTerm(cal.effectiveDate) }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(selected = mode == 0, onClick = { mode = 0 }, label = { Text("二十四节气七十二候", fontSize = 12.sp) })
            FilterChip(selected = mode == 1, onClick = { mode = 1 }, label = { Text("卷三气象占候（观天云风虹）", fontSize = 12.sp) })
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (mode == 0) {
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
            } else {
                items(WeatherOmenCatalog.SECTIONS) { sec ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = IvorySurface),
                        border = BorderStroke(1.dp, SubtleBorder)
                    ) {
                        Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(sec.title, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                            HorizontalDivider(color = SubtleBorder)
                            sec.items.forEach { (proverb, plain) ->
                                Column {
                                    Text("「$proverb」", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = InkText)
                                    Text("白话：$plain", fontSize = 11.5.sp, lineHeight = 16.sp, color = MutedInk)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------- 7. 奇门扩展杂占（含交互式占鸦鸣方位矩阵） ----------
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SpecialOmensPage(modifier: Modifier) {
    var selectedDir by remember { mutableStateOf("正南") }
    var selectedPeriod by remember { mutableIntStateOf(1) }
    val crowResult = remember(selectedDir, selectedPeriod) {
        CrowOmenMatrix.lookup(selectedDir, selectedPeriod)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Interactive Crow/Magpie Direction x Time Matrix (Vol.4 p.212)
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = IvorySurface),
                border = BorderStroke(1.2.dp, VermilionPrimary.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("交互查表 · 《占鸦鸣鹊噪方位法》（卷四 p.212）", fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                    Text("听见喜鹊或乌鸦朝你鸣叫时，选飞来的方向 + 当下时段即可秒查断语：", fontSize = 11.sp, color = MutedInk)

                    Text("① 飞鸣方向：", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = InkText)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        CrowOmenMatrix.DIRECTIONS.forEach { dir ->
                            FilterChip(selected = selectedDir == dir, onClick = { selectedDir = dir }, label = { Text(dir, fontSize = 11.5.sp) })
                        }
                    }

                    Text("② 听闻时段：", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = InkText)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        CrowOmenMatrix.PERIODS.forEachIndexed { idx, p ->
                            FilterChip(selected = selectedPeriod == idx, onClick = { selectedPeriod = idx }, label = { Text(p, fontSize = 11.sp) })
                        }
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = GoldBg,
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("${selectedDir}方 · ${CrowOmenMatrix.PERIODS[selectedPeriod]} 断语", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(crowResult, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = InkText)
                        }
                    }
                }
            }
        }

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

// ---------- 9. 六十年《地母经》全 60 甲子原诗完整收录（卷四 p.241-257） ----------
@Composable
private fun DimuJingPage(cal: CalendarSnapshot, modifier: Modifier) {
    var queryYear by remember { mutableIntStateOf(cal.effectiveDate.year) }
    var searchText by remember { mutableStateOf("") }
    val selectedFull = remember(queryYear) { YuXiaJiAssetRepository.dimuForSolarYear(queryYear) }
    val selectedSummary = remember(queryYear) { DimuJingCatalog.forYear(queryYear) }
    val all60 = remember { YuXiaJiAssetRepository.allDimu60() }
    val filtered60 = remember(searchText, all60) {
        val q = searchText.trim()
        if (q.isEmpty()) all60
        else all60.filter { it.ganZhi.contains(q) || it.sampleYears.contains(q) || it.verse.contains(q) }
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
                border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${queryYear} · ${selectedFull?.ganZhi ?: selectedSummary.ganZhi}", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(onClick = { if (queryYear > 1900) queryYear-- }, contentPadding = PaddingValues(horizontal = 10.dp)) {
                                Text("-1年", fontSize = 11.5.sp)
                            }
                            OutlinedButton(onClick = { if (queryYear < 2100) queryYear++ }, contentPadding = PaddingValues(horizontal = 10.dp)) {
                                Text("+1年", fontSize = 11.5.sp)
                            }
                        }
                    }
                    Text(
                        text = selectedFull?.verse ?: selectedSummary.verseExcerpt,
                        fontSize = 12.5.sp,
                        lineHeight = 19.sp,
                        color = InkText
                    )
                    Text("💡 白话参考：${selectedSummary.plainNote}", fontSize = 11.5.sp, lineHeight = 16.5.sp, color = MutedInk)
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                placeholder = { Text("检索全部 60 甲子《地母经》（如：丙午、2027、甲子、桑麻）", fontSize = 12.5.sp) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = VermilionPrimary) },
                singleLine = true,
                shape = RoundedCornerShape(22.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VermilionPrimary,
                    unfocusedBorderColor = SubtleBorder,
                    focusedContainerColor = IvorySurface,
                    unfocusedContainerColor = IvorySurface
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Text("完整六十甲子《地母经》全收录（共 ${filtered60.size} / 60 年 · 卷四 p.241-257）", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
        }

        items(filtered60, key = { it.index }) { item ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = IvorySurface,
                border = BorderStroke(1.dp, SubtleBorder)
            ) {
                Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${item.index + 1}. ${item.ganZhi}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                        Text("对应公历：${item.sampleYears}", fontSize = 11.sp, color = MutedInk)
                    }
                    Text(item.verse, fontSize = 12.sp, lineHeight = 18.sp, color = InkText)
                }
            }
        }
    }
}
