package com.widjet.app.widgets.weather

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.widjet.app.R
import com.widjet.app.core.model.TemperatureUnit
import com.widjet.app.core.model.WidgetType
import com.widjet.app.data.preferences.WidgetPreferences
import com.widjet.app.data.weather.WeatherRepository
import com.widjet.app.data.weather.WeatherSnapshot
import com.widjet.app.data.weather.conditionLabel
import com.widjet.app.data.weather.formatTemperature
import com.widjet.app.data.weather.hourLabel
import com.widjet.app.data.weather.weatherIconRes
import com.widjet.app.widgets.openAppIntent
import com.widjet.app.widgets.widgetColorProviders

class WeatherWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val prefs = WidgetPreferences(context)
        val settings = prefs.currentSettings()
        val cached = prefs.loadWeatherSnapshot()?.takeIf { it.city.id == settings.weather.city.id }
        val snapshot = cached ?: WeatherSnapshot.sample(settings.weather.city)
        val isSample = cached == null

        provideContent {
            val colors = widgetColorProviders(settings.theme)
            GlanceTheme(colors = colors) {
                WeatherWidgetContent(
                    context = context,
                    weather = snapshot,
                    unit = settings.weather.unit,
                    isSample = isSample,
                )
            }
        }
    }
}

@Composable
private fun WeatherWidgetContent(
    context: Context,
    weather: WeatherSnapshot,
    unit: TemperatureUnit,
    isSample: Boolean,
) {
    val size = LocalSize.current
    val compact = size.height < 122.dp
    val white = ColorProvider(Color.White)
    val whiteSoft = ColorProvider(Color.White.copy(alpha = 0.86f))
    val whiteBadge = ColorProvider(Color.White.copy(alpha = 0.18f))
    val whiteChip = ColorProvider(Color.White.copy(alpha = 0.14f))

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(28.dp)
            .background(imageProvider = ImageProvider(R.drawable.widget_bg_weather))
            .clickable(actionStartActivity(openAppIntent(context, WidgetType.WEATHER.key)))
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = GlanceModifier.defaultWeight()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = weather.city.name.uppercase(),
                        style = TextStyle(color = white, fontSize = 11.sp, fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        modifier = GlanceModifier.defaultWeight(),
                    )
                    if (isSample) {
                        Text(
                            text = "APERÇU",
                            style = TextStyle(color = whiteSoft, fontSize = 8.sp, fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            modifier = GlanceModifier.padding(end = 6.dp),
                        )
                    }
                }
                Text(
                    text = formatTemperature(weather.temperatureC, unit),
                    style = TextStyle(
                        color = white,
                        fontSize = if (compact) 34.sp else 40.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                    modifier = GlanceModifier.padding(top = 1.dp),
                )
                Text(
                    text = "${conditionLabel(weather.weatherCode, weather.isDay)} · Ressenti ${formatTemperature(weather.feelsLikeC, unit)}",
                    style = TextStyle(color = whiteSoft, fontSize = 12.sp, fontWeight = FontWeight.Medium),
                    maxLines = 1,
                    modifier = GlanceModifier.padding(top = 1.dp),
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = GlanceModifier.padding(top = 3.dp),
                ) {
                    Text(
                        text = "Max ${formatTemperature(weather.highC, unit)}",
                        style = TextStyle(color = white, fontSize = 11.sp, fontWeight = FontWeight.Medium),
                        maxLines = 1,
                    )
                    Text(
                        text = "  ·  Min ${formatTemperature(weather.lowC, unit)}",
                        style = TextStyle(color = whiteSoft, fontSize = 11.sp, fontWeight = FontWeight.Medium),
                        maxLines = 1,
                    )
                }
            }

            Image(
                provider = ImageProvider(weatherIconRes(weather.weatherCode, weather.isDay)),
                contentDescription = conditionLabel(weather.weatherCode, weather.isDay),
                modifier = GlanceModifier.size(if (compact) 66.dp else 80.dp),
            )

            Image(
                provider = ImageProvider(R.drawable.ic_widget_refresh),
                contentDescription = "Actualiser la météo",
                colorFilter = androidx.glance.ColorFilter.tint(white),
                modifier = GlanceModifier
                    .size(28.dp)
                    .cornerRadius(14.dp)
                    .background(whiteBadge)
                    .clickable(actionRunCallback<RefreshWeatherAction>())
                    .padding(6.dp),
            )
        }

        if (!compact && weather.hourly.isNotEmpty()) {
            Spacer(GlanceModifier.height(8.dp))
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .cornerRadius(14.dp)
                    .background(whiteChip)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                weather.nextHours(4).forEach { hour ->
                    Column(
                        modifier = GlanceModifier.defaultWeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = hourLabel(hour.time),
                            style = TextStyle(color = whiteSoft, fontSize = 10.sp, fontWeight = FontWeight.Medium),
                            maxLines = 1,
                        )
                        Text(
                            text = formatTemperature(hour.tempC, unit),
                            style = TextStyle(color = white, fontSize = 13.sp, fontWeight = FontWeight.Bold),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

class RefreshWeatherAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        WeatherRepository(context).refresh(force = true)
        runCatching { WeatherWidget().updateAll(context) }
    }
}
