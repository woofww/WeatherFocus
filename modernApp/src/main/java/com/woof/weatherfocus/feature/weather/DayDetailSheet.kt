package com.woof.weatherfocus.feature.weather

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.woof.weatherfocus.R
import com.woof.weatherfocus.core.format.formatTemperature
import com.woof.weatherfocus.core.model.DailyForecast
import com.woof.weatherfocus.core.settings.TemperatureUnit
import com.woof.weatherfocus.ui.theme.TabularFigures
import com.woof.weatherfocus.ui.theme.WeatherFocusThemeTokens

/** Single-day drill-down opened from a 7D row (kept as a bottom sheet to match app navigation). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DayDetailSheet(
    day: DailyForecast,
    daily: List<DailyForecast>,
    temperatureUnit: TemperatureUnit,
    onDismiss: () -> Unit,
) {
    val colors = WeatherFocusThemeTokens.colors
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceElevated,
        contentColor = colors.primaryText,
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 44.dp)) {
            Text(stringResource(R.string.day_detail_title), color = colors.secondaryText, fontSize = 12.sp, letterSpacing = 1.2.sp)
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(day.day, color = colors.primaryText, fontSize = 28.sp, fontWeight = FontWeight.Light)
                    Text(day.date, color = colors.secondaryText, fontSize = 13.sp)
                }
                MiniWeatherGlyph(day.condition, Modifier.size(52.dp))
            }
            Spacer(Modifier.height(22.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    formatTemperature(day.high, temperatureUnit),
                    color = colors.primaryText,
                    style = TextStyle(
                        fontSize = 56.sp,
                        fontWeight = FontWeight.Light,
                        fontFeatureSettings = TabularFigures,
                    ),
                )
                Spacer(Modifier.width(18.dp))
                Text(
                    formatTemperature(day.low, temperatureUnit),
                    color = colors.secondaryText,
                    style = TextStyle(
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Light,
                        fontFeatureSettings = TabularFigures,
                    ),
                )
            }
            Spacer(Modifier.height(28.dp))
            Text(stringResource(R.string.day_detail_range), color = colors.secondaryText, fontSize = 12.sp, letterSpacing = 1.2.sp)
            Spacer(Modifier.height(12.dp))
            DayRangeBar(day, daily)
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.day_detail_high), color = colors.secondaryText, fontSize = 11.sp)
                Spacer(Modifier.weight(1f))
                Text(stringResource(R.string.day_detail_low), color = colors.secondaryText, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun DayRangeBar(day: DailyForecast, daily: List<DailyForecast>) {
    val colors = WeatherFocusThemeTokens.colors
    val globalMin = daily.minOf { it.low }
    val globalMax = daily.maxOf { it.high }
    val range = (globalMax - globalMin).coerceAtLeast(1)
    Canvas(Modifier.fillMaxWidth().height(24.dp)) {
        val y = center.y
        drawLine(colors.track, Offset(0f, y), Offset(size.width, y), 6.dp.toPx(), StrokeCap.Round)
        val start = size.width * (day.low - globalMin) / range
        val end = size.width * (day.high - globalMin) / range
        drawLine(colors.primaryText.copy(alpha = .5f), Offset(start, y), Offset(end, y), 6.dp.toPx(), StrokeCap.Round)
        drawCircle(colors.focus, 4.dp.toPx(), Offset(start, y))
        drawCircle(colors.focus, 4.dp.toPx(), Offset(end, y))
    }
}
