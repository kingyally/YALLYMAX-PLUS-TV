package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.WatchlistEntity
import com.example.data.model.Channel
import com.example.data.model.CinemaTicket
import com.example.data.model.CinemaVenue
import com.example.data.model.LiveComment
import com.example.data.model.LiveStream
import com.example.data.model.Movie
import com.example.data.model.MovieCategory
import com.example.data.repository.MovieRepository
import com.example.ui.components.TvSubscriptionPlan
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class MovieViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MovieRepository

    init {
        val db = AppDatabase.getDatabase(application)
        repository = MovieRepository(db.movieDao())
        viewModelScope.launch {
            syncAllServerChannels(silent = true)
        }
    }

    // Reactive movies and channels
    val movies: StateFlow<List<Movie>> = repository.allMoviesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), repository.getInitialMovies())

    val channels: StateFlow<List<Channel>> = repository.allChannelsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), repository.getInitialChannels())

    val categories: StateFlow<List<String>> = repository.allCategoriesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), repository.defaultCategories)

    val liveStreams: StateFlow<List<LiveStream>> = MutableStateFlow(repository.getLiveStreams())

    val venues: List<CinemaVenue> = repository.getVenues()

    val watchlist: StateFlow<List<WatchlistEntity>> = repository.allWatchlist
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookedTickets: StateFlow<List<CinemaTicket>> = repository.allTickets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeUser: StateFlow<com.example.data.local.UserAccountEntity?> = repository.activeUser
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _isAuthScreenOpen = MutableStateFlow(false)
    val isAuthScreenOpen = _isAuthScreenOpen.asStateFlow()

    // Tabs: 0 = Home, 1 = Channel, 2 = Live, 3 = Movie Profile, 4 = Admin Panel
    private val _currentTab = MutableStateFlow(0)
    val currentTab = _currentTab.asStateFlow()

    private val _language = MutableStateFlow("sw") // "sw" or "en"
    val language = _language.asStateFlow()

    // Home Screen Category
    private val _selectedCategory = MutableStateFlow(MovieCategory.ALL)
    val selectedCategory = _selectedCategory.asStateFlow()

    // Discover & Search
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedGenreFilter = MutableStateFlow("Zote")
    val selectedGenreFilter = _selectedGenreFilter.asStateFlow()

    private val _minRatingFilter = MutableStateFlow(0f)
    val minRatingFilter = _minRatingFilter.asStateFlow()

    // Movie Detail / Profile
    private val _selectedMovie = MutableStateFlow<Movie?>(null)
    val selectedMovie = _selectedMovie.asStateFlow()

    // Trailer Player Simulation
    private val _activeTrailerMovie = MutableStateFlow<Movie?>(null)
    val activeTrailerMovie = _activeTrailerMovie.asStateFlow()

    private val _isTrailerPlaying = MutableStateFlow(false)
    val isTrailerPlaying = _isTrailerPlaying.asStateFlow()

    private val _trailerProgress = MutableStateFlow(0f)
    val trailerProgress = _trailerProgress.asStateFlow()

    private val _isTrailerSoundOn = MutableStateFlow(true)
    val isTrailerSoundOn = _isTrailerSoundOn.asStateFlow()

    private var trailerJob: Job? = null

    // Channel preview player
    private val _activeChannel = MutableStateFlow<Channel?>(null)
    val activeChannel = _activeChannel.asStateFlow()

    // Live Stream viewing & comments
    private val _activeLiveStream = MutableStateFlow<LiveStream?>(null)
    val activeLiveStream = _activeLiveStream.asStateFlow()

    private val _liveComments = MutableStateFlow(
        listOf(
            LiveComment("c1", "Ally Juma", "", "Filamu hii ya Safari ya Siri inatisha sana 🔥🔥"),
            LiveComment("c2", "Neema Hassan", "", "Hongera sana waongozaji wetu wa Bongo!"),
            LiveComment("c3", "Rashid King", "", "Naitazama nikiwa Dodoma, picha safi kabisa 👏"),
            LiveComment("c4", "Zawadi M.", "", "Denge na Yasmin wanafanya maajabu makubwa ❤️")
        )
    )
    val liveComments = _liveComments.asStateFlow()

    private val _liveLikesCount = MutableStateFlow(4280)
    val liveLikesCount = _liveLikesCount.asStateFlow()

    // Admin Panel Security & State
    private val _isAdminLoggedIn = MutableStateFlow(false)
    val isAdminLoggedIn = _isAdminLoggedIn.asStateFlow()

    private val _adminPinInput = MutableStateFlow("")
    val adminPinInput = _adminPinInput.asStateFlow()

    private val _adminPinError = MutableStateFlow<String?>(null)
    val adminPinError = _adminPinError.asStateFlow()

    // Ticket Booking Flow
    private val _bookingMovie = MutableStateFlow<Movie?>(null)
    val bookingMovie = _bookingMovie.asStateFlow()

    private val _selectedVenue = MutableStateFlow<CinemaVenue?>(null)
    val selectedVenue = _selectedVenue.asStateFlow()

    private val _selectedDate = MutableStateFlow("Leo, 28 Oktoba")
    val selectedDate = _selectedDate.asStateFlow()

    private val _selectedTime = MutableStateFlow("18:30")
    val selectedTime = _selectedTime.asStateFlow()

    private val _selectedSeats = MutableStateFlow<Set<String>>(setOf("D4", "D5"))
    val selectedSeats = _selectedSeats.asStateFlow()

    // Snack / Notification Toast
    private val _snackMessage = MutableStateFlow<String?>(null)
    val snackMessage = _snackMessage.asStateFlow()

    // User Rating / Review dialog
    private val _reviewingMovie = MutableStateFlow<Movie?>(null)
    val reviewingMovie = _reviewingMovie.asStateFlow()

    // Local Storage for Settings & Subscription
    private val prefs: SharedPreferences = application.getSharedPreferences("yallymax_tv_prefs", Context.MODE_PRIVATE)

    // Countdown System (1:30 Free Trial)
    private val _isCountdownEnabled = MutableStateFlow(prefs.getBoolean("countdown_system_enabled", true))
    val isCountdownEnabled: StateFlow<Boolean> = _isCountdownEnabled.asStateFlow()

    fun toggleCountdownSystem(enabled: Boolean) {
        prefs.edit().putBoolean("countdown_system_enabled", enabled).apply()
        _isCountdownEnabled.value = enabled
        showSnack(
            if (enabled) "Mfumo wa Countdown (Dakika 1:30) Umewashwa"
            else "Mfumo wa Countdown Umezimwa (Bure bila kikomo)"
        )
    }

    // User Subscription State & Dialog
    private val _isSubscribed = MutableStateFlow(
        prefs.getBoolean("is_subscribed", false) || (prefs.getLong("subscribed_until", 0L) > System.currentTimeMillis())
    )
    val isSubscribed: StateFlow<Boolean> = _isSubscribed.asStateFlow()

    private val _subscriptionPlan = MutableStateFlow(prefs.getString("subscription_plan", null))
    val subscriptionPlan: StateFlow<String?> = _subscriptionPlan.asStateFlow()

    private val _isSubscriptionDialogOpen = MutableStateFlow(false)
    val isSubscriptionDialogOpen: StateFlow<Boolean> = _isSubscriptionDialogOpen.asStateFlow()

    fun openSubscriptionDialog() {
        _isSubscriptionDialogOpen.value = true
    }

    fun closeSubscriptionDialog() {
        _isSubscriptionDialogOpen.value = false
    }

    fun subscribePackage(planName: String, durationDays: Int, priceTzs: String) {
        val expiryTime = System.currentTimeMillis() + (durationDays * 24L * 60L * 60L * 1000L)
        prefs.edit()
            .putBoolean("is_subscribed", true)
            .putString("subscription_plan", planName)
            .putLong("subscribed_until", expiryTime)
            .apply()

        _isSubscribed.value = true
        _subscriptionPlan.value = planName
        _isSubscriptionDialogOpen.value = false

        showSnack("Hongera! Kifurushi cha $planName (TZS $priceTzs) kimewezeshwa! Furahia chaneli zote bila kikomo.")
        com.example.util.NotificationHelper.showCustomNotification(
            getApplication(),
            "👑 Kifurushi Kimewezeshwa: $planName",
            "Umelipia TZS $priceTzs. Chaneli zote 82+ zipo wazi bila kikomo cha sekunde 90."
        )
    }

    // Subscription Plans & Dynamic Pricing Configured by Admin
    val defaultPlans = listOf(
        TvSubscriptionPlan(
            id = "daily",
            name = "Kifurushi cha Siku 1",
            days = 1,
            priceTzs = "1,000",
            badge = "Muda Mfupi",
            isPopular = false,
            benefits = listOf("Chaneli zote 82+ bila kikomo", "Ubora wa HD 1080p na sauti safi", "Saa 24 kamili bila usumbufu")
        ),
        TvSubscriptionPlan(
            id = "weekly",
            name = "Kifurushi cha Wiki 1",
            days = 7,
            priceTzs = "3,500",
            badge = "Inayofaa Sana",
            isPopular = false,
            benefits = listOf("Chaneli zote za michezo & tamthilia", "Hakuna kikomo cha dakika 1:30", "Uangaliaji wa bila kikomo siku 7")
        ),
        TvSubscriptionPlan(
            id = "monthly",
            name = "Kifurushi cha Mwezi 1",
            days = 30,
            priceTzs = "10,000",
            badge = "Inayopendwa Zaidi ⭐",
            isPopular = true,
            benefits = listOf("Mwezi mzima (siku 30) za burudani", "Chaneli zote 82+ na Filamu zote mpya", "Msaada wa haraka masaa 24/7")
        ),
        TvSubscriptionPlan(
            id = "quarterly",
            name = "Miezi 3 - VIP Master",
            days = 90,
            priceTzs = "25,000",
            badge = "Okoa TZS 5,000 🔥",
            isPopular = false,
            benefits = listOf("Siku 90 bila usumbufu wowote", "Ufikiaji VIP wa kila kitu bila matangazo", "Bei nafuu zaidi kwa mwezi")
        )
    )

    private fun loadSavedPlans(): List<TvSubscriptionPlan> {
        return defaultPlans.map { defaultPlan ->
            val savedPrice = prefs.getString("plan_price_${defaultPlan.id}", null)
            val savedName = prefs.getString("plan_name_${defaultPlan.id}", null)
            defaultPlan.copy(
                priceTzs = savedPrice ?: defaultPlan.priceTzs,
                name = savedName ?: defaultPlan.name
            )
        }
    }

    private val _subscriptionPlans = MutableStateFlow(loadSavedPlans())
    val subscriptionPlans: StateFlow<List<TvSubscriptionPlan>> = _subscriptionPlans.asStateFlow()

    fun updatePlanPrice(planId: String, newPriceTzs: String, newName: String? = null) {
        val cleanPrice = newPriceTzs.trim()
        if (cleanPrice.isNotEmpty()) {
            prefs.edit().putString("plan_price_$planId", cleanPrice).apply()
            if (!newName.isNullOrBlank()) {
                prefs.edit().putString("plan_name_$planId", newName.trim()).apply()
            }
            _subscriptionPlans.value = loadSavedPlans()
            showSnack("Bei ya kifurushi imebadilishwa kuwa TZS $cleanPrice kikamilifu!")
        }
    }

    // HarakaPay API configuration (harakapay.net)
    val defaultHarakaPayKey = "hpk_abb3eb44fe33eb7fe2876a2c2348934f301edbea3c8072da"
    private val _harakaPayApiKey = MutableStateFlow(
        prefs.getString("harakapay_api_key", null)?.let { saved ->
            if (saved == "hp_live_948f2c39e0ab417d9" || saved.isBlank()) {
                prefs.edit().putString("harakapay_api_key", defaultHarakaPayKey).apply()
                defaultHarakaPayKey
            } else saved
        } ?: run {
            prefs.edit().putString("harakapay_api_key", defaultHarakaPayKey).apply()
            defaultHarakaPayKey
        }
    )
    val harakaPayApiKey: StateFlow<String> = _harakaPayApiKey.asStateFlow()

    private val _harakaPayMerchantId = MutableStateFlow(
        prefs.getString("harakapay_merchant_id", "M-KINGALLY-01") ?: "M-KINGALLY-01"
    )
    val harakaPayMerchantId: StateFlow<String> = _harakaPayMerchantId.asStateFlow()

    fun updateHarakaPayConfig(apiKey: String, merchantId: String) {
        prefs.edit()
            .putString("harakapay_api_key", apiKey.trim())
            .putString("harakapay_merchant_id", merchantId.trim())
            .apply()
        _harakaPayApiKey.value = apiKey.trim()
        _harakaPayMerchantId.value = merchantId.trim()
        showSnack("Mipangilio ya HarakaPay (harakapay.net) imehifadhiwa!")
    }

    fun setTab(index: Int) {
        _currentTab.value = index
    }

    fun openAuthScreen() {
        _isAuthScreenOpen.value = true
    }

    fun closeAuthScreen() {
        _isAuthScreenOpen.value = false
    }

    fun loginUser(phone: String, pin: String) {
        viewModelScope.launch {
            val success = repository.loginUser(phone.trim(), pin.trim())
            if (success) {
                _isAuthScreenOpen.value = false
                showSnack(
                    if (_language.value == "sw") "Karibu tena kwenye Sinema!"
                    else "Welcome back to Sinema!"
                )
            } else {
                showSnack(
                    if (_language.value == "sw") "Nambari ya simu au PIN ya tarakimu 4 sio sahihi"
                    else "Invalid phone number or 4-digit PIN"
                )
            }
        }
    }

    fun registerUser(phone: String, pin: String, email: String, name: String, photoUrl: String) {
        viewModelScope.launch {
            val user = com.example.data.local.UserAccountEntity(
                phoneNumber = phone.trim(),
                pin = pin.trim(),
                email = email.trim(),
                fullName = name.trim(),
                photoUrl = photoUrl.trim(),
                isLoggedIn = true,
                isAdmin = false
            )
            val registered = repository.registerUser(user)
            _isAuthScreenOpen.value = false
            if (registered.isAdmin) {
                _isAdminLoggedIn.value = true
                showSnack(
                    if (_language.value == "sw") "Hongera $name! Hii ni akaunti ya kwanza, imepewa ufikiaji wa Admin Panel pekee!"
                    else "Welcome $name! First registered account granted exclusive Admin Panel access."
                )
                com.example.util.NotificationHelper.showCustomNotification(
                    getApplication(),
                    "👑 Msimamizi Mkuu: $name",
                    "Akaunti yako imepewa mamlaka ya usimamizi wa Admin Panel pekee kwenye mfumo."
                )
            } else {
                showSnack(
                    if (_language.value == "sw") "Hongera $name! Usajili umekamilika kikamilifu."
                    else "Congratulations $name! Registration successful."
                )
            }
        }
    }

    fun logoutUser() {
        viewModelScope.launch {
            repository.logoutUser()
            showSnack(
                if (_language.value == "sw") "Umetoka kwenye akaunti yako"
                else "Successfully logged out"
            )
        }
    }

    fun toggleLanguage() {
        _language.value = if (_language.value == "sw") "en" else "sw"
    }

    fun selectCategory(category: MovieCategory) {
        _selectedCategory.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setGenreFilter(genre: String) {
        _selectedGenreFilter.value = genre
    }

    fun setMinRating(rating: Float) {
        _minRatingFilter.value = rating
    }

    fun openMovieDetail(movie: Movie) {
        _selectedMovie.value = movie
    }

    fun closeMovieDetail() {
        _selectedMovie.value = null
    }

    fun openChannel(channel: Channel) {
        _activeChannel.value = channel
    }

    fun closeChannel() {
        _activeChannel.value = null
    }

    fun openLiveStream(live: LiveStream) {
        _activeLiveStream.value = live
    }

    fun closeLiveStream() {
        _activeLiveStream.value = null
    }

    fun postLiveComment(comment: String) {
        if (comment.isBlank()) return
        val newComment = LiveComment(
            id = UUID.randomUUID().toString(),
            userName = if (_language.value == "sw") "Wewe (Mtazamaji)" else "You (Viewer)",
            userAvatar = "",
            comment = comment.trim(),
            timeAgo = if (_language.value == "sw") "Sekunde chache" else "Just now"
        )
        _liveComments.value = listOf(newComment) + _liveComments.value
    }

    fun sendLiveHeart() {
        _liveLikesCount.value = _liveLikesCount.value + 1
    }

    // Admin Authentication
    fun setAdminPin(pin: String) {
        _adminPinInput.value = pin
        _adminPinError.value = null
    }

    fun loginAdmin(enteredPin: String) {
        // Standard admin PIN is 1234 or admin
        if (enteredPin == "1234" || enteredPin.equals("admin", ignoreCase = true)) {
            _isAdminLoggedIn.value = true
            _adminPinInput.value = ""
            _adminPinError.value = null
            showSnack(
                if (_language.value == "sw") "Umeingia kwenye Admin Panel kwa mafanikio!"
                else "Successfully logged into Admin Panel!"
            )
        } else {
            _adminPinError.value = if (_language.value == "sw") "PIN sio sahihi. Tumia 1234" else "Incorrect PIN. Use 1234"
        }
    }

    fun logoutAdmin() {
        _isAdminLoggedIn.value = false
        _adminPinInput.value = ""
        showSnack(
            if (_language.value == "sw") "Umetoka kwenye Admin Panel"
            else "Logged out from Admin Panel"
        )
    }

    fun addAdminMovie(
        title: String,
        swahiliTitle: String,
        category: MovieCategory,
        director: String,
        year: Int,
        duration: String,
        rating: Float,
        posterUrl: String,
        backdropUrl: String,
        synopsis: String,
        genres: String,
        trailerTitle: String
    ) {
        viewModelScope.launch {
            val movieId = "adm_" + UUID.randomUUID().toString().take(6)
            val movie = Movie(
                id = movieId,
                title = title.trim(),
                swahiliTitle = swahiliTitle.trim().ifEmpty { title.trim() },
                tagline = if (_language.value == "sw") "Filamu mpya ya kusisimua kwenye Sinema." else "Exciting new cinema release.",
                posterUrl = posterUrl.trim().ifEmpty { "https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=800&q=80" },
                backdropUrl = backdropUrl.trim().ifEmpty { "https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=1200&q=80" },
                rating = rating,
                matchPercentage = (rating * 10).toInt().coerceIn(70, 99),
                voteCount = 50,
                releaseYear = year,
                duration = duration.trim().ifEmpty { "2h 00m" },
                ageRating = "16+",
                quality = "4K Ultra HD",
                genres = genres.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                overviewSwahili = synopsis.trim(),
                overviewEnglish = synopsis.trim(),
                director = director.trim().ifEmpty { "Mwongozaji Maarufu" },
                cast = listOf(
                    com.example.data.model.CastMember("Mwigizaji Mkuu", "Kiongozi", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=200&q=80")
                ),
                category = category,
                trailerTitle = trailerTitle.trim().ifEmpty { "$title - Official Trailer" }
            )
            repository.addAdminMovie(movie)
            com.example.util.NotificationHelper.showMoviePublishedNotification(
                getApplication(),
                title,
                category.swahiliName
            )
            showSnack(
                if (_language.value == "sw") "Filamu ya '$title' imeongezwa na taarifa (notification) imetumwa!"
                else "Movie '$title' successfully added and notification sent!"
            )
        }
    }

    fun deleteAdminMovie(id: String) {
        viewModelScope.launch {
            repository.deleteAdminMovie(id)
            showSnack(
                if (_language.value == "sw") "Filamu imefutwa kwenye mfumo"
                else "Movie deleted successfully"
            )
        }
    }

    fun addChannelByServerId(
        serverId: String,
        category: String,
        customName: String? = null,
        customLogo: String? = null
    ) {
        viewModelScope.launch {
            val cleanId = serverId.trim().lowercase()
            val serverChannelsResult = com.example.data.api.UnlimitedChannelService.fetchChannels()
            val matchedChannel = serverChannelsResult.getOrNull()?.find { it.id.equals(cleanId, ignoreCase = true) }

            val channelName = customName?.takeIf { it.isNotBlank() }
                ?: matchedChannel?.name
                ?: cleanId.replace("-", " ").replaceFirstChar { it.uppercase() }

            val logo = customLogo?.takeIf { it.isNotBlank() }
                ?: matchedChannel?.logoUrl
                ?: "https://images.unsplash.com/photo-1594909122845-11baa439b7bf?w=400&q=80"

            val streamType = matchedChannel?.streamType ?: "hls"

            val channel = Channel(
                id = cleanId,
                name = channelName,
                category = category.trim().ifEmpty { "Sinema & Burudani" },
                currentShow = "Matangazo Mubashara (Live Stream)",
                nextShow = "Vipindi Vinavyofuata",
                resolution = if (streamType == "dash") "Full HD 1080p" else "HD 720p/1080p",
                logoUrl = logo,
                viewersCount = (3000..35000).random(),
                description = "Chaneli rasmi ya $channelName inayorushwa moja kwa moja kupitia huduma ya YALLYMAX PLUS TV.",
                serverId = cleanId,
                streamType = streamType
            )
            repository.addAdminChannel(channel)
            showSnack(
                if (_language.value == "sw") "Chaneli '$channelName' (ID: $cleanId) imeongezwa na imeunganishwa!"
                else "Channel '$channelName' (ID: $cleanId) added & connected!"
            )
        }
    }

    fun addAdminChannel(
        name: String,
        category: String,
        currentShow: String,
        nextShow: String,
        resolution: String,
        logoUrl: String,
        description: String,
        serverId: String? = null,
        streamType: String? = null
    ) {
        viewModelScope.launch {
            val finalId = serverId?.trim()?.ifEmpty { null } ?: ("ch_" + UUID.randomUUID().toString().take(6))
            val channel = Channel(
                id = finalId,
                name = name.trim(),
                category = category.trim().ifEmpty { "Sinema & Burudani" },
                currentShow = currentShow.trim().ifEmpty { "Filamu Maalum ya Leo" },
                nextShow = nextShow.trim().ifEmpty { "Tamthilia ya Usiku" },
                resolution = resolution.trim().ifEmpty { "HD 1080p" },
                logoUrl = logoUrl.trim().ifEmpty { "https://images.unsplash.com/photo-1594909122845-11baa439b7bf?w=400&q=80" },
                viewersCount = (1000..15000).random(),
                description = description.trim().ifEmpty { "Chaneli ya filamu na burudani." },
                serverId = serverId?.trim()?.ifEmpty { null } ?: finalId,
                streamType = streamType?.trim()?.ifEmpty { null }
            )
            repository.addAdminChannel(channel)
            showSnack(
                if (_language.value == "sw") "Chaneli ya '$name' imeongezwa kwa mafanikio!"
                else "Channel '$name' added successfully!"
            )
        }
    }

    fun syncAllServerChannels(silent: Boolean = false) {
        viewModelScope.launch {
            if (!silent) {
                _snackMessage.value = if (_language.value == "sw") "Inaanza kupakua chaneli zote kutoka server..." else "Syncing all channels from server..."
            }
            val result = com.example.data.api.UnlimitedChannelService.fetchChannels()
            result.onSuccess { serverList ->
                var addedCount = 0
                for (sc in serverList) {
                    val cat = mapServerChannelToCategory(sc.id, sc.name)
                    val channel = Channel(
                        id = sc.id,
                        name = sc.name,
                        category = cat,
                        currentShow = "Matangazo Mubashara (Live)",
                        nextShow = "Vipindi Vinavyofuata",
                        resolution = if (sc.streamType == "dash") "Full HD 1080p" else "HD 720p/1080p",
                        logoUrl = sc.logoUrl ?: "https://images.unsplash.com/photo-1594909122845-11baa439b7bf?w=400&q=80",
                        viewersCount = (4000..45000).random(),
                        description = "Chaneli ya ${sc.name} inayorushwa mubashara kupitia YALLYMAX PLUS TV.",
                        serverId = sc.id,
                        streamType = sc.streamType
                    )
                    repository.addAdminChannel(channel)
                    addedCount++
                }
                if (!silent) {
                    showSnack(
                        if (_language.value == "sw") "Chaneli zote $addedCount zimesawazishwa na ziko tayari kucheza!"
                        else "All $addedCount channels synced and ready to stream!"
                    )
                }
            }.onFailure { err ->
                if (!silent) {
                    showSnack("Hitilafu ya kusawazisha: ${err.message}")
                }
            }
        }
    }

    private fun mapServerChannelToCategory(id: String, name: String): String {
        val lower = "$id $name".lowercase()
        return when {
            lower.contains("sport") || lower.contains("league") || lower.contains("wwe") ||
            lower.contains("ufc") || lower.contains("barca") || lower.contains("madrid") ||
            lower.contains("cup") || lower.contains("motor") || lower.contains("fifa") ||
            lower.contains("tnt") || lower.contains("bein") -> "Michezo (Sports)"

            lower.contains("cartoon") || lower.contains("baby") || lower.contains("kid") ||
            lower.contains("cbeebies") || lower.contains("bean") || lower.contains("watoto") -> "Uhuishaji & Watoto"

            lower.contains("bongo") || lower.contains("wasafi") || lower.contains("azam-one") ||
            lower.contains("azam-two") || lower.contains("sinema-zetu") || lower.contains("dodoma") ||
            lower.contains("crown") || lower.contains("utv") || lower.contains("zbc") -> "Bongo Movies"

            lower.contains("movie") || lower.contains("action") || lower.contains("cinema") ||
            lower.contains("mbc") || lower.contains("ava") || lower.contains("gravitas") -> "Hollywood Action"

            lower.contains("cnn") || lower.contains("news") || lower.contains("earth") ||
            lower.contains("history") || lower.contains("nature") || lower.contains("mahaasin") ||
            lower.contains("muslim") || lower.contains("3abn") || lower.contains("hope") ||
            lower.contains("ebenezer") || lower.contains("travel") -> "Habari & Taarifa"

            else -> "Burudani & Tamthilia"
        }
    }

    fun deleteAdminChannel(id: String) {
        viewModelScope.launch {
            repository.deleteAdminChannel(id)
            showSnack(
                if (_language.value == "sw") "Chaneli imefutwa"
                else "Channel deleted"
            )
        }
    }

    fun addCategory(name: String) {
        viewModelScope.launch {
            val trimmed = name.trim()
            if (trimmed.isNotBlank()) {
                repository.addCategory(trimmed)
                showSnack(
                    if (_language.value == "sw") "Kitengo cha '$trimmed' kimeongezwa kwa mafanikio!"
                    else "Category '$trimmed' added successfully!"
                )
            }
        }
    }

    fun deleteCategory(name: String) {
        viewModelScope.launch {
            repository.deleteCategory(name)
            showSnack(
                if (_language.value == "sw") "Kitengo cha '$name' kimefutwa"
                else "Category '$name' deleted"
            )
        }
    }

    fun toggleWatchlist(movie: Movie) {
        viewModelScope.launch {
            val exists = watchlist.value.any { it.movieId == movie.id }
            if (exists) {
                repository.removeFromWatchlist(movie.id)
                showSnack(
                    if (_language.value == "sw") "Imeondolewa kwenye Orodha Yako"
                    else "Removed from your Watchlist"
                )
            } else {
                repository.addToWatchlist(movie)
                showSnack(
                    if (_language.value == "sw") "Imehifadhiwa kwenye Orodha Yako!"
                    else "Added to your Watchlist!"
                )
            }
        }
    }

    fun toggleWatched(movieId: String, currentStatus: Boolean) {
        viewModelScope.launch {
            repository.toggleWatched(movieId, !currentStatus)
            showSnack(
                if (!currentStatus) {
                    if (_language.value == "sw") "Hongera! Imewekwa alama ya imeangaliwa"
                    else "Marked as watched!"
                } else {
                    if (_language.value == "sw") "Imerejeshwa kwenye orodha ya kutazama"
                    else "Moved back to Watchlist"
                }
            )
        }
    }

    fun openReviewDialog(movie: Movie) {
        _reviewingMovie.value = movie
    }

    fun closeReviewDialog() {
        _reviewingMovie.value = null
    }

    fun submitReview(movieId: String, score: Int, reviewText: String) {
        viewModelScope.launch {
            val existing = watchlist.value.find { it.movieId == movieId }
            if (existing == null) {
                val movie = movies.value.find { it.id == movieId }
                if (movie != null) {
                    repository.addToWatchlist(movie)
                }
            }
            repository.saveUserReview(movieId, score, reviewText)
            closeReviewDialog()
            showSnack(
                if (_language.value == "sw") "Asante kwa maoni na nyota zako!"
                else "Thank you for your rating & review!"
            )
        }
    }

    // Trailer controls
    fun playTrailer(movie: Movie) {
        _activeTrailerMovie.value = movie
        _isTrailerPlaying.value = true
        _trailerProgress.value = 0f
        startTrailerTicker()
    }

    fun togglePlayPauseTrailer() {
        val willPlay = !_isTrailerPlaying.value
        _isTrailerPlaying.value = willPlay
        if (willPlay) {
            startTrailerTicker()
        } else {
            trailerJob?.cancel()
        }
    }

    fun toggleTrailerSound() {
        _isTrailerSoundOn.value = !_isTrailerSoundOn.value
    }

    fun seekTrailer(progress: Float) {
        _trailerProgress.value = progress.coerceIn(0f, 1f)
    }

    fun closeTrailer() {
        trailerJob?.cancel()
        _isTrailerPlaying.value = false
        _activeTrailerMovie.value = null
    }

    private fun startTrailerTicker() {
        trailerJob?.cancel()
        trailerJob = viewModelScope.launch {
            while (_isTrailerPlaying.value && _trailerProgress.value < 1f) {
                delay(200)
                val next = _trailerProgress.value + 0.01f
                if (next >= 1f) {
                    _trailerProgress.value = 1f
                    _isTrailerPlaying.value = false
                    break
                } else {
                    _trailerProgress.value = next
                }
            }
        }
    }

    // Ticket Booking
    fun startBooking(movie: Movie) {
        _bookingMovie.value = movie
        _selectedVenue.value = venues.firstOrNull()
        _selectedSeats.value = setOf("D4", "D5")
    }

    fun closeBooking() {
        _bookingMovie.value = null
    }

    fun selectVenue(venue: CinemaVenue) {
        _selectedVenue.value = venue
    }

    fun selectDate(date: String) {
        _selectedDate.value = date
    }

    fun selectTime(time: String) {
        _selectedTime.value = time
    }

    fun toggleSeat(seat: String) {
        val current = _selectedSeats.value.toMutableSet()
        if (current.contains(seat)) {
            if (current.size > 1) {
                current.remove(seat)
            }
        } else {
            if (current.size < 6) {
                current.add(seat)
            }
        }
        _selectedSeats.value = current
    }

    fun confirmBooking() {
        val movie = _bookingMovie.value ?: return
        val venue = _selectedVenue.value ?: venues.first()
        val seats = _selectedSeats.value.toList().sorted()
        val ticketId = "TKT-" + UUID.randomUUID().toString().take(6).uppercase()

        val basePrice = 14000
        val total = basePrice * seats.size
        val totalStr = String.format("%,d TZS", total)

        val ticket = CinemaTicket(
            id = ticketId,
            movieId = movie.id,
            movieTitle = movie.title,
            posterUrl = movie.posterUrl,
            localPosterRes = movie.localPosterRes,
            cinemaName = venue.name,
            location = venue.location,
            hall = venue.hall,
            date = _selectedDate.value,
            time = _selectedTime.value,
            seats = seats,
            ticketCode = "SNM-${(1000..9999).random()}-${seats.joinToString("")}",
            totalTzs = totalStr
        )

        viewModelScope.launch {
            repository.bookTicket(ticket)
            com.example.util.NotificationHelper.showTicketBookedNotification(
                getApplication(),
                movie.title,
                venue.name,
                seats.joinToString(", ")
            )
            closeBooking()
            showSnack(
                if (_language.value == "sw") "Tiketi zako za ${movie.title} zimekata! Taarifa imetumwa."
                else "Tickets confirmed for ${movie.title}! Notification sent."
            )
        }
    }

    fun sendBroadcastNotification(title: String, message: String) {
        com.example.util.NotificationHelper.showCustomNotification(
            getApplication(),
            title.trim().ifEmpty { "Taarifa Mpya ya Sinema" },
            message.trim().ifEmpty { "Tazama habari mpya za filamu na chaneli zetu!" }
        )
        showSnack(
            if (_language.value == "sw") "Taarifa (Notification) imetumwa kwenye simu!"
            else "Notification sent to system!"
        )
    }

    fun cancelTicket(ticketId: String) {
        viewModelScope.launch {
            repository.cancelTicket(ticketId)
            showSnack(
                if (_language.value == "sw") "Tiketi imeghairiwa"
                else "Ticket cancelled"
            )
        }
    }

    fun clearSnack() {
        _snackMessage.value = null
    }

    private fun showSnack(msg: String) {
        _snackMessage.value = msg
    }
}
