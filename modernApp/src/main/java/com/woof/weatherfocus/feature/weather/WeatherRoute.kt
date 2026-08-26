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
import com.woof.weatherfocus.data.location.DeviceLocationProvider
import com.woof.weatherfocus.data.weather.PreviewWeatherRepository
import com.woof.weatherfocus.data.weather.WeatherRepository
import com.woof.weatherfocus.ui.theme.WeatherFocusThemeStyle
import kotlinx.coroutines.launch

@Composable
fun WeatherRoute(
    repository: WeatherRepository = PreviewWeatherRepository(),
    themeStyle: WeatherFocusThemeStyle = WeatherFocusThemeStyle.Focus,
    onThemeSelected: (WeatherFocusThemeStyle) -> Unit = {},
    showDailyDates: Boolean = true,
    onShowDailyDatesChanged: (Boolean) -> Unit = {},
    viewModel: WeatherViewModel = viewModel { WeatherViewModel(repository) },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val locationProvider = remember(context) { DeviceLocationProvider(context) }
    val scope = rememberCoroutineScope()
    fun loadCurrentLocation() {
        scope.launch {
            val location = locationProvider.currentWeatherLocation()
            if (location == null) {
                viewModel.start()
                Toast.makeText(context, R.string.location_unavailable, Toast.LENGTH_LONG).show()
            } else {
                viewModel.selectLocation(location)
            }
        }
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { result ->
        if (result.values.any { it }) loadCurrentLocation()
        else {
            viewModel.start()
            Toast.makeText(context, R.string.location_permission_denied, Toast.LENGTH_LONG).show()
        }
    }
    val requestCurrentLocation = {
        if (locationProvider.hasPermission()) loadCurrentLocation()
        else permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }
    LaunchedEffect(viewModel) {
        if (locationProvider.hasPermission()) loadCurrentLocation()
        else permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }
    WeatherScreen(
        uiState = uiState,
        themeStyle = themeStyle,
        onThemeSelected = onThemeSelected,
        onRefresh = viewModel::refresh,
        onSelectLocation = viewModel::selectLocation,
        onRequestCurrentLocation = requestCurrentLocation,
        showDailyDates = showDailyDates,
        onShowDailyDatesChanged = onShowDailyDatesChanged,
    )
}
