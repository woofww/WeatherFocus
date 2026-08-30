package com.woof.weatherfocus

import android.content.Context
import android.content.res.Resources
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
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
import com.woof.weatherfocus.data.weather.QWeatherAirQualityRepository
import com.woof.weatherfocus.data.weather.QWeatherRepository
import com.woof.weatherfocus.data.weather.QWeatherWeatherAlertRepository
import com.woof.weatherfocus.feature.weather.WeatherRoute
import com.woof.weatherfocus.feature.weather.WeatherSettings
import com.woof.weatherfocus.ui.motion.isReduceMotionEnabled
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
            // FollowSystem：恢复进程级默认 Locale 为系统首选语言，避免此前手动
            // setDefault 的残留影响 QWeather lang（zh-hans/en）判断。
            val systemLocale = runCatching {
                Resources.getSystem().configuration.locales.get(0)
            }.getOrNull()
            if (systemLocale != null) Locale.setDefault(systemLocale)
            newBase
        }
        super.attachBaseContext(context)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appPreferences = AppPreferences(applicationContext)
        val hasQWeather = BuildConfig.QWEATHER_API_HOST.isNotBlank() && BuildConfig.QWEATHER_API_KEY.isNotBlank()
        val languageProvider: suspend () -> String = { appPreferences.language.first().qweatherLang() }
        val repository = if (hasQWeather) {
            QWeatherRepository(BuildConfig.QWEATHER_API_HOST, BuildConfig.QWEATHER_API_KEY, languageProvider)
        } else {
            PreviewWeatherRepository()
        }
        val airQualityRepository = if (hasQWeather) {
            QWeatherAirQualityRepository(BuildConfig.QWEATHER_API_HOST, BuildConfig.QWEATHER_API_KEY, languageProvider)
        } else {
            null
        }
        val alertRepository = if (hasQWeather) {
            QWeatherWeatherAlertRepository(BuildConfig.QWEATHER_API_HOST, BuildConfig.QWEATHER_API_KEY, languageProvider)
        } else {
            null
        }
        setContent {
            val themeStyle by appPreferences.style.collectAsStateWithLifecycle(WeatherFocusThemeStyle.Focus)
            val temperatureUnit by appPreferences.temperatureUnit.collectAsStateWithLifecycle(TemperatureUnit.Celsius)
            val language by appPreferences.language.collectAsStateWithLifecycle(LanguageSetting.FollowSystem)
            val launcherIcon by appPreferences.launcherIcon.collectAsStateWithLifecycle(LauncherIcon.Focus)
            val showDailyDates by appPreferences.showDailyDates.collectAsStateWithLifecycle(true)
            val scope = rememberCoroutineScope()
            val launcherIconManager = remember { LauncherIconManager(applicationContext) }
            val reduceMotion = isReduceMotionEnabled()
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
            Crossfade(
                targetState = themeStyle,
                animationSpec = tween(if (reduceMotion) 0 else 260),
                label = "theme-crossfade",
            ) { style ->
                WeatherFocusTheme(style = style) {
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
                        language = appPreferences.language,
                        airQualityRepository = airQualityRepository,
                        alertRepository = alertRepository,
                    )
                }
            }
        }
    }
}
