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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaoliuren.app.core.AuthenticTalisman
import com.xiaoliuren.app.core.BookChapter
import com.xiaoliuren.app.core.CalendarSnapshot
import com.xiaoliuren.app.core.ClassicBookDiagram
import com.xiaoliuren.app.core.YuXiaJiAssetRepository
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

/**
 * Full 55-talisman authentic woodblock gallery with real scanned PDF images, pinch-to-zoom,
 * full original page view, today's auto-matched talismans, and complete original text.
 */
@Composable
fun AuthenticTalismansPage(
    cal: CalendarSnapshot,
    onAskAi: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedGroup by remember { mutableStateOf("全部") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedTalisman by remember { mutableStateOf<AuthenticTalisman?>(null) }
    var zoomTalisman by remember { mutableStateOf<AuthenticTalisman?>(null) }

    val allGroups = remember { YuXiaJiAssetRepository.talismanGroups() }
    val todayTianshi = remember(cal.lunarDate.day) {
        YuXiaJiAssetRepository.todayTianshiTalisman(cal.lunarDate.day)
    }
    val todayDream = remember(cal.dayGanZhi.branch) {
        YuXiaJiAssetRepository.todayDreamTalisman(cal.dayGanZhi.branch)
    }
    val filtered = remember(selectedGroup, searchQuery) {
        val q = searchQuery.trim()
        YuXiaJiAssetRepository.talismansByGroup(selectedGroup).filter { t ->
            q.isEmpty() || t.name.contains(q) || t.originalText.contains(q) || t.culturalNote.contains(q)
        }
    }

    if (zoomTalisman != null) {
        val zt = zoomTalisman!!
        ZoomableAssetViewerDialog(
            title = zt.name,
            primaryAsset = zt.imageAsset,
            secondaryFullPageAsset = zt.pageAsset,
            caption = "${zt.source}\n敕咒：${zt.incantation}",
            onDismiss = { zoomTalisman = null }
        )
    }

    if (selectedTalisman != null) {
        val t = selectedTalisman!!
        AlertDialog(
            onDismissRequest = { selectedTalisman = null },
            title = {
                Column {
                    Text(t.name, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                    Text(t.source, fontSize = 11.sp, color = MutedInk)
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(230.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFF9F4E8))
                            .clickable {
                                zoomTalisman = t
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        AssetBitmapImage(
                            assetPath = t.imageAsset,
                            contentDescription = t.name,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(6.dp)
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xB3000000),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.ZoomIn, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("点击高清放大 / 看整页", fontSize = 10.sp, color = Color.White)
                            }
                        }
                    }

                    Surface(shape = RoundedCornerShape(8.dp), color = GoldBg) {
                        Text(
                            text = "原书敕咒：${t.incantation}",
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            fontWeight = FontWeight.Medium,
                            color = InkText,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                    Text(
                        text = "原典正文：\n${t.originalText}",
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = InkText
                    )
                    Text(
                        text = t.culturalNote,
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        color = MutedInk
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    selectedTalisman = null
                    zoomTalisman = t
                }) {
                    Text("放大原图")
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        selectedTalisman = null
                        onAskAi("请详细讲解《玉匣记》中的「${t.name}」原典来历、使用仪轨和现代文化理解。")
                    }) {
                        Text("问 AI")
                    }
                    TextButton(onClick = { selectedTalisman = null }) {
                        Text("关闭")
                    }
                }
            }
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("搜索全书 55 道原图符箓（如：初六、恶梦、灶、床、出行）", fontSize = 12.5.sp) },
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
                .padding(horizontal = 12.dp, vertical = 6.dp)
        )

        // Category chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            allGroups.forEach { grp ->
                val count = YuXiaJiAssetRepository.talismansByGroup(grp).size
                FilterChip(
                    selected = selectedGroup == grp,
                    onClick = { selectedGroup = grp },
                    label = { Text("$grp ($count)", fontSize = 11.5.sp) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Today's auto-matched talismans highlight banner
            if (selectedGroup == "全部" && searchQuery.isBlank() && (todayTianshi != null || todayDream != null)) {
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = GoldBg),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f))
                    ) {
                        Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "今日农历${cal.lunarDate.dayText} · ${cal.dayGanZhi.branch}日 对应原书典藏符图",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = VermilionPrimary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                todayTianshi?.let { t ->
                                    OutlinedButton(
                                        onClick = { selectedTalisman = t },
                                        modifier = Modifier.weight(1f),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                                    ) {
                                        Text("${cal.lunarDate.dayText}祛病符原图 ›", fontSize = 11.5.sp, maxLines = 1)
                                    }
                                }
                                todayDream?.let { t ->
                                    OutlinedButton(
                                        onClick = { selectedTalisman = t },
                                        modifier = Modifier.weight(1f),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                                    ) {
                                        Text("${cal.dayGanZhi.branch}日镇恶梦符 ›", fontSize = 11.5.sp, maxLines = 1)
                                    }
                                }
                            }
                            Text(
                                text = "文化声明：全部 55 道符图均高清裁自故宫本校勘本《绘图全本玉匣记》原版书影，供传统文献赏析与定心参考，生病请务必科学就医。",
                                fontSize = 10.5.sp,
                                lineHeight = 15.sp,
                                color = MutedInk
                            )
                        }
                    }
                }
            }

            // 2-column authentic image gallery
            val rows = filtered.chunked(2)
            items(rows) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { item ->
                        AuthenticTalismanGridCard(
                            item = item,
                            onClick = { selectedTalisman = item },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthenticTalismanGridCard(
    item: AuthenticTalisman,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = IvorySurface),
        border = BorderStroke(1.dp, SubtleBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.82f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFF9F4E8)),
                contentAlignment = Alignment.Center
            ) {
                AssetBitmapImage(
                    assetPath = item.imageAsset,
                    contentDescription = item.name,
                    contentScale = ContentScale.Fit,
                    sampleSize = 1,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = item.name,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = InkText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.source,
                fontSize = 10.sp,
                color = MutedInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Complete 4-Volume, 257-Page 《玉匣记》 Full-Book Encyclopedia Reader, Search Engine & Classic Original Diagrams Gallery.
 */
@Composable
fun FullBookEncyclopediaPage(
    onAskAi: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var mode by remember { mutableStateOf(0) } // 0 = 全文检索阅读, 1 = 原书经典图谱
    var query by remember { mutableStateOf("") }
    var selectedVolume by remember { mutableStateOf("全部") }
    var readingChapter by remember { mutableStateOf<BookChapter?>(null) }
    var viewingDiagram by remember { mutableStateOf<ClassicBookDiagram?>(null) }

    val volumes = remember { YuXiaJiAssetRepository.volumes() }
    val hits = remember(query, selectedVolume) {
        YuXiaJiAssetRepository.searchFullBook(query, selectedVolume, limit = 150)
    }

    if (viewingDiagram != null) {
        val dg = viewingDiagram!!
        ZoomableAssetViewerDialog(
            title = dg.title,
            primaryAsset = dg.pageAsset,
            caption = "${dg.source} · ${dg.plainNote}",
            onDismiss = { viewingDiagram = null }
        )
    }

    if (readingChapter != null) {
        val ch = readingChapter!!
        AlertDialog(
            onDismissRequest = { readingChapter = null },
            title = {
                Column {
                    Text(ch.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                    Text("${ch.volume} · 原书第 ${ch.page} 页", fontSize = 11.sp, color = MutedInk)
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(380.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = ch.content,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        color = InkText
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    readingChapter = null
                    onAskAi("请结合《玉匣记》${ch.volume}第${ch.page}页「${ch.title}」的原典内容，用通俗白话给我系统讲解一遍，并说明现代生活如何参考。")
                }) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("让 AI 白话精讲")
                }
            },
            dismissButton = {
                TextButton(onClick = { readingChapter = null }) {
                    Text("关闭")
                }
            }
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Mode switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = mode == 0,
                onClick = { mode = 0 },
                label = { Text("全书四卷原文 (${YuXiaJiAssetRepository.allChapters().size}篇)", fontSize = 12.sp) }
            )
            FilterChip(
                selected = mode == 1,
                onClick = { mode = 1 },
                label = { Text("原书经典图谱 (${YuXiaJiAssetRepository.CLASSIC_DIAGRAMS.size}页)", fontSize = 12.sp) }
            )
        }

        if (mode == 0) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("全文检索 257 页原典（如：观音圣诞、鹤神、嫁娶不将、金符经）", fontSize = 12.5.sp) },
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
                    .padding(horizontal = 12.dp, vertical = 2.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                volumes.forEach { v ->
                    FilterChip(
                        selected = selectedVolume == v,
                        onClick = { selectedVolume = v },
                        label = { Text(v, fontSize = 11.5.sp) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(hits, key = { it.chapter.id }) { hit ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { readingChapter = hit.chapter },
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
                                Text(
                                    text = hit.chapter.title,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VermilionPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(shape = RoundedCornerShape(4.dp), color = JadeBg) {
                                    Text(
                                        text = "${hit.chapter.volume} · p.${hit.chapter.page}",
                                        fontSize = 10.sp,
                                        color = JadeGood,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = hit.snippet,
                                fontSize = 11.5.sp,
                                lineHeight = 16.5.sp,
                                color = MutedInk,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        } else {
            // Classic original scanned book diagrams
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(YuXiaJiAssetRepository.CLASSIC_DIAGRAMS, key = { it.id }) { dg ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewingDiagram = dg },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = IvorySurface),
                        border = BorderStroke(1.dp, SubtleBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(74.dp)
                                    .height(104.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFF9F4E8))
                            ) {
                                AssetBitmapImage(
                                    assetPath = dg.pageAsset,
                                    contentDescription = dg.title,
                                    contentScale = ContentScale.Crop,
                                    sampleSize = 4,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(dg.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = VermilionPrimary)
                                Text(dg.source, fontSize = 11.sp, color = JadeGood, fontWeight = FontWeight.Medium)
                                Text(dg.plainNote, fontSize = 11.5.sp, lineHeight = 16.sp, color = MutedInk)
                                Text("点击双指高清放大查阅原页 ›", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = VermilionPrimary)
                            }
                        }
                    }
                }
            }
        }
    }
}
