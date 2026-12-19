package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.MovieApiService
import com.example.data.model.ActiveStreamSession
import com.example.data.model.ApiCaption
import com.example.data.model.ApiHomeBanner
import com.example.data.model.ApiHomeShelf
import com.example.data.model.ApiMediaDetail
import com.example.data.model.ApiMediaItem
import com.example.data.model.ApiRankingCategory
import com.example.data.model.ApiSearchSuggestion
import com.example.data.model.ApiSeasonInfo
import com.example.data.model.ApiStaffProfile
import com.example.data.model.ApiStreamOption
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

enum class ExploreCategory(val labelSw: String, val labelEn: String) {
    MOVIES("Filamu", "Movies"),
    TV_SERIES("Tamthilia", "TV Series"),
    KDRAMA("K-Drama", "K-Drama"),
    ANIME("Anime", "Anime"),
    RANKINGS("Bora Zaidi", "Rankings"),
    SHOWBOX("ShowBox", "ShowBox")
}

class YallyMoviesViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("yally_movies_prefs", Context.MODE_PRIVATE)

    // --- Home State ---
    private val _isHomeLoading = MutableStateFlow(false)
    val isHomeLoading: StateFlow<Boolean> = _isHomeLoading.asStateFlow()

    private val _homeError = MutableStateFlow<String?>(null)
    val homeError: StateFlow<String?> = _homeError.asStateFlow()

    private val _banners = MutableStateFlow<List<ApiHomeBanner>>(emptyList())
    val banners: StateFlow<List<ApiHomeBanner>> = _banners.asStateFlow()

    private val _trendingItems = MutableStateFlow<List<ApiMediaItem>>(emptyList())
    val trendingItems: StateFlow<List<ApiMediaItem>> = _trendingItems.asStateFlow()

    private val _hotMovies = MutableStateFlow<List<ApiMediaItem>>(emptyList())
    val hotMovies: StateFlow<List<ApiMediaItem>> = _hotMovies.asStateFlow()

    private val _hotTv = MutableStateFlow<List<ApiMediaItem>>(emptyList())
    val hotTv: StateFlow<List<ApiMediaItem>> = _hotTv.asStateFlow()

    private val _homeShelves = MutableStateFlow<List<ApiHomeShelf>>(emptyList())
    val homeShelves: StateFlow<List<ApiHomeShelf>> = _homeShelves.asStateFlow()

    // --- Explore / Browse State ---
    private val _exploreCategory = MutableStateFlow(ExploreCategory.MOVIES)
    val exploreCategory: StateFlow<ExploreCategory> = _exploreCategory.asStateFlow()

    private val _selectedGenre = MutableStateFlow("All")
    val selectedGenre: StateFlow<String> = _selectedGenre.asStateFlow()

    private val _selectedSort = MutableStateFlow("Latest")
    val selectedSort: StateFlow<String> = _selectedSort.asStateFlow()

    private val _exploreItems = MutableStateFlow<List<ApiMediaItem>>(emptyList())
    val exploreItems: StateFlow<List<ApiMediaItem>> = _exploreItems.asStateFlow()

    private val _isExploreLoading = MutableStateFlow(false)
    val isExploreLoading: StateFlow<Boolean> = _isExploreLoading.asStateFlow()

    private val _exploreHasMore = MutableStateFlow(false)
    val exploreHasMore: StateFlow<Boolean> = _exploreHasMore.asStateFlow()

    private val _explorePage = MutableStateFlow(1)
    private val _exploreError = MutableStateFlow<String?>(null)
    val exploreError: StateFlow<String?> = _exploreError.asStateFlow()

    private val _rankingCategories = MutableStateFlow<List<ApiRankingCategory>>(emptyList())
    val rankingCategories: StateFlow<List<ApiRankingCategory>> = _rankingCategories.asStateFlow()

    private val _selectedRankingId = MutableStateFlow<String?>(null)
    val selectedRankingId: StateFlow<String?> = _selectedRankingId.asStateFlow()

    // --- Search State ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchFilterType = MutableStateFlow(0) // 0=All, 1=Movies, 2=TV, 3=ShowBox
    val searchFilterType: StateFlow<Int> = _searchFilterType.asStateFlow()

    private val _popularSearches = MutableStateFlow<List<String>>(emptyList())
    val popularSearches: StateFlow<List<String>> = _popularSearches.asStateFlow()

    private val _suggestions = MutableStateFlow<List<ApiSearchSuggestion>>(emptyList())
    val suggestions: StateFlow<List<ApiSearchSuggestion>> = _suggestions.asStateFlow()

    private val _searchResults = MutableStateFlow<List<ApiMediaItem>>(emptyList())
    val searchResults: StateFlow<List<ApiMediaItem>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _searchError = MutableStateFlow<String?>(null)
    val searchError: StateFlow<String?> = _searchError.asStateFlow()

    private var suggestJob: Job? = null
    private var searchJob: Job? = null

    // --- Detail State ---
    private val _activeItem = MutableStateFlow<ApiMediaItem?>(null)
    val activeItem: StateFlow<ApiMediaItem?> = _activeItem.asStateFlow()

    private val _activeDetail = MutableStateFlow<ApiMediaDetail?>(null)
    val activeDetail: StateFlow<ApiMediaDetail?> = _activeDetail.asStateFlow()

    private val _isDetailLoading = MutableStateFlow(false)
    val isDetailLoading: StateFlow<Boolean> = _isDetailLoading.asStateFlow()

    private val _seasons = MutableStateFlow<List<ApiSeasonInfo>>(emptyList())
    val seasons: StateFlow<List<ApiSeasonInfo>> = _seasons.asStateFlow()

    private val _selectedSeason = MutableStateFlow(1)
    val selectedSeason: StateFlow<Int> = _selectedSeason.asStateFlow()

    private val _selectedEpisode = MutableStateFlow(1)
    val selectedEpisode: StateFlow<Int> = _selectedEpisode.asStateFlow()

    private val _streams = MutableStateFlow<List<ApiStreamOption>>(emptyList())
    val streams: StateFlow<List<ApiStreamOption>> = _streams.asStateFlow()

    private val _captions = MutableStateFlow<List<ApiCaption>>(emptyList())
    val captions: StateFlow<List<ApiCaption>> = _captions.asStateFlow()

    private val _isStreamsLoading = MutableStateFlow(false)
    val isStreamsLoading: StateFlow<Boolean> = _isStreamsLoading.asStateFlow()

    private val _streamsError = MutableStateFlow<String?>(null)
    val streamsError: StateFlow<String?> = _streamsError.asStateFlow()

    private val _recommendations = MutableStateFlow<List<ApiMediaItem>>(emptyList())
    val recommendations: StateFlow<List<ApiMediaItem>> = _recommendations.asStateFlow()

    // --- Staff Profile State ---
    private val _activeStaff = MutableStateFlow<ApiStaffProfile?>(null)
    val activeStaff: StateFlow<ApiStaffProfile?> = _activeStaff.asStateFlow()

    private val _staffWorks = MutableStateFlow<List<ApiMediaItem>>(emptyList())
    val staffWorks: StateFlow<List<ApiMediaItem>> = _staffWorks.asStateFlow()

    private val _isStaffLoading = MutableStateFlow(false)
    val isStaffLoading: StateFlow<Boolean> = _isStaffLoading.asStateFlow()

    // --- Playback Session State ---
    private val _activeStreamSession = MutableStateFlow<ActiveStreamSession?>(null)
    val activeStreamSession: StateFlow<ActiveStreamSession?> = _activeStreamSession.asStateFlow()

    // --- Saved / Bookmarked API Movies ---
    private val _savedMovies = MutableStateFlow<List<ApiMediaItem>>(loadSavedMovies())
    val savedMovies: StateFlow<List<ApiMediaItem>> = _savedMovies.asStateFlow()

    // --- Snack feedback ---
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    init {
        loadHomeData()
        loadPopularSearches()
        loadExplore(reset = true)
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun loadHomeData() {
        if (_isHomeLoading.value) return
        viewModelScope.launch {
            _isHomeLoading.value = true
            _homeError.value = null

            val homepageDeferred = MovieApiService.fetchHomepage()
            val trendingDeferred = MovieApiService.fetchTrending(page = 0, perPage = 18)
            val hotDeferred = MovieApiService.fetchHot()

            homepageDeferred.onSuccess { hp ->
                _banners.value = hp.banners
                _homeShelves.value = hp.shelves
            }.onFailure {
                if (_homeShelves.value.isEmpty()) {
                    _homeError.value = it.localizedMessage ?: "Imeshindwa kupata data kutoka server."
                }
            }

            trendingDeferred.onSuccess { _trendingItems.value = it }
            hotDeferred.onSuccess { (movies, tv) ->
                _hotMovies.value = movies
                _hotTv.value = tv
            }

            _isHomeLoading.value = false
        }
    }

    fun loadPopularSearches() {
        viewModelScope.launch {
            MovieApiService.fetchPopularSearches().onSuccess {
                _popularSearches.value = it
            }
        }
    }

    fun selectExploreCategory(category: ExploreCategory) {
        if (_exploreCategory.value == category && _exploreItems.value.isNotEmpty()) return
        _exploreCategory.value = category
        _selectedGenre.value = "All"
        loadExplore(reset = true)
    }

    fun selectGenre(genre: String) {
        _selectedGenre.value = genre
        loadExplore(reset = true)
    }

    fun selectSort(sort: String) {
        _selectedSort.value = sort
        loadExplore(reset = true)
    }

    fun selectRanking(rankingId: String) {
        _selectedRankingId.value = rankingId
        viewModelScope.launch {
            _isExploreLoading.value = true
            _exploreError.value = null
            MovieApiService.fetchRanking(rankingId)
                .onSuccess {
                    _exploreItems.value = it
                    _exploreHasMore.value = false
                }
                .onFailure { _exploreError.value = it.localizedMessage }
            _isExploreLoading.value = false
        }
    }

    fun loadExplore(reset: Boolean = false) {
        val nextPage = if (reset) 1 else _explorePage.value + 1
        if (reset) {
            _explorePage.value = 1
            _exploreError.value = null
        }
        viewModelScope.launch {
            _isExploreLoading.value = true
            when (_exploreCategory.value) {
                ExploreCategory.MOVIES -> {
                    MovieApiService.browse(
                        channelId = 1,
                        genre = _selectedGenre.value,
                        sort = _selectedSort.value,
                        page = nextPage,
                        perPage = 24
                    ).onSuccess { res ->
                        _exploreItems.value = if (reset) res.items else (_exploreItems.value + res.items).distinctBy { it.subjectId }
                        _explorePage.value = nextPage
                        _exploreHasMore.value = res.hasMore
                    }.onFailure { _exploreError.value = it.localizedMessage }
                }

                ExploreCategory.TV_SERIES -> {
                    MovieApiService.fetchTvSeries(
                        genre = _selectedGenre.value,
                        sort = _selectedSort.value,
                        page = nextPage,
                        perPage = 24
                    ).onSuccess { res ->
                        _exploreItems.value = if (reset) res.items else (_exploreItems.value + res.items).distinctBy { it.subjectId }
                        _explorePage.value = nextPage
                        _exploreHasMore.value = res.hasMore
                    }.onFailure { _exploreError.value = it.localizedMessage }
                }

                ExploreCategory.KDRAMA -> {
                    MovieApiService.fetchKdrama(page = nextPage, perPage = 24).onSuccess { res ->
                        _exploreItems.value = if (reset) res.items else (_exploreItems.value + res.items).distinctBy { it.subjectId }
                        _explorePage.value = nextPage
                        _exploreHasMore.value = res.hasMore
                    }.onFailure { _exploreError.value = it.localizedMessage }
                }

                ExploreCategory.ANIME -> {
                    MovieApiService.fetchAnimatedSeries(
                        country = if (_selectedGenre.value == "All") "Japan" else "",
                        sort = _selectedSort.value,
                        page = nextPage
                    ).onSuccess { res ->
                        _exploreItems.value = if (reset) res.items else (_exploreItems.value + res.items).distinctBy { it.subjectId }
                        _explorePage.value = nextPage
                        _exploreHasMore.value = res.hasMore
                    }.onFailure { _exploreError.value = it.localizedMessage }
                }

                ExploreCategory.RANKINGS -> {
                    if (_rankingCategories.value.isEmpty()) {
                        MovieApiService.fetchRankingList().onSuccess { list ->
                            _rankingCategories.value = list
                            val first = list.firstOrNull()
                            if (first != null) {
                                _selectedRankingId.value = first.id
                                MovieApiService.fetchRanking(first.id).onSuccess {
                                    _exploreItems.value = it
                                    _exploreHasMore.value = false
                                }
                            }
                        }.onFailure { _exploreError.value = it.localizedMessage }
                    } else {
                        val id = _selectedRankingId.value ?: _rankingCategories.value.firstOrNull()?.id
                        if (id != null) {
                            MovieApiService.fetchRanking(id).onSuccess {
                                _exploreItems.value = it
                                _exploreHasMore.value = false
                            }.onFailure { _exploreError.value = it.localizedMessage }
                        }
                    }
                }

                ExploreCategory.SHOWBOX -> {
                    val kw = if (_selectedGenre.value == "All") "Avatar" else _selectedGenre.value
                    MovieApiService.searchShowBox(kw, "movie").onSuccess { items ->
                        _exploreItems.value = items
                        _exploreHasMore.value = false
                    }.onFailure { _exploreError.value = it.localizedMessage }
                }
            }
            _isExploreLoading.value = false
        }
    }

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
        suggestJob?.cancel()
        if (newQuery.isBlank()) {
            _suggestions.value = emptyList()
            _searchResults.value = emptyList()
            _searchError.value = null
            return
        }
        suggestJob = viewModelScope.launch {
            delay(320)
            if (_searchFilterType.value != 3) {
                MovieApiService.fetchSuggestions(newQuery).onSuccess {
                    _suggestions.value = it.take(8)
                }
            }
        }
    }

    fun setSearchFilterType(type: Int) {
        _searchFilterType.value = type
        if (_searchQuery.value.isNotBlank()) {
            executeSearch(_searchQuery.value)
        }
    }

    fun executeSearch(query: String = _searchQuery.value) {
        val q = query.trim()
        if (q.isBlank()) return
        _searchQuery.value = q
        _suggestions.value = emptyList()
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _isSearching.value = true
            _searchError.value = null
            if (_searchFilterType.value == 3) {
                MovieApiService.searchShowBox(q, "movie")
                    .onSuccess { _searchResults.value = it }
                    .onFailure { _searchError.value = it.localizedMessage }
            } else {
                MovieApiService.search(
                    keyword = q,
                    page = 1,
                    perPage = 24,
                    subjectType = _searchFilterType.value
                ).onSuccess { res ->
                    _searchResults.value = res.items
                }.onFailure { _searchError.value = it.localizedMessage }
            }
            _isSearching.value = false
        }
    }

    fun openMediaDetail(item: ApiMediaItem) {
        _activeItem.value = item
        _activeDetail.value = null
        _seasons.value = emptyList()
        _selectedSeason.value = 1
        _selectedEpisode.value = 1
        _streams.value = emptyList()
        _captions.value = emptyList()
        _streamsError.value = null
        _recommendations.value = emptyList()

        if (item.isShowBox) {
            loadShowBoxStreams(item)
            return
        }

        viewModelScope.launch {
            _isDetailLoading.value = true
            val detailResult = MovieApiService.fetchDetail(item.subjectId)
            detailResult.onSuccess { detail ->
                _activeDetail.value = detail
                _activeItem.value = detail.subject

                val detailPath = detail.subject.detailPath.ifBlank { item.detailPath }
                if (detail.subject.isTvSeries || detail.totalSeasons > 0) {
                    MovieApiService.fetchSeasons(detail.subject.subjectId).onSuccess { seRes ->
                        _seasons.value = seRes.seasons
                        val firstSe = seRes.seasons.firstOrNull()?.seasonNumber ?: 1
                        _selectedSeason.value = firstSe
                        _selectedEpisode.value = 1
                        loadStreamsInternal(
                            subjectId = detail.subject.subjectId,
                            detailPath = seRes.detailPath.ifBlank { detailPath },
                            season = firstSe,
                            episode = 1
                        )
                    }.onFailure {
                        loadStreamsInternal(detail.subject.subjectId, detailPath, 1, 1)
                    }
                } else {
                    loadStreamsInternal(detail.subject.subjectId, detailPath, 0, 0)
                }
            }.onFailure {
                // Still try to load streams directly from fallback item info
                loadStreamsInternal(item.subjectId, item.detailPath, if (item.isTvSeries) 1 else 0, if (item.isTvSeries) 1 else 0)
            }

            _isDetailLoading.value = false

            MovieApiService.fetchRecommendations(item.subjectId, page = 1, perPage = 12).onSuccess {
                _recommendations.value = it
            }
        }
    }

    fun selectEpisode(season: Int, episode: Int) {
        val current = _activeItem.value ?: return
        _selectedSeason.value = season
        _selectedEpisode.value = episode
        if (!current.isShowBox) {
            viewModelScope.launch {
                loadStreamsInternal(current.subjectId, current.detailPath, season, episode)
            }
        }
    }

    fun retryLoadStreams() {
        val current = _activeItem.value ?: return
        if (current.isShowBox) {
            loadShowBoxStreams(current)
        } else {
            val isTv = current.isTvSeries || _seasons.value.isNotEmpty()
            viewModelScope.launch {
                loadStreamsInternal(
                    subjectId = current.subjectId,
                    detailPath = current.detailPath,
                    season = if (isTv) _selectedSeason.value else 0,
                    episode = if (isTv) _selectedEpisode.value else 0
                )
            }
        }
    }

    private suspend fun loadStreamsInternal(
        subjectId: String,
        detailPath: String,
        season: Int,
        episode: Int
    ) {
        _isStreamsLoading.value = true
        _streamsError.value = null
        _streams.value = emptyList()
        _captions.value = emptyList()

        MovieApiService.fetchPlayStreams(subjectId, detailPath, season, episode)
            .onSuccess { list ->
                _streams.value = list
                val firstId = list.firstOrNull()?.id.orEmpty()
                if (firstId.isNotBlank()) {
                    MovieApiService.fetchCaptions(subjectId, firstId).onSuccess {
                        _captions.value = it
                    }
                }
            }
            .onFailure {
                _streamsError.value = it.localizedMessage ?: "Imeshindwa kupata link ya video."
            }
        _isStreamsLoading.value = false
    }

    private fun loadShowBoxStreams(item: ApiMediaItem) {
        viewModelScope.launch {
            _isStreamsLoading.value = true
            _streamsError.value = null
            MovieApiService.fetchShowBoxStreams(item.showBoxId, item.isTvSeries)
                .onSuccess { _streams.value = it }
                .onFailure { _streamsError.value = it.localizedMessage }
            _isStreamsLoading.value = false
        }
    }

    fun closeDetail() {
        _activeItem.value = null
        _activeDetail.value = null
        _streams.value = emptyList()
        _captions.value = emptyList()
        _recommendations.value = emptyList()
    }

    fun playMainStream(preferredIndex: Int = 0) {
        val item = _activeItem.value ?: return
        val list = _streams.value
        if (list.isEmpty()) {
            _toastMessage.value = "Hakuna link ya video kwa sasa. Jaribu Trailer au Tena."
            return
        }
        val subtitle = if (item.isTvSeries || _seasons.value.isNotEmpty()) {
            "Season ${_selectedSeason.value} • Episode ${_selectedEpisode.value}"
        } else {
            listOfNotNull(item.year.takeIf { it.isNotBlank() }, item.countryName.takeIf { it.isNotBlank() })
                .joinToString(" • ")
        }
        _activeStreamSession.value = ActiveStreamSession(
            title = item.title,
            subtitle = subtitle,
            streams = list,
            selectedIndex = preferredIndex.coerceIn(0, list.lastIndex),
            captions = _captions.value,
            isTrailer = false,
            coverUrl = item.coverUrl
        )
    }

    fun playTrailer() {
        val item = _activeDetail.value?.subject ?: _activeItem.value ?: return
        if (item.trailerUrl.isBlank()) {
            _toastMessage.value = "Trailer haipatikani kwa filamu hii."
            return
        }
        _activeStreamSession.value = ActiveStreamSession(
            title = "${item.title} (Trailer)",
            subtitle = "Official Trailer",
            streams = listOf(
                ApiStreamOption(
                    id = "trailer-${item.subjectId}",
                    format = "MP4",
                    resolution = 480,
                    directUrl = item.trailerUrl,
                    proxyUrl = item.trailerUrl,
                    downloadUrl = item.trailerUrl
                )
            ),
            selectedIndex = 0,
            isTrailer = true,
            coverUrl = item.trailerCoverUrl.ifBlank { item.coverUrl }
        )
    }

    fun selectStreamQuality(index: Int) {
        val session = _activeStreamSession.value ?: return
        if (index in session.streams.indices) {
            _activeStreamSession.value = session.copy(selectedIndex = index)
        }
    }

    fun closePlayer() {
        _activeStreamSession.value = null
    }

    fun openStaffProfile(staffId: String) {
        if (staffId.isBlank()) return
        viewModelScope.launch {
            _isStaffLoading.value = true
            _activeStaff.value = ApiStaffProfile(staffId = staffId, name = "Loading...")
            _staffWorks.value = emptyList()
            MovieApiService.fetchStaffDetail(staffId).onSuccess {
                _activeStaff.value = it
            }
            MovieApiService.fetchStaffWorks(staffId, page = 1, perPage = 16).onSuccess {
                _staffWorks.value = it.items
            }
            _isStaffLoading.value = false
        }
    }

    fun closeStaffProfile() {
        _activeStaff.value = null
        _staffWorks.value = emptyList()
    }

    fun toggleSavedMovie(item: ApiMediaItem) {
        val current = _savedMovies.value.toMutableList()
        val idx = current.indexOfFirst { it.subjectId == item.subjectId }
        if (idx >= 0) {
            current.removeAt(idx)
            _toastMessage.value = "Imeondolewa kwenye orodha yako."
        } else {
            current.add(0, item)
            _toastMessage.value = "Imehifadhiwa: ${item.title}"
        }
        _savedMovies.value = current
        persistSavedMovies(current)
    }

    fun isMovieSaved(subjectId: String): Boolean {
        return _savedMovies.value.any { it.subjectId == subjectId }
    }

    private fun persistSavedMovies(list: List<ApiMediaItem>) {
        val arr = JSONArray()
        list.take(60).forEach { m ->
            val obj = JSONObject()
                .put("subjectId", m.subjectId)
                .put("subjectType", m.subjectType)
                .put("title", m.title)
                .put("description", m.description)
                .put("releaseDate", m.releaseDate)
                .put("genre", m.genre)
                .put("coverUrl", m.coverUrl)
                .put("rating", m.rating)
                .put("countryName", m.countryName)
                .put("detailPath", m.detailPath)
                .put("trailerUrl", m.trailerUrl)
            arr.put(obj)
        }
        prefs.edit().putString("saved_movies_json", arr.toString()).apply()
    }

    private fun loadSavedMovies(): List<ApiMediaItem> {
        val raw = prefs.getString("saved_movies_json", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            val out = mutableListOf<ApiMediaItem>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                out.add(
                    ApiMediaItem(
                        subjectId = o.optString("subjectId"),
                        subjectType = o.optInt("subjectType", 1),
                        title = o.optString("title"),
                        description = o.optString("description"),
                        releaseDate = o.optString("releaseDate"),
                        genre = o.optString("genre"),
                        coverUrl = o.optString("coverUrl"),
                        rating = o.optString("rating"),
                        countryName = o.optString("countryName"),
                        detailPath = o.optString("detailPath"),
                        trailerUrl = o.optString("trailerUrl")
                    )
                )
            }
            out
        }.getOrDefault(emptyList())
    }
}
