package com.xiaoliuren.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Immutable
data class AppColorPalette(
    val isDark: Boolean,
    val paperBackground: Color,
    val ivorySurface: Color,
    val subtleBorder: Color,
    val vermilionPrimary: Color,
    val inkText: Color,
    val mutedInk: Color,
    val jadeGood: Color,
    val jadeBg: Color,
    val crimsonBad: Color,
    val crimsonBg: Color,
    val goldAccent: Color,
    val goldBg: Color,
    val softCardBg: Color,
    val highlightRowBg: Color,
    val tableHeaderBg: Color,
    val tableStripeBg: Color,
    val tableSurfaceBg: Color,
    val artPaperBg: Color
)

val LightAppPalette = AppColorPalette(
    isDark = false,
    paperBackground = Color(0xFFF7F3EB),
    ivorySurface = Color(0xFFFFFDF9),
    subtleBorder = Color(0xFFE5DCCB),
    vermilionPrimary = Color(0xFFA83228),
    inkText = Color(0xFF24211E),
    mutedInk = Color(0xFF6B6258),
    jadeGood = Color(0xFF28664E),
    jadeBg = Color(0xFFEDF6F1),
    crimsonBad = Color(0xFFA83228),
    crimsonBg = Color(0xFFFDF0EE),
    goldAccent = Color(0xFFB5822D),
    goldBg = Color(0xFFFBF5E7),
    softCardBg = Color(0xFFF6F1E7),
    highlightRowBg = Color(0xFFFDF0EA),
    tableHeaderBg = Color(0xFFEFE7D7),
    tableStripeBg = Color(0xFFF7F2E7),
    tableSurfaceBg = Color(0xFFFAF6EE),
    artPaperBg = Color(0xFFF9F4E8)
)

val DarkAppPalette = AppColorPalette(
    isDark = true,
    paperBackground = Color(0xFF141210),
    ivorySurface = Color(0xFF1E1B18),
    subtleBorder = Color(0xFF352F29),
    vermilionPrimary = Color(0xFFE2665A),
    inkText = Color(0xFFEDE5D8),
    mutedInk = Color(0xFFA89D8E),
    jadeGood = Color(0xFF62C099),
    jadeBg = Color(0xFF172C24),
    crimsonBad = Color(0xFFEA7468),
    crimsonBg = Color(0xFF301C1B),
    goldAccent = Color(0xFFE2B45C),
    goldBg = Color(0xFF2C2418),
    softCardBg = Color(0xFF26221D),
    highlightRowBg = Color(0xFF34221E),
    tableHeaderBg = Color(0xFF2B2620),
    tableStripeBg = Color(0xFF221E1A),
    tableSurfaceBg = Color(0xFF1B1815),
    artPaperBg = Color(0xFFF2EBDC)
)

val LocalAppColors = staticCompositionLocalOf { LightAppPalette }

val IsDarkTheme: Boolean
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.isDark

val PaperBackground: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.paperBackground
val IvorySurface: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.ivorySurface
val SubtleBorder: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.subtleBorder
val VermilionPrimary: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.vermilionPrimary
val InkText: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.inkText
val MutedInk: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.mutedInk
val JadeGood: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.jadeGood
val JadeBg: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.jadeBg
val CrimsonBad: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.crimsonBad
val CrimsonBg: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.crimsonBg
val GoldAccent: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.goldAccent
val GoldBg: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.goldBg
val SoftCardBg: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.softCardBg
val HighlightRowBg: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.highlightRowBg
val TableHeaderBg: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.tableHeaderBg
val TableStripeBg: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.tableStripeBg
val TableSurfaceBg: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.tableSurfaceBg
val ArtPaperBg: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.artPaperBg

private val LightXiaoLiuRenColorScheme = lightColorScheme(
    primary = LightAppPalette.vermilionPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF7E1DE),
    onPrimaryContainer = Color(0xFF5D1712),
    secondary = LightAppPalette.jadeGood,
    onSecondary = Color.White,
    secondaryContainer = LightAppPalette.jadeBg,
    onSecondaryContainer = Color(0xFF184433),
    background = LightAppPalette.paperBackground,
    onBackground = LightAppPalette.inkText,
    surface = LightAppPalette.ivorySurface,
    onSurface = LightAppPalette.inkText,
    surfaceVariant = Color(0xFFEFE8DA),
    onSurfaceVariant = LightAppPalette.mutedInk,
    outline = LightAppPalette.subtleBorder
)

private val DarkXiaoLiuRenColorScheme = darkColorScheme(
    primary = DarkAppPalette.vermilionPrimary,
    onPrimary = Color(0xFF1F0C0A),
    primaryContainer = Color(0xFF4C1F1B),
    onPrimaryContainer = Color(0xFFFFDAD5),
    secondary = DarkAppPalette.jadeGood,
    onSecondary = Color(0xFF0A241A),
    secondaryContainer = DarkAppPalette.jadeBg,
    onSecondaryContainer = Color(0xFFBDEED8),
    background = DarkAppPalette.paperBackground,
    onBackground = DarkAppPalette.inkText,
    surface = DarkAppPalette.ivorySurface,
    onSurface = DarkAppPalette.inkText,
    surfaceVariant = Color(0xFF2B2620),
    onSurfaceVariant = DarkAppPalette.mutedInk,
    outline = DarkAppPalette.subtleBorder
)

@Composable
fun XiaoLiuRenTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkAppPalette else LightAppPalette
    val colorScheme = if (darkTheme) DarkXiaoLiuRenColorScheme else LightXiaoLiuRenColorScheme
    val typography = Typography(
        titleLarge = TextStyle(
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            lineHeight = 26.sp,
            color = palette.inkText
        ),
        titleMedium = TextStyle(
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = 22.sp,
            color = palette.inkText
        ),
        bodyLarge = TextStyle(
            fontSize = 15.sp,
            lineHeight = 22.sp,
            color = palette.inkText
        ),
        bodyMedium = TextStyle(
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = palette.inkText
        ),
        labelMedium = TextStyle(
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 16.sp
        )
    )

    CompositionLocalProvider(LocalAppColors provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
