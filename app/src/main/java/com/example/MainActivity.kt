package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.MovieStreamPlayerDialog
import com.example.ui.components.ReviewDialog
import com.example.ui.components.SubscriptionDialog
import com.example.ui.components.TicketBookingDialog
import com.example.ui.components.TrailerPlayerDialog
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChannelLivePlayerDialog
import com.example.ui.screens.ChannelsScreen
import com.example.ui.screens.MovieDetailScreen
import com.example.ui.screens.MovieProfileScreen
import com.example.ui.screens.YallyDetailScreen
import com.example.ui.screens.YallyExploreScreen
import com.example.ui.screens.YallyHomeScreen
import com.example.ui.screens.YallySearchScreen
import com.example.ui.screens.YallyStaffDialog
import com.example.ui.theme.CinemaDark
import com.example.ui.theme.CinemaRed
import com.example.ui.theme.SinemaTheme
import com.example.ui.theme.TextMuted
import com.example.ui.viewmodel.MovieViewModel
import com.example.ui.viewmodel.YallyMoviesViewModel
import com.example.util.AdminConstants

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

class MainActivity : ComponentActivity() {

    private val viewModel: MovieViewModel by viewModels()
    private val yallyViewModel: YallyMoviesViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SinemaTheme {
                SinemaApp(viewModel = viewModel, yallyViewModel = yallyViewModel)
            }
        }
    }
}

@Composable
fun SinemaApp(
    viewModel: MovieViewModel,
    yallyViewModel: YallyMoviesViewModel
) {
    // Request POST_NOTIFICATIONS permission on Android 13+
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val language by viewModel.language.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val selectedMovie by viewModel.selectedMovie.collectAsStateWithLifecycle()

    val activeUser by viewModel.activeUser.collectAsStateWithLifecycle()
    val isAuthScreenOpen by viewModel.isAuthScreenOpen.collectAsStateWithLifecycle()

    val isCountdownEnabled by viewModel.isCountdownEnabled.collectAsStateWithLifecycle()
    val isSubscribed by viewModel.isSubscribed.collectAsStateWithLifecycle()
    val subscriptionPlan by viewModel.subscriptionPlan.collectAsStateWithLifecycle()
    val isSubscriptionDialogOpen by viewModel.isSubscriptionDialogOpen.collectAsStateWithLifecycle()
    val subscriptionPlans by viewModel.subscriptionPlans.collectAsStateWithLifecycle()
    val harakaPayApiKey by viewModel.harakaPayApiKey.collectAsStateWithLifecycle()
    val harakaPayMerchantId by viewModel.harakaPayMerchantId.collectAsStateWithLifecycle()

    val movies by viewModel.movies.collectAsStateWithLifecycle()
    val channels by viewModel.channels.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val liveStreams by viewModel.liveStreams.collectAsStateWithLifecycle()
    val activeChannel by viewModel.activeChannel.collectAsStateWithLifecycle()
    val activeLiveStream by viewModel.activeLiveStream.collectAsStateWithLifecycle()
    val liveComments by viewModel.liveComments.collectAsStateWithLifecycle()
    val liveLikesCount by viewModel.liveComments.collectAsStateWithLifecycle()

    val isAdminLoggedIn by viewModel.isAdminLoggedIn.collectAsStateWithLifecycle()
    val adminPinInput by viewModel.adminPinInput.collectAsStateWithLifecycle()
    val adminPinError by viewModel.adminPinError.collectAsStateWithLifecycle()

    val activeTrailerMovie by viewModel.activeTrailerMovie.collectAsStateWithLifecycle()
    val isTrailerPlaying by viewModel.isTrailerPlaying.collectAsStateWithLifecycle()
    val trailerProgress by viewModel.trailerProgress.collectAsStateWithLifecycle()
    val isTrailerSoundOn by viewModel.isTrailerSoundOn.collectAsStateWithLifecycle()

    val bookingMovie by viewModel.bookingMovie.collectAsStateWithLifecycle()
    val selectedVenue by viewModel.selectedVenue.collectAsStateWithLifecycle()
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val selectedTime by viewModel.selectedTime.collectAsStateWithLifecycle()
    val selectedSeats by viewModel.selectedSeats.collectAsStateWithLifecycle()

    val reviewingMovie by viewModel.reviewingMovie.collectAsStateWithLifecycle()
    val watchlist by viewModel.watchlist.collectAsStateWithLifecycle()
    val bookedTickets by viewModel.bookedTickets.collectAsStateWithLifecycle()
    val snackMessage by viewModel.snackMessage.collectAsStateWithLifecycle()

    val watchlistIds = remember(watchlist) { watchlist.map { it.movieId }.toSet() }
    val snackbarHostState = remember { SnackbarHostState() }
    val useSwahili = language == "sw"

    // --- YALLYMOVIES PLUS API State ---
    val isHomeLoading by yallyViewModel.isHomeLoading.collectAsStateWithLifecycle()
    val homeError by yallyViewModel.homeError.collectAsStateWithLifecycle()
    val banners by yallyViewModel.banners.collectAsStateWithLifecycle()
    val trendingItems by yallyViewModel.trendingItems.collectAsStateWithLifecycle()
    val hotMovies by yallyViewModel.hotMovies.collectAsStateWithLifecycle()
    val hotTv by yallyViewModel.hotTv.collectAsStateWithLifecycle()
    val homeShelves by yallyViewModel.homeShelves.collectAsStateWithLifecycle()

    val exploreCategory by yallyViewModel.exploreCategory.collectAsStateWithLifecycle()
    val selectedGenre by yallyViewModel.selectedGenre.collectAsStateWithLifecycle()
    val selectedSort by yallyViewModel.selectedSort.collectAsStateWithLifecycle()
    val exploreItems by yallyViewModel.exploreItems.collectAsStateWithLifecycle()
    val rankingCategories by yallyViewModel.rankingCategories.collectAsStateWithLifecycle()
    val selectedRankingId by yallyViewModel.selectedRankingId.collectAsStateWithLifecycle()
    val isExploreLoading by yallyViewModel.isExploreLoading.collectAsStateWithLifecycle()
    val exploreHasMore by yallyViewModel.exploreHasMore.collectAsStateWithLifecycle()
    val exploreError by yallyViewModel.exploreError.collectAsStateWithLifecycle()

    val searchQuery by yallyViewModel.searchQuery.collectAsStateWithLifecycle()
    val searchFilterType by yallyViewModel.searchFilterType.collectAsStateWithLifecycle()
    val popularSearches by yallyViewModel.popularSearches.collectAsStateWithLifecycle()
    val searchSuggestions by yallyViewModel.suggestions.collectAsStateWithLifecycle()
    val searchResults by yallyViewModel.searchResults.collectAsStateWithLifecycle()
    val isSearching by yallyViewModel.isSearching.collectAsStateWithLifecycle()
    val searchError by yallyViewModel.searchError.collectAsStateWithLifecycle()

    val activeApiItem by yallyViewModel.activeItem.collectAsStateWithLifecycle()
    val activeApiDetail by yallyViewModel.activeDetail.collectAsStateWithLifecycle()
    val isDetailLoading by yallyViewModel.isDetailLoading.collectAsStateWithLifecycle()
    val apiSeasons by yallyViewModel.seasons.collectAsStateWithLifecycle()
    val selectedSeason by yallyViewModel.selectedSeason.collectAsStateWithLifecycle()
    val selectedEpisode by yallyViewModel.selectedEpisode.collectAsStateWithLifecycle()
    val apiStreams by yallyViewModel.streams.collectAsStateWithLifecycle()
    val apiCaptions by yallyViewModel.captions.collectAsStateWithLifecycle()
    val isStreamsLoading by yallyViewModel.isStreamsLoading.collectAsStateWithLifecycle()
    val streamsError by yallyViewModel.streamsError.collectAsStateWithLifecycle()
    val apiRecommendations by yallyViewModel.recommendations.collectAsStateWithLifecycle()
    val savedApiMovies by yallyViewModel.savedMovies.collectAsStateWithLifecycle()

    val activeStaff by yallyViewModel.activeStaff.collectAsStateWithLifecycle()
    val staffWorks by yallyViewModel.staffWorks.collectAsStateWithLifecycle()
    val isStaffLoading by yallyViewModel.isStaffLoading.collectAsStateWithLifecycle()
    val activeStreamSession by yallyViewModel.activeStreamSession.collectAsStateWithLifecycle()
    val yallyToast by yallyViewModel.toastMessage.collectAsStateWithLifecycle()

    LaunchedEffect(snackMessage) {
        snackMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSnack()
        }
    }

    LaunchedEffect(yallyToast) {
        yallyToast?.let {
            snackbarHostState.showSnackbar(it)
            yallyViewModel.clearToast()
        }
    }

    val hasAdminAccess = activeUser != null && AdminConstants.isAdminPhone(activeUser?.phoneNumber)

    LaunchedEffect(hasAdminAccess, currentTab) {
        if (currentTab == 5 && !hasAdminAccess) {
            viewModel.setTab(0)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // App Custom Wallpaper Background (Uploaded by User)
        Image(
            painter = painterResource(id = R.drawable.app_main_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Dark translucent scrim to ensure readability of all components
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.50f))
        )

        if (activeUser == null) {
            // Mandatory Auth Gate: Nobody can access or view inside the app without registering / logging in
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Transparent)
            ) {
                AuthScreen(
                    language = language,
                    isMandatoryGate = true,
                    onLoginSuccess = { phone, pin -> viewModel.loginUser(phone, pin) },
                    onRegisterSuccess = { phone, pin, email, name, photoUrl ->
                        viewModel.registerUser(phone, pin, email, name, photoUrl)
                    },
                    onSkipOrClose = { /* Mandatory gate: bypass disallowed */ }
                )
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(androidx.compose.ui.Alignment.BottomCenter)
                        .padding(bottom = 16.dp)
                )
            }
        } else {
            Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (selectedMovie == null && activeApiItem == null && activeStreamSession == null && activeStaff == null && activeLiveStream == null && activeChannel == null && !isAuthScreenOpen) {
                    NavigationBar(
                        containerColor = CinemaDark.copy(alpha = 0.94f),
                        tonalElevation = 8.dp,
                        modifier = Modifier
                            .testTag("bottom_nav_bar")
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        val navItems = listOf(
                            NavTabItem(
                                tabIndex = 0,
                                labelSwahili = "Nyumbani",
                                labelEnglish = "Home",
                                selectedIcon = Icons.Filled.Home,
                                unselectedIcon = Icons.Outlined.Home,
                                testTag = "nav_home"
                            ),
                            NavTabItem(
                                tabIndex = 1,
                                labelSwahili = "Gundua",
                                labelEnglish = "Explore",
                                selectedIcon = Icons.Filled.Explore,
                                unselectedIcon = Icons.Outlined.Explore,
                                testTag = "nav_explore"
                            ),
                            NavTabItem(
                                tabIndex = 2,
                                labelSwahili = "Tafuta",
                                labelEnglish = "Search",
                                selectedIcon = Icons.Filled.Search,
                                unselectedIcon = Icons.Outlined.Search,
                                testTag = "nav_search"
                            ),
                            NavTabItem(
                                tabIndex = 3,
                                labelSwahili = "TV Live",
                                labelEnglish = "Channels",
                                selectedIcon = Icons.Filled.LiveTv,
                                unselectedIcon = Icons.Outlined.LiveTv,
                                testTag = "nav_channel"
                            ),
                            NavTabItem(
                                tabIndex = 4,
                                labelSwahili = "Akaunti",
                                labelEnglish = "Profile",
                                selectedIcon = Icons.Filled.Person,
                                unselectedIcon = Icons.Outlined.Person,
                                testTag = "nav_profile"
                            )
                        )

                    navItems.forEach { item ->
                        val isSelected = currentTab == item.tabIndex
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { viewModel.setTab(item.tabIndex) },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = if (useSwahili) item.labelSwahili else item.labelEnglish
                                )
                            },
                            label = {
                                Text(
                                    text = if (useSwahili) item.labelSwahili else item.labelEnglish,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.White,
                                selectedTextColor = CinemaRed,
                                indicatorColor = CinemaRed,
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted
                            ),
                            modifier = Modifier.testTag(item.testTag)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color.Transparent)
        ) {
            if (isAuthScreenOpen) {
                // Register and Login Screen
                AuthScreen(
                    language = language,
                    onLoginSuccess = { phone, pin -> viewModel.loginUser(phone, pin) },
                    onRegisterSuccess = { phone, pin, email, name, photoUrl ->
                        viewModel.registerUser(phone, pin, email, name, photoUrl)
                    },
                    onSkipOrClose = { viewModel.closeAuthScreen() }
                )
            } else if (selectedMovie != null) {
                // Movie Profile / Full Detailed View
                val currentMovie = selectedMovie!!
                val watchlistItem = watchlist.find { it.movieId == currentMovie.id }
                MovieDetailScreen(
                    movie = currentMovie,
                    isInWatchlist = watchlistIds.contains(currentMovie.id),
                    watchlistItem = watchlistItem,
                    allMovies = movies,
                    language = language,
                    onBack = { viewModel.closeMovieDetail() },
                    onPlayTrailer = { viewModel.playTrailer(it) },
                    onWatchlistToggle = { viewModel.toggleWatchlist(it) },
                    onToggleWatched = { id, status -> viewModel.toggleWatched(id, status) },
                    onBookTicket = { viewModel.startBooking(it) },
                    onOpenReview = { viewModel.openReviewDialog(it) },
                    onSelectSimilarMovie = { viewModel.openMovieDetail(it) }
                )
            } else {
                AnimatedContent(
                    targetState = currentTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "TabContent"
                ) { tab ->
                    when (tab) {
                        0 -> YallyHomeScreen(
                            banners = banners,
                            trendingItems = trendingItems,
                            hotMovies = hotMovies,
                            hotTv = hotTv,
                            shelves = homeShelves,
                            isLoading = isHomeLoading,
                            error = homeError,
                            useSwahili = useSwahili,
                            hasAdminAccess = hasAdminAccess,
                            onMediaClick = { yallyViewModel.openMediaDetail(it) },
                            onQuickCategory = { cat ->
                                yallyViewModel.selectExploreCategory(cat)
                                viewModel.setTab(1)
                            },
                            onSearchClick = { viewModel.setTab(2) },
                            onToggleLanguage = { viewModel.toggleLanguage() },
                            onAdminClick = { viewModel.setTab(5) },
                            onRetry = { yallyViewModel.loadHomeData() }
                        )

                        1 -> YallyExploreScreen(
                            selectedCategory = exploreCategory,
                            selectedGenre = selectedGenre,
                            selectedSort = selectedSort,
                            items = exploreItems,
                            rankingCategories = rankingCategories,
                            selectedRankingId = selectedRankingId,
                            isLoading = isExploreLoading,
                            hasMore = exploreHasMore,
                            error = exploreError,
                            useSwahili = useSwahili,
                            onSelectCategory = { yallyViewModel.selectExploreCategory(it) },
                            onSelectGenre = { yallyViewModel.selectGenre(it) },
                            onSelectSort = { yallyViewModel.selectSort(it) },
                            onSelectRanking = { yallyViewModel.selectRanking(it) },
                            onLoadMore = { yallyViewModel.loadExplore(reset = false) },
                            onRetry = { yallyViewModel.loadExplore(reset = true) },
                            onMediaClick = { yallyViewModel.openMediaDetail(it) }
                        )

                        2 -> YallySearchScreen(
                            query = searchQuery,
                            filterType = searchFilterType,
                            popularSearches = popularSearches,
                            suggestions = searchSuggestions,
                            results = searchResults,
                            isSearching = isSearching,
                            error = searchError,
                            useSwahili = useSwahili,
                            onQueryChange = { yallyViewModel.onSearchQueryChange(it) },
                            onFilterChange = { yallyViewModel.setSearchFilterType(it) },
                            onSubmitSearch = { yallyViewModel.executeSearch(it) },
                            onMediaClick = { yallyViewModel.openMediaDetail(it) }
                        )

                        3 -> ChannelsScreen(
                            channels = channels,
                            activeChannel = activeChannel,
                            language = language,
                            onChannelClick = { viewModel.openChannel(it) },
                            onCloseChannel = { viewModel.closeChannel() }
                        )

                        4 -> MovieProfileScreen(
                            activeUser = activeUser,
                            watchlistItems = watchlist,
                            allMovies = movies,
                            tickets = bookedTickets,
                            language = language,
                            onMovieClick = { viewModel.openMovieDetail(it) },
                            onToggleWatched = { id, status -> viewModel.toggleWatched(id, status) },
                            onRemoveFromWatchlist = { id ->
                                movies.find { it.id == id }?.let { viewModel.toggleWatchlist(it) }
                            },
                            onOpenAuth = { viewModel.openAuthScreen() },
                            onLogout = { viewModel.logoutUser() },
                            onOpenAdminPanel = { viewModel.setTab(5) },
                            onExploreMovies = { viewModel.setTab(0) },
                            isSubscribed = isSubscribed,
                            subscriptionPlan = subscriptionPlan,
                            onOpenSubscription = { viewModel.openSubscriptionDialog() }
                        )

                        5 -> AdminPanelScreen(
                            activeUser = activeUser,
                            isLoggedIn = isAdminLoggedIn,
                            pinInput = adminPinInput,
                            pinError = adminPinError,
                            movies = movies,
                            channels = channels,
                            categories = categories,
                            language = language,
                            isCountdownEnabled = isCountdownEnabled,
                            onToggleCountdown = { viewModel.toggleCountdownSystem(it) },
                            onPinChange = { viewModel.setAdminPin(it) },
                            onLogin = { viewModel.loginAdmin(it) },
                            onLogout = { viewModel.logoutAdmin() },
                            onOpenAuth = { viewModel.openAuthScreen() },
                            onAddCategory = { viewModel.addCategory(it) },
                            onDeleteCategory = { viewModel.deleteCategory(it) },
                            onAddMovie = { title, swTitle, cat, dir, yr, dur, rat, pos, bg, syn, gen, trl ->
                                viewModel.addAdminMovie(title, swTitle, cat, dir, yr, dur, rat, pos, bg, syn, gen, trl)
                            },
                            onDeleteMovie = { viewModel.deleteAdminMovie(it) },
                            onAddChannel = { name, cat, cur, nxt, res, logo, desc ->
                                viewModel.addAdminChannel(name, cat, cur, nxt, res, logo, desc)
                            },
                            onDeleteChannel = { viewModel.deleteAdminChannel(it) },
                            onAddChannelByServerId = { sId, cat, name ->
                                viewModel.addChannelByServerId(sId, cat, name)
                            },
                            onSyncAllServerChannels = { viewModel.syncAllServerChannels() },
                            onSendNotification = { title, msg ->
                                viewModel.sendBroadcastNotification(title, msg)
                            },
                            subscriptionPlans = subscriptionPlans,
                            onUpdatePlanPrice = { id, price, name -> viewModel.updatePlanPrice(id, price, name) },
                            harakaPayApiKey = harakaPayApiKey,
                            harakaPayMerchantId = harakaPayMerchantId,
                            onUpdateHarakaPayConfig = { key, mId -> viewModel.updateHarakaPayConfig(key, mId) }
                        )
                    }
                }
            }

            // YALLYMOVIES PLUS Full Movie/Series Detail Overlay
            activeApiItem?.let { currentItem ->
                val isSaved = savedApiMovies.any { it.subjectId == currentItem.subjectId }
                YallyDetailScreen(
                    item = currentItem,
                    detail = activeApiDetail,
                    isDetailLoading = isDetailLoading,
                    seasons = apiSeasons,
                    selectedSeason = selectedSeason,
                    selectedEpisode = selectedEpisode,
                    streams = apiStreams,
                    captions = apiCaptions,
                    isStreamsLoading = isStreamsLoading,
                    streamsError = streamsError,
                    recommendations = apiRecommendations,
                    isSaved = isSaved,
                    useSwahili = useSwahili,
                    onBack = { yallyViewModel.closeDetail() },
                    onPlayClick = { idx -> yallyViewModel.playMainStream(idx) },
                    onTrailerClick = { yallyViewModel.playTrailer() },
                    onToggleSave = { yallyViewModel.toggleSavedMovie(currentItem) },
                    onSelectEpisode = { se, ep -> yallyViewModel.selectEpisode(se, ep) },
                    onRetryStreams = { yallyViewModel.retryLoadStreams() },
                    onStaffClick = { staffId -> yallyViewModel.openStaffProfile(staffId) },
                    onRecommendationClick = { rec -> yallyViewModel.openMediaDetail(rec) }
                )
            }

            // Actor / Staff Profile Overlay
            activeStaff?.let { staffProfile ->
                YallyStaffDialog(
                    staff = staffProfile,
                    works = staffWorks,
                    isLoading = isStaffLoading,
                    useSwahili = useSwahili,
                    onWorkClick = { work ->
                        yallyViewModel.closeStaffProfile()
                        yallyViewModel.openMediaDetail(work)
                    },
                    onClose = { yallyViewModel.closeStaffProfile() }
                )
            }

            // Media3 ExoPlayer Stream & Trailer Player Overlay
            activeStreamSession?.let { session ->
                MovieStreamPlayerDialog(
                    session = session,
                    useSwahili = useSwahili,
                    onSelectQuality = { idx -> yallyViewModel.selectStreamQuality(idx) },
                    onClose = { yallyViewModel.closePlayer() }
                )
            }

            // Trailer Player Dialog
            activeTrailerMovie?.let { movie ->
                TrailerPlayerDialog(
                    movie = movie,
                    isPlaying = isTrailerPlaying,
                    progress = trailerProgress,
                    isSoundOn = isTrailerSoundOn,
                    onPlayPause = { viewModel.togglePlayPauseTrailer() },
                    onSeek = { viewModel.seekTrailer(it) },
                    onToggleSound = { viewModel.toggleTrailerSound() },
                    onClose = { viewModel.closeTrailer() },
                    useSwahili = useSwahili
                )
            }

            // Ticket Booking Dialog
            bookingMovie?.let { movie ->
                TicketBookingDialog(
                    movie = movie,
                    venues = viewModel.venues,
                    selectedVenue = selectedVenue,
                    selectedDate = selectedDate,
                    selectedTime = selectedTime,
                    selectedSeats = selectedSeats,
                    onSelectVenue = { viewModel.selectVenue(it) },
                    onSelectDate = { viewModel.selectDate(it) },
                    onSelectTime = { viewModel.selectTime(it) },
                    onToggleSeat = { viewModel.toggleSeat(it) },
                    onConfirm = { viewModel.confirmBooking() },
                    onClose = { viewModel.closeBooking() },
                    useSwahili = useSwahili
                )
            }

            // Review & Rating Dialog
            reviewingMovie?.let { movie ->
                val currentItem = watchlist.find { it.movieId == movie.id }
                ReviewDialog(
                    movie = movie,
                    initialRating = currentItem?.userScore ?: 5,
                    initialReview = currentItem?.userReview ?: "",
                    onDismiss = { viewModel.closeReviewDialog() },
                    onSubmit = { score, review ->
                        viewModel.submitReview(movie.id, score, review)
                    },
                    useSwahili = useSwahili
                )
            }

            // Global Channel Live Player Dialog with 1:30 Free Trial Countdown
            activeChannel?.let { channel ->
                ChannelLivePlayerDialog(
                    channel = channel,
                    useSwahili = useSwahili,
                    isCountdownEnabled = isCountdownEnabled,
                    isSubscribed = isSubscribed,
                    isAdmin = hasAdminAccess,
                    onTrialExpired = { viewModel.openSubscriptionDialog() },
                    onClose = { viewModel.closeChannel() }
                )
            }

            // Subscription & Paywall Dialog
            if (isSubscriptionDialogOpen) {
                SubscriptionDialog(
                    userPhone = activeUser?.phoneNumber ?: "",
                    plans = subscriptionPlans,
                    harakaPayApiKey = harakaPayApiKey,
                    harakaPayMerchantId = harakaPayMerchantId,
                    useSwahili = useSwahili,
                    onSubscribe = { planName, days, price ->
                        viewModel.subscribePackage(planName, days, price)
                    },
                    onDismiss = { viewModel.closeSubscriptionDialog() }
                )
            }
        }
    }
}
}
}

private data class NavTabItem(
    val tabIndex: Int,
    val labelSwahili: String,
    val labelEnglish: String,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val testTag: String
)
