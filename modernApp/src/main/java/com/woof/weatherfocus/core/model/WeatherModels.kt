package com.woof.weatherfocus.core.model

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

