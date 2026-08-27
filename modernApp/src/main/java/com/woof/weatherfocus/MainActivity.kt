package com.woof.weatherfocus

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.woof.weatherfocus.core.launcher.LauncherIcon
import com.woof.weatherfocus.core.launcher.LauncherIconManager
import com.woof.weatherfocus.core.settings.AppPreferences
import com.woof.weatherfocus.core.settings.LanguageSetting
import com.woof.weatherfocus.core.settings.TemperatureUnit
import com.woof.weatherfocus.data.weather.PreviewWeatherRepository
import com.woof.weatherfocus.data.weather.QWeatherRepository
import com.woof.weatherfocus.feature.weather.WeatherRoute
import com.woof.weatherfocus.feature.weather.WeatherSettings
import com.woof.weatherfocus.ui.theme.WeatherFocusTheme
import com.woof.weatherfocus.ui.theme.WeatherFocusThemeStyle
import java.util.Locale
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        val storedLanguage = runBlocking {
            AppPreferences(newBase.applicationContext).language.first()
        }
        val locale = storedLanguage.locale()
        val context = if (locale != null) {
            Locale.setDefault(locale)
            val configuration = Configuration(newBase.resources.configuration).apply {
                setLocale(locale)
            }
            newBase.createConfigurationContext(configuration)
        } else {
            newBase
        }
        super.attachBaseContext(context)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appPreferences = AppPreferences(applicationContext)
        val initialLanguage = runBlocking { appPreferences.language.first() }
        val repository = if (
            BuildConfig.QWEATHER_API_HOST.isNotBlank() && BuildConfig.QWEATHER_API_KEY.isNotBlank()
        ) {
            QWeatherRepository(
                apiHost = BuildConfig.QWEATHER_API_HOST,
                apiKey = BuildConfig.QWEATHER_API_KEY,
                language = initialLanguage.qweatherLang(),
            )
        } else {
            PreviewWeatherRepository()
        }
        setContent {
            val themeStyle by appPreferences.style.collectAsStateWithLifecycle(WeatherFocusThemeStyle.Focus)
            val temperatureUnit by appPreferences.temperatureUnit.collectAsStateWithLifecycle(TemperatureUnit.Celsius)
            val language by appPreferences.language.collectAsStateWithLifecycle(LanguageSetting.FollowSystem)
            val launcherIcon by appPreferences.launcherIcon.collectAsStateWithLifecycle(LauncherIcon.Focus)
            val showDailyDates by appPreferences.showDailyDates.collectAsStateWithLifecycle(true)
            val scope = rememberCoroutineScope()
            val launcherIconManager = remember { LauncherIconManager(applicationContext) }
            SideEffect {
                WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars =
                    themeStyle == WeatherFocusThemeStyle.Paper
            }
            LaunchedEffect(launcherIcon) {
                launcherIconManager.activate(launcherIcon)
            }
            val settings = WeatherSettings(
                theme = themeStyle,
                temperatureUnit = temperatureUnit,
                language = language,
                launcherIcon = launcherIcon,
                showDailyDates = showDailyDates,
            )
            WeatherFocusTheme(style = themeStyle) {
                WeatherRoute(
                    repository = repository,
                    settings = settings,
                    onThemeSelected = { scope.launch { appPreferences.setStyle(it) } },
                    onTemperatureUnitSelected = { scope.launch { appPreferences.setTemperatureUnit(it) } },
                    onLanguageSelected = { selected ->
                        scope.launch {
                            appPreferences.setLanguage(selected)
                            recreate()
                        }
                    },
                    onLauncherIconSelected = { scope.launch { appPreferences.setLauncherIcon(it) } },
                    onShowDailyDatesChanged = { scope.launch { appPreferences.setShowDailyDates(it) } },
                    cityPreferences = appPreferences,
                )
            }
        }
    }
}
