package com.woof.weatherfocus.data.weather

import org.junit.Assert.assertEquals
import org.junit.Test

class QWeatherRepositoryTest {
    @Test
    fun `hourly count is capped at 24`() {
        assertEquals(24, cappedHourlyCount(30))
        assertEquals(24, cappedHourlyCount(48))
    }

    @Test
    fun `hourly count below cap is preserved`() {
        assertEquals(12, cappedHourlyCount(12))
        assertEquals(1, cappedHourlyCount(1))
    }

    @Test
    fun `hourly count clamps at zero`() {
        assertEquals(0, cappedHourlyCount(0))
        assertEquals(0, cappedHourlyCount(-3))
    }
}
