package com.woof.weatherfocus.core.format

import com.woof.weatherfocus.core.settings.TemperatureUnit
import kotlin.math.roundToInt

/** Converts a Celsius value to the given display unit. */
fun Int.toTemperature(unit: TemperatureUnit): Int = when (unit) {
    TemperatureUnit.Celsius -> this
    TemperatureUnit.Fahrenheit -> (this * 9.0 / 5.0 + 32.0).roundToInt()
}

/** Formats a Celsius temperature for display in the requested unit. */
fun formatTemperature(celsius: Int, unit: TemperatureUnit): String =
    "${celsius.toTemperature(unit)}°"
