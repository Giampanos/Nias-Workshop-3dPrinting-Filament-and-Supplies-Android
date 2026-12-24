package com.example.data

import android.app.Activity
import android.content.ClipData
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

object UpdateChecker {
    const val CURRENT_VERSION = "1.0.1"
    const val REPO_URL =
        "https://github.com/Giampanos/Nias-Workshop-3dPrinting-Filament-and-Supplies-Android"
    const val LATEST_RELEASE_PAGE_URL = "$REPO_URL/releases/latest"
    private const val LATEST_RELEASE_API =
        "https://api.github.com/repos/Giampanos/Nias-Workshop-3dPrinting-Filament-and-Supplies-Android/releases/latest"
    private const val FALLBACK_APK_URL =
        "https://github.com/Giampanos/Nias-Workshop-3dPrinting-Filament-and-Supplies-Android/releases/download/latest/Filament-and-Supplies.apk"

    private val versionRegex = Regex("""v?(\d+\.\d+(?:\.\d+)*)""", RegexOption.IGNORE_CASE)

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
        val installedSigs = getSigningFingerprints(context.packageManager, context.packageName, isArchive = false)
        val archiveSigs = getSigningFingerprints(context.packageManager, apkFile.absolutePath, isArchive = true)
        if (installedSigs.isNotEmpty() && archiveSigs.isNotEmpty() && installedSigs.intersect(archiveSigs).isEmpty()) {
            apkFile.delete()
            error("Signing key mismatch (e.g. switching from debug to release). Export a backup, uninstall the old app once, then install the new APK from GitHub.")
        }
    }

    private fun getSigningFingerprints(
        pm: PackageManager,
        target: String,
        isArchive: Boolean,
    ): Set<String> = runCatching {
        val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val flag = PackageManager.GET_SIGNING_CERTIFICATES.toLong()
            if (isArchive) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getPackageArchiveInfo(target, PackageManager.PackageInfoFlags.of(flag))
                } else {
                    @Suppress("DEPRECATION")
                    pm.getPackageArchiveInfo(target, PackageManager.GET_SIGNING_CERTIFICATES)
                }
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getPackageInfo(target, PackageManager.PackageInfoFlags.of(flag))
                } else {
                    @Suppress("DEPRECATION")
                    pm.getPackageInfo(target, PackageManager.GET_SIGNING_CERTIFICATES)
                }
            }
        } else {
            @Suppress("DEPRECATION")
            if (isArchive) {
                pm.getPackageArchiveInfo(target, PackageManager.GET_SIGNATURES)
            } else {
                pm.getPackageInfo(target, PackageManager.GET_SIGNATURES)
            }
        } ?: return@runCatching emptySet()

        val sigs = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val signingInfo = info.signingInfo ?: return@runCatching emptySet()
            if (signingInfo.hasMultipleSigners()) signingInfo.apkContentsSigners else signingInfo.signingCertificateHistory
        } else {
            @Suppress("DEPRECATION")
            info.signatures ?: return@runCatching emptySet()
        }

        val digest = java.security.MessageDigest.getInstance("SHA-256")
        sigs.map { sig ->
            digest.digest(sig.toByteArray()).joinToString("") { "%02x".format(it) }
        }.toSet()
    }.getOrDefault(emptySet())

    /**
     * Launches the phone's native Package Installer UI via ACTION_VIEW + FileProvider.
     * Avoids PackageInstaller.Session restrictions (such as INSTALL_FAILED_INTERNAL_ERROR:
     * Permission Denied on Xiaomi/HyperOS and other OEM ROMs).
     *
     * Returns true if the installer was launched, or false if the user first needs to grant
     * "Install unknown apps" permission (in which case the system settings screen is opened).
     */
    suspend fun installApk(context: Context, apkFile: File): Boolean = withContext(Dispatchers.Main) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            val settingsIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}"),
            ).apply {
                if (context !is Activity) {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
            context.startActivity(settingsIntent)
            return@withContext false
        }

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

        // Explicitly grant read access to all resolved installer activities for maximum OEM compatibility.
        val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.queryIntentActivities(
                installIntent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()),
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.queryIntentActivities(installIntent, PackageManager.MATCH_DEFAULT_ONLY)
        }
        resolved.forEach { info ->
            runCatching {
                context.grantUriPermission(
                    info.activityInfo.packageName,
                    apkUri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
        }

        context.startActivity(installIntent)
        true
    }

    /**
     * Copies the downloaded APK to the public Downloads folder via MediaStore (Android 10+,
     * zero storage permissions required) or opens a share sheet on older Android versions.
     */
    suspend fun saveApkToDownloads(
        context: Context,
        apkFile: File,
        latestVersion: String,
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val fileName = "Filament-and-Supplies-v$latestVersion.apk"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/vnd.android.package-archive")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val itemUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: error("Could not create file in Downloads.")
                try {
                    resolver.openOutputStream(itemUri)?.use { output ->
                        apkFile.inputStream().use { input -> input.copyTo(output) }
                    } ?: error("Could not write APK to Downloads.")
                    values.clear()
                    values.put(MediaStore.Downloads.IS_PENDING, 0)
                    resolver.update(itemUri, values, null, null)
                } catch (e: Exception) {
                    runCatching { resolver.delete(itemUri, null, null) }
                    throw e
                }
                "Saved $fileName to Downloads. Tap it in your Files app to install."
            } else {
                withContext(Dispatchers.Main) {
                    val apkUri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        apkFile,
                    )
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "application/vnd.android.package-archive"
                        putExtra(Intent.EXTRA_STREAM, apkUri)
                        clipData = ClipData.newRawUri(fileName, apkUri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        if (context !is Activity) {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Save or open $fileName"))
                }
                "Choose your Files app to save or install $fileName."
            }
        }
    }

    private fun extractVersion(text: String): String? {
        if (text.isBlank()) return null
        return versionRegex.find(text)?.groupValues?.getOrNull(1)
    }

    private fun findApkAssetUrl(json: JSONObject): String? {
        val assets = json.optJSONArray("assets") ?: return null
        val apkAssets = buildList {
            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                val name = asset.optString("name", "")
                val url = asset.optString("browser_download_url", "")
                if (name.endsWith(".apk", ignoreCase = true) && url.isNotBlank()) {
                    add(name to url)
                }
            }
        }
        return apkAssets.firstOrNull { it.first.equals("Filament-and-Supplies.apk", ignoreCase = true) }?.second
            ?: apkAssets.firstOrNull { it.first.equals("Nias-Workshop.apk", ignoreCase = true) }?.second
            ?: apkAssets.firstOrNull { !it.first.contains("debug", ignoreCase = true) }?.second
            ?: apkAssets.firstOrNull()?.second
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
