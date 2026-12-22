package com.widjet.app.data.weather

import androidx.annotation.DrawableRes
import com.widjet.app.R

enum class WeatherCondition(val label: String, @DrawableRes val iconRes: Int) {
    CLEAR("Ensoleillé", R.drawable.weather_sunny),
    PARTLY_CLOUDY("Partiellement nuageux", R.drawable.weather_partly_cloudy),
    CLOUDY("Nuageux", R.drawable.weather_cloudy),
    FOG("Brouillard", R.drawable.weather_fog),
    RAIN("Pluie", R.drawable.weather_rain),
    SNOW("Neige", R.drawable.weather_snow),
    STORM("Orages", R.drawable.weather_storm),
}

fun conditionFor(code: Int): WeatherCondition = when (code) {
    0 -> WeatherCondition.CLEAR
    1, 2 -> WeatherCondition.PARTLY_CLOUDY
    3 -> WeatherCondition.CLOUDY
    45, 48 -> WeatherCondition.FOG
    51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> WeatherCondition.RAIN
    71, 73, 75, 77, 85, 86 -> WeatherCondition.SNOW
    95, 96, 99 -> WeatherCondition.STORM
    else -> WeatherCondition.CLOUDY
}

fun conditionLabel(code: Int, isDay: Boolean): String {
    val condition = conditionFor(code)
    if (isDay) return condition.label
    return when (condition) {
        WeatherCondition.CLEAR -> "Ciel dégagé"
        WeatherCondition.PARTLY_CLOUDY -> "Éclaircies nocturnes"
        else -> condition.label
    }
}

@DrawableRes
fun weatherIconRes(code: Int, isDay: Boolean): Int {
    val condition = conditionFor(code)
    return when {
        !isDay && condition == WeatherCondition.CLEAR -> R.drawable.weather_clear_night
        !isDay && condition == WeatherCondition.PARTLY_CLOUDY -> R.drawable.weather_partly_cloudy_night
        else -> condition.iconRes
    }
}
