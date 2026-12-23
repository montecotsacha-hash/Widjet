package com.widjet.app.ui.category

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.widjet.app.core.model.KadWidget
import com.widjet.app.core.model.KadrelCatalog
import com.widjet.app.ui.MainViewModel
import com.widjet.app.ui.i18n.LocalStrings

private fun requestPin(context: Context, widget: KadWidget, fallbackMessage: String) {
    val manager = AppWidgetManager.getInstance(context)
    val ok = runCatching {
        manager.requestPinAppWidget(ComponentName(context.packageName, widget.fullReceiver), null, null)
    }.getOrDefault(false)
    if (!ok) Toast.makeText(context, fallbackMessage, Toast.LENGTH_LONG).show()
}

@Composable
fun CategoryScreen(viewModel: MainViewModel, categoryKey: String) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val category = KadrelCatalog.category(categoryKey) ?: return
    val fr = strings.fr

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 6.dp, end = 16.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { viewModel.goBack() }) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.back, tint = MaterialTheme.colorScheme.onSurface)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(category.name(fr), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    text = "${strings.widgetCount(category.count)} · ${category.desc(fr)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Text(
            text = strings.categoryHint,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(category.widgets, key = { it.id }) { widget ->
                WidgetRow(
                    widget = widget,
                    fr = fr,
                    liveLabel = if (widget.engine == "clock") strings.clockLive else null,
                    onPin = { requestPin(context, widget, strings.pinUnsupported) },
                    onConfig = widget.configType?.let { type -> { viewModel.openConfig(type, widget.key) } },
                    configLabel = strings.configure,
                )
            }
        }
    }
}

@Composable
private fun WidgetRow(
    widget: KadWidget,
    fr: Boolean,
    liveLabel: String?,
    onPin: () -> Unit,
    onConfig: (() -> Unit)?,
    configLabel: String,
) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val style = KadrelCatalog.styleByKey[widget.styleKey]
    val meta = listOfNotNull(style?.name(fr), "${widget.cellsW} × ${widget.cellsH}", liveLabel).joinToString(" · ")
    val pinLabel = strings.pin
    val ratio = widget.cellsW.toFloat() / widget.cellsH.toFloat()
    Surface(
        onClick = onPin,
        shape = RoundedCornerShape(24.dp),
        color = colors.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
    ) {
        if (widget.cellsW >= 3) {
            Column(modifier = Modifier.padding(12.dp)) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(72.dp).clip(RoundedCornerShape(16.dp))
                        .background(colors.surfaceContainerHighest).padding(6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(widget.previewRes),
                        contentDescription = widget.label(fr),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(widget.label(fr), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(meta, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    if (onConfig != null) {
                        IconButton(onClick = onConfig, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Rounded.Tune, contentDescription = configLabel, tint = colors.primary, modifier = Modifier.size(20.dp))
                        }
                    }
                    Spacer(Modifier.width(4.dp))
                    FilledTonalButton(onClick = onPin, shape = RoundedCornerShape(50), contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)) {
                        Icon(Icons.Rounded.AddToHomeScreen, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(pinLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                }
            }
        } else {
            val previewHeight = when {
                widget.cellsH >= 2 -> 92.dp
                widget.cellsW == 1 -> 56.dp
                else -> 62.dp
            }
            val previewWidth = (previewHeight.value * ratio).coerceIn(54f, 132f).dp
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(colors.surfaceContainerHighest).padding(4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(widget.previewRes),
                        contentDescription = widget.label(fr),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(width = previewWidth, height = previewHeight),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = widget.label(fr),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        FilledTonalButton(
                            onClick = onPin,
                            shape = RoundedCornerShape(50),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Icon(Icons.Rounded.AddToHomeScreen, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(pinLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        }
                        if (onConfig != null) {
                            IconButton(onClick = onConfig, modifier = Modifier.size(34.dp)) {
                                Icon(Icons.Rounded.Tune, contentDescription = configLabel, tint = colors.primary, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
