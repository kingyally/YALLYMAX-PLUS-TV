package com.example.data.api

import com.example.data.model.ApiBrowseResult
import com.example.data.model.ApiCaption
import com.example.data.model.ApiHomeBanner
import com.example.data.model.ApiHomeShelf
import com.example.data.model.ApiHomepageData
import com.example.data.model.ApiMediaDetail
import com.example.data.model.ApiMediaItem
import com.example.data.model.ApiRankingCategory
import com.example.data.model.ApiSearchSuggestion
import com.example.data.model.ApiSeasonInfo
import com.example.data.model.ApiSeasonsResult
import com.example.data.model.ApiStaffProfile
import com.example.data.model.ApiStar
import com.example.data.model.ApiStreamOption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

object MovieApiService {

    const val BASE_URL = "https://movieapi.xcasper.tech/api"

    /**
     * Standard Android Chrome User-Agent required by movieapi.xcasper.tech
     * for both API JSON requests and Media3 ExoPlayer stream requests.
     */
    const val BROWSER_USER_AGENT =
        "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(18, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .followRedirects(true)
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .header("User-Agent", BROWSER_USER_AGENT)
                .header("Accept", "application/json, text/plain, */*")
                .build()
            chain.proceed(request)
        }
        .build()

    private suspend fun getJson(
        path: String,
        params: Map<String, String> = emptyMap()
    ): Result<JSONObject> = withContext(Dispatchers.IO) {
        runCatching {
            val urlBuilder = "$BASE_URL/$path".toHttpUrl().newBuilder()
            params.forEach { (k, v) ->
                if (v.isNotBlank()) urlBuilder.addQueryParameter(k, v)
            }
            val request = Request.Builder().url(urlBuilder.build()).get().build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IOException("HTTP ${response.code}: ${body.take(120)}")
                }
                if (body.isBlank()) {
                    throw IOException("Empty response from server")
                }
                JSONObject(body)
            }
        }
    }

    suspend fun fetchHomepage(): Result<ApiHomepageData> = runCatching {
        val root = getJson("homepage").getOrThrow()
        val data = root.optJSONObject("data") ?: return@runCatching ApiHomepageData(emptyList(), emptyList())
        val opList = data.optJSONArray("operatingList") ?: JSONArray()

        val banners = mutableListOf<ApiHomeBanner>()
        val shelves = mutableListOf<ApiHomeShelf>()

        for (i in 0 until opList.length()) {
            val entry = opList.optJSONObject(i) ?: continue
            val type = entry.optString("type")
            val title = entry.optString("title")

            if (type == "BANNER") {
                val bannerObj = entry.optJSONObject("banner") ?: continue
                val items = bannerObj.optJSONArray("items") ?: continue
                for (j in 0 until items.length()) {
                    val b = items.optJSONObject(j) ?: continue
                    val subjectObj = b.optJSONObject("subject")
                    val subject = subjectObj?.let { parseMediaItem(it) }
                    val imgUrl = b.optJSONObject("image")?.optString("url").orEmpty()
                        .ifBlank { subject?.coverUrl.orEmpty() }
                    val sid = b.optString("subjectId").ifBlank { subject?.subjectId.orEmpty() }
                    if (sid.isNotBlank() && imgUrl.isNotBlank()) {
                        banners.add(
                            ApiHomeBanner(
                                id = b.optString("id", sid),
                                title = b.optString("title").ifBlank { subject?.title.orEmpty() },
                                imageUrl = imgUrl,
                                subjectId = sid,
                                subjectType = b.optInt("subjectType", subject?.subjectType ?: 1),
                                subject = subject
                            )
                        )
                    }
                }
            } else {
                val subjectsArr = entry.optJSONArray("subjects") ?: continue
                val subjects = parseMediaList(subjectsArr)
                if (subjects.isNotEmpty() && title.isNotBlank()) {
                    shelves.add(ApiHomeShelf(title = title, type = type, subjects = subjects))
                }
            }
        }
        ApiHomepageData(banners = banners, shelves = shelves)
    }

    suspend fun fetchTrending(page: Int = 0, perPage: Int = 18): Result<List<ApiMediaItem>> = runCatching {
        val root = getJson("trending", mapOf("page" to page.toString(), "perPage" to perPage.toString())).getOrThrow()
        val data = root.optJSONObject("data") ?: return@runCatching emptyList()
        val arr = data.optJSONArray("subjectList") ?: data.optJSONArray("items") ?: JSONArray()
        parseMediaList(arr)
    }

    suspend fun fetchHot(): Result<Pair<List<ApiMediaItem>, List<ApiMediaItem>>> = runCatching {
        val root = getJson("hot").getOrThrow()
        val data = root.optJSONObject("data") ?: return@runCatching Pair(emptyList(), emptyList())
        val movies = parseMediaList(data.optJSONArray("movie") ?: JSONArray())
        val tv = parseMediaList(data.optJSONArray("tv") ?: JSONArray())
        Pair(movies, tv)
    }

    suspend fun fetchPopularSearches(): Result<List<String>> = runCatching {
        val root = getJson("popular-search").getOrThrow()
        val data = root.optJSONObject("data") ?: return@runCatching emptyList()
        val arr = data.optJSONArray("everyoneSearch") ?: JSONArray()
        val out = mutableListOf<String>()
        for (i in 0 until arr.length()) {
            val title = arr.optJSONObject(i)?.optString("title").orEmpty().trim()
            if (title.isNotEmpty()) out.add(title)
        }
        out
    }

    suspend fun fetchSuggestions(keyword: String): Result<List<ApiSearchSuggestion>> = runCatching {
        if (keyword.isBlank()) return@runCatching emptyList()
        val root = getJson("search/suggest", mapOf("keyword" to keyword.trim())).getOrThrow()
        val data = root.optJSONObject("data") ?: return@runCatching emptyList()
        val arr = data.optJSONArray("items") ?: JSONArray()
        val out = mutableListOf<ApiSearchSuggestion>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val word = obj.optString("word").trim()
            val subject = obj.optJSONObject("subject")?.let { parseMediaItem(it) }
            if (word.isNotEmpty() || subject != null) {
                out.add(
                    ApiSearchSuggestion(
                        word = word.ifEmpty { subject?.title.orEmpty() },
                        type = obj.optInt("type", 0),
                        subject = subject
                    )
                )
            }
        }
        out
    }

    suspend fun search(
        keyword: String,
        page: Int = 1,
        perPage: Int = 20,
        subjectType: Int = 0 // 0 = All, 1 = Movie, 2 = TV
    ): Result<ApiBrowseResult> = runCatching {
        val params = mutableMapOf(
            "keyword" to keyword.trim(),
            "page" to page.toString(),
            "perPage" to perPage.toString()
        )
        if (subjectType > 0) params["subjectType"] = subjectType.toString()
        val root = getJson("search", params).getOrThrow()
        parseBrowseData(root.optJSONObject("data"), page)
    }

    suspend fun fetchDetail(subjectId: String): Result<ApiMediaDetail> = runCatching {
        val root = getJson("detail", mapOf("subjectId" to subjectId)).getOrThrow()
        val data = root.optJSONObject("data") ?: throw IOException("Details unavailable")
        val subjectObj = data.optJSONObject("subject") ?: throw IOException("Subject missing")
        val subject = parseMediaItem(subjectObj)

        val starsArr = data.optJSONArray("stars") ?: JSONArray()
        val stars = mutableListOf<ApiStar>()
        for (i in 0 until starsArr.length()) {
            val s = starsArr.optJSONObject(i) ?: continue
            val staffId = s.optString("staffId")
            val name = s.optString("name")
            if (name.isNotBlank()) {
                stars.add(
                    ApiStar(
                        staffId = staffId,
                        staffType = s.optString("staffType"),
                        name = name,
                        character = s.optString("character"),
                        avatarUrl = s.optString("avatarUrl"),
                        detailPath = s.optString("detailPath")
                    )
                )
            }
        }

        val stills = mutableListOf<String>()
        val stillsObj = subjectObj.optJSONObject("stills")
        if (stillsObj != null) {
            val url = stillsObj.optString("url")
            if (url.isNotBlank()) stills.add(url)
        }

        val resObj = data.optJSONObject("resource")
        val seasonsArr = resObj?.optJSONArray("seasons")
        val totalSeasons = seasonsArr?.length() ?: 0
        var totalEps = 0
        if (seasonsArr != null) {
            for (i in 0 until seasonsArr.length()) {
                val seObj = seasonsArr.optJSONObject(i) ?: continue
                totalEps += seObj.optInt("maxEp", 0)
            }
        }

        ApiMediaDetail(
            subject = subject,
            stars = stars,
            stillsUrls = stills,
            totalSeasons = totalSeasons,
            totalEpisodes = totalEps,
            ratingCount = subjectObj.optInt("imdbRatingCount", 0),
            source = resObj?.optString("source").orEmpty()
        )
    }

    suspend fun fetchRecommendations(
        subjectId: String,
        page: Int = 1,
        perPage: Int = 12
    ): Result<List<ApiMediaItem>> = runCatching {
        val primary = getJson(
            "detail-recommendations",
            mapOf("subjectId" to subjectId, "page" to page.toString(), "perPage" to perPage.toString())
        )
        val root = primary.getOrElse {
            getJson(
                "recommend",
                mapOf("subjectId" to subjectId, "page" to page.toString(), "perPage" to perPage.toString())
            ).getOrThrow()
        }
        val data = root.optJSONObject("data") ?: return@runCatching emptyList()
        val items = data.optJSONArray("items") ?: data.optJSONArray("subjectList") ?: JSONArray()
        parseMediaList(items)
    }

    suspend fun fetchSeasons(subjectId: String): Result<ApiSeasonsResult> = runCatching {
        val root = getJson("seasons", mapOf("subjectId" to subjectId)).getOrThrow()
        val data = root.optJSONObject("data") ?: return@runCatching ApiSeasonsResult("", 0, 0, emptyList())
        val arr = data.optJSONArray("seasons") ?: JSONArray()
        val seasons = mutableListOf<ApiSeasonInfo>()
        for (i in 0 until arr.length()) {
            val s = arr.optJSONObject(i) ?: continue
            val resArr = s.optJSONArray("resolutions") ?: JSONArray()
            val resolutions = mutableListOf<Int>()
            for (j in 0 until resArr.length()) {
                val r = resArr.optInt(j, 0)
                if (r > 0) resolutions.add(r)
            }
            seasons.add(
                ApiSeasonInfo(
                    seasonNumber = s.optInt("season", i + 1),
                    episodeCount = s.optInt("episodes", 0),
                    resolutions = resolutions
                )
            )
        }
        ApiSeasonsResult(
            detailPath = data.optString("detailPath"),
            totalSeasons = data.optInt("totalSeasons", seasons.size),
            totalEpisodes = data.optInt("totalEpisodes", seasons.sumOf { it.episodeCount }),
            seasons = seasons
        )
    }

    suspend fun fetchPlayStreams(
        subjectId: String,
        detailPath: String = "",
        season: Int = 0,
        episode: Int = 0
    ): Result<List<ApiStreamOption>> = runCatching {
        val params = mutableMapOf("subjectId" to subjectId)
        if (detailPath.isNotBlank()) params["detailPath"] = detailPath
        if (season > 0) params["se"] = season.toString()
        if (episode > 0) params["ep"] = episode.toString()

        val root = getJson("play", params).getOrThrow()
        val data = root.optJSONObject("data") ?: return@runCatching emptyList()
        val arr = data.optJSONArray("streams") ?: JSONArray()
        val out = mutableListOf<ApiStreamOption>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val resStr = obj.optString("resolutions", "360")
            val resInt = resStr.filter { it.isDigit() }.toIntOrNull() ?: obj.optInt("resolution", 360)
            val proxy = obj.optString("proxyUrl")
            val dl = obj.optString("downloadUrl").ifBlank {
                if (proxy.isNotBlank()) "$proxy&download=1" else ""
            }
            val direct = obj.optString("url")
            if (proxy.isNotBlank() || direct.isNotBlank()) {
                out.add(
                    ApiStreamOption(
                        id = obj.optString("id", "$subjectId-$resInt"),
                        format = obj.optString("format", "MP4"),
                        resolution = resInt,
                        sizeBytes = obj.optString("size").toLongOrNull() ?: obj.optLong("size", 0L),
                        durationSeconds = obj.optInt("duration", 0),
                        codecName = obj.optString("codecName"),
                        vipLocked = obj.optBoolean("vipLocked", false),
                        proxyUrl = proxy,
                        downloadUrl = dl,
                        directUrl = direct
                    )
                )
            }
        }
        // Sort ascending by resolution so 360p/480p fast proxy starts reliably, user can switch higher
        out.sortedBy { it.resolution }
    }

    suspend fun fetchCaptions(subjectId: String, streamId: String): Result<List<ApiCaption>> = runCatching {
        if (streamId.isBlank()) return@runCatching emptyList()
        val root = getJson(
            "captions",
            mapOf("subjectId" to subjectId, "streamId" to streamId)
        ).getOrThrow()
        val data = root.optJSONObject("data") ?: return@runCatching emptyList()
        val arr = data.optJSONArray("captions") ?: JSONArray()
        val out = mutableListOf<ApiCaption>()
        for (i in 0 until arr.length()) {
            val c = arr.optJSONObject(i) ?: continue
            val url = c.optString("url")
            if (url.isNotBlank()) {
                out.add(
                    ApiCaption(
                        id = c.optString("id"),
                        languageCode = c.optString("lan"),
                        languageName = c.optString("lanName").ifBlank { c.optString("lan") },
                        url = url
                    )
                )
            }
        }
        out
    }

    suspend fun browse(
        channelId: Int = 1,
        genre: String = "",
        country: String = "",
        year: String = "",
        sort: String = "Latest",
        page: Int = 1,
        perPage: Int = 24
    ): Result<ApiBrowseResult> = runCatching {
        val params = mutableMapOf(
            "channelId" to channelId.toString(),
            "sort" to sort,
            "page" to page.toString(),
            "perPage" to perPage.toString()
        )
        if (genre.isNotBlank() && genre != "All") params["genre"] = genre
        if (country.isNotBlank() && country != "All") params["country"] = country
        if (year.isNotBlank() && year != "All") params["year"] = year
        val root = getJson("browse", params).getOrThrow()
        parseBrowseData(root.optJSONObject("data"), page)
    }

    suspend fun fetchTvSeries(
        genre: String = "",
        sort: String = "Latest",
        page: Int = 1,
        perPage: Int = 24
    ): Result<ApiBrowseResult> = runCatching {
        val params = mutableMapOf("page" to page.toString(), "perPage" to perPage.toString(), "sort" to sort)
        if (genre.isNotBlank() && genre != "All") params["genre"] = genre
        val root = getJson("tv-series", params).getOrThrow()
        parseBrowseData(root.optJSONObject("data"), page)
    }

    suspend fun fetchAnimatedSeries(
        country: String = "",
        sort: String = "Latest",
        page: Int = 1
    ): Result<ApiBrowseResult> = runCatching {
        val params = mutableMapOf("page" to page.toString(), "sort" to sort)
        if (country.isNotBlank() && country != "All") params["country"] = country
        val root = getJson("animated-series", params).getOrThrow()
        parseBrowseData(root.optJSONObject("data"), page)
    }

    suspend fun fetchKdrama(page: Int = 1, perPage: Int = 24): Result<ApiBrowseResult> = runCatching {
        val root = getJson("kdrama", mapOf("page" to page.toString(), "perPage" to perPage.toString())).getOrThrow()
        parseBrowseData(root.optJSONObject("data"), page)
    }

    suspend fun fetchRankingList(): Result<List<ApiRankingCategory>> = runCatching {
        val root = getJson("ranking-list").getOrThrow()
        val data = root.optJSONObject("data") ?: return@runCatching emptyList()
        val arr = data.optJSONArray("rankingList") ?: JSONArray()
        val out = mutableListOf<ApiRankingCategory>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val id = obj.optString("id")
            val name = obj.optString("name")
            if (id.isNotBlank() && name.isNotBlank()) {
                out.add(ApiRankingCategory(id = id, name = name, path = obj.optString("path")))
            }
        }
        out
    }

    suspend fun fetchRanking(id: String): Result<List<ApiMediaItem>> = runCatching {
        val root = getJson("ranking", mapOf("id" to id)).getOrThrow()
        val data = root.optJSONObject("data") ?: return@runCatching emptyList()
        val arr = data.optJSONArray("subjectList") ?: data.optJSONArray("items") ?: JSONArray()
        parseMediaList(arr)
    }

    suspend fun fetchStaffDetail(staffId: String): Result<ApiStaffProfile> = runCatching {
        val root = getJson("staff/detail", mapOf("staffId" to staffId)).getOrThrow()
        val data = root.optJSONObject("data") ?: throw IOException("Staff profile unavailable")
        val rolesArr = data.optJSONArray("staffType") ?: JSONArray()
        val roles = mutableListOf<String>()
        for (i in 0 until rolesArr.length()) {
            val role = rolesArr.optString(i)
            if (role.isNotBlank()) roles.add(role)
        }
        ApiStaffProfile(
            staffId = data.optString("staffId", staffId),
            name = data.optString("name"),
            description = data.optString("description"),
            avatarUrl = data.optString("avatarUrl"),
            born = data.optString("born"),
            roles = roles
        )
    }

    suspend fun fetchStaffWorks(staffId: String, page: Int = 1, perPage: Int = 16): Result<ApiBrowseResult> =
        runCatching {
            val root = getJson(
                "staff/works",
                mapOf("staffId" to staffId, "page" to page.toString(), "perPage" to perPage.toString())
            ).getOrThrow()
            parseBrowseData(root.optJSONObject("data"), page)
        }

    suspend fun searchShowBox(keyword: String, type: String = "movie"): Result<List<ApiMediaItem>> = runCatching {
        val root = getJson(
            "showbox/search",
            mapOf("keyword" to keyword.trim(), "type" to type, "pagelimit" to "15")
        ).getOrThrow()
        val arr = root.optJSONArray("data") ?: return@runCatching emptyList()
        val out = mutableListOf<ApiMediaItem>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val id = obj.optString("id")
            val title = obj.optString("title")
            if (id.isNotBlank() && title.isNotBlank()) {
                val boxType = obj.optInt("box_type", if (type == "tv") 2 else 1)
                val poster = obj.optString("poster").ifBlank { obj.optString("poster_min") }
                out.add(
                    ApiMediaItem(
                        subjectId = "sb_$id",
                        subjectType = if (boxType == 2) 2 else 1,
                        title = title,
                        description = obj.optString("description"),
                        releaseDate = obj.optString("year"),
                        genre = obj.optString("cats").ifBlank { obj.optString("actors") },
                        coverUrl = poster,
                        rating = obj.optString("imdb_rating"),
                        isShowBox = true,
                        showBoxId = id
                    )
                )
            }
        }
        out
    }

    suspend fun fetchShowBoxStreams(showBoxId: String, isTv: Boolean): Result<List<ApiStreamOption>> = runCatching {
        val type = if (isTv) "tv" else "movie"
        val root = getJson("stream", mapOf("id" to showBoxId, "type" to type)).getOrThrow()
        val data = root.optJSONObject("data") ?: return@runCatching emptyList()
        val arr = data.optJSONArray("streams") ?: JSONArray()
        val out = mutableListOf<ApiStreamOption>()
        for (i in 0 until arr.length()) {
            val s = arr.optJSONObject(i) ?: continue
            val proxy = s.optString("proxyUrl").ifBlank { s.optString("url") }
            val qualityStr = s.optString("quality", "720")
            val quality = qualityStr.filter { it.isDigit() }.toIntOrNull() ?: 720
            if (proxy.isNotBlank()) {
                out.add(
                    ApiStreamOption(
                        id = "sb-$showBoxId-$quality-$i",
                        format = s.optString("format", "MP4"),
                        resolution = quality,
                        sizeBytes = s.optString("size").toLongOrNull() ?: 0L,
                        durationSeconds = s.optInt("duration", 0),
                        proxyUrl = proxy,
                        downloadUrl = if (proxy.contains("?")) "$proxy&download=1" else "$proxy?download=1"
                    )
                )
            }
        }
        out.sortedBy { it.resolution }
    }

    private fun parseBrowseData(data: JSONObject?, page: Int): ApiBrowseResult {
        if (data == null) return ApiBrowseResult(emptyList(), page, false, 0)
        val arr = data.optJSONArray("items") ?: data.optJSONArray("subjectList") ?: JSONArray()
        val items = parseMediaList(arr)
        val pager = data.optJSONObject("pager")
        val hasMore = pager?.optBoolean("hasMore", items.size >= 18) ?: false
        val total = pager?.optInt("totalCount", items.size) ?: items.size
        return ApiBrowseResult(items = items, page = page, hasMore = hasMore, totalCount = total)
    }

    private fun parseMediaList(array: JSONArray): List<ApiMediaItem> {
        val out = mutableListOf<ApiMediaItem>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val item = parseMediaItem(obj)
            if (item.subjectId.isNotBlank() && item.title.isNotBlank()) {
                out.add(item)
            }
        }
        return out
    }

    private fun parseMediaItem(obj: JSONObject): ApiMediaItem {
        val coverUrl = obj.optJSONObject("cover")?.optString("url").orEmpty()
            .ifBlank { obj.optString("poster") }
        val trailerObj = obj.optJSONObject("trailer")
        val trailerVideoUrl = trailerObj?.optJSONObject("videoAddress")?.optString("url").orEmpty()
        val trailerCover = trailerObj?.optJSONObject("cover")?.optString("url").orEmpty()
        val rating = obj.optString("imdbRatingValue").ifBlank {
            obj.optString("rating")
        }.takeIf { it != "null" && it != "0" && it != "0.0" }.orEmpty()

        return ApiMediaItem(
            subjectId = obj.optString("subjectId"),
            subjectType = obj.optInt("subjectType", 1),
            title = obj.optString("title"),
            description = obj.optString("description"),
            releaseDate = obj.optString("releaseDate"),
            durationSeconds = obj.optInt("duration", 0),
            genre = obj.optString("genre"),
            coverUrl = coverUrl,
            countryName = obj.optString("countryName"),
            rating = rating,
            subtitles = obj.optString("subtitles"),
            hasResource = obj.optBoolean("hasResource", true),
            trailerUrl = trailerVideoUrl,
            trailerCoverUrl = trailerCover,
            detailPath = obj.optString("detailPath"),
            corner = obj.optString("corner")
        )
    }
}
