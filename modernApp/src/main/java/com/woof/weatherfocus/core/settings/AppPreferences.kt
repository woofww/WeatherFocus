package com.woof.weatherfocus.core.settings

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.woof.weatherfocus.core.launcher.LauncherIcon
import com.woof.weatherfocus.ui.theme.WeatherFocusThemeStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.weatherFocusDataStore by preferencesDataStore(name = "weatherfocus_preferences")

class AppPreferences(private val context: Context) : CityPreferences {
    val style: Flow<WeatherFocusThemeStyle> = context.weatherFocusDataStore.data.map { preferences ->
        runCatching {
            WeatherFocusThemeStyle.valueOf(preferences[THEME_KEY].orEmpty())
        }.getOrDefault(WeatherFocusThemeStyle.Focus)
    }

    val showDailyDates: Flow<Boolean> = context.weatherFocusDataStore.data.map { preferences ->
        preferences[SHOW_DAILY_DATES_KEY] ?: true
    }

    val temperatureUnit: Flow<TemperatureUnit> = context.weatherFocusDataStore.data.map { preferences ->
        runCatching {
            TemperatureUnit.valueOf(preferences[TEMPERATURE_UNIT_KEY].orEmpty())
        }.getOrDefault(TemperatureUnit.Celsius)
    }

    val language: Flow<LanguageSetting> = context.weatherFocusDataStore.data.map { preferences ->
        runCatching {
            LanguageSetting.valueOf(preferences[LANGUAGE_KEY].orEmpty())
        }.getOrDefault(LanguageSetting.FollowSystem)
    }

    val launcherIcon: Flow<LauncherIcon> = context.weatherFocusDataStore.data.map { preferences ->
        runCatching {
            LauncherIcon.valueOf(preferences[LAUNCHER_ICON_KEY].orEmpty())
        }.getOrDefault(LauncherIcon.Focus)
    }

    override val favoriteCityIds: Flow<Set<String>> = context.weatherFocusDataStore.data.map { preferences ->
        preferences[FAVORITE_CITY_IDS_KEY] ?: emptySet()
    }

    override val recentCityIds: Flow<List<String>> = context.weatherFocusDataStore.data.map { preferences ->
        RecentCityCodec.decode(preferences[RECENT_CITY_IDS_KEY])
    }

    override val currentCityId: Flow<String?> = context.weatherFocusDataStore.data.map { preferences ->
        preferences[CURRENT_CITY_ID_KEY]
    }

    suspend fun setStyle(style: WeatherFocusThemeStyle) {
        context.weatherFocusDataStore.edit { it[THEME_KEY] = style.name }
    }

    suspend fun setShowDailyDates(show: Boolean) {
        context.weatherFocusDataStore.edit { it[SHOW_DAILY_DATES_KEY] = show }
    }

    suspend fun setTemperatureUnit(unit: TemperatureUnit) {
        context.weatherFocusDataStore.edit { it[TEMPERATURE_UNIT_KEY] = unit.name }
    }

    suspend fun setLanguage(language: LanguageSetting) {
        context.weatherFocusDataStore.edit { it[LANGUAGE_KEY] = language.name }
    }

    suspend fun setLauncherIcon(icon: LauncherIcon) {
        context.weatherFocusDataStore.edit { it[LAUNCHER_ICON_KEY] = icon.name }
    }

    override suspend fun setFavoriteCityIds(ids: Set<String>) {
        context.weatherFocusDataStore.edit { it[FAVORITE_CITY_IDS_KEY] = ids }
    }

    override suspend fun setRecentCityIds(ids: List<String>) {
        context.weatherFocusDataStore.edit { it[RECENT_CITY_IDS_KEY] = RecentCityCodec.encode(ids) }
    }

    override suspend fun setCurrentCityId(id: String) {
        context.weatherFocusDataStore.edit { it[CURRENT_CITY_ID_KEY] = id }
    }

    private companion object {
        val THEME_KEY = stringPreferencesKey("theme_style")
        val SHOW_DAILY_DATES_KEY = booleanPreferencesKey("show_daily_dates")
        val TEMPERATURE_UNIT_KEY = stringPreferencesKey("temperature_unit")
        val LANGUAGE_KEY = stringPreferencesKey("language")
        val LAUNCHER_ICON_KEY = stringPreferencesKey("launcher_icon")
        val FAVORITE_CITY_IDS_KEY = stringSetPreferencesKey("favorite_city_ids")
        val RECENT_CITY_IDS_KEY = stringPreferencesKey("recent_city_ids")
        val CURRENT_CITY_ID_KEY = stringPreferencesKey("current_city_id")
    }
}
