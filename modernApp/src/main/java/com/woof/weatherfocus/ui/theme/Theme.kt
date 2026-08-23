package com.woof.weatherfocus.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val SkyBlue = Color(0xFF68A7D8)
val HorizonBlue = Color(0xFF315C86)
val NightInk = Color(0xFF10151E)
val CloudWhite = Color(0xFFF6F8FB)
val SunGold = Color(0xFFFFC85A)
val RainBlue = Color(0xFF8CD6FF)

private val LightColors = lightColorScheme(
    primary = HorizonBlue,
    onPrimary = Color.White,
    secondary = SkyBlue,
    background = CloudWhite,
    surface = Color.White,
    onBackground = NightInk,
    onSurface = NightInk,
)

private val DarkColors = darkColorScheme(
    primary = RainBlue,
    onPrimary = NightInk,
    secondary = SkyBlue,
    background = NightInk,
    surface = Color(0xFF18212D),
    onBackground = CloudWhite,
    onSurface = CloudWhite,
)

private val WeatherTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Light,
        fontSize = 82.sp,
        lineHeight = 86.sp,
        letterSpacing = (-3).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp,
    ),
)

private val WeatherShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(30.dp),
)

@Composable
fun WeatherFocusTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = WeatherTypography,
        shapes = WeatherShapes,
        content = content,
    )
}

