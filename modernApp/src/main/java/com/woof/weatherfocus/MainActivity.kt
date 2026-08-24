package com.woof.weatherfocus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.woof.weatherfocus.feature.weather.WeatherRoute
import com.woof.weatherfocus.ui.theme.WeatherFocusTheme
import com.woof.weatherfocus.ui.theme.ThemePreferences
import com.woof.weatherfocus.ui.theme.WeatherFocusThemeStyle
import com.woof.weatherfocus.data.weather.PreviewWeatherRepository
import com.woof.weatherfocus.data.weather.QWeatherRepository
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = if (
            BuildConfig.QWEATHER_API_HOST.isNotBlank() && BuildConfig.QWEATHER_API_KEY.isNotBlank()
        ) {
            QWeatherRepository(
                apiHost = BuildConfig.QWEATHER_API_HOST,
                apiKey = BuildConfig.QWEATHER_API_KEY,
            )
        } else {
            PreviewWeatherRepository()
        }
        val themePreferences = ThemePreferences(applicationContext)
        setContent {
            val themeStyle by themePreferences.style.collectAsStateWithLifecycle(WeatherFocusThemeStyle.Focus)
            val showDailyDates by themePreferences.showDailyDates.collectAsStateWithLifecycle(true)
            val scope = rememberCoroutineScope()
            SideEffect {
                WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars =
                    themeStyle == WeatherFocusThemeStyle.Paper
            }
            WeatherFocusTheme(style = themeStyle) {
                WeatherRoute(
                    repository = repository,
                    themeStyle = themeStyle,
                    onThemeSelected = { scope.launch { themePreferences.setStyle(it) } },
                    showDailyDates = showDailyDates,
                    onShowDailyDatesChanged = { scope.launch { themePreferences.setShowDailyDates(it) } },
                )
            }
        }
    }
}
