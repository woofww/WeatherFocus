package com.woof.weatherfocus.data.weather

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

internal const val QWEATHER_CONNECT_TIMEOUT_MS = 8_000
internal const val QWEATHER_READ_TIMEOUT_MS = 10_000

/** Resolves the default QWeather language tag from the current locale. */
fun defaultQWeatherLanguage(): String =
    if (Locale.getDefault().language == Locale.CHINESE.language) "zh-hans" else "en"

/**
 * Shared QWeather GET helper for optional/enhanced endpoints (GeoAPI, air quality,
 * weather alerts). Non-2xx and non-"200" API codes are surfaced as IOException so
 * callers can treat enhanced data as optional without failing the core weather.
 */
internal suspend fun qweatherGetJson(
    baseUrl: String,
    apiKey: String,
    path: String,
): JSONObject = withContext(Dispatchers.IO) {
    val connection = URI.create("$baseUrl$path").toURL().openConnection() as HttpURLConnection
    try {
        connection.requestMethod = "GET"
        connection.connectTimeout = QWEATHER_CONNECT_TIMEOUT_MS
        connection.readTimeout = QWEATHER_READ_TIMEOUT_MS
        connection.setRequestProperty("X-QW-Api-Key", apiKey)
        connection.connect()

        val status = connection.responseCode
        val stream = if (status in 200..299) connection.inputStream else connection.errorStream
        val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
        if (status !in 200..299) throw IOException("QWeather HTTP $status")

        JSONObject(body).also { response ->
            if (response.optString("code") != "200") {
                throw IOException("QWeather API ${response.optString("code", "unknown")}")
            }
        }
    } finally {
        connection.disconnect()
    }
}
