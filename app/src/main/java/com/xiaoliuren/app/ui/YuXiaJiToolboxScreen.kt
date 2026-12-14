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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.LibraryBooks
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.CalendarViewMonth
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TempleBuddhist
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaoliuren.app.ai.SavedDivinationRecord
import com.xiaoliuren.app.ai.UserProfile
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
import com.xiaoliuren.app.core.XiaoLiuRenResult
import com.xiaoliuren.app.core.YuXiaJiAssetRepository
import com.xiaoliuren.app.core.ZhouGongDreamCatalog
import com.xiaoliuren.app.core.ZodiacMatchEngine
import com.xiaoliuren.app.ui.theme.ArtPaperBg
import com.xiaoliuren.app.ui.theme.CrimsonBad
import com.xiaoliuren.app.ui.theme.CrimsonBg
import com.xiaoliuren.app.ui.theme.GoldAccent
import com.xiaoliuren.app.ui.theme.GoldBg
import com.xiaoliuren.app.ui.theme.HighlightRowBg
import com.xiaoliuren.app.ui.theme.InkText
import com.xiaoliuren.app.ui.theme.IsDarkTheme
import com.xiaoliuren.app.ui.theme.IvorySurface
import com.xiaoliuren.app.ui.theme.JadeBg
import com.xiaoliuren.app.ui.theme.JadeGood
import com.xiaoliuren.app.ui.theme.MutedInk
import com.xiaoliuren.app.ui.theme.PaperBackground
import com.xiaoliuren.app.ui.theme.SubtleBorder
import com.xiaoliuren.app.ui.theme.VermilionPrimary
import java.time.LocalDate

enum class ToolboxGroup(val title: String) {
    DIVINATION("起卦与复盘"),
    ALMANAC("择日与神煞"),
    FATE_FENGSHUI("命理与风水"),
    CLASSICS("原典与典藏")
}

enum class ToolboxModule(
    val group: ToolboxGroup,
    val title: String,
    val shortDesc: String,
    val icon: ImageVector,
    val tint: Color
) {
    CUSTOM_DIVINATION(ToolboxGroup.DIVINATION, "报数/自选起卦", "三数与任意时辰", Icons.Rounded.Casino, Color(0xFFC04236)),
    DIVINATION_LOG(ToolboxGroup.DIVINATION, "卦例复盘本", "保存起卦与应验", Icons.Rounded.Bookmarks, Color(0xFFA85745)),

    AUSPICIOUS_DAYS(ToolboxGroup.ALMANAC, "专项选吉日", "18类避冲择吉", Icons.Rounded.EventAvailable, Color(0xFF2E7D5E)),
    MARRIAGE_ALMANAC(ToolboxGroup.ALMANAC, "婚嫁不将择日", "不将/禁婚/周堂", Icons.Rounded.VolunteerActivism, Color(0xFFB83B5E)),
    ALL_SPIRITS_AUDIT(ToolboxGroup.ALMANAC, "全神煞体检", "卷二11冷门深煞", Icons.Rounded.HealthAndSafety, Color(0xFF9C3535)),
    TRAVEL_ALMANAC(ToolboxGroup.ALMANAC, "出行择吉", "武侯图与12时方", Icons.Rounded.FlightTakeoff, Color(0xFF2E7A66)),
    DEITY_CALENDAR(ToolboxGroup.ALMANAC, "神诞十斋日", "155条传统节俗", Icons.Rounded.TempleBuddhist, Color(0xFFB36B24)),

    NINE_STARS(ToolboxGroup.FATE_FENGSHUI, "九曜流年", "9幅星君+9年轴", Icons.Rounded.AutoAwesome, Color(0xFFC28E32)),
    FENG_SHUI(ToolboxGroup.FATE_FENGSHUI, "阳宅九星", "洛书3×3飞星盘", Icons.Rounded.Explore, Color(0xFF247C84)),
    DREAM_DICT(ToolboxGroup.FATE_FENGSHUI, "周公解梦", "957条+48典故", Icons.Rounded.Bedtime, Color(0xFF5D53A8)),
    ZODIAC_MATCH(ToolboxGroup.FATE_FENGSHUI, "属相配婚", "冲合大利月车轿", Icons.Rounded.Favorite, Color(0xFFC4423A)),
    SOLAR_TERMS(ToolboxGroup.FATE_FENGSHUI, "节气与占候", "七十二候观天象", Icons.Rounded.Eco, Color(0xFF47854B)),
    SPECIAL_OMENS(ToolboxGroup.FATE_FENGSHUI, "奇门杂占", "鸦鸣矩阵与响卜", Icons.Rounded.Psychology, Color(0xFF9E6B36)),

    TALISMANS(ToolboxGroup.CLASSICS, "道家符箓馆", "55道原书真图", Icons.Rounded.Verified, Color(0xFFB93A2E)),
    TWENTY_EIGHT_MANSIONS(ToolboxGroup.CLASSICS, "二十八宿馆", "28幅名将原画", Icons.Rounded.NightsStay, Color(0xFF346E91)),
    SIXTY_JIAZI(ToolboxGroup.CLASSICS, "六十甲子台", "许真君作福全表", Icons.Rounded.CalendarViewMonth, Color(0xFF8C592D)),
    GANZHI_REF(ToolboxGroup.CLASSICS, "干支月煞速查", "十干十二支月星", Icons.Rounded.GridView, Color(0xFF37706D)),
    DIMU_JING(ToolboxGroup.CLASSICS, "六十年地母经", "全60甲子原诗", Icons.AutoMirrored.Rounded.MenuBook, Color(0xFF4E6270)),
    FULL_BOOK(ToolboxGroup.CLASSICS, "玉匣全书馆", "四卷257页+12图", Icons.AutoMirrored.Rounded.LibraryBooks, Color(0xFF8D4738))
}

/**
 * 4-category grouped colorful icon grid popup + recent shortcuts strip.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolboxGridSheet(
    recentModules: List<ToolboxModule> = emptyList(),
    onSelectModule: (ToolboxModule) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isDark = IsDarkTheme

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PaperBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 14.dp, end = 14.dp, bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column {
                Text(
                    text = "《玉匣记》超级大师工具箱（${ToolboxModule.entries.size}大模块）",
                    style = MaterialTheme.typography.titleLarge,
                    color = VermilionPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "55道原图符箓 · 9幅九曜星君 · 28幅二十八宿名将 · 四卷全文与12幅经典古图",
                    fontSize = 11.sp,
                    color = MutedInk
                )
            }

            if (recentModules.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "最近使用",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldAccent
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        recentModules.take(3).forEach { mod ->
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onSelectModule(mod) },
                                shape = RoundedCornerShape(10.dp),
                                color = GoldBg,
                                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(mod.icon, contentDescription = null, tint = mod.tint, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(mod.title, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = InkText, maxLines = 1)
                                }
                            }
                        }
                        repeat((3 - recentModules.take(3).size).coerceAtLeast(0)) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            ToolboxGroup.entries.forEach { grp ->
                val mods = ToolboxModule.entries.filter { it.group == grp }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = grp.title,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = VermilionPrimary
                    )
                    mods.chunked(3).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { mod ->
                                val badgeBg = mod.tint.copy(alpha = if (isDark) 0.22f else 0.12f)
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { onSelectModule(mod) },
                                    shape = RoundedCornerShape(13.dp),
                                    color = IvorySurface,
                                    border = BorderStroke(1.dp, SubtleBorder),
                                    shadowElevation = 1.dp
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 9.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(badgeBg),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = mod.icon,
                                                contentDescription = mod.title,
                                                tint = mod.tint,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(5.dp))
                                        Text(
                                            text = mod.title,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = InkText,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1
                                        )
                                        Spacer(modifier = Modifier.height(1.dp))
                                        Text(
                                            text = mod.shortDesc,
                                            fontSize = 9.sp,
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
}

@Composable
fun ToolboxDetailScreen(
    module: ToolboxModule,
    currentCalendar: CalendarSnapshot,
    userProfile: UserProfile,
    savedDivinations: List<SavedDivinationRecord>,
    onSaveDivination: (String, String, XiaoLiuRenResult) -> Unit,
    onUpdateVerification: (String, String, String) -> Unit,
    onDeleteDivination: (String) -> Unit,
    onInspectDateOnBoard: (LocalDate) -> Unit,
    onOpenModule: (ToolboxModule) -> Unit,
    onAskAi: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    when (module) {
        ToolboxModule.CUSTOM_DIVINATION -> CustomDivinationWorkbenchPage(currentCalendar, onSaveDivination, onAskAi, modifier)
        ToolboxModule.AUSPICIOUS_DAYS -> AuspiciousDaysPage(currentCalendar, userProfile, onInspectDateOnBoard, onOpenModule, onAskAi, modifier)
        ToolboxModule.MARRIAGE_ALMANAC -> MarriageAlmanacPage(currentCalendar, userProfile, onInspectDateOnBoard, onAskAi, modifier)
        ToolboxModule.NINE_STARS -> NineStarsPage(currentCalendar, userProfile, modifier)
        ToolboxModule.DREAM_DICT -> DreamDictionaryPage(onAskAi, modifier)
        ToolboxModule.TWENTY_EIGHT_MANSIONS -> TwentyEightMansionsGalleryPage(currentCalendar, modifier)
        ToolboxModule.SIXTY_JIAZI -> SixtyJiaziWorkbenchPage(currentCalendar, modifier)
        ToolboxModule.ZODIAC_MATCH -> ZodiacMatchPage(currentCalendar, userProfile, onInspectDateOnBoard, onAskAi, modifier)
        ToolboxModule.TRAVEL_ALMANAC -> TravelAlmanacPage(currentCalendar, modifier)
        ToolboxModule.DEITY_CALENDAR -> DeityAndZhaiCalendarPage(currentCalendar, modifier)
        ToolboxModule.FENG_SHUI -> FengShuiPage(currentCalendar, userProfile, modifier)
        ToolboxModule.SOLAR_TERMS -> SolarTermsPage(currentCalendar, modifier)
        ToolboxModule.SPECIAL_OMENS -> SpecialOmensPage(modifier)
        ToolboxModule.ALL_SPIRITS_AUDIT -> FullSpiritsAuditPage(currentCalendar, onInspectDateOnBoard, modifier)
        ToolboxModule.GANZHI_REF -> GanZhiAndMonthlySpiritsPage(currentCalendar, modifier)
        ToolboxModule.DIVINATION_LOG -> DivinationNotebookPage(savedDivinations, onUpdateVerification, onDeleteDivination, modifier)
        ToolboxModule.TALISMANS -> AuthenticTalismansPage(currentCalendar, onAskAi, modifier)
        ToolboxModule.DIMU_JING -> DimuJingPage(currentCalendar, modifier)
        ToolboxModule.FULL_BOOK -> FullBookEncyclopediaPage(onAskAi, modifier)
    }
}

// ---------- 1. 专项选吉日大师（18类 + 自动联动本命避冲煞 + 30/60/90天 + 一键看12时辰盘） ----------
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AuspiciousDaysPage(
    cal: CalendarSnapshot,
    userProfile: UserProfile,
    onInspectDateOnBoard: (LocalDate) -> Unit,
    onOpenModule: (ToolboxModule) -> Unit,
    onAskAi: (String) -> Unit,
    modifier: Modifier
) {
    var selectedGoal by remember { mutableStateOf(AuspiciousGoal.MOVE_HOUSE) }
    var scanDays by remember { mutableIntStateOf(30) }
    var avoidZodiacIdx by remember(userProfile) {
        mutableIntStateOf(if (userProfile.enabled) userProfile.zodiacIndex else -1)
    }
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

                    if (selectedGoal == AuspiciousGoal.MARRIAGE) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenModule(ToolboxModule.MARRIAGE_ALMANAC) },
                            shape = RoundedCornerShape(10.dp),
                            color = GoldBg,
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "💍 办婚嫁大事？一键进入「婚嫁不将择日」深查《不将图》《禁婚年》《周堂图》 ›",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = VermilionPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    }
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
                        Spacer(modifier = Modifier.height(7.dp))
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
                                modifier = Modifier.clickable { onInspectDateOnBoard(item.solarDate) }
                            )
                            Text(
                                text = "让 AI 细算吉时 ›",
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
}

// ---------- 2. 九曜星君流年命限（按农历岁次 + 联动本命 + 快速年份输入 + 原书木刻圣像） ----------
@Composable
private fun NineStarsPage(cal: CalendarSnapshot, userProfile: UserProfile, modifier: Modifier) {
    val activeLunarYear = cal.lunarDate.year
    var birthYear by remember(userProfile) { mutableIntStateOf(userProfile.birthYear) }
    var isMale by remember(userProfile) { mutableStateOf(userProfile.isMale) }
    var zoomStarAsset by remember { mutableStateOf<Pair<String, String>?>(null) }
    val result = remember(birthYear, isMale, activeLunarYear) {
        NineStarsFateEngine.calculate(birthYear, isMale, activeLunarYear)
    }
    val timeline = remember(birthYear, isMale, activeLunarYear) {
        NineStarsFateEngine.nineYearTimeline(birthYear, isMale, activeLunarYear)
    }
    val portraitAsset = remember(result.star.name) {
        YuXiaJiAssetRepository.starPortraitAsset(result.star.name)
    }

    if (zoomStarAsset != null) {
        ZoomableAssetViewerDialog(
            title = zoomStarAsset!!.first,
            primaryAsset = zoomStarAsset!!.second,
            caption = "原出《绘图全本玉匣记·卷一·九曜星君值男女命限图》",
            onDismiss = { zoomStarAsset = null }
        )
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
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("出生年份与性别（按农历岁次虚岁推算）", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(selected = isMale, onClick = { isMale = true }, label = { Text("男命", fontSize = 12.sp) })
                            FilterChip(selected = !isMale, onClick = { isMale = false }, label = { Text("女命", fontSize = 12.sp) })
                        }
                    }
                    YearInputStepper(
                        year = birthYear,
                        minYear = 1920,
                        maxYear = activeLunarYear,
                        suffixText = "年",
                        onYearChange = { birthYear = it }
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(1975, 1980, 1985, 1990, 1995, 1998, 2000, 2002, 2005).forEach { y ->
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
                            text = "${cal.lunarDate.ganZhiYear}年值年：${result.star.name}",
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
                    // Authentic woodblock portrait of the yearly Nine Star deity
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(172.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(ArtPaperBg)
                            .clickable { zoomStarAsset = "${result.star.name}原书木刻圣像" to portraitAsset },
                        contentAlignment = Alignment.Center
                    ) {
                        AssetBitmapImage(
                            assetPath = portraitAsset,
                            contentDescription = result.star.name,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize().padding(4.dp)
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xAA000000),
                            modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp)
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.ZoomIn, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("点击放大星君原画", fontSize = 9.5.sp, color = Color.White)
                            }
                        }
                    }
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
                                .background(if (isNow) HighlightRowBg else Color.Transparent)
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

// ---------- 3. 《周公解梦全书》三模式（精讲白话 + 原书27类957条全本 + 集古梦兆48典故） ----------
@Composable
private fun DreamDictionaryPage(
    onAskAi: (String) -> Unit,
    modifier: Modifier
) {
    var mode by remember { mutableIntStateOf(0) } // 0 = 精讲白话版, 1 = 原书全本958条, 2 = 集古梦兆48典故
    var query by remember { mutableStateOf("") }
    var selectedCat by remember { mutableStateOf("全部") }
    var selectedFullSec by remember { mutableStateOf("全部") }

    val curatedMatches = remember(query, selectedCat) { ZhouGongDreamCatalog.search(query, selectedCat) }
    val fullSections = remember { YuXiaJiAssetRepository.fullDreamSections() }
    val fullMatches = remember(query, selectedFullSec) {
        YuXiaJiAssetRepository.searchFullDreams(query, selectedFullSec)
    }
    val ancientStories = remember(query) {
        YuXiaJiAssetRepository.searchAncientDreams(query)
    }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = mode == 0,
                onClick = { mode = 0 },
                label = { Text("精讲白话 (${ZhouGongDreamCatalog.ENTRIES.size})", fontSize = 11.5.sp) }
            )
            FilterChip(
                selected = mode == 1,
                onClick = { mode = 1 },
                label = { Text("原书全本 (${YuXiaJiAssetRepository.allFullDreams().size}条)", fontSize = 11.5.sp) }
            )
            FilterChip(
                selected = mode == 2,
                onClick = { mode = 2 },
                label = { Text("集古梦兆 (${YuXiaJiAssetRepository.allAncientDreams().size}典)", fontSize = 11.5.sp) }
            )
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("搜梦境（支持「水」「昨晚梦见掉牙」「发财」等）", fontSize = 12.5.sp) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = VermilionPrimary) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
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
                .padding(horizontal = 12.dp, vertical = 4.dp)
        )

        if (query.isNotBlank()) {
            val activeCount = when (mode) {
                0 -> curatedMatches.size
                1 -> fullMatches.size
                else -> ancientStories.size
            }
            Text(
                text = "共匹配 $activeCount 条相关梦兆（已按核心词相关性优先排序）",
                fontSize = 11.sp,
                color = JadeGood,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
            )
        }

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

                if (curatedMatches.isEmpty()) {
                    item {
                        EmptySearchState(
                            query = query,
                            hint = "精讲白话版暂未收录此词，可切到上方「原书全本(957条)」或直接问 AI。",
                            onClear = { query = ""; selectedCat = "全部" },
                            onAskAi = { onAskAi("我昨晚梦见「${query.trim()}」，请结合《玉匣记·周公解梦全书》给我解读一下。") }
                        )
                    }
                } else {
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
            }
        } else if (mode == 1) {
            // Full 957 authentic entries across all 27 chapters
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
                if (fullMatches.isEmpty()) {
                    item {
                        EmptySearchState(
                            query = query,
                            hint = "换个更简短的核心词（如「水」「牙」「蛇」「钱」），或直接让 AI 解梦。",
                            onClear = { query = ""; selectedFullSec = "全部" },
                            onAskAi = { onAskAi("我昨晚梦见「${query.trim()}」，请结合《玉匣记·周公解梦全书》给我温柔解读。") }
                        )
                    }
                } else {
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
                                    if (rec.plain.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = rec.plain,
                                            fontSize = 11.sp,
                                            lineHeight = 15.5.sp,
                                            color = MutedInk
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text("${rec.sec} · 点此让 AI 结合个人情况深解 ›", fontSize = 9.5.sp, color = MutedInk.copy(alpha = 0.8f))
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
        } else {
            // 48 Classic Ancient Dream Stories (《集古梦兆》&《异梦纪略》)
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (ancientStories.isEmpty()) {
                    item {
                        EmptySearchState(
                            query = query,
                            hint = "可搜「松」「日」「蛇」「官」「文」查看经典占梦故事。",
                            onClear = { query = "" },
                            onAskAi = { onAskAi("请讲讲古代关于梦见「${query.trim()}」的解梦典故。") }
                        )
                    }
                } else {
                    items(ancientStories) { st ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onAskAi("请用生动现代白话给我讲讲《玉匣记·集古梦兆》里的典故「${st.title}」：${st.content.take(120)}")
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = IvorySurface,
                            border = BorderStroke(1.dp, SubtleBorder)
                        ) {
                            Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("《${st.title}》", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                                    Text("点此听 AI 讲典故 ›", fontSize = 10.5.sp, color = JadeGood)
                                }
                                Text(st.content, fontSize = 12.sp, lineHeight = 18.sp, color = InkText)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------- 4. 属相配婚全书（联动本命档案 + 冲合 + 行嫁大利月 + 车轿安床 + 不将吉日） ----------
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ZodiacMatchPage(
    cal: CalendarSnapshot,
    userProfile: UserProfile,
    onInspectDateOnBoard: (LocalDate) -> Unit,
    onAskAi: (String) -> Unit,
    modifier: Modifier
) {
    var subTab by remember { mutableIntStateOf(0) } // 0=生肖冲合与车轿方, 1=不将吉日·禁婚年·周堂
    var maleIdx by remember(userProfile) {
        mutableIntStateOf(if (userProfile.enabled && userProfile.isMale) userProfile.zodiacIndex else 4)
    }
    var femaleIdx by remember(userProfile) {
        mutableIntStateOf(if (userProfile.enabled && !userProfile.isMale) userProfile.zodiacIndex else 9)
    }
    var zoomDiagram by remember { mutableStateOf<Pair<String, String>?>(null) }
    val result = remember(maleIdx, femaleIdx) { ZodiacMatchEngine.evaluate(maleIdx, femaleIdx) }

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
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = subTab == 0, onClick = { subTab = 0 }, label = { Text("生肖冲合与车轿方", fontSize = 12.sp) })
                FilterChip(selected = subTab == 1, onClick = { subTab = 1 }, label = { Text("不将吉日 · 禁婚年 · 周堂", fontSize = 12.sp) })
            }
        }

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

        if (subTab == 0) {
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
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { zoomDiagram = "《玉匣记·嫁娶不将图》（p.160）" to "yuxiaji_pages/page_160.webp" },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Text("看原书嫁娶不将图", fontSize = 11.sp, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { zoomDiagram = "《玉匣记·嫁娶周堂图》（p.163）" to "yuxiaji_pages/page_163.webp" },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Text("看原书嫁娶周堂图", fontSize = 11.sp, maxLines = 1)
                            }
                        }
                        Text("注：以上婚俗方位整理自《玉匣记·卷三》，现代办婚礼以双方舒心方便为主。", fontSize = 10.5.sp, color = MutedInk)
                    }
                }
            }
        } else {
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
}

// ---------- 5. 阳宅风水与交互式 3×3 洛书九宫飞星盘（按农历岁次 + 点击格子弹详解） ----------
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FengShuiPage(cal: CalendarSnapshot, userProfile: UserProfile, modifier: Modifier) {
    val activeLunarYear = cal.lunarDate.year
    var houseIdx by remember(userProfile) { mutableIntStateOf(userProfile.houseIndex) }
    var gridMode by remember { mutableIntStateOf(0) } // 0=流年, 1=流月, 2=流日, 3=流时
    var inspectingCell by remember { mutableStateOf<FengShuiEngine.LuoShuCell?>(null) }

    val sectors = remember(houseIdx) { FengShuiEngine.baZhaiSectors(houseIdx) }
    val yearStar = remember(activeLunarYear) { FengShuiEngine.yearZiBai(activeLunarYear) }
    val monthStar = remember(activeLunarYear, cal.lunarDate.month) {
        FengShuiEngine.monthZiBai(activeLunarYear, cal.lunarDate.month)
    }
    val dayStar = remember(cal.effectiveDate) { FengShuiEngine.dayZiBai(cal.effectiveDate) }
    val hourStar = remember(cal.effectiveDate, cal.shichen.number) {
        FengShuiEngine.hourZiBai(cal.effectiveDate, cal.shichen.number)
    }
    val spirits = remember(activeLunarYear) { FengShuiEngine.annualSpirits(activeLunarYear) }
    val activeCenter = when (gridMode) {
        0 -> yearStar
        1 -> monthStar
        2 -> dayStar
        else -> hourStar
    }
    val activeModeLabel = when (gridMode) {
        0 -> "${cal.lunarDate.ganZhiYear}年流年盘"
        1 -> "${cal.lunarDate.monthText}流月盘"
        2 -> "今日(${cal.dayGanZhi.text})流日盘"
        else -> "${cal.shichen.name}流时盘"
    }
    val luoShuCells = remember(activeCenter.number) { FengShuiEngine.luoShuFlyingGrid(activeCenter.number) }

    if (inspectingCell != null) {
        val cell = inspectingCell!!
        val star = cell.flyingStar
        val practicalTip = when (star.number) {
            1 -> "人缘与桃花文昌位：适合放干净桌面、插鲜花或作为日常社交接待区，保持清爽明亮。"
            2 -> "二黑病符位：重在保持通风干净、不堆旧药杂物，尽量减少在此方剧烈敲打装修。"
            3 -> "三碧是非位：适合低调收纳、减少杂乱堆积，心态平和可化小口舌。"
            4 -> "四绿文昌位：极适合放书桌、电脑办公或绿植，利于读书备考、写方案与灵感创作。"
            5 -> "五黄煞位：宜静不宜动，保持干净整洁少折腾，忌大拆大改与重物长期震动。"
            6 -> "六白偏财驿马位：适合放置常用公文包、工作台或金属摆件，利差旅洽谈与职场晋升。"
            7 -> "七赤破军位：注意锁好门窗、管好重要财务单据，宜清爽简洁。"
            8 -> "八白正财位：适合作为客厅聚气区或常活动空间，光线明亮、暖色点缀更旺家气。"
            else -> "九紫喜庆位：当旺喜神方，极适合客厅常坐、暖光照明或添置喜庆饰品旺感情人缘。"
        }
        AlertDialog(
            onDismissRequest = { inspectingCell = null },
            containerColor = IvorySurface,
            title = {
                Text(
                    text = "${cell.direction} · ${star.name}",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (star.isAuspicious) JadeGood else VermilionPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("所属盘面：$activeModeLabel（原宫数：${cell.basePalaceNum}）", fontSize = 11.5.sp, color = MutedInk)
                    Text("飞星五行：属${star.element} · ${if (star.isAuspicious) "吉星照临" else "宜静慎用"}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InkText)
                    HorizontalDivider(color = SubtleBorder)
                    Text("原典星性：${star.plainNote}", fontSize = 12.5.sp, lineHeight = 18.sp, color = InkText)
                    Surface(shape = RoundedCornerShape(8.dp), color = if (star.isAuspicious) JadeBg else GoldBg) {
                        Text(
                            text = "💡 现代居家布置建议：$practicalTip",
                            fontSize = 12.sp,
                            lineHeight = 17.5.sp,
                            color = InkText,
                            modifier = Modifier.padding(9.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { inspectingCell = null }) { Text("知道了") }
            }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Visual interactive 3x3 LuoShu Flying Star Square (传统上南下北)
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = IvorySurface),
                border = BorderStroke(1.dp, SubtleBorder)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("《洛书》九宫飞星盘（上南下北 · 点击任意方位看详解）", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(selected = gridMode == 0, onClick = { gridMode = 0 }, label = { Text("${cal.lunarDate.ganZhiYear}年盘", fontSize = 11.sp) })
                        FilterChip(selected = gridMode == 1, onClick = { gridMode = 1 }, label = { Text("${cal.lunarDate.monthText}月盘", fontSize = 11.sp) })
                        FilterChip(selected = gridMode == 2, onClick = { gridMode = 2 }, label = { Text("今日(${cal.dayGanZhi.text})日盘", fontSize = 11.sp) })
                        FilterChip(selected = gridMode == 3, onClick = { gridMode = 3 }, label = { Text("${cal.shichen.name}时盘", fontSize = 11.sp) })
                    }
                    Text(
                        text = "入中宫：${activeCenter.name}（属${activeCenter.element}）· ${activeCenter.plainNote}",
                        fontSize = 11.sp,
                        lineHeight = 15.5.sp,
                        color = MutedInk
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Interactive 3x3 grid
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
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { inspectingCell = cell },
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
                                                text = "${star.element} · ${if (star.isAuspicious) "吉" else "慎"} ›",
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

        // Annual FengShui Spirits (太岁/岁破/三煞/大将军 · 按农历岁次)
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = GoldBg),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("${activeLunarYear} ${spirits.yearGanZhi} 年家神煞方位（卷三 p.174-178）", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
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
                        color = if (isNow) HighlightRowBg else IvorySurface,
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

// ---------- 9. 六十年《地母经》全 60 甲子原诗与专属白话（按农历岁次 + 快速年份输入） ----------
@Composable
private fun DimuJingPage(cal: CalendarSnapshot, modifier: Modifier) {
    var queryYear by remember(cal.lunarDate.year) { mutableIntStateOf(cal.lunarDate.year) }
    var searchText by remember { mutableStateOf("") }
    val selectedFull = remember(queryYear) { YuXiaJiAssetRepository.dimuForSolarYear(queryYear) }
    val selectedSummary = remember(queryYear) { DimuJingCatalog.forYear(queryYear) }
    val all60 = remember { YuXiaJiAssetRepository.allDimu60() }
    val filtered60 = remember(searchText, all60) {
        YuXiaJiAssetRepository.searchDimu60(searchText)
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
                Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${queryYear} · ${selectedFull?.ganZhi ?: selectedSummary.ganZhi}", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                    YearInputStepper(
                        year = queryYear,
                        minYear = 1900,
                        maxYear = 2100,
                        suffixText = "年",
                        onYearChange = { queryYear = it }
                    )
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
                placeholder = { Text("搜任意年份或干支（如：2026、2032、丙午、桑麻）", fontSize = 12.5.sp) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = VermilionPrimary) },
                trailingIcon = {
                    if (searchText.isNotEmpty()) {
                        IconButton(onClick = { searchText = "" }) {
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
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Text("完整六十甲子《地母经》全收录（共 ${filtered60.size} / 60 年 · 卷四 p.241-257）", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
        }

        if (filtered60.isEmpty()) {
            item {
                EmptySearchState(
                    query = searchText,
                    hint = "可输入 1900–2100 任意年份（如 2032）或干支名（如 丙午、甲子）。",
                    onClear = { searchText = "" }
                )
            }
        } else {
            items(filtered60, key = { it.index }) { item ->
                val itemPlain = remember(item.index, item.verse) {
                    DimuJingCatalog.buildPlainNoteFromVerse(item.ganZhi, item.verse)
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = IvorySurface,
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${item.index + 1}. ${item.ganZhi}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                            Text("对应公历：${item.sampleYears}", fontSize = 11.sp, color = MutedInk)
                        }
                        Text(item.verse, fontSize = 12.sp, lineHeight = 18.sp, color = InkText)
                        Text("💡 $itemPlain", fontSize = 11.sp, lineHeight = 16.sp, color = MutedInk)
                    }
                }
            }
        }
    }
}
