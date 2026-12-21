package com.example.data.api

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class AppUpdateConfig(
    val remoteConfigUrl: String = "",
    val minRequiredVersionCode: Int = BuildConfig.VERSION_CODE,
    val latestVersionName: String = BuildConfig.VERSION_NAME,
    val forceUpdateEnabled: Boolean = true,
    val updateUrl: String = AppUpdateService.DEFAULT_PLAY_STORE_URL,
    val updateMessage: String = "Toleo jipya la YALLYMOVIES PLUS lipo tayari! Pakua toleo jipya sasa ili kuendelea kutazama filamu na TV Live.",
    val whatsNew: String = "Muonekano mpya wa kuvutia, kasi kubwa zaidi, na maboresho ya chaneli mubashara."
) {
    val requiresForceUpdate: Boolean
        get() = forceUpdateEnabled && minRequiredVersionCode > BuildConfig.VERSION_CODE
}

object AppUpdateService {
    private const val TAG = "AppUpdateService"
    const val DEFAULT_PLAY_STORE_URL = "https://play.google.com/store/apps/details?id=com.aistudio.sinema.mvapp"
    private const val PLAY_STORE_PACKAGE = "com.aistudio.sinema.mvapp"

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    /**
     * Validates remote update URLs to block unsafe schemes (javascript:, file:, content:, etc.).
     */
    fun isSafeUpdateUrl(url: String): Boolean {
        val trimmed = url.trim().lowercase()
        return trimmed.startsWith("https://") ||
            trimmed.startsWith("http://") ||
            trimmed.startsWith("market://details?id=")
    }

    /**
     * Fetches remote app version requirements JSON over HTTPS.
     */
    suspend fun fetchRemoteUpdateConfig(configUrl: String): Result<AppUpdateConfig> = withContext(Dispatchers.IO) {
        val trimmedUrl = configUrl.trim()
        if (trimmedUrl.isEmpty()) {
            return@withContext Result.failure(Exception("URL ya toleo haijawekwa."))
        }
        if (!trimmedUrl.startsWith("https://")) {
            return@withContext Result.failure(Exception("Tumia kiungo salama cha HTTPS (https://...)."))
        }

        try {
            val request = Request.Builder()
                .url(trimmedUrl)
                .header("Accept", "application/json")
                .header("Cache-Control", "no-cache")
                .header("User-Agent", "YALLYMOVIES PLUS / ${BuildConfig.VERSION_NAME} (Android)")
                .get()
                .build()

            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty().trim()
                if (!response.isSuccessful) {
                    return@withContext Result.failure(Exception("Seva ilirudisha HTTP ${response.code}"))
                }
                val json = runCatching { JSONObject(body) }.getOrNull()
                    ?: return@withContext Result.failure(Exception("Faili la toleo si JSON sahihi."))

                val minVersionCode = when {
                    json.has("min_version_code") -> json.optInt("min_version_code", BuildConfig.VERSION_CODE)
                    json.has("minVersionCode") -> json.optInt("minVersionCode", BuildConfig.VERSION_CODE)
                    json.has("latest_version_code") -> json.optInt("latest_version_code", BuildConfig.VERSION_CODE)
                    json.has("version_code") -> json.optInt("version_code", BuildConfig.VERSION_CODE)
                    else -> BuildConfig.VERSION_CODE
                }

                val latestName = json.optString("latest_version_name", "")
                    .ifBlank { json.optString("latestVersionName", "") }
                    .ifBlank { json.optString("version_name", "") }
                    .ifBlank { minVersionCode.toString() }

                val forceUpdate = when {
                    json.has("force_update") -> json.optBoolean("force_update", true)
                    json.has("forceUpdate") -> json.optBoolean("forceUpdate", true)
                    else -> true
                }

                val rawDownloadUrl = json.optString("update_url", "")
                    .ifBlank { json.optString("updateUrl", "") }
                    .ifBlank { json.optString("download_url", "") }
                    .ifBlank { DEFAULT_PLAY_STORE_URL }
                val safeUrl = if (isSafeUpdateUrl(rawDownloadUrl)) rawDownloadUrl.trim() else DEFAULT_PLAY_STORE_URL

                val msg = json.optString("message", "")
                    .ifBlank { "Toleo jipya la YALLYMOVIES PLUS (v$latestName) lipo tayari! Pakua sasa ili kuendelea kutumia app." }
                val whatsNew = json.optString("whats_new", "")
                    .ifBlank { json.optString("whatsNew", "") }
                    .ifBlank { "Maboresho ya kasi, muonekano mpya, na chaneli mubashara." }

                Result.success(
                    AppUpdateConfig(
                        remoteConfigUrl = trimmedUrl,
                        minRequiredVersionCode = minVersionCode.coerceAtLeast(1),
                        latestVersionName = latestName.trim(),
                        forceUpdateEnabled = forceUpdate,
                        updateUrl = safeUrl,
                        updateMessage = msg.trim(),
                        whatsNew = whatsNew.trim()
                    )
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to check remote app update config", e)
            Result.failure(Exception("Imeshindwa kuangalia toleo jipya: ${e.localizedMessage ?: "Hitilafu ya mtandao"}"))
        }
    }

    /**
     * Opens Google Play Store directly when possible, falling back cleanly to a validated browser URL.
     */
    fun openUpdateUrl(context: Context, rawUrl: String) {
        val candidate = rawUrl.trim().ifEmpty { DEFAULT_PLAY_STORE_URL }
        if (!isSafeUpdateUrl(candidate)) {
            openSafeBrowserUrl(context, DEFAULT_PLAY_STORE_URL)
            return
        }

        if (candidate.contains("play.google.com/store/apps/details", ignoreCase = true)) {
            val pkg = runCatching { Uri.parse(candidate).getQueryParameter("id") }.getOrNull()
                ?.takeIf { it.isNotBlank() } ?: PLAY_STORE_PACKAGE
            val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (runCatching { context.startActivity(marketIntent) }.isSuccess) return
        }

        openSafeBrowserUrl(context, candidate)
    }

    private fun openSafeBrowserUrl(context: Context, url: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }
}
