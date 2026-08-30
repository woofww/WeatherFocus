package com.woof.weatherfocus.data.weather

import com.woof.weatherfocus.core.model.DailyForecast
import com.woof.weatherfocus.core.model.HourlyForecast
import com.woof.weatherfocus.core.model.WeatherCondition
import com.woof.weatherfocus.core.model.WeatherMetric
import com.woof.weatherfocus.core.model.WeatherMetricType
import com.woof.weatherfocus.core.model.WeatherSnapshot
import com.woof.weatherfocus.core.model.WeatherLocation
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

/** Maximum hourly points rendered from the 24h endpoint (WF-003). */
const val QWEATHER_MAX_HOURLY = 24
const val QWEATHER_MAX_DAILY = 7

/** Bounds an available hourly count into [0, QWEATHER_MAX_HOURLY]; extracted for testing. */
fun cappedHourlyCount(available: Int): Int = available.coerceIn(0, QWEATHER_MAX_HOURLY)

/**
 * QWeather-backed repository. The language tag is resolved per request through
 * [languageProvider], so switching the app language takes effect on the next
 * refresh without recreating the repository or losing the ViewModel (WF-002).
 */
class QWeatherRepository(
    apiHost: String,
    private val apiKey: String,
    private val languageProvider: suspend () -> String = ::defaultQWeatherLanguage,
) : WeatherRepository {
    private val baseUrl = "https://${apiHost.trim().removePrefix("https://").trimEnd('/')}"

    override suspend fun weatherFor(location: WeatherLocation): WeatherSnapshot = coroutineScope {
        val language = languageProvider()
        val isChinese = language.startsWith("zh", ignoreCase = true)
        val nowRequest = async { getJson("/v7/weather/now?location=${location.id}&lang=$language") }
        val hourlyRequest = async { getJson("/v7/weather/24h?location=${location.id}&lang=$language") }
        val dailyRequest = async { getJson("/v7/weather/7d?location=${location.id}&lang=$language") }

        mapSnapshot(
            nowResponse = nowRequest.await(),
            hourlyResponse = hourlyRequest.await(),
            dailyResponse = dailyRequest.await(),
            location = location,
            isChinese = isChinese,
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
        location: WeatherLocation,
        isChinese: Boolean,
    ): WeatherSnapshot {
        val now = nowResponse.getJSONObject("now")
        val dailyJson = dailyResponse.getJSONArray("daily")
        val today = dailyJson.getJSONObject(0)
        val hourlyJson = hourlyResponse.getJSONArray("hourly")

        val hourly = buildList {
            for (index in 0 until cappedHourlyCount(hourlyJson.length())) {
                val item = hourlyJson.getJSONObject(index)
                add(
                    HourlyForecast(
                        time = if (index == 0) localized("现在", "Now", isChinese) else formatHour(item.getString("fxTime"), isChinese),
                        temperature = item.getString("temp").toInt(),
                        condition = conditionFromIcon(item.getString("icon")),
                        precipitation = item.optString("pop", "0").toIntOrNull() ?: 0,
                    ),
                )
            }
        }

        val daily = buildList {
            for (index in 0 until minOf(dailyJson.length(), QWEATHER_MAX_DAILY)) {
                val item = dailyJson.getJSONObject(index)
                add(
                    DailyForecast(
                        day = formatDay(item.getString("fxDate"), index, isChinese),
                        date = formatDate(item.getString("fxDate"), isChinese),
                        condition = conditionFromIcon(item.getString("iconDay")),
                        high = item.getString("tempMax").toInt(),
                        low = item.getString("tempMin").toInt(),
                    ),
                )
            }
        }

        val rainHint = hourly.firstOrNull { it.precipitation >= 40 }
        return WeatherSnapshot(
            location = location.displayName(),
            updatedAt = localized(
                "${formatHour(nowResponse.getString("updateTime"), isChinese)} 更新",
                "Updated ${formatHour(nowResponse.getString("updateTime"), isChinese)}",
                isChinese,
            ),
            temperature = now.getString("temp").toInt(),
            feelsLike = now.getString("feelsLike").toInt(),
            condition = now.getString("text"),
            conditionType = conditionFromIcon(now.getString("icon")),
            high = today.getString("tempMax").toInt(),
            low = today.getString("tempMin").toInt(),
            longitude = location.longitude,
            latitude = location.latitude,
            altitudeMeters = location.altitudeMeters,
            altitudeSource = location.altitudeSource,
            sunrise = today.optString("sunrise").takeIf { it.isNotBlank() },
            sunset = today.optString("sunset").takeIf { it.isNotBlank() },
            summary = rainHint?.let {
                localized(
                    "${it.time} 降水概率约 ${it.precipitation}%，外出记得带伞。",
                    "Around ${it.time}, rain probability reaches ${it.precipitation}%.",
                    isChinese,
                )
            } ?: localized(
                "今天 ${today.getString("textDay")}，${today.getString("windDirDay")} ${today.getString("windScaleDay")} 级。",
                "${today.getString("textDay")} today, ${today.getString("windDirDay")} at force ${today.getString("windScaleDay")}.",
                isChinese,
            ),
            metrics = listOf(
                WeatherMetric(WeatherMetricType.FeelsLike, localized("体感", "Feels like", isChinese), "${now.getString("feelsLike")}°"),
                WeatherMetric(WeatherMetricType.Humidity, localized("湿度", "Humidity", isChinese), "${now.getString("humidity")}%"),
                WeatherMetric(WeatherMetricType.Wind, now.getString("windDir"), localized("${now.getString("windScale")} 级", "Force ${now.getString("windScale")}", isChinese)),
                WeatherMetric(WeatherMetricType.Visibility, localized("能见度", "Visibility", isChinese), "${now.getString("vis")} km"),
            ),
            hourly = hourly,
            daily = daily,
            alert = null,
            pressureHpa = now.optString("pressure").toDoubleOrNull(),
            dewPointCelsius = now.optString("dew").toDoubleOrNull(),
            precipMm = now.optString("precip").toDoubleOrNull(),
            windSpeedKmh = now.optString("windSpeed").toDoubleOrNull(),
            cloudPercent = now.optString("cloud").toIntOrNull(),
        )
    }

    private fun formatHour(value: String, isChinese: Boolean): String = runCatching {
        OffsetDateTime.parse(value).format(DateTimeFormatter.ofPattern("HH:mm"))
    }.getOrDefault(localized("刚刚", "Now", isChinese))

    private fun formatDay(value: String, index: Int, isChinese: Boolean): String {
        if (index == 0) return localized("今天", "Today", isChinese)
        if (index == 1) return localized("明天", "Tomorrow", isChinese)
        return runCatching {
            java.time.LocalDate.parse(value).dayOfWeek.getDisplayName(
                java.time.format.TextStyle.SHORT,
                if (isChinese) Locale.CHINESE else Locale.ENGLISH,
            )
        }.getOrDefault(value.takeLast(5))
    }

    private fun formatDate(value: String, isChinese: Boolean): String = runCatching {
        java.time.LocalDate.parse(value).format(DateTimeFormatter.ofPattern(if (isChinese) "M月d日" else "MMM d"))
    }.getOrDefault(value.takeLast(5))

    private fun localized(chinese: String, english: String, isChinese: Boolean) =
        if (isChinese) chinese else english

    private fun conditionFromIcon(icon: String): WeatherCondition = when (icon.toIntOrNull()) {
        100 -> WeatherCondition.Sunny
        150 -> WeatherCondition.ClearNight
        in 101..103, in 151..153 -> WeatherCondition.PartlyCloudy
        104 -> WeatherCondition.Cloudy
        in 302..304 -> WeatherCondition.Thunder
        in 300..399 -> WeatherCondition.Rain
        in 400..499 -> WeatherCondition.Snow
        in 503..508 -> WeatherCondition.Sand
        in 500..515 -> WeatherCondition.Fog
        else -> WeatherCondition.Cloudy
    }

    private companion object {
        const val CONNECT_TIMEOUT_MS = 8_000
        const val READ_TIMEOUT_MS = 10_000

        fun defaultQWeatherLanguage(): String =
            if (Locale.getDefault().language == Locale.CHINESE.language) "zh-hans" else "en"
    }
}
