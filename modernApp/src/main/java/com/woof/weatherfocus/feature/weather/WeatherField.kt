package com.woof.weatherfocus.feature.weather

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.woof.weatherfocus.core.model.WeatherCondition
import com.woof.weatherfocus.ui.motion.isReduceMotionEnabled
import com.woof.weatherfocus.ui.theme.WeatherFocusColors
import com.woof.weatherfocus.ui.theme.WeatherFocusThemeStyle
import com.woof.weatherfocus.ui.theme.WeatherFocusThemeTokens

/**
 * Borderless weather atmosphere anchored at the top-right corner of the Hero.
 * Per-condition motion (v0.9 §7.1): clear breathes, clear-night breathes slowly,
 * clouds drift in two bands, rain streaks, snow flakes fall, thunder pulses;
 * fully static when system "remove animations" is enabled.
 */
@Composable
internal fun WeatherField(
    condition: WeatherCondition,
    themeStyle: WeatherFocusThemeStyle,
    modifier: Modifier = Modifier,
) {
    val colors = WeatherFocusThemeTokens.colors
    val reduceMotion = isReduceMotionEnabled()
    val baseAlpha = when (themeStyle) {
        WeatherFocusThemeStyle.Focus -> .58f
        WeatherFocusThemeStyle.Atmosphere -> .48f
        WeatherFocusThemeStyle.Paper -> .32f
    }
    val breathe = if (!reduceMotion && (condition == WeatherCondition.Sunny || condition == WeatherCondition.ClearNight)) {
        val period = if (condition == WeatherCondition.Sunny) 2800 else 11000
        val transition = rememberInfiniteTransition(label = "weather-field-breathe")
        val value by transition.animateFloat(
            0.86f, 1f,
            infiniteRepeatable(tween(period), RepeatMode.Reverse),
            label = "breathe",
        )
        value
    } else {
        1f
    }
    val drift = if (!reduceMotion && (condition == WeatherCondition.PartlyCloudy || condition == WeatherCondition.Cloudy)) {
        val transition = rememberInfiniteTransition(label = "weather-field-drift")
        val value by transition.animateFloat(
            0f, 1f,
            infiniteRepeatable(tween(10000), RepeatMode.Restart),
            label = "drift",
        )
        value
    } else {
        0f
    }
    val snow = if (!reduceMotion && condition == WeatherCondition.Snow) {
        val transition = rememberInfiniteTransition(label = "weather-field-snow")
        val value by transition.animateFloat(
            0f, 1f,
            infiniteRepeatable(tween(4800), RepeatMode.Restart),
            label = "snow",
        )
        value
    } else {
        0f
    }
    val storm = if (!reduceMotion && condition == WeatherCondition.Thunder) {
        val transition = rememberInfiniteTransition(label = "weather-field-storm")
        val value by transition.animateFloat(
            0.55f, 1f,
            infiniteRepeatable(tween(4600), RepeatMode.Reverse),
            label = "storm",
        )
        value
    } else {
        1f
    }
    val rainDrift = if (!reduceMotion && (condition == WeatherCondition.Rain || condition == WeatherCondition.Thunder)) {
        val transition = rememberInfiniteTransition(label = "weather-field-rain")
        val value by transition.animateFloat(
            0f, 1f,
            infiniteRepeatable(tween(4200), RepeatMode.Restart),
            label = "rain",
        )
        value
    } else {
        0f
    }
    val (center, edge) = weatherFieldColors(condition, colors)
    Canvas(modifier) {
        val width = size.width
        val height = size.height
        val luminance = if (condition == WeatherCondition.Thunder) storm else 1f
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    center.copy(alpha = .34f * breathe * baseAlpha * luminance),
                    center.copy(alpha = 0f),
                ),
                center = Offset(width * 1.02f, -height * .02f),
                radius = width * .80f,
            ),
        )
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    edge.copy(alpha = .14f * baseAlpha * luminance),
                    edge.copy(alpha = 0f),
                ),
                center = Offset(width * 1.20f, -height * .14f),
                radius = width * 1.02f,
            ),
        )
        if (condition == WeatherCondition.PartlyCloudy || condition == WeatherCondition.Cloudy) {
            val bandOffset = drift * width * .07f
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(center.copy(alpha = .10f * baseAlpha), center.copy(alpha = 0f)),
                    center = Offset(width * .80f + bandOffset, height * .24f),
                    radius = width * .42f,
                ),
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(edge.copy(alpha = .08f * baseAlpha), edge.copy(alpha = 0f)),
                    center = Offset(width * 1.04f - bandOffset, height * .02f),
                    radius = width * .50f,
                ),
            )
        }
        if (condition == WeatherCondition.Snow) {
            val dot = colors.primaryText.copy(alpha = .18f * baseAlpha)
            val step = height * .10f
            repeat(6) { index ->
                val x = width * (.10f + .17f * ((index * 3) % 5))
                val y = ((snow + index * .17f) % 1f) * height * 1.15f - step
                drawCircle(dot, 2.dp.toPx(), Offset(x, y))
            }
        }
        if (condition == WeatherCondition.Rain || condition == WeatherCondition.Thunder) {
            val lineColor = colors.precipitation.copy(alpha = .10f * baseAlpha)
            val step = 34.dp.toPx()
            val shift = rainDrift * step
            var y = -step
            while (y < height + step) {
                drawLine(
                    lineColor,
                    Offset(width * .34f + shift, y),
                    Offset(width * .14f + shift, y + step * .72f),
                    1.4.dp.toPx(),
                    StrokeCap.Round,
                )
                y += step
            }
        }
    }
}

private fun weatherFieldColors(
    condition: WeatherCondition,
    colors: WeatherFocusColors,
): Pair<Color, Color> = when (condition) {
    WeatherCondition.Sunny -> colors.energy to colors.focus
    WeatherCondition.ClearNight -> colors.precipitation to colors.track
    WeatherCondition.PartlyCloudy, WeatherCondition.Cloudy -> colors.primaryText to colors.track
    WeatherCondition.Rain, WeatherCondition.Thunder -> colors.precipitation to colors.track
    WeatherCondition.Snow -> colors.primaryText to colors.precipitation
    WeatherCondition.Fog, WeatherCondition.Sand -> colors.secondaryText to colors.track
}
