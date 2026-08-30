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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.woof.weatherfocus.ui.motion.isReduceMotionEnabled
import com.woof.weatherfocus.ui.theme.WeatherFocusThemeTokens

/**
 * Focus ring: rotating with a gap while active (refreshing/loading), static with
 * a soft data-point pulse while idle. Fully static under system "remove animations".
 */
@Composable
internal fun FocusRing(modifier: Modifier = Modifier, active: Boolean) {
    val colors = WeatherFocusThemeTokens.colors
    val reduceMotion = isReduceMotionEnabled()
    val phase = if (active && !reduceMotion) {
        val transition = rememberInfiniteTransition(label = "focus-motion")
        val value by transition.animateFloat(
            0f, 360f,
            infiniteRepeatable(tween(4200), RepeatMode.Restart),
            label = "ring-phase",
        )
        value
    } else {
        0f
    }
    val pulse = if (!active && !reduceMotion) {
        val transition = rememberInfiniteTransition(label = "focus-pulse")
        val value by transition.animateFloat(
            .22f, 0f,
            infiniteRepeatable(tween(1600), RepeatMode.Restart),
            label = "pulse",
        )
        value
    } else {
        0f
    }
    Canvas(modifier) {
        val stroke = size.minDimension * .035f
        val radius = (size.minDimension - stroke * 3) / 2f
        drawCircle(colors.track, radius, style = Stroke(stroke))
        if (active) {
            rotate(phase) {
                drawArc(
                    color = colors.energy,
                    startAngle = -90f,
                    sweepAngle = 112f,
                    useCenter = false,
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
                    style = Stroke(stroke, cap = StrokeCap.Round),
                )
                drawCircle(colors.focus, stroke * 1.45f, Offset(center.x, center.y - radius))
            }
        } else {
            rotate(38f) {
                drawArc(
                    color = colors.secondaryText,
                    startAngle = -90f,
                    sweepAngle = 38f,
                    useCenter = false,
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
                    style = Stroke(stroke, cap = StrokeCap.Round),
                )
            }
            if (pulse > 0f) {
                drawCircle(
                    colors.secondaryText.copy(alpha = pulse),
                    stroke * .9f,
                    Offset(center.x + radius * .55f, center.y - radius * .62f),
                )
            }
        }
    }
}
