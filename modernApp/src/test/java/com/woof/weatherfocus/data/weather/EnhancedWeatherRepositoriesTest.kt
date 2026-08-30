package com.woof.weatherfocus.data.weather

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EnhancedWeatherRepositoriesTest {
    @Test
    fun `aqi raw maps fully`() {
        val raw = AirQualityRaw(
            aqi = "32",
            category = "优",
            primary = "NA",
            adviceZh = "空气很好",
            adviceEn = "Air is good",
            sources = listOf("QWeather", "cnemc"),
        )
        val result = raw.toAirQualityOrNull("zh-hans")
        assertEquals(32, result?.aqi)
        assertEquals("32", result?.aqiDisplay)
        assertEquals("优", result?.category)
        assertNull(result?.primaryPollutant)
        assertEquals("空气很好", result?.healthAdvice)
        assertEquals(listOf("QWeather", "cnemc"), result?.attributions?.map { it.title })
    }

    @Test
    fun `aqi english advice selected by language`() {
        val raw = AirQualityRaw("32", "Excellent", "PM2.5", "好", "Good", emptyList())
        assertEquals("Good", raw.toAirQualityOrNull("en")?.healthAdvice)
        assertEquals("PM2.5", raw.toAirQualityOrNull("en")?.primaryPollutant)
    }

    @Test
    fun `aqi partial failure yields null`() {
        assertNull(AirQualityRaw(null, "优", null, null, null, emptyList()).toAirQualityOrNull("zh-hans"))
        assertNull(AirQualityRaw("32", "", null, null, null, emptyList()).toAirQualityOrNull("zh-hans"))
        assertNull(AirQualityRaw("", "优", null, null, null, emptyList()).toAirQualityOrNull("zh-hans"))
    }

    @Test
    fun `alert raw maps fully with attribution`() {
        val raw = WeatherAlertRaw(
            id = "al1",
            title = "暴雨蓝色预警",
            severity = "Moderate",
            urgency = "Expected",
            endTime = "2026-08-31T12:00+08:00",
            text = "注意防范",
            sources = listOf("QWeather"),
        )
        val result = raw.toWeatherAlertOrNull()
        assertEquals("al1", result?.id)
        assertEquals("暴雨蓝色预警", result?.title)
        assertEquals("Moderate", result?.severity)
        assertEquals("Expected", result?.urgency)
        assertEquals("2026-08-31T12:00+08:00", result?.expireTime)
        assertEquals("注意防范", result?.instruction)
        assertEquals(listOf("QWeather"), result?.attributions?.map { it.title })
    }

    @Test
    fun `alert without title is filtered out`() {
        assertNull(WeatherAlertRaw("al1", "", "Severe", null, null, "text", emptyList()).toWeatherAlertOrNull())
        assertTrue(
            WeatherAlertRaw("al1", "   ", null, null, null, null, emptyList())
                .toWeatherAlertOrNull() == null,
        )
    }

    @Test
    fun `empty sources produce empty attribution`() {
        val result = AirQualityRaw("50", "良", null, null, null, emptyList()).toAirQualityOrNull("zh-hans")
        assertTrue(result?.attributions.orEmpty().isEmpty())
    }
}
