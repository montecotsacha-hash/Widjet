package com.widjet.app.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.widjet.app.BuildConfig
import com.widjet.app.core.model.ThemeMode
import com.widjet.app.core.model.UserSettings
import com.widjet.app.data.update.UpdateUiState
import com.widjet.app.ui.MainViewModel
import com.widjet.app.ui.components.BrandMark
import com.widjet.app.ui.components.Eyebrow
import com.widjet.app.ui.components.Hairline
import com.widjet.app.ui.components.Reveal
import com.widjet.app.ui.components.TabTitle
import com.widjet.app.ui.theme.InstrumentSerif
import com.widjet.app.ui.theme.WidjetShapes

@Composable
fun SettingsScreen(viewModel: MainViewModel, settings: UserSettings) {
    val colors = MaterialTheme.colorScheme
    val updateState by viewModel.updateState.collectAsState()

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().statusBarsPadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "header") {
                TabTitle(
                    eyebrow = "Widjet / Paramètres",
                    title = "Réglages",
                    subtitle = "Apparence, guide, autorisations et mises à jour.",
                    modifier = Modifier.padding(bottom = 6.dp),
                )
            }
            item(key = "appearance-label") {
                SectionLabel(number = "01", title = "Apparence")
            }
            item(key = "appearance") {
                Reveal(index = 0) {
                    AppearanceCard(themeMode = settings.theme.mode, onMode = viewModel::setThemeMode)
                }
            }
            item(key = "guide-label") {
                SectionLabel(number = "02", title = "Guide")
            }
            item(key = "steps") {
                Reveal(index = 1) {
                    Surface(
                        shape = WidjetShapes.Card,
                        color = colors.surfaceContainerLow,
                        border = BorderStroke(1.dp, colors.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            GuideStep("01", "Choisissez une catégorie", "Météo, agenda, musique, essentiels ou personnel.")
                            GuideStep("02", "Choisissez votre widget", "Un essentiel à configurer, ou une variante à ajouter d'un toucher.")
                            GuideStep("03", "Posez-le sur l'accueil", "Confirmez l'ajout : le widget affiche vos données réelles.")
                        }
                    }
                }
            }
            item(key = "permissions") {
                Reveal(index = 2) {
                    PermissionsCard()
                }
            }
            item(key = "updates-label") {
                SectionLabel(number = "03", title = "Mises à jour")
            }
            item(key = "updates") {
                Reveal(index = 3) {
                    UpdatesCard(
                        state = updateState,
                        onCheck = { viewModel.checkForUpdates(manual = true) },
                    )
                }
            }
            item(key = "about") {
                Reveal(index = 4) {
                    AboutCard()
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(number: String, title: String) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 10.dp, start = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = number,
            style = MaterialTheme.typography.labelSmall,
            color = colors.primary,
        )
        Spacer(Modifier.width(10.dp))
        Eyebrow(title, color = colors.onSurface)
        Spacer(Modifier.width(10.dp))
        Hairline(modifier = Modifier.weight(1f))
    }
}

@Composable
private fun AppearanceCard(themeMode: ThemeMode, onMode: (ThemeMode) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = WidjetShapes.Card,
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(18.dp)) {
            Text(
                text = "Mode d'affichage",
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(colors.surfaceContainerHigh)
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                ThemeMode.entries.forEach { mode ->
                    val selected = themeMode == mode
                    Surface(
                        onClick = { onMode(mode) },
                        shape = RoundedCornerShape(4.dp),
                        color = if (selected) colors.onSurface else Color.Transparent,
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 11.dp, horizontal = 2.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = mode.label,
                                color = if (selected) colors.surface else colors.onSurfaceVariant,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                ),
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Text(
                text = "Cobalt, encre et citron",
                style = MaterialTheme.typography.titleSmall,
                color = colors.onSurface,
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    Color(0xFF2B3BFF),
                    Color(0xFF101012),
                    Color(0xFFC8F53C),
                    Color(0xFFF5F5F2),
                ).forEach { swatch ->
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(swatch)
                            .border(1.dp, colors.outlineVariant, RoundedCornerShape(2.dp)),
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Une grille nette, des titres serif et un cobalt électrique : la même identité dans l'application et dans les widgets.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun GuideStep(number: String, title: String, text: String) {
    val colors = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.Top) {
        Text(
            text = number,
            style = MaterialTheme.typography.labelMedium,
            color = colors.primary,
            modifier = Modifier.width(28.dp).padding(top = 2.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = colors.onSurface,
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }
}

@Composable
private fun PermissionsCard() {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = WidjetShapes.Card,
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(18.dp)) {
            Text(
                text = "Autorisations",
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
            )
            Text(
                text = "Elles servent seulement aux widgets concernés.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp, bottom = 14.dp),
            )
            PermissionRow(Icons.Rounded.CalendarMonth, "Calendrier", "Vos prochains rendez-vous pour l'agenda.")
            Spacer(Modifier.height(12.dp))
            PermissionRow(Icons.Rounded.Notifications, "Notifications", "Piloter la musique depuis le widget Musique.")
            Spacer(Modifier.height(12.dp))
            PermissionRow(Icons.Rounded.Language, "Internet", "La météo réelle et les pochettes.")
            Spacer(Modifier.height(12.dp))
            PermissionRow(Icons.Rounded.InstallMobile, "Installer des applications inconnues", "Pour les mises à jour téléchargées depuis Widjet.")
        }
    }
}

@Composable
private fun PermissionRow(icon: ImageVector, title: String, text: String) {
    val colors = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(colors.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.onSurface,
                modifier = Modifier.size(16.dp),
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = colors.onSurface,
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(top = 1.dp),
            )
        }
    }
}

@Composable
private fun UpdatesCard(state: UpdateUiState, onCheck: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val busy = state is UpdateUiState.Checking || state is UpdateUiState.Downloading || state is UpdateUiState.Installing
    val status = when (state) {
        is UpdateUiState.Checking -> "Recherche en cours…"
        is UpdateUiState.UpToDate -> "Vous avez la dernière version."
        is UpdateUiState.Available -> "La version ${state.info.versionName} est disponible sur GitHub."
        is UpdateUiState.Downloading -> "Téléchargement de la version ${state.info.versionName}…"
        is UpdateUiState.Installing -> "Installation en cours…"
        is UpdateUiState.NeedsPermission -> "Autorisation d'installation à accorder."
        is UpdateUiState.Failed -> state.message
        is UpdateUiState.Error -> state.message
        is UpdateUiState.Installed -> "La version ${state.versionName} est installée."
        UpdateUiState.Idle -> "Widjet recherche les nouvelles versions sur GitHub au démarrage."
    }
    Surface(
        shape = WidjetShapes.Card,
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(colors.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = colors.onPrimaryContainer,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Version installée",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                    Text(
                        text = "Widjet ${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.onSurface,
                    )
                }
                Eyebrow("GitHub")
            }
            Text(
                text = status,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(top = 10.dp),
            )
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onCheck,
                enabled = !busy,
                shape = RoundedCornerShape(4.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary,
                ),
                modifier = Modifier.fillMaxWidth().height(46.dp),
                contentPadding = PaddingValues(horizontal = 12.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.SystemUpdate,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Vérifier les mises à jour",
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

@Composable
private fun AboutCard() {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = WidjetShapes.Card,
        color = colors.inverseSurface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BrandMark(
                modifier = Modifier.size(34.dp),
                background = Color(0xFFC8F53C),
                letter = Color(0xFF101012),
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Widjet",
                fontFamily = InstrumentSerif,
                fontSize = 34.sp,
                lineHeight = 36.sp,
                color = colors.inverseOnSurface,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "VERSION ${BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.inverseOnSurface.copy(alpha = 0.62f),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Des widgets faits pour rester.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.inverseOnSurface.copy(alpha = 0.82f),
                textAlign = TextAlign.Center,
            )
        }
    }
}
