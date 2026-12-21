package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocalMovies
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import com.example.util.AdminConstants
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.local.UserAccountEntity
import com.example.data.local.WatchlistEntity
import com.example.data.model.CinemaTicket
import com.example.data.model.Movie
import com.example.ui.components.MoviePosterImage
import com.example.ui.theme.CinemaBlack
import com.example.ui.theme.CinemaBorder
import com.example.ui.theme.CinemaCard
import com.example.ui.theme.CinemaDark
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.CinemaGreen
import com.example.ui.theme.CinemaRed
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MovieProfileScreen(
    activeUser: UserAccountEntity?,
    watchlistItems: List<WatchlistEntity>,
    allMovies: List<Movie>,
    tickets: List<CinemaTicket>,
    language: String,
    onMovieClick: (Movie) -> Unit,
    onToggleWatched: (String, Boolean) -> Unit,
    onRemoveFromWatchlist: (String) -> Unit,
    onOpenAuth: () -> Unit,
    onLogout: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onExploreMovies: () -> Unit,
    isSubscribed: Boolean = false,
    subscriptionPlan: String? = null,
    onOpenSubscription: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val useSwahili = language == "sw"
    var selectedProfileTab by remember { mutableIntStateOf(0) } // 0 = Watchlist, 1 = Watched, 2 = Reviews, 3 = Tickets

    val toWatchList = watchlistItems.filter { !it.isWatched }
    val watchedList = watchlistItems.filter { it.isWatched }
    val reviewedList = watchlistItems.filter { it.userScore > 0 }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CinemaBlack)
            .testTag("movie_profile_screen")
    ) {
        // User Profile Header Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, CinemaBorder, RoundedCornerShape(20.dp)),
                colors = CardDefaults.cardColors(containerColor = CinemaCard)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    if (activeUser != null) {
                        // Logged In User State
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, CinemaGold, CircleShape)
                            ) {
                                AsyncImage(
                                    model = activeUser.photoUrl,
                                    contentDescription = activeUser.fullName,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = activeUser.fullName,
                                        color = TextPrimary,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Box(
                                        modifier = Modifier
                                            .background(CinemaGold, RoundedCornerShape(4.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "VIP",
                                            color = Color.Black,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(3.dp))

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.Phone, null, tint = CinemaRed, modifier = Modifier.size(11.dp))
                                    Text(text = activeUser.phoneNumber, color = TextSecondary, fontSize = 11.sp)
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.Email, null, tint = CinemaGold, modifier = Modifier.size(11.dp))
                                    Text(text = activeUser.email, color = TextMuted, fontSize = 10.sp, maxLines = 1)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Active Subscription / Plan Status Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(CinemaDark)
                                .border(1.dp, if (isSubscribed) CinemaGold else CinemaBorder, RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (useSwahili) "Hali ya Kifurushi" else "Subscription Status",
                                    color = TextMuted,
                                    fontSize = 10.sp
                                )
                                Text(
                                    text = if (isSubscribed)
                                        (subscriptionPlan ?: "VIP Pass - Imewezeshwa")
                                    else
                                        (if (useSwahili) "Bila Kifurushi (Dakika 1:30 Bure)" else "Free Trial (1:30)"),
                                    color = if (isSubscribed) CinemaGreen else CinemaGold,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Button(
                                onClick = onOpenSubscription,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSubscribed) CinemaBorder else CinemaRed
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.testTag("profile_upgrade_subscription_btn")
                            ) {
                                Text(
                                    text = if (isSubscribed)
                                        (if (useSwahili) "Ongeza Muda" else "Extend")
                                    else
                                        (if (useSwahili) "Lipia Kifurushi" else "Subscribe"),
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        val hasAdminAccess = AdminConstants.isAdminUser(activeUser.phoneNumber, activeUser.email)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onLogout,
                                modifier = if (hasAdminAccess) Modifier.weight(1f) else Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = CinemaRed),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Logout, null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = if (useSwahili) "Ondoka (Logout)" else "Log Out", fontSize = 11.sp)
                            }

                            if (hasAdminAccess) {
                                Button(
                                    onClick = onOpenAdminPanel,
                                    modifier = Modifier
                                        .weight(1.2f)
                                        .testTag("profile_admin_panel_shortcut_btn"),
                                    colors = ButtonDefaults.buttonColors(containerColor = CinemaDark),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.AdminPanelSettings, null, tint = CinemaGold, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (useSwahili) "Admin Panel" else "Admin Panel",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    } else {
                        // Not Logged In Prompt
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(CinemaDark),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Person, null, tint = TextMuted, modifier = Modifier.size(28.dp))
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (useSwahili) "Ingia au Jisajili" else "Login or Register",
                                    color = TextPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (useSwahili) "Weka simu, PIN ya namba 4, email na jina ili kupata akaunti."
                                    else "Sign up with phone, 4-digit PIN, email and name.",
                                    color = TextMuted,
                                    fontSize = 11.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = onOpenAuth,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("profile_open_auth_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = CinemaRed),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = if (useSwahili) "Ingia / Jisajili Sasa" else "Login / Register Now",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }

                            Button(
                                onClick = onOpenAdminPanel,
                                modifier = Modifier.weight(0.9f),
                                colors = ButtonDefaults.buttonColors(containerColor = CinemaDark),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.AdminPanelSettings, null, tint = CinemaGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = "Admin", color = Color.White, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        // Profile Navigation Tabs
        item {
            TabRow(
                selectedTabIndex = selectedProfileTab,
                containerColor = CinemaDark,
                contentColor = CinemaRed,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedProfileTab]),
                        color = CinemaRed
                    )
                },
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(10.dp))
            ) {
                Tab(
                    selected = selectedProfileTab == 0,
                    onClick = { selectedProfileTab = 0 },
                    text = {
                        Text(
                            text = "${if (useSwahili) "Kutazama" else "Watchlist"} (${toWatchList.size})",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedProfileTab == 0) CinemaRed else TextSecondary
                        )
                    }
                )
                Tab(
                    selected = selectedProfileTab == 1,
                    onClick = { selectedProfileTab = 1 },
                    text = {
                        Text(
                            text = "${if (useSwahili) "Historia" else "Watched"} (${watchedList.size})",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedProfileTab == 1) CinemaRed else TextSecondary
                        )
                    }
                )
                Tab(
                    selected = selectedProfileTab == 2,
                    onClick = { selectedProfileTab = 2 },
                    text = {
                        Text(
                            text = "${if (useSwahili) "Maoni" else "Reviews"} (${reviewedList.size})",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedProfileTab == 2) CinemaRed else TextSecondary
                        )
                    }
                )
                Tab(
                    selected = selectedProfileTab == 3,
                    onClick = { selectedProfileTab = 3 },
                    text = {
                        Text(
                            text = "${if (useSwahili) "Tiketi" else "Tickets"} (${tickets.size})",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedProfileTab == 3) CinemaRed else TextSecondary
                        )
                    }
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Tab Content
        when (selectedProfileTab) {
            0 -> {
                if (toWatchList.isEmpty()) {
                    item {
                        EmptyProfileNotice(
                            message = if (useSwahili) "Bado hujaongeza filamu kwenye orodha ya kutazama." else "No movies in your watchlist yet.",
                            actionLabel = if (useSwahili) "Gundua Filamu Sasa" else "Discover Movies",
                            onAction = onExploreMovies
                        )
                    }
                } else {
                    items(toWatchList) { item ->
                        val movie = allMovies.find { it.id == item.movieId }
                        WatchlistRowCard(
                            item = item,
                            fullMovie = movie,
                            useSwahili = useSwahili,
                            onMovieClick = { if (movie != null) onMovieClick(movie) },
                            onToggleWatched = { onToggleWatched(item.movieId, item.isWatched) },
                            onRemove = { onRemoveFromWatchlist(item.movieId) }
                        )
                    }
                }
            }

            1 -> {
                if (watchedList.isEmpty()) {
                    item {
                        EmptyProfileNotice(
                            message = if (useSwahili) "Hujaweka alama ya filamu yoyote uliyoangalia bado." else "No watched movies recorded yet.",
                            actionLabel = if (useSwahili) "Angalia Filamu" else "Browse Movies",
                            onAction = onExploreMovies
                        )
                    }
                } else {
                    items(watchedList) { item ->
                        val movie = allMovies.find { it.id == item.movieId }
                        WatchlistRowCard(
                            item = item,
                            fullMovie = movie,
                            useSwahili = useSwahili,
                            onMovieClick = { if (movie != null) onMovieClick(movie) },
                            onToggleWatched = { onToggleWatched(item.movieId, item.isWatched) },
                            onRemove = { onRemoveFromWatchlist(item.movieId) }
                        )
                    }
                }
            }

            2 -> {
                if (reviewedList.isEmpty()) {
                    item {
                        EmptyProfileNotice(
                            message = if (useSwahili) "Bado hujatoa tathmini wala maoni kwa filamu yoyote." else "You haven't written any reviews yet.",
                            actionLabel = if (useSwahili) "Toa Maoni Kwenye Filamu" else "Review a Movie",
                            onAction = onExploreMovies
                        )
                    }
                } else {
                    items(reviewedList) { item ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                                .clip(RoundedCornerShape(10.dp)),
                            colors = CardDefaults.cardColors(containerColor = CinemaCard)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = item.title,
                                    color = TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    for (i in 1..item.userScore) {
                                        Icon(Icons.Default.Star, null, tint = CinemaGold, modifier = Modifier.size(16.dp))
                                    }
                                }
                                if (!item.userReview.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "\"${item.userReview}\"",
                                        color = TextSecondary,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            3 -> {
                if (tickets.isEmpty()) {
                    item {
                        EmptyProfileNotice(
                            message = if (useSwahili) "Huna tiketi za sinema kwa sasa." else "No booked tickets found.",
                            actionLabel = if (useSwahili) "Kata Tiketi Sasa" else "Book Tickets",
                            onAction = onExploreMovies
                        )
                    }
                } else {
                    items(tickets) { t ->
                        TicketPassCard(
                            ticket = t,
                            useSwahili = useSwahili,
                            onCancel = {}
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
fun EmptyProfileNotice(
    message: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.LocalMovies,
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier.size(48.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = message,
            color = TextMuted,
            fontSize = 13.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onAction,
            colors = ButtonDefaults.buttonColors(containerColor = CinemaRed),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(text = actionLabel, fontWeight = FontWeight.Bold)
        }
    }
}
