package com.xiaoliuren.app.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ZoomIn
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.xiaoliuren.app.core.AuthenticTalisman
import com.xiaoliuren.app.core.BookChapter
import com.xiaoliuren.app.core.CalendarSnapshot
import com.xiaoliuren.app.core.ClassicBookDiagram
import com.xiaoliuren.app.core.SmartChineseSearch
import com.xiaoliuren.app.core.YuXiaJiAssetRepository
import com.xiaoliuren.app.ui.theme.ArtPaperBg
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
        YuXiaJiAssetRepository.searchTalismans(searchQuery, selectedGroup)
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
                            .background(ArtPaperBg)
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
            placeholder = { Text("搜 55 道原图符箓（如：6、初六、噩梦、灶、床、出行）", fontSize = 12.5.sp) },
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
            if (filtered.isEmpty()) {
                item {
                    EmptySearchState(
                        query = searchQuery,
                        hint = "试试搜「6」「初六」「噩梦」「镇宅」「灶」「床」「出行」。",
                        onClear = {
                            searchQuery = ""
                            selectedGroup = "全部"
                        },
                        onAskAi = { onAskAi("请讲解《玉匣记》里和「${searchQuery.trim()}」相关的传统符箓文献。") }
                    )
                }
            } else {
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
                    .background(ArtPaperBg),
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
 * Complete 4-Volume, 257-Page 《玉匣记》 Full-Book Encyclopedia with Full-Screen Reader,
 * Search Keyword Highlighting, Font Size Switcher, Copy, Prev/Next Chapter, and Classic Diagrams.
 */
@Composable
fun FullBookEncyclopediaPage(
    onAskAi: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var mode by remember { mutableIntStateOf(0) } // 0 = 全文检索阅读, 1 = 原书经典图谱
    var query by remember { mutableStateOf("") }
    var diagramQuery by remember { mutableStateOf("") }
    var selectedVolume by remember { mutableStateOf("全部") }
    var selectedDiagramVolume by remember { mutableStateOf("全部") }
    var readingChapter by remember { mutableStateOf<BookChapter?>(null) }
    var viewingDiagram by remember { mutableStateOf<ClassicBookDiagram?>(null) }
    var readerFontSize by remember { mutableFloatStateOf(15f) } // 13f / 15f / 18f

    val allChapters = remember { YuXiaJiAssetRepository.allChapters() }
    val volumes = remember { YuXiaJiAssetRepository.volumes() }
    val hits = remember(query, selectedVolume) {
        YuXiaJiAssetRepository.searchFullBook(query, selectedVolume, limit = 200)
    }
    val filteredDiagrams = remember(diagramQuery, selectedDiagramVolume) {
        val pool = if (selectedDiagramVolume == "全部") {
            YuXiaJiAssetRepository.CLASSIC_DIAGRAMS
        } else {
            YuXiaJiAssetRepository.CLASSIC_DIAGRAMS.filter { it.volume == selectedDiagramVolume }
        }
        val q = diagramQuery.trim()
        if (q.isEmpty()) pool
        else pool.mapNotNull { dg ->
            val sc = SmartChineseSearch.scoreRecord(
                rawQuery = q,
                primaryTitle = dg.title,
                originalText = dg.plainNote,
                categoryTag = dg.volume
            )
            if (sc > 0) dg to sc else null
        }.sortedByDescending { it.second }.map { it.first }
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
        val currentIdx = remember(ch.id, allChapters) { allChapters.indexOfFirst { it.id == ch.id } }
        val prevCh = if (currentIdx > 0) allChapters[currentIdx - 1] else null
        val nextCh = if (currentIdx in 0 until allChapters.lastIndex) allChapters[currentIdx + 1] else null

        FullScreenChapterReaderDialog(
            chapter = ch,
            highlightQuery = query,
            fontSizeSp = readerFontSize,
            onCycleFontSize = {
                readerFontSize = when {
                    readerFontSize < 14f -> 15f
                    readerFontSize < 17f -> 18f
                    else -> 13f
                }
            },
            onCopy = {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText(ch.title, "${ch.title}（${ch.volume} · 第${ch.page}页）\n\n${ch.content}"))
                Toast.makeText(context, "已复制本章原典全文", Toast.LENGTH_SHORT).show()
            },
            hasPrev = prevCh != null,
            hasNext = nextCh != null,
            onPrev = { prevCh?.let { readingChapter = it } },
            onNext = { nextCh?.let { readingChapter = it } },
            onAskAi = {
                readingChapter = null
                onAskAi("请结合《玉匣记》${ch.volume}第${ch.page}页「${ch.title}」的原典内容，用通俗白话给我系统讲解一遍，并说明现代生活如何参考。")
            },
            onDismiss = { readingChapter = null }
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
                label = { Text("全书四卷原文 (${allChapters.size}篇)", fontSize = 12.sp) }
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
                placeholder = { Text("全文检索 257 页（支持无空格如「观音圣诞」「搬家」「鹤神」）", fontSize = 12.sp) },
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
                if (hits.isEmpty()) {
                    item {
                        EmptySearchState(
                            query = query,
                            hint = "试试切换为「全部」卷次或使用更简短的关键词（如「搬家」「观音」「鹤神」「周堂」）。",
                            onClear = {
                                query = ""
                                selectedVolume = "全部"
                            },
                            onAskAi = { onAskAi("请在《绘图全本玉匣记》中帮我检索并讲解关于「${query.trim()}」的原典记载。") }
                        )
                    }
                } else {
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
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                        if (hit.chapter.pageAssets.isNotEmpty()) {
                                            Surface(shape = RoundedCornerShape(4.dp), color = GoldBg) {
                                                Text(
                                                    text = "含${hit.chapter.pageAssets.size}图",
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = GoldAccent,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Surface(shape = RoundedCornerShape(4.dp), color = JadeBg) {
                                            Text(
                                                text = "${hit.chapter.volume} · p.${hit.chapter.page}",
                                                fontSize = 10.sp,
                                                color = JadeGood,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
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
            }
        } else {
            // Classic original scanned book diagrams (53 authentic woodblock pages with search & volume filter!)
            OutlinedTextField(
                value = diagramQuery,
                onValueChange = { diagramQuery = it },
                placeholder = { Text("搜原书古图（如：五行相生、八卦、洛书、节气、周堂、十干、六壬）", fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = VermilionPrimary) },
                trailingIcon = {
                    if (diagramQuery.isNotEmpty()) {
                        IconButton(onClick = { diagramQuery = "" }) {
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
                    .padding(horizontal = 12.dp, vertical = 2.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("全部", "卷三", "卷一", "卷二", "卷四").forEach { v ->
                    val cnt = if (v == "全部") YuXiaJiAssetRepository.CLASSIC_DIAGRAMS.size
                    else YuXiaJiAssetRepository.CLASSIC_DIAGRAMS.count { it.volume == v }
                    FilterChip(
                        selected = selectedDiagramVolume == v,
                        onClick = { selectedDiagramVolume = v },
                        label = { Text("$v($cnt)", fontSize = 11.5.sp) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (filteredDiagrams.isEmpty()) {
                    item {
                        EmptySearchState(
                            query = diagramQuery,
                            hint = "可搜「五行」「相生」「八卦」「洛书」「节气」「十干」「十二支」「周堂」「符」。",
                            onClear = {
                                diagramQuery = ""
                                selectedDiagramVolume = "全部"
                            }
                        )
                    }
                } else {
                    items(filteredDiagrams, key = { it.id }) { dg ->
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
                                        .background(ArtPaperBg)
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
}

@Composable
private fun FullScreenChapterReaderDialog(
    chapter: BookChapter,
    highlightQuery: String,
    fontSizeSp: Float,
    onCycleFontSize: () -> Unit,
    onCopy: () -> Unit,
    hasPrev: Boolean,
    hasNext: Boolean,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onAskAi: () -> Unit,
    onDismiss: () -> Unit
) {
    val highlightBg = GoldAccent.copy(alpha = 0.28f)
    val highlightFg = VermilionPrimary
    val paragraphs = remember(chapter.id, chapter.content) {
        chapter.content.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
    }
    var zoomPageAsset by remember(chapter.id) { mutableStateOf<String?>(null) }
    val scrollState = rememberScrollState()
    LaunchedEffect(chapter.id) {
        scrollState.scrollTo(0)
    }

    if (zoomPageAsset != null) {
        val pNum = zoomPageAsset!!.substringAfter("page_").substringBefore(".webp").toIntOrNull() ?: chapter.page
        ZoomableAssetViewerDialog(
            title = "${chapter.title} · 原书第 $pNum 页",
            primaryAsset = zoomPageAsset!!,
            caption = "${chapter.volume} · 故宫本校勘本高清书影（双指捏合缩放）",
            onDismiss = { zoomPageAsset = null }
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = PaperBackground
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Reader Bar
                Surface(color = IvorySurface) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = chapter.title,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = VermilionPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${chapter.volume} · 原书第 ${chapter.page} 页 · 字号 ${fontSizeSp.toInt()}sp",
                                fontSize = 11.sp,
                                color = MutedInk
                            )
                        }
                        IconButton(onClick = onCycleFontSize) {
                            Icon(Icons.Rounded.FormatSize, contentDescription = "切换字号", tint = InkText)
                        }
                        IconButton(onClick = onCopy) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "复制全文", tint = InkText)
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "关闭阅读器", tint = InkText)
                        }
                    }
                }
                HorizontalDivider(color = SubtleBorder)

                // Immersive selectable body with inline authentic woodblock thumbnails & clean paragraph spacing!
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(scrollState)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (chapter.pageAssets.isNotEmpty()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = GoldBg,
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f))
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "🖼️ 本章原书古图 / 书影（共 ${chapter.pageAssets.size} 页 · 点击高清放大）",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VermilionPrimary
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    chapter.pageAssets.forEach { asset ->
                                        val pNum = asset.substringAfter("page_").substringBefore(".webp").toIntOrNull() ?: chapter.page
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.clickable { zoomPageAsset = asset }
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .width(88.dp)
                                                    .height(122.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(ArtPaperBg)
                                            ) {
                                                AssetBitmapImage(
                                                    assetPath = asset,
                                                    contentDescription = "第${pNum}页原图",
                                                    contentScale = ContentScale.Crop,
                                                    sampleSize = 4,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(3.dp))
                                            Text("第${pNum}页 ›", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = VermilionPrimary)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    SelectionContainer {
                        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            paragraphs.forEach { para ->
                                val annotated = remember(para, highlightQuery, highlightFg, highlightBg) {
                                    buildHighlightedChapterText(para, highlightQuery, highlightFg, highlightBg)
                                }
                                Text(
                                    text = annotated,
                                    fontSize = fontSizeSp.sp,
                                    lineHeight = (fontSizeSp * 1.68f).sp,
                                    color = InkText
                                )
                            }
                        }
                    }
                }

                // Bottom navigation bar
                HorizontalDivider(color = SubtleBorder)
                Surface(color = IvorySurface) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onPrev,
                            enabled = hasPrev,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Rounded.ChevronLeft, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text("上一篇", fontSize = 12.sp)
                        }
                        Button(
                            onClick = onAskAi,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("让 AI 白话精讲", fontSize = 12.sp, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onNext,
                            enabled = hasNext,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("下一篇", fontSize = 12.sp)
                            Icon(Icons.Rounded.ChevronRight, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

private fun buildHighlightedChapterText(
    content: String,
    rawQuery: String,
    highlightFg: Color,
    highlightBg: Color
): AnnotatedString {
    val q = SmartChineseSearch.normalize(rawQuery)
    if (q.isEmpty()) return AnnotatedString(content)
    val terms = buildList {
        val primaries = SmartChineseSearch.extractPrimaryTerms(q)
        addAll(primaries)
        primaries.forEach { t ->
            addAll(SmartChineseSearch.synonymsFor(t))
            addAll(SmartChineseSearch.extractSubTokens(t))
        }
    }.filter { it.isNotBlank() }.distinct().sortedByDescending { it.length }

    val normContent = SmartChineseSearch.normalize(content)
    val spans = mutableListOf<IntRange>()
    for (term in terms) {
        var idx = normContent.indexOf(term)
        while (idx >= 0) {
            val end = (idx + term.length).coerceAtMost(content.length)
            spans.add(idx until end)
            idx = normContent.indexOf(term, end)
        }
    }
    if (spans.isEmpty()) return AnnotatedString(content)

    return buildAnnotatedString {
        append(content)
        spans.forEach { range ->
            addStyle(
                SpanStyle(
                    fontWeight = FontWeight.Bold,
                    color = highlightFg,
                    background = highlightBg
                ),
                start = range.first,
                end = range.last + 1
            )
        }
    }
}
