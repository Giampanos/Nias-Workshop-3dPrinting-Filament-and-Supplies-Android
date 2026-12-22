package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object UpdateChecker {
    const val CURRENT_VERSION = "1.5.5"
    const val REPO_URL = "https://github.com/Giampanos/Nias-Workshop-3dPrinting-Filament-and-Supplies"
    private const val LATEST_RELEASE_API =
        "https://api.github.com/repos/Giampanos/Nias-Workshop-3dPrinting-Filament-and-Supplies/releases/latest"

    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    suspend fun checkLatestRelease(): UpdateCheckState = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url(LATEST_RELEASE_API)
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "NiasWorkshop-Android/$CURRENT_VERSION")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext when (response.code) {
                        404 -> UpdateCheckState.UpToDate(CURRENT_VERSION)
                        else -> UpdateCheckState.Error("GitHub returned HTTP ${response.code}.")
                    }
                }
                val body = response.body?.string().orEmpty()
                val json = JSONObject(body)
                val tag = json.optString("tag_name", "").removePrefix("v").trim()
                val htmlUrl = json.optString("html_url", REPO_URL)
                val notes = json.optString("name", "")
                if (tag.isNotBlank() && compareVersions(tag, CURRENT_VERSION) > 0) {
                    UpdateCheckState.UpdateAvailable(tag, htmlUrl, notes)
                } else {
                    UpdateCheckState.UpToDate(CURRENT_VERSION)
                }
            }
        } catch (e: Exception) {
            UpdateCheckState.Error("Unable to reach GitHub right now (offline or repository unavailable).")
        }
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
