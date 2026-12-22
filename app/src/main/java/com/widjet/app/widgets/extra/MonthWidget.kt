package com.widjet.app.widgets.extra

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import com.widjet.app.core.model.MonthConfig
import com.widjet.app.core.model.WidgetType
import com.widjet.app.data.preferences.WidgetPreferences
import com.widjet.app.widgets.openAppIntent
import com.widjet.app.widgets.widgetColorProviders
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private data class MonthGrid(
    val title: String,
    val weekdays: List<String>,
    val weeks: List<List<Int?>>,
    val today: Int,
)

class MonthWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val settings = WidgetPreferences(context).currentSettings()
        val grid = buildMonthGrid(settings.month)
        provideContent {
            GlanceTheme(colors = widgetColorProviders(settings.theme)) {
                MonthContent(context, grid)
            }
        }
    }
}

class MonthWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = MonthWidget()
}

private fun buildMonthGrid(config: MonthConfig): MonthGrid {
    val locale = Locale.FRENCH
    val today = LocalDate.now()
    val first = today.withDayOfMonth(1)
    val leading = if (config.startMonday) {
        (first.dayOfWeek.value - DayOfWeek.MONDAY.value + 7) % 7
    } else {
        first.dayOfWeek.value % 7
    }
    val cells = mutableListOf<Int?>()
    repeat(leading) { cells += null }
    for (day in 1..today.lengthOfMonth()) cells += day
    while (cells.size % 7 != 0) cells += null
    val weekdays = if (config.startMonday) {
        listOf("L", "M", "M", "J", "V", "S", "D")
    } else {
        listOf("D", "L", "M", "M", "J", "V", "S")
    }
    val title = first.format(DateTimeFormatter.ofPattern("MMMM yyyy", locale))
        .replaceFirstChar { it.uppercase(locale) }
    return MonthGrid(
        title = title,
        weekdays = weekdays,
        weeks = cells.chunked(7),
        today = today.dayOfMonth,
    )
}

@Composable
private fun MonthContent(context: Context, grid: MonthGrid) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(28.dp)
            .background(GlanceTheme.colors.background)
            .clickable(actionStartActivity(openAppIntent(context, WidgetType.MONTH.key)))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = grid.title.uppercase(Locale.FRENCH),
            style = TextStyle(
                color = GlanceTheme.colors.onSurface,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            ),
            maxLines = 1,
            modifier = GlanceModifier.fillMaxWidth(),
        )
        Spacer(GlanceModifier.height(4.dp))
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            grid.weekdays.forEach { label ->
                Text(
                    text = label,
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurfaceVariant,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    ),
                    maxLines = 1,
                    modifier = GlanceModifier.defaultWeight(),
                )
            }
        }
        Spacer(GlanceModifier.height(2.dp))
        grid.weeks.forEach { week ->
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                week.forEach { day ->
                    if (day == null) {
                        Spacer(modifier = GlanceModifier.defaultWeight().height(21.dp))
                    } else if (day == grid.today) {
                        Box(
                            modifier = GlanceModifier
                                .defaultWeight()
                                .height(21.dp)
                                .cornerRadius(10.5.dp)
                                .background(GlanceTheme.colors.primary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = day.toString(),
                                style = TextStyle(
                                    color = GlanceTheme.colors.onPrimary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                ),
                                maxLines = 1,
                            )
                        }
                    } else {
                        Box(
                            modifier = GlanceModifier.defaultWeight().height(21.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = day.toString(),
                                style = TextStyle(
                                    color = GlanceTheme.colors.onSurface,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = TextAlign.Center,
                                ),
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}
