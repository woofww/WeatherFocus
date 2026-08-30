package com.woof.weatherfocus.core.settings

import kotlinx.coroutines.flow.Flow

/** Persisted city-level preferences used by the picker (favorites + recent visits). */
interface CityPreferences {
    val favoriteCityIds: Flow<Set<String>>
    val recentCityIds: Flow<List<String>>
    val currentCityId: Flow<String?>

    suspend fun setFavoriteCityIds(ids: Set<String>)
    suspend fun setRecentCityIds(ids: List<String>)
    suspend fun setCurrentCityId(id: String)
}
