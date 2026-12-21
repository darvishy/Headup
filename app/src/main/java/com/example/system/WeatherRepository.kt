package com.example.system

import com.example.data.WeatherCondition
import com.example.data.WeatherState
import com.example.data.WeatherStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Fetches real current weather data from the free, keyless Open-Meteo API.
 * Uses real device GPS coordinates when available, or real IP-based geolocation fallback
 * when GPS is not yet locked or permission is not yet granted. Never generates fake weather.
 */
class WeatherRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    suspend fun fetchCurrentWeather(
        latitude: Double? = null,
        longitude: Double? = null
    ): WeatherState = withContext(Dispatchers.IO) {
        val resolvedCoords: Pair<Double, Double>?
        var cityName: String? = null

        if (latitude != null && longitude != null) {
            resolvedCoords = latitude to longitude
        } else {
            val ipLoc = fetchApproximateLocation()
            resolvedCoords = ipLoc?.let { it.lat to it.lon }
            cityName = ipLoc?.city
        }

        if (resolvedCoords == null) {
            return@withContext WeatherState(status = WeatherStatus.OFFLINE)
        }

        val (lat, lon) = resolvedCoords
        val url = "https://api.open-meteo.com/v1/forecast" +
            "?latitude=$lat&longitude=$lon" +
            "&current=temperature_2m,relative_humidity_2m,is_day,weather_code,wind_speed_10m" +
            "&timezone=auto"

        runCatching {
            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@runCatching WeatherState(status = WeatherStatus.OFFLINE)
                val body = response.body?.string() ?: return@runCatching WeatherState(status = WeatherStatus.OFFLINE)
                val root = JSONObject(body)
                val current = root.getJSONObject("current")
                val temp = current.optDouble("temperature_2m", Double.NaN)
                if (temp.isNaN()) return@runCatching WeatherState(status = WeatherStatus.OFFLINE)
                val humidity = if (current.has("relative_humidity_2m")) current.optInt("relative_humidity_2m") else null
                val wind = if (current.has("wind_speed_10m")) current.optDouble("wind_speed_10m").toFloat() else null
                val isDay = current.optInt("is_day", 1) == 1
                val wmoCode = current.optInt("weather_code", 0)

                WeatherState(
                    status = WeatherStatus.READY,
                    temperatureC = temp.toFloat(),
                    humidityPercent = humidity,
                    windKmh = wind,
                    condition = mapWmoCode(wmoCode),
                    isDay = isDay,
                    cityName = cityName,
                    updatedAtMillis = System.currentTimeMillis()
                )
            }
        }.getOrElse {
            WeatherState(status = WeatherStatus.OFFLINE)
        }
    }

    private data class IpLocation(val lat: Double, val lon: Double, val city: String?)

    private fun fetchApproximateLocation(): IpLocation? {
        return runCatching {
            val request = Request.Builder()
                .url("https://get.geojs.io/v1/ip/geo.json")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@runCatching null
                val body = response.body?.string() ?: return@runCatching null
                val obj = JSONObject(body)
                val lat = obj.optString("latitude").toDoubleOrNull() ?: return@runCatching null
                val lon = obj.optString("longitude").toDoubleOrNull() ?: return@runCatching null
                val city = obj.optString("city").takeIf { it.isNotBlank() }
                IpLocation(lat = lat, lon = lon, city = city)
            }
        }.getOrNull()
    }

    private fun mapWmoCode(code: Int): WeatherCondition = when (code) {
        0 -> WeatherCondition.CLEAR
        1, 2 -> WeatherCondition.PARTLY_CLOUDY
        3 -> WeatherCondition.CLOUDY
        45, 48 -> WeatherCondition.FOG
        51, 53, 55, 56, 57 -> WeatherCondition.DRIZZLE
        61, 63, 65, 66, 67, 80, 81, 82 -> WeatherCondition.RAIN
        71, 73, 75, 77, 85, 86 -> WeatherCondition.SNOW
        95, 96, 99 -> WeatherCondition.THUNDERSTORM
        else -> WeatherCondition.PARTLY_CLOUDY
    }
}
