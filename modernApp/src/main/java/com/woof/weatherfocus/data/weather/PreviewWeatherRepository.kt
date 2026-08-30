package com.woof.weatherfocus.data.weather

import com.woof.weatherfocus.core.model.DailyForecast
import com.woof.weatherfocus.core.model.HourlyForecast
import com.woof.weatherfocus.core.model.WeatherAlert
import com.woof.weatherfocus.core.model.WeatherCondition
import com.woof.weatherfocus.core.model.WeatherMetric
import com.woof.weatherfocus.core.model.WeatherMetricType
import com.woof.weatherfocus.core.model.WeatherSnapshot
import com.woof.weatherfocus.core.model.WeatherLocation
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.delay

interface WeatherRepository {
    suspend fun weatherFor(location: WeatherLocation): WeatherSnapshot
}

class PreviewWeatherRepository : WeatherRepository {
    override suspend fun weatherFor(location: WeatherLocation): WeatherSnapshot {
        delay(450)
        return WeatherSnapshot(
            location = location.displayName(),
            updatedAt = "刚刚更新",
            temperature = 27,
            feelsLike = 29,
            condition = "晴间多云",
            conditionType = WeatherCondition.PartlyCloudy,
            high = 31,
            low = 24,
            summary = "午后体感偏热，傍晚云量增加。18:00 前后可能有短时阵雨。",
            longitude = location.longitude,
            latitude = location.latitude,
            altitudeMeters = location.altitudeMeters,
            altitudeSource = location.altitudeSource,
            sunrise = "05:26",
            sunset = "18:24",
            metrics = listOf(
                WeatherMetric(WeatherMetricType.FeelsLike, "体感", "29°"),
                WeatherMetric(WeatherMetricType.Humidity, "湿度", "68%"),
                WeatherMetric(WeatherMetricType.Wind, "东南风", "3 级"),
                WeatherMetric(WeatherMetricType.Air, "空气", "优 32"),
            ),
            hourly = buildList {
                val start = LocalTime.now().withMinute(0).withSecond(0).withNano(0)
                repeat(24) { index ->
                    val time = start.plusHours(index.toLong())
                    val hour = time.hour
                    val temp = (28 + 4 * sin((hour - 9) / 24.0 * 2 * PI)).roundToInt().coerceIn(20, 34)
                    val condition = when {
                        hour in 6..10 -> WeatherCondition.Sunny
                        hour in 11..16 -> WeatherCondition.PartlyCloudy
                        hour in 17..20 -> WeatherCondition.Rain
                        hour in 21..23 -> WeatherCondition.PartlyCloudy
                        else -> WeatherCondition.ClearNight
                    }
                    val pop = when (condition) {
                        WeatherCondition.Rain -> 40 + ((index * 7) % 35)
                        WeatherCondition.PartlyCloudy -> (index * 5) % 30
                        else -> 0
                    }
                    add(
                        HourlyForecast(
                            time = time.format(DateTimeFormatter.ofPattern("HH:mm")),
                            temperature = temp,
                            condition = condition,
                            precipitation = pop,
                        ),
                    )
                }
            },
            daily = listOf(
                DailyForecast("今天", "8月24日", WeatherCondition.PartlyCloudy, 31, 24),
                DailyForecast("周日", "8月25日", WeatherCondition.Rain, 29, 23),
                DailyForecast("周一", "8月26日", WeatherCondition.Rain, 28, 22),
                DailyForecast("周二", "8月27日", WeatherCondition.PartlyCloudy, 30, 23),
                DailyForecast("周三", "8月28日", WeatherCondition.Sunny, 32, 24),
            ),
            alert = WeatherAlert(
                title = "傍晚留意短时阵雨",
                detail = "预计 18:00 左右降水概率升至 45%，出门建议带伞。",
            ),
            pressureHpa = 1012.0,
            dewPointCelsius = 21.0,
            precipMm = 0.0,
            windSpeedKmh = 12.0,
            cloudPercent = 30,
        )
    }
}
