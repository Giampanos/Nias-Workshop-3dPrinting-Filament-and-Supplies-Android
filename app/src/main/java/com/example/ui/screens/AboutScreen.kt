package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UpdateCheckState
import com.example.data.UpdateChecker
import com.example.ui.WorkshopUiState
import com.example.ui.components.BrandLogoMark
import com.example.ui.components.ScreenHeaderBlock
import com.example.ui.components.SectionEyebrow
import com.example.ui.components.WorkshopCardContainer
import com.example.ui.components.WorkshopSecondaryButton
import com.example.ui.theme.TextMuted

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AboutScreen(
    state: WorkshopUiState,
    onToggleCheckUpdates: (Boolean) -> Unit,
    onCheckForUpdates: () -> Unit,
    onOpenUpdateDialog: () -> Unit,
    onOpenBackups: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            ScreenHeaderBlock(
                title = "About",
                subtitle = "Application information, credits, updates, and project links.",
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Hero Card matching Screenshot 6
            WorkshopCardContainer {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BrandLogoMark(sizeDp = 74)
                    Spacer(modifier = Modifier.width(18.dp))
                    Column {
                        Text(
                            text = "NIAS WORKSHOP",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp, letterSpacing = 1.sp),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Nias Workshop 3D Printing Filament & Supplies",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Version ${UpdateChecker.CURRENT_VERSION} • MIT License",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Portable filament, nozzle and shopping inventory stored locally with single-file JSON sync.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Application Details Card
            WorkshopCardContainer {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SectionEyebrow("APPLICATION DETAILS")
                    Spacer(modifier = Modifier.height(2.dp))
                    DetailRow("Application", "Nias Workshop 3D Printing Filament & Supplies")
                    DetailRow("Version", "Version ${UpdateChecker.CURRENT_VERSION} (Android port 1.6.9.0)")
                    DetailRow("Author", "Nias Workshop (GitHub @Giampanos)")
                    DetailRow("License", "MIT License")
                    DetailRow("Copyright", "Copyright (c) 2026 Nias Workshop")
                    DetailRow("Platform", "Android • Kotlin & Jetpack Compose")
                    DetailRow("Data storage", "On-device SQLite (Room) & portable JSON backup file")
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Updates Card
            WorkshopCardContainer {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                ) {
                    SectionEyebrow("UPDATES")
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Updates are checked when the app starts. You can also check now or open the project repository.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable { onToggleCheckUpdates(!state.settings.checkUpdatesOnStart) },
                    ) {
                        Checkbox(
                            checked = state.settings.checkUpdatesOnStart,
                            onCheckedChange = onToggleCheckUpdates,
                            colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary),
                        )
                        Text(
                            text = "Check for updates when the app starts",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        WorkshopSecondaryButton(
                            text = if (state.updateCheckState is UpdateCheckState.Checking) "Checking..." else "Check for updates",
                            onClick = onCheckForUpdates,
                            modifier = Modifier.testTag("check_updates_button"),
                        )
                        WorkshopSecondaryButton(
                            text = "Backups & File Sync",
                            onClick = onOpenBackups,
                            modifier = Modifier.testTag("about_backups_button"),
                        )
                        WorkshopSecondaryButton(
                            text = "Settings",
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("about_settings_button"),
                        )
                        WorkshopSecondaryButton(
                            text = "Open GitHub",
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(UpdateChecker.REPO_URL)))
                                }
                            },
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    when (val status = state.updateCheckState) {
                        UpdateCheckState.Idle -> Unit
                        UpdateCheckState.Checking -> Text(
                            "Checking GitHub releases...",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                        )
                        is UpdateCheckState.UpToDate -> Text(
                            "You are up to date (v${status.currentVersion}).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        is UpdateCheckState.UpdateAvailable -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    "New version v${status.latestVersion} available.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                WorkshopSecondaryButton(
                                    text = "Download & install",
                                    onClick = onOpenUpdateDialog,
                                    modifier = Modifier.testTag("about_download_update_button"),
                                )
                            }
                        }
                        is UpdateCheckState.Downloading -> Text(
                            if (status.progress >= 0f) {
                                "Downloading v${status.latestVersion}... ${(status.progress * 100).toInt()}%"
                            } else {
                                "Downloading v${status.latestVersion}..."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        is UpdateCheckState.ReadyToInstall -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    "v${status.latestVersion} ready to install.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                WorkshopSecondaryButton(
                                    text = "Install now",
                                    onClick = onOpenUpdateDialog,
                                    modifier = Modifier.testTag("about_install_update_button"),
                                )
                            }
                        }
                        is UpdateCheckState.Error -> Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                status.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            WorkshopSecondaryButton(
                                text = "Open releases page",
                                onClick = {
                                    runCatching {
                                        context.startActivity(
                                            Intent(Intent.ACTION_VIEW, Uri.parse(UpdateChecker.LATEST_RELEASE_PAGE_URL)),
                                        )
                                    }
                                },
                                modifier = Modifier.testTag("about_open_releases_button"),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Privacy & Safety Card matching Screenshot 6
            WorkshopCardContainer {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SectionEyebrow("PRIVACY & SAFETY")
                    Spacer(modifier = Modifier.height(2.dp))
                    BulletLine("Everything runs locally: inventory, usage history, preferences and exported backups stay on your device. No telemetry, accounts, analytics or background services.")
                    BulletLine("Inventory and history are stored locally in an on-device Room database and can be saved or loaded from one portable JSON backup file to sync with the Windows app.")
                    BulletLine("When updates are enabled, the app asks GitHub for the latest release number at startup. No inventory or usage data is sent; links open in your default browser.")
                    BulletLine("Low-stock alerts and run-out forecasts are estimates based on recorded usage and your thresholds, not a guarantee.")
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(116.dp),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun BulletLine(text: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "•",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(end = 8.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
    }
}
