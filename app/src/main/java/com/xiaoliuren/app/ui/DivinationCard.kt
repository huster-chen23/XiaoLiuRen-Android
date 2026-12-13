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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Schedule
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
import com.xiaoliuren.app.core.XiaoLiuRenResult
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

@Composable
fun DivinationCard(
    result: XiaoLiuRenResult,
    modifier: Modifier = Modifier
) {
    var showPoems by remember { mutableStateOf(false) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = IvorySurface),
        border = BorderStroke(1.dp, SubtleBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header: Title & Lunar/Solar time
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "小六壬 · 今日宜忌卡",
                        style = MaterialTheme.typography.titleMedium,
                        color = VermilionPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${result.snapshot.solarDateText} ${result.snapshot.weekdayText} · ${result.snapshot.lunarDate.shortText} ${result.snapshot.shichen.name}",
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
            SectionLabel("【卦路】月宫 → 日宫 → 时宫")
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

            // 【应期】日宫应期数字换算真实日期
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
            Spacer(modifier = Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                result.responseDates.forEach { entry ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFF5EFE4)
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

            // 【方位】
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFF3ECE0))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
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

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = SubtleBorder)

            // Expandable 8-line poems
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showPoems = !showPoems }
                    .padding(top = 8.dp, bottom = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "查看三宫传统歌诀（8句）",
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
        color = if (highlight) Color(0xFFFDF2EF) else Color(0xFFF6F1E7),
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
            .background(Color(0xFFF6F1E7))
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
