package com.widjet.app.widgets.extra

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.text.TextAlign
import com.widjet.app.R
import com.widjet.app.core.model.PhotoConfig
import com.widjet.app.core.model.WidgetType
import com.widjet.app.data.preferences.WidgetPreferences
import com.widjet.app.widgets.openAppIntent
import com.widjet.app.widgets.widgetColorProviders

class PhotoWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val settings = WidgetPreferences(context).currentSettings()
        val config = settings.photo
        val bitmap = if (config.uri.isNotBlank()) loadPhoto(context, config.uri) else null
        provideContent {
            GlanceTheme(colors = widgetColorProviders(settings.theme)) {
                PhotoContent(context, config, bitmap)
            }
        }
    }
}

class PhotoWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = PhotoWidget()
}

private fun loadPhoto(context: Context, uriString: String, maxSize: Int = 1200): Bitmap? = runCatching {
    val uri = Uri.parse(uriString)
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    var sample = 1
    while (bounds.outWidth / sample > maxSize || bounds.outHeight / sample > maxSize) sample *= 2
    val options = BitmapFactory.Options().apply { inSampleSize = sample }
    context.contentResolver.openInputStream(uri)
        ?.use { BitmapFactory.decodeStream(it, null, options) }
}.getOrNull()

@Composable
private fun PhotoContent(context: Context, config: PhotoConfig, bitmap: Bitmap?) {
    val openConfig = actionStartActivity(openAppIntent(context, WidgetType.PHOTO.key))
    if (bitmap == null) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .cornerRadius(28.dp)
                .background(GlanceTheme.colors.surfaceVariant)
                .clickable(openConfig)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                provider = ImageProvider(R.drawable.ic_widget_photo),
                contentDescription = "Photo",
                colorFilter = androidx.glance.ColorFilter.tint(GlanceTheme.colors.onSurfaceVariant),
                modifier = GlanceModifier.size(32.dp),
            )
            Spacer(GlanceModifier.height(8.dp))
            Text(
                text = "Choisissez une photo",
                style = TextStyle(
                    color = GlanceTheme.colors.onSurface,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                ),
                maxLines = 1,
                modifier = GlanceModifier.fillMaxWidth(),
            )
            Text(
                text = "Ouvrez Widjet pour en ajouter une.",
                style = TextStyle(
                    color = GlanceTheme.colors.onSurfaceVariant,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                ),
                maxLines = 1,
                modifier = GlanceModifier.fillMaxWidth().padding(top = 3.dp),
            )
        }
        return
    }

    val caption = config.caption.trim()
    val framed = caption.isNotBlank()
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(28.dp)
            .background(GlanceTheme.colors.background)
            .clickable(openConfig)
            .padding(if (framed) 8.dp else 0.dp),
    ) {
        Image(
            provider = ImageProvider(bitmap),
            contentDescription = "Photo",
            contentScale = ContentScale.Crop,
            modifier = GlanceModifier
                .fillMaxWidth()
                .defaultWeight()
                .cornerRadius(if (framed) 20.dp else 28.dp),
        )
        if (framed) {
            Spacer(GlanceModifier.height(5.dp))
            Text(
                text = caption,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurface,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                ),
                maxLines = 1,
                modifier = GlanceModifier.fillMaxWidth().padding(horizontal = 4.dp),
            )
        }
    }
}
