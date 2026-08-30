package com.woof.weatherfocus.feature.weather

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.woof.weatherfocus.R
import com.woof.weatherfocus.core.format.formatTemperature
import com.woof.weatherfocus.core.model.AltitudeSource
import com.woof.weatherfocus.core.model.HourlyForecast
import com.woof.weatherfocus.core.model.WeatherMetricType
import com.woof.weatherfocus.core.model.WeatherSnapshot
import com.woof.weatherfocus.core.settings.TemperatureUnit
import com.woof.weatherfocus.ui.theme.TabularFigures
import com.woof.weatherfocus.ui.theme.WeatherFocusThemeTokens
import java.time.LocalTime
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * v0.9 detail sheet: continuous card-less metric grid, altitude profile,
 * sun orbit and the 24H temperature track (no duplicated 7D).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherDetailSheet(
    weather: WeatherSnapshot,
    temperatureUnit: TemperatureUnit,
    onDismiss: () -> Unit,
) {
    val colors = WeatherFocusThemeTokens.colors
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceElevated,
        contentColor = colors.primaryText,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 44.dp),
            verticalArrangement = Arrangement.spacedBy(26.dp),
        ) {
            item {
                Text(stringResource(R.string.details_title), color = colors.secondaryText, fontSize = 12.sp, letterSpacing = 1.2.sp)
                Spacer(Modifier.height(8.dp))
                Text(
                    "${formatTemperature(weather.temperature, temperatureUnit)}  ${weather.condition}",
                    color = colors.primaryText,
                    style = TextStyle(
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Light,
                        fontFeatureSettings = TabularFigures,
                    ),
                )
                Text(weather.summary, color = colors.secondaryText)
            }
            item { MetricGrid(weather, temperatureUnit) }
            item { AltitudeProfile(weather) }
            item { SunOrbit(weather.sunrise, weather.sunset) }
            item { TemperatureTrack(weather.hourly, temperatureUnit) }
        }
    }
}

@Composable
private fun MetricGrid(weather: WeatherSnapshot, temperatureUnit: TemperatureUnit) {
    val colors = WeatherFocusThemeTokens.colors
    val cells = buildList<Pair<String, String>> {
        weather.metrics.forEach { metric ->
            val label = when (metric.type) {
                WeatherMetricType.FeelsLike -> stringResource(R.string.metric_feels_like)
                WeatherMetricType.Humidity -> stringResource(R.string.metric_humidity)
                WeatherMetricType.Visibility -> stringResource(R.string.metric_visibility)
                WeatherMetricType.Air -> stringResource(R.string.metric_air)
                WeatherMetricType.Wind -> metric.label
            }
            val value = when (metric.type) {
                WeatherMetricType.FeelsLike -> formatTemperature(weather.feelsLike, temperatureUnit)
                else -> metric.value
            }
            add(label to value)
        }
        add(
            stringResource(R.string.metric_precipitation) to
                "${weather.hourly.maxOfOrNull { it.precipitation } ?: 0}%",
        )
        weather.pressureHpa?.let {
            add(stringResource(R.string.metric_pressure) to "${it.roundToInt()} hPa")
        }
        weather.dewPointCelsius?.let {
            add(stringResource(R.string.metric_dew_point) to formatTemperature(it.roundToInt(), temperatureUnit))
        }
        weather.precipMm?.let {
            add(stringResource(R.string.metric_precip_now) to "${it} mm")
        }
        weather.windSpeedKmh?.let {
            add(stringResource(R.string.metric_wind_speed) to "${it.roundToInt()} km/h")
        }
        weather.cloudPercent?.let {
            add(stringResource(R.string.metric_cloud) to "$it%")
        }
        weather.longitude?.let {
            add(stringResource(R.string.longitude) to String.format(Locale.getDefault(), "%.4f°", it))
        }
        weather.latitude?.let {
            add(stringResource(R.string.latitude) to String.format(Locale.getDefault(), "%.4f°", it))
        }
    }
    val rows = cells.chunked(2)
    Column(Modifier.fillMaxWidth()) {
        rows.forEachIndexed { rowIndex, row ->
            Row(Modifier.fillMaxWidth()) {
                row.forEachIndexed { colIndex, (label, value) ->
                    Column(
                        Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                    ) {
                        Text(
                            value,
                            color = colors.primaryText,
                            style = TextStyle(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                fontFeatureSettings = TabularFigures,
                            ),
                        )
                        Text(label.uppercase(), color = colors.secondaryText, fontSize = 9.sp, letterSpacing = .8.sp)
                    }
                    if (colIndex == 0 && row.size == 2) {
                        VerticalDivider(
                            color = colors.track,
                            modifier = Modifier.height(48.dp).align(Alignment.CenterVertically),
                        )
                    }
                }
            }
            if (rowIndex != rows.lastIndex) HorizontalDivider(color = colors.track)
        }
    }
}

@Composable
private fun AltitudeProfile(weather: WeatherSnapshot) {
    val colors = WeatherFocusThemeTokens.colors
    val altitude = weather.altitudeMeters
    val unavailableLabel = stringResource(R.string.altitude_unavailable)
    val sourceLabel =
        if (weather.altitudeSource == AltitudeSource.BarometerEstimate) {
            stringResource(R.string.altitude_estimated)
        } else {
            stringResource(R.string.altitude)
        }
    val valueLabel = altitude?.let { "${it.roundToInt()} m" } ?: unavailableLabel
    val upper = maxOf(500, (altitude?.toFloat()?.times(1.6f)?.roundToInt() ?: 0))
    Column {
        ChartTitle(stringResource(R.string.altitude_profile_title), valueLabel)
        Spacer(Modifier.height(10.dp))
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(72.dp)
                .semantics {
                    contentDescription = altitude?.let { "Altitude $it meters" } ?: unavailableLabel
                },
        ) {
            val stroke = 1.5.dp.toPx()
            val ridge = Path().apply {
                moveTo(0f, size.height)
                cubicTo(size.width * .22f, size.height * .88f, size.width * .34f, size.height * .30f, size.width * .50f, size.height * .42f)
                cubicTo(size.width * .66f, size.height * .54f, size.width * .82f, size.height * .86f, size.width, size.height)
            }
            drawPath(ridge, colors.glyphRing, style = Stroke(stroke, cap = StrokeCap.Round))
            drawLine(
                colors.track,
                Offset(0f, size.height - stroke),
                Offset(size.width, size.height - stroke),
                stroke,
                StrokeCap.Round,
            )
            if (altitude != null) {
                val ratio = (altitude.toFloat() / upper).coerceIn(0f, 1f)
                val x = size.width * .34f
                val y = size.height - ratio * (size.height * .72f) - 4.dp.toPx()
                drawCircle(colors.focus.copy(alpha = .14f), 9.dp.toPx(), Offset(x, y))
                drawCircle(colors.focus, 4.dp.toPx(), Offset(x, y))
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth()) {
            Text("0 m", color = colors.secondaryText, fontSize = 9.sp)
            Spacer(Modifier.weight(1f))
            Text("$upper m", color = colors.secondaryText, fontSize = 9.sp)
        }
        Text(sourceLabel, color = colors.secondaryText, fontSize = 9.sp)
    }
}

@Composable
private fun SunOrbit(sunrise: String?, sunset: String?) {
    val colors = WeatherFocusThemeTokens.colors
    val unavailable = stringResource(R.string.altitude_unavailable)
    Column {
        ChartTitle(stringResource(R.string.sun_title), "${sunrise ?: unavailable} — ${sunset ?: unavailable}")
        Spacer(Modifier.height(12.dp))
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(92.dp)
                .semantics {
                    contentDescription = "${sunrise ?: unavailable}, ${sunset ?: unavailable}"
                },
        ) {
            val padding = 12.dp.toPx()
            val radius = (size.width - padding * 2) / 2f
            val baseY = size.height - 10.dp.toPx()
            drawArc(
                color = colors.track,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(padding, baseY - radius),
                size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
                style = Stroke(2.dp.toPx(), cap = StrokeCap.Round),
            )
            val rise = sunrise?.toMinutes()
            val set = sunset?.toMinutes()
            if (rise != null && set != null && set > rise) {
                val progress = ((LocalTime.now().hour * 60 + LocalTime.now().minute - rise).toFloat() / (set - rise)).coerceIn(0f, 1f)
                drawArc(
                    brush = Brush.linearGradient(
                        colors = listOf(colors.glyphArcStart, colors.glyphArcEnd),
                        start = Offset(padding, baseY - radius),
                        end = Offset(size.width - padding, baseY - radius),
                    ),
                    startAngle = 180f,
                    sweepAngle = 180f * progress,
                    useCenter = false,
                    topLeft = Offset(padding, baseY - radius),
                    size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
                    style = Stroke(2.dp.toPx(), cap = StrokeCap.Round),
                )
                val angle = PI - progress * PI
                val point = Offset(
                    x = center.x + radius * cos(angle).toFloat(),
                    y = baseY - radius * sin(angle).toFloat(),
                )
                drawCircle(colors.glyphArcEnd.copy(alpha = .14f), 9.dp.toPx(), point)
                drawCircle(colors.glyphArcEnd, 4.5.dp.toPx(), point)
            }
        }
        Row(Modifier.fillMaxWidth()) {
            Text("${stringResource(R.string.sunrise)}  ${sunrise ?: "—"}", color = colors.secondaryText, fontSize = 12.sp, modifier = Modifier.weight(1f))
            Text("${stringResource(R.string.sunset)}  ${sunset ?: "—"}", color = colors.secondaryText, fontSize = 12.sp)
        }
    }
}

private fun String.toMinutes(): Int? = runCatching {
    val time = LocalTime.parse(this)
    time.hour * 60 + time.minute
}.getOrNull()

@Composable
private fun TemperatureTrack(hourly: List<HourlyForecast>, temperatureUnit: TemperatureUnit) {
    val colors = WeatherFocusThemeTokens.colors
    if (hourly.isEmpty()) return
    var selected by remember { mutableIntStateOf(0) }
    val item = hourly[selected.coerceIn(hourly.indices)]
    Column {
        ChartTitle(stringResource(R.string.chart_temperature), "${item.time}  ${formatTemperature(item.temperature, temperatureUnit)}")
        Spacer(Modifier.height(16.dp))
        val description = hourly.joinToString { "${it.time} ${formatTemperature(it.temperature, temperatureUnit)}" }
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(150.dp)
                .semantics { contentDescription = description }
                .pointerInput(hourly) {
                    detectTapGestures { offset ->
                        selected = ((offset.x / size.width) * (hourly.size - 1)).toInt().coerceIn(hourly.indices)
                    }
                },
        ) {
            val min = hourly.minOf { it.temperature }
            val max = hourly.maxOf { it.temperature }
            val range = (max - min).coerceAtLeast(1)
            val horizontalPadding = 8.dp.toPx()
            val verticalPadding = 20.dp.toPx()
            fun point(index: Int): Offset {
                val x = horizontalPadding + (size.width - horizontalPadding * 2) * index / (hourly.size - 1).coerceAtLeast(1)
                val normalized = (hourly[index].temperature - min).toFloat() / range
                val y = size.height - verticalPadding - normalized * (size.height - verticalPadding * 2)
                return Offset(x, y)
            }
            val path = Path().apply {
                hourly.indices.forEach { index ->
                    val p = point(index)
                    if (index == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
                }
            }
            drawPath(path, colors.track, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
            hourly.indices.forEach { index ->
                val p = point(index)
                drawCircle(if (index == selected) colors.focus else colors.primaryText.copy(alpha = .42f), if (index == selected) 6.dp.toPx() else 3.dp.toPx(), p)
            }
        }
    }
}

@Composable
private fun ChartTitle(title: String, value: String) {
    val colors = WeatherFocusThemeTokens.colors
    Row(Modifier.fillMaxWidth()) {
        Text(title, color = colors.secondaryText, fontSize = 12.sp, letterSpacing = 1.1.sp, modifier = Modifier.weight(1f))
        Text(
            value,
            color = colors.primaryText,
            style = TextStyle(
                fontSize = 13.sp,
                fontFeatureSettings = TabularFigures,
            ),
        )
    }
}
