package com.woof.weatherfocus.core.model

/** Real-time air quality, provider-independent. All values optional except category. */
data class AirQuality(
    val aqi: Int?,
    val aqiDisplay: String,
    val category: String,
    val primaryPollutant: String?,
    val healthAdvice: String?,
    val attributions: List<QWeatherAttribution> = emptyList(),
)
