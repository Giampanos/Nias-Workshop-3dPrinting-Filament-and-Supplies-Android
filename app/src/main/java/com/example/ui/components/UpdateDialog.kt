package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.UpdateCheckState
import com.example.data.UpdateChecker
import com.example.ui.theme.TextMuted

@Composable
fun UpdateDialog(
    state: UpdateCheckState,
    onConfirmDownload: (latestVersion: String, apkUrl: String) -> Unit,
    onInstallNow: (latestVersion: String, apkFilePath: String) -> Unit,
    onSaveToDownloads: (latestVersion: String, apkFilePath: String) -> Unit,
    onDismiss: () -> Unit,
) {
    when (state) {
        is UpdateCheckState.UpdateAvailable -> {
            WorkshopModalShell(
                title = "Update available",
                subtitle = "Current: v${UpdateChecker.CURRENT_VERSION} • New: v${state.latestVersion}",
                onDismiss = onDismiss,
            ) {
                Text(
                    text = "There is a new version of the app (v${state.latestVersion}). Do you want to download and install it?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (state.notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = state.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                    )
                }
                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    WorkshopSecondaryButton(
                        text = "No",
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("update_decline_button"),
                    )
                    MintPrimaryButton(
                        text = "Yes, update",
                        onClick = { onConfirmDownload(state.latestVersion, state.apkDownloadUrl) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("update_confirm_button"),
                    )
                }
            }
        }

        is UpdateCheckState.Downloading -> {
            WorkshopModalShell(
                title = "Downloading update",
                subtitle = "Version v${state.latestVersion}",
                onDismiss = {},
            ) {
                if (state.progress >= 0f) {
                    val pct = (state.progress * 100).toInt().coerceIn(0, 100)
                    Text(
                        text = "Downloading APK... $pct%",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { state.progress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(MaterialTheme.shapes.extraSmall),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    )
                } else {
                    Text(
                        text = "Downloading APK...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(MaterialTheme.shapes.extraSmall),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "The installer will open automatically when finished.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                )
            }
        }

        is UpdateCheckState.ReadyToInstall -> {
            WorkshopModalShell(
                title = "Ready to install",
                subtitle = "Version v${state.latestVersion}",
                onDismiss = onDismiss,
            ) {
                Text(
                    text = "The update has been downloaded. Tap Install now to finish installing. If Android asks, allow \"Install unknown apps\" for Nias Workshop and return here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    WorkshopSecondaryButton(
                        text = "Later",
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("update_later_button"),
                    )
                    MintPrimaryButton(
                        text = "Install now",
                        onClick = { onInstallNow(state.latestVersion, state.apkFilePath) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("update_install_now_button"),
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                WorkshopSecondaryButton(
                    text = "Save APK to Downloads",
                    onClick = { onSaveToDownloads(state.latestVersion, state.apkFilePath) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("update_save_downloads_button"),
                )
            }
        }

        else -> Unit
    }
}
