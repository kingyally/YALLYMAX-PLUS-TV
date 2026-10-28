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
import androidx.compose.material.icons.filled.BookmarkRemove
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalMovies
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.WatchlistEntity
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
fun WatchlistScreen(
    watchlistItems: List<WatchlistEntity>,
    allMovies: List<Movie>,
    language: String,
    onMovieClick: (Movie) -> Unit,
    onToggleWatched: (String, Boolean) -> Unit,
    onRemove: (String) -> Unit,
    onExploreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val useSwahili = language == "sw"
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = To Watch, 1 = Watched

    val toWatchList = watchlistItems.filter { !it.isWatched }
    val watchedList = watchlistItems.filter { it.isWatched }
    val displayedItems = if (selectedTab == 0) toWatchList else watchedList

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CinemaBlack)
            .testTag("watchlist_screen_lazy_column")
    ) {
        // Header
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = if (useSwahili) "Orodha Yangu ya Filamu" else "My Cinema Watchlist",
                    color = TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = if (useSwahili) "Fuatilia filamu unazopenda na zile ulizokwishatazama" else "Track movies to watch and your watch history",
                    color = TextMuted,
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Stats Dashboard Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CinemaDark, RoundedCornerShape(12.dp))
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    StatCard(
                        count = "${watchlistItems.size}",
                        label = if (useSwahili) "Jumla" else "Total"
                    )
                    StatCard(
                        count = "${toWatchList.size}",
                        label = if (useSwahili) "Zinazosubiri" else "To Watch"
                    )
                    StatCard(
                        count = "${watchedList.size}",
                        label = if (useSwahili) "Zilizotazamwa" else "Watched"
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Custom Tab Row
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = CinemaDark,
                    contentColor = CinemaRed,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = CinemaRed
                        )
                    },
                    modifier = Modifier.clip(RoundedCornerShape(10.dp))
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Text(
                                text = "${if (useSwahili) "Kutazama" else "To Watch"} (${toWatchList.size})",
                                fontWeight = FontWeight.Bold,
                                color = if (selectedTab == 0) CinemaRed else TextSecondary
                            )
                        }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Text(
                                text = "${if (useSwahili) "Zilizotazamwa" else "Watched"} (${watchedList.size})",
                                fontWeight = FontWeight.Bold,
                                color = if (selectedTab == 1) CinemaRed else TextSecondary
                            )
                        }
                    )
                }
            }
        }

        if (displayedItems.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 50.dp, start = 24.dp, end = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(CinemaDark, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalMovies,
                            contentDescription = null,
                            tint = CinemaGold,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = if (selectedTab == 0) {
                            if (useSwahili) "Huna filamu kwenye orodha bado" else "Your Watchlist is empty"
                        } else {
                            if (useSwahili) "Bado hujaweka filamu ulizotazama" else "No watched movies yet"
                        },
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (useSwahili) "Tafuta filamu yoyote kwenye Skrini ya Nyumbani na bonyeza alama ya alama (bookmark) ili kuihifadhi hapa."
                        else "Discover movies on Home and tap the bookmark icon to save them here.",
                        color = TextMuted,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = onExploreClick,
                        colors = ButtonDefaults.buttonColors(containerColor = CinemaRed),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (useSwahili) "Gundua Sinema Sasa" else "Explore Movies",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        } else {
            items(displayedItems) { item ->
                val fullMovie = allMovies.find { it.id == item.movieId }
                WatchlistRowCard(
                    item = item,
                    fullMovie = fullMovie,
                    useSwahili = useSwahili,
                    onMovieClick = { if (fullMovie != null) onMovieClick(fullMovie) },
                    onToggleWatched = { onToggleWatched(item.movieId, item.isWatched) },
                    onRemove = { onRemove(item.movieId) }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
fun WatchlistRowCard(
    item: WatchlistEntity,
    fullMovie: Movie?,
    useSwahili: Boolean,
    onMovieClick: () -> Unit,
    onToggleWatched: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onMovieClick() }
            .border(1.dp, CinemaBorder.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = CinemaCard)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Poster thumbnail
            Box(
                modifier = Modifier
                    .width(68.dp)
                    .aspectRatio(0.7f)
                    .clip(RoundedCornerShape(8.dp))
            ) {
                MoviePosterImage(
                    posterUrl = item.posterUrl,
                    localResId = item.localPosterRes,
                    contentDescription = item.title,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Details
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(3.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Rating",
                        tint = CinemaGold,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = String.format("%.1f", item.rating),
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "• ${item.releaseYear} • ${item.duration}",
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                }

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = item.genres,
                    color = CinemaGold,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (item.userScore > 0) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "${if (useSwahili) "Nyota Yako" else "Your Rating"}: ${item.userScore}★",
                        color = CinemaGreen,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Actions
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onToggleWatched,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = if (item.isWatched) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                        contentDescription = "Hali ya kuangalia",
                        tint = if (item.isWatched) CinemaGreen else TextMuted,
                        modifier = Modifier.size(22.dp)
                    )
                }

                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.BookmarkRemove,
                        contentDescription = "Ondoa",
                        tint = CinemaRed.copy(alpha = 0.8f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun StatCard(count: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count,
            color = CinemaGold,
            fontSize = 18.sp,
            fontWeight = FontWeight.Black
        )
        Text(
            text = label,
            color = TextMuted,
            fontSize = 11.sp
        )
    }
}
