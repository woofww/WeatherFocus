package com.woof.weatherfocus.feature.weather

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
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
import com.woof.weatherfocus.core.model.WeatherCondition
import com.woof.weatherfocus.data.weather.PreviewWeatherRepository
import com.woof.weatherfocus.data.weather.WeatherRepository
import com.woof.weatherfocus.data.location.DeviceLocationProvider
import com.woof.weatherfocus.ui.theme.WeatherFocusThemeStyle
import com.woof.weatherfocus.ui.theme.WeatherFocusThemeTokens
import kotlinx.coroutines.launch
import kotlin.math.sin

@Composable
fun WeatherRoute(
    repository: WeatherRepository = PreviewWeatherRepository(),
    themeStyle: WeatherFocusThemeStyle = WeatherFocusThemeStyle.Focus,
    onThemeSelected: (WeatherFocusThemeStyle) -> Unit = {},
    showDailyDates: Boolean = true,
    onShowDailyDatesChanged: (Boolean) -> Unit = {},
    viewModel: WeatherViewModel = viewModel { WeatherViewModel(repository) },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val locationProvider = remember(context) { DeviceLocationProvider(context) }
    val scope = rememberCoroutineScope()
    fun loadCurrentLocation() {
        scope.launch {
            val location = locationProvider.currentWeatherLocation()
            if (location == null) {
                viewModel.start()
                Toast.makeText(context, R.string.location_unavailable, Toast.LENGTH_LONG).show()
            } else {
                viewModel.selectLocation(location)
            }
        }
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { result ->
        if (result.values.any { it }) loadCurrentLocation()
        else {
            viewModel.start()
            Toast.makeText(context, R.string.location_permission_denied, Toast.LENGTH_LONG).show()
        }
    }
    val requestCurrentLocation = {
        if (locationProvider.hasPermission()) loadCurrentLocation()
        else permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }
    LaunchedEffect(viewModel) {
        if (locationProvider.hasPermission()) loadCurrentLocation()
        else permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }
    WeatherScreen(
        uiState = uiState,
        themeStyle = themeStyle,
        onThemeSelected = onThemeSelected,
        onRefresh = viewModel::refresh,
        onSelectLocation = viewModel::selectLocation,
        onRequestCurrentLocation = requestCurrentLocation,
        showDailyDates = showDailyDates,
        onShowDailyDatesChanged = onShowDailyDatesChanged,
    )
}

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
                is WeatherUiState.Error -> ErrorState(onRefresh)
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
                Text(weather.condition.uppercase(), color = colors.primaryText, letterSpacing = 1.2.sp)
                Spacer(Modifier.height(4.dp))
                Text("${weather.high}°  /  ${weather.low}°", color = colors.secondaryText)
            }
            WeatherGlyph(weather.conditionType, Modifier.size(132.dp))
        }
    }
}

@Composable
private fun WeatherGlyph(condition: WeatherCondition, modifier: Modifier = Modifier) {
    val colors = WeatherFocusThemeTokens.colors
    val moonPath = remember { PathParser().parsePathString(MOON_PATH_DATA).toPath() }
    val phase = remember(condition) { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val play: () -> Unit = {
        scope.launch {
            phase.snapTo(0f)
            phase.animateTo(1f, tween(1100, easing = FastOutSlowInEasing))
        }
    }
    LaunchedEffect(condition) { phase.animateTo(1f, tween(1100, easing = FastOutSlowInEasing)) }
    Canvas(modifier.clickable(onClick = play).semantics { contentDescription = condition.name }) {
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
private fun MiniWeatherGlyph(condition: WeatherCondition, modifier: Modifier = Modifier, active: Boolean = false) {
    val colors = WeatherFocusThemeTokens.colors
    val moonPath = remember { PathParser().parsePathString(MOON_PATH_DATA).toPath() }
    Canvas(modifier.semantics { contentDescription = condition.name }) {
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

private const val MOON_PATH_DATA = "M21,12.79A9,9 0,1 1,11.21 3A7,7 0,0 0,21 12.79Z"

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
