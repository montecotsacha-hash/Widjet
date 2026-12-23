package com.widjet.app.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContactPage
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Photo
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.StickyNote2
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.widjet.app.R
import com.widjet.app.core.model.KadCategory
import com.widjet.app.core.model.KadWidget
import com.widjet.app.core.model.KadrelCatalog
import com.widjet.app.core.model.UserSettings
import com.widjet.app.ui.MainViewModel
import com.widjet.app.ui.components.Wordmark
import com.widjet.app.ui.i18n.LocalStrings

fun categoryIcon(key: String): ImageVector = when (key) {
    "Apps" -> Icons.Rounded.Apps
    "Public" -> Icons.Rounded.Public
    "Widgets" -> Icons.Rounded.Widgets
    "BatteryChargingFull" -> Icons.Rounded.BatteryChargingFull
    "Tag" -> Icons.Rounded.Tag
    "Calculate" -> Icons.Rounded.Calculate
    "CalendarMonth" -> Icons.Rounded.CalendarMonth
    "Schedule" -> Icons.Rounded.Schedule
    "AccessTime" -> Icons.Rounded.AccessTime
    "Alarm" -> Icons.Rounded.Alarm
    "TouchApp" -> Icons.Rounded.TouchApp
    "Explore" -> Icons.Rounded.Explore
    "ContactPage" -> Icons.Rounded.ContactPage
    "Headphones" -> Icons.Rounded.Headphones
    "Watch" -> Icons.Rounded.Watch
    "Visibility" -> Icons.Rounded.Visibility
    "Folder" -> Icons.Rounded.Folder
    "SportsEsports" -> Icons.Rounded.SportsEsports
    "AutoAwesome" -> Icons.Rounded.AutoAwesome
    "MusicNote" -> Icons.Rounded.MusicNote
    "StickyNote2" -> Icons.Rounded.StickyNote2
    "PhoneAndroid" -> Icons.Rounded.PhoneAndroid
    "DirectionsWalk" -> Icons.Rounded.DirectionsWalk
    "Photo" -> Icons.Rounded.Photo
    "Tune" -> Icons.Rounded.Tune
    "VolumeUp" -> Icons.Rounded.VolumeUp
    "Search" -> Icons.Rounded.Search
    "HourglassBottom" -> Icons.Rounded.HourglassBottom
    "WbSunny" -> Icons.Rounded.WbSunny
    else -> Icons.Rounded.Widgets
}

@Composable
fun HomeScreen(viewModel: MainViewModel, settings: UserSettings) {
    val strings = LocalStrings.current
    var query by remember { mutableStateOf("") }
    val q = query.trim().lowercase()
    val filteredCategories = remember(q, strings.fr) {
        if (q.isBlank()) KadrelCatalog.categories
        else KadrelCatalog.categories.filter { c ->
            c.name(strings.fr).lowercase().contains(q) || c.desc(strings.fr).lowercase().contains(q) ||
                c.widgets.any { it.label(strings.fr).lowercase().contains(q) }
        }
    }
    val filteredWidgets = remember(q, strings.fr) {
        if (q.isBlank()) emptyList()
        else KadrelCatalog.allWidgets.filter { it.label(strings.fr).lowercase().contains(q) }.take(60)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 118.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "top") {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Wordmark()
                Spacer(Modifier.weight(1f))
                Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.secondaryContainer) {
                    Text(
                        text = strings.hello,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }
        }
        item(key = "hero") {
            val colors = MaterialTheme.colorScheme
            Box(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))
                    .background(Brush.linearGradient(listOf(colors.primaryContainer, colors.tertiaryContainer, colors.secondaryContainer)))
                    .padding(18.dp),
            ) {
                Column {
                    Surface(shape = RoundedCornerShape(50), color = colors.surface.copy(alpha = 0.7f)) {
                        Text(
                            text = strings.heroBadge,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurface,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = strings.heroTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.onPrimaryContainer,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = strings.heroSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onPrimaryContainer.copy(alpha = 0.82f),
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(R.drawable.preview_kad_002, R.drawable.preview_kad_182, R.drawable.preview_kad_331).forEach { res ->
                            Box(
                                modifier = Modifier.size(64.dp).clip(RoundedCornerShape(16.dp))
                                    .background(colors.surface.copy(alpha = 0.6f)).padding(5.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Image(
                                    painter = painterResource(res),
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }
                    }
                }
            }
        }
        item(key = "search") {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium,
                placeholder = { Text(strings.searchPlaceholder, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) { Icon(Icons.Rounded.Close, contentDescription = null) }
                    }
                },
                shape = RoundedCornerShape(28.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = Color.Transparent,
                ),
            )
        }
        if (q.isBlank()) {
            item(key = "cat_header") {
                Column(modifier = Modifier.padding(top = 6.dp)) {
                    Text(strings.categoriesTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(strings.categoriesSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            items(filteredCategories, key = { it.key }) { category ->
                CategoryRow(category, strings.fr) { viewModel.openCategory(category.key) }
            }
        } else if (filteredWidgets.isEmpty()) {
            item(key = "empty") {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(44.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(10.dp))
                    Text(strings.noResultsTitle, style = MaterialTheme.typography.titleMedium)
                    Text(strings.noResultsSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            item(key = "res_header") {
                Text("${strings.resultsTitle} · ${filteredWidgets.size}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
            }
            items(filteredWidgets, key = { it.key }) { widget ->
                SearchResultRow(widget, strings.fr) {
                    viewModel.openCategory(widget.categoryKey)
                }
            }
        }
    }
}

@Composable
private fun CategoryRow(category: KadCategory, fr: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = colors.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(16.dp)).background(colors.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(categoryIcon(category.iconKey), contentDescription = null, tint = colors.onPrimaryContainer, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.name(fr),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = category.desc(fr),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    Surface(shape = RoundedCornerShape(50), color = colors.secondaryContainer) {
                        Text(
                            text = "${category.count}",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSecondaryContainer,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = colors.onSurfaceVariant)
        }
    }
}

@Composable
private fun SearchResultRow(widget: KadWidget, fr: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(onClick = onClick, shape = RoundedCornerShape(20.dp), color = colors.surfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            val ratio = widget.cellsW.toFloat() / widget.cellsH.toFloat()
            val h = if (widget.cellsH == 1) 44.dp else 68.dp
            val w = (h.value * ratio).coerceIn(40f, 128f).dp
            Image(
                painter = painterResource(widget.previewRes),
                contentDescription = widget.label(fr),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(width = w, height = h),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(widget.label(fr), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    text = KadrelCatalog.category(widget.categoryKey)?.name(fr).orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = colors.onSurfaceVariant)
        }
    }
}
