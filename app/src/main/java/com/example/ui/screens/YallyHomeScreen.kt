package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.ApiHomeBanner
import com.example.data.model.ApiHomeShelf
import com.example.data.model.ApiMediaItem
import com.example.ui.components.YallyPosterCard
import com.example.ui.components.YallySectionHeader
import com.example.ui.theme.CinemaBlack
import com.example.ui.theme.CinemaBorder
import com.example.ui.theme.CinemaCard
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.CinemaRed
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.ExploreCategory
import kotlinx.coroutines.delay

@Composable
fun YallyHomeScreen(
    banners: List<ApiHomeBanner>,
    trendingItems: List<ApiMediaItem>,
    hotMovies: List<ApiMediaItem>,
    hotTv: List<ApiMediaItem>,
    shelves: List<ApiHomeShelf>,
    isLoading: Boolean,
    error: String?,
    useSwahili: Boolean,
    hasAdminAccess: Boolean,
    onMediaClick: (ApiMediaItem) -> Unit,
    onQuickCategory: (ExploreCategory) -> Unit,
    onSearchClick: () -> Unit,
    onToggleLanguage: () -> Unit,
    onAdminClick: () -> Unit,
    onRetry: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("yally_home_screen"),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Branded Top Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(CinemaBlack.copy(alpha = 0.9f), Color.Transparent)
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_yally_tv_icon),
                    contentDescription = "YALLYMOVIES PLUS",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "YALLYMOVIES",
                        color = TextPrimary,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = "PLUS CINEMA",
                        color = CinemaGold,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp,
                        letterSpacing = 2.sp
                    )
                }
                if (hasAdminAccess) {
                    IconButton(
                        onClick = onAdminClick,
                        modifier = Modifier.testTag("home_admin_button")
                    ) {
                        Icon(
                            Icons.Rounded.AdminPanelSettings,
                            contentDescription = "Admin Panel",
                            tint = CinemaGold
                        )
                    }
                }
                IconButton(
                    onClick = onToggleLanguage,
                    modifier = Modifier.testTag("home_language_button")
                ) {
                    Icon(
                        Icons.Rounded.Translate,
                        contentDescription = if (useSwahili) "Switch to English" else "Badili kwenda Kiswahili",
                        tint = TextPrimary
                    )
                }
                IconButton(
                    onClick = onSearchClick,
                    modifier = Modifier.testTag("home_search_button")
                ) {
                    Icon(
                        Icons.Rounded.Search,
                        contentDescription = if (useSwahili) "Tafuta" else "Search",
                        tint = TextPrimary
                    )
                }
            }
        }

        // Loading / Error States
        if (isLoading && banners.isEmpty() && shelves.isEmpty() && trendingItems.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = CinemaRed)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (useSwahili) "Inapakia filamu mpya..." else "Loading movies...",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        } else if (error != null && banners.isEmpty() && shelves.isEmpty() && trendingItems.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CinemaSurface.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, CinemaBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (useSwahili) "Imeshindwa kuunganisha server" else "Could not connect to server",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = error, color = TextSecondary, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = onRetry,
                            colors = ButtonDefaults.buttonColors(containerColor = CinemaRed),
                            modifier = Modifier.testTag("home_retry_button")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (useSwahili) "Jaribu Tena" else "Retry")
                        }
                    }
                }
            }
        }

        // Hero Banner Carousel
        if (banners.isNotEmpty()) {
            item {
                val pagerState = rememberPagerState(pageCount = { banners.size.coerceAtMost(8) })
                LaunchedEffect(banners.size) {
                    while (true) {
                        delay(5000)
                        if (pagerState.pageCount > 1) {
                            val next = (pagerState.currentPage + 1) % pagerState.pageCount
                            pagerState.animateScrollToPage(next)
                        }
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    HorizontalPager(
                        state = pagerState,
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        pageSpacing = 12.dp
                    ) { page ->
                        val banner = banners[page]
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .clip(RoundedCornerShape(18.dp))
                                .background(CinemaCard)
                                .clickable {
                                    val target = banner.subject ?: ApiMediaItem(
                                        subjectId = banner.subjectId,
                                        subjectType = banner.subjectType,
                                        title = banner.title,
                                        coverUrl = banner.imageUrl
                                    )
                                    onMediaClick(target)
                                }
                                .testTag("hero_banner_$page")
                        ) {
                            AsyncImage(
                                model = banner.imageUrl,
                                contentDescription = banner.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                CinemaBlack.copy(alpha = 0.25f),
                                                CinemaBlack.copy(alpha = 0.92f)
                                            )
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(14.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = CinemaGold
                                ) {
                                    Text(
                                        text = if (banner.subjectType == 2) "TOP SERIES" else "FEATURED",
                                        color = CinemaBlack,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Black,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(5.dp))
                                Text(
                                    text = banner.title,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = CinemaRed
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.PlayArrow,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (useSwahili) "Tazama" else "Watch",
                                                color = Color.White,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        repeat(pagerState.pageCount) { idx ->
                            val active = idx == pagerState.currentPage
                            Box(
                                modifier = Modifier
                                    .height(5.dp)
                                    .width(if (active) 18.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(if (active) CinemaGold else Color.White.copy(alpha = 0.35f))
                            )
                        }
                    }
                }
            }
        }

        // Quick Category Pills
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ExploreCategory.entries) { cat ->
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = CinemaSurface.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, CinemaGold.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { onQuickCategory(cat) }
                            .testTag("home_quick_${cat.name.lowercase()}")
                    ) {
                        Text(
                            text = if (useSwahili) cat.labelSw else cat.labelEn,
                            color = TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        // Trending Now
        if (trendingItems.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    YallySectionHeader(
                        title = if (useSwahili) "Zinazovuma Sasa" else "Trending Now",
                        actionLabel = if (useSwahili) "Zote" else "See All",
                        onActionClick = { onQuickCategory(ExploreCategory.RANKINGS) }
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(trendingItems, key = { "tr_${it.subjectId}" }) { item ->
                            YallyPosterCard(item = item, onClick = { onMediaClick(item) })
                        }
                    }
                }
            }
        }

        // Hot Movies
        if (hotMovies.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    YallySectionHeader(
                        title = if (useSwahili) "Filamu Kali Zaidi" else "Hot Movies",
                        actionLabel = if (useSwahili) "Zaidi" else "More",
                        onActionClick = { onQuickCategory(ExploreCategory.MOVIES) }
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(hotMovies, key = { "hm_${it.subjectId}" }) { item ->
                            YallyPosterCard(item = item, onClick = { onMediaClick(item) })
                        }
                    }
                }
            }
        }

        // Hot TV Series
        if (hotTv.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    YallySectionHeader(
                        title = if (useSwahili) "Tamthilia Maarufu" else "Hot TV Series",
                        actionLabel = if (useSwahili) "Zaidi" else "More",
                        onActionClick = { onQuickCategory(ExploreCategory.TV_SERIES) }
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(hotTv, key = { "htv_${it.subjectId}" }) { item ->
                            YallyPosterCard(item = item, onClick = { onMediaClick(item) })
                        }
                    }
                }
            }
        }

        // Dynamic Homepage Shelves (Popular Series, Nollywood, K-Drama, Anime, Action, Coming Soon, etc.)
        items(shelves.take(18), key = { "shelf_${it.title}_${it.subjects.size}" }) { shelf ->
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                YallySectionHeader(title = shelf.title)
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(shelf.subjects, key = { "${shelf.title}_${it.subjectId}" }) { item ->
                        YallyPosterCard(item = item, onClick = { onMediaClick(item) })
                    }
                }
            }
        }
    }
}
