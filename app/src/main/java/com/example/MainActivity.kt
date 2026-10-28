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
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Videocam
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
import com.example.ui.components.ReviewDialog
import com.example.ui.components.TicketBookingDialog
import com.example.ui.components.TrailerPlayerDialog
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChannelLivePlayerDialog
import com.example.ui.screens.ChannelsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveScreen
import com.example.ui.screens.MovieDetailScreen
import com.example.ui.screens.MovieProfileScreen
import com.example.ui.theme.CinemaBlack
import com.example.ui.theme.CinemaDark
import com.example.ui.theme.CinemaRed
import com.example.ui.theme.SinemaTheme
import com.example.ui.theme.TextMuted
import com.example.ui.viewmodel.MovieViewModel
import com.example.util.AdminConstants

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

class MainActivity : ComponentActivity() {

    private val viewModel: MovieViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SinemaTheme {
                SinemaApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun SinemaApp(viewModel: MovieViewModel) {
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

    LaunchedEffect(snackMessage) {
        snackMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSnack()
        }
    }

    val hasAdminAccess = activeUser != null && AdminConstants.isAdminPhone(activeUser?.phoneNumber)

    LaunchedEffect(hasAdminAccess, currentTab) {
        if (currentTab == 4 && !hasAdminAccess) {
            viewModel.setTab(0)
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (selectedMovie == null && activeLiveStream == null && activeChannel == null && !isAuthScreenOpen) {
                NavigationBar(
                    containerColor = CinemaDark,
                    tonalElevation = 8.dp,
                    modifier = Modifier
                        .testTag("bottom_nav_bar")
                        .windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    val navItems = buildList {
                        add(
                            NavTabItem(
                                tabIndex = 0,
                                labelSwahili = "Home",
                                labelEnglish = "Home",
                                selectedIcon = Icons.Filled.Home,
                                unselectedIcon = Icons.Outlined.Home,
                                testTag = "nav_home"
                            )
                        )
                        add(
                            NavTabItem(
                                tabIndex = 1,
                                labelSwahili = "Channel",
                                labelEnglish = "Channels",
                                selectedIcon = Icons.Filled.LiveTv,
                                unselectedIcon = Icons.Outlined.LiveTv,
                                testTag = "nav_channel"
                            )
                        )
                        add(
                            NavTabItem(
                                tabIndex = 2,
                                labelSwahili = "Live",
                                labelEnglish = "Live",
                                selectedIcon = Icons.Filled.Videocam,
                                unselectedIcon = Icons.Outlined.Videocam,
                                testTag = "nav_live"
                            )
                        )
                        add(
                            NavTabItem(
                                tabIndex = 3,
                                labelSwahili = "Profile",
                                labelEnglish = "Profile",
                                selectedIcon = Icons.Filled.Person,
                                unselectedIcon = Icons.Outlined.Person,
                                testTag = "nav_profile"
                            )
                        )
                        if (hasAdminAccess) {
                            add(
                                NavTabItem(
                                    tabIndex = 4,
                                    labelSwahili = "Admin",
                                    labelEnglish = "Admin",
                                    selectedIcon = Icons.Filled.AdminPanelSettings,
                                    unselectedIcon = Icons.Outlined.AdminPanelSettings,
                                    testTag = "nav_admin"
                                )
                            )
                        }
                    }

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
                .background(CinemaBlack)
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
                        0 -> HomeScreen(
                            movies = movies,
                            watchlistIds = watchlistIds,
                            selectedCategory = selectedCategory,
                            categories = categories,
                            channels = channels,
                            language = language,
                            activeUser = activeUser,
                            onCategorySelect = { viewModel.selectCategory(it) },
                            onMovieClick = { viewModel.openMovieDetail(it) },
                            onPlayTrailer = { viewModel.playTrailer(it) },
                            onWatchlistToggle = { viewModel.toggleWatchlist(it) },
                            onBookTicket = { viewModel.startBooking(it) },
                            onToggleLanguage = { viewModel.toggleLanguage() },
                            onOpenAuth = { viewModel.openAuthScreen() },
                            onChannelClick = { viewModel.openChannel(it) }
                        )

                        1 -> ChannelsScreen(
                            channels = channels,
                            activeChannel = activeChannel,
                            language = language,
                            onChannelClick = { viewModel.openChannel(it) },
                            onCloseChannel = { viewModel.closeChannel() }
                        )

                        2 -> LiveScreen(
                            liveStreams = liveStreams,
                            activeStream = activeLiveStream,
                            comments = liveComments,
                            likesCount = 4280,
                            language = language,
                            onOpenStream = { viewModel.openLiveStream(it) },
                            onCloseStream = { viewModel.closeLiveStream() },
                            onSendComment = { viewModel.postLiveComment(it) },
                            onSendLike = { viewModel.sendLiveHeart() }
                        )

                        3 -> MovieProfileScreen(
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
                            onOpenAdminPanel = { viewModel.setTab(4) },
                            onExploreMovies = { viewModel.setTab(0) }
                        )

                        4 -> AdminPanelScreen(
                            activeUser = activeUser,
                            isLoggedIn = isAdminLoggedIn,
                            pinInput = adminPinInput,
                            pinError = adminPinError,
                            movies = movies,
                            channels = channels,
                            categories = categories,
                            language = language,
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
                            }
                        )
                    }
                }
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

            // Global Channel Live Player Dialog
            activeChannel?.let { channel ->
                ChannelLivePlayerDialog(
                    channel = channel,
                    useSwahili = useSwahili,
                    onClose = { viewModel.closeChannel() }
                )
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
