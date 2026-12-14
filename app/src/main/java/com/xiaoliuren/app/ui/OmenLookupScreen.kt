package com.xiaoliuren.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaoliuren.app.core.OmenCategory
import com.xiaoliuren.app.core.ShichenInfo
import com.xiaoliuren.app.core.YuXiaJiEngine
import com.xiaoliuren.app.ui.theme.GoldAccent
import com.xiaoliuren.app.ui.theme.GoldBg
import com.xiaoliuren.app.ui.theme.HighlightRowBg
import com.xiaoliuren.app.ui.theme.InkText
import com.xiaoliuren.app.ui.theme.IvorySurface
import com.xiaoliuren.app.ui.theme.MutedInk
import com.xiaoliuren.app.ui.theme.SubtleBorder
import com.xiaoliuren.app.ui.theme.VermilionPrimary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OmenLookupScreen(
    currentShichen: ShichenInfo,
    onAskAi: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf(OmenCategory.EYE_TWITCH) }
    var showAllCategories by remember { mutableStateOf(false) }
    val allEntries = remember(selectedCategory) { YuXiaJiEngine.allOmensForCategory(selectedCategory) }
    val currentEntry = remember(selectedCategory, currentShichen.number) {
        YuXiaJiEngine.lookupOmenEntry(selectedCategory, currentShichen.number)
    }

    Column(modifier = modifier.fillMaxSize()) {
        // 12-category selector with expand-all toggle so the last 4 categories are never hidden
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "选择杂占类目（共 12 类 · 当前：${selectedCategory.title}）",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MutedInk
                )
                Text(
                    text = if (showAllCategories) "收起 ▲" else "展开全部12类 ▼",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = VermilionPrimary,
                    modifier = Modifier.clickable { showAllCategories = !showAllCategories }
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            if (showAllCategories) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    OmenCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.title, fontSize = 12.sp) }
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OmenCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.title, fontSize = 12.5.sp) }
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Current shichen highlighted card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = GoldBg),
                    border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.55f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "《玉匣记·${selectedCategory.title}》",
                                style = MaterialTheme.typography.titleMedium,
                                color = VermilionPrimary
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = VermilionPrimary
                            ) {
                                Text(
                                    text = "当前 · ${currentShichen.name}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${selectedCategory.subtitle} · ${currentShichen.rangeText}",
                            fontSize = 11.sp,
                            color = MutedInk
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = currentEntry.original,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkText
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "释义：${currentEntry.plainNote}",
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = MutedInk
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                onAskAi("我现在（${currentShichen.name}）遇到了「${selectedCategory.title}」，《玉匣记》原典云：「${currentEntry.original}」。请结合今日小六壬排盘，给我接地气的细解与温和提醒。")
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("让 AI 结合今日卦象细解当前征兆", fontSize = 12.sp)
                        }
                    }
                }
            }

            // Full 12-shichen reference table
            item {
                Text(
                    text = "十二时辰完整原典对照（卷四 · 点击任意时辰可问 AI）",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = VermilionPrimary,
                    modifier = Modifier.padding(top = 4.dp)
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
                        allEntries.forEachIndexed { idx, (sc, entry) ->
                            val isNow = sc.number == currentShichen.number
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (isNow) HighlightRowBg else Color.Transparent)
                                    .clickable {
                                        onAskAi("我在「${sc.name}（${sc.rangeText}）」遇到了《玉匣记·${selectedCategory.title}》（原典：${entry.original}），请结合今日小六壬帮我解读一下。")
                                    }
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.width(64.dp)) {
                                    Text(
                                        text = if (isNow) "${sc.name} ⬅" else sc.name,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isNow) VermilionPrimary else InkText
                                    )
                                    Text(
                                        text = sc.shortRange,
                                        fontSize = 10.sp,
                                        color = MutedInk
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.original,
                                        fontSize = 13.sp,
                                        fontWeight = if (isNow) FontWeight.SemiBold else FontWeight.Medium,
                                        color = InkText
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = entry.plainNote,
                                        fontSize = 11.sp,
                                        lineHeight = 15.5.sp,
                                        color = MutedInk
                                    )
                                }
                            }
                            if (idx < allEntries.lastIndex) {
                                HorizontalDivider(color = SubtleBorder.copy(alpha = 0.7f))
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "注：以上原典整理自《绘图全本玉匣记·卷四》，灰色小字为现代白话释义，仅供传统文化趣味参考；若眼跳、耳鸣频繁持续，请注意休息或咨询医生。",
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    color = MutedInk,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                )
            }
        }
    }
}
