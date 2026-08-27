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

@Composable
internal fun FocusRing(modifier: Modifier = Modifier, active: Boolean) {
    val colors = WeatherFocusThemeTokens.colors
    val reduceMotion = isReduceMotionEnabled()
    val phase = if (reduceMotion) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "focus-motion")
        val value by transition.animateFloat(
            0f, 360f,
            infiniteRepeatable(tween(if (active) 4200 else 9000), RepeatMode.Restart),
            label = "ring-phase",
        )
        value
    }
    Canvas(modifier) {
        val stroke = size.minDimension * .035f
        val radius = (size.minDimension - stroke * 3) / 2f
        drawCircle(colors.track, radius, style = Stroke(stroke))
        rotate(phase) {
            drawArc(
                color = if (active) colors.energy else colors.secondaryText,
                startAngle = -90f,
                sweepAngle = if (active) 112f else 38f,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
                style = Stroke(stroke, cap = StrokeCap.Round),
            )
            drawCircle(colors.focus, stroke * 1.45f, Offset(center.x, center.y - radius))
        }
    }
}
