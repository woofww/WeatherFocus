package com.woof.weatherfocus.data.weather

import com.woof.weatherfocus.core.model.AirQuality
import com.woof.weatherfocus.core.model.QWeatherAttribution
import com.woof.weatherfocus.core.model.WeatherAlert
import com.woof.weatherfocus.core.model.WeatherLocation
import org.json.JSONArray
import org.json.JSONObject

/** Optional real-time air quality. Returning null means "unavailable", never fatal. */
interface AirQualityRepository {
    suspend fun current(location: WeatherLocation): AirQuality?
}

/** Optional official weather alerts. Empty list means no active alert. */
interface WeatherAlertRepository {
    suspend fun current(location: WeatherLocation): List<WeatherAlert>
}

internal fun JSONArray?.toStringList(): List<String> {
    if (this == null) return emptyList()
    return buildList {
        for (index in 0 until length()) {
            optString(index).takeIf { it.isNotBlank() }?.let(::add)
        }
    }
}

internal data class AirQualityRaw(
    val aqi: String?,
    val category: String?,
    val primary: String?,
    val adviceZh: String?,
    val adviceEn: String?,
    val sources: List<String>,
)

internal fun AirQualityRaw.toAirQualityOrNull(language: String): AirQuality? {
    val category = category?.takeIf { it.isNotBlank() } ?: return null
    val aqiText = aqi?.takeIf { it.isNotBlank() } ?: return null
    return AirQuality(
        aqi = aqiText.toIntOrNull(),
        aqiDisplay = aqiText,
        category = category,
        primaryPollutant = primary?.takeIf { it.isNotBlank() && it != "NA" },
        healthAdvice = if (language.startsWith("zh")) adviceZh else adviceEn,
        attributions = sources.map { QWeatherAttribution(title = it) },
    )
}

internal data class WeatherAlertRaw(
    val id: String?,
    val title: String?,
    val severity: String?,
    val urgency: String?,
    val endTime: String?,
    val text: String?,
    val sources: List<String>,
)

internal fun WeatherAlertRaw.toWeatherAlertOrNull(): WeatherAlert? {
    val title = title?.takeIf { it.isNotBlank() } ?: return null
    return WeatherAlert(
        title = title,
        detail = text.orEmpty(),
        id = id?.takeIf { it.isNotBlank() },
        severity = severity?.takeIf { it.isNotBlank() },
        urgency = urgency?.takeIf { it.isNotBlank() },
        expireTime = endTime?.takeIf { it.isNotBlank() },
        instruction = text?.takeIf { it.isNotBlank() },
        attributions = sources.map { QWeatherAttribution(title = it) },
    )
}

class QWeatherAirQualityRepository(
    apiHost: String,
    private val apiKey: String,
    private val languageProvider: suspend () -> String = ::defaultQWeatherLanguage,
) : AirQualityRepository {
    private val baseUrl = "https://${apiHost.trim().removePrefix("https://").trimEnd('/')}"

    override suspend fun current(location: WeatherLocation): AirQuality? {
        val latitude = location.latitude ?: return null
        val longitude = location.longitude ?: return null
        val language = languageProvider()
        val path = "/airquality/v1/current/$latitude/$longitude?lang=$language"
        return runCatching { qweatherGetJson(baseUrl, apiKey, path) }
            .mapCatching { json -> parse(json, language) }
            .getOrNull()
    }

    private fun parse(json: JSONObject, language: String): AirQuality? {
        if (json.optString("code") != "200") return null
        val now = json.optJSONObject("now") ?: return null
        val advice = now.optJSONObject("advice")
        val sources = json.optJSONObject("refer")?.optJSONArray("sources")?.toStringList().orEmpty()
        return AirQualityRaw(
            aqi = now.optString("aqi"),
            category = now.optString("category"),
            primary = now.optString("primary"),
            adviceZh = advice?.optString("zh"),
            adviceEn = advice?.optString("en"),
            sources = sources,
        ).toAirQualityOrNull(language)
    }
}

class QWeatherWeatherAlertRepository(
    apiHost: String,
    private val apiKey: String,
    private val languageProvider: suspend () -> String = ::defaultQWeatherLanguage,
) : WeatherAlertRepository {
    private val baseUrl = "https://${apiHost.trim().removePrefix("https://").trimEnd('/')}"

    override suspend fun current(location: WeatherLocation): List<WeatherAlert> {
        val latitude = location.latitude ?: return emptyList()
        val longitude = location.longitude ?: return emptyList()
        val language = languageProvider()
        val path = "/weatheralert/v1/current/$latitude/$longitude?lang=$language"
        return runCatching { qweatherGetJson(baseUrl, apiKey, path) }
            .mapCatching { json -> parse(json) }
            .getOrDefault(emptyList())
    }

    private fun parse(json: JSONObject): List<WeatherAlert> {
        if (json.optString("code") != "200") return emptyList()
        val alerts = json.optJSONArray("alerts") ?: return emptyList()
        val sources = json.optJSONObject("refer")?.optJSONArray("sources")?.toStringList().orEmpty()
        return buildList {
            for (index in 0 until alerts.length()) {
                val item = alerts.optJSONObject(index) ?: continue
                WeatherAlertRaw(
                    id = item.optString("id"),
                    title = item.optString("title"),
                    severity = item.optString("severity"),
                    urgency = item.optString("urgency"),
                    endTime = item.optString("endTime"),
                    text = item.optString("text"),
                    sources = sources,
                ).toWeatherAlertOrNull()?.let(::add)
            }
        }
    }
}
