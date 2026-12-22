package com.widjet.app.widgets.calendar

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.currentState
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
import com.widjet.app.core.model.UserSettings
import com.widjet.app.core.model.WidgetType
import com.widjet.app.data.calendar.CalendarEvent
import com.widjet.app.data.calendar.CalendarRepository
import com.widjet.app.data.calendar.eventsForDay
import com.widjet.app.data.preferences.WidgetPreferences
import com.widjet.app.widgets.openAppIntent
import com.widjet.app.widgets.widgetColorProviders
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val CalendarDayOffsetKey = intPreferencesKey("calendar_day_offset")
private val CalendarNavOffsetParam = ActionParameters.Key<Int>("calendar_nav_offset")

class CalendarWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val settings = WidgetPreferences(context).currentSettings()
        val config = settings.calendar
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val start = today.minusDays(14).atStartOfDay(zone).toInstant().toEpochMilli()
        val end = today.plusDays(34).atStartOfDay(zone).toInstant().toEpochMilli()
        val events = CalendarRepository(context)
            .getEventsBetween(start, end)
            .filter { config.showAllDay || !it.allDay }

        provideContent {
            val colors = widgetColorProviders(settings.theme)
            GlanceTheme(colors = colors) {
                CalendarWidgetContent(
                    context = context,
                    settings = settings,
                    events = events,
                )
            }
        }
    }
}

@Composable
private fun CalendarWidgetContent(
    context: Context,
    settings: UserSettings,
    events: List<CalendarEvent>,
) {
    val zone = ZoneId.systemDefault()
    val today = LocalDate.now(zone)
    val offset = currentState<Preferences>()[CalendarDayOffsetKey] ?: 0
    val date = today.plusDays(offset.toLong())
    val dayEvents = eventsForDay(events, date, zone)
    val size = LocalSize.current
    val maxEvents = when {
        size.height >= 162.dp -> 3
        size.height >= 122.dp -> 2
        else -> 1
    }
    val visibleEvents = dayEvents.take(maxEvents)
    val locale = Locale.FRENCH
    val title = when (offset) {
        0 -> "Aujourd'hui"
        1 -> "Demain"
        -1 -> "Hier"
        else -> date.format(DateTimeFormatter.ofPattern("EEE d MMM", locale))
            .replaceFirstChar { it.uppercase(locale) }
    }
    val weekday = date.format(DateTimeFormatter.ofPattern("EEE", locale)).uppercase(locale)
    val month = date.format(DateTimeFormatter.ofPattern("MMM", locale)).uppercase(locale)
    val count = dayEvents.size
    val countLabel = "$count événement${if (count > 1) "s" else ""}"

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(28.dp)
            .background(GlanceTheme.colors.background)
            .clickable(actionStartActivity(openAppIntent(context, WidgetType.CALENDAR.key)))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            Column(
                modifier = GlanceModifier
                    .width(58.dp)
                    .cornerRadius(18.dp)
                    .background(GlanceTheme.colors.primary)
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = weekday,
                    style = TextStyle(color = GlanceTheme.colors.onPrimary, fontSize = 8.sp, fontWeight = FontWeight.Bold),
                    maxLines = 1,
                )
                Text(
                    text = date.dayOfMonth.toString(),
                    style = TextStyle(color = GlanceTheme.colors.onPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold),
                    maxLines = 1,
                )
                Text(
                    text = month,
                    style = TextStyle(color = GlanceTheme.colors.onPrimary, fontSize = 8.sp, fontWeight = FontWeight.Bold),
                    maxLines = 1,
                )
            }

            Spacer(GlanceModifier.width(12.dp))

            Column(modifier = GlanceModifier.defaultWeight()) {
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = GlanceModifier.defaultWeight()) {
                        Text(
                            text = title,
                            style = TextStyle(
                                color = GlanceTheme.colors.onSurface,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            maxLines = 1,
                        )
                        Text(
                            text = countLabel,
                            style = TextStyle(
                                color = GlanceTheme.colors.onSurfaceVariant,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                            ),
                            maxLines = 1,
                            modifier = GlanceModifier.padding(top = 1.dp),
                        )
                    }
                    CalendarNavButton(
                        iconRes = R.drawable.ic_widget_chevron_left,
                        description = "Jour précédent",
                        tint = GlanceTheme.colors.onSurface,
                        background = GlanceTheme.colors.surfaceVariant,
                        targetOffset = offset - 1,
                    )
                    Spacer(GlanceModifier.width(4.dp))
                    CalendarNavButton(
                        iconRes = R.drawable.ic_widget_today,
                        description = "Revenir à aujourd'hui",
                        tint = GlanceTheme.colors.onPrimaryContainer,
                        background = GlanceTheme.colors.primaryContainer,
                        targetOffset = 0,
                    )
                    Spacer(GlanceModifier.width(4.dp))
                    CalendarNavButton(
                        iconRes = R.drawable.ic_widget_chevron_right,
                        description = "Jour suivant",
                        tint = GlanceTheme.colors.onSurface,
                        background = GlanceTheme.colors.surfaceVariant,
                        targetOffset = offset + 1,
                    )
                }

                if (visibleEvents.isEmpty()) {
                    Column(modifier = GlanceModifier.padding(top = 8.dp)) {
                        Text(
                            text = "Journée libre",
                            style = TextStyle(
                                color = GlanceTheme.colors.onSurface,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            maxLines = 1,
                        )
                        Text(
                            text = "Aucun événement prévu.",
                            style = TextStyle(
                                color = GlanceTheme.colors.onSurfaceVariant,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                            ),
                            maxLines = 1,
                            modifier = GlanceModifier.padding(top = 2.dp),
                        )
                    }
                } else {
                    visibleEvents.forEach { event ->
                        CalendarEventRow(event = event, zone = zone)
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarNavButton(
    iconRes: Int,
    description: String,
    tint: ColorProvider,
    background: ColorProvider,
    targetOffset: Int,
) {
    Image(
        provider = ImageProvider(iconRes),
        contentDescription = description,
        colorFilter = androidx.glance.ColorFilter.tint(tint),
        modifier = GlanceModifier
            .size(26.dp)
            .cornerRadius(13.dp)
            .background(background)
            .clickable(actionRunCallback<CalendarNavigateAction>(actionParametersOf(CalendarNavOffsetParam to targetOffset)))
            .padding(5.dp),
    )
}

@Composable
private fun CalendarEventRow(event: CalendarEvent, zone: ZoneId) {
    val timeText = if (event.allDay) {
        "Journée"
    } else {
        Instant.ofEpochMilli(event.begin).atZone(zone).format(DateTimeFormatter.ofPattern("HH:mm"))
    }
    Row(
        modifier = GlanceModifier.fillMaxWidth().padding(top = 7.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = timeText,
            style = TextStyle(
                color = GlanceTheme.colors.primary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
            modifier = GlanceModifier.width(46.dp),
        )
        Column(modifier = GlanceModifier.defaultWeight()) {
            Text(
                text = event.title,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurface,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                ),
                maxLines = 1,
            )
            if (event.location.isNotBlank()) {
                Text(
                    text = event.location,
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurfaceVariant,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Normal,
                    ),
                    maxLines = 1,
                )
            }
        }
    }
}

class CalendarNavigateAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val target = (parameters[CalendarNavOffsetParam] ?: 0).coerceIn(-14, 32)
        updateAppWidgetState(context, glanceId) { prefs ->
            prefs[CalendarDayOffsetKey] = target
        }
        runCatching { CalendarWidget().updateAll(context) }
    }
}
