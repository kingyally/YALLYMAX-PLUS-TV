package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Movie
import com.example.ui.components.MovieCard
import com.example.ui.theme.CinemaBlack
import com.example.ui.theme.CinemaCard
import com.example.ui.theme.CinemaDark
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.CinemaRed
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun DiscoverScreen(
    movies: List<Movie>,
    watchlistIds: Set<String>,
    searchQuery: String,
    selectedGenre: String,
    minRating: Float,
    language: String,
    onSearchChange: (String) -> Unit,
    onGenreSelect: (String) -> Unit,
    onMinRatingChange: (Float) -> Unit,
    onMovieClick: (Movie) -> Unit,
    onWatchlistToggle: (Movie) -> Unit,
    modifier: Modifier = Modifier
) {
    val useSwahili = language == "sw"
    val genres = listOf("Zote", "Bongo Movie", "Action", "Drama", "Sci-Fi", "Comedy", "Animation", "Thriller")

    val filtered = movies.filter { movie ->
        val queryMatches = searchQuery.isBlank() ||
                movie.title.contains(searchQuery, ignoreCase = true) ||
                (movie.swahiliTitle != null && movie.swahiliTitle.contains(searchQuery, ignoreCase = true)) ||
                movie.director.contains(searchQuery, ignoreCase = true) ||
                movie.cast.any { it.name.contains(searchQuery, ignoreCase = true) } ||
                movie.genres.any { it.contains(searchQuery, ignoreCase = true) }

        val genreMatches = selectedGenre == "Zote" || movie.genres.any { it.equals(selectedGenre, ignoreCase = true) }
        val ratingMatches = movie.rating >= minRating

        queryMatches && genreMatches && ratingMatches
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CinemaBlack)
            .testTag("discover_screen_lazy_column")
    ) {
        // Search Header
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = if (useSwahili) "Gundua & Tafuta" else "Discover & Search",
                    color = TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Text(
                    text = if (useSwahili) "Tafuta filamu yoyote, mwongozaji au muigizaji" else "Search movies, directors or stars",
                    color = TextMuted,
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text(
                            text = if (useSwahili) "Mfano: Safari ya Siri, Dune, Gladiator..." else "e.g. Bongo movie, Sci-Fi...",
                            color = TextMuted,
                            fontSize = 13.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Tafuta",
                            tint = CinemaRed
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchChange("") },
                                modifier = Modifier.testTag("clear_search_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Futa",
                                    tint = TextMuted
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_text_field"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CinemaDark,
                        unfocusedContainerColor = CinemaDark,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = CinemaRed,
                        unfocusedBorderColor = Color.Transparent
                    ),
                    singleLine = true
                )
            }
        }

        // Genre Filter Chips
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                items(genres) { g ->
                    val isSelected = g == selectedGenre
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (isSelected) CinemaRed else CinemaDark)
                            .clickable { onGenreSelect(g) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("genre_filter_$g")
                    ) {
                        Text(
                            text = if (g == "Zote" && !useSwahili) "All Genres" else g,
                            color = if (isSelected) Color.White else TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        // Rating Filter Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (useSwahili) "Kiwango cha Nyota:" else "Min Rating:",
                    color = TextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )

                listOf(0f to "Zote", 8.5f to "⭐ 8.5+", 9.0f to "⭐ 9.0+").forEach { (rate, label) ->
                    val isSelected = minRating == rate
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSelected) CinemaGold else CinemaDark)
                            .clickable { onMinRatingChange(rate) }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (label == "Zote" && !useSwahili) "All" else label,
                            color = if (isSelected) Color.Black else TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Results Count Header
        item {
            Text(
                text = "${if (useSwahili) "Zimepatikana filamu" else "Found movies"}: ${filtered.size}",
                color = TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }

        // Movie Grid (chunked into pairs)
        if (filtered.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .background(CinemaDark, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Movie,
                            contentDescription = "Hakuna filamu",
                            tint = TextMuted,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (useSwahili) "Hakuna filamu iliyopatikana" else "No movies match your search",
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (useSwahili) "Jaribu kuondoa vichujio au kubadili neno la utafutaji" else "Try clearing filters or search another title",
                        color = TextMuted,
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            onSearchChange("")
                            onGenreSelect("Zote")
                            onMinRatingChange(0f)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CinemaRed),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(text = if (useSwahili) "Weka Upya Vichujio" else "Reset Filters")
                    }
                }
            }
        } else {
            items(filtered.chunked(2)) { pair ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { movie ->
                        MovieCard(
                            movie = movie,
                            isInWatchlist = watchlistIds.contains(movie.id),
                            onMovieClick = onMovieClick,
                            onWatchlistToggle = onWatchlistToggle,
                            useSwahili = useSwahili,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}
