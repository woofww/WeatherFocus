package com.woof.weatherfocus.feature.weather

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.woof.weatherfocus.R
import com.woof.weatherfocus.core.model.DailyForecast
import com.woof.weatherfocus.core.model.FeaturedLocations
import com.woof.weatherfocus.core.model.HourlyForecast
import com.woof.weatherfocus.core.model.WeatherLocation
import com.woof.weatherfocus.core.model.WeatherSnapshot
import com.woof.weatherfocus.core.model.AltitudeSource
import com.woof.weatherfocus.ui.theme.WeatherFocusThemeStyle
import com.woof.weatherfocus.ui.theme.WeatherFocusThemeTokens
import java.time.LocalTime
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherDetailSheet(
    weather: WeatherSnapshot,
    themeStyle: WeatherFocusThemeStyle,
    onThemeSelected: (WeatherFocusThemeStyle) -> Unit,
    showDailyDates: Boolean,
    onShowDailyDatesChanged: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = WeatherFocusThemeTokens.colors
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        contentColor = colors.primaryText,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 24.dp, end = 24.dp, bottom = 44.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp),
        ) {
            item {
                Text(stringResource(R.string.details_title), color = colors.secondaryText, fontSize = 12.sp, letterSpacing = 1.2.sp)
                Spacer(Modifier.height(8.dp))
                Text("${weather.temperature}°  ${weather.condition}", color = colors.primaryText, fontSize = 34.sp, fontWeight = FontWeight.Light)
                Text(weather.summary, color = colors.secondaryText)
            }
            item { PositionAndSun(weather) }
            item { TemperatureTrack(weather.hourly) }
            item { PrecipitationPulse(weather.hourly) }
            item { DailyRangeRail(weather.daily) }
            item { ThemeSelector(themeStyle, onThemeSelected) }
            item { DateDisplaySetting(showDailyDates, onShowDailyDatesChanged) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityPickerSheet(
    selectedName: String,
    onSelect: (WeatherLocation) -> Unit,
    onCurrentLocation: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = WeatherFocusThemeTokens.colors
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = colors.surface, contentColor = colors.primaryText) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
            Text(stringResource(R.string.city_picker_title), fontSize = 28.sp, fontWeight = FontWeight.Light)
            Text(stringResource(R.string.city_picker_hint), color = colors.secondaryText)
            Spacer(Modifier.height(20.dp))
            Row(
                Modifier.fillMaxWidth().clickable {
                    onCurrentLocation()
                    onDismiss()
                }.padding(vertical = 15.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(9.dp).background(colors.focus, CircleShape))
                Spacer(Modifier.size(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.current_location), fontSize = 18.sp)
                    Text(stringResource(R.string.current_location_hint), color = colors.secondaryText, fontSize = 12.sp)
                }
            }
            HorizontalDivider(color = colors.track)
            LazyColumn(modifier = Modifier.fillMaxWidth().height(420.dp)) {
                items(FeaturedLocations.all) { location ->
                    val displayName = location.displayName()
                    Row(
                        Modifier.fillMaxWidth().clickable {
                            onSelect(location)
                            onDismiss()
                        }.padding(vertical = 15.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.size(7.dp).background(if (displayName == selectedName) colors.focus else colors.track, CircleShape))
                        Spacer(Modifier.size(14.dp))
                        Text(displayName, modifier = Modifier.weight(1f), fontSize = 18.sp)
                        Text(location.nameEn, color = colors.secondaryText, fontSize = 12.sp)
                    }
                    HorizontalDivider(color = colors.track)
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun PositionAndSun(weather: WeatherSnapshot) {
    val colors = WeatherFocusThemeTokens.colors
    Column {
        Text(stringResource(R.string.position_title), color = colors.secondaryText, fontSize = 12.sp, letterSpacing = 1.2.sp)
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PositionValue(
                stringResource(R.string.longitude),
                weather.longitude?.let { String.format(Locale.getDefault(), "%.4f°", it) } ?: "—",
                Modifier.weight(1f),
            )
            PositionValue(
                stringResource(R.string.latitude),
                weather.latitude?.let { String.format(Locale.getDefault(), "%.4f°", it) } ?: "—",
                Modifier.weight(1f),
            )
            PositionValue(
                if (weather.altitudeSource == AltitudeSource.BarometerEstimate) stringResource(R.string.altitude_estimated) else stringResource(R.string.altitude),
                weather.altitudeMeters?.let { String.format(Locale.getDefault(), if (weather.altitudeSource == AltitudeSource.BarometerEstimate) "~%.0f m" else "%.0f m", it) }
                    ?: stringResource(R.string.altitude_unavailable),
                Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(28.dp))
        SunOrbit(weather.sunrise, weather.sunset)
    }
}

@Composable
private fun DateDisplaySetting(showDates: Boolean, onChanged: (Boolean) -> Unit) {
    val colors = WeatherFocusThemeTokens.colors
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.daily_date_setting), color = colors.primaryText)
            Text(stringResource(R.string.daily_date_setting_hint), color = colors.secondaryText, fontSize = 12.sp)
        }
        Switch(checked = showDates, onCheckedChange = onChanged)
    }
}

@Composable
private fun PositionValue(label: String, value: String, modifier: Modifier = Modifier) {
    val colors = WeatherFocusThemeTokens.colors
    Column(modifier) {
        Text(value, color = colors.primaryText, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        Text(label.uppercase(), color = colors.secondaryText, fontSize = 10.sp, letterSpacing = .7.sp)
    }
}

@Composable
private fun SunOrbit(sunrise: String?, sunset: String?) {
    val colors = WeatherFocusThemeTokens.colors
    val unavailable = stringResource(R.string.altitude_unavailable)
    Column {
        ChartTitle(stringResource(R.string.sun_title), "${sunrise ?: unavailable} — ${sunset ?: unavailable}")
        Spacer(Modifier.height(12.dp))
        Canvas(Modifier.fillMaxWidth().height(118.dp).semantics {
            contentDescription = "${sunrise ?: unavailable}, ${sunset ?: unavailable}"
        }) {
            val padding = 12.dp.toPx()
            val radius = (size.width - padding * 2) / 2f
            val baseY = size.height - 12.dp.toPx()
            drawArc(
                color = colors.track,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(padding, baseY - radius),
                size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
                style = Stroke(4.dp.toPx(), cap = StrokeCap.Round),
            )
            val rise = sunrise?.toMinutes()
            val set = sunset?.toMinutes()
            if (rise != null && set != null && set > rise) {
                val progress = ((LocalTime.now().hour * 60 + LocalTime.now().minute - rise).toFloat() / (set - rise)).coerceIn(0f, 1f)
                drawArc(
                    color = colors.energy,
                    startAngle = 180f,
                    sweepAngle = 180f * progress,
                    useCenter = false,
                    topLeft = Offset(padding, baseY - radius),
                    size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
                    style = Stroke(4.dp.toPx(), cap = StrokeCap.Round),
                )
                val angle = PI - progress * PI
                val point = Offset(
                    x = center.x + radius * cos(angle).toFloat(),
                    y = baseY - radius * sin(angle).toFloat(),
                )
                drawCircle(colors.focus, 7.dp.toPx(), point)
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
private fun TemperatureTrack(hourly: List<HourlyForecast>) {
    val colors = WeatherFocusThemeTokens.colors
    if (hourly.isEmpty()) return
    var selected by remember { mutableIntStateOf(0) }
    val item = hourly[selected.coerceIn(hourly.indices)]
    Column {
        ChartTitle(stringResource(R.string.chart_temperature), "${item.time}  ${item.temperature}°")
        Spacer(Modifier.height(16.dp))
        val description = hourly.joinToString { "${it.time} ${it.temperature}°" }
        Canvas(
            Modifier.fillMaxWidth().height(150.dp)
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
private fun PrecipitationPulse(hourly: List<HourlyForecast>) {
    val colors = WeatherFocusThemeTokens.colors
    Column {
        ChartTitle(stringResource(R.string.chart_precipitation), "${hourly.maxOfOrNull { it.precipitation } ?: 0}%")
        Spacer(Modifier.height(16.dp))
        Canvas(Modifier.fillMaxWidth().height(92.dp).semantics {
            contentDescription = hourly.joinToString { "${it.time} ${it.precipitation}%" }
        }) {
            if (hourly.isEmpty()) return@Canvas
            val slot = size.width / hourly.size
            hourly.forEachIndexed { index, hour ->
                val intensity = hour.precipitation / 100f
                val x = slot * index + slot / 2
                val count = 1 + (intensity * 5).toInt()
                repeat(count) { dot ->
                    val y = size.height - 8.dp.toPx() - dot * 12.dp.toPx()
                    drawCircle(
                        colors.precipitation.copy(alpha = .25f + intensity * .75f),
                        (2.5f + intensity * 3f).dp.toPx(),
                        Offset(x, y),
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyRangeRail(daily: List<DailyForecast>) {
    val colors = WeatherFocusThemeTokens.colors
    if (daily.isEmpty()) return
    val globalMin = daily.minOf { it.low }
    val globalMax = daily.maxOf { it.high }
    val range = (globalMax - globalMin).coerceAtLeast(1)
    Column {
        ChartTitle(stringResource(R.string.chart_daily_range), "$globalMin° — $globalMax°")
        Spacer(Modifier.height(12.dp))
        daily.forEach { day ->
            Row(Modifier.fillMaxWidth().padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(day.day, color = colors.secondaryText, modifier = Modifier.weight(.28f), fontSize = 13.sp)
                Canvas(Modifier.weight(.72f).height(20.dp).semantics { contentDescription = "${day.day} ${day.low}° ${day.high}°" }) {
                    val y = center.y
                    drawLine(colors.track, Offset(0f, y), Offset(size.width, y), 4.dp.toPx(), StrokeCap.Round)
                    val start = size.width * (day.low - globalMin) / range
                    val end = size.width * (day.high - globalMin) / range
                    drawLine(colors.energy, Offset(start, y), Offset(end, y), 6.dp.toPx(), StrokeCap.Round)
                    drawCircle(colors.focus, 4.dp.toPx(), Offset(end, y))
                }
            }
        }
    }
}

@Composable
private fun ThemeSelector(selected: WeatherFocusThemeStyle, onSelect: (WeatherFocusThemeStyle) -> Unit) {
    val colors = WeatherFocusThemeTokens.colors
    Column {
        Text(stringResource(R.string.theme_title), color = colors.secondaryText, fontSize = 12.sp, letterSpacing = 1.2.sp)
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
            WeatherFocusThemeStyle.entries.forEach { style ->
                val label = when (style) {
                    WeatherFocusThemeStyle.Focus -> stringResource(R.string.theme_focus)
                    WeatherFocusThemeStyle.Paper -> stringResource(R.string.theme_paper)
                    WeatherFocusThemeStyle.Atmosphere -> stringResource(R.string.theme_atmosphere)
                }
                Column(Modifier.clickable { onSelect(style) }, horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(38.dp).background(themePreviewColor(style), CircleShape)) {
                        if (style == selected) Box(Modifier.align(Alignment.Center).size(8.dp).background(colors.focus, CircleShape))
                    }
                    Spacer(Modifier.height(7.dp))
                    Text(label, color = if (style == selected) colors.primaryText else colors.secondaryText, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun ChartTitle(title: String, value: String) {
    val colors = WeatherFocusThemeTokens.colors
    Row(Modifier.fillMaxWidth()) {
        Text(title, color = colors.secondaryText, fontSize = 12.sp, letterSpacing = 1.1.sp, modifier = Modifier.weight(1f))
        Text(value, color = colors.primaryText, fontSize = 13.sp)
    }
}

private fun themePreviewColor(style: WeatherFocusThemeStyle) = when (style) {
    WeatherFocusThemeStyle.Focus -> androidx.compose.ui.graphics.Color(0xFF10100F)
    WeatherFocusThemeStyle.Paper -> androidx.compose.ui.graphics.Color(0xFFF2F0E9)
    WeatherFocusThemeStyle.Atmosphere -> androidx.compose.ui.graphics.Color(0xFF1A3242)
}
