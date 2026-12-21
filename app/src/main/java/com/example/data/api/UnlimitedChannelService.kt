package com.example.data.api

import android.util.Base64
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class ServerChannel(
    val id: String,
    val name: String,
    val logoUrl: String?,
    val streamType: String?,
    val category: String?,
    val description: String? = null,
    val currentShow: String? = null,
    val nextShow: String? = null,
    val resolution: String? = null,
    val viewersCount: Int? = null
)

data class PlayStreamInfo(
    val streamType: String,
    val streamUrl: String,
    val clearKeyId: String? = null,
    val clearKey: String? = null,
    val channelId: String? = null,
    val channelName: String? = null,
    val headers: Map<String, String> = emptyMap()
) {
    /**
     * Converts hex (or UUID-formatted hex) keyId and key to W3C ClearKey JSON Web Key Set (JWKS)
     * format expected by ExoPlayer's LocalMediaDrmCallback.
     */
    fun buildClearKeyJwksJson(): String? {
        val kidClean = clearKeyId?.trim()?.replace("-", "")?.takeIf { it.isNotEmpty() } ?: return null
        val keyClean = clearKey?.trim()?.replace("-", "")?.takeIf { it.isNotEmpty() } ?: return null
        if (kidClean.length % 2 != 0 || keyClean.length % 2 != 0) return null

        return try {
            val kidBytes = hexStringToByteArray(kidClean)
            val keyBytes = hexStringToByteArray(keyClean)
            val kidB64 = Base64.encodeToString(
                kidBytes,
                Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP
            )
            val keyB64 = Base64.encodeToString(
                keyBytes,
                Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP
            )
            """{"keys":[{"kty":"oct","k":"$keyB64","kid":"$kidB64"}],"type":"temporary"}"""
        } catch (_: Throwable) {
            null
        }
    }

    private fun hexStringToByteArray(s: String): ByteArray {
        val len = s.length
        val data = ByteArray(len / 2)
        var i = 0
        while (i < len) {
            val hi = Character.digit(s[i], 16)
            val lo = Character.digit(s[i + 1], 16)
            require(hi >= 0 && lo >= 0) { "Invalid hex character" }
            data[i / 2] = ((hi shl 4) + lo).toByte()
            i += 2
        }
        return data
    }
}

object UnlimitedChannelService {
    private const val TAG = "UnlimitedChannelService"
    const val BASE_URL = "https://unlimitedtv.online"
    const val BASE_HOST = "unlimitedtv.online"
    const val API_KEY = "utv_live_4b30271f92064c2309e2bda250b1e12c77d3e1233eb854a9"
    const val USER_AGENT = "YALLYMOVIES PLUS / 1.0 (Android)"
    private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    /**
     * Fetches the live channel catalog from GET https://unlimitedtv.online/api/v1/channels
     */
    suspend fun fetchChannels(): Result<List<ServerChannel>> = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url("$BASE_URL/api/v1/channels")
                .header("x-api-key", API_KEY)
                .header("Accept", "application/json")
                .header("User-Agent", USER_AGENT)
                .get()
                .build()

            client.newCall(request).execute().use { response ->
                val bodyString = response.body?.string().orEmpty().trim()
                Log.d(TAG, "GET /api/v1/channels HTTP ${response.code}")

                if (!response.isSuccessful) {
                    val errMsg = extractErrorMessage(bodyString) ?: "HTTP ${response.code}: ${response.message}"
                    return@withContext Result.failure(Exception(errMsg))
                }

                if (bodyString.isEmpty()) {
                    return@withContext Result.success(emptyList())
                }

                val channelsArray: JSONArray? = when {
                    bodyString.startsWith("[") -> runCatching { JSONArray(bodyString) }.getOrNull()
                    bodyString.startsWith("{") -> {
                        val json = runCatching { JSONObject(bodyString) }.getOrNull()
                            ?: return@withContext Result.failure(Exception("Jibu la chaneli si JSON sahihi."))
                        json.optJSONArray("channels")
                            ?: json.optJSONArray("data")
                            ?: json.optJSONObject("data")?.optJSONArray("channels")
                            ?: json.optJSONArray("items")
                            ?: json.optJSONArray("results")
                    }
                    else -> null
                }

                if (channelsArray == null) {
                    return@withContext Result.success(emptyList())
                }

                val list = ArrayList<ServerChannel>(channelsArray.length())
                for (i in 0 until channelsArray.length()) {
                    val obj = channelsArray.optJSONObject(i) ?: continue
                    val id = obj.optString("id")
                        .ifBlank { obj.optString("slug") }
                        .ifBlank { obj.optString("channel") }
                        .ifBlank { obj.optString("channel_id") }
                        .ifBlank { obj.optString("stream_id") }
                        .ifBlank { obj.optString("key") }
                        .trim()
                    if (id.isEmpty()) continue

                    val name = pickFirstNonBlank(obj, "name", "title", "label", "channel_name", "channelName")
                        ?: id.replace("-", " ").replace("_", " ").replaceFirstChar { it.uppercase() }

                    val rawCover = extractCoverUrl(obj)
                    val logoUrl = normalizeAssetUrl(rawCover)
                    val streamType = pickFirstNonBlank(obj, "stream_type", "streamType", "type", "format", "protocol")?.lowercase()
                    val category = pickFirstNonBlank(obj, "category", "category_name", "categoryName", "group", "group_title", "genre")
                    val description = pickFirstNonBlank(obj, "description", "desc", "about", "summary", "synopsis", "info")
                    val currentShow = pickFirstNonBlank(obj, "current_show", "currentShow", "now_playing", "nowPlaying", "current_program", "program", "epg_now", "show")
                    val nextShow = pickFirstNonBlank(obj, "next_show", "nextShow", "upcoming", "next_program", "epg_next")
                    val resolution = pickFirstNonBlank(obj, "resolution", "quality", "video_quality", "format_label")
                    val viewersCount = listOf("viewers_count", "viewersCount", "viewers", "watching", "live_viewers")
                        .firstNotNullOfOrNull { key ->
                            if (obj.has(key)) obj.optInt(key, -1).takeIf { it > 0 } else null
                        }

                    list.add(
                        ServerChannel(
                            id = id,
                            name = name.trim(),
                            logoUrl = logoUrl,
                            streamType = streamType,
                            category = category,
                            description = description,
                            currentShow = currentShow,
                            nextShow = nextShow,
                            resolution = resolution,
                            viewersCount = viewersCount
                        )
                    )
                }
                Result.success(list)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch channels from unlimitedtv.online", e)
            Result.failure(e)
        }
    }

    /**
     * Requests a playable stream URL via POST https://unlimitedtv.online/api/v1/stream
     * Body: {"channel": "<channelId>"}
     */
    suspend fun getPlayStream(channelId: String): Result<PlayStreamInfo> = withContext(Dispatchers.IO) {
        val cleanId = channelId.trim()
        if (cleanId.isEmpty()) {
            return@withContext Result.failure(Exception("Channel ID haipo."))
        }

        val primaryResult = requestStreamInternal(cleanId)
        if (primaryResult.isSuccess) return@withContext primaryResult

        // Fallback once for legacy hyphenated IDs (e.g. "azam-sport-1" -> "azamsport1")
        val compactId = cleanId.replace("-", "").replace("_", "")
        if (compactId != cleanId && compactId.isNotEmpty()) {
            val fallbackResult = requestStreamInternal(compactId)
            if (fallbackResult.isSuccess) return@withContext fallbackResult
        }

        primaryResult
    }

    private fun requestStreamInternal(channelSlug: String): Result<PlayStreamInfo> {
        return try {
            val payload = JSONObject().apply {
                put("channel", channelSlug)
            }.toString().toRequestBody(JSON_MEDIA_TYPE)

            val request = Request.Builder()
                .url("$BASE_URL/api/v1/stream")
                .header("x-api-key", API_KEY)
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .header("User-Agent", USER_AGENT)
                .post(payload)
                .build()

            client.newCall(request).execute().use { response ->
                val bodyString = response.body?.string().orEmpty().trim()
                Log.d(TAG, "POST /api/v1/stream HTTP ${response.code} for channel=$channelSlug")

                val json = if (bodyString.startsWith("{")) {
                    runCatching { JSONObject(bodyString) }.getOrNull()
                } else null

                if (!response.isSuccessful) {
                    val errMsg = json?.let { extractErrorMessage(it) }
                        ?: "HTTP ${response.code}: ${response.message}"
                    return Result.failure(Exception(errMsg))
                }

                if (json == null) {
                    return Result.failure(Exception("Jibu la stream si JSON sahihi kwa $channelSlug."))
                }

                if (json.has("success") && !json.optBoolean("success", true)) {
                    val errMsg = extractErrorMessage(json) ?: "Imeshindwa kupata stream ya $channelSlug."
                    return Result.failure(Exception(errMsg))
                }

                val target = json.optJSONObject("data")
                    ?: json.optJSONObject("stream")
                    ?: json.optJSONObject("result")
                    ?: json

                val streamUrl = pickFirstNonBlank(
                    target,
                    "stream_url", "streamUrl", "url", "playback_url",
                    "hls_url", "hls", "mpd_url", "mpd", "manifest_url", "manifest", "src", "link"
                ) ?: pickFirstNonBlank(
                    json,
                    "stream_url", "streamUrl", "url", "playback_url",
                    "hls_url", "hls", "mpd_url", "mpd", "manifest_url", "manifest", "src", "link"
                ).orEmpty()

                if (streamUrl.isBlank() || (!streamUrl.startsWith("http://") && !streamUrl.startsWith("https://"))) {
                    return Result.failure(Exception("Stream URL haikupatikana kwa chaneli $channelSlug."))
                }

                val rawType = (pickFirstNonBlank(target, "stream_type", "streamType", "type", "format")
                    ?: pickFirstNonBlank(json, "stream_type", "streamType", "type", "format"))
                    ?.lowercase()
                val streamType = when {
                    !rawType.isNullOrBlank() -> rawType
                    streamUrl.contains(".mpd", ignoreCase = true) -> "dash"
                    streamUrl.contains(".m3u8", ignoreCase = true) -> "hls"
                    else -> "hls"
                }

                val (keyId, key) = extractClearKey(target, json)
                val headers = extractHeaders(target.optJSONObject("headers") ?: json.optJSONObject("headers"))

                val channelObj = target.optJSONObject("channel") ?: json.optJSONObject("channel")
                val chId = channelObj?.optString("id")?.takeIf { it.isNotBlank() && it != "null" }
                    ?: pickFirstNonBlank(target, "channel_id", "channelId")
                    ?: channelSlug
                val chName = channelObj?.optString("name")?.takeIf { it.isNotBlank() && it != "null" }
                    ?: pickFirstNonBlank(target, "name", "channel_name", "title")

                Result.success(
                    PlayStreamInfo(
                        streamType = streamType,
                        streamUrl = streamUrl,
                        clearKeyId = keyId,
                        clearKey = key,
                        channelId = chId,
                        channelName = chName,
                        headers = headers
                    )
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch play stream for $channelSlug", e)
            Result.failure(e)
        }
    }

    private fun extractClearKey(primary: JSONObject, root: JSONObject): Pair<String?, String?> {
        val sources = listOfNotNull(
            primary.optJSONObject("drm")?.optJSONObject("clearkey"),
            primary.optJSONObject("drm")?.optJSONObject("clearKey"),
            primary.optJSONObject("clearkey"),
            primary.optJSONObject("clearKey"),
            primary.optJSONObject("drm"),
            root.optJSONObject("drm")?.optJSONObject("clearkey"),
            root.optJSONObject("drm")?.optJSONObject("clearKey"),
            root.optJSONObject("clearkey"),
            root.optJSONObject("clearKey"),
            primary,
            root
        )

        for (obj in sources) {
            val kid = pickFirstNonBlank(obj, "keyId", "key_id", "kid")
            val k = pickFirstNonBlank(obj, "key", "keyValue", "key_value")
            if (!kid.isNullOrBlank() && !k.isNullOrBlank()) {
                return kid to k
            }
        }

        val combined = pickFirstNonBlank(primary, "drm_key", "clearkey", "clearKey")
            ?: pickFirstNonBlank(root, "drm_key", "clearkey", "clearKey")
        if (!combined.isNullOrBlank() && combined.contains(":")) {
            val parts = combined.split(":", limit = 2)
            if (parts[0].isNotBlank() && parts[1].isNotBlank()) {
                return parts[0].trim() to parts[1].trim()
            }
        }

        // Also handle {"clearKeys": {"<kidHex>": "<keyHex>"}} format
        val keyMapCandidates = listOfNotNull(
            primary.optJSONObject("drm")?.optJSONObject("clearKeys"),
            primary.optJSONObject("drm")?.optJSONObject("clearkeys"),
            primary.optJSONObject("clearKeys"),
            primary.optJSONObject("clearkeys"),
            root.optJSONObject("drm")?.optJSONObject("clearKeys"),
            root.optJSONObject("clearKeys")
        )
        for (mapObj in keyMapCandidates) {
            val firstKid = mapObj.keys().takeIf { it.hasNext() }?.next()
            if (!firstKid.isNullOrBlank()) {
                val firstKey = mapObj.optString(firstKid, "").trim()
                if (firstKey.isNotBlank() && firstKey != "null") {
                    return firstKid.trim() to firstKey
                }
            }
        }

        return null to null
    }

    private fun extractHeaders(headersObj: JSONObject?): Map<String, String> {
        if (headersObj == null) return emptyMap()
        val map = mutableMapOf<String, String>()
        val keys = headersObj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val v = headersObj.optString(k, "").trim()
            if (k.isNotBlank() && v.isNotBlank() && v != "null") {
                map[k] = v
            }
        }
        return map
    }

    private fun extractCoverUrl(obj: JSONObject): String? {
        val direct = pickFirstNonBlank(
            obj,
            "cover_url", "coverUrl", "cover",
            "poster_url", "posterUrl", "poster",
            "banner_url", "bannerUrl", "banner",
            "logo_url", "logoUrl", "logo",
            "image_url", "imageUrl", "image",
            "thumbnail_url", "thumbnailUrl", "thumbnail", "thumb",
            "backdrop_url", "backdropUrl", "backdrop",
            "icon_url", "iconUrl", "icon", "artwork", "avatar"
        )
        if (!direct.isNullOrBlank()) return direct

        // Handle nested objects such as {"cover": {"url": "..."}} or {"images": {"logo": "..."}}
        val nestedKeys = listOf("cover", "poster", "banner", "logo", "image", "images", "media", "thumbnail")
        for (nestedKey in nestedKeys) {
            val nested = obj.optJSONObject(nestedKey) ?: continue
            val url = pickFirstNonBlank(nested, "url", "src", "href", "cover", "poster", "banner", "logo", "image", "thumbnail")
            if (!url.isNullOrBlank()) return url
        }
        return null
    }

    /**
     * Converts relative paths returned by unlimitedtv.online (e.g. "/logos/azamsport1.png")
     * into full HTTPS URLs so Coil can load them reliably.
     */
    fun normalizeAssetUrl(raw: String?): String? {
        val value = raw?.trim()?.takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) } ?: return null
        return when {
            value.startsWith("https://", ignoreCase = true) -> value
            value.startsWith("http://", ignoreCase = true) -> value
            value.startsWith("//") -> "https:$value"
            value.startsWith("/") -> "$BASE_URL$value"
            else -> "$BASE_URL/$value"
        }
    }

    private fun pickFirstNonBlank(obj: JSONObject, vararg keys: String): String? {
        for (k in keys) {
            val v = obj.optString(k, "").trim()
            if (v.isNotEmpty() && v != "null" && !v.startsWith("{") && !v.startsWith("[")) return v
        }
        return null
    }

    private fun extractErrorMessage(bodyString: String): String? {
        if (!bodyString.startsWith("{")) return null
        val json = runCatching { JSONObject(bodyString) }.getOrNull() ?: return null
        return extractErrorMessage(json)
    }

    private fun extractErrorMessage(json: JSONObject): String? {
        return pickFirstNonBlank(json, "error", "message", "detail")
    }
}
