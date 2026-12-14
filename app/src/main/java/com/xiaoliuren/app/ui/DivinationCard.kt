package com.xiaoliuren.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaoliuren.app.core.Palace
import com.xiaoliuren.app.core.ShichenScheduleEntry
import com.xiaoliuren.app.core.XiaoLiuRenResult
import com.xiaoliuren.app.core.YuXiaJiAssetRepository
import com.xiaoliuren.app.core.YuXiaJiDailyInfo
import com.xiaoliuren.app.ui.theme.ArtPaperBg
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
import com.xiaoliuren.app.ui.theme.TableHeaderBg
import com.xiaoliuren.app.ui.theme.TableStripeBg
import com.xiaoliuren.app.ui.theme.TableSurfaceBg
import com.xiaoliuren.app.ui.theme.VermilionPrimary

@Composable
fun DivinationCard(
    result: XiaoLiuRenResult,
    modifier: Modifier = Modifier,
    showYuXiaJiCard: Boolean = true,
    onOpenSettings: (() -> Unit)? = null,
    onOpenToolboxModule: ((ToolboxModule) -> Unit)? = null
) {
    var showPoems by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = IvorySurface),
            border = BorderStroke(1.dp, SubtleBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                // Header: Title & Lunar/Solar time
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "小六壬 · 全天宜忌盘",
                            style = MaterialTheme.typography.titleMedium,
                            color = VermilionPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${result.snapshot.effectiveSolarDateText} ${result.snapshot.effectiveWeekdayText} · ${result.snapshot.lunarDate.shortText}（${result.snapshot.dayGanZhi.text}日）",
                            style = MaterialTheme.typography.labelMedium,
                            color = MutedInk
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (result.dayPalace.isAuspicious) JadeBg else CrimsonBg
                    ) {
                        Text(
                            text = if (result.dayPalace.isAuspicious) "日宫偏吉" else "日宫慎行",
                            color = if (result.dayPalace.isAuspicious) JadeGood else CrimsonBad,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 【卦路】 月宫 → 日宫 → 时宫
                SectionLabel("【卦路】月宫 → 日宫 → 时宫（${result.snapshot.shichen.name}）")
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                PalaceBadge(role = "月宫", palace = result.monthPalace, modifier = Modifier.weight(1f))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = MutedInk,
                    modifier = Modifier.size(14.dp)
                )
                PalaceBadge(role = "日宫", palace = result.dayPalace, highlight = true, modifier = Modifier.weight(1f))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = MutedInk,
                    modifier = Modifier.size(14.dp)
                )
                PalaceBadge(role = "时宫", palace = result.hourPalace, modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 【判词】
            SectionLabel("【判词】日宫 + 时宫")
            Spacer(modifier = Modifier.height(4.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = GoldBg,
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.28f))
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = result.verdict,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = InkText
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "五行关系：${result.fiveElementRelation}",
                        fontSize = 11.sp,
                        color = MutedInk
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 【宜忌卡】两列清单
            SectionLabel("【宜忌卡】")
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                YiJiColumn(
                    title = "宜",
                    items = result.suitableList,
                    accentColor = JadeGood,
                    bgColor = JadeBg,
                    modifier = Modifier.weight(1f)
                )
                YiJiColumn(
                    title = "忌",
                    items = result.avoidList,
                    accentColor = CrimsonBad,
                    bgColor = CrimsonBg,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

                // 【全天十二时辰排盘表】高密度一屏尽览 12 时辰
                SectionLabel("【全天十二时辰盘】一屏速览（⭐推荐 / ⭐⭐黄金吉时 / ⬅当前）")
                Spacer(modifier = Modifier.height(4.dp))
                ShichenScheduleTable(rows = result.hourlySchedule)

                Spacer(modifier = Modifier.height(12.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = VermilionPrimary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    SectionLabel("【应期】日宫「${result.dayPalace.displayName}」数字（${result.dayPalace.responseNumbersText}）")
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "💡 什么是应期：指今天起卦、筹划或问及的事情，最容易在几天后迎来结果、回音或关键节点。日宫「${result.dayPalace.displayName}」主数「${result.dayPalace.responseNumbersText}」，对应以下 ${result.dayPalace.responseDays.joinToString("/") { "+${it}天" }} 三个重点观察日：",
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    color = MutedInk
                )
                Spacer(modifier = Modifier.height(5.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    result.responseDates.forEach { entry ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            color = SoftCardBg
                        ) {
                            Text(
                                text = entry.displayText,
                                fontSize = 12.sp,
                                color = InkText,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 【方位】保留原提示 + 补充八卦方位白话对照
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(SoftCardBg)
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Explore,
                            contentDescription = null,
                            tint = VermilionPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "【方位】${result.directionHint}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = InkText
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "💡 方位白话：「坤方」即西南方，「巽」即东南方，「艮」即东北方，「乾」即西北方，「离」即正南方，「坎」即正北方。寻物、求财或外出谈事可优先朝吉方留意。",
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        color = MutedInk
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = SubtleBorder)

                // Expandable 8-line poems (《玉匣记·卷四·李淳风六壬时课》)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showPoems = !showPoems }
                        .padding(top = 8.dp, bottom = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "查看三宫歌诀（8句 · 源出《玉匣记·李淳风六壬时课》）",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MutedInk
                    )
                    Icon(
                        imageVector = if (showPoems) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = MutedInk,
                        modifier = Modifier.size(18.dp)
                    )
                }

                AnimatedVisibility(visible = showPoems) {
                    Column(
                        modifier = Modifier.padding(top = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PoemRow("月宫·${result.monthPalace.displayName}", result.monthPalace)
                        PoemRow("日宫·${result.dayPalace.displayName}", result.dayPalace)
                        PoemRow("时宫·${result.hourPalace.displayName}", result.hourPalace)
                    }
                }
            }
        }

        if (showYuXiaJiCard) {
            YuXiaJiDailyCard(
                info = result.yuXiaJi,
                fourPillars = result.snapshot.fourPillarsText,
                onOpenToolboxModule = onOpenToolboxModule
            )
        }
    }
}

@Composable
private fun ShichenScheduleTable(rows: List<ShichenScheduleEntry>) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = TableSurfaceBg,
        border = BorderStroke(1.dp, SubtleBorder)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Compact table header (~24dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TableHeaderBg)
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("时辰", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = InkText, modifier = Modifier.weight(0.16f))
                Text("时宫/黄道", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = InkText, modifier = Modifier.weight(0.22f))
                Text("✅ 宜 / ❌ 忌（详细建议）", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = InkText, modifier = Modifier.weight(0.62f))
            }

            rows.forEachIndexed { idx, row ->
                val rowBg = when {
                    row.isCurrent -> HighlightRowBg
                    row.starLevel == 2 -> JadeBg
                    idx % 2 == 1 -> TableStripeBg
                    else -> Color.Transparent
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(rowBg)
                        .padding(horizontal = 6.dp, vertical = 3.5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Col 1 (16%): 时辰 + 时间 + ⬅当前/星标
                    Column(modifier = Modifier.weight(0.16f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = row.shichen.branch,
                                fontSize = 11.5.sp,
                                lineHeight = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (row.isCurrent) VermilionPrimary else InkText
                            )
                            if (row.isCurrent) {
                                Text(
                                    text = "⬅",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VermilionPrimary
                                )
                            } else if (row.starLevel == 2) {
                                Text(text = "⭐⭐", fontSize = 8.5.sp)
                            } else if (row.starLevel == 1) {
                                Text(text = "⭐", fontSize = 8.5.sp)
                            }
                        }
                        Text(
                            text = row.shichen.shortRange,
                            fontSize = 9.sp,
                            lineHeight = 11.sp,
                            color = if (row.isCurrent) VermilionPrimary else MutedInk
                        )
                    }

                    // Col 2 (22%): 时宫 + 黄道标记 + 六神/应期
                    Column(modifier = Modifier.weight(0.22f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = row.palace.displayName,
                                fontSize = 11.5.sp,
                                lineHeight = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (row.palace.isAuspicious) JadeGood else CrimsonBad
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Surface(
                                shape = RoundedCornerShape(3.dp),
                                color = if (row.huangDao.isAuspicious) JadeBg else TableHeaderBg
                            ) {
                                Text(
                                    text = if (row.huangDao.isAuspicious) "黄" else "黑",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (row.huangDao.isAuspicious) JadeGood else MutedInk,
                                    modifier = Modifier.padding(horizontal = 3.dp, vertical = 0.5.dp)
                                )
                            }
                        }
                        Text(
                            text = "${row.palace.sixGod}·${row.palace.responseNumbersText}",
                            fontSize = 9.sp,
                            lineHeight = 11.sp,
                            color = MutedInk
                        )
                    }

                    // Col 3 (62%): Rich detailed 宜 / 忌
                    Column(modifier = Modifier.weight(0.62f)) {
                        Text(
                            text = "宜：${row.conciseSuitable}",
                            fontSize = 10.5.sp,
                            lineHeight = 13.sp,
                            fontWeight = if (row.isCurrent || row.starLevel == 2) FontWeight.SemiBold else FontWeight.Normal,
                            color = InkText
                        )
                        Text(
                            text = "忌：${row.conciseAvoid}",
                            fontSize = 10.sp,
                            lineHeight = 12.5.sp,
                            color = CrimsonBad.copy(alpha = 0.88f)
                        )
                    }
                }
                if (idx < rows.lastIndex) {
                    HorizontalDivider(color = SubtleBorder.copy(alpha = 0.65f))
                }
            }
        }
    }
}

@Composable
fun YuXiaJiDailyCard(
    info: YuXiaJiDailyInfo,
    fourPillars: String = "",
    onOpenToolboxModule: ((ToolboxModule) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var zoomMansionArt by remember { mutableStateOf(false) }
    val mansionAsset = remember(info.mansion.name) {
        YuXiaJiAssetRepository.mansionPortraitAsset(info.mansion.name)
    }

    if (zoomMansionArt) {
        ZoomableAssetViewerDialog(
            title = "今日值日星宿 · ${info.mansion.name}（${info.mansion.palaceGroup}）",
            primaryAsset = mansionAsset,
            caption = "原诀：${info.mansion.poemCouple}\n白话：${info.mansion.plainMeaning}",
            onDismiss = { zoomMansionArt = false }
        )
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = IvorySurface),
        border = BorderStroke(1.dp, SubtleBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.AutoStories,
                        contentDescription = null,
                        tint = VermilionPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "《玉匣记》今日择日黄历",
                        style = MaterialTheme.typography.titleMedium,
                        color = VermilionPrimary
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (info.jianChu.isHuangDao) JadeBg else GoldBg
                ) {
                    Text(
                        text = "${info.jianChu.name}日 · ${if (info.jianChu.isHuangDao) "黄道" else "黑道"}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (info.jianChu.isHuangDao) JadeGood else GoldAccent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            if (fourPillars.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = onOpenToolboxModule != null) {
                            onOpenToolboxModule?.invoke(ToolboxModule.SIXTY_JIAZI)
                        },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "四柱：$fourPillars（纳音：${info.dayGanZhi.naYin}）",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = InkText,
                        modifier = Modifier.weight(1f)
                    )
                    if (onOpenToolboxModule != null) {
                        Text("六十甲子 ›", fontSize = 10.5.sp, color = VermilionPrimary, fontWeight = FontWeight.SemiBold)
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
            }
            Text(
                text = "建除：${info.jianChu.summary}",
                fontSize = 12.sp,
                color = InkText
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "💡 白话：${info.jianChu.plainMeaning}",
                fontSize = 11.sp,
                lineHeight = 16.sp,
                color = MutedInk
            )
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                color = if (info.jinFuStar.isAuspicious) JadeBg else SoftCardBg
            ) {
                Text(
                    text = "《金符经》九星值日：${info.jinFuStar.name} · ${info.jinFuStar.summary}",
                    fontSize = 11.sp,
                    lineHeight = 15.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (info.jinFuStar.isAuspicious) JadeGood else InkText,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                color = SoftCardBg
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "冲煞：${info.clashText} · 喜神：${info.joyGodMood}",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = InkText
                    )
                    Text(
                        text = "日贵人(白天)：${info.dayNobleText} ｜ 夜贵人(晚间)：${info.nightNobleText}",
                        fontSize = 10.5.sp,
                        color = MutedInk
                    )
                    Text(
                        text = "太白游方：${info.taiBaiDirection} ｜ 鹤神游方：${info.heShenDirection}",
                        fontSize = 10.5.sp,
                        color = MutedInk
                    )
                    Text(
                        text = "人神所在：${info.renShenLocation}",
                        fontSize = 10.5.sp,
                        color = MutedInk
                    )
                }
            }

            if (info.festivalOrZhai.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = onOpenToolboxModule != null) {
                            onOpenToolboxModule?.invoke(ToolboxModule.DEITY_CALENDAR)
                        },
                    shape = RoundedCornerShape(8.dp),
                    color = GoldBg,
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        info.festivalOrZhai.forEach { f ->
                            Text(text = "🕯️ $f", fontSize = 11.5.sp, fontWeight = FontWeight.Medium, color = InkText)
                        }
                        if (onOpenToolboxModule != null) {
                            Text("查看全年 155 条神诞与十斋日 ›", fontSize = 10.sp, color = VermilionPrimary, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // Taboo warnings (杨公忌 / 月忌 / 赤口 / 探病忌)
            if (info.tabooWarnings.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = onOpenToolboxModule != null) {
                            onOpenToolboxModule?.invoke(ToolboxModule.ALL_SPIRITS_AUDIT)
                        },
                    shape = RoundedCornerShape(10.dp),
                    color = CrimsonBg,
                    border = BorderStroke(1.dp, CrimsonBad.copy(alpha = 0.35f))
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = CrimsonBad,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "今日玉匣忌日提醒",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CrimsonBad
                                )
                            }
                            if (onOpenToolboxModule != null) {
                                Text("11项冷门深煞体检 ›", fontSize = 10.sp, color = CrimsonBad, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        info.tabooWarnings.forEach { warn ->
                            Text(text = "• $warn", fontSize = 12.sp, color = InkText)
                        }
                    }
                }
            } else if (onOpenToolboxModule != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenToolboxModule(ToolboxModule.ALL_SPIRITS_AUDIT) },
                    shape = RoundedCornerShape(8.dp),
                    color = SoftCardBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("今日无常规高频忌日", fontSize = 11.5.sp, color = JadeGood, fontWeight = FontWeight.Medium)
                        Text("查 11 项卷二冷门深煞体检 ›", fontSize = 10.5.sp, color = VermilionPrimary, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Auspicious tags (天德 / 月德 / 天喜 / 天赦 / 月财)
            if (info.auspiciousTags.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = JadeBg
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "今日吉神照临（卷二）",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = JadeGood
                        )
                        info.auspiciousTags.forEach { tag ->
                            Text(text = "• $tag", fontSize = 12.sp, color = InkText)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 诸神方位四宫格（卷三）
            SectionLabel("诸神方位（《玉匣记·卷三》）")
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DirectionTile("财神", info.directions.wealthGod, JadeGood, JadeBg, Modifier.weight(1f))
                DirectionTile("喜神", info.directions.joyGod, VermilionPrimary, CrimsonBg, Modifier.weight(1f))
                DirectionTile("福神", info.directions.fortuneGod, GoldAccent, GoldBg, Modifier.weight(1f))
                DirectionTile("避五鬼", info.directions.avoidGhost, MutedInk, SoftCardBg, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "💡 方位怎么用：求财谈钱优先朝财神方，约会/办事求顺朝喜神方，求安稳朝福神方，重大决定尽量避开五鬼方（八卦：艮=东北、乾=西北、坤=西南、离=正南、巽=东南）。",
                fontSize = 10.5.sp,
                lineHeight = 15.sp,
                color = MutedInk
            )

            Spacer(modifier = Modifier.height(10.dp))

            // 二十八宿值日（卷一 · 附原书名将木刻画缩略图，点可高清放大）
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { zoomMansionArt = true },
                shape = RoundedCornerShape(10.dp),
                color = SoftCardBg
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(66.dp)
                            .height(58.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(ArtPaperBg),
                        contentAlignment = Alignment.Center
                    ) {
                        AssetBitmapImage(
                            assetPath = mansionAsset,
                            contentDescription = info.mansion.name,
                            sampleSize = 2,
                            modifier = Modifier.fillMaxSize().padding(2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "二十八宿：${info.mansion.name}（${info.mansion.palaceGroup}）",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = InkText
                            )
                            Text(
                                text = if (info.mansion.isAuspicious) "星宿吉" else "星宿慎",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (info.mansion.isAuspicious) JadeGood else CrimsonBad
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "原诀：${info.mansion.poemCouple}",
                            fontSize = 11.sp,
                            color = InkText.copy(alpha = 0.85f)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "💡 白话：${info.mansion.plainMeaning}（点此放大星宿原画 ›）",
                            fontSize = 10.5.sp,
                            lineHeight = 15.sp,
                            color = MutedInk
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 彭祖百忌（卷二）
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = SoftCardBg
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "彭祖百忌（《玉匣记·卷二》）",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = VermilionPrimary
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "${info.pengZuFull}；${info.jianChu.pengZuLine}。",
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = InkText
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "💡 白话：${info.pengZuPlainFull}",
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        color = MutedInk
                    )
                }
            }
        }
    }
}

@Composable
private fun DirectionTile(
    label: String,
    value: String,
    accent: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = bg
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, fontSize = 10.sp, color = MutedInk)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = accent
            )
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = VermilionPrimary
    )
}

@Composable
private fun PalaceBadge(
    role: String,
    palace: Palace,
    highlight: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = if (highlight) HighlightRowBg else SoftCardBg,
        border = BorderStroke(
            width = if (highlight) 1.2.dp else 1.dp,
            color = if (highlight) VermilionPrimary.copy(alpha = 0.55f) else SubtleBorder
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = role, fontSize = 10.sp, color = MutedInk)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = palace.displayName,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = if (palace.isAuspicious) JadeGood else CrimsonBad
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${palace.sixGod} · ${palace.fiveElement}",
                fontSize = 11.sp,
                color = InkText
            )
        }
    }
}

@Composable
private fun YiJiColumn(
    title: String,
    items: List<String>,
    accentColor: Color,
    bgColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = bgColor
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(accentColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (title == "宜") "今日宜行" else "今日慎避",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = accentColor
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            items.forEach { item ->
                Row(
                    modifier = Modifier.padding(vertical = 2.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = "• ",
                        color = accentColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = item,
                        color = InkText,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun PoemRow(label: String, palace: Palace) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(SoftCardBg)
            .padding(8.dp)
    ) {
        Text(
            text = "$label（${palace.sixGod}/${palace.fiveElement} · ${palace.nature}）",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = VermilionPrimary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = palace.poemJoined,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            color = InkText
        )
    }
}
