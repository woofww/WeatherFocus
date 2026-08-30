package com.woof.weatherfocus.feature.weather

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.woof.weatherfocus.R
import com.woof.weatherfocus.core.launcher.LauncherIcon
import com.woof.weatherfocus.core.settings.CityPreferences
import com.woof.weatherfocus.core.settings.LanguageSetting
import com.woof.weatherfocus.core.settings.TemperatureUnit
import com.woof.weatherfocus.data.location.DeviceLocationProvider
import com.woof.weatherfocus.data.weather.AirQualityRepository
import com.woof.weatherfocus.data.weather.PreviewWeatherRepository
import com.woof.weatherfocus.data.weather.WeatherAlertRepository
import com.woof.weatherfocus.data.weather.WeatherRepository
import com.woof.weatherfocus.ui.theme.WeatherFocusThemeStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

@Composable
fun WeatherRoute(
    repository: WeatherRepository = PreviewWeatherRepository(),
    settings: WeatherSettings = WeatherSettings(),
    onThemeSelected: (WeatherFocusThemeStyle) -> Unit = {},
    onTemperatureUnitSelected: (TemperatureUnit) -> Unit = {},
    onLanguageSelected: (LanguageSetting) -> Unit = {},
    onLauncherIconSelected: (LauncherIcon) -> Unit = {},
    onShowDailyDatesChanged: (Boolean) -> Unit = {},
    cityPreferences: CityPreferences? = null,
    language: Flow<LanguageSetting>? = null,
    airQualityRepository: AirQualityRepository? = null,
    alertRepository: WeatherAlertRepository? = null,
    viewModel: WeatherViewModel = viewModel {
        WeatherViewModel(repository, cityPreferences, language, airQualityRepository, alertRepository)
    },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedLocationId by viewModel.selectedLocationId.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val recentIds by viewModel.recentIds.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val locationProvider = remember(context) { DeviceLocationProvider(context) }
    val scope = rememberCoroutineScope()
    fun loadCurrentLocation() {
        scope.launch {
            val location = locationProvider.currentWeatherLocation()
            if (location == null) {
                Toast.makeText(context, R.string.location_unavailable, Toast.LENGTH_LONG).show()
            } else {
                viewModel.selectLocation(location)
            }
        }
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { result ->
        // This launcher only runs after the user explicitly taps "Current location";
        // denial keeps the current city and UI (P1-1), never loops.
        if (result.values.any { it }) {
            loadCurrentLocation()
        } else {
            Toast.makeText(context, R.string.location_permission_denied, Toast.LENGTH_LONG).show()
        }
    }
    val requestCurrentLocation = {
        if (locationProvider.hasPermission()) loadCurrentLocation()
        else permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }
    LaunchedEffect(viewModel) {
        // Startup, Activity recreate, theme/language switches must never request
        // location automatically; restore the persisted/default city instead (P1-1).
        viewModel.start()
    }
    WeatherScreen(
        uiState = uiState,
        selectedLocationId = selectedLocationId,
        favoriteIds = favoriteIds,
        recentIds = recentIds,
        settings = settings,
        onThemeSelected = onThemeSelected,
        onTemperatureUnitSelected = onTemperatureUnitSelected,
        onLanguageSelected = onLanguageSelected,
        onLauncherIconSelected = onLauncherIconSelected,
        onShowDailyDatesChanged = onShowDailyDatesChanged,
        onToggleFavorite = viewModel::toggleFavorite,
        onRefresh = viewModel::refresh,
        onSelectLocation = viewModel::selectLocation,
        onRequestCurrentLocation = requestCurrentLocation,
    )
}
