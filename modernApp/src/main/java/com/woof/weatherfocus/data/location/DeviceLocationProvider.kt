package com.woof.weatherfocus.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import com.woof.weatherfocus.core.model.WeatherLocation
import com.woof.weatherfocus.core.model.AltitudeSource
import java.util.Locale
import kotlin.coroutines.resume
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.suspendCancellableCoroutine

class DeviceLocationProvider(context: Context) {
    private val appContext = context.applicationContext
    private val locationManager = appContext.getSystemService(LocationManager::class.java)
    private val sensorManager = appContext.getSystemService(SensorManager::class.java)

    fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(appContext, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(appContext, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    suspend fun currentWeatherLocation(): WeatherLocation? {
        if (!hasPermission()) return null
        val providers = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER)
            .filter { runCatching { locationManager.isProviderEnabled(it) }.getOrDefault(false) }
        if (providers.isEmpty()) return null

        val location = providers.firstNotNullOfOrNull { provider ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                withTimeoutOrNull(8_000) { currentLocation(provider) }
            } else {
                locationManager.getLastKnownLocation(provider)
            }
        } ?: providers.mapNotNull { provider ->
            runCatching { locationManager.getLastKnownLocation(provider) }.getOrNull()
        }.maxByOrNull(Location::getTime)
        val pressureAltitude = if (location?.trustedAltitude() == null) pressureAltitude() else null
        return location?.toWeatherLocation(pressureAltitude)
    }

    private suspend fun currentLocation(provider: String): Location? =
        suspendCancellableCoroutine { continuation ->
            val cancellation = CancellationSignal()
            continuation.invokeOnCancellation { cancellation.cancel() }
            locationManager.getCurrentLocation(provider, cancellation, appContext.mainExecutor) { result ->
                if (continuation.isActive) continuation.resume(result)
            }
        }

    private fun Location.trustedAltitude(): Double? = when {
            Build.VERSION.SDK_INT >= 34 && hasMslAltitude() -> mslAltitudeMeters
            provider == LocationManager.GPS_PROVIDER && hasAltitude() -> altitude
            else -> null
        }

    private suspend fun pressureAltitude(): Double? {
        val pressureSensor = sensorManager.getDefaultSensor(Sensor.TYPE_PRESSURE) ?: return null
        val pressure = withTimeoutOrNull(1_500) {
            suspendCancellableCoroutine<Float> { continuation ->
                val listener = object : SensorEventListener {
                    override fun onSensorChanged(event: SensorEvent) {
                        sensorManager.unregisterListener(this)
                        if (continuation.isActive) continuation.resume(event.values[0])
                    }
                    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
                }
                continuation.invokeOnCancellation { sensorManager.unregisterListener(listener) }
                sensorManager.registerListener(listener, pressureSensor, SensorManager.SENSOR_DELAY_NORMAL)
            }
        } ?: return null
        return SensorManager.getAltitude(SensorManager.PRESSURE_STANDARD_ATMOSPHERE, pressure).toDouble()
    }

    private fun Location.toWeatherLocation(pressureAltitude: Double?): WeatherLocation {
        val trustedAltitude = trustedAltitude()
        return WeatherLocation(
            id = String.format(Locale.US, "%.2f,%.2f", longitude, latitude),
            nameZh = "当前位置",
            nameEn = "Current location",
            longitude = longitude,
            latitude = latitude,
            altitudeMeters = trustedAltitude ?: pressureAltitude,
            altitudeSource = if (trustedAltitude != null) AltitudeSource.Gps else pressureAltitude?.let { AltitudeSource.BarometerEstimate },
            isDeviceLocation = true,
        )
    }
}
