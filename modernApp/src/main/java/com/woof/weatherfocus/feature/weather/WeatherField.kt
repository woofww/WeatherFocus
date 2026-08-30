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
 * Drawn from semantic colors only; breathes on clear days, drifts rain streaks,
 * and stays fully static when system "remove animations" is enabled.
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
    val breathe = if (condition == WeatherCondition.Sunny && !reduceMotion) {
        val transition = rememberInfiniteTransition(label = "weather-field-breathe")
        val value by transition.animateFloat(
            0.86f, 1f,
            infiniteRepeatable(tween(2800), RepeatMode.Reverse),
            label = "breathe",
        )
        value
    } else {
        1f
    }
    val rainDrift = if ((condition == WeatherCondition.Rain || condition == WeatherCondition.Thunder) && !reduceMotion) {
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
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    center.copy(alpha = .34f * breathe * baseAlpha),
                    center.copy(alpha = 0f),
                ),
                center = Offset(width * 1.02f, -height * .02f),
                radius = width * .80f,
            ),
        )
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    edge.copy(alpha = .14f * baseAlpha),
                    edge.copy(alpha = 0f),
                ),
                center = Offset(width * 1.20f, -height * .14f),
                radius = width * 1.02f,
            ),
        )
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
