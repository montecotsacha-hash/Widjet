package com.widjet.app.data.weather

import android.content.Context
import android.util.Log
import com.widjet.app.core.model.City
import com.widjet.app.core.util.BatteryPolicy
import com.widjet.app.core.util.NetworkPolicy
import com.widjet.app.data.preferences.WidgetPreferences
import com.widjet.app.widgets.WidgetUpdater
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale

sealed interface RefreshResult {
    data class Success(val snapshot: WeatherSnapshot) : RefreshResult
    data object Skipped : RefreshResult
    data class Failure(val message: String) : RefreshResult
}

class WeatherRepository(
    private val context: Context,
    private val prefs: WidgetPreferences = WidgetPreferences(context),
) {
    private val appContext = context.applicationContext

    private val _weather = MutableStateFlow<WeatherSnapshot?>(null)
    val weather: StateFlow<WeatherSnapshot?> = _weather.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    suspend fun loadCached() {
        val city = prefs.currentSettings().weather.city
        val cached = prefs.loadWeatherSnapshot()?.takeIf { it.city.id == city.id } ?: return
        if (_weather.value == null) _weather.value = cached
    }

    /**
     * Rafraîchit la météo si nécessaire. Sans [force], le cache de moins de 30 minutes est réutilisé
     * et le travail est différé quand la batterie est faible.
     */
    suspend fun refresh(force: Boolean = false): RefreshResult {
        val city = prefs.currentSettings().weather.city
        val cached = prefs.loadWeatherSnapshot()?.takeIf { it.city.id == city.id }

        if (cached != null) {
            _weather.value = cached
        } else if (_weather.value?.city?.id != city.id) {
            _weather.value = null
        }

        val now = System.currentTimeMillis()
        val isFresh = cached != null && now - cached.updatedAt < CACHE_TTL_MS
        if (!force && isFresh) {
            _error.value = null
            return RefreshResult.Skipped
        }
        if (!force && cached != null && BatteryPolicy.shouldDeferBackgroundRefresh(appContext)) {
            return RefreshResult.Skipped
        }
        if (!NetworkPolicy.isOnline(appContext)) {
            val message = "Hors ligne — les dernières données restent affichées."
            _error.value = message
            return RefreshResult.Failure(message)
        }

        _isRefreshing.value = true
        return try {
            val snapshot = fetchWeather(city)
            prefs.saveWeatherSnapshot(snapshot)
            _weather.value = snapshot
            _error.value = null
            WidgetUpdater.updateWeather(appContext)
            RefreshResult.Success(snapshot)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Échec du rafraîchissement météo", e)
            val message = "Météo momentanément indisponible. Les dernières données sont conservées."
            _error.value = message
            RefreshResult.Failure(message)
        } finally {
            _isRefreshing.value = false
        }
    }

    suspend fun searchCities(query: String): List<City> = withContext(Dispatchers.IO) {
        val cleaned = query.trim()
        if (cleaned.length < 2) return@withContext emptyList()
        val encoded = URLEncoder.encode(cleaned, "UTF-8")
        val url = "https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=8&language=fr&format=json"
        val root = JSONObject(httpGet(url))
        val results = root.optJSONArray("results") ?: return@withContext emptyList()
        buildList {
            for (i in 0 until results.length()) {
                val item = results.optJSONObject(i) ?: continue
                val name = item.optString("name")
                if (name.isBlank()) continue
                add(
                    City(
                        id = "geo_${item.optLong("id")}",
                        name = name,
                        country = item.optString("country"),
                        latitude = item.optDouble("latitude"),
                        longitude = item.optDouble("longitude"),
                        admin1 = item.optString("admin1"),
                    )
                )
            }
        }
    }

    private suspend fun fetchWeather(city: City): WeatherSnapshot = withContext(Dispatchers.IO) {
        val lat = String.format(Locale.US, "%.4f", city.latitude)
        val lon = String.format(Locale.US, "%.4f", city.longitude)
        val url = "https://api.open-meteo.com/v1/forecast" +
            "?latitude=$lat&longitude=$lon" +
            "&current=temperature_2m,relative_humidity_2m,apparent_temperature,is_day,weather_code,wind_speed_10m" +
            "&hourly=temperature_2m,weather_code,is_day" +
            "&daily=weather_code,temperature_2m_max,temperature_2m_min" +
            "&timezone=auto&forecast_days=3"
        val root = JSONObject(httpGet(url))
        val current = root.getJSONObject("current")
        val currentTime = current.optString("time")
        val baseHour = if (currentTime.length >= 13) currentTime.substring(0, 13) else currentTime

        val hourly = mutableListOf<HourlyForecast>()
        root.optJSONObject("hourly")?.let { h ->
            val times = h.optJSONArray("time")
            val temps = h.optJSONArray("temperature_2m")
            val codes = h.optJSONArray("weather_code")
            val days = h.optJSONArray("is_day")
            if (times != null && temps != null && codes != null) {
                for (i in 0 until times.length()) {
                    val time = times.optString(i)
                    if (baseHour.isNotBlank() && time.take(13) < baseHour) continue
                    hourly += HourlyForecast(
                        time = time,
                        tempC = temps.optDouble(i),
                        weatherCode = codes.optInt(i),
                        isDay = (days?.optInt(i) ?: 1) == 1,
                    )
                    if (hourly.size >= 10) break
                }
            }
        }

        val daily = mutableListOf<DailyForecast>()
        root.optJSONObject("daily")?.let { d ->
            val dates = d.optJSONArray("time")
            val codes = d.optJSONArray("weather_code")
            val maxs = d.optJSONArray("temperature_2m_max")
            val mins = d.optJSONArray("temperature_2m_min")
            if (dates != null && codes != null && maxs != null && mins != null) {
                for (i in 0 until dates.length()) {
                    daily += DailyForecast(
                        date = dates.optString(i),
                        weatherCode = codes.optInt(i),
                        maxC = maxs.optDouble(i),
                        minC = mins.optDouble(i),
                    )
                }
            }
        }

        val temp = current.optDouble("temperature_2m")
        WeatherSnapshot(
            city = city,
            temperatureC = temp,
            feelsLikeC = current.optDouble("apparent_temperature", temp),
            weatherCode = current.optInt("weather_code"),
            isDay = current.optInt("is_day", 1) == 1,
            windKmh = current.optDouble("wind_speed_10m"),
            humidity = current.optInt("relative_humidity_2m"),
            highC = daily.firstOrNull()?.maxC ?: temp,
            lowC = daily.firstOrNull()?.minC ?: temp,
            hourly = if (hourly.isEmpty()) WeatherSnapshot.sample(city).hourly else hourly.take(8),
            daily = daily,
            updatedAt = System.currentTimeMillis(),
        )
    }

    private fun httpGet(url: String): String {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10_000
            readTimeout = 10_000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "Widjet/1.0 (Android)")
        }
        return try {
            val code = connection.responseCode
            if (code !in 200..299) throw IOException("HTTP $code")
            connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private companion object {
        const val TAG = "WeatherRepository"
        const val CACHE_TTL_MS = 30 * 60 * 1000L
    }
}
