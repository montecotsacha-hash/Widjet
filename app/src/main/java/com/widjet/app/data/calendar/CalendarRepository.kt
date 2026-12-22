package com.widjet.app.data.calendar

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract
import androidx.core.content.ContextCompat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

data class CalendarEvent(
    val id: Long,
    val title: String,
    val begin: Long,
    val end: Long,
    val allDay: Boolean,
    val location: String,
)

fun CalendarEvent.startDate(zone: ZoneId): LocalDate =
    Instant.ofEpochMilli(begin).atZone(if (allDay) ZoneOffset.UTC else zone).toLocalDate()

fun CalendarEvent.endDate(zone: ZoneId): LocalDate {
    if (allDay) return startDate(zone)
    val lastMoment = (end - 1).coerceAtLeast(begin)
    return Instant.ofEpochMilli(lastMoment).atZone(zone).toLocalDate()
}

fun eventsForDay(events: List<CalendarEvent>, day: LocalDate, zone: ZoneId): List<CalendarEvent> =
    events.filter { event ->
        val start = event.startDate(zone)
        val end = event.endDate(zone)
        !start.isAfter(day) && !end.isBefore(day)
    }.sortedWith(compareBy<CalendarEvent> { !it.allDay }.thenBy { it.begin })

class CalendarRepository(context: Context) {
    private val appContext = context.applicationContext

    fun hasPermission(): Boolean = ContextCompat.checkSelfPermission(
        appContext,
        Manifest.permission.READ_CALENDAR,
    ) == PackageManager.PERMISSION_GRANTED

    fun getEventsBetween(startMillis: Long, endMillis: Long): List<CalendarEvent> {
        if (!hasPermission()) return emptyList()
        return runCatching {
            val uri = CalendarContract.Instances.CONTENT_URI.buildUpon()
                .appendPath(startMillis.toString())
                .appendPath(endMillis.toString())
                .build()
            val projection = arrayOf(
                CalendarContract.Instances.EVENT_ID,
                CalendarContract.Instances.TITLE,
                CalendarContract.Instances.BEGIN,
                CalendarContract.Instances.END,
                CalendarContract.Instances.ALL_DAY,
                CalendarContract.Instances.EVENT_LOCATION,
            )
            val events = mutableListOf<CalendarEvent>()
            appContext.contentResolver.query(
                uri,
                projection,
                null,
                null,
                "${CalendarContract.Instances.BEGIN} ASC",
            )?.use { cursor ->
                val idIndex = cursor.getColumnIndexOrThrow(CalendarContract.Instances.EVENT_ID)
                val titleIndex = cursor.getColumnIndexOrThrow(CalendarContract.Instances.TITLE)
                val beginIndex = cursor.getColumnIndexOrThrow(CalendarContract.Instances.BEGIN)
                val endIndex = cursor.getColumnIndexOrThrow(CalendarContract.Instances.END)
                val allDayIndex = cursor.getColumnIndexOrThrow(CalendarContract.Instances.ALL_DAY)
                val locationIndex = cursor.getColumnIndexOrThrow(CalendarContract.Instances.EVENT_LOCATION)
                while (cursor.moveToNext() && events.size < 160) {
                    val begin = cursor.getLong(beginIndex)
                    val end = cursor.getLong(endIndex).takeIf { it > begin } ?: (begin + 3_600_000L)
                    events += CalendarEvent(
                        id = cursor.getLong(idIndex),
                        title = cursor.getString(titleIndex)?.trim().orEmpty().ifBlank { "Événement" },
                        begin = begin,
                        end = end,
                        allDay = cursor.getInt(allDayIndex) == 1,
                        location = cursor.getString(locationIndex)?.trim().orEmpty(),
                    )
                }
            }
            events
        }.getOrDefault(emptyList())
    }

    fun upcomingPreview(daysAhead: Int): List<CalendarEvent> {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val days = daysAhead.coerceIn(1, 14)
        val start = today.atStartOfDay(zone).toInstant().toEpochMilli()
        val end = today.plusDays(days.toLong() + 1).atStartOfDay(zone).toInstant().toEpochMilli()
        val all = getEventsBetween(start, end)
        return (0 until days).flatMap { offset -> eventsForDay(all, today.plusDays(offset.toLong()), zone) }
            .distinctBy { it.id to it.begin }
            .take(12)
    }

    companion object {
        fun sampleEvents(
            today: LocalDate = LocalDate.now(),
            zone: ZoneId = ZoneId.systemDefault(),
        ): List<CalendarEvent> {
            fun at(hour: Int, minute: Int): Long =
                today.atTime(hour, minute).atZone(zone).toInstant().toEpochMilli()

            return listOf(
                CalendarEvent(1, "Revue de produit", at(9, 0), at(10, 0), false, "Salle Atlas"),
                CalendarEvent(2, "Déjeuner d'équipe", at(12, 30), at(13, 30), false, "Cantine"),
                CalendarEvent(3, "Course du soir", at(18, 30), at(19, 30), false, "Parc"),
            )
        }
    }
}
