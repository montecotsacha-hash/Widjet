package com.widjet.app.data.weather

import com.widjet.app.core.model.City
import com.widjet.app.core.model.TemperatureUnit
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

data class HourlyForecast(
    val time: String,
    val tempC: Double,
    val weatherCode: Int,
    val isDay: Boolean,
)

data class DailyForecast(
    val date: String,
    val weatherCode: Int,
    val maxC: Double,
    val minC: Double,
)

data class WeatherSnapshot(
    val city: City,
    val temperatureC: Double,
    val feelsLikeC: Double,
    val weatherCode: Int,
    val isDay: Boolean,
    val windKmh: Double,
    val humidity: Int,
    val highC: Double,
    val lowC: Double,
    val hourly: List<HourlyForecast>,
    val daily: List<DailyForecast>,
    val updatedAt: Long,
) {
    fun temperature(unit: TemperatureUnit): Int = convertTemperature(temperatureC, unit)
    fun feelsLike(unit: TemperatureUnit): Int = convertTemperature(feelsLikeC, unit)
    fun high(unit: TemperatureUnit): Int = convertTemperature(highC, unit)
    fun low(unit: TemperatureUnit): Int = convertTemperature(lowC, unit)

    fun nextHours(count: Int = 4): List<HourlyForecast> = hourly.take(count)

    fun toJson(): String = JSONObject().apply {
        put("city", JSONObject().apply {
            put("id", city.id)
            put("name", city.name)
            put("country", city.country)
            put("latitude", city.latitude)
            put("longitude", city.longitude)
            put("admin1", city.admin1)
        })
        put("temperatureC", temperatureC)
        put("feelsLikeC", feelsLikeC)
        put("weatherCode", weatherCode)
        put("isDay", isDay)
        put("windKmh", windKmh)
        put("humidity", humidity)
        put("highC", highC)
        put("lowC", lowC)
        put("updatedAt", updatedAt)
        put("hourly", JSONArray().apply {
            hourly.forEach { hour ->
                put(JSONObject().apply {
                    put("time", hour.time)
                    put("tempC", hour.tempC)
                    put("weatherCode", hour.weatherCode)
                    put("isDay", hour.isDay)
                })
            }
        })
        put("daily", JSONArray().apply {
            daily.forEach { day ->
                put(JSONObject().apply {
                    put("date", day.date)
                    put("weatherCode", day.weatherCode)
                    put("maxC", day.maxC)
                    put("minC", day.minC)
                })
            }
        })
    }.toString()

    companion object {
        fun fromJson(raw: String?): WeatherSnapshot? {
            if (raw.isNullOrBlank()) return null
            return runCatching {
                val root = JSONObject(raw)
                val c = root.getJSONObject("city")
                val city = City(
                    id = c.optString("id"),
                    name = c.optString("name"),
                    country = c.optString("country"),
                    latitude = c.optDouble("latitude", 0.0),
                    longitude = c.optDouble("longitude", 0.0),
                    admin1 = c.optString("admin1"),
                )
                val hourly = mutableListOf<HourlyForecast>()
                root.optJSONArray("hourly")?.let { array ->
                    for (i in 0 until array.length()) {
                        val o = array.optJSONObject(i) ?: continue
                        hourly += HourlyForecast(
                            time = o.optString("time"),
                            tempC = o.optDouble("tempC"),
                            weatherCode = o.optInt("weatherCode"),
                            isDay = o.optBoolean("isDay", true),
                        )
                    }
                }
                val daily = mutableListOf<DailyForecast>()
                root.optJSONArray("daily")?.let { array ->
                    for (i in 0 until array.length()) {
                        val o = array.optJSONObject(i) ?: continue
                        daily += DailyForecast(
                            date = o.optString("date"),
                            weatherCode = o.optInt("weatherCode"),
                            maxC = o.optDouble("maxC"),
                            minC = o.optDouble("minC"),
                        )
                    }
                }
                WeatherSnapshot(
                    city = city,
                    temperatureC = root.optDouble("temperatureC"),
                    feelsLikeC = root.optDouble("feelsLikeC"),
                    weatherCode = root.optInt("weatherCode"),
                    isDay = root.optBoolean("isDay", true),
                    windKmh = root.optDouble("windKmh"),
                    humidity = root.optInt("humidity"),
                    highC = root.optDouble("highC"),
                    lowC = root.optDouble("lowC"),
                    hourly = hourly,
                    daily = daily,
                    updatedAt = root.optLong("updatedAt"),
                )
            }.getOrNull()
        }

        /** Données de démonstration, utilisées uniquement avant la première synchronisation. */
        fun sample(city: City = City.Paris, nowMillis: Long = System.currentTimeMillis()): WeatherSnapshot {
            val base = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US)
            val temps = listOf(17.0, 18.0, 18.5, 17.5, 16.0, 15.0)
            val codes = listOf(2, 2, 3, 3, 61, 2)
            val hourly = List(6) { index ->
                val calendar = base.clone() as Calendar
                calendar.add(Calendar.HOUR_OF_DAY, index + 1)
                HourlyForecast(format.format(calendar.time), temps[index], codes[index], true)
            }
            val daily = List(3) { index ->
                val calendar = base.clone() as Calendar
                calendar.add(Calendar.DAY_OF_YEAR, index)
                DailyForecast(
                    date = format.format(calendar.time).substring(0, 10),
                    weatherCode = listOf(2, 61, 3)[index],
                    maxC = listOf(19.0, 17.0, 18.0)[index],
                    minC = listOf(11.0, 10.0, 11.0)[index],
                )
            }
            return WeatherSnapshot(
                city = city,
                temperatureC = 17.5,
                feelsLikeC = 16.8,
                weatherCode = 2,
                isDay = true,
                windKmh = 12.4,
                humidity = 64,
                highC = 19.0,
                lowC = 11.0,
                hourly = hourly,
                daily = daily,
                updatedAt = nowMillis,
            )
        }
    }
}

fun convertTemperature(celsius: Double, unit: TemperatureUnit): Int =
    (if (unit == TemperatureUnit.CELSIUS) celsius else celsius * 9.0 / 5.0 + 32.0).roundToInt()

fun formatTemperature(celsius: Double, unit: TemperatureUnit): String = "${convertTemperature(celsius, unit)}°"

fun hourLabel(isoTime: String): String {
    val hour = isoTime.substringAfter('T', "").take(2)
    return if (hour.isNotBlank()) "${hour}h" else "--"
}
