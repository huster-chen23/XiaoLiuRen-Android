package com.xiaoliuren.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiaoliuren.app.ui.theme.InkText
import com.xiaoliuren.app.ui.theme.IvorySurface
import com.xiaoliuren.app.ui.theme.MutedInk
import com.xiaoliuren.app.ui.theme.SoftCardBg
import com.xiaoliuren.app.ui.theme.SubtleBorder
import com.xiaoliuren.app.ui.theme.VermilionPrimary

/**
 * Fast year picker supporting direct 4-digit input plus -10/-1/+1/+10 stepping,
 * avoiding tedious single-year taps across decades.
 */
@Composable
fun YearInputStepper(
    year: Int,
    minYear: Int,
    maxYear: Int,
    suffixText: String = "",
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
        OutlinedButton(
            onClick = { onYearChange((year - 10).coerceIn(minYear, maxYear)) },
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
            shape = RoundedCornerShape(8.dp)
        ) { Text("-10", fontSize = 11.sp) }
        OutlinedButton(
            onClick = { onYearChange((year - 1).coerceIn(minYear, maxYear)) },
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
            shape = RoundedCornerShape(8.dp)
        ) { Text("-1", fontSize = 11.sp) }

        OutlinedTextField(
            value = text,
            onValueChange = { raw ->
                val digits = raw.filter(Char::isDigit).take(4)
                text = digits
                digits.toIntOrNull()?.takeIf { it in minYear..maxYear }?.let(onYearChange)
            },
            singleLine = true,
            suffix = if (suffixText.isNotBlank()) {
                { Text(suffixText, fontSize = 11.sp, color = MutedInk) }
            } else null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = VermilionPrimary,
                unfocusedBorderColor = SubtleBorder,
                focusedContainerColor = IvorySurface,
                unfocusedContainerColor = IvorySurface
            ),
            modifier = Modifier.weight(1f)
        )

        OutlinedButton(
            onClick = { onYearChange((year + 1).coerceIn(minYear, maxYear)) },
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
            shape = RoundedCornerShape(8.dp)
        ) { Text("+1", fontSize = 11.sp) }
        OutlinedButton(
            onClick = { onYearChange((year + 10).coerceIn(minYear, maxYear)) },
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
            shape = RoundedCornerShape(8.dp)
        ) { Text("+10", fontSize = 11.sp) }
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
