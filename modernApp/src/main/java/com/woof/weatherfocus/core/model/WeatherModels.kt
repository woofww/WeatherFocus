package com.woof.weatherfocus.core.model

import java.util.Locale

data class WeatherLocation(
    val id: String,
    val nameZh: String,
    val nameEn: String,
    val longitude: Double? = null,
    val latitude: Double? = null,
    val altitudeMeters: Double? = null,
    val altitudeSource: AltitudeSource? = null,
    val isDeviceLocation: Boolean = false,
) {
    fun displayName(locale: Locale = Locale.getDefault()): String =
        if (locale.language == Locale.CHINESE.language) nameZh else nameEn
}

object FeaturedLocations {
    val all = listOf(
        WeatherLocation("101020100", "上海", "Shanghai", 121.4737, 31.2304),
        WeatherLocation("101010100", "北京", "Beijing", 116.4074, 39.9042),
        WeatherLocation("101280101", "广州", "Guangzhou", 113.2644, 23.1291),
        WeatherLocation("101280601", "深圳", "Shenzhen", 114.0579, 22.5431),
        WeatherLocation("101210101", "杭州", "Hangzhou", 120.1551, 30.2741),
        WeatherLocation("101190101", "南京", "Nanjing", 118.7969, 32.0603),
        WeatherLocation("101270101", "成都", "Chengdu", 104.0665, 30.5728),
        WeatherLocation("101040100", "重庆", "Chongqing", 106.5516, 29.5630),
        WeatherLocation("101110101", "西安", "Xi’an", 108.9398, 34.3416),
        WeatherLocation("101030100", "天津", "Tianjin", 117.2009, 39.0842),
        WeatherLocation("101310101", "海口", "Haikou", 110.1983, 20.0440),
        WeatherLocation("101310201", "三亚", "Sanya", 109.5119, 18.2528),
        WeatherLocation("101320101", "香港", "Hong Kong", 114.1694, 22.3193),
        WeatherLocation("101330101", "澳门", "Macao", 113.5439, 22.1987),
        WeatherLocation("101340101", "台北", "Taipei", 121.5654, 25.0330),
        WeatherLocation("139.69,35.69", "东京", "Tokyo", 139.6917, 35.6895),
        WeatherLocation("-0.13,51.51", "伦敦", "London", -0.1278, 51.5074),
        WeatherLocation("-74.01,40.71", "纽约", "New York", -74.0060, 40.7128),
        WeatherLocation("103.82,1.35", "新加坡", "Singapore", 103.8198, 1.3521),
        WeatherLocation("151.21,-33.87", "悉尼", "Sydney", 151.2093, -33.8688),
    )

    val default = all.first()
}

data class WeatherSnapshot(
    val location: String,
    val updatedAt: String,
    val temperature: Int,
    val feelsLike: Int,
    val condition: String,
    val conditionType: WeatherCondition,
    val high: Int,
    val low: Int,
    val summary: String,
    val longitude: Double?,
    val latitude: Double?,
    val altitudeMeters: Double?,
    val altitudeSource: AltitudeSource?,
    val sunrise: String?,
    val sunset: String?,
    val metrics: List<WeatherMetric>,
    val hourly: List<HourlyForecast>,
    val daily: List<DailyForecast>,
    val alert: WeatherAlert?,
    val pressureHpa: Double? = null,
    val dewPointCelsius: Double? = null,
    val precipMm: Double? = null,
    val windSpeedKmh: Double? = null,
    val cloudPercent: Int? = null,
)

enum class WeatherMetricType { FeelsLike, Humidity, Wind, Visibility, Air }

data class WeatherMetric(
    val type: WeatherMetricType,
    val label: String,
    val value: String,
)

data class HourlyForecast(
    val time: String,
    val temperature: Int,
    val condition: WeatherCondition,
    val precipitation: Int,
)

data class DailyForecast(
    val day: String,
    val date: String,
    val condition: WeatherCondition,
    val high: Int,
    val low: Int,
)

data class WeatherAlert(
    val title: String,
    val detail: String,
    val id: String? = null,
    val severity: String? = null,
    val urgency: String? = null,
    val expireTime: String? = null,
    val instruction: String? = null,
    val attributions: List<QWeatherAttribution> = emptyList(),
)

enum class WeatherCondition { Sunny, ClearNight, PartlyCloudy, Cloudy, Rain, Thunder, Snow, Fog, Sand }

enum class AltitudeSource { Gps, BarometerEstimate }
