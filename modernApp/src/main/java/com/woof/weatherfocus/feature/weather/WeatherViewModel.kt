package com.woof.weatherfocus.feature.weather

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.woof.weatherfocus.core.model.FeaturedLocations
import com.woof.weatherfocus.core.model.WeatherLocation
import com.woof.weatherfocus.core.model.WeatherSnapshot
import com.woof.weatherfocus.core.settings.CityPreferences
import com.woof.weatherfocus.core.settings.LanguageSetting
import com.woof.weatherfocus.data.weather.PreviewWeatherRepository
import com.woof.weatherfocus.data.weather.WeatherRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data class Content(
        val weather: WeatherSnapshot,
        val isRefreshing: Boolean = false,
    ) : WeatherUiState
    data object Error : WeatherUiState
}

class WeatherViewModel(
    private val repository: WeatherRepository = PreviewWeatherRepository(),
    private val cityPreferences: CityPreferences? = null,
    private val language: Flow<LanguageSetting>? = null,
) : ViewModel() {
    val locations = FeaturedLocations.all
    private var selectedLocation = FeaturedLocations.default
    private var hasStarted = false
    private var loadJob: Job? = null
    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private val _selectedLocationId = MutableStateFlow(FeaturedLocations.default.id)
    val selectedLocationId: StateFlow<String> = _selectedLocationId.asStateFlow()

    private val _favoriteIds = MutableStateFlow<Set<String>>(emptySet())
    val favoriteIds: StateFlow<Set<String>> = _favoriteIds.asStateFlow()

    private val _recentIds = MutableStateFlow<List<String>>(emptyList())
    val recentIds: StateFlow<List<String>> = _recentIds.asStateFlow()

    init {
        cityPreferences?.let { preferences ->
            viewModelScope.launch {
                preferences.favoriteCityIds.collect { _favoriteIds.value = it }
            }
            viewModelScope.launch {
                preferences.recentCityIds.collect { _recentIds.value = it }
            }
        }
        // When the app language changes, reload weather so QWeather lang takes
        // effect on the next request (WF-002). The first emission is skipped to
        // avoid a redundant initial refresh.
        language?.let { languageFlow ->
            viewModelScope.launch {
                languageFlow.drop(1).collect {
                    if (hasStarted) refresh()
                }
            }
        }
    }

    fun start(location: WeatherLocation? = null) {
        if (hasStarted) return
        hasStarted = true
        if (location != null) {
            selectedLocation = location
            _selectedLocationId.value = location.id
            recordVisit(location)
            refresh()
        } else {
            // Startup must not request location: restore the last selected city
            // when available, otherwise fall back to the safe default (P1-1).
            viewModelScope.launch {
                val savedId = cityPreferences?.currentCityId?.first()
                val resolved = resolveInitialCity(savedId)
                selectedLocation = resolved
                _selectedLocationId.value = resolved.id
                recordVisit(resolved)
                persistCurrentCity(resolved)
                refresh()
            }
        }
    }

    fun refresh() {
        loadJob?.cancel()
        val current = _uiState.value
        _uiState.value = if (current is WeatherUiState.Content) {
            current.copy(isRefreshing = true)
        } else {
            WeatherUiState.Loading
        }
        loadJob = viewModelScope.launch {
            try {
                _uiState.value = WeatherUiState.Content(repository.weatherFor(selectedLocation))
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                _uiState.value = WeatherUiState.Error
            }
        }
    }

    fun selectLocation(location: WeatherLocation) {
        if (!hasStarted) {
            start(location)
            return
        }
        if (location == selectedLocation) return
        selectedLocation = location
        _selectedLocationId.value = location.id
        _uiState.value = WeatherUiState.Loading
        recordVisit(location)
        persistCurrentCity(location)
        refresh()
    }

    fun toggleFavorite(location: WeatherLocation) {
        val next = if (location.id in _favoriteIds.value) {
            _favoriteIds.value - location.id
        } else {
            _favoriteIds.value + location.id
        }
        _favoriteIds.value = next
        viewModelScope.launch { cityPreferences?.setFavoriteCityIds(next) }
    }

    fun recordVisit(location: WeatherLocation) {
        val next = (listOf(location.id) + _recentIds.value.filterNot { it == location.id })
            .take(MAX_RECENT_CITIES)
        if (next == _recentIds.value) return
        _recentIds.value = next
        viewModelScope.launch { cityPreferences?.setRecentCityIds(next) }
    }

    private fun persistCurrentCity(location: WeatherLocation) {
        viewModelScope.launch { cityPreferences?.setCurrentCityId(location.id) }
    }

    private companion object {
        const val MAX_RECENT_CITIES = 8
    }
}

/** Resolves the initial city from a persisted id, falling back to the safe default. */
fun resolveInitialCity(savedId: String?): WeatherLocation =
    FeaturedLocations.all.firstOrNull { it.id == savedId } ?: FeaturedLocations.default
