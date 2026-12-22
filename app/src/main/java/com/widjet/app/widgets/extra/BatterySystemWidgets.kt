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
import androidx.glance.appwidget.LinearProgressIndicator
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
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.widjet.app.core.model.WidgetType
import com.widjet.app.data.preferences.WidgetPreferences
import com.widjet.app.data.system.BatteryInfo
import com.widjet.app.data.system.SystemStats
import com.widjet.app.widgets.openAppIntent
import com.widjet.app.widgets.widgetColorProviders
import java.util.Locale

class BatteryWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val settings = WidgetPreferences(context).currentSettings()
        val battery = SystemStats.battery(context)
        provideContent {
            GlanceTheme(colors = widgetColorProviders(settings.theme)) {
                BatteryContent(context, battery)
            }
        }
    }
}

class BatteryWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = BatteryWidget()
}

@Composable
private fun BatteryContent(context: Context, battery: BatteryInfo) {
    val fraction = (battery.level / 100f).coerceIn(0.04f, 0.96f)
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(28.dp)
            .background(GlanceTheme.colors.background)
            .clickable(actionStartActivity(openAppIntent(context, WidgetType.BATTERY.key)))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "BATTERIE",
            style = TextStyle(
                color = GlanceTheme.colors.onSurfaceVariant,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
            modifier = GlanceModifier.padding(bottom = 4.dp),
        )
        Text(
            text = "${battery.level}%",
            style = TextStyle(
                color = GlanceTheme.colors.onSurface,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
        )
        Spacer(GlanceModifier.height(8.dp))
        LinearProgressIndicator(
            progress = fraction.coerceIn(0f, 1f),
            modifier = GlanceModifier.fillMaxWidth().height(8.dp).cornerRadius(4.dp),
            color = GlanceTheme.colors.primary,
            backgroundColor = GlanceTheme.colors.surfaceVariant,
        )
        Row(
            modifier = GlanceModifier.fillMaxWidth().padding(top = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (battery.isCharging) "En charge" else "Batterie",
                style = TextStyle(
                    color = GlanceTheme.colors.primary,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
                modifier = GlanceModifier.defaultWeight(),
            )
            val temp = battery.temperatureC
            if (temp != null) {
                Text(
                    text = String.format(Locale.FRENCH, "%.1f °C", temp),
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurfaceVariant,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    maxLines = 1,
                )
            }
        }
    }
}

class SystemWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val settings = WidgetPreferences(context).currentSettings()
        val snapshot = SystemStats.read(context)
        provideContent {
            GlanceTheme(colors = widgetColorProviders(settings.theme)) {
                SystemContent(context, snapshot)
            }
        }
    }
}

class SystemWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SystemWidget()
}

@Composable
private fun SystemContent(context: Context, snapshot: com.widjet.app.data.system.SystemSnapshot) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(28.dp)
            .background(GlanceTheme.colors.background)
            .clickable(actionStartActivity(openAppIntent(context, WidgetType.SYSTEM.key)))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "SYSTÈME",
            style = TextStyle(
                color = GlanceTheme.colors.onSurfaceVariant,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
            modifier = GlanceModifier.padding(bottom = 4.dp),
        )
        StatBar(
            label = "Batterie",
            value = "${snapshot.battery.level} %",
            fraction = snapshot.battery.level / 100f,
        )
        StatBar(
            label = "Stockage",
            value = String.format(Locale.FRENCH, "%.1f Go", snapshot.storage.freeGb),
            fraction = snapshot.storage.usedFraction,
        )
        StatBar(
            label = "Mémoire",
            value = String.format(Locale.FRENCH, "%.1f Go", snapshot.memory.freeGb),
            fraction = snapshot.memory.usedFraction,
        )
    }
}

@Composable
private fun StatBar(label: String, value: String, fraction: Float) {
    val filled = fraction.coerceIn(0.04f, 0.96f)
    Column(modifier = GlanceModifier.fillMaxWidth().padding(bottom = 5.dp)) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurfaceVariant,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                ),
                maxLines = 1,
                modifier = GlanceModifier.defaultWeight(),
            )
            Text(
                text = value,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurface,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
        }
        Spacer(GlanceModifier.height(2.dp))
        LinearProgressIndicator(
            progress = filled,
            modifier = GlanceModifier.fillMaxWidth().height(5.dp).cornerRadius(2.5.dp),
            color = GlanceTheme.colors.primary,
            backgroundColor = GlanceTheme.colors.surfaceVariant,
        )
    }
}
