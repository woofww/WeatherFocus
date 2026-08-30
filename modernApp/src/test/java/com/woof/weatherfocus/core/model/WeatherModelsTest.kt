package com.woof.weatherfocus.core.model

import com.woof.weatherfocus.data.weather.PreviewWeatherRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WeatherModelsTest {
    @Test
    fun `extended now fields default to null when absent`() {
        val snapshot = WeatherSnapshot(
            location = "x",
            updatedAt = "u",
            temperature = 20,
            feelsLike = 21,
            condition = "c",
            conditionType = WeatherCondition.Sunny,
            high = 25,
            low = 15,
            summary = "s",
            longitude = null,
            latitude = null,
            altitudeMeters = null,
            altitudeSource = null,
            sunrise = null,
            sunset = null,
            metrics = emptyList(),
            hourly = emptyList(),
            daily = emptyList(),
            alert = null,
        )
        assertNull(snapshot.pressureHpa)
        assertNull(snapshot.dewPointCelsius)
        assertNull(snapshot.precipMm)
        assertNull(snapshot.windSpeedKmh)
        assertNull(snapshot.cloudPercent)
    }

    @Test
    fun `preview snapshot includes extended now fields`() = runBlocking {
        val snapshot = PreviewWeatherRepository().weatherFor(FeaturedLocations.default)
        assertEquals(1012.0, snapshot.pressureHpa)
        assertEquals(21.0, snapshot.dewPointCelsius)
        assertEquals(0.0, snapshot.precipMm)
        assertEquals(12.0, snapshot.windSpeedKmh)
        assertEquals(30, snapshot.cloudPercent)
    }
}
