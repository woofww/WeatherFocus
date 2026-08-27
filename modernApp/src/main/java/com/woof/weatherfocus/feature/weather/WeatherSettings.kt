package com.woof.weatherfocus.feature.weather

import com.woof.weatherfocus.core.launcher.LauncherIcon
import com.woof.weatherfocus.core.settings.LanguageSetting
import com.woof.weatherfocus.core.settings.TemperatureUnit
import com.woof.weatherfocus.ui.theme.WeatherFocusThemeStyle

/** Immutable snapshot of user preferences consumed by the weather UI. */
data class WeatherSettings(
    val theme: WeatherFocusThemeStyle = WeatherFocusThemeStyle.Focus,
    val temperatureUnit: TemperatureUnit = TemperatureUnit.Celsius,
    val language: LanguageSetting = LanguageSetting.FollowSystem,
    val launcherIcon: LauncherIcon = LauncherIcon.Focus,
    val showDailyDates: Boolean = true,
)
