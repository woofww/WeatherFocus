package com.woof.weatherfocus.core.model

import java.util.Locale

data class WeatherLocation(
    val id: String,
    val nameZh: String,
    val nameEn: String,
) {
    fun displayName(locale: Locale = Locale.getDefault()): String =
        if (locale.language == Locale.CHINESE.language) nameZh else nameEn
}

object FeaturedLocations {
    val all = listOf(
        WeatherLocation("101020100", "上海", "Shanghai"),
        WeatherLocation("101010100", "北京", "Beijing"),
        WeatherLocation("101280101", "广州", "Guangzhou"),
        WeatherLocation("101280601", "深圳", "Shenzhen"),
        WeatherLocation("101210101", "杭州", "Hangzhou"),
        WeatherLocation("101190101", "南京", "Nanjing"),
        WeatherLocation("101270101", "成都", "Chengdu"),
        WeatherLocation("101040100", "重庆", "Chongqing"),
        WeatherLocation("101110101", "西安", "Xi’an"),
        WeatherLocation("101030100", "天津", "Tianjin"),
        WeatherLocation("101310101", "海口", "Haikou"),
        WeatherLocation("101310201", "三亚", "Sanya"),
        WeatherLocation("101320101", "香港", "Hong Kong"),
        WeatherLocation("101330101", "澳门", "Macao"),
        WeatherLocation("101340101", "台北", "Taipei"),
        WeatherLocation("139.6917,35.6895", "东京", "Tokyo"),
        WeatherLocation("-0.1278,51.5074", "伦敦", "London"),
        WeatherLocation("-74.0060,40.7128", "纽约", "New York"),
        WeatherLocation("103.8198,1.3521", "新加坡", "Singapore"),
        WeatherLocation("151.2093,-33.8688", "悉尼", "Sydney"),
    )

    val default = all.first()
}

data class WeatherSnapshot(
    val location: String,
    val updatedAt: String,
    val temperature: Int,
    val feelsLike: Int,
    val condition: String,
    val high: Int,
    val low: Int,
    val summary: String,
    val metrics: List<WeatherMetric>,
    val hourly: List<HourlyForecast>,
    val daily: List<DailyForecast>,
    val alert: WeatherAlert?,
)

data class WeatherMetric(val label: String, val value: String)

data class HourlyForecast(
    val time: String,
    val temperature: Int,
    val condition: WeatherCondition,
    val precipitation: Int,
)

data class DailyForecast(
    val day: String,
    val condition: WeatherCondition,
    val high: Int,
    val low: Int,
)

data class WeatherAlert(val title: String, val detail: String)

enum class WeatherCondition { Sunny, PartlyCloudy, Cloudy, Rain }
