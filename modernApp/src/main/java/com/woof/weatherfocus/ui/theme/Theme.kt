package com.woof.weatherfocus.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class WeatherFocusThemeStyle { Focus, Paper, Atmosphere }

val FocusBlack = Color(0xFF10100F)
val WarmPaper = Color(0xFFF1F0EA)
val SignalRed = Color(0xFFE44C3B)
val SolarAmber = Color(0xFFF3B63E)

/** Tabular figures so numbers do not jump width while updating. */
const val TabularFigures = "tnum"

@Immutable
data class WeatherFocusColors(
    val background: Color,
    val surface: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val track: Color,
    val focus: Color,
    val energy: Color,
    val precipitation: Color,
    val warning: Color,
    val isLight: Boolean,
)

private val FocusPalette = WeatherFocusColors(
    background = FocusBlack,
    surface = Color(0xFF1B1B19),
    primaryText = WarmPaper,
    secondaryText = WarmPaper.copy(alpha = .56f),
    track = WarmPaper.copy(alpha = .16f),
    focus = SignalRed,
    energy = SolarAmber,
    precipitation = Color(0xFF78BBD6),
    warning = Color(0xFFFF7A59),
    isLight = false,
)

private val PaperPalette = WeatherFocusColors(
    background = Color(0xFFF2F0E9),
    surface = Color(0xFFE7E3D8),
    primaryText = Color(0xFF171715),
    secondaryText = Color(0xFF66635D),
    track = Color(0xFF171715).copy(alpha = .14f),
    focus = Color(0xFFD84435),
    energy = Color(0xFFCC8A13),
    precipitation = Color(0xFF287A9D),
    warning = Color(0xFFB73525),
    isLight = true,
)

private val AtmospherePalette = WeatherFocusColors(
    background = Color(0xFF111820),
    surface = Color(0xFF1A2530),
    primaryText = Color(0xFFEAF1F4),
    secondaryText = Color(0xFF9BAAB2),
    track = Color(0xFFEAF1F4).copy(alpha = .15f),
    focus = Color(0xFFFF6557),
    energy = Color(0xFFFFC65C),
    precipitation = Color(0xFF72C7E8),
    warning = Color(0xFFFF806C),
    isLight = false,
)

val LocalWeatherFocusColors = staticCompositionLocalOf { FocusPalette }
object WeatherFocusThemeTokens {
    val colors: WeatherFocusColors
        @Composable get() = LocalWeatherFocusColors.current
}

private val WeatherTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Light,
        fontSize = 84.sp,
        lineHeight = 86.sp,
        letterSpacing = (-2.5).sp,
        fontFeatureSettings = TabularFigures,
    ),
    headlineMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 30.sp),
    titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 22.sp),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = .4.sp,
        fontFeatureSettings = TabularFigures,
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = .6.sp,
    ),
)

private val WeatherShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(30.dp),
)

@Composable
fun WeatherFocusTheme(style: WeatherFocusThemeStyle = WeatherFocusThemeStyle.Focus, content: @Composable () -> Unit) {
    val palette = when (style) {
        WeatherFocusThemeStyle.Focus -> FocusPalette
        WeatherFocusThemeStyle.Paper -> PaperPalette
        WeatherFocusThemeStyle.Atmosphere -> AtmospherePalette
    }
    val materialColors = if (palette.isLight) {
        lightColorScheme(
            primary = palette.primaryText,
            onPrimary = palette.background,
            secondary = palette.focus,
            background = palette.background,
            surface = palette.surface,
            onBackground = palette.primaryText,
            onSurface = palette.primaryText,
        )
    } else {
        darkColorScheme(
            primary = palette.primaryText,
            onPrimary = palette.background,
            secondary = palette.focus,
            background = palette.background,
            surface = palette.surface,
            onBackground = palette.primaryText,
            onSurface = palette.primaryText,
        )
    }
    androidx.compose.runtime.CompositionLocalProvider(LocalWeatherFocusColors provides palette) {
        MaterialTheme(
            colorScheme = materialColors,
            shapes = WeatherShapes,
            typography = WeatherTypography,
            content = content,
        )
    }
}
