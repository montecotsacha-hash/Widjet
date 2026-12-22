package com.widjet.app.widgets.shortcuts

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.text.TextAlign
import com.widjet.app.R
import com.widjet.app.core.model.ShortcutsConfig
import com.widjet.app.core.model.WidgetType
import com.widjet.app.data.preferences.WidgetPreferences
import com.widjet.app.data.shortcuts.ResolvedShortcut
import com.widjet.app.data.shortcuts.ShortcutsRepository
import com.widjet.app.widgets.openAppIntent
import com.widjet.app.widgets.widgetColorProviders

class ShortcutsWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val settings = WidgetPreferences(context).currentSettings()
        val resolved = settings.shortcuts.slots.map { ShortcutsRepository.resolve(context, it) }

        provideContent {
            val colors = widgetColorProviders(settings.theme)
            GlanceTheme(colors = colors) {
                ShortcutsWidgetContent(
                    context = context,
                    config = settings.shortcuts,
                    shortcuts = resolved,
                )
            }
        }
    }
}

@Composable
private fun ShortcutsWidgetContent(
    context: Context,
    config: ShortcutsConfig,
    shortcuts: List<ResolvedShortcut>,
) {
    val size = LocalSize.current
    val showHeader = size.height >= 100.dp
    val fallbackIntent = openAppIntent(context, WidgetType.SHORTCUTS.key)

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(28.dp)
            .background(GlanceTheme.colors.background)
            .clickable(actionStartActivity(fallbackIntent))
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        if (showHeader) {
            Row(
                modifier = GlanceModifier.fillMaxWidth().padding(bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = config.title.uppercase(),
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurfaceVariant,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                    modifier = GlanceModifier.defaultWeight(),
                )
                Text(
                    text = "Modifier",
                    style = TextStyle(
                        color = GlanceTheme.colors.primary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                    modifier = GlanceModifier.clickable(actionStartActivity(fallbackIntent)),
                )
            }
        }

        Row(
            modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            for (index in 0 until 4) {
                val shortcut = shortcuts.getOrNull(index) ?: ResolvedShortcut(
                    label = "Raccourci",
                    intent = null,
                    actionIconRes = R.drawable.ic_shortcut_app,
                    appIcon = null,
                )
                val targetIntent = shortcut.intent ?: fallbackIntent
                Column(
                    modifier = GlanceModifier
                        .defaultWeight()
                        .clickable(actionStartActivity(targetIntent))
                        .padding(vertical = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = GlanceModifier
                            .size(46.dp)
                            .cornerRadius(16.dp)
                            .background(GlanceTheme.colors.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        val appIcon = shortcut.appIcon
                        val actionIcon = shortcut.actionIconRes
                        if (appIcon != null) {
                            Image(
                                provider = ImageProvider(appIcon),
                                contentDescription = shortcut.label,
                                contentScale = ContentScale.Fit,
                                modifier = GlanceModifier.size(34.dp),
                            )
                        } else if (actionIcon != null) {
                            Image(
                                provider = ImageProvider(actionIcon),
                                contentDescription = shortcut.label,
                                colorFilter = androidx.glance.ColorFilter.tint(GlanceTheme.colors.onPrimaryContainer),
                                modifier = GlanceModifier.size(24.dp),
                            )
                        }
                    }
                    Spacer(GlanceModifier.size(4.dp))
                    Text(
                        text = shortcut.label,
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
