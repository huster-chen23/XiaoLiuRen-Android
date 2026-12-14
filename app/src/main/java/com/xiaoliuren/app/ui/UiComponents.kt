package com.xiaoliuren.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaoliuren.app.ui.theme.ArtPaperBg
import com.xiaoliuren.app.ui.theme.GoldAccent
import com.xiaoliuren.app.ui.theme.GoldBg
import com.xiaoliuren.app.ui.theme.InkText
import com.xiaoliuren.app.ui.theme.IvorySurface
import com.xiaoliuren.app.ui.theme.MutedInk
import com.xiaoliuren.app.ui.theme.SoftCardBg
import com.xiaoliuren.app.ui.theme.SubtleBorder
import com.xiaoliuren.app.ui.theme.VermilionPrimary

/**
 * Compact touch-friendly step button without Material3 OutlinedButton's 64dp MinWidth bloat,
 * preventing sibling text fields and labels from ever getting crushed into blank boxes.
 */
@Composable
fun CompactStepButton(
    label: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(38.dp)
            .widthIn(min = 36.dp)
            .clickable(enabled = enabled) { onClick() },
        shape = RoundedCornerShape(9.dp),
        color = SoftCardBg,
        border = BorderStroke(1.dp, if (enabled) SubtleBorder else SubtleBorder.copy(alpha = 0.4f))
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (enabled) VermilionPrimary else MutedInk.copy(alpha = 0.5f),
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

/**
 * Spacious, never-crushed 4-digit year input + fast -10/-1/+1/+10 stepping.
 * Uses BasicTextField inside a clean bordered Surface so all 4 digits are always 100% visible
 * on every screen width and inside dialogs.
 */
@Composable
fun YearInputStepper(
    year: Int,
    minYear: Int,
    maxYear: Int,
    suffixText: String = "年",
    onYearChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var text by remember(year) { mutableStateOf(year.toString()) }

    LaunchedEffect(year) {
        if (text.toIntOrNull() != year) {
            text = year.toString()
        }
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        CompactStepButton(
            label = "-10",
            enabled = year > minYear,
            onClick = { onYearChange((year - 10).coerceIn(minYear, maxYear)) }
        )
        CompactStepButton(
            label = "-1",
            enabled = year > minYear,
            onClick = { onYearChange((year - 1).coerceIn(minYear, maxYear)) }
        )

        Surface(
            modifier = Modifier
                .weight(1f)
                .height(38.dp),
            shape = RoundedCornerShape(9.dp),
            color = IvorySurface,
            border = BorderStroke(1.2.dp, VermilionPrimary.copy(alpha = 0.55f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                BasicTextField(
                    value = text,
                    onValueChange = { raw ->
                        val digits = raw.filter(Char::isDigit).take(4)
                        text = digits
                        digits.toIntOrNull()?.takeIf { it in minYear..maxYear }?.let(onYearChange)
                    },
                    singleLine = true,
                    textStyle = TextStyle(
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkText,
                        textAlign = TextAlign.Center
                    ),
                    cursorBrush = SolidColor(VermilionPrimary),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.width(52.dp)
                )
                if (suffixText.isNotBlank()) {
                    Text(
                        text = suffixText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MutedInk,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        CompactStepButton(
            label = "+1",
            enabled = year < maxYear,
            onClick = { onYearChange((year + 1).coerceIn(minYear, maxYear)) }
        )
        CompactStepButton(
            label = "+10",
            enabled = year < maxYear,
            onClick = { onYearChange((year + 10).coerceIn(minYear, maxYear)) }
        )
    }
}

/**
 * Unified empty search result state across all 8 search modules.
 */
@Composable
fun EmptySearchState(
    query: String,
    hint: String = "换个更简短的核心词试试，或清空筛选条件。",
    onClear: () -> Unit,
    onAskAi: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = SoftCardBg,
        border = BorderStroke(1.dp, SubtleBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.SearchOff,
                contentDescription = null,
                tint = MutedInk,
                modifier = Modifier.size(30.dp)
            )
            Text(
                text = if (query.isNotBlank()) "未找到与「${query.trim().take(16)}」匹配的条目" else "暂无符合条件的条目",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = InkText,
                textAlign = TextAlign.Center
            )
            Text(
                text = hint,
                fontSize = 11.5.sp,
                lineHeight = 16.sp,
                color = MutedInk,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onClear, shape = RoundedCornerShape(10.dp)) {
                    Text("清空搜索", fontSize = 12.sp)
                }
                if (onAskAi != null && query.isNotBlank()) {
                    Button(onClick = onAskAi, shape = RoundedCornerShape(10.dp)) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("直接问 AI", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

/**
 * Reusable horizontal thumbnail strip of authentic woodblock book diagrams embedded right inside toolboxes.
 * Each item is Triple(title, assetPath, caption).
 */
@Composable
fun BookDiagramStripCard(
    headerTitle: String,
    items: List<Triple<String, String, String>>,
    modifier: Modifier = Modifier
) {
    var zooming by remember { mutableStateOf<Triple<String, String, String>?>(null) }

    if (zooming != null) {
        val z = zooming!!
        ZoomableAssetViewerDialog(
            title = z.first,
            primaryAsset = z.second,
            caption = z.third,
            onDismiss = { zooming = null }
        )
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(13.dp),
        color = GoldBg,
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.42f))
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(
                text = "🖼️ $headerTitle（点击缩略图高清放大）",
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
                items.forEach { entry ->
                    Surface(
                        modifier = Modifier
                            .width(102.dp)
                            .clickable { zooming = entry },
                        shape = RoundedCornerShape(9.dp),
                        color = IvorySurface,
                        border = BorderStroke(1.dp, SubtleBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(114.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(ArtPaperBg)
                            ) {
                                AssetBitmapImage(
                                    assetPath = entry.second,
                                    contentDescription = entry.first,
                                    contentScale = ContentScale.Crop,
                                    sampleSize = 4,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = entry.first,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = InkText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
