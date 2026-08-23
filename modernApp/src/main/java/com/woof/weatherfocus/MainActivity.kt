package com.woof.weatherfocus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.woof.weatherfocus.feature.weather.WeatherRoute
import com.woof.weatherfocus.ui.theme.WeatherFocusTheme
import com.woof.weatherfocus.data.weather.PreviewWeatherRepository
import com.woof.weatherfocus.data.weather.QWeatherRepository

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
        setContent {
            WeatherFocusTheme {
                WeatherRoute(repository = repository)
            }
        }
    }
}
