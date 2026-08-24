package com.woof.weatherfocus.ui.theme

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.weatherFocusDataStore by preferencesDataStore(name = "weatherfocus_preferences")

enum class WeatherFocusThemeStyle { Focus, Paper, Atmosphere }

class ThemePreferences(private val context: Context) {
    val style: Flow<WeatherFocusThemeStyle> = context.weatherFocusDataStore.data.map { preferences ->
        runCatching {
            WeatherFocusThemeStyle.valueOf(preferences[THEME_KEY].orEmpty())
        }.getOrDefault(WeatherFocusThemeStyle.Focus)
    }
    val showDailyDates: Flow<Boolean> = context.weatherFocusDataStore.data.map { preferences ->
        preferences[SHOW_DAILY_DATES_KEY] ?: true
    }

    suspend fun setStyle(style: WeatherFocusThemeStyle) {
        context.weatherFocusDataStore.edit { it[THEME_KEY] = style.name }
    }

    suspend fun setShowDailyDates(show: Boolean) {
        context.weatherFocusDataStore.edit { it[SHOW_DAILY_DATES_KEY] = show }
    }

    private companion object {
        val THEME_KEY = stringPreferencesKey("theme_style")
        val SHOW_DAILY_DATES_KEY = booleanPreferencesKey("show_daily_dates")
    }
}
