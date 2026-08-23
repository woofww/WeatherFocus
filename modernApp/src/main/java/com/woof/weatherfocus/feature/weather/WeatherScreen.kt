package com.woof.weatherfocus.feature.weather

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.woof.weatherfocus.core.model.DailyForecast
import com.woof.weatherfocus.core.model.HourlyForecast
import com.woof.weatherfocus.core.model.WeatherAlert
import com.woof.weatherfocus.core.model.WeatherCondition
import com.woof.weatherfocus.core.model.WeatherMetric
import com.woof.weatherfocus.core.model.WeatherSnapshot
import com.woof.weatherfocus.data.weather.PreviewWeatherRepository
import com.woof.weatherfocus.data.weather.WeatherRepository
import com.woof.weatherfocus.ui.theme.CloudWhite
import com.woof.weatherfocus.ui.theme.HorizonBlue
import com.woof.weatherfocus.ui.theme.NightInk
import com.woof.weatherfocus.ui.theme.RainBlue
import com.woof.weatherfocus.ui.theme.SkyBlue
import com.woof.weatherfocus.ui.theme.SunGold

private val Glass = Color.White.copy(alpha = 0.11f)
private val GlassStrong = Color.White.copy(alpha = 0.17f)
private val MutedWhite = Color.White.copy(alpha = 0.72f)

@Composable
fun WeatherRoute(
    repository: WeatherRepository = PreviewWeatherRepository(),
    viewModel: WeatherViewModel = viewModel { WeatherViewModel(repository) },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    WeatherScreen(uiState = uiState, onRefresh = viewModel::refresh)
}

@Composable
fun WeatherScreen(
    uiState: WeatherUiState,
    onRefresh: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to SkyBlue,
                    0.42f to HorizonBlue,
                    1f to NightInk,
                ),
            ),
    ) {
        AtmosphericGlow()
        AnimatedContent(targetState = uiState, label = "weather-state") { state ->
            when (state) {
                WeatherUiState.Loading -> LoadingState()
                is WeatherUiState.Error -> ErrorState(state.message, onRefresh)
                is WeatherUiState.Content -> WeatherContent(state.weather, state.isRefreshing, onRefresh)
            }
        }
    }
}

@Composable
private fun AtmosphericGlow() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(SunGold.copy(alpha = 0.34f), Color.Transparent),
                center = Offset(size.width * 0.86f, size.height * 0.12f),
                radius = size.width * 0.65f,
            ),
            radius = size.width * 0.65f,
            center = Offset(size.width * 0.86f, size.height * 0.12f),
        )
    }
}

@Composable
private fun LoadingState() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            WeatherGlyph(WeatherCondition.PartlyCloudy, Modifier.size(72.dp))
            Spacer(Modifier.height(24.dp))
            CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp)
            Spacer(Modifier.height(16.dp))
            Text("正在读懂今天的天气", color = MutedWhite)
        }
    }
}

@Composable
private fun ErrorState(message: String, onRetry: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("天气暂时走神了", style = MaterialTheme.typography.headlineMedium, color = Color.White)
            Spacer(Modifier.height(10.dp))
            Text(message, color = MutedWhite, textAlign = TextAlign.Center)
            Spacer(Modifier.height(24.dp))
            Button(onClick = onRetry, colors = ButtonDefaults.buttonColors(containerColor = Color.White)) {
                Text("重新加载", color = NightInk)
            }
        }
    }
}

@Composable
private fun WeatherContent(
    weather: WeatherSnapshot,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { Header(weather, isRefreshing, onRefresh) }
        weather.alert?.let { alert -> item { AlertCard(alert) } }
        item { MetricsRow(weather.metrics) }
        item { SectionTitle("接下来 24 小时", "降水与温度") }
        item { HourlyStrip(weather.hourly) }
        item { SectionTitle("未来 5 天", "高低温趋势") }
        item { DailyCard(weather.daily) }
        item { InsightCard(weather.summary) }
    }
}

@Composable
private fun Header(weather: WeatherSnapshot, isRefreshing: Boolean, onRefresh: () -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(weather.location, style = MaterialTheme.typography.titleMedium, color = Color.White)
                Text(weather.updatedAt, style = MaterialTheme.typography.labelMedium, color = MutedWhite)
            }
            Surface(
                onClick = onRefresh,
                shape = CircleShape,
                color = GlassStrong,
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(if (isRefreshing) "…" else "↻", color = Color.White, fontSize = 22.sp)
                }
            }
        }
        Spacer(Modifier.height(38.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("${weather.temperature}°", style = MaterialTheme.typography.displayLarge, color = Color.White)
                Text(
                    "${weather.condition}  ·  ${weather.high}° / ${weather.low}°",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White,
                )
                Text("体感 ${weather.feelsLike}°", color = MutedWhite)
            }
            WeatherGlyph(WeatherCondition.PartlyCloudy, Modifier.size(108.dp))
        }
    }
}

@Composable
private fun AlertCard(alert: WeatherAlert) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFC85A).copy(alpha = 0.20f)),
        shape = RoundedCornerShape(24.dp),
    ) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.Top) {
            Text("☂", fontSize = 24.sp)
            Spacer(Modifier.width(14.dp))
            Column {
                Text(alert.title, color = Color.White, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text(alert.detail, color = MutedWhite, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable
private fun MetricsRow(metrics: List<WeatherMetric>) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(metrics) { metric ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Glass),
                shape = RoundedCornerShape(20.dp),
            ) {
                Column(Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
                    Text(metric.label, color = MutedWhite, style = MaterialTheme.typography.labelMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(metric.value, color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String, detail: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = Color.White, modifier = Modifier.weight(1f))
        Text(detail, style = MaterialTheme.typography.labelMedium, color = MutedWhite)
    }
}

@Composable
private fun HourlyStrip(hourly: List<HourlyForecast>) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(hourly) { hour -> HourCard(hour) }
    }
}

@Composable
private fun HourCard(hour: HourlyForecast) {
    Card(colors = CardDefaults.cardColors(containerColor = Glass), shape = RoundedCornerShape(24.dp)) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(hour.time, color = MutedWhite, style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(12.dp))
            WeatherGlyph(hour.condition, Modifier.size(38.dp))
            Spacer(Modifier.height(10.dp))
            Text("${hour.temperature}°", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
            Text(
                if (hour.precipitation > 0) "${hour.precipitation}%" else "—",
                color = if (hour.precipitation >= 40) RainBlue else MutedWhite,
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}

@Composable
private fun DailyCard(daily: List<DailyForecast>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        colors = CardDefaults.cardColors(containerColor = Glass),
        shape = RoundedCornerShape(26.dp),
    ) {
        Column(Modifier.padding(horizontal = 18.dp)) {
            daily.forEachIndexed { index, day ->
                DailyRow(day)
                if (index != daily.lastIndex) HorizontalDivider(color = Color.White.copy(alpha = 0.09f))
            }
        }
    }
}

@Composable
private fun DailyRow(day: DailyForecast) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(day.day, color = Color.White, modifier = Modifier.width(58.dp))
        WeatherGlyph(day.condition, Modifier.size(32.dp))
        Spacer(Modifier.weight(1f))
        Text("${day.low}°", color = MutedWhite, modifier = Modifier.width(38.dp), textAlign = TextAlign.End)
        Spacer(Modifier.width(22.dp))
        Text("${day.high}°", color = Color.White, modifier = Modifier.width(38.dp), textAlign = TextAlign.End)
    }
}

@Composable
private fun InsightCard(summary: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        colors = CardDefaults.cardColors(containerColor = GlassStrong),
        shape = RoundedCornerShape(26.dp),
    ) {
        Column(Modifier.padding(20.dp)) {
            Text("今日提示", color = MutedWhite, style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(8.dp))
            Text(summary, color = CloudWhite, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun WeatherGlyph(condition: WeatherCondition, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val unit = size.minDimension
        if (condition == WeatherCondition.Sunny || condition == WeatherCondition.PartlyCloudy) {
            val sunCenter = Offset(unit * 0.62f, unit * 0.38f)
            drawCircle(SunGold, unit * 0.19f, sunCenter)
            repeat(8) { index ->
                val angle = Math.toRadians(index * 45.0)
                val start = Offset(
                    sunCenter.x + kotlin.math.cos(angle).toFloat() * unit * 0.27f,
                    sunCenter.y + kotlin.math.sin(angle).toFloat() * unit * 0.27f,
                )
                val end = Offset(
                    sunCenter.x + kotlin.math.cos(angle).toFloat() * unit * 0.34f,
                    sunCenter.y + kotlin.math.sin(angle).toFloat() * unit * 0.34f,
                )
                drawLine(SunGold, start, end, unit * 0.035f, StrokeCap.Round)
            }
        }
        if (condition != WeatherCondition.Sunny) {
            val cloud = Color.White.copy(alpha = 0.92f)
            drawCircle(cloud, unit * 0.20f, Offset(unit * 0.36f, unit * 0.56f))
            drawCircle(cloud, unit * 0.25f, Offset(unit * 0.55f, unit * 0.49f))
            drawCircle(cloud, unit * 0.18f, Offset(unit * 0.73f, unit * 0.58f))
            drawRoundRect(
                color = cloud,
                topLeft = Offset(unit * 0.20f, unit * 0.54f),
                size = Size(unit * 0.68f, unit * 0.25f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(unit * 0.12f),
            )
        }
        if (condition == WeatherCondition.Rain) {
            repeat(3) { index ->
                val x = unit * (0.34f + index * 0.18f)
                drawLine(
                    RainBlue,
                    Offset(x, unit * 0.83f),
                    Offset(x - unit * 0.05f, unit * 0.96f),
                    unit * 0.035f,
                    StrokeCap.Round,
                )
            }
        }
        if (condition == WeatherCondition.Cloudy) {
            drawCircle(Color.White.copy(alpha = 0.18f), unit * 0.44f, Offset(unit * 0.52f, unit * 0.55f), style = Stroke(unit * 0.02f))
        }
    }
}
