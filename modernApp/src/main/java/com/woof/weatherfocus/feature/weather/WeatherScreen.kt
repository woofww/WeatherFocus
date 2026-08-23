package com.woof.weatherfocus.feature.weather

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.woof.weatherfocus.R
import com.woof.weatherfocus.core.model.DailyForecast
import com.woof.weatherfocus.core.model.HourlyForecast
import com.woof.weatherfocus.core.model.WeatherLocation
import com.woof.weatherfocus.core.model.WeatherMetric
import com.woof.weatherfocus.core.model.WeatherSnapshot
import com.woof.weatherfocus.data.weather.PreviewWeatherRepository
import com.woof.weatherfocus.data.weather.WeatherRepository
import com.woof.weatherfocus.ui.theme.WeatherFocusThemeStyle
import com.woof.weatherfocus.ui.theme.WeatherFocusThemeTokens

@Composable
fun WeatherRoute(
    repository: WeatherRepository = PreviewWeatherRepository(),
    themeStyle: WeatherFocusThemeStyle = WeatherFocusThemeStyle.Focus,
    onThemeSelected: (WeatherFocusThemeStyle) -> Unit = {},
    viewModel: WeatherViewModel = viewModel { WeatherViewModel(repository) },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    WeatherScreen(
        uiState = uiState,
        themeStyle = themeStyle,
        onThemeSelected = onThemeSelected,
        onRefresh = viewModel::refresh,
        onSelectLocation = viewModel::selectLocation,
    )
}

@Composable
fun WeatherScreen(
    uiState: WeatherUiState,
    themeStyle: WeatherFocusThemeStyle,
    onThemeSelected: (WeatherFocusThemeStyle) -> Unit,
    onRefresh: () -> Unit,
    onSelectLocation: (WeatherLocation) -> Unit,
) {
    val colors = WeatherFocusThemeTokens.colors
    Box(Modifier.fillMaxSize().background(colors.background)) {
        AnimatedContent(targetState = uiState, label = "focus-state") { state ->
            when (state) {
                WeatherUiState.Loading -> LoadingState()
                is WeatherUiState.Error -> ErrorState(onRefresh)
                is WeatherUiState.Content -> WeatherContent(
                    weather = state.weather,
                    refreshing = state.isRefreshing,
                    themeStyle = themeStyle,
                    onThemeSelected = onThemeSelected,
                    onRefresh = onRefresh,
                    onSelectLocation = onSelectLocation,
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
        item { DailyTimeline(weather.daily) }
        item { TodayNote(weather.summary) { showDetails = true } }
    }
    selectedMetric?.let { MetricSheet(it) { selectedMetric = null } }
    if (showDetails) WeatherDetailSheet(weather, themeStyle, onThemeSelected) { showDetails = false }
    if (showCities) CityPickerSheet(weather.location, onSelectLocation) { showCities = false }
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
                Text(weather.condition.uppercase(), color = colors.primaryText, letterSpacing = 1.2.sp)
                Spacer(Modifier.height(4.dp))
                Text("${weather.high}°  /  ${weather.low}°", color = colors.secondaryText)
            }
            FocusRing(Modifier.size(132.dp), active = true)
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
        Spacer(Modifier.height(14.dp))
        Box(Modifier.size(if (active) 9.dp else 5.dp).background(if (active) colors.focus else colors.primaryText.copy(alpha = .42f), CircleShape))
        Spacer(Modifier.height(14.dp))
        Text("${hour.temperature}°", color = colors.primaryText, fontWeight = FontWeight.Medium)
        if (hour.precipitation > 0) Text("${hour.precipitation}%", color = colors.precipitation, fontSize = 10.sp)
    }
}

@Composable
private fun DailyTimeline(daily: List<DailyForecast>) {
    val colors = WeatherFocusThemeTokens.colors
    Column(Modifier.padding(horizontal = 24.dp)) {
        SectionLabel(stringResource(R.string.section_7d), inset = false)
        Spacer(Modifier.height(12.dp))
        daily.forEachIndexed { index, day ->
            Row(Modifier.fillMaxWidth().padding(vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(day.day, color = colors.primaryText, modifier = Modifier.weight(1f))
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MetricSheet(metric: WeatherMetric, onDismiss: () -> Unit) {
    val colors = WeatherFocusThemeTokens.colors
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = colors.surface, contentColor = colors.primaryText) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 28.dp).padding(bottom = 36.dp)) {
            Text(stringResource(R.string.metric_detail_title), color = colors.secondaryText, fontSize = 12.sp)
            Spacer(Modifier.height(18.dp))
            Text(metric.value, fontSize = 42.sp, fontWeight = FontWeight.Light)
            Text(metric.label, color = colors.secondaryText, fontSize = 16.sp)
        }
    }
}

@Composable
private fun FocusRing(modifier: Modifier = Modifier, active: Boolean) {
    val colors = WeatherFocusThemeTokens.colors
    val transition = rememberInfiniteTransition(label = "focus-motion")
    val phase by transition.animateFloat(
        0f, 360f,
        infiniteRepeatable(tween(if (active) 4200 else 9000), RepeatMode.Restart),
        label = "ring-phase",
    )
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
