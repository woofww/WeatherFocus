package com.woof.weatherfocus.data.weather

import com.woof.weatherfocus.core.model.DailyForecast
import com.woof.weatherfocus.core.model.HourlyForecast
import com.woof.weatherfocus.core.model.WeatherCondition
import com.woof.weatherfocus.core.model.WeatherMetric
import com.woof.weatherfocus.core.model.WeatherSnapshot
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONObject

class QWeatherRepository(
    apiHost: String,
    private val apiKey: String,
    private val locationId: String = SHANGHAI_LOCATION_ID,
    private val locationName: String = "上海",
) : WeatherRepository {
    private val baseUrl = "https://${apiHost.trim().removePrefix("https://").trimEnd('/')}"

    override suspend fun weatherForCurrentLocation(): WeatherSnapshot = coroutineScope {
        val nowRequest = async { getJson("/v7/weather/now?location=$locationId") }
        val hourlyRequest = async { getJson("/v7/weather/24h?location=$locationId") }
        val dailyRequest = async { getJson("/v7/weather/7d?location=$locationId") }

        mapSnapshot(
            nowResponse = nowRequest.await(),
            hourlyResponse = hourlyRequest.await(),
            dailyResponse = dailyRequest.await(),
        )
    }

    private suspend fun getJson(path: String): JSONObject = withContext(Dispatchers.IO) {
        val connection = URI.create("$baseUrl$path").toURL().openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = CONNECT_TIMEOUT_MS
            connection.readTimeout = READ_TIMEOUT_MS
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

    private fun mapSnapshot(
        nowResponse: JSONObject,
        hourlyResponse: JSONObject,
        dailyResponse: JSONObject,
    ): WeatherSnapshot {
        val now = nowResponse.getJSONObject("now")
        val dailyJson = dailyResponse.getJSONArray("daily")
        val today = dailyJson.getJSONObject(0)
        val hourlyJson = hourlyResponse.getJSONArray("hourly")

        val hourly = buildList {
            for (index in 0 until minOf(hourlyJson.length(), 12)) {
                val item = hourlyJson.getJSONObject(index)
                add(
                    HourlyForecast(
                        time = if (index == 0) "现在" else formatHour(item.getString("fxTime")),
                        temperature = item.getString("temp").toInt(),
                        condition = conditionFromIcon(item.getString("icon")),
                        precipitation = item.optString("pop", "0").toIntOrNull() ?: 0,
                    ),
                )
            }
        }

        val daily = buildList {
            for (index in 0 until minOf(dailyJson.length(), 7)) {
                val item = dailyJson.getJSONObject(index)
                add(
                    DailyForecast(
                        day = formatDay(item.getString("fxDate"), index),
                        condition = conditionFromIcon(item.getString("iconDay")),
                        high = item.getString("tempMax").toInt(),
                        low = item.getString("tempMin").toInt(),
                    ),
                )
            }
        }

        val rainHint = hourly.firstOrNull { it.precipitation >= 40 }
        return WeatherSnapshot(
            location = locationName,
            updatedAt = "${formatHour(nowResponse.getString("updateTime"))} 更新",
            temperature = now.getString("temp").toInt(),
            feelsLike = now.getString("feelsLike").toInt(),
            condition = now.getString("text"),
            high = today.getString("tempMax").toInt(),
            low = today.getString("tempMin").toInt(),
            summary = rainHint?.let { "${it.time} 降水概率约 ${it.precipitation}%，外出记得带伞。" }
                ?: "今天 ${today.getString("textDay")}，${today.getString("windDirDay")} ${today.getString("windScaleDay")} 级。",
            metrics = listOf(
                WeatherMetric("体感", "${now.getString("feelsLike")}°"),
                WeatherMetric("湿度", "${now.getString("humidity")}%"),
                WeatherMetric(now.getString("windDir"), "${now.getString("windScale")} 级"),
                WeatherMetric("能见度", "${now.getString("vis")} km"),
            ),
            hourly = hourly,
            daily = daily,
            alert = null,
        )
    }

    private fun formatHour(value: String): String = runCatching {
        OffsetDateTime.parse(value).format(DateTimeFormatter.ofPattern("HH:mm"))
    }.getOrDefault("刚刚")

    private fun formatDay(value: String, index: Int): String {
        if (index == 0) return "今天"
        if (index == 1) return "明天"
        return runCatching {
            java.time.LocalDate.parse(value).dayOfWeek.getDisplayName(
                java.time.format.TextStyle.SHORT,
                Locale.CHINESE,
            )
        }.getOrDefault(value.takeLast(5))
    }

    private fun conditionFromIcon(icon: String): WeatherCondition = when (icon.toIntOrNull()) {
        in 100..103 -> WeatherCondition.Sunny
        104, in 150..153 -> WeatherCondition.PartlyCloudy
        in 300..399 -> WeatherCondition.Rain
        else -> WeatherCondition.Cloudy
    }

    private companion object {
        const val SHANGHAI_LOCATION_ID = "101020100"
        const val CONNECT_TIMEOUT_MS = 8_000
        const val READ_TIMEOUT_MS = 10_000
    }
}
