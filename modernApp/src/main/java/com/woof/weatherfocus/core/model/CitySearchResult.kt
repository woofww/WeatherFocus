package com.woof.weatherfocus.core.model

/** A single GeoAPI city lookup result, provider-independent. */
data class CitySearchResult(
    val id: String,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val admin2: String?,
    val admin1: String?,
    val country: String,
) {
    fun toWeatherLocation(): WeatherLocation =
        WeatherLocation(
            id = id,
            nameZh = name,
            nameEn = name,
            longitude = longitude,
            latitude = latitude,
        )

    /** Disambiguating subtitle, e.g. "district · province · country". */
    fun subtitle(): String = buildList {
        admin2?.takeIf { it.isNotBlank() && it != name }?.let(::add)
        admin1?.takeIf { it.isNotBlank() && it != name }?.let(::add)
        country.takeIf { it.isNotBlank() }?.let(::add)
    }.distinct().joinToString(" · ")
}
