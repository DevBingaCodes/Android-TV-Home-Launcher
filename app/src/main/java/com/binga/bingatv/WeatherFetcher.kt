package com.binga.bingatv

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationManager
import android.os.Handler
import android.os.Looper
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors
import kotlin.math.roundToInt

data class WeatherData(
    val temperature: String,
    val condition: String,
    val locationName: String,
    val details: String,
    val iconResId: Int,
)

class WeatherFetcher(private val context: Context) {

    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    private var lastFetchTime = 0L
    private val cacheDurationMs = 15 * 60 * 1000L // 15 minutes cache

    @SuppressLint("MissingPermission")
    fun fetchWeather(force: Boolean = false, callback: (WeatherData?) -> Unit) {
        val now = System.currentTimeMillis()
        if (!force && lastFetchTime > 0 && (now - lastFetchTime < cacheDurationMs)) {
            return
        }

        executor.execute {
            try {
                var lat = 0.0
                var lon = 0.0
                var city = "Local Weather"

                // 1. Try IP Geolocation first
                try {
                    val ipUrl = URL("https://ipapi.co/json/")
                    val ipConn = ipUrl.openConnection() as HttpURLConnection
                    ipConn.connectTimeout = 4000
                    ipConn.readTimeout = 4000
                    if (ipConn.responseCode == 200) {
                        val text = ipConn.inputStream.bufferedReader().use { it.readText() }
                        val ipJson = JSONObject(text)
                        lat = ipJson.optDouble("latitude", 0.0)
                        lon = ipJson.optDouble("longitude", 0.0)
                        val cityName = ipJson.optString("city", "")
                        val countryName = ipJson.optString("country_name", "")
                        if (cityName.isNotEmpty()) {
                            city = if (countryName.isNotEmpty()) "$cityName, $countryName" else cityName
                        }
                    }
                    ipConn.disconnect()
                } catch (_: Exception) {
                }

                // 2. Fallback to LocationManager if IP geo failed
                if (lat == 0.0 && lon == 0.0) {
                    try {
                        val locManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                        val loc: Location? = locManager?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                            ?: locManager?.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
                        if (loc != null) {
                            lat = loc.latitude
                            lon = loc.longitude
                        }
                    } catch (_: Exception) {
                    }
                }

                // Default coordinates if location unavailable
                if (lat == 0.0 && lon == 0.0) {
                    lat = 1.2921
                    lon = 36.8219
                }

                // 3. Fetch Open-Meteo Weather
                val weatherUrl = URL(
                    "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=temperature_2m,relative_humidity_2m,weather_code,is_day&daily=temperature_2m_max,temperature_2m_min&timezone=auto"
                )
                val wConn = weatherUrl.openConnection() as HttpURLConnection
                wConn.connectTimeout = 5000
                wConn.readTimeout = 5000

                if (wConn.responseCode == 200) {
                    val wText = wConn.inputStream.bufferedReader().use { it.readText() }
                    val wJson = JSONObject(wText)

                    val current = wJson.getJSONObject("current")
                    val daily = wJson.getJSONObject("daily")

                    val temp = current.getDouble("temperature_2m").roundToInt()
                    val humidity = current.getInt("relative_humidity_2m")
                    val code = current.getInt("weather_code")
                    val isDay = current.optInt("is_day", 1) == 1

                    val maxTempArr = daily.getJSONArray("temperature_2m_max")
                    val minTempArr = daily.getJSONArray("temperature_2m_min")
                    val maxTemp = if (maxTempArr.length() > 0) maxTempArr.getDouble(0).roundToInt() else temp
                    val minTemp = if (minTempArr.length() > 0) minTempArr.getDouble(0).roundToInt() else temp

                    val (conditionText, iconRes) = parseWeatherCode(code, isDay)

                    val data = WeatherData(
                        temperature = "${temp}°C",
                        condition = conditionText,
                        locationName = city,
                        details = "H: $maxTemp°  L: $minTemp°  •  $humidity% Humidity",
                        iconResId = iconRes,
                    )

                    lastFetchTime = System.currentTimeMillis()
                    mainHandler.post { callback(data) }
                }
                wConn.disconnect()
            } catch (_: Exception) {
                mainHandler.post { callback(null) }
            }
        }
    }

    private fun parseWeatherCode(code: Int, isDay: Boolean): Pair<String, Int> {
        return when (code) {
            0 -> Pair(if (isDay) "Clear & Sunny" else "Clear Night", if (isDay) R.drawable.ic_weather_sunny else R.drawable.ic_weather_partly_cloudy)
            1, 2 -> Pair("Partly Cloudy", R.drawable.ic_weather_partly_cloudy)
            3 -> Pair("Overcast", R.drawable.ic_weather_partly_cloudy)
            45, 48 -> Pair("Foggy", R.drawable.ic_weather_partly_cloudy)
            51, 53, 55, 56, 57, 61, 63, 65, 80, 81, 82 -> Pair("Rainy", R.drawable.ic_weather_rain)
            71, 73, 75, 77, 85, 86 -> Pair("Snowy", R.drawable.ic_weather_partly_cloudy)
            95, 96, 99 -> Pair("Thunderstorm", R.drawable.ic_weather_rain)
            else -> Pair("Partly Cloudy", R.drawable.ic_weather_partly_cloudy)
        }
    }
}
