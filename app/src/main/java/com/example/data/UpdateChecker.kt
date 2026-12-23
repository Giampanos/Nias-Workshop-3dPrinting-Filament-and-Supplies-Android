package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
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
    const val CURRENT_VERSION = "1.6.2"
    const val REPO_URL =
        "https://github.com/Giampanos/Nias-Workshop-3dPrinting-Filament-and-Supplies-Android"
    private const val LATEST_RELEASE_API =
        "https://api.github.com/repos/Giampanos/Nias-Workshop-3dPrinting-Filament-and-Supplies-Android/releases/latest"
    private const val FALLBACK_APK_URL =
        "https://github.com/Giampanos/Nias-Workshop-3dPrinting-Filament-and-Supplies-Android/releases/download/latest/Nias-Workshop-debug.apk"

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

            if (!targetFile.exists() || targetFile.length() == 0L) {
                error("Downloaded APK file is empty.")
            }
            onProgress(1f)
            targetFile
        }
    }

    /**
     * Launches the Android package installer for [apkFile].
     * Returns true if the installer was started, or false if the user first needs to grant
     * "Install unknown apps" permission (in which case the system settings screen is opened).
     */
    fun installApk(context: Context, apkFile: File): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            val settingsIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}"),
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(settingsIntent)
            return false
        }

        val apkUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile,
        )
        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(installIntent)
        return true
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
