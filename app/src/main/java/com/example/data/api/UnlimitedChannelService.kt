package com.example.data.api

import android.util.Base64
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class ServerChannel(
    val id: String,
    val name: String,
    val logoUrl: String?,
    val streamType: String?,
    val category: String?
)

data class PlayStreamInfo(
    val streamType: String,
    val streamUrl: String,
    val clearKeyId: String? = null,
    val clearKey: String? = null,
    val channelId: String? = null,
    val channelName: String? = null
) {
    /**
     * Converts hex keyId and key to W3C ClearKey JSON Web Key Set (JWKS) format
     * expected by ExoPlayer's LocalMediaDrmCallback.
     */
    fun buildClearKeyJwksJson(): String? {
        val kidHex = clearKeyId ?: return null
        val keyHex = clearKey ?: return null
        return try {
            val kidBytes = hexStringToByteArray(kidHex)
            val keyBytes = hexStringToByteArray(keyHex)
            val kidB64 = java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(kidBytes)
            val keyB64 = java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(keyBytes)
            """{"keys":[{"kty":"oct","k":"$keyB64","kid":"$kidB64"}],"type":"temporary"}"""
        } catch (e: Throwable) {
            try {
                val kidBytes = hexStringToByteArray(kidHex)
                val keyBytes = hexStringToByteArray(keyHex)
                val kidB64 = android.util.Base64.encodeToString(kidBytes, android.util.Base64.URL_SAFE or android.util.Base64.NO_PADDING or android.util.Base64.NO_WRAP)
                val keyB64 = android.util.Base64.encodeToString(keyBytes, android.util.Base64.URL_SAFE or android.util.Base64.NO_PADDING or android.util.Base64.NO_WRAP)
                """{"keys":[{"kty":"oct","k":"$keyB64","kid":"$kidB64"}],"type":"temporary"}"""
            } catch (ex: Throwable) {
                null
            }
        }
    }

    private fun hexStringToByteArray(s: String): ByteArray {
        val len = s.length
        val data = ByteArray(len / 2)
        var i = 0
        while (i < len) {
            data[i / 2] = ((Character.digit(s[i], 16) shl 4) + Character.digit(s[i + 1], 16)).toByte()
            i += 2
        }
        return data
    }
}

object UnlimitedChannelService {
    private const val TAG = "UnlimitedChannelService"
    private const val BASE_URL = "https://unlimited-server.vercel.app"
    const val API_KEY = "sf_weSiIMK4O1AtjwcWXqCKWiuTVv1PSOZTO4sKVEzGgQ"
    const val PACKAGE_NAME = "com.kingally.app"

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    suspend fun fetchChannels(): Result<List<ServerChannel>> = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url("$BASE_URL/v1/channels")
                .header("x-api-key", API_KEY)
                .header("x-package-name", PACKAGE_NAME)
                .header("User-Agent", "YALLYMAX PLUS TV / 1.0 (Android)")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(Exception("HTTP ${response.code}: ${response.message}"))
                }
                val bodyString = response.body?.string() ?: ""
                val json = JSONObject(bodyString)
                val channelsArray = json.optJSONArray("channels") ?: return@withContext Result.success(emptyList())

                val list = ArrayList<ServerChannel>()
                for (i in 0 until channelsArray.length()) {
                    val obj = channelsArray.getJSONObject(i)
                    list.add(
                        ServerChannel(
                            id = obj.optString("id"),
                            name = obj.optString("name"),
                            logoUrl = obj.optString("logo_url").takeIf { it.isNotEmpty() && it != "null" },
                            streamType = obj.optString("stream_type").takeIf { it.isNotEmpty() && it != "null" },
                            category = obj.optString("category").takeIf { it.isNotEmpty() && it != "null" }
                        )
                    )
                }
                Result.success(list)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch channels", e)
            Result.failure(e)
        }
    }

    suspend fun getPlayStream(channelId: String): Result<PlayStreamInfo> = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url("$BASE_URL/v1/play?id=$channelId")
                .header("x-api-key", API_KEY)
                .header("x-package-name", PACKAGE_NAME)
                .header("User-Agent", "YALLYMAX PLUS TV / 1.0 (Android)")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(Exception("HTTP ${response.code}: ${response.message}"))
                }
                val bodyString = response.body?.string() ?: ""
                val json = JSONObject(bodyString)
                val streamType = json.optString("stream_type", "hls")
                val streamUrl = json.optString("stream_url", "")

                if (streamUrl.isEmpty()) {
                    return@withContext Result.failure(Exception("Stream URL is empty for channel $channelId"))
                }

                val drmObj = json.optJSONObject("drm")
                val clearKeyObj = drmObj?.optJSONObject("clearkey")
                val keyId = clearKeyObj?.optString("keyId")?.takeIf { it.isNotEmpty() }
                val key = clearKeyObj?.optString("key")?.takeIf { it.isNotEmpty() }

                val channelObj = json.optJSONObject("channel")
                val chId = channelObj?.optString("id") ?: channelId
                val chName = channelObj?.optString("name")

                Result.success(
                    PlayStreamInfo(
                        streamType = streamType,
                        streamUrl = streamUrl,
                        clearKeyId = keyId,
                        clearKey = key,
                        channelId = chId,
                        channelName = chName
                    )
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch play stream for $channelId", e)
            Result.failure(e)
        }
    }
}
