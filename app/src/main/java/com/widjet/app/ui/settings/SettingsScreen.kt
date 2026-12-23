package com.widjet.app.ui.settings

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.widjet.app.BuildConfig
import com.widjet.app.core.model.AppLanguage
import com.widjet.app.core.model.ThemeMode
import com.widjet.app.core.model.UserSettings
import com.widjet.app.data.update.UpdateUiState
import com.widjet.app.ui.MainViewModel
import com.widjet.app.ui.components.BrandMark
import com.widjet.app.ui.i18n.LocalStrings
import com.widjet.app.widgets.catalog.CatalogIntents

@Composable
private fun SettingsCard(title: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = colors.primary,
            modifier = Modifier.padding(start = 8.dp, bottom = 8.dp),
        )
        Surface(shape = RoundedCornerShape(24.dp), color = colors.surfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth().padding(6.dp)) { content() }
        }
    }
}

@Composable
private fun IconBadge(icon: ImageVector, tint: androidx.compose.ui.graphics.Color, container: androidx.compose.ui.graphics.Color) {
    Box(
        modifier = Modifier.size(40.dp).clip(RoundedCornerShape(14.dp)).background(container),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun PermissionRow(
    icon: ImageVector,
    title: String,
    granted: Boolean,
    strings: com.widjet.app.ui.i18n.AppStrings,
    onOpen: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        IconBadge(icon, colors.onPrimaryContainer, colors.primaryContainer)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(
                text = if (granted) strings.permGranted else strings.permMissing,
                style = MaterialTheme.typography.bodySmall,
                color = if (granted) colors.primary else colors.error,
                fontWeight = FontWeight.Medium,
            )
        }
        if (!granted) {
            TextButton(onClick = onOpen) { Text(strings.open) }
        }
    }
}

@Composable
fun SettingsScreen(viewModel: MainViewModel, settings: UserSettings) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme

    val hasCalendar by viewModel.hasCalendarPermission.collectAsState()
    val hasContacts by viewModel.hasContactsPermission.collectAsState()
    val hasUsage by viewModel.hasUsageAccess.collectAsState()
    val hasMedia by viewModel.hasMediaAccess.collectAsState()
    val hasActivity by viewModel.hasActivityPermission.collectAsState()
    val updateState by viewModel.updateState.collectAsState()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.refreshAccessStates()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val calendarLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        viewModel.onCalendarPermissionResult(granted)
    }
    val contactsLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { viewModel.refreshAccessStates() }
    val activityLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { viewModel.refreshAccessStates() }

    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 118.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "title") {
            Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                Text(strings.settingsTitle, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text(strings.settingsSubtitle, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
            }
        }

        // Langue
        item(key = "language") {
            SettingsCard(strings.sectionLanguage) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Rounded.Language, colors.onSecondaryContainer, colors.secondaryContainer)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.languageLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(strings.languageDesc, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    }
                }
                AppLanguage.values().forEach { language ->
                    val selected = settings.language == language
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                            .background(if (selected) colors.secondaryContainer else colors.surfaceContainerLow)
                            .clickable { viewModel.setLanguage(language) }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = selected, onClick = { viewModel.setLanguage(language) })
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (language == AppLanguage.FR) strings.french else strings.english,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) colors.onSecondaryContainer else colors.onSurface,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                }
            }
        }

        // Apparence
        item(key = "appearance") {
            SettingsCard(strings.sectionAppearance) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Rounded.Palette, colors.onTertiaryContainer, colors.tertiaryContainer)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.dynamicColor, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) strings.dynamicColorDesc else strings.dynamicUnsupported,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = settings.theme.useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
                        onCheckedChange = { viewModel.setDynamicColor(it) },
                        enabled = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
                    )
                }
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(strings.themeMode, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 4.dp))
                    Spacer(Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        ThemeMode.SYSTEM to strings.modeSystem,
                        ThemeMode.LIGHT to strings.modeLight,
                        ThemeMode.DARK to strings.modeDark,
                    ).forEach { (mode, label) ->
                        val selected = settings.theme.mode == mode
                        Surface(
                            onClick = { viewModel.setThemeMode(mode) },
                            shape = RoundedCornerShape(50),
                            color = if (selected) colors.primaryContainer else colors.surfaceContainerHighest,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                text = label,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 9.dp),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
                                maxLines = 1,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            )
                        }
                    }
                }
            }
        }

        // Widgets
        item(key = "widgets") {
            SettingsCard(strings.sectionWidgets) {
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable {
                        viewModel.resetCounters()
                        Toast.makeText(context, strings.resetDone, Toast.LENGTH_SHORT).show()
                    }.padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconBadge(Icons.Rounded.RestartAlt, colors.onPrimaryContainer, colors.primaryContainer)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.resetCounters, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(strings.resetCountersDesc, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    }
                }
            }
        }

        // Autorisations
        item(key = "permissions") {
            SettingsCard(strings.sectionPermissions) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 2.dp)) {
                    Text(strings.permissionsDesc, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                }
                PermissionRow(Icons.Rounded.CalendarMonth, strings.permCalendar, hasCalendar, strings) { calendarLauncher.launch(Manifest.permission.READ_CALENDAR) }
                PermissionRow(Icons.Rounded.Contacts, strings.permContacts, hasContacts, strings) { contactsLauncher.launch(Manifest.permission.READ_CONTACTS) }
                PermissionRow(Icons.Rounded.DirectionsWalk, strings.permActivity, hasActivity, strings) {
                    if (Build.VERSION.SDK_INT >= 29) activityLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION) else viewModel.refreshAccessStates()
                }
                PermissionRow(Icons.Rounded.HourglassBottom, strings.permUsage, hasUsage, strings) {
                    runCatching { context.startActivity(CatalogIntents.usageAccess()) }
                }
                PermissionRow(Icons.Rounded.Notifications, strings.permNotifications, hasMedia, strings) {
                    runCatching { context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                }
            }
        }

        // Mises à jour
        item(key = "updates") {
            SettingsCard(strings.sectionUpdates) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Rounded.SystemUpdate, colors.onSecondaryContainer, colors.secondaryContainer)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${strings.versionLabel} ${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        when (updateState) {
                            is UpdateUiState.Checking -> Text(strings.checking, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                            is UpdateUiState.UpToDate -> Text(strings.upToDate, style = MaterialTheme.typography.bodySmall, color = colors.primary)
                            is UpdateUiState.Error -> Text(strings.checkFailed, style = MaterialTheme.typography.bodySmall, color = colors.error)
                            is UpdateUiState.Available -> Text(strings.updateAvailable, style = MaterialTheme.typography.bodySmall, color = colors.primary)
                            else -> Text(strings.checkUpdates, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        }
                    }
                }
                Box(modifier = Modifier.fillMaxWidth().padding(start = 10.dp, end = 10.dp, bottom = 8.dp), contentAlignment = Alignment.CenterEnd) {
                    Button(
                        onClick = { viewModel.checkForUpdates(manual = true) },
                        shape = RoundedCornerShape(50),
                        enabled = updateState !is UpdateUiState.Checking && updateState !is UpdateUiState.Downloading && updateState !is UpdateUiState.Installing,
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(strings.checkShort, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // À propos
        item(key = "about") {
            SettingsCard(strings.sectionAbout) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    BrandMark(modifier = Modifier.size(56.dp))
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Kadrel", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(strings.aboutText, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${strings.versionLabel} ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primary,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
}
