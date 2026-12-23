package com.widjet.app.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.widjet.app.core.model.HydrationConfig
import com.widjet.app.core.model.UserSettings
import com.widjet.app.data.calendar.CalendarEvent
import com.widjet.app.data.calendar.CalendarRepository
import com.widjet.app.data.calendar.eventsForDay
import com.widjet.app.data.media.NowPlaying
import com.widjet.app.data.quotes.QuoteCatalog
import com.widjet.app.data.system.SystemSnapshot
import com.widjet.app.data.weather.WeatherSnapshot
import java.time.LocalDate
import java.time.ZoneId

/** Prépare les mêmes données que les widgets réels pour les aperçus vivants de l'application. */
@Composable
fun rememberPreviewPayload(
    settings: UserSettings,
    weather: WeatherSnapshot?,
    events: List<CalendarEvent>,
    hasCalendarPermission: Boolean,
    nowPlaying: NowPlaying?,
    system: SystemSnapshot,
    hydrationToday: HydrationConfig,
): PreviewPayload {
    val today = remember { LocalDate.now() }
    val zone = remember { ZoneId.systemDefault() }
    val sampleEvents = remember { CalendarRepository.sampleEvents(today, zone) }
    val source = if (hasCalendarPermission) events else sampleEvents
    val todayEvents = remember(source, today, zone) { eventsForDay(source, today, zone) }
    val sampleWeather = remember(settings.weather.city.id) { WeatherSnapshot.sample(settings.weather.city) }
    return PreviewPayload(
        weather = weather?.takeIf { it.city.id == settings.weather.city.id } ?: sampleWeather,
        unit = settings.weather.unit,
        today = today,
        events = todayEvents.filter { settings.calendar.showAllDay || !it.allDay },
        nowPlaying = nowPlaying ?: DemoNowPlaying,
        battery = system.battery,
        system = system,
        hydration = hydrationToday,
        quote = QuoteCatalog.at(settings.quote.index),
        note = settings.note,
        dice = settings.dice.value.coerceIn(1, 6),
        monthStartMonday = settings.month.startMonday,
        searchEngine = settings.search.engine.label,
    )
}
