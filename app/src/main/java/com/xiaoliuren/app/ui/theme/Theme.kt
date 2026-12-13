package com.xiaoliuren.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val PaperBackground = Color(0xFFF7F3EB)
val IvorySurface = Color(0xFFFFFDF9)
val SubtleBorder = Color(0xFFE5DCCB)
val VermilionPrimary = Color(0xFFA83228)
val InkText = Color(0xFF24211E)
val MutedInk = Color(0xFF6B6258)
val JadeGood = Color(0xFF28664E)
val JadeBg = Color(0xFFEDF6F1)
val CrimsonBad = Color(0xFFA83228)
val CrimsonBg = Color(0xFFFDF0EE)
val GoldAccent = Color(0xFFB5822D)
val GoldBg = Color(0xFFFBF5E7)

private val XiaoLiuRenColorScheme = lightColorScheme(
    primary = VermilionPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF7E1DE),
    onPrimaryContainer = Color(0xFF5D1712),
    secondary = JadeGood,
    onSecondary = Color.White,
    secondaryContainer = JadeBg,
    onSecondaryContainer = Color(0xFF184433),
    background = PaperBackground,
    onBackground = InkText,
    surface = IvorySurface,
    onSurface = InkText,
    surfaceVariant = Color(0xFFEFE8DA),
    onSurfaceVariant = MutedInk,
    outline = SubtleBorder
)

private val XiaoLiuRenTypography = Typography(
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        color = InkText
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        color = InkText
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 22.sp,
        color = InkText
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = InkText
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

@Composable
fun XiaoLiuRenTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = XiaoLiuRenColorScheme,
        typography = XiaoLiuRenTypography,
        content = content
    )
}
