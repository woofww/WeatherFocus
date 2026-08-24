package com.woof.weatherfocus.feature.weather

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.woof.weatherfocus.core.model.WeatherSnapshot
import com.woof.weatherfocus.core.model.FeaturedLocations
import com.woof.weatherfocus.core.model.WeatherLocation
import com.woof.weatherfocus.data.weather.PreviewWeatherRepository
import com.woof.weatherfocus.data.weather.WeatherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data class Content(
        val weather: WeatherSnapshot,
        val isRefreshing: Boolean = false,
    ) : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}

class WeatherViewModel(
    private val repository: WeatherRepository = PreviewWeatherRepository(),
) : ViewModel() {
    val locations = FeaturedLocations.all
    private var selectedLocation = FeaturedLocations.default
    private var hasStarted = false
    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    fun start(location: WeatherLocation = FeaturedLocations.default) {
        if (hasStarted) return
        hasStarted = true
        selectedLocation = location
        refresh()
    }

    fun refresh() {
        val current = _uiState.value
        _uiState.value = if (current is WeatherUiState.Content) {
            current.copy(isRefreshing = true)
        } else {
            WeatherUiState.Loading
        }
        viewModelScope.launch {
            _uiState.value = runCatching { repository.weatherFor(selectedLocation) }
                .fold(
                    onSuccess = { WeatherUiState.Content(it) },
                    onFailure = { WeatherUiState.Error("暂时无法获取天气，请稍后重试") },
                )
        }
    }

    fun selectLocation(location: WeatherLocation) {
        if (!hasStarted) {
            start(location)
            return
        }
        if (location == selectedLocation) return
        selectedLocation = location
        _uiState.value = WeatherUiState.Loading
        refresh()
    }
}
