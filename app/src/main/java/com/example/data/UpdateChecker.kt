package com.example.data

import android.app.Activity
import android.app.PendingIntent
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

object UpdateChecker {
    const val CURRENT_VERSION = "1.6.5"
    const val REPO_URL =
        "https://github.com/Giampanos/Nias-Workshop-3dPrinting-Filament-and-Supplies-Android"
    private const val LATEST_RELEASE_API =
        "https://api.github.com/repos/Giampanos/Nias-Workshop-3dPrinting-Filament-and-Supplies-Android/releases/latest"
    private const val FALLBACK_APK_URL =
        "https://github.com/Giampanos/Nias-Workshop-3dPrinting-Filament-and-Supplies-Android/releases/download/latest/Nias-Workshop-debug.apk"
    private const val ACTION_INSTALL_STATUS = "com.example.ACTION_UPDATE_INSTALL_STATUS"

    private val versionRegex = Regex("""v?(\d+\.\d+(?:\.\d+)*)""", RegexOption.IGNORE_CASE)

    private val _installEvents = MutableSharedFlow<UpdateInstallEvent>(extraBufferCapacity = 4)
    val installEvents: SharedFlow<UpdateInstallEvent> = _installEvents.asSharedFlow()

    internal fun emitInstallEvent(event: UpdateInstallEvent) {
        _installEvents.tryEmit(event)
    }

    private val checkClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val downloadClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    suspend fun checkLatestRelease(): UpdateCheckState = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url(LATEST_RELEASE_API)
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "NiasWorkshop-Android/$CURRENT_VERSION")
                .build()
            checkClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext when (response.code) {
                        404 -> UpdateCheckState.UpToDate(CURRENT_VERSION)
                        else -> UpdateCheckState.Error("GitHub returned HTTP ${response.code}.")
                    }
                }
                val body = response.body?.string().orEmpty()
                val json = JSONObject(body)
                val tag = json.optString("tag_name", "").trim()
                val releaseName = json.optString("name", "").trim()
                val releaseBody = json.optString("body", "").trim()
                val htmlUrl = json.optString("html_url", REPO_URL)

                val latestVersion = extractVersion(tag)
                    ?: extractVersion(releaseName)
                    ?: extractVersion(releaseBody)

                val apkUrl = findApkAssetUrl(json) ?: FALLBACK_APK_URL

                if (!latestVersion.isNullOrBlank() && compareVersions(latestVersion, CURRENT_VERSION) > 0) {
                    UpdateCheckState.UpdateAvailable(
                        latestVersion = latestVersion,
                        releaseUrl = htmlUrl,
                        apkDownloadUrl = apkUrl,
                        notes = releaseBody.ifBlank { releaseName },
                    )
                } else {
                    UpdateCheckState.UpToDate(CURRENT_VERSION)
                }
            }
        } catch (e: Exception) {
            UpdateCheckState.Error("Unable to reach GitHub right now (offline or repository unavailable).")
        }
    }

    suspend fun downloadApk(
        context: Context,
        downloadUrl: String,
        onProgress: (Float) -> Unit,
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
            val targetFile = File(updatesDir, "Nias-Workshop-update.apk")
            if (targetFile.exists()) targetFile.delete()

            val request = Request.Builder()
                .url(downloadUrl)
                .header("User-Agent", "NiasWorkshop-Android/$CURRENT_VERSION")
                .build()

            downloadClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("Download failed (HTTP ${response.code}).")
                }
                val body = response.body ?: error("Empty download response.")
                val totalBytes = body.contentLength()
                var bytesReadTotal = 0L
                var lastEmittedPercent = -1

                body.byteStream().use { input ->
                    targetFile.outputStream().use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            bytesReadTotal += read
                            if (totalBytes > 0L) {
                                val progress = (bytesReadTotal.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
                                val pct = (progress * 100).toInt()
                                if (pct != lastEmittedPercent) {
                                    lastEmittedPercent = pct
                                    onProgress(progress)
                                }
                            } else if (lastEmittedPercent == -1) {
                                lastEmittedPercent = 0
                                onProgress(-1f)
                            }
                        }
                        output.flush()
                    }
                }
            }

            if (!targetFile.exists() || targetFile.length() < 1024L) {
                error("Downloaded APK file is empty or incomplete.")
            }

            validateDownloadedApk(context, targetFile)

            onProgress(1f)
            targetFile
        }
    }

    private fun validateDownloadedApk(context: Context, apkFile: File) {
        val header = ByteArray(4)
        apkFile.inputStream().use { input ->
            val read = input.read(header)
            if (read < 2 || header[0] != 'P'.code.toByte() || header[1] != 'K'.code.toByte()) {
                apkFile.delete()
                error("Downloaded file is not a valid APK package.")
            }
        }
        val archiveInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.getPackageArchiveInfo(
                apkFile.absolutePath,
                PackageManager.PackageInfoFlags.of(0L),
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageArchiveInfo(apkFile.absolutePath, 0)
        }
        if (archiveInfo == null) {
            apkFile.delete()
            error("Android could not read the downloaded APK package.")
        }
        if (archiveInfo.packageName != context.packageName) {
            apkFile.delete()
            error("Downloaded APK belongs to a different package (${archiveInfo.packageName}).")
        }
    }

    /**
     * Copies [apkFile] into an Android PackageInstaller session and commits it so Android's
     * system installer takes full ownership of the APK before closing/replacing the running app.
     * Falls back to ACTION_VIEW via FileProvider if creating a session fails unexpectedly.
     *
     * Returns true if installation was handed off to Android, or false if the user first needs to
     * grant "Install unknown apps" permission (in which case the system settings screen is opened).
     */
    suspend fun installApk(context: Context, apkFile: File): Boolean = withContext(Dispatchers.IO) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            withContext(Dispatchers.Main) {
                val settingsIntent = Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${context.packageName}"),
                ).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(settingsIntent)
            }
            return@withContext false
        }

        val sessionResult = runCatching {
            installWithPackageInstallerSession(context.applicationContext, apkFile)
        }
        if (sessionResult.isSuccess) {
            return@withContext true
        }

        withContext(Dispatchers.Main) {
            installWithActionViewFallback(context, apkFile)
        }
        true
    }

    private fun installWithPackageInstallerSession(appContext: Context, apkFile: File) {
        val packageInstaller = appContext.packageManager.packageInstaller
        val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
            setAppPackageName(appContext.packageName)
            setSize(apkFile.length())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_REQUIRED)
            }
        }
        val sessionId = packageInstaller.createSession(params)
        var committed = false
        try {
            packageInstaller.openSession(sessionId).use { session ->
                session.openWrite("Nias-Workshop-update.apk", 0L, apkFile.length()).use { output ->
                    apkFile.inputStream().use { input ->
                        val buffer = ByteArray(32 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                        }
                    }
                    session.fsync(output)
                }

                val callbackIntent = Intent(appContext, UpdateInstallReceiver::class.java).apply {
                    action = ACTION_INSTALL_STATUS
                }
                val flags = PendingIntent.FLAG_UPDATE_CURRENT or
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
                val pendingIntent = PendingIntent.getBroadcast(
                    appContext,
                    sessionId,
                    callbackIntent,
                    flags,
                )
                session.commit(pendingIntent.intentSender)
                committed = true
            }
        } finally {
            if (!committed) {
                runCatching { packageInstaller.abandonSession(sessionId) }
            }
        }
    }

    private fun installWithActionViewFallback(context: Context, apkFile: File) {
        val apkUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile,
        )
        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, "application/vnd.android.package-archive")
            clipData = ClipData.newRawUri("Nias Workshop Update", apkUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            if (context !is Activity) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        context.startActivity(installIntent)
    }

    private fun extractVersion(text: String): String? {
        if (text.isBlank()) return null
        return versionRegex.find(text)?.groupValues?.getOrNull(1)
    }

    private fun findApkAssetUrl(json: JSONObject): String? {
        val assets = json.optJSONArray("assets") ?: return null
        for (i in 0 until assets.length()) {
            val asset = assets.optJSONObject(i) ?: continue
            val name = asset.optString("name", "")
            val url = asset.optString("browser_download_url", "")
            if (name.endsWith(".apk", ignoreCase = true) && url.isNotBlank()) {
                return url
            }
        }
        return null
    }

    private fun compareVersions(a: String, b: String): Int {
        val partsA = a.split(".").map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
        val partsB = b.split(".").map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
        val max = maxOf(partsA.size, partsB.size)
        for (i in 0 until max) {
            val pa = partsA.getOrElse(i) { 0 }
            val pb = partsB.getOrElse(i) { 0 }
            if (pa != pb) return pa.compareTo(pb)
        }
        return 0
    }
}
