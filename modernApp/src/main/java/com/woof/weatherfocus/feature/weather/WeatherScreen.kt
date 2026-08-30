package com.woof.weatherfocus.feature.weather

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.woof.weatherfocus.R
import com.woof.weatherfocus.core.format.formatTemperature
import com.woof.weatherfocus.core.format.toTemperature
import com.woof.weatherfocus.core.launcher.LauncherIcon
import com.woof.weatherfocus.core.model.DailyForecast
import com.woof.weatherfocus.core.model.HourlyForecast
import com.woof.weatherfocus.core.model.WeatherLocation
import com.woof.weatherfocus.core.model.WeatherMetric
import com.woof.weatherfocus.core.model.WeatherMetricType
import com.woof.weatherfocus.core.model.WeatherSnapshot
import com.woof.weatherfocus.core.settings.LanguageSetting
import com.woof.weatherfocus.core.settings.TemperatureUnit
import com.woof.weatherfocus.feature.settings.SettingsSheet
import com.woof.weatherfocus.ui.motion.isReduceMotionEnabled
import com.woof.weatherfocus.ui.theme.TabularFigures
import com.woof.weatherfocus.ui.theme.WeatherFocusThemeStyle
import com.woof.weatherfocus.ui.theme.WeatherFocusThemeTokens

@Composable
fun WeatherScreen(
    uiState: WeatherUiState,
    selectedLocationId: String?,
    favoriteIds: Set<String>,
    recentIds: List<String>,
    settings: WeatherSettings,
    onThemeSelected: (WeatherFocusThemeStyle) -> Unit,
    onTemperatureUnitSelected: (TemperatureUnit) -> Unit,
    onLanguageSelected: (LanguageSetting) -> Unit,
    onLauncherIconSelected: (LauncherIcon) -> Unit,
    onShowDailyDatesChanged: (Boolean) -> Unit,
    onToggleFavorite: (WeatherLocation) -> Unit,
    onRefresh: () -> Unit,
    onSelectLocation: (WeatherLocation) -> Unit,
    onRequestCurrentLocation: () -> Unit,
) {
    val colors = WeatherFocusThemeTokens.colors
    val reduceMotion = isReduceMotionEnabled()
    Box(Modifier.fillMaxSize().background(colors.background)) {
        if (reduceMotion) {
            WeatherStateContent(
                uiState = uiState,
                selectedLocationId = selectedLocationId,
                favoriteIds = favoriteIds,
                recentIds = recentIds,
                settings = settings,
                onThemeSelected = onThemeSelected,
                onTemperatureUnitSelected = onTemperatureUnitSelected,
                onLanguageSelected = onLanguageSelected,
                onLauncherIconSelected = onLauncherIconSelected,
                onShowDailyDatesChanged = onShowDailyDatesChanged,
                onToggleFavorite = onToggleFavorite,
                onRefresh = onRefresh,
                onSelectLocation = onSelectLocation,
                onRequestCurrentLocation = onRequestCurrentLocation,
            )
        } else {
            AnimatedContent(targetState = uiState, label = "focus-state") { state ->
                WeatherStateContent(
                    uiState = state,
                    selectedLocationId = selectedLocationId,
                    favoriteIds = favoriteIds,
                    recentIds = recentIds,
                    settings = settings,
                    onThemeSelected = onThemeSelected,
                    onTemperatureUnitSelected = onTemperatureUnitSelected,
                    onLanguageSelected = onLanguageSelected,
                    onLauncherIconSelected = onLauncherIconSelected,
                    onShowDailyDatesChanged = onShowDailyDatesChanged,
                    onToggleFavorite = onToggleFavorite,
                    onRefresh = onRefresh,
                    onSelectLocation = onSelectLocation,
                    onRequestCurrentLocation = onRequestCurrentLocation,
                )
            }
        }
    }
}

@Composable
private fun WeatherStateContent(
    uiState: WeatherUiState,
    selectedLocationId: String?,
    favoriteIds: Set<String>,
    recentIds: List<String>,
    settings: WeatherSettings,
    onThemeSelected: (WeatherFocusThemeStyle) -> Unit,
    onTemperatureUnitSelected: (TemperatureUnit) -> Unit,
    onLanguageSelected: (LanguageSetting) -> Unit,
    onLauncherIconSelected: (LauncherIcon) -> Unit,
    onShowDailyDatesChanged: (Boolean) -> Unit,
    onToggleFavorite: (WeatherLocation) -> Unit,
    onRefresh: () -> Unit,
    onSelectLocation: (WeatherLocation) -> Unit,
    onRequestCurrentLocation: () -> Unit,
) {
    when (uiState) {
        WeatherUiState.Loading -> LoadingState()
        WeatherUiState.Error -> ErrorState(onRefresh)
        is WeatherUiState.Content -> WeatherContent(
            weather = uiState.weather,
            refreshing = uiState.isRefreshing,
            selectedLocationId = selectedLocationId,
            favoriteIds = favoriteIds,
            recentIds = recentIds,
            settings = settings,
            onThemeSelected = onThemeSelected,
            onTemperatureUnitSelected = onTemperatureUnitSelected,
            onLanguageSelected = onLanguageSelected,
            onLauncherIconSelected = onLauncherIconSelected,
            onShowDailyDatesChanged = onShowDailyDatesChanged,
            onToggleFavorite = onToggleFavorite,
            onRefresh = onRefresh,
            onSelectLocation = onSelectLocation,
            onRequestCurrentLocation = onRequestCurrentLocation,
        )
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
    selectedLocationId: String?,
    favoriteIds: Set<String>,
    recentIds: List<String>,
    settings: WeatherSettings,
    onThemeSelected: (WeatherFocusThemeStyle) -> Unit,
    onTemperatureUnitSelected: (TemperatureUnit) -> Unit,
    onLanguageSelected: (LanguageSetting) -> Unit,
    onLauncherIconSelected: (LauncherIcon) -> Unit,
    onShowDailyDatesChanged: (Boolean) -> Unit,
    onToggleFavorite: (WeatherLocation) -> Unit,
    onRefresh: () -> Unit,
    onSelectLocation: (WeatherLocation) -> Unit,
    onRequestCurrentLocation: () -> Unit,
) {
    var selectedMetric by remember { mutableStateOf<WeatherMetric?>(null) }
    var showDetails by remember { mutableStateOf(false) }
    var showCities by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var selectedDay by remember { mutableStateOf<DailyForecast?>(null) }
    val reveal = remember { Animatable(0f) }
    val reduceMotion = isReduceMotionEnabled()
    LaunchedEffect(weather.updatedAt) {
        reveal.snapTo(0f)
        if (reduceMotion) reveal.snapTo(1f)
        else reveal.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
    }

    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().alpha(reveal.value),
        contentPadding = PaddingValues(bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        item {
            Hero(
                weather = weather,
                refreshing = refreshing,
                temperatureUnit = settings.temperatureUnit,
                themeStyle = settings.theme,
                onRefresh = onRefresh,
                onLocationClick = { showCities = true },
                onSettingsClick = { showSettings = true },
                onDetailsClick = { showDetails = true },
            )
        }
        item {
            MetricRail(
                metrics = weather.metrics,
                feelsLike = weather.feelsLike,
                temperatureUnit = settings.temperatureUnit,
                onSelect = { selectedMetric = it },
            )
        }
        item { HourlyTimeline(weather.hourly, settings.temperatureUnit) }
        item {
            DailyTimeline(
                daily = weather.daily,
                showDates = settings.showDailyDates,
                temperatureUnit = settings.temperatureUnit,
                onDayClick = { selectedDay = it },
            )
        }
        item { TodayNote(weather.summary) { showDetails = true } }
    }
    selectedMetric?.let { MetricSheet(it) { selectedMetric = null } }
    if (showDetails) {
        WeatherDetailSheet(weather, settings.temperatureUnit) { showDetails = false }
    }
    if (showCities) {
        CityPickerSheet(
            selectedLocationId = selectedLocationId,
            favoriteIds = favoriteIds,
            recentIds = recentIds,
            onSelect = onSelectLocation,
            onToggleFavorite = onToggleFavorite,
            onCurrentLocation = onRequestCurrentLocation,
            onDismiss = { showCities = false },
        )
    }
    if (showSettings) {
        SettingsSheet(
            settings = settings,
            onThemeSelected = onThemeSelected,
            onTemperatureUnitSelected = onTemperatureUnitSelected,
            onLanguageSelected = onLanguageSelected,
            onLauncherIconSelected = onLauncherIconSelected,
            onShowDailyDatesChanged = onShowDailyDatesChanged,
            onDismiss = { showSettings = false },
        )
    }
    selectedDay?.let { day ->
        DayDetailSheet(
            day = day,
            daily = weather.daily,
            temperatureUnit = settings.temperatureUnit,
            onDismiss = { selectedDay = null },
        )
    }
}

@Composable
private fun Hero(
    weather: WeatherSnapshot,
    refreshing: Boolean,
    temperatureUnit: TemperatureUnit,
    themeStyle: WeatherFocusThemeStyle,
    onRefresh: () -> Unit,
    onLocationClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onDetailsClick: () -> Unit,
) {
    val colors = WeatherFocusThemeTokens.colors
    val settingsHint = stringResource(R.string.settings_open_hint)
    val reduceMotion = isReduceMotionEnabled()
    val heroReveal = remember(weather.updatedAt) { Animatable(if (reduceMotion) 1f else 0f) }
    LaunchedEffect(weather.updatedAt) {
        if (!reduceMotion) {
            heroReveal.animateTo(1f, tween(420, delayMillis = 80, easing = FastOutSlowInEasing))
        }
    }
    val temperatureLabel = buildAnnotatedString {
        append(weather.temperature.toTemperature(temperatureUnit).toString())
        withStyle(
            SpanStyle(
                fontSize = 40.sp,
                fontWeight = FontWeight.Light,
                baselineShift = BaselineShift(0.32f),
            ),
        ) {
            append("°")
        }
    }
    Box(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp)) {
        WeatherField(
            condition = weather.conditionType,
            themeStyle = themeStyle,
            modifier = Modifier.align(Alignment.TopEnd).size(430.dp, 318.dp),
        )
        Column(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(
                    Modifier
                        .weight(1f)
                        .clickable(onClick = onLocationClick)
                        .padding(vertical = 6.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(4.dp).background(colors.focus, CircleShape))
                        Spacer(Modifier.width(7.dp))
                        Text(
                            weather.location.uppercase(),
                            color = colors.primaryText,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            letterSpacing = 2.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(weather.updatedAt, color = colors.secondaryText, fontSize = 11.sp)
                }
                Surface(
                    onClick = onSettingsClick,
                    shape = CircleShape,
                    color = Color.Transparent,
                    modifier = Modifier.size(48.dp),
                ) {
                    SettingsGlyph(
                        Modifier
                            .padding(7.dp)
                            .semantics { contentDescription = settingsHint },
                    )
                }
                Surface(
                    onClick = onRefresh,
                    shape = CircleShape,
                    color = Color.Transparent,
                    modifier = Modifier.size(48.dp),
                ) {
                    FocusRing(Modifier.padding(4.dp), active = refreshing)
                }
            }
            Spacer(Modifier.height(28.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .graphicsLayer {
                        val progress = heroReveal.value
                        scaleX = .96f + .04f * progress
                        scaleY = .96f + .04f * progress
                        alpha = progress
                    }
                    .clickable(onClick = onDetailsClick),
            ) {
                Column(
                    Modifier
                        .weight(1f)
                        .semantics {
                            contentDescription = "${formatTemperature(weather.temperature, temperatureUnit)}, ${weather.condition}"
                        },
                ) {
                    Text(
                        temperatureLabel,
                        style = TextStyle(
                            fontSize = 84.sp,
                            fontWeight = FontWeight.Light,
                            letterSpacing = (-2.5).sp,
                            fontFeatureSettings = TabularFigures,
                        ),
                        color = colors.primaryText,
                    )
                    Text(
                        weather.condition.uppercase(),
                        color = colors.primaryText,
                        fontSize = 13.sp,
                        letterSpacing = 2.6.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "${weather.high.toTemperature(temperatureUnit)}°\u2009/\u2009${weather.low.toTemperature(temperatureUnit)}°",
                        color = colors.secondaryText,
                        style = TextStyle(
                            fontSize = 15.sp,
                            fontFeatureSettings = TabularFigures,
                        ),
                    )
                }
                WeatherGlyph(weather.conditionType, Modifier.size(82.dp))
            }
        }
    }
}

@Composable
private fun SettingsGlyph(modifier: Modifier = Modifier) {
    val colors = WeatherFocusThemeTokens.colors
    Canvas(modifier) {
        val unit = size.minDimension
        val ink = colors.secondaryText.copy(alpha = .9f)
        drawCircle(ink, unit * .10f, center)
        repeat(8) { index ->
            val angle = index * 45f * (kotlin.math.PI.toFloat() / 180f)
            val inner = unit * .20f
            val outer = unit * .33f
            val x1 = center.x + inner * kotlin.math.cos(angle)
            val y1 = center.y + inner * kotlin.math.sin(angle)
            val x2 = center.x + outer * kotlin.math.cos(angle)
            val y2 = center.y + outer * kotlin.math.sin(angle)
            drawLine(ink, Offset(x1, y1), Offset(x2, y2), unit * .04f, StrokeCap.Round)
        }
    }
}

@Composable
private fun MetricRail(
    metrics: List<WeatherMetric>,
    feelsLike: Int,
    temperatureUnit: TemperatureUnit,
    onSelect: (WeatherMetric) -> Unit,
) {
    val colors = WeatherFocusThemeTokens.colors
    Column(Modifier.fillMaxWidth()) {
        HorizontalDivider(color = colors.track)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items(metrics) { metric ->
                val shortLabel = when (metric.type) {
                    WeatherMetricType.FeelsLike -> stringResource(R.string.metric_feels_like_short)
                    WeatherMetricType.Humidity -> stringResource(R.string.metric_humidity_short)
                    WeatherMetricType.Wind -> stringResource(R.string.metric_wind_short)
                    WeatherMetricType.Visibility -> stringResource(R.string.metric_visibility_short)
                    WeatherMetricType.Air -> stringResource(R.string.metric_air_short)
                }
                val fullLabel = when (metric.type) {
                    WeatherMetricType.FeelsLike -> stringResource(R.string.metric_feels_like)
                    WeatherMetricType.Humidity -> stringResource(R.string.metric_humidity)
                    WeatherMetricType.Visibility -> stringResource(R.string.metric_visibility)
                    WeatherMetricType.Air -> stringResource(R.string.metric_air)
                    WeatherMetricType.Wind -> metric.label
                }
                val value = when (metric.type) {
                    WeatherMetricType.FeelsLike -> formatTemperature(feelsLike, temperatureUnit)
                    else -> metric.value
                }
                Row(
                    Modifier
                        .clickable { onSelect(metric.copy(label = fullLabel, value = value)) }
                        .padding(vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MetricGlyph(metric.type, Modifier.size(13.dp))
                    Spacer(Modifier.width(7.dp))
                    Text(
                        value,
                        color = colors.primaryText,
                        style = TextStyle(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            fontFeatureSettings = TabularFigures,
                        ),
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        shortLabel,
                        color = colors.secondaryText,
                        fontSize = 9.sp,
                        letterSpacing = .8.sp,
                    )
                }
            }
        }
        HorizontalDivider(color = colors.track)
    }
}

@Composable
private fun MetricGlyph(type: WeatherMetricType, modifier: Modifier = Modifier) {
    val colors = WeatherFocusThemeTokens.colors
    val ink = colors.secondaryText
    Canvas(modifier) {
        val u = size.minDimension
        when (type) {
            WeatherMetricType.FeelsLike -> {
                drawLine(ink, Offset(u * .5f, u * .30f), Offset(u * .5f, u * .60f), u * .08f, StrokeCap.Round)
                drawCircle(ink, u * .14f, Offset(u * .5f, u * .72f))
            }
            WeatherMetricType.Humidity -> {
                val drop = Path().apply {
                    moveTo(u * .5f, u * .12f)
                    quadraticTo(u * .9f, u * .55f, u * .5f, u * .9f)
                    quadraticTo(u * .1f, u * .55f, u * .5f, u * .12f)
                }
                drawPath(drop, ink, style = Stroke(u * .06f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            WeatherMetricType.Wind -> {
                drawLine(ink, Offset(u * .12f, u * .42f), Offset(u * .88f, u * .42f), u * .07f, StrokeCap.Round)
                drawLine(ink.copy(alpha = .55f), Offset(u * .12f, u * .66f), Offset(u * .66f, u * .66f), u * .07f, StrokeCap.Round)
            }
            WeatherMetricType.Visibility -> {
                drawCircle(ink, u * .11f, Offset(u * .5f, u * .42f))
                drawLine(ink.copy(alpha = .55f), Offset(u * .18f, u * .82f), Offset(u * .5f, u * .56f), u * .07f, StrokeCap.Round)
                drawLine(ink.copy(alpha = .55f), Offset(u * .5f, u * .56f), Offset(u * .82f, u * .82f), u * .07f, StrokeCap.Round)
            }
            WeatherMetricType.Air -> {
                drawCircle(ink, u * .08f, Offset(u * .34f, u * .38f))
                drawCircle(ink.copy(alpha = .6f), u * .08f, Offset(u * .54f, u * .56f))
                drawCircle(ink.copy(alpha = .38f), u * .08f, Offset(u * .72f, u * .36f))
            }
        }
    }
}

@Composable
private fun HourlyTimeline(hourly: List<HourlyForecast>, temperatureUnit: TemperatureUnit) {
    val colors = WeatherFocusThemeTokens.colors
    var selected by remember { mutableIntStateOf(0) }
    val reduceMotion = isReduceMotionEnabled()
    val animatedSelected by animateIntAsState(
        targetValue = selected,
        animationSpec = tween(if (reduceMotion) 0 else 180, easing = FastOutSlowInEasing),
        label = "hour-focus",
    )
    val itemWidth = 44.dp
    val spacing = 20.dp
    Column {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(R.string.section_24h),
                color = colors.secondaryText,
                fontSize = 12.sp,
                letterSpacing = 1.4.sp,
                modifier = Modifier.weight(1f),
            )
            if (hourly.isNotEmpty()) {
                val item = hourly[animatedSelected.coerceIn(hourly.indices)]
                Text(
                    "${item.time} · ${formatTemperature(item.temperature, temperatureUnit)}",
                    color = colors.secondaryText,
                    style = TextStyle(
                        fontSize = 11.sp,
                        fontFeatureSettings = TabularFigures,
                    ),
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(
            Modifier
                .drawBehind {
                    if (hourly.size >= 4) {
                        val startPad = 24.dp.toPx()
                        val w = itemWidth.toPx()
                        val gap = spacing.toPx()
                        val temps = hourly.map { it.temperature }
                        val min = temps.minOrNull() ?: return@drawBehind
                        val max = temps.maxOrNull() ?: return@drawBehind
                        val range = (max - min).coerceAtLeast(1)
                        val top = 6.dp.toPx()
                        val bottom = size.height - 6.dp.toPx()
                        // Align the curve point with the center of each 44dp HourPoint (WF-016).
                        fun xFor(index: Int): Float = startPad + index * (w + gap) + w / 2f
                        fun yFor(temp: Int): Float = bottom - (temp - min).toFloat() / range * (bottom - top)
                        val curve = Path().apply {
                            hourly.indices.forEach { index ->
                                val point = Offset(xFor(index), yFor(temps[index]))
                                if (index == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
                            }
                        }
                        drawPath(
                            curve,
                            colors.primaryText.copy(alpha = .18f),
                            style = Stroke(1.5.dp.toPx(), cap = StrokeCap.Round),
                        )
                        val focusIndex = animatedSelected.coerceIn(hourly.indices)
                        val focus = Offset(xFor(focusIndex), yFor(temps[focusIndex]))
                        drawCircle(colors.focus.copy(alpha = .2f), 9.dp.toPx(), focus)
                        drawCircle(colors.focus, 5.dp.toPx(), focus)
                    }
                }
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(spacing),
        ) {
            Spacer(Modifier.width(24.dp))
            hourly.forEachIndexed { index, hour ->
                HourPoint(
                    hour = hour,
                    active = index == selected,
                    temperatureUnit = temperatureUnit,
                    onClick = { selected = index },
                )
            }
            Spacer(Modifier.width(24.dp))
        }
    }
}

@Composable
private fun HourPoint(
    hour: HourlyForecast,
    active: Boolean,
    temperatureUnit: TemperatureUnit,
    onClick: () -> Unit,
) {
    val colors = WeatherFocusThemeTokens.colors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(44.dp)
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
    ) {
        Text(
            hour.time,
            color = if (active) colors.primaryText else colors.secondaryText,
            fontSize = 11.sp,
        )
        Spacer(Modifier.height(8.dp))
        Box(contentAlignment = Alignment.Center) {
            if (active) {
                Box(Modifier.size(24.dp).background(colors.focus.copy(alpha = .2f), CircleShape))
            }
            MiniWeatherGlyph(hour.condition, active = active, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(
            formatTemperature(hour.temperature, temperatureUnit),
            color = colors.primaryText,
            style = TextStyle(
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                fontFeatureSettings = TabularFigures,
            ),
        )
        if (hour.precipitation > 0) {
            Text("${hour.precipitation}%", color = colors.precipitation, fontSize = 10.sp)
        } else {
            Spacer(Modifier.height(13.dp))
        }
    }
}

@Composable
private fun DailyTimeline(
    daily: List<DailyForecast>,
    showDates: Boolean,
    temperatureUnit: TemperatureUnit,
    onDayClick: (DailyForecast) -> Unit,
) {
    val colors = WeatherFocusThemeTokens.colors
    Column(Modifier.padding(horizontal = 24.dp)) {
        SectionLabel(stringResource(R.string.section_7d), inset = false)
        Spacer(Modifier.height(10.dp))
        daily.forEachIndexed { index, day ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable { onDayClick(day) }
                    .padding(vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.width(64.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (index == 0) {
                            Box(Modifier.size(5.dp).background(colors.focus, CircleShape))
                            Spacer(Modifier.width(5.dp))
                        }
                        Text(
                            day.day,
                            color = colors.primaryText,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (showDates) Text(day.date, color = colors.secondaryText, fontSize = 11.sp)
                }
                Spacer(Modifier.width(10.dp))
                MiniWeatherGlyph(day.condition, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(16.dp))
                DayRangeRail(day, daily, isToday = index == 0, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(14.dp))
                Text(
                    formatTemperature(day.low, temperatureUnit),
                    color = colors.secondaryText,
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontFeatureSettings = TabularFigures,
                    ),
                    modifier = Modifier.width(40.dp),
                    textAlign = TextAlign.End,
                )
                Text(
                    formatTemperature(day.high, temperatureUnit),
                    color = colors.primaryText,
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontFeatureSettings = TabularFigures,
                    ),
                    modifier = Modifier.width(48.dp),
                    textAlign = TextAlign.End,
                )
            }
            if (index != daily.lastIndex) HorizontalDivider(color = colors.track)
        }
    }
}

@Composable
private fun DayRangeRail(
    day: DailyForecast,
    daily: List<DailyForecast>,
    isToday: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = WeatherFocusThemeTokens.colors
    val globalMin = daily.minOf { it.low }
    val globalMax = daily.maxOf { it.high }
    val range = (globalMax - globalMin).coerceAtLeast(1)
    Canvas(modifier.height(20.dp)) {
        val y = center.y
        drawLine(
            colors.track.copy(alpha = .25f),
            Offset(0f, y),
            Offset(size.width, y),
            4.dp.toPx(),
            StrokeCap.Round,
        )
        val start = size.width * (day.low - globalMin) / range
        val end = size.width * (day.high - globalMin) / range
        val fill = if (isToday) colors.focus.copy(alpha = .55f) else colors.primaryText.copy(alpha = .5f)
        drawLine(fill, Offset(start, y), Offset(end, y), 4.dp.toPx(), StrokeCap.Round)
        val endpoint = if (isToday) colors.focus else colors.primaryText
        drawCircle(endpoint, 2.dp.toPx(), Offset(start, y))
        drawCircle(endpoint, 2.dp.toPx(), Offset(end, y))
    }
}

@Composable
private fun TodayNote(summary: String, onClick: () -> Unit) {
    val colors = WeatherFocusThemeTokens.colors
    Column(Modifier.padding(horizontal = 24.dp)) {
        HorizontalDivider(color = colors.track)
        Spacer(Modifier.height(18.dp))
        Column(
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(vertical = 4.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(10.dp).background(colors.focus.copy(alpha = .18f), CircleShape))
                    Box(Modifier.size(6.dp).background(colors.focus, CircleShape))
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    stringResource(R.string.section_today),
                    color = colors.secondaryText,
                    fontSize = 11.sp,
                    letterSpacing = 1.6.sp,
                )
                Spacer(Modifier.weight(1f))
                Text("›", color = colors.secondaryText.copy(alpha = .5f), fontSize = 12.sp)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                summary,
                color = colors.primaryText,
                fontSize = 15.sp,
                lineHeight = 22.sp,
            )
        }
    }
}

@Composable
private fun SectionLabel(text: String, inset: Boolean = true) {
    val colors = WeatherFocusThemeTokens.colors
    Text(
        text,
        color = colors.secondaryText,
        fontSize = 12.sp,
        letterSpacing = 1.4.sp,
        modifier = if (inset) Modifier.padding(horizontal = 24.dp) else Modifier,
    )
}
