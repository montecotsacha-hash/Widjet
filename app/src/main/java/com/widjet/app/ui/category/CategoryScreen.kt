package com.widjet.app.ui.category

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.widjet.app.core.model.KadWidget
import com.widjet.app.core.model.KadrelCatalog
import com.widjet.app.ui.MainViewModel
import com.widjet.app.ui.i18n.LocalStrings

/** Met en avant le premier widget large ou carré, puis range les formats étroits avant les grands formats. */
private fun orderForGrid(list: List<KadWidget>): Pair<KadWidget?, List<KadWidget>> {
    val featured = list.firstOrNull { it.cellsW >= 3 }
        ?: list.firstOrNull { it.cellsW >= 2 && it.cellsH >= 2 }
        ?: list.firstOrNull()
    val rest = list.filter { it.key != featured?.key }
    return featured to (rest.filter { it.cellsW < 3 } + rest.filter { it.cellsW >= 3 })
}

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
    var tab by rememberSaveable(categoryKey) { mutableStateOf(0) }
    val all = category.widgets
    val squares = remember(all) { all.filter { it.cellsW == it.cellsH } }
    val tabs = listOf(strings.tabAll to all, strings.tabSquares to squares)
    val safeTab = if (tab == 1 && squares.isEmpty()) 0 else tab

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        // En-tête : retour rond, titre, sous-titre et bouton d'information.
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 6.dp, top = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                onClick = { viewModel.goBack() },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = strings.back,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.name(fr),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${strings.widgetCount(category.count)} · ${category.desc(fr)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = { Toast.makeText(context, strings.categoryHint, Toast.LENGTH_SHORT).show() }) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = strings.categoryHint,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        // Onglets à soulignement animé : tous les widgets ou seulement les formats carrés.
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            tabs.forEachIndexed { index, (label, list) ->
                val selected = index == safeTab
                val enabled = list.isNotEmpty()
                val indicator by animateFloatAsState(
                    targetValue = if (selected) 0.58f else 0.001f,
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
                    label = "tabIndicator",
                )
                val color by animateColorAsState(
                    targetValue = when {
                        selected -> MaterialTheme.colorScheme.onSurface
                        enabled -> MaterialTheme.colorScheme.onSurfaceVariant
                        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    },
                    animationSpec = tween(220),
                    label = "tabColor",
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = enabled) { tab = index }
                        .padding(top = 10.dp, bottom = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = color,
                        maxLines = 1,
                    )
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(indicator)
                            .height(3.dp)
                            .clip(RoundedCornerShape(50))
                            .background(color),
                    )
                }
            }
        }

        AnimatedContent(
            targetState = safeTab,
            transitionSpec = {
                val forward = targetState > initialState
                (fadeIn(tween(220)) + slideInHorizontally(tween(300)) { full -> if (forward) full / 7 else -full / 7 }) togetherWith
                    (fadeOut(tween(150)) + slideOutHorizontally(tween(220)) { full -> if (forward) -full / 9 else full / 9 })
            },
            label = "categoryTab",
            modifier = Modifier.fillMaxSize(),
        ) { activeTab ->
            val widgets = if (activeTab == 1) squares else all
            if (widgets.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = strings.noResultsTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                val (featured, rest) = remember(widgets) { orderForGrid(widgets) }
                val gridItems = remember(widgets) { listOfNotNull(featured) + rest }
                val gridState = rememberLazyGridState()
                LaunchedEffect(activeTab) { gridState.scrollToItem(0) }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    state = gridState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    itemsIndexed(
                        items = gridItems,
                        key = { _, widget -> widget.id },
                        span = { index, widget ->
                            if (index == 0 || widget.cellsW >= 3) GridItemSpan(maxLineSpan) else GridItemSpan(1)
                        },
                    ) { index, widget ->
                        WidgetCard(
                            widget = widget,
                            fr = fr,
                            featured = index == 0,
                            onPin = { requestPin(context, widget, strings.pinUnsupported) },
                            onConfig = widget.configType?.let { type -> { viewModel.openConfig(type, widget.key) } },
                            configLabel = strings.configure,
                        )
                    }
                }
            }
        }
    }
}

/** Carte façon galerie : aperçu du widget en grand, nom et taille centrés dessous, crayon pour configurer. */
@Composable
private fun WidgetCard(
    widget: KadWidget,
    fr: Boolean,
    featured: Boolean,
    onPin: () -> Unit,
    onConfig: (() -> Unit)?,
    configLabel: String,
) {
    val colors = MaterialTheme.colorScheme
    val wide = featured || widget.cellsW >= 3
    Surface(
        onClick = onPin,
        shape = RoundedCornerShape(if (wide) 28.dp else 24.dp),
        color = colors.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .let { base ->
                        if (wide) base.height(if (featured) 166.dp else 132.dp) else base.aspectRatio(1.12f)
                    }
                    .clip(RoundedCornerShape(if (wide) 22.dp else 18.dp))
                    .background(colors.surfaceContainerHighest),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(widget.previewRes),
                    contentDescription = widget.label(fr),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize().padding(if (wide) 12.dp else 8.dp),
                )
                if (onConfig != null) {
                    Surface(
                        onClick = onConfig,
                        shape = CircleShape,
                        color = colors.surfaceContainerHigh.copy(alpha = 0.94f),
                        modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).size(34.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = configLabel,
                                tint = colors.primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = widget.label(fr),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${widget.cellsW} × ${widget.cellsH}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}
