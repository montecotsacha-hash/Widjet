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
import androidx.compose.ui.unit.dp
import com.widjet.app.BuildConfig
import com.widjet.app.data.update.UpdateUiState
import com.widjet.app.ui.MainViewModel
import com.widjet.app.ui.i18n.LocalStrings

/** Boîtes de dialogue du système de mise à jour : proposition, téléchargement, autorisation, installation. */
@Composable
fun UpdateDialogHost(viewModel: MainViewModel) {
    val state by viewModel.updateState.collectAsState()
    val context = LocalContext.current
    val strings = LocalStrings.current

    when (val current = state) {
        is UpdateUiState.Available -> AlertDialog(
            onDismissRequest = { viewModel.dismissUpdate() },
            icon = { DialogIcon(Icons.Rounded.SystemUpdate) },
            title = { Text(strings.updateAvailable) },
            text = {
                Column {
                    Text(
                        text = strings.updateAvailableBody(current.info.versionName, BuildConfig.VERSION_NAME),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    val notes = current.info.cleanNotes()
                    if (notes.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text(text = notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            },
            confirmButton = {
                Button(onClick = { viewModel.startUpdate() }, shape = MaterialTheme.shapes.large) { Text(strings.updateNow) }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissUpdate() }) { Text(strings.later) }
            },
        )

        is UpdateUiState.Downloading -> AlertDialog(
            onDismissRequest = {},
            icon = { DialogIcon(Icons.Rounded.SystemUpdate) },
            title = { Text(strings.downloading) },
            text = {
                Column {
                    Text(
                        text = strings.downloadingBody(current.info.versionName),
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
                        text = if (current.progress != null) "${current.progress} %" else strings.connecting,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { viewModel.cancelUpdate() }) { Text(strings.cancel) } },
        )

        is UpdateUiState.Installing -> AlertDialog(
            onDismissRequest = {},
            icon = { DialogIcon(Icons.Rounded.SystemUpdate) },
            title = { Text(strings.installing) },
            text = {
                Column {
                    Text(
                        text = strings.installingBody,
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
            title = { Text(strings.allowInstall) },
            text = {
                Text(
                    text = strings.allowBody,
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
                    shape = MaterialTheme.shapes.large,
                ) { Text(strings.allow) }
            },
            dismissButton = { TextButton(onClick = { viewModel.dismissUpdate() }) { Text(strings.later) } },
        )

        is UpdateUiState.Failed -> AlertDialog(
            onDismissRequest = { viewModel.dismissUpdate() },
            icon = { DialogIcon(Icons.Rounded.Info) },
            title = { Text(strings.updateFailed) },
            text = {
                Text(
                    text = "${current.message}\n\n${strings.connectionHint}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            confirmButton = { Button(onClick = { viewModel.startUpdate() }, shape = MaterialTheme.shapes.large) { Text(strings.retry) } },
            dismissButton = { TextButton(onClick = { viewModel.dismissUpdate() }) { Text(strings.close) } },
        )

        is UpdateUiState.Error -> AlertDialog(
            onDismissRequest = { viewModel.dismissUpdate() },
            icon = { DialogIcon(Icons.Rounded.Info) },
            title = { Text(strings.checkFailed) },
            text = {
                Text(
                    text = "${current.message}\n\n${strings.internetHint}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            confirmButton = { Button(onClick = { viewModel.checkForUpdates(manual = true) }, shape = MaterialTheme.shapes.large) { Text(strings.retry) } },
            dismissButton = { TextButton(onClick = { viewModel.dismissUpdate() }) { Text(strings.close) } },
        )

        is UpdateUiState.Installed -> AlertDialog(
            onDismissRequest = { viewModel.dismissUpdate() },
            icon = { DialogIcon(Icons.Rounded.CheckCircle) },
            title = { Text(strings.updated) },
            text = {
                Text(
                    text = strings.updatedBody(current.versionName),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            confirmButton = { Button(onClick = { viewModel.dismissUpdate() }, shape = MaterialTheme.shapes.large) { Text(strings.great) } },
        )

        else -> Unit
    }
}

@Composable
private fun DialogIcon(icon: ImageVector) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier.size(52.dp).clip(CircleShape).background(colors.primaryContainer).padding(12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = colors.onPrimaryContainer, modifier = Modifier.size(28.dp))
    }
}
