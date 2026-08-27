package com.woof.weatherfocus.core.format

import com.woof.weatherfocus.core.settings.TemperatureUnit
import org.junit.Assert.assertEquals
import org.junit.Test

class TemperatureFormatTest {
    @Test
    fun `celsius stays unchanged`() {
        assertEquals(27, 27.toTemperature(TemperatureUnit.Celsius))
        assertEquals(-10, (-10).toTemperature(TemperatureUnit.Celsius))
    }

    @Test
    fun `celsius converts to fahrenheit`() {
        assertEquals(32, 0.toTemperature(TemperatureUnit.Fahrenheit))
        assertEquals(81, 27.toTemperature(TemperatureUnit.Fahrenheit))
        assertEquals(68, 20.toTemperature(TemperatureUnit.Fahrenheit))
        assertEquals(50, 10.toTemperature(TemperatureUnit.Fahrenheit))
    }

    @Test
    fun `negative celsius converts to fahrenheit`() {
        assertEquals(-40, (-40).toTemperature(TemperatureUnit.Fahrenheit))
    }

    @Test
    fun `formatted temperature includes degree symbol`() {
        assertEquals("27°", formatTemperature(27, TemperatureUnit.Celsius))
        assertEquals("81°", formatTemperature(27, TemperatureUnit.Fahrenheit))
    }
}
