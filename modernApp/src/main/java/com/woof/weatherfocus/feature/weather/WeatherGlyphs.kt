package com.woof.weatherfocus.feature.weather

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.woof.weatherfocus.R
import com.woof.weatherfocus.core.model.WeatherCondition
import com.woof.weatherfocus.ui.motion.isReduceMotionEnabled
import com.woof.weatherfocus.ui.theme.WeatherFocusThemeTokens
import kotlin.math.sin
import kotlinx.coroutines.launch

@Composable
internal fun WeatherGlyph(condition: WeatherCondition, modifier: Modifier = Modifier) {
    val colors = WeatherFocusThemeTokens.colors
    val moonPath = remember { PathParser().parsePathString(MOON_PATH_DATA).toPath() }
    val reduceMotion = isReduceMotionEnabled()
    val phase = remember(condition, reduceMotion) { Animatable(if (reduceMotion) 1f else 0f) }
    val scope = rememberCoroutineScope()
    val play: () -> Unit = {
        if (!reduceMotion) {
            scope.launch {
                phase.snapTo(0f)
                phase.animateTo(1f, tween(1100, easing = FastOutSlowInEasing))
            }
        }
    }
    LaunchedEffect(condition, reduceMotion) {
        if (reduceMotion) phase.snapTo(1f)
        else phase.animateTo(1f, tween(1100, easing = FastOutSlowInEasing))
    }
    val breathe = if (!reduceMotion && (condition == WeatherCondition.Sunny || condition == WeatherCondition.PartlyCloudy)) {
        val transition = rememberInfiniteTransition(label = "glyph-breathe")
        val value by transition.animateFloat(
            1f, 1.012f,
            infiniteRepeatable(tween(2600), RepeatMode.Reverse),
            label = "glyph-scale",
        )
        value
    } else {
        1f
    }
    val description = conditionLabel(condition)
    Canvas(
        Modifier
            .graphicsLayer {
                scaleX = breathe
                scaleY = breathe
            }
            .then(modifier)
            .clickable(onClick = play)
            .semantics { contentDescription = description },
    ) {
        val unit = size.minDimension
        val progress = phase.value
        val drift = sin(progress * Math.PI * 2).toFloat() * unit * .035f
        fun cloud(offsetY: Float = 0f) {
            val path = Path().apply {
                moveTo(unit * .22f + drift, unit * .62f + offsetY)
                cubicTo(unit * .14f + drift, unit * .52f + offsetY, unit * .25f + drift, unit * .40f + offsetY, unit * .37f + drift, unit * .45f + offsetY)
                cubicTo(unit * .43f + drift, unit * .28f + offsetY, unit * .70f + drift, unit * .32f + offsetY, unit * .70f + drift, unit * .48f + offsetY)
                cubicTo(unit * .88f + drift, unit * .45f + offsetY, unit * .91f + drift, unit * .66f + offsetY, unit * .74f + drift, unit * .68f + offsetY)
                lineTo(unit * .30f + drift, unit * .68f + offsetY)
            }
            drawPath(path, colors.primaryText, style = Stroke(unit * .035f, cap = StrokeCap.Round))
        }
        when (condition) {
            WeatherCondition.Sunny -> {
                drawCircle(colors.energy, unit * .18f, center)
                repeat(8) { index -> rotate(index * 45f + progress * 360f, center) { drawLine(colors.primaryText, Offset(center.x, unit * .10f), Offset(center.x, unit * .21f), unit * .025f, StrokeCap.Round) } }
            }
            WeatherCondition.ClearNight -> {
                scale(unit / 24f, unit / 24f, pivot = Offset.Zero) {
                    drawPath(moonPath, colors.primaryText, style = Stroke(1.7f, cap = StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
                }
                drawCircle(colors.focus, unit * .025f, Offset(unit * (.24f + progress * .04f), unit * .25f))
            }
            WeatherCondition.PartlyCloudy -> {
                drawCircle(colors.energy, unit * .16f, Offset(unit * .62f, unit * .35f))
                cloud()
            }
            WeatherCondition.Cloudy -> { cloud(-unit * .08f); cloud(unit * .08f) }
            WeatherCondition.Rain, WeatherCondition.Thunder -> {
                cloud(-unit * .07f)
                repeat(3) { index ->
                    val fall = ((progress + index * .28f) % 1f) * unit * .18f
                    drawLine(colors.precipitation, Offset(unit * (.32f + index * .17f), unit * .68f + fall), Offset(unit * (.29f + index * .17f), unit * .76f + fall), unit * .025f, StrokeCap.Round)
                }
                if (condition == WeatherCondition.Thunder) {
                    val bolt = Path().apply { moveTo(unit*.58f, unit*.62f); lineTo(unit*.49f, unit*.80f); lineTo(unit*.59f, unit*.78f); lineTo(unit*.52f, unit*.94f) }
                    drawPath(bolt, colors.energy, style = Stroke(unit * .035f, cap = StrokeCap.Round))
                }
            }
            WeatherCondition.Snow -> { cloud(-unit*.08f); repeat(3) { i -> drawCircle(colors.primaryText, unit*.025f, Offset(unit*(.3f+i*.2f), unit*(.72f + ((progress+i*.25f)%1f)*.18f))) } }
            WeatherCondition.Fog -> repeat(3) { i -> drawLine(colors.secondaryText, Offset(unit*.20f + drift*(i+1), unit*(.38f+i*.16f)), Offset(unit*.80f + drift*(i+1), unit*(.38f+i*.16f)), unit*.03f, StrokeCap.Round) }
            WeatherCondition.Sand -> repeat(4) { i -> drawArc(colors.energy.copy(alpha = .45f + i*.1f), 170f, 190f, false, Offset(unit*.12f, unit*(.2f+i*.12f)), androidx.compose.ui.geometry.Size(unit*.76f, unit*.28f), style = Stroke(unit*.025f, cap = StrokeCap.Round)) }
        }
    }
}

@Composable
internal fun MiniWeatherGlyph(condition: WeatherCondition, modifier: Modifier = Modifier, active: Boolean = false) {
    val colors = WeatherFocusThemeTokens.colors
    val moonPath = remember { PathParser().parsePathString(MOON_PATH_DATA).toPath() }
    val description = conditionLabel(condition)
    Canvas(modifier.semantics { contentDescription = description }) {
        val u = size.minDimension
        val ink = if (active) colors.focus else colors.primaryText.copy(alpha = .72f)
        val thin = u * .09f
        fun miniSun(at: Offset, radius: Float, color: Color = ink) {
            drawCircle(color, radius, at)
            repeat(8) { index ->
                rotate(index * 45f, at) {
                    drawLine(color, Offset(at.x, at.y - radius * 1.55f), Offset(at.x, at.y - radius * 2.15f), thin * .55f, StrokeCap.Round)
                }
            }
        }
        fun miniCloud() {
            val path = Path().apply {
                moveTo(u * .16f, u * .66f)
                cubicTo(u * .08f, u * .52f, u * .24f, u * .40f, u * .38f, u * .47f)
                cubicTo(u * .45f, u * .24f, u * .73f, u * .31f, u * .73f, u * .51f)
                cubicTo(u * .91f, u * .48f, u * .95f, u * .72f, u * .75f, u * .75f)
                lineTo(u * .25f, u * .75f)
            }
            drawPath(path, ink, style = Stroke(thin, cap = StrokeCap.Round))
        }
        when (condition) {
            WeatherCondition.Sunny -> {
                miniSun(center, u * .15f)
            }
            WeatherCondition.ClearNight -> {
                scale(u / 24f, u / 24f, pivot = Offset.Zero) {
                    drawPath(moonPath, ink, style = Stroke(1.8f, cap = StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
                }
            }
            WeatherCondition.PartlyCloudy -> {
                miniSun(Offset(u * .68f, u * .31f), u * .11f, colors.energy)
                miniCloud()
            }
            WeatherCondition.Cloudy -> miniCloud()
            WeatherCondition.Rain, WeatherCondition.Thunder -> {
                miniCloud()
                if (condition == WeatherCondition.Rain) repeat(2) { i -> drawLine(colors.precipitation, Offset(u * (.38f + i * .24f), u * .82f), Offset(u * (.34f + i * .24f), u * .96f), thin * .72f, StrokeCap.Round) }
                if (condition == WeatherCondition.Thunder) {
                    val bolt = Path().apply { moveTo(u*.58f,u*.74f); lineTo(u*.46f,u*.89f); lineTo(u*.57f,u*.88f); lineTo(u*.49f,u) }
                    drawPath(bolt, colors.energy, style = Stroke(thin * .8f, cap = StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
                }
            }
            WeatherCondition.Snow -> {
                miniCloud()
                repeat(2) { i ->
                    val at = Offset(u * (.38f + i * .25f), u * .90f)
                    repeat(3) { arm -> rotate(arm * 60f, at) { drawLine(ink, Offset(at.x - u*.045f, at.y), Offset(at.x + u*.045f, at.y), thin*.48f, StrokeCap.Round) } }
                }
            }
            WeatherCondition.Fog -> {
                drawLine(ink, Offset(u*.20f,u*.30f), Offset(u*.82f,u*.30f), thin*.65f, StrokeCap.Round)
                drawLine(ink, Offset(u*.10f,u*.52f), Offset(u*.70f,u*.52f), thin*.65f, StrokeCap.Round)
                drawLine(ink, Offset(u*.26f,u*.74f), Offset(u*.90f,u*.74f), thin*.65f, StrokeCap.Round)
            }
            WeatherCondition.Sand -> {
                drawArc(colors.energy, 180f, 180f, false, Offset(u*.08f,u*.18f), androidx.compose.ui.geometry.Size(u*.70f,u*.28f), style = Stroke(thin*.65f, cap = StrokeCap.Round))
                drawArc(colors.energy, 180f, 180f, false, Offset(u*.22f,u*.48f), androidx.compose.ui.geometry.Size(u*.70f,u*.28f), style = Stroke(thin*.65f, cap = StrokeCap.Round))
                drawCircle(colors.energy, thin*.42f, Offset(u*.18f,u*.78f))
                drawCircle(colors.energy, thin*.32f, Offset(u*.78f,u*.28f))
            }
        }
    }
}

@Composable
private fun conditionLabel(condition: WeatherCondition): String = when (condition) {
    WeatherCondition.Sunny -> stringResource(R.string.condition_sunny)
    WeatherCondition.ClearNight -> stringResource(R.string.condition_clear_night)
    WeatherCondition.PartlyCloudy -> stringResource(R.string.condition_partly_cloudy)
    WeatherCondition.Cloudy -> stringResource(R.string.condition_cloudy)
    WeatherCondition.Rain -> stringResource(R.string.condition_rain)
    WeatherCondition.Thunder -> stringResource(R.string.condition_thunder)
    WeatherCondition.Snow -> stringResource(R.string.condition_snow)
    WeatherCondition.Fog -> stringResource(R.string.condition_fog)
    WeatherCondition.Sand -> stringResource(R.string.condition_sand)
}

private const val MOON_PATH_DATA = "M21,12.79A9,9 0,1 1,11.21 3A7,7 0,0 0,21 12.79Z"
