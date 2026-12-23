package com.example.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build

sealed interface UpdateInstallEvent {
    data object PromptShown : UpdateInstallEvent
    data object Success : UpdateInstallEvent
    data class Failed(val message: String) : UpdateInstallEvent
}

class UpdateInstallReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
        val rawMessage = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE).orEmpty()

        when (status) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                val confirmIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(Intent.EXTRA_INTENT)
                }
                if (confirmIntent != null) {
                    confirmIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    runCatching {
                        context.startActivity(confirmIntent)
                        UpdateChecker.emitInstallEvent(UpdateInstallEvent.PromptShown)
                    }.onFailure { err ->
                        UpdateChecker.emitInstallEvent(
                            UpdateInstallEvent.Failed("Could not open Android installer: ${err.message ?: "unknown error"}"),
                        )
                    }
                } else {
                    UpdateChecker.emitInstallEvent(
                        UpdateInstallEvent.Failed("Android did not return an install confirmation prompt."),
                    )
                }
            }

            PackageInstaller.STATUS_SUCCESS -> {
                UpdateChecker.emitInstallEvent(UpdateInstallEvent.Success)
            }

            PackageInstaller.STATUS_FAILURE_ABORTED -> {
                UpdateChecker.emitInstallEvent(
                    UpdateInstallEvent.Failed("Installation was cancelled."),
                )
            }

            PackageInstaller.STATUS_FAILURE_CONFLICT -> {
                UpdateChecker.emitInstallEvent(
                    UpdateInstallEvent.Failed(
                        "Signature mismatch: the app already on your phone was signed with a different key. Export a backup, uninstall the old app once, then install the new APK. Future updates will install directly.",
                    ),
                )
            }

            PackageInstaller.STATUS_FAILURE_INCOMPATIBLE -> {
                UpdateChecker.emitInstallEvent(
                    UpdateInstallEvent.Failed(
                        "This APK is not compatible with your device or installed version.${if (rawMessage.isNotBlank()) " ($rawMessage)" else ""}",
                    ),
                )
            }

            PackageInstaller.STATUS_FAILURE_INVALID -> {
                UpdateChecker.emitInstallEvent(
                    UpdateInstallEvent.Failed(
                        "Downloaded APK appears invalid or corrupted.${if (rawMessage.isNotBlank()) " ($rawMessage)" else ""}",
                    ),
                )
            }

            PackageInstaller.STATUS_FAILURE_STORAGE -> {
                UpdateChecker.emitInstallEvent(
                    UpdateInstallEvent.Failed("Not enough storage space to install the update."),
                )
            }

            else -> {
                val detail = if (rawMessage.isNotBlank()) " ($rawMessage)" else ""
                UpdateChecker.emitInstallEvent(
                    UpdateInstallEvent.Failed("Installation failed (status $status)$detail."),
                )
            }
        }
    }
}
