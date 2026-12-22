package com.widjet.app.ui.update

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.widjet.app.BuildConfig
import com.widjet.app.data.update.UpdateUiState
import com.widjet.app.ui.MainViewModel

/** Boîtes de dialogue du système de mise à jour : proposition, téléchargement, autorisation, installation. */
@Composable
fun UpdateDialogHost(viewModel: MainViewModel) {
    val state by viewModel.updateState.collectAsState()
    val context = LocalContext.current

    when (val current = state) {
        is UpdateUiState.Available -> AlertDialog(
            onDismissRequest = { viewModel.dismissUpdate() },
            icon = { DialogIcon(Icons.Rounded.SystemUpdate) },
            title = { Text("Mise à jour disponible") },
            text = {
                Column {
                    Text(
                        text = "Widjet ${current.info.versionName} est disponible. Vous avez la version ${BuildConfig.VERSION_NAME}.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    val notes = current.info.cleanNotes()
                    if (notes.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.startUpdate() },
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Text("Mettre à jour")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissUpdate() }) {
                    Text("Plus tard")
                }
            },
        )

        is UpdateUiState.Downloading -> AlertDialog(
            onDismissRequest = {},
            icon = { DialogIcon(Icons.Rounded.SystemUpdate) },
            title = { Text("Téléchargement…") },
            text = {
                Column {
                    Text(
                        text = "Widjet ${current.info.versionName} est en cours de téléchargement. Restez dans l'application.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(14.dp))
                    LinearProgressIndicator(
                        progress = { (current.progress ?: 0) / 100f },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(MaterialTheme.shapes.small),
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (current.progress != null) "${current.progress} %" else "Connexion à GitHub…",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { viewModel.cancelUpdate() }) {
                    Text("Annuler")
                }
            },
        )

        is UpdateUiState.Installing -> AlertDialog(
            onDismissRequest = {},
            icon = { DialogIcon(Icons.Rounded.SystemUpdate) },
            title = { Text("Installation…") },
            text = {
                Column {
                    Text(
                        text = "Confirmez l'installation dans la fenêtre de votre téléphone. Widjet reste ouvert derrière.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(14.dp))
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth().height(6.dp).clip(MaterialTheme.shapes.small))
                }
            },
            confirmButton = {},
            dismissButton = {},
        )

        is UpdateUiState.NeedsPermission -> AlertDialog(
            onDismissRequest = { viewModel.dismissUpdate() },
            icon = { DialogIcon(Icons.Rounded.Lock) },
            title = { Text("Autoriser l'installation") },
            text = {
                Text(
                    text = "Android demande votre accord pour installer les mises à jour de Widjet. Touchez « Autoriser », activez l'option, puis revenez : la mise à jour reprend automatiquement.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val intent = Intent(
                            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                            Uri.parse("package:${context.packageName}"),
                        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        runCatching { context.startActivity(intent) }
                    },
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Text("Autoriser")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissUpdate() }) {
                    Text("Plus tard")
                }
            },
        )

        is UpdateUiState.Failed -> AlertDialog(
            onDismissRequest = { viewModel.dismissUpdate() },
            icon = { DialogIcon(Icons.Rounded.Info) },
            title = { Text("Mise à jour impossible") },
            text = {
                Text(
                    text = "${current.message}\n\nVérifiez votre connexion puis réessayez.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            confirmButton = {
                Button(onClick = { viewModel.startUpdate() }, shape = MaterialTheme.shapes.medium) {
                    Text("Réessayer")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissUpdate() }) {
                    Text("Fermer")
                }
            },
        )

        is UpdateUiState.Error -> AlertDialog(
            onDismissRequest = { viewModel.dismissUpdate() },
            icon = { DialogIcon(Icons.Rounded.Info) },
            title = { Text("Vérification impossible") },
            text = {
                Text(
                    text = "${current.message}\n\nVérifiez votre connexion Internet puis réessayez.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            confirmButton = {
                Button(onClick = { viewModel.checkForUpdates(manual = true) }, shape = MaterialTheme.shapes.medium) {
                    Text("Réessayer")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissUpdate() }) {
                    Text("Fermer")
                }
            },
        )

        is UpdateUiState.Installed -> AlertDialog(
            onDismissRequest = { viewModel.dismissUpdate() },
            icon = { DialogIcon(Icons.Rounded.CheckCircle) },
            title = { Text("Mise à jour installée") },
            text = {
                Text(
                    text = "Widjet ${current.versionName} est maintenant installé. Vous pouvez profiter des nouveautés !",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            confirmButton = {
                Button(onClick = { viewModel.dismissUpdate() }, shape = MaterialTheme.shapes.medium) {
                    Text("Super")
                }
            },
        )

        else -> Unit
    }
}

@Composable
private fun DialogIcon(icon: ImageVector) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(colors.primaryContainer)
            .padding(12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.onPrimaryContainer,
            modifier = Modifier.size(28.dp),
        )
    }
}
