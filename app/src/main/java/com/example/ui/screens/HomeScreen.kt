package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.LocalMovies
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.local.UserAccountEntity
import com.example.data.model.Channel
import com.example.data.model.Movie
import com.example.data.model.MovieCategory
import com.example.ui.theme.CinemaBorder
import com.example.ui.theme.CinemaCard
import com.example.ui.theme.CinemaDark
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.CinemaGreen
import com.example.ui.theme.CinemaRed
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

data class PromoBanner(
    val id: String,
    val title: String,
    val subtitle: String,
    val tag: String,
    val imageUrl: String,
    val isLive: Boolean = false,
    val categoryName: String = "Bongo Movies"
)

@Composable
fun HomeScreen(
    movies: List<Movie>,
    watchlistIds: Set<String>,
    selectedCategory: MovieCategory = MovieCategory.ALL,
    categories: List<String> = emptyList(),
    channels: List<Channel> = emptyList(),
    language: String,
    activeUser: UserAccountEntity? = null,
    onCategorySelect: (MovieCategory) -> Unit = {},
    onMovieClick: (Movie) -> Unit = {},
    onPlayTrailer: (Movie) -> Unit = {},
    onWatchlistToggle: (Movie) -> Unit = {},
    onBookTicket: (Movie) -> Unit = {},
    onToggleLanguage: () -> Unit = {},
    onOpenAuth: () -> Unit = {},
    onChannelClick: (Channel) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val useSwahili = language == "sw"
    var searchQuery by remember { mutableStateOf("") }
    var activeCategoryFilter by remember { mutableStateOf("Zote") }

    // High quality promotional banners designed for top banner carousel
    val promoBanners = remember(movies) {
        listOf(
            PromoBanner(
                id = "b1",
                title = "YALLYMAX PLUS TV Mubashara 24/7",
                subtitle = "Burudani ya Chaneli Zote 82 za Ndani na Nje Moja kwa Moja",
                tag = "🔴 LIVE STREAM",
                imageUrl = "https://images.unsplash.com/photo-1594909122845-11baa439b7bf?w=1200&q=80",
                isLive = true,
                categoryName = "Bongo Movies"
            ),
            PromoBanner(
                id = "b2",
                title = "Vuta N'Kuvute (Zanzibar Romance)",
                subtitle = "Filamu ya Kihistoria Iliyoshinda Tuzo Kimataifa",
                tag = "⭐ PREMIERE MAALUM",
                imageUrl = "https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=1200&q=80",
                isLive = false,
                categoryName = "Bongo Movies"
            ),
            PromoBanner(
                id = "b3",
                title = "Azam Sports Extra & Ligi Kuu",
                subtitle = "Tazama Mechi Zote za Moja kwa Moja na Wachambuzi Mashuhuri",
                tag = "⚽ MICHEZO LIVE",
                imageUrl = "https://images.unsplash.com/photo-1508098682722-e99c43a406b2?w=1200&q=80",
                isLive = true,
                categoryName = "Michezo (Sports)"
            ),
            PromoBanner(
                id = "b4",
                title = "Hollywood Action & Blockbusters",
                subtitle = "Gladiator II, John Wick & Sci-Fi katika Ubora wa 4K",
                tag = "🎬 4K CINEMA",
                imageUrl = "https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=1200&q=80",
                isLive = false,
                categoryName = "Hollywood Action"
            )
        )
    }

    // Clean white canvas background ("nyeupe kabisa")
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .testTag("home_screen_lazy_column")
    ) {
        // 1. App Top Header Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CinemaDark.copy(alpha = 0.85f))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left: App Brand & Subtitle
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CinemaRed),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalMovies,
                            contentDescription = "Logo",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "YALLYMAX PLUS",
                                color = Color.White,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(CinemaRed)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "TV LIVE",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                        Text(
                            text = if (useSwahili) "Mubashara & Filamu | Chaneli 82+ Mtandaoni" else "Live TV Channels & Cinema Hub",
                            color = CinemaGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Right: Action buttons (Language & User Profile / Login)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Language Toggle
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = CinemaDark.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, CinemaBorder),
                        modifier = Modifier
                            .clickable { onToggleLanguage() }
                            .testTag("language_toggle_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Translate,
                                contentDescription = "Lugha",
                                tint = CinemaGold,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (useSwahili) "SW" else "EN",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // User Account Avatar / Login
                    if (activeUser != null) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = CinemaDark.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, CinemaBorder),
                            modifier = Modifier.clickable { onOpenAuth() }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                AsyncImage(
                                    model = activeUser.photoUrl,
                                    contentDescription = activeUser.fullName,
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                                Text(
                                    text = activeUser.fullName.split(" ").firstOrNull() ?: activeUser.fullName,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    } else {
                        Button(
                            onClick = onOpenAuth,
                            colors = ButtonDefaults.buttonColors(containerColor = CinemaRed),
                            shape = RoundedCornerShape(20.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("home_auth_btn")
                        ) {
                            Text(
                                text = if (useSwahili) "Ingia" else "Login",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // 1.5 Interactive Search Bar & Quick Shortcuts
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = if (useSwahili) "Tafuta chaneli (Azam Sport, Wasafi, Premier, Cartoon...)" else "Search 82+ channels (Azam, Wasafi, Premier...)",
                            color = Color(0xFF9CA3AF),
                            fontSize = 12.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Tafuta",
                            tint = CinemaRed,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Futa",
                                    tint = Color(0xFF6B7280),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CinemaDark.copy(alpha = 0.85f),
                        unfocusedContainerColor = CinemaDark.copy(alpha = 0.85f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = CinemaGold,
                        unfocusedBorderColor = CinemaBorder
                    ),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_search_bar")
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Quick Search Shortcuts Chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val quickChips = listOf(
                        "Azam Sport",
                        "Premier League",
                        "Wasafi TV",
                        "Sinema Zetu",
                        "Cartoon",
                        "B4U Movies",
                        "Dodoma TV"
                    )
                    items(quickChips) { chipName ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = CinemaDark.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, CinemaBorder),
                            modifier = Modifier.clickable {
                                searchQuery = if (searchQuery == chipName) "" else chipName
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(CinemaRed)
                                )
                                Text(
                                    text = chipName,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Live Broadcast Status Pill Banner
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = CinemaDark.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, CinemaRed.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(CinemaRed)
                            )
                            Text(
                                text = if (useSwahili) "Mubashara: Chaneli 82+ Ziko Mtandaoni" else "Live: 82+ Channels Online",
                                color = CinemaRed,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.Bolt, null, tint = CinemaGold, modifier = Modifier.size(13.dp))
                            Text(
                                text = "Ultra 4K & HD",
                                color = Color(0xFF4B5563),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // Search Results Mode
        if (searchQuery.isNotBlank()) {
            val searchResults = channels.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                        it.id.contains(searchQuery, ignoreCase = true) ||
                        it.category.contains(searchQuery, ignoreCase = true) ||
                        it.description.contains(searchQuery, ignoreCase = true)
            }

            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Text(
                        text = if (useSwahili) "Matokeo ya Utafutaji: '${searchQuery}' (${searchResults.size})" else "Search Results: '${searchQuery}' (${searchResults.size})",
                        color = Color(0xFF111827),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (searchResults.isEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFB)),
                            border = BorderStroke(1.dp, Color(0xFFE5E7EB))
                        ) {
                            Text(
                                text = if (useSwahili) "Hakuna chaneli iliyopatikana yenye jina hilo kati ya chaneli 82." else "No channels found matching this query out of 82 channels.",
                                color = Color(0xFF6B7280),
                                fontSize = 13.sp,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }
            }

            items(searchResults, key = { "search_${it.id}" }) { ch ->
                HomeSearchChannelItem(
                    channel = ch,
                    useSwahili = useSwahili,
                    onClick = { onChannelClick(ch) }
                )
            }
        } else {
            // Normal Home Mode: Banners, Hot Channels, Categories & Shelves

            // 2. Banner Section ONLY at the top ("zibaki banner tuh")
            item {
                HomePromoBannerCarousel(
                    banners = promoBanners,
                    useSwahili = useSwahili,
                    onBannerClick = { banner ->
                        val matchedChannel = channels.find { it.category.contains(banner.categoryName, ignoreCase = true) }
                        if (matchedChannel != null) {
                            onChannelClick(matchedChannel)
                        } else if (movies.isNotEmpty()) {
                            onPlayTrailer(movies.first())
                        }
                    }
                )
            }

            // 2.5 Hot Live Channels Carousel
            item {
                HotLiveChannelsRow(
                    channels = channels,
                    useSwahili = useSwahili,
                    onChannelClick = onChannelClick
                )
            }

            // 3. Category Filter Selector & Header
            item {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (useSwahili) "Vitengo vya Runinga & Chaneli" else "TV Channels by Category",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = if (useSwahili) "Chaneli zote 82 zimegawanywa katika vitengo" else "All 82 channels grouped by category",
                            color = CinemaGold,
                            fontSize = 11.sp
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CinemaDark.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, CinemaBorder)
                    ) {
                        Text(
                            text = "${channels.size} " + if (useSwahili) "Chaneli" else "Channels",
                            color = CinemaGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                // Horizontal Category Filter Pills
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val filterCategories = listOf("Zote") + categories
                    items(filterCategories) { cat ->
                        val isSelected = activeCategoryFilter == cat
                        val count = if (cat == "Zote") channels.size else {
                            channels.count {
                                it.category.equals(cat, ignoreCase = true) ||
                                        it.category.contains(cat, ignoreCase = true) ||
                                        cat.contains(it.category, ignoreCase = true)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isSelected) CinemaRed else CinemaDark.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, if (isSelected) CinemaRed else CinemaBorder),
                            modifier = Modifier.clickable { activeCategoryFilter = cat }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val pillIcon = if (cat == "Zote") Icons.Default.Whatshot else getCategoryIcon(cat)
                                Icon(
                                    imageVector = pillIcon,
                                    contentDescription = null,
                                    tint = if (isSelected) Color.White else CinemaRed,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = cat,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSelected) Color.White.copy(alpha = 0.25f) else CinemaCard)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "$count",
                                        color = if (isSelected) Color.White else CinemaGold,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Render Category Shelves
            val shelvesToDisplay = if (activeCategoryFilter == "Zote") categories else categories.filter {
                it.equals(activeCategoryFilter, ignoreCase = true) ||
                        it.contains(activeCategoryFilter, ignoreCase = true) ||
                        activeCategoryFilter.contains(it, ignoreCase = true)
            }

            if (shelvesToDisplay.isEmpty() && categories.isEmpty()) {
                item {
                    EmptyCategoriesPlaceholder(useSwahili = useSwahili)
                }
            } else {
                shelvesToDisplay.forEach { categoryName ->
                    val categoryChannels = channels.filter { ch ->
                        ch.category.equals(categoryName, ignoreCase = true) ||
                                ch.category.contains(categoryName, ignoreCase = true) ||
                                categoryName.contains(ch.category, ignoreCase = true)
                    }

                    item(key = "cat_$categoryName") {
                        CategoryChannelShelf(
                            categoryName = categoryName,
                            channels = categoryChannels,
                            useSwahili = useSwahili,
                            onChannelClick = onChannelClick
                        )
                    }
                }
            }
        }

        // Bottom space so navigation doesn't overlap
        item {
            Spacer(modifier = Modifier.height(90.dp))
        }
    }
}

/**
 * Top Banner Carousel displaying promotional banners with autoplay, swipe, indicators, and call to action
 */
@Composable
fun HomePromoBannerCarousel(
    banners: List<PromoBanner>,
    useSwahili: Boolean,
    onBannerClick: (PromoBanner) -> Unit,
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(pageCount = { banners.size })

    // Auto-scroll banners smoothly
    LaunchedEffect(pagerState) {
        while (true) {
            delay(5000)
            if (banners.isNotEmpty()) {
                val nextPage = (pagerState.currentPage + 1) % banners.size
                pagerState.animateScrollToPage(nextPage)
            }
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 16.dp),
            pageSpacing = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .testTag("home_banner_pager")
        ) { page ->
            val banner = banners[page]
            Card(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { onBannerClick(banner) },
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Banner Image
                    AsyncImage(
                        model = banner.imageUrl,
                        contentDescription = banner.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Gradient overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.2f),
                                        Color.Black.copy(alpha = 0.5f),
                                        Color.Black.copy(alpha = 0.92f)
                                    )
                                )
                            )
                    )

                    // Banner Content Details
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        // Badge Tag
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (banner.isLive) CinemaRed else CinemaGold
                            ) {
                                Text(
                                    text = banner.tag,
                                    color = if (banner.isLive) Color.White else Color.Black,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }

                            Text(
                                text = banner.categoryName,
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = banner.title,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = banner.subtitle,
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Action Play Button
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(CinemaRed)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Tazama",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (useSwahili) "Tazama Sasa" else "Watch Now",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Pager Dot Indicators
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            banners.indices.forEach { index ->
                val isSelected = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .height(6.dp)
                        .width(if (isSelected) 18.dp else 6.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) CinemaRed else Color(0xFFD1D5DB))
                )
            }
        }
    }
}

/**
 * Hot Live Channels Row: Displays highlighted popular streams with live pulse tags and viewer counts
 */
@Composable
fun HotLiveChannelsRow(
    channels: List<Channel>,
    useSwahili: Boolean,
    onChannelClick: (Channel) -> Unit,
    modifier: Modifier = Modifier
) {
    if (channels.isEmpty()) return

    val hotChannels = remember(channels) {
        val preferred = listOf("azamsport", "azam", "premier", "wasafi", "sinema", "cartoon", "b4u", "dodoma", "sport")
        val featured = channels.filter { ch ->
            val compactId = ch.id.lowercase().replace("-", "").replace("_", "")
            preferred.any { pref -> compactId.contains(pref) || ch.name.contains(pref, ignoreCase = true) }
        }
        if (featured.isNotEmpty()) featured else channels.take(8)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(CinemaRed),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Whatshot,
                        contentDescription = "Hot",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column {
                    Text(
                        text = if (useSwahili) "🔴 Moja kwa Moja Sasa (Hot Live)" else "🔴 Hot Live Channels Now",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = if (useSwahili) "Chaneli zinazotazamwa zaidi sasa hivi" else "Most watched streams right now",
                        color = CinemaGold,
                        fontSize = 11.sp
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = CinemaDark.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, CinemaRed.copy(alpha = 0.5f))
            ) {
                Text(
                    text = "LIVE 24/7",
                    color = CinemaRed,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(hotChannels, key = { "hot_${it.id}" }) { channel ->
                Card(
                    modifier = Modifier
                        .width(185.dp)
                        .clickable { onChannelClick(channel) }
                        .testTag("hot_channel_${channel.id}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = CinemaDark.copy(alpha = 0.85f)),
                    border = BorderStroke(1.dp, CinemaBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(95.dp)
                                .background(CinemaDark)
                        ) {
                            AsyncImage(
                                model = channel.logoUrl,
                                contentDescription = channel.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                                        )
                                    )
                            )
                            // Live badge
                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(6.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(CinemaRed)
                                    .padding(horizontal = 5.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                )
                                Text(
                                    text = "LIVE",
                                    color = Color.White,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }

                            // Viewers count
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = Color.Black.copy(alpha = 0.7f),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(6.dp)
                            ) {
                                Text(
                                    text = "🔥 ${(channel.viewersCount / 1000f * 10).toInt() / 10f}k",
                                    color = CinemaGold,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = channel.name,
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = channel.currentShow,
                                color = TextSecondary,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Single Search Result Row Item for Real-time channel search
 */
@Composable
fun HomeSearchChannelItem(
    channel: Channel,
    useSwahili: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable { onClick() }
            .testTag("search_channel_${channel.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF1F2937))
            ) {
                AsyncImage(
                    model = channel.logoUrl,
                    contentDescription = channel.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(3.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(CinemaRed)
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    Text("LIVE", color = Color.White, fontSize = 7.sp, fontWeight = FontWeight.Black)
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = channel.name,
                    color = Color(0xFF111827),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${channel.category} • ${channel.resolution}",
                    color = CinemaRed,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = channel.currentShow,
                    color = Color(0xFF6B7280),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(containerColor = CinemaRed),
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Icon(Icons.Default.PlayArrow, null, tint = Color.White, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = if (useSwahili) "Cheza" else "Play",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * Category Shelf: Displays Category Name header and a horizontal row of Channels belonging to this category
 */
@Composable
fun CategoryChannelShelf(
    categoryName: String,
    channels: List<Channel>,
    useSwahili: Boolean,
    onChannelClick: (Channel) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        // Shelf Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFF3F4F6)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = getCategoryIcon(categoryName),
                        contentDescription = categoryName,
                        tint = CinemaRed,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column {
                    Text(
                        text = categoryName,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${channels.size} " + if (useSwahili) "Chaneli ndani ya kitengo hiki" else "channels in this category",
                        color = CinemaGold,
                        fontSize = 11.sp
                    )
                }
            }

            if (channels.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CinemaDark.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, CinemaRed.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = if (useSwahili) "Tazama Zote" else "View All",
                            color = CinemaRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = CinemaRed,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Horizontal Row of Channels
        if (channels.isEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFB)),
                border = BorderStroke(1.dp, Color(0xFFE5E7EB))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE5E7EB)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tv,
                            contentDescription = null,
                            tint = Color(0xFF6B7280),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (useSwahili) "Bado Hakuna Chaneli Hapa" else "No Channels in this Category Yet",
                            color = Color(0xFF1F2937),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (useSwahili) "Unaweza kuongeza chaneli chini ya kitengo hiki kwenye Admin Panel."
                            else "Add a channel under this category via the Admin Panel.",
                            color = Color(0xFF6B7280),
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(channels) { channel ->
                    HomeChannelCard(
                        channel = channel,
                        useSwahili = useSwahili,
                        onClick = { onChannelClick(channel) }
                    )
                }
            }
        }
    }
}

/**
 * Modern Channel Card on Clean White theme
 */
@Composable
fun HomeChannelCard(
    channel: Channel,
    useSwahili: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .width(235.dp)
            .clickable { onClick() }
            .testTag("home_channel_card_${channel.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CinemaDark.copy(alpha = 0.85f)),
        border = BorderStroke(1.dp, CinemaBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            // Preview Thumbnail
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(125.dp)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    .background(Color(0xFF111827))
            ) {
                AsyncImage(
                    model = channel.logoUrl,
                    contentDescription = channel.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Gradient
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.35f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.85f)
                                )
                            )
                        )
                )

                // LIVE badge with white dot
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(CinemaRed)
                        .padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                    )
                    Text(
                        text = "LIVE",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                // Resolution badge
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.Black.copy(alpha = 0.75f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Text(
                        text = channel.resolution,
                        color = CinemaGold,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                // Center Play Button Overlay
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.55f))
                        .align(Alignment.Center),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Cheza",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }

                // Quick Play Action Overlay on bottom
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (useSwahili) "Tazama Mubashara" else "Watch Live",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Card Body Content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Text(
                    text = channel.name,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LiveTv,
                        contentDescription = null,
                        tint = CinemaRed,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "${if (useSwahili) "Sasa" else "Now"}: ${channel.currentShow}",
                        color = Color(0xFFDC2626),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "${if (useSwahili) "Baadaye" else "Next"}: ${channel.nextShow}",
                    color = Color(0xFF6B7280),
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "👥 ${formatViewers(channel.viewersCount)}",
                        color = Color(0xFF4B5563),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFFF3F4F6)
                    ) {
                        Text(
                            text = channel.category,
                            color = Color(0xFF374151),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyCategoriesPlaceholder(useSwahili: Boolean) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFB)),
        border = BorderStroke(1.dp, Color(0xFFE5E7EB))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE5E7EB)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Folder,
                    contentDescription = null,
                    tint = Color(0xFF6B7280),
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = if (useSwahili) "Hakuna Vitengo Bado" else "No Categories Available",
                color = Color(0xFF111827),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = if (useSwahili) "Fungua Jopo la Msimamizi (Admin Panel) ili kuongeza vitengo na chaneli zitakazoonekana hapa."
                else "Open the Admin Panel to add categories and channels to display here.",
                color = Color(0xFF6B7280),
                fontSize = 12.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                lineHeight = 18.sp
            )
        }
    }
}

private fun getCategoryIcon(name: String): ImageVector {
    val lower = name.lowercase()
    return when {
        lower.contains("sport") || lower.contains("michezo") -> Icons.Default.SportsSoccer
        lower.contains("music") || lower.contains("muziki") -> Icons.Default.MusicNote
        lower.contains("movie") || lower.contains("filamu") || lower.contains("sinema") || lower.contains("bongo") -> Icons.Default.LocalMovies
        else -> Icons.Default.Tv
    }
}

private fun formatViewers(count: Int): String {
    return if (count >= 1000) {
        String.format("%.1fk", count / 1000f)
    } else {
        count.toString()
    }
}
