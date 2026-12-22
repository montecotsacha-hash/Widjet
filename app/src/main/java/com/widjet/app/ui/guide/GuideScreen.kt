package com.widjet.app.ui.guide

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.widjet.app.BuildConfig
import com.widjet.app.data.update.UpdateUiState
import com.widjet.app.ui.MainViewModel
import com.widjet.app.ui.components.BrandMark
import com.widjet.app.ui.components.TabTitle

@Composable
fun GuideScreen(viewModel: MainViewModel) {
    val colors = MaterialTheme.colorScheme
    val updateState by viewModel.updateState.collectAsState()
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 126.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "header") {
            TabTitle(
                eyebrow = "Aide",
                title = "Guide",
                subtitle = "Trois étapes, et c'est sur votre écran.",
                modifier = Modifier.padding(bottom = 6.dp),
            )
        }
        item(key = "step1") {
            StepCard(
                number = "01",
                icon = Icons.Rounded.Tune,
                title = "Choisissez un widget",
                text = "Ouvrez l'onglet Widgets, touchez une carte, puis ajustez la ville, le titre ou les raccourcis.",
            )
        }
        item(key = "step2") {
            StepCard(
                number = "02",
                icon = Icons.Rounded.Widgets,
                title = "Ajoutez-le à l'accueil",
                text = "Touchez « Ajouter à l'écran d'accueil » et confirmez dans la fenêtre de votre téléphone.",
            )
        }
        item(key = "step3") {
            StepCard(
                number = "03",
                icon = Icons.Rounded.AutoAwesome,
                title = "Profitez",
                text = "Déplacez et redimensionnez le widget comme vous voulez. Changez les couleurs dans Apparence.",
            )
        }
        item(key = "permissions") {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = colors.surfaceContainerLow,
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)),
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
                        modifier = Modifier.padding(top = 2.dp, bottom = 12.dp),
                    )
                    PermissionRow(
                        icon = Icons.Rounded.CalendarMonth,
                        title = "Calendrier",
                        text = "Lire vos prochains rendez-vous pour le widget Agenda.",
                    )
                    Spacer(Modifier.height(10.dp))
                    PermissionRow(
                        icon = Icons.Rounded.Notifications,
                        title = "Accès aux notifications",
                        text = "Piloter le lecteur musique actif depuis le widget Musique.",
                    )
                    Spacer(Modifier.height(10.dp))
                    PermissionRow(
                        icon = Icons.Rounded.Language,
                        title = "Internet",
                        text = "Afficher la météo réelle et les pochettes de musique.",
                    )
                }
            }
        }
        item(key = "updates") {
            UpdatesCard(
                state = updateState,
                onCheck = { viewModel.checkForUpdates(manual = true) },
            )
        }
        item(key = "about") {
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(colors.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    BrandMark(modifier = Modifier.size(20.dp), tint = colors.onPrimaryContainer)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Widjet ${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant,
                )
                Text(
                    text = "Votre écran, réinventé.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant.copy(alpha = 0.8f),
                )
            }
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
        shape = RoundedCornerShape(26.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = colors.onPrimaryContainer,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Mises à jour",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface,
                    )
                    Text(
                        text = "Widjet ${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
            Text(
                text = status,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(top = 10.dp),
            )
            Spacer(Modifier.height(12.dp))
            FilledTonalButton(
                onClick = onCheck,
                enabled = !busy,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.SystemUpdate,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Vérifier les mises à jour",
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

@Composable
private fun StepCard(
    number: String,
    icon: ImageVector,
    title: String,
    text: String,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.Top) {
            Text(
                text = number,
                fontSize = 30.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-1).sp,
                color = colors.primary,
                modifier = Modifier.width(46.dp),
            )
            Spacer(Modifier.width(6.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.secondaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = colors.onSecondaryContainer,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(top = 7.dp),
                )
            }
        }
    }
}

@Composable
private fun PermissionRow(
    icon: ImageVector,
    title: String,
    text: String,
) {
    val colors = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.onPrimaryContainer,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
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
