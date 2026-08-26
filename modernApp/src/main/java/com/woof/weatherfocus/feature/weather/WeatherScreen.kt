package com.woof.weatherfocus.feature.weather

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.woof.weatherfocus.R
import com.woof.weatherfocus.core.model.DailyForecast
import com.woof.weatherfocus.core.model.HourlyForecast
import com.woof.weatherfocus.core.model.WeatherLocation
import com.woof.weatherfocus.core.model.WeatherMetric
import com.woof.weatherfocus.core.model.WeatherSnapshot
import com.woof.weatherfocus.ui.theme.WeatherFocusThemeStyle
import com.woof.weatherfocus.ui.theme.WeatherFocusThemeTokens

@Composable
fun WeatherScreen(
    uiState: WeatherUiState,
    themeStyle: WeatherFocusThemeStyle,
    onThemeSelected: (WeatherFocusThemeStyle) -> Unit,
    onRefresh: () -> Unit,
    onSelectLocation: (WeatherLocation) -> Unit,
    onRequestCurrentLocation: () -> Unit,
    showDailyDates: Boolean,
    onShowDailyDatesChanged: (Boolean) -> Unit,
) {
    val colors = WeatherFocusThemeTokens.colors
    Box(Modifier.fillMaxSize().background(colors.background)) {
        AnimatedContent(targetState = uiState, label = "focus-state") { state ->
            when (state) {
                WeatherUiState.Loading -> LoadingState()
                WeatherUiState.Error -> ErrorState(onRefresh)
                is WeatherUiState.Content -> WeatherContent(
                    weather = state.weather,
                    refreshing = state.isRefreshing,
                    themeStyle = themeStyle,
                    onThemeSelected = onThemeSelected,
                    onRefresh = onRefresh,
                    onSelectLocation = onSelectLocation,
                    onRequestCurrentLocation = onRequestCurrentLocation,
                    showDailyDates = showDailyDates,
                    onShowDailyDatesChanged = onShowDailyDatesChanged,
                )
            }
        }
    }
}

@Composable
private fun LoadingState() {
    val colors = WeatherFocusThemeTokens.colors
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            FocusRing(Modifier.size(112.dp), active = true)
            Spacer(Modifier.height(24.dp))
            Text(stringResource(R.string.weather_loading), color = colors.secondaryText, letterSpacing = 1.sp)
        }
    }
}

@Composable
private fun ErrorState(onRetry: () -> Unit) {
    val colors = WeatherFocusThemeTokens.colors
    Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            FocusRing(Modifier.size(92.dp), active = false)
            Spacer(Modifier.height(28.dp))
            Text(stringResource(R.string.weather_error_title), color = colors.primaryText, fontSize = 24.sp)
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.weather_error_message), color = colors.secondaryText, textAlign = TextAlign.Center)
            Spacer(Modifier.height(24.dp))
            Button(onClick = onRetry, colors = ButtonDefaults.buttonColors(containerColor = colors.primaryText)) {
                Text(stringResource(R.string.action_retry), color = colors.background)
            }
        }
    }
}

@Composable
private fun WeatherContent(
    weather: WeatherSnapshot,
    refreshing: Boolean,
    themeStyle: WeatherFocusThemeStyle,
    onThemeSelected: (WeatherFocusThemeStyle) -> Unit,
    onRefresh: () -> Unit,
    onSelectLocation: (WeatherLocation) -> Unit,
    onRequestCurrentLocation: () -> Unit,
    showDailyDates: Boolean,
    onShowDailyDatesChanged: (Boolean) -> Unit,
) {
    var selectedMetric by remember { mutableStateOf<WeatherMetric?>(null) }
    var showDetails by remember { mutableStateOf(false) }
    var showCities by remember { mutableStateOf(false) }
    val reveal = remember { Animatable(0f) }
    LaunchedEffect(weather.updatedAt) { reveal.snapTo(0f); reveal.animateTo(1f, tween(650, easing = FastOutSlowInEasing)) }

    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().alpha(reveal.value),
        contentPadding = PaddingValues(bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp),
    ) {
        item { Hero(weather, refreshing, onRefresh, { showCities = true }, { showDetails = true }) }
        item { MetricRail(weather.metrics) { selectedMetric = it } }
        item { HourlyTimeline(weather.hourly) }
        item { DailyTimeline(weather.daily, showDailyDates) }
        item { TodayNote(weather.summary) { showDetails = true } }
    }
    selectedMetric?.let { MetricSheet(it) { selectedMetric = null } }
    if (showDetails) WeatherDetailSheet(weather, themeStyle, onThemeSelected, showDailyDates, onShowDailyDatesChanged) { showDetails = false }
    if (showCities) CityPickerSheet(weather.location, onSelectLocation, onRequestCurrentLocation) { showCities = false }
}

@Composable
private fun Hero(
    weather: WeatherSnapshot,
    refreshing: Boolean,
    onRefresh: () -> Unit,
    onLocationClick: () -> Unit,
    onDetailsClick: () -> Unit,
) {
    val colors = WeatherFocusThemeTokens.colors
    Column(Modifier.padding(horizontal = 24.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).clickable(onClick = onLocationClick).padding(vertical = 6.dp)) {
                Text("${weather.location.uppercase()}  ·", color = colors.primaryText, fontWeight = FontWeight.SemiBold, letterSpacing = 1.4.sp)
                Text(weather.updatedAt, color = colors.secondaryText, fontSize = 12.sp)
            }
            Surface(onClick = onRefresh, shape = CircleShape, color = Color.Transparent, modifier = Modifier.size(52.dp)) {
                FocusRing(Modifier.padding(6.dp), active = refreshing)
            }
        }
        Spacer(Modifier.height(28.dp))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable(onClick = onDetailsClick)) {
            Column(Modifier.weight(1f).semantics { contentDescription = "${weather.temperature}°, ${weather.condition}" }) {
                Text("${weather.temperature}°", color = colors.primaryText, fontSize = 82.sp, fontWeight = FontWeight.Light, letterSpacing = (-3).sp)
                Text("${weather.condition.uppercase()}", color = colors.primaryText, letterSpacing = 1.2.sp)
                Spacer(Modifier.height(4.dp))
                Text("${weather.high}°  /  ${weather.low}°", color = colors.secondaryText)
            }
            WeatherGlyph(weather.conditionType, Modifier.size(132.dp))
        }
    }
}

@Composable
private fun MetricRail(metrics: List<WeatherMetric>, onSelect: (WeatherMetric) -> Unit) {
    val colors = WeatherFocusThemeTokens.colors
    LazyRow(contentPadding = PaddingValues(horizontal = 24.dp), horizontalArrangement = Arrangement.spacedBy(28.dp)) {
        items(metrics) { metric ->
            Column(Modifier.clickable { onSelect(metric) }.padding(vertical = 4.dp)) {
                Text(metric.value, color = colors.primaryText, fontSize = 20.sp, fontWeight = FontWeight.Medium)
                Text(metric.label.uppercase(), color = colors.secondaryText, fontSize = 12.sp, letterSpacing = .8.sp)
            }
        }
    }
}

@Composable
private fun HourlyTimeline(hourly: List<HourlyForecast>) {
    Column {
        SectionLabel(stringResource(R.string.section_24h))
        Spacer(Modifier.height(18.dp))
        LazyRow(contentPadding = PaddingValues(horizontal = 24.dp), horizontalArrangement = Arrangement.spacedBy(28.dp)) {
            items(hourly) { hour -> HourPoint(hour, hour == hourly.firstOrNull()) }
        }
    }
}

@Composable
private fun HourPoint(hour: HourlyForecast, active: Boolean) {
    val colors = WeatherFocusThemeTokens.colors
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(42.dp)) {
        Text(hour.time, color = if (active) colors.primaryText else colors.secondaryText, fontSize = 12.sp)
        Spacer(Modifier.height(10.dp))
        MiniWeatherGlyph(hour.condition, active = active, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(10.dp))
        Text("${hour.temperature}°", color = colors.primaryText, fontWeight = FontWeight.Medium)
        if (hour.precipitation > 0) Text("${hour.precipitation}%", color = colors.precipitation, fontSize = 10.sp)
    }
}

@Composable
private fun DailyTimeline(daily: List<DailyForecast>, showDates: Boolean) {
    val colors = WeatherFocusThemeTokens.colors
    Column(Modifier.padding(horizontal = 24.dp)) {
        SectionLabel(stringResource(R.string.section_7d), inset = false)
        Spacer(Modifier.height(12.dp))
        daily.forEachIndexed { index, day ->
            Row(Modifier.fillMaxWidth().padding(vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(day.day, color = colors.primaryText)
                    if (showDates) Text(day.date, color = colors.secondaryText, fontSize = 11.sp)
                }
                MiniWeatherGlyph(day.condition, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(18.dp))
                Text("${day.low}°", color = colors.secondaryText, modifier = Modifier.width(44.dp), textAlign = TextAlign.End)
                Text("${day.high}°", color = colors.primaryText, modifier = Modifier.width(52.dp), textAlign = TextAlign.End)
            }
            if (index != daily.lastIndex) HorizontalDivider(color = colors.track)
        }
    }
}

@Composable
private fun TodayNote(summary: String, onClick: () -> Unit) {
    val colors = WeatherFocusThemeTokens.colors
    Row(Modifier.padding(horizontal = 24.dp).clickable(onClick = onClick), verticalAlignment = Alignment.Top) {
        Box(Modifier.padding(top = 7.dp).size(7.dp).background(colors.focus, CircleShape))
        Spacer(Modifier.width(14.dp))
        Column {
            Text(stringResource(R.string.section_today), color = colors.secondaryText, fontSize = 12.sp, letterSpacing = 1.sp)
            Spacer(Modifier.height(6.dp))
            Text(summary, color = colors.primaryText)
        }
    }
}

@Composable
private fun SectionLabel(text: String, inset: Boolean = true) {
    val colors = WeatherFocusThemeTokens.colors
    Text(text, color = colors.secondaryText, fontSize = 12.sp, letterSpacing = 1.4.sp,
        modifier = if (inset) Modifier.padding(horizontal = 24.dp) else Modifier)
}
