package com.example.data.model

data class ApiMediaItem(
    val subjectId: String,
    val subjectType: Int = 1, // 1 = Movie, 2 = TV Series
    val title: String,
    val description: String = "",
    val releaseDate: String = "",
    val durationSeconds: Int = 0,
    val genre: String = "",
    val coverUrl: String = "",
    val countryName: String = "",
    val rating: String = "",
    val subtitles: String = "",
    val hasResource: Boolean = true,
    val trailerUrl: String = "",
    val trailerCoverUrl: String = "",
    val detailPath: String = "",
    val corner: String = "",
    val isShowBox: Boolean = false,
    val showBoxId: String = ""
) {
    val isTvSeries: Boolean get() = subjectType == 2
    val year: String get() = if (releaseDate.length >= 4) releaseDate.take(4) else ""
    val formattedDuration: String
        get() {
            if (durationSeconds <= 0) return ""
            val hours = durationSeconds / 3600
            val mins = (durationSeconds % 3600) / 60
            return if (hours > 0) "${hours}h ${mins}m" else "${mins}m"
        }
    val genresList: List<String>
        get() = genre.split(",").map { it.trim() }.filter { it.isNotEmpty() }
}

data class ApiHomeBanner(
    val id: String,
    val title: String,
    val imageUrl: String,
    val subjectId: String,
    val subjectType: Int,
    val subject: ApiMediaItem?
)

data class ApiHomeShelf(
    val title: String,
    val type: String,
    val subjects: List<ApiMediaItem>
)

data class ApiHomepageData(
    val banners: List<ApiHomeBanner>,
    val shelves: List<ApiHomeShelf>
)

data class ApiStar(
    val staffId: String,
    val staffType: String = "",
    val name: String,
    val character: String = "",
    val avatarUrl: String = "",
    val detailPath: String = ""
)

data class ApiMediaDetail(
    val subject: ApiMediaItem,
    val stars: List<ApiStar> = emptyList(),
    val stillsUrls: List<String> = emptyList(),
    val totalSeasons: Int = 0,
    val totalEpisodes: Int = 0,
    val ratingCount: Int = 0,
    val source: String = ""
)

data class ApiSeasonInfo(
    val seasonNumber: Int,
    val episodeCount: Int,
    val resolutions: List<Int> = emptyList()
)

data class ApiSeasonsResult(
    val detailPath: String,
    val totalSeasons: Int,
    val totalEpisodes: Int,
    val seasons: List<ApiSeasonInfo>
)

data class ApiStreamOption(
    val id: String,
    val format: String = "MP4",
    val resolution: Int = 360,
    val sizeBytes: Long = 0L,
    val durationSeconds: Int = 0,
    val codecName: String = "",
    val vipLocked: Boolean = false,
    val proxyUrl: String = "",
    val downloadUrl: String = "",
    val directUrl: String = ""
) {
    val label: String get() = "${resolution}p ${format.uppercase()}"
    val formattedSize: String
        get() {
            if (sizeBytes <= 0L) return ""
            val mb = sizeBytes / (1024.0 * 1024.0)
            return if (mb >= 1024.0) String.format("%.2f GB", mb / 1024.0)
            else String.format("%.0f MB", mb)
        }
    val bestPlayableUrl: String
        get() = proxyUrl.ifBlank { directUrl }
}

data class ApiCaption(
    val id: String,
    val languageCode: String,
    val languageName: String,
    val url: String
)

data class ApiRankingCategory(
    val id: String,
    val name: String,
    val path: String = ""
)

data class ApiStaffProfile(
    val staffId: String,
    val name: String,
    val description: String = "",
    val avatarUrl: String = "",
    val born: String = "",
    val roles: List<String> = emptyList()
)

data class ApiSearchSuggestion(
    val word: String,
    val type: Int = 0,
    val subject: ApiMediaItem? = null
)

data class ApiBrowseResult(
    val items: List<ApiMediaItem>,
    val page: Int,
    val hasMore: Boolean,
    val totalCount: Int
)

data class ActiveStreamSession(
    val title: String,
    val subtitle: String = "",
    val streams: List<ApiStreamOption>,
    val selectedIndex: Int = 0,
    val captions: List<ApiCaption> = emptyList(),
    val isTrailer: Boolean = false,
    val coverUrl: String = ""
) {
    val currentStream: ApiStreamOption?
        get() = streams.getOrNull(selectedIndex) ?: streams.firstOrNull()
}
