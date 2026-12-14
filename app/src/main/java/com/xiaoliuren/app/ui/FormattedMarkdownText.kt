package com.xiaoliuren.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaoliuren.app.ui.theme.CrimsonBad
import com.xiaoliuren.app.ui.theme.GoldAccent
import com.xiaoliuren.app.ui.theme.GoldBg
import com.xiaoliuren.app.ui.theme.InkText
import com.xiaoliuren.app.ui.theme.JadeBg
import com.xiaoliuren.app.ui.theme.JadeGood
import com.xiaoliuren.app.ui.theme.MutedInk
import com.xiaoliuren.app.ui.theme.SoftCardBg
import com.xiaoliuren.app.ui.theme.SubtleBorder
import com.xiaoliuren.app.ui.theme.TableHeaderBg
import com.xiaoliuren.app.ui.theme.TableSurfaceBg
import com.xiaoliuren.app.ui.theme.VermilionPrimary

/**
 * Animated breathing dot (动态呼吸灯): pulses vividly when active, breathes gently when idle.
 */
@Composable
fun BreathingDot(
    color: Color,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "breathing_dot")
    val pulseScale by transition.animateFloat(
        initialValue = if (isActive) 0.85f else 0.95f,
        targetValue = if (isActive) 1.55f else 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isActive) 900 else 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    val haloAlpha by transition.animateFloat(
        initialValue = if (isActive) 0.45f else 0.28f,
        targetValue = if (isActive) 0.08f else 0.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isActive) 900 else 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "halo_alpha"
    )

    Box(
        modifier = modifier.size(14.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .scale(pulseScale)
                .alpha(haloAlpha)
                .clip(CircleShape)
                .background(color)
        )
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
    }
}

/**
 * Collapsible AI thinking process panel with breathing light and expand/collapse arrow.
 */
@Composable
fun ThinkingProcessCard(
    title: String,
    thinkingContent: String,
    isThinkingActive: Boolean = false,
    initiallyExpanded: Boolean = false,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(initiallyExpanded) }
    androidx.compose.runtime.LaunchedEffect(isThinkingActive, thinkingContent.isNotEmpty()) {
        if (isThinkingActive && thinkingContent.isNotEmpty()) {
            expanded = true
        }
    }
    val dotColor = if (isThinkingActive) VermilionPrimary else JadeGood
    val bgColor = if (isThinkingActive) GoldBg else JadeBg

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = BorderStroke(
            1.dp,
            if (isThinkingActive) GoldAccent.copy(alpha = 0.4f) else JadeGood.copy(alpha = 0.25f)
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = thinkingContent.isNotBlank()) { expanded = !expanded }
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    BreathingDot(color = dotColor, isActive = isThinkingActive)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = title,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isThinkingActive) VermilionPrimary else JadeGood
                    )
                }
                if (thinkingContent.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (expanded) "收起思考" else "查看思考",
                            fontSize = 11.sp,
                            color = MutedInk
                        )
                        Icon(
                            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = MutedInk,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(visible = expanded && thinkingContent.isNotBlank()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 10.dp, end = 10.dp, bottom = 10.dp)
                ) {
                    HorizontalDivider(color = SubtleBorder.copy(alpha = 0.7f))
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = thinkingContent,
                        fontSize = 11.5.sp,
                        lineHeight = 17.sp,
                        color = MutedInk
                    )
                }
            }
        }
    }
}

/**
 * Clean native Compose Markdown renderer for AI replies:
 * renders #, ##, ### headings, **bold**, `code`, bullet/numbered lists, quotes, dividers, and pipe tables
 * without exposing raw Markdown symbols.
 */
@Composable
fun FormattedMarkdownText(
    markdown: String,
    modifier: Modifier = Modifier
) {
    val lines = remember(markdown) { markdown.replace("\r\n", "\n").split("\n") }
    val ink = InkText
    val vermilion = VermilionPrimary
    val codeBg = SoftCardBg

    SelectionContainer {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            var i = 0
            while (i < lines.size) {
                val rawLine = lines[i]
                val trimmed = rawLine.trim()

                when {
                    trimmed.isEmpty() -> {
                        Spacer(modifier = Modifier.height(2.dp))
                        i++
                    }
                    trimmed == "---" || trimmed == "***" || trimmed == "___" -> {
                        HorizontalDivider(
                            color = SubtleBorder,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                        i++
                    }
                    trimmed.startsWith("### ") -> {
                        val headingText = trimmed.removePrefix("### ").trim()
                        val headingColor = when {
                            headingText.contains("❌") || headingText.contains("避") || headingText.contains("别") -> CrimsonBad
                            headingText.contains("⭐") || headingText.contains("黄金") -> JadeGood
                            else -> vermilion
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = parseInlineMarkdown(headingText, ink, vermilion, codeBg),
                            fontSize = 14.5.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = headingColor
                        )
                        i++
                    }
                    trimmed.startsWith("## ") -> {
                        val headingText = trimmed.removePrefix("## ").trim()
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .width(3.5.dp)
                                    .height(16.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(vermilion)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = parseInlineMarkdown(headingText, ink, vermilion, codeBg),
                                fontSize = 15.5.sp,
                                lineHeight = 21.sp,
                                fontWeight = FontWeight.Bold,
                                color = ink
                            )
                        }
                        i++
                    }
                    trimmed.startsWith("# ") -> {
                        val headingText = trimmed.removePrefix("# ").trim()
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = parseInlineMarkdown(headingText, ink, vermilion, codeBg),
                            fontSize = 16.5.sp,
                            lineHeight = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = vermilion
                        )
                        i++
                    }
                    trimmed.startsWith("> ") -> {
                        val quoteText = trimmed.removePrefix("> ").trim()
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            color = GoldBg,
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.3f))
                        ) {
                            Text(
                                text = parseInlineMarkdown(quoteText, ink, vermilion, codeBg),
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                color = ink,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                        i++
                    }
                    trimmed.startsWith("- ") || trimmed.startsWith("* ") || trimmed.startsWith("• ") -> {
                        val itemText = trimmed.drop(2).trim()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 7.dp)
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(vermilion.copy(alpha = 0.75f))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = parseInlineMarkdown(itemText, ink, vermilion, codeBg),
                                fontSize = 14.sp,
                                lineHeight = 21.sp,
                                color = ink,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        i++
                    }
                    trimmed.matches(Regex("^\\d+\\.\\s+.*")) -> {
                        val dotIdx = trimmed.indexOf('.')
                        val numPrefix = trimmed.substring(0, dotIdx + 1)
                        val itemText = trimmed.substring(dotIdx + 1).trim()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 2.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = numPrefix,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = vermilion,
                                modifier = Modifier.width(22.dp)
                            )
                            Text(
                                text = parseInlineMarkdown(itemText, ink, vermilion, codeBg),
                                fontSize = 14.sp,
                                lineHeight = 21.sp,
                                color = ink,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        i++
                    }
                    trimmed.startsWith("|") && trimmed.endsWith("|") -> {
                        val tableRows = mutableListOf<List<String>>()
                        while (i < lines.size) {
                            val t = lines[i].trim()
                            if (!t.startsWith("|") || !t.endsWith("|")) break
                            val cells = t.trim('|').split("|").map { it.trim() }
                            val isSeparator = cells.all { cell -> cell.isNotEmpty() && cell.all { it == '-' || it == ':' } }
                            if (!isSeparator) tableRows.add(cells)
                            i++
                        }
                        if (tableRows.isNotEmpty()) {
                            MarkdownTableBlock(tableRows, ink, vermilion, codeBg)
                        }
                    }
                    else -> {
                        Text(
                            text = parseInlineMarkdown(trimmed, ink, vermilion, codeBg),
                            fontSize = 14.sp,
                            lineHeight = 21.sp,
                            color = ink
                        )
                        i++
                    }
                }
            }
        }
    }
}

@Composable
private fun MarkdownTableBlock(
    rows: List<List<String>>,
    ink: Color,
    vermilion: Color,
    codeBg: Color
) {
    val colCount = rows.maxOfOrNull { it.size } ?: return
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = TableSurfaceBg,
        border = BorderStroke(1.dp, SubtleBorder)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            rows.forEachIndexed { rowIdx, cells ->
                val isHeader = rowIdx == 0
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (isHeader) TableHeaderBg else Color.Transparent)
                        .padding(horizontal = 6.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (c in 0 until colCount) {
                        val cellText = cells.getOrElse(c) { "" }
                        Text(
                            text = parseInlineMarkdown(cellText, ink, vermilion, codeBg),
                            fontSize = 11.5.sp,
                            lineHeight = 15.sp,
                            fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal,
                            color = ink,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 2.dp)
                        )
                    }
                }
                if (rowIdx < rows.lastIndex) {
                    HorizontalDivider(color = SubtleBorder.copy(alpha = 0.7f))
                }
            }
        }
    }
}

private fun parseInlineMarkdown(
    text: String,
    inkColor: Color,
    accentColor: Color,
    codeBgColor: Color
): AnnotatedString = buildAnnotatedString {
    var i = 0
    while (i < text.length) {
        when {
            text.startsWith("**", i) -> {
                val end = text.indexOf("**", i + 2)
                if (end > i + 2) {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = inkColor)) {
                        append(text.substring(i + 2, end))
                    }
                    i = end + 2
                } else {
                    append(text[i])
                    i++
                }
            }
            text[i] == '`' -> {
                val end = text.indexOf('`', i + 1)
                if (end > i + 1) {
                    withStyle(
                        SpanStyle(
                            fontWeight = FontWeight.SemiBold,
                            color = accentColor,
                            background = codeBgColor
                        )
                    ) {
                        append(" ${text.substring(i + 1, end)} ")
                    }
                    i = end + 1
                } else {
                    append(text[i])
                    i++
                }
            }
            else -> {
                append(text[i])
                i++
            }
        }
    }
}
