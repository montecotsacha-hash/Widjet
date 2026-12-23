package com.widjet.app.ui.config

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.widjet.app.core.model.UserSettings
import com.widjet.app.core.model.WorldClockCatalog
import com.widjet.app.core.model.WorldClockCity
import com.widjet.app.ui.MainViewModel
import com.widjet.app.ui.i18n.LocalStrings
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// ---------------------------------------------------------------------------------------------
// Horloge mondiale
// ---------------------------------------------------------------------------------------------


@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun WorldClockConfigSection(viewModel: MainViewModel, settings: UserSettings) {
    val strings = LocalStrings.current
    val colors = MaterialTheme.colorScheme
    val fr = strings.fr
    val loc = if (fr) Locale.FRENCH else Locale.ENGLISH
    val cities = settings.worldClock.resolved()
    var pickerSlot by remember { mutableStateOf<Int?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(15_000L)
        }
    }

    PreviewFrame {
        Column(
            modifier = Modifier.fillMaxWidth().padding(6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = strings.cfgWorldClock.uppercase(loc),
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.1.sp),
                color = colors.primary,
            )
            cities.forEach { city ->
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(city.name(fr), style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                        Text(city.country(fr), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    }
                    Text(
                        text = zoneTime(city.zone, "HH:mm", now, loc),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = colors.onSurface,
                    )
                }
            }
        }
    }

    SurfaceCard(title = strings.cfgWorldClockIntro, subtitle = strings.cfgWorldClockDesc) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            cities.forEachIndexed { index, city ->
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = colors.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = strings.cfgCitySlot(index + 1).uppercase(loc),
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                                color = colors.primary,
                            )
                            Text(city.name(fr), style = MaterialTheme.typography.titleSmall, color = colors.onSurface)
                            Text(
                                text = "${city.country(fr)} · ${utcOffsetLabel(city.zone, now)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                        TextButton(onClick = { pickerSlot = index }) { Text(strings.cfgChangeCity) }
                    }
                }
            }
        }
    }

    InfoNote(icon = Icons.Rounded.Info, text = strings.cfgWorldClockNote)

    if (pickerSlot != null) {
        ModalBottomSheet(
            onDismissRequest = { pickerSlot = null },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
            containerColor = colors.surfaceContainerLow,
        ) {
            WorldClockPickerSheet(
                fr = fr,
                selectedIds = cities.map { it.id }.toSet(),
                onDismiss = { pickerSlot = null },
                onPick = { city ->
                    pickerSlot?.let { index -> viewModel.setWorldClockCity(index, city.id) }
                    pickerSlot = null
                },
            )
        }
    }
}

@Composable
private fun WorldClockPickerSheet(
    fr: Boolean,
    selectedIds: Set<String>,
    onDismiss: () -> Unit,
    onPick: (WorldClockCity) -> Unit,
) {
    val strings = LocalStrings.current
    val colors = MaterialTheme.colorScheme
    val loc = if (fr) Locale.FRENCH else Locale.ENGLISH
    var query by rememberSaveable { mutableStateOf("") }
    val results = remember(query, fr) { WorldClockCatalog.search(query, fr) }
    val now = remember { System.currentTimeMillis() }
    LazyColumn(
        modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 10.dp, top = 2.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(strings.cfgPickCity, style = MaterialTheme.typography.titleLarge, color = colors.onSurface)
                    Text(
                        text = strings.cfgWorldClockCount(WorldClockCatalog.cities.size),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = strings.close, tint = colors.onSurface)
                }
            }
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it.take(40) },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp),
                placeholder = { Text(strings.cfgSearchCity) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = strings.cfgClearSearch)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
            )
        }
        if (results.isEmpty()) {
            item {
                Text(
                    text = strings.cfgNoCity,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
                )
            }
        } else {
            items(results, key = { it.id }) { city ->
                val selected = city.id in selectedIds
                PickerRow(
                    label = city.name(fr),
                    subtitle = "${city.country(fr)} · ${utcOffsetLabel(city.zone, now)}" + if (selected) "  ✓" else "",
                    icon = {
                        Text(
                            text = city.name(fr).take(1).uppercase(loc),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = colors.onPrimaryContainer,
                        )
                    },
                    onClick = { onPick(city) },
                )
            }
        }
    }
}

private fun zoneTime(zoneId: String, pattern: String, now: Long, loc: Locale): String =
    SimpleDateFormat(pattern, loc).apply { timeZone = TimeZone.getTimeZone(zoneId) }.format(Date(now))

private fun utcOffsetLabel(zoneId: String, now: Long): String {
    val minutes = TimeZone.getTimeZone(zoneId).getOffset(now) / 60_000
    val sign = if (minutes < 0) "−" else "+"
    val abs = kotlin.math.abs(minutes)
    val h = abs / 60
    val m = abs % 60
    return if (m == 0) "UTC$sign$h" else "UTC$sign$h:${m.toString().padStart(2, '0')}"
}
