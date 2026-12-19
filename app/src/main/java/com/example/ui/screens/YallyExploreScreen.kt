package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ApiMediaItem
import com.example.data.model.ApiRankingCategory
import com.example.ui.components.YallyGridPosterCard
import com.example.ui.theme.CinemaBlack
import com.example.ui.theme.CinemaBorder
import com.example.ui.theme.CinemaCard
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.CinemaRed
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.ExploreCategory

private val GENRE_CHIPS = listOf("All", "Action", "Drama", "Comedy", "Horror", "Romance", "Sci-Fi", "Thriller", "Animation")
private val SORT_OPTIONS = listOf("Latest", "Hottest", "Rating")

@Composable
fun YallyExploreScreen(
    selectedCategory: ExploreCategory,
    selectedGenre: String,
    selectedSort: String,
    items: List<ApiMediaItem>,
    rankingCategories: List<ApiRankingCategory>,
    selectedRankingId: String?,
    isLoading: Boolean,
    hasMore: Boolean,
    error: String?,
    useSwahili: Boolean,
    onSelectCategory: (ExploreCategory) -> Unit,
    onSelectGenre: (String) -> Unit,
    onSelectSort: (String) -> Unit,
    onSelectRanking: (String) -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
    onMediaClick: (ApiMediaItem) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("yally_explore_screen")
    ) {
        // Header
        Text(
            text = if (useSwahili) "Gundua Filamu & Tamthilia" else "Explore Movies & Series",
            color = TextPrimary,
            fontWeight = FontWeight.Black,
            fontSize = 20.sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )

        // Category Tabs
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(ExploreCategory.entries) { cat ->
                val isSelected = cat == selectedCategory
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = if (isSelected) CinemaRed else CinemaSurface.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, if (isSelected) CinemaRed else CinemaBorder),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { onSelectCategory(cat) }
                        .testTag("explore_cat_${cat.name.lowercase()}")
                ) {
                    Text(
                        text = if (useSwahili) cat.labelSw else cat.labelEn,
                        color = Color.White,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Context-specific secondary filters
        when (selectedCategory) {
            ExploreCategory.MOVIES, ExploreCategory.TV_SERIES -> {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(GENRE_CHIPS) { genre ->
                        val active = genre == selectedGenre
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (active) CinemaGold else CinemaCard.copy(alpha = 0.85f),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onSelectGenre(genre) }
                        ) {
                            Text(
                                text = genre,
                                color = if (active) CinemaBlack else TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SORT_OPTIONS.forEach { sort ->
                        val active = sort == selectedSort
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) CinemaGold.copy(alpha = 0.22f) else Color.Transparent,
                            border = BorderStroke(1.dp, if (active) CinemaGold else CinemaBorder),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectSort(sort) }
                        ) {
                            Text(
                                text = sort,
                                color = if (active) CinemaGold else TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            ExploreCategory.RANKINGS -> {
                if (rankingCategories.isNotEmpty()) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(rankingCategories, key = { it.id }) { cat ->
                            val active = cat.id == selectedRankingId
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (active) CinemaGold else CinemaCard,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onSelectRanking(cat.id) }
                            ) {
                                Text(
                                    text = cat.name,
                                    color = if (active) CinemaBlack else TextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            ExploreCategory.SHOWBOX -> {
                val quickKeywords = listOf("Avatar", "Batman", "Avengers", "Dune", "Spider", "Matrix", "John Wick")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(quickKeywords) { kw ->
                        val active = kw == selectedGenre || (selectedGenre == "All" && kw == "Avatar")
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (active) CinemaGold else CinemaCard,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onSelectGenre(kw) }
                        ) {
                            Text(
                                text = kw,
                                color = if (active) CinemaBlack else TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            else -> Unit
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Main Content Grid
        if (isLoading && items.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = CinemaRed)
            }
        } else if (error != null && items.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = if (useSwahili) "Imeshindwa kupakia orodha" else "Failed to load catalog",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = error, color = TextSecondary, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onRetry,
                        colors = ButtonDefaults.buttonColors(containerColor = CinemaRed)
                    ) {
                        Text(if (useSwahili) "Jaribu Tena" else "Retry")
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(items, key = { "${selectedCategory.name}_${it.subjectId}" }) { item ->
                    YallyGridPosterCard(item = item, onClick = { onMediaClick(item) })
                }

                if (hasMore) {
                    item(span = { GridItemSpan(3) }) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(color = CinemaGold)
                            } else {
                                OutlinedButton(
                                    onClick = onLoadMore,
                                    border = BorderStroke(1.dp, CinemaGold),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("explore_load_more_button")
                                ) {
                                    Text(
                                        text = if (useSwahili) "Ona Zaidi" else "Load More",
                                        color = CinemaGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
