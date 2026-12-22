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
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.widjet.app.core.model.QuoteConfig
import com.widjet.app.core.model.WidgetType
import com.widjet.app.data.preferences.WidgetPreferences
import com.widjet.app.data.quotes.QuoteCatalog
import com.widjet.app.widgets.openAppIntent
import com.widjet.app.widgets.widgetColorProviders

class QuoteWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val settings = WidgetPreferences(context).currentSettings()
        val quote = QuoteCatalog.at(settings.quote.index)
        provideContent {
            GlanceTheme(colors = widgetColorProviders(settings.theme)) {
                QuoteContent(context, settings.quote, quote)
            }
        }
    }
}

class QuoteWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = QuoteWidget()
}

@Composable
private fun QuoteContent(
    context: Context,
    config: QuoteConfig,
    quote: com.widjet.app.data.quotes.Quote,
) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(28.dp)
            .background(GlanceTheme.colors.background)
            .clickable(actionStartActivity(openAppIntent(context, WidgetType.QUOTE.key)))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "CITATION",
                style = TextStyle(
                    color = GlanceTheme.colors.primary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
                modifier = GlanceModifier.defaultWeight(),
            )
            Text(
                text = "Autre",
                style = TextStyle(
                    color = GlanceTheme.colors.primary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
                modifier = GlanceModifier
                    .cornerRadius(10.dp)
                    .background(GlanceTheme.colors.primaryContainer)
                    .clickable(actionRunCallback<QuoteNextAction>())
                    .padding(horizontal = 9.dp, vertical = 4.dp),
            )
        }
        Spacer(GlanceModifier.height(8.dp))
        Text(
            text = "« ${quote.text} »",
            style = TextStyle(
                color = GlanceTheme.colors.onSurface,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
            ),
            maxLines = 4,
        )
        if (config.showAuthor) {
            Text(
                text = "— ${quote.author}",
                style = TextStyle(
                    color = GlanceTheme.colors.onSurfaceVariant,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                ),
                maxLines = 1,
                modifier = GlanceModifier.padding(top = 5.dp),
            )
        }
    }
}

class QuoteNextAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: androidx.glance.action.ActionParameters) {
        val prefs = WidgetPreferences(context)
        prefs.updateQuote { config ->
            config.copy(index = (config.index + 1) % QuoteCatalog.all.size)
        }
        runCatching { QuoteWidget().updateAll(context) }
    }
}
