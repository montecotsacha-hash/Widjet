package com.widjet.app.widgets.music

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
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.widjet.app.R
import com.widjet.app.core.model.MusicConfig
import com.widjet.app.core.model.WidgetType
import com.widjet.app.data.media.MediaRepository
import com.widjet.app.data.media.NowPlaying
import com.widjet.app.data.preferences.WidgetPreferences
import com.widjet.app.widgets.openAppIntent
import com.widjet.app.widgets.widgetColorProviders

private val MediaActionParam = ActionParameters.Key<String>("media_action")

class MusicWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val settings = WidgetPreferences(context).currentSettings()
        val nowPlaying = MediaRepository.readNowPlaying(context)

        provideContent {
            val colors = widgetColorProviders(settings.theme)
            GlanceTheme(colors = colors) {
                MusicWidgetContent(
                    context = context,
                    config = settings.music,
                    nowPlaying = nowPlaying,
                )
            }
        }
    }
}

@Composable
private fun MusicWidgetContent(
    context: Context,
    config: MusicConfig,
    nowPlaying: NowPlaying?,
) {
    val size = LocalSize.current
    val compact = size.height < 112.dp
    val title = nowPlaying?.title ?: "Aucune lecture"
    val artist = nowPlaying?.artist ?: "Lancez votre musique"

    Row(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(28.dp)
            .background(GlanceTheme.colors.background)
            .clickable(actionStartActivity(openAppIntent(context, WidgetType.MUSIC.key)))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (config.showAlbumArt) {
            Box(
                modifier = GlanceModifier
                    .size(82.dp)
                    .cornerRadius(20.dp)
                    .background(imageProvider = ImageProvider(R.drawable.widget_bg_album)),
                contentAlignment = Alignment.Center,
            ) {
                val artwork = nowPlaying?.artwork
                if (artwork != null) {
                    Image(
                        provider = ImageProvider(artwork),
                        contentDescription = "Pochette de $title",
                        contentScale = ContentScale.Crop,
                        modifier = GlanceModifier.size(82.dp).cornerRadius(20.dp),
                    )
                } else {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_music),
                        contentDescription = "Pochette générique",
                        modifier = GlanceModifier.size(34.dp),
                    )
                }
            }
            Spacer(GlanceModifier.width(12.dp))
        }

        Column(modifier = GlanceModifier.defaultWeight()) {
            if (!compact) {
                Text(
                    text = config.title.uppercase(),
                    style = TextStyle(
                        color = GlanceTheme.colors.primary,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                    modifier = GlanceModifier.padding(bottom = 1.dp),
                )
            }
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
                text = artist,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurfaceVariant,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                ),
                maxLines = 1,
            )
            Spacer(GlanceModifier.height(if (compact) 3.dp else 5.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    provider = ImageProvider(R.drawable.ic_widget_previous),
                    contentDescription = "Morceau précédent",
                    colorFilter = androidx.glance.ColorFilter.tint(GlanceTheme.colors.onSurfaceVariant),
                    modifier = GlanceModifier
                        .size(28.dp)
                        .cornerRadius(14.dp)
                        .clickable(actionRunCallback<MediaActionCallback>(actionParametersOf(MediaActionParam to "previous")))
                        .padding(3.dp),
                )
                Spacer(GlanceModifier.width(6.dp))
                Box(
                    modifier = GlanceModifier
                        .size(34.dp)
                        .cornerRadius(17.dp)
                        .background(GlanceTheme.colors.primary)
                        .clickable(actionRunCallback<MediaActionCallback>(actionParametersOf(MediaActionParam to "toggle")))
                        .padding(8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        provider = ImageProvider(
                            if (nowPlaying?.isPlaying == true) R.drawable.ic_widget_pause else R.drawable.ic_widget_play
                        ),
                        contentDescription = if (nowPlaying?.isPlaying == true) "Mettre en pause" else "Lire",
                        colorFilter = androidx.glance.ColorFilter.tint(GlanceTheme.colors.onPrimary),
                        modifier = GlanceModifier.size(18.dp),
                    )
                }
                Spacer(GlanceModifier.width(6.dp))
                Image(
                    provider = ImageProvider(R.drawable.ic_widget_next),
                    contentDescription = "Morceau suivant",
                    colorFilter = androidx.glance.ColorFilter.tint(GlanceTheme.colors.onSurfaceVariant),
                    modifier = GlanceModifier
                        .size(28.dp)
                        .cornerRadius(14.dp)
                        .clickable(actionRunCallback<MediaActionCallback>(actionParametersOf(MediaActionParam to "next")))
                        .padding(3.dp),
                )
            }
        }
    }
}

class MediaActionCallback : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val action = parameters[MediaActionParam] ?: return
        val controlled = MediaRepository.control(context, action)
        if (!controlled) {
            // Aucun lecteur actif : on ouvre l'application pour guider l'utilisateur.
            runCatching { context.startActivity(openAppIntent(context, WidgetType.MUSIC.key)) }
        }
        runCatching { MusicWidget().updateAll(context) }
    }
}
