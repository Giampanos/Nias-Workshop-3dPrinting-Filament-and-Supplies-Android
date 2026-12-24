package com.example.data

import android.app.Activity
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

sealed interface DriveAuthResult {
    data class Token(val accessToken: String) : DriveAuthResult
    data class NeedsResolution(val pendingIntent: PendingIntent) : DriveAuthResult
    data class Error(val message: String) : DriveAuthResult
}

data class DriveFileMeta(
    val fileId: String,
    val folderId: String,
    val modifiedTimeMillis: Long,
)

data class DriveBackupPayload(
    val fileId: String,
    val folderId: String,
    val modifiedTimeMillis: Long,
    val json: String,
)

/**
 * Direct Google Drive API v3 sync manager using Android AuthorizationClient
 * with the non-sensitive `drive.file` scope (no extra helper apps required on Android;
 * files appear inside "My Drive/Nias Workshop/NiasWorkshop-sync.json" for Windows Drive for Desktop).
 */
object GoogleDriveSyncManager {
    const val DRIVE_FILE_SCOPE = "https://www.googleapis.com/auth/drive.file"
    const val FOLDER_NAME = "Nias Workshop"
    const val SYNC_FILE_NAME = "NiasWorkshop-sync.json"

    private const val DRIVE_FILES_URL = "https://www.googleapis.com/drive/v3/files"
    private const val DRIVE_UPLOAD_URL = "https://www.googleapis.com/upload/drive/v3/files"
    private const val FOLDER_MIME = "application/vnd.google-apps.folder"
    private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(25, TimeUnit.SECONDS)
        .build()

    suspend fun authorize(context: Context): DriveAuthResult = runCatching {
        val request = AuthorizationRequest.builder()
            .setRequestedScopes(listOf(Scope(DRIVE_FILE_SCOPE)))
            .build()
        val authClient = Identity.getAuthorizationClient(context)
        val result = suspendCancellableCoroutine { cont ->
            authClient.authorize(request)
                .addOnSuccessListener { res -> if (cont.isActive) cont.resume(res) }
                .addOnFailureListener { err -> if (cont.isActive) cont.resumeWithException(err) }
        }
        when {
            result.hasResolution() && result.pendingIntent != null -> {
                DriveAuthResult.NeedsResolution(result.pendingIntent!!)
            }
            !result.accessToken.isNullOrBlank() -> {
                DriveAuthResult.Token(result.accessToken!!)
            }
            else -> {
                DriveAuthResult.Error("Google Drive did not return an access token.")
            }
        }
    }.getOrElse { err ->
        DriveAuthResult.Error(friendlyAuthError(err))
    }

    fun extractTokenFromIntent(activity: Activity, data: Intent?): DriveAuthResult {
        if (data == null) return DriveAuthResult.Error("Google Drive sign-in was cancelled.")
        return runCatching {
            val result = Identity.getAuthorizationClient(activity)
                .getAuthorizationResultFromIntent(data)
            val token = result.accessToken
            if (!token.isNullOrBlank()) {
                DriveAuthResult.Token(token)
            } else {
                DriveAuthResult.Error("Could not obtain Google Drive permission.")
            }
        }.getOrElse { err ->
            DriveAuthResult.Error(friendlyAuthError(err))
        }
    }

    suspend fun ensureSyncFolder(accessToken: String, cachedFolderId: String): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                if (cachedFolderId.isNotBlank()) {
                    val exists = runCatching {
                        val meta = getFileMetadata(accessToken, cachedFolderId)
                        meta != null && !meta.optBoolean("trashed", false)
                    }.getOrDefault(false)
                    if (exists) return@runCatching cachedFolderId
                }

                val q = URLEncoder.encode(
                    "name='$FOLDER_NAME' and mimeType='$FOLDER_MIME' and trashed=false",
                    "UTF-8",
                )
                val listReq = Request.Builder()
                    .url("$DRIVE_FILES_URL?q=$q&fields=files(id,name)&pageSize=5")
                    .header("Authorization", "Bearer $accessToken")
                    .build()
                client.newCall(listReq).execute().use { resp ->
                    val bodyText = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) error(parseHttpError("Drive folder lookup failed", resp.code, bodyText))
                    val files = JSONObject(bodyText).optJSONArray("files")
                    if (files != null && files.length() > 0) {
                        return@runCatching files.getJSONObject(0).getString("id")
                    }
                }

                val createJson = JSONObject().apply {
                    put("name", FOLDER_NAME)
                    put("mimeType", FOLDER_MIME)
                }.toString()
                val createReq = Request.Builder()
                    .url("$DRIVE_FILES_URL?fields=id")
                    .header("Authorization", "Bearer $accessToken")
                    .post(createJson.toRequestBody(JSON_MEDIA_TYPE))
                    .build()
                client.newCall(createReq).execute().use { resp ->
                    val bodyText = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) error(parseHttpError("Could not create Drive folder", resp.code, bodyText))
                    JSONObject(bodyText).getString("id")
                }
            }
        }

    suspend fun findSyncFileMetadata(
        accessToken: String,
        cachedFolderId: String,
        cachedFileId: String,
    ): Result<DriveFileMeta?> = withContext(Dispatchers.IO) {
        runCatching {
            val folderId = ensureSyncFolder(accessToken, cachedFolderId).getOrThrow()

            if (cachedFileId.isNotBlank()) {
                val meta = getFileMetadata(accessToken, cachedFileId)
                if (meta != null && !meta.optBoolean("trashed", false)) {
                    val modified = WindowsBackupConverter.parseIsoUtcMillis(meta.optString("modifiedTime")) ?: 0L
                    return@runCatching DriveFileMeta(cachedFileId, folderId, modified)
                }
            }

            val q = URLEncoder.encode(
                "name='$SYNC_FILE_NAME' and '$folderId' in parents and trashed=false",
                "UTF-8",
            )
            val req = Request.Builder()
                .url("$DRIVE_FILES_URL?q=$q&fields=files(id,name,modifiedTime)&orderBy=modifiedTime%20desc&pageSize=5")
                .header("Authorization", "Bearer $accessToken")
                .build()
            client.newCall(req).execute().use { resp ->
                val bodyText = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) error(parseHttpError("Drive file search failed", resp.code, bodyText))
                val files = JSONObject(bodyText).optJSONArray("files")
                if (files != null && files.length() > 0) {
                    val first = files.getJSONObject(0)
                    val id = first.getString("id")
                    val modified = WindowsBackupConverter.parseIsoUtcMillis(first.optString("modifiedTime")) ?: 0L
                    DriveFileMeta(id, folderId, modified)
                } else {
                    null
                }
            }
        }
    }

    suspend fun uploadBackup(
        accessToken: String,
        cachedFolderId: String,
        cachedFileId: String,
        jsonContent: String,
    ): Result<DriveFileMeta> = withContext(Dispatchers.IO) {
        runCatching {
            val existing = findSyncFileMetadata(accessToken, cachedFolderId, cachedFileId).getOrThrow()
            val folderId = existing?.folderId ?: ensureSyncFolder(accessToken, cachedFolderId).getOrThrow()

            if (existing != null) {
                val patchReq = Request.Builder()
                    .url("$DRIVE_UPLOAD_URL/${existing.fileId}?uploadType=media&fields=id,modifiedTime")
                    .header("Authorization", "Bearer $accessToken")
                    .patch(jsonContent.toRequestBody(JSON_MEDIA_TYPE))
                    .build()
                client.newCall(patchReq).execute().use { resp ->
                    val bodyText = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) error(parseHttpError("Drive upload failed", resp.code, bodyText))
                    val body = JSONObject(bodyText)
                    val modified = WindowsBackupConverter.parseIsoUtcMillis(body.optString("modifiedTime"))
                        ?: System.currentTimeMillis()
                    return@runCatching DriveFileMeta(body.getString("id"), folderId, modified)
                }
            } else {
                val metadataJson = JSONObject().apply {
                    put("name", SYNC_FILE_NAME)
                    put("mimeType", "application/json")
                    put("parents", org.json.JSONArray().put(folderId))
                }.toString()

                val multipartBody = MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addPart(metadataJson.toRequestBody(JSON_MEDIA_TYPE))
                    .addPart(jsonContent.toRequestBody(JSON_MEDIA_TYPE))
                    .build()

                val createReq = Request.Builder()
                    .url("$DRIVE_UPLOAD_URL?uploadType=multipart&fields=id,modifiedTime")
                    .header("Authorization", "Bearer $accessToken")
                    .post(multipartBody)
                    .build()
                client.newCall(createReq).execute().use { resp ->
                    val bodyText = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) error(parseHttpError("Drive file creation failed", resp.code, bodyText))
                    val body = JSONObject(bodyText)
                    val modified = WindowsBackupConverter.parseIsoUtcMillis(body.optString("modifiedTime"))
                        ?: System.currentTimeMillis()
                    return@runCatching DriveFileMeta(body.getString("id"), folderId, modified)
                }
            }
        }
    }

    suspend fun downloadBackup(
        accessToken: String,
        cachedFolderId: String,
        cachedFileId: String,
    ): Result<DriveBackupPayload> = withContext(Dispatchers.IO) {
        runCatching {
            val meta = findSyncFileMetadata(accessToken, cachedFolderId, cachedFileId).getOrThrow()
                ?: error("No $SYNC_FILE_NAME found in Google Drive yet. Tap Push to Drive first.")
            val req = Request.Builder()
                .url("$DRIVE_FILES_URL/${meta.fileId}?alt=media")
                .header("Authorization", "Bearer $accessToken")
                .build()
            client.newCall(req).execute().use { resp ->
                val json = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) error(parseHttpError("Drive download failed", resp.code, json))
                if (json.isBlank()) error("Google Drive sync file is empty.")
                DriveBackupPayload(
                    fileId = meta.fileId,
                    folderId = meta.folderId,
                    modifiedTimeMillis = meta.modifiedTimeMillis,
                    json = json,
                )
            }
        }
    }

    private fun getFileMetadata(accessToken: String, fileId: String): JSONObject? {
        val req = Request.Builder()
            .url("$DRIVE_FILES_URL/$fileId?fields=id,name,modifiedTime,trashed")
            .header("Authorization", "Bearer $accessToken")
            .build()
        return client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) null else JSONObject(resp.body?.string().orEmpty())
        }
    }

    private fun friendlyAuthError(err: Throwable): String {
        val msg = err.message.orEmpty()
        return when {
            "10:" in msg || "DEVELOPER_ERROR" in msg ->
                "Google Sign-In needs this app's SHA-1 fingerprint registered in Google Cloud OAuth."
            "12501" in msg || "cancel" in msg.lowercase() ->
                "Google Drive sign-in was cancelled."
            msg.isNotBlank() -> "Google Drive sign-in failed: $msg"
            else -> "Google Drive sign-in failed."
        }
    }

    private fun parseHttpError(prefix: String, code: Int, body: String): String {
        val parsed = runCatching {
            val errObj = JSONObject(body).optJSONObject("error")
            val message = errObj?.optString("message").orEmpty()
            val firstReason = errObj?.optJSONArray("errors")
                ?.optJSONObject(0)
                ?.optString("reason").orEmpty()
            message to firstReason
        }.getOrNull()
        val message = parsed?.first.orEmpty()
        val reason = parsed?.second.orEmpty()
        return when {
            reason == "accessNotConfigured" || "has not been used in project" in message || "is disabled" in message ->
                "Google Drive API is not enabled in Google Cloud Console for project gen-lang-client-0285051738. Enable it under APIs & Services → Library."
            code == 401 ->
                "Google Drive session expired (HTTP 401). Please tap Connect Google Drive again."
            message.isNotBlank() -> "$prefix (HTTP $code): $message"
            else -> "$prefix (HTTP $code)."
        }
    }
}
