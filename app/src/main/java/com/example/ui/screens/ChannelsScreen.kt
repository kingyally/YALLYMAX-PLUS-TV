package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import coil.compose.AsyncImage
import com.example.data.model.Channel
import com.example.ui.components.LiveStreamVideoPlayer
import com.example.ui.components.LiveVideoQuality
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
import kotlinx.coroutines.delay

@Composable
fun ChannelsScreen(
    channels: List<Channel>,
    activeChannel: Channel?,
    language: String,
    onChannelClick: (Channel) -> Unit,
    onCloseChannel: () -> Unit,
    onRefreshChannels: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val useSwahili = language == "sw"

    // Navigation state between the Live Catalog home page and an individual Category page
    var selectedCategoryKey by remember { mutableStateOf<String?>(null) }
    var catalogSearchQuery by remember { mutableStateOf("") }
    var categorySearchQuery by remember { mutableStateOf("") }
    var isCategoryGridView by remember { mutableStateOf(true) }
    var heroSelectedIndex by remember { mutableIntStateOf(0) }

    val catalogCategories = remember(channels, useSwahili) {
        buildLiveCategoryCatalog(channels, useSwahili)
    }

    val trendingChannels = remember(channels) {
        channels.sortedByDescending { it.viewersCount }.take(10)
    }

    val selectedCategory = remember(catalogCategories, selectedCategoryKey) {
        selectedCategoryKey?.let { key -> catalogCategories.find { it.key == key } }
    }

    // Return to Live Catalog on system back when inside a category page
    BackHandler(enabled = selectedCategory != null) {
        selectedCategoryKey = null
        categorySearchQuery = ""
    }

    AnimatedContent(
        targetState = selectedCategory,
        transitionSpec = {
            if (targetState != null) {
                (slideInHorizontally { it / 3 } + fadeIn()) togetherWith
                    (slideOutHorizontally { -it / 4 } + fadeOut())
            } else {
                (slideInHorizontally { -it / 4 } + fadeIn()) togetherWith
                    (slideOutHorizontally { it / 3 } + fadeOut())
            }
        },
        label = "live_catalog_navigation",
        modifier = modifier
            .fillMaxSize()
            .background(CinemaBlack)
    ) { categoryPage ->
        if (categoryPage == null) {
            LiveCatalogHomePage(
                channels = channels,
                catalogCategories = catalogCategories,
                trendingChannels = trendingChannels,
                searchQuery = catalogSearchQuery,
                heroSelectedIndex = heroSelectedIndex,
                useSwahili = useSwahili,
                onSearchChange = { catalogSearchQuery = it },
                onHeroIndexChange = { heroSelectedIndex = it },
                onCategoryOpen = { cat ->
                    categorySearchQuery = ""
                    selectedCategoryKey = cat.key
                },
                onChannelClick = onChannelClick,
                onRefreshChannels = onRefreshChannels
            )
        } else {
            LiveCategoryDetailPage(
                category = categoryPage,
                allCategories = catalogCategories,
                searchQuery = categorySearchQuery,
                isGridView = isCategoryGridView,
                useSwahili = useSwahili,
                onBack = {
                    selectedCategoryKey = null
                    categorySearchQuery = ""
                },
                onSwitchCategory = { cat ->
                    categorySearchQuery = ""
                    selectedCategoryKey = cat.key
                },
                onSearchChange = { categorySearchQuery = it },
                onToggleViewMode = { isCategoryGridView = !isCategoryGridView },
                onChannelClick = onChannelClick
            )
        }
    }
}

@Composable
private fun LiveCatalogHomePage(
    channels: List<Channel>,
    catalogCategories: List<LiveCategoryCatalogItem>,
    trendingChannels: List<Channel>,
    searchQuery: String,
    heroSelectedIndex: Int,
    useSwahili: Boolean,
    onSearchChange: (String) -> Unit,
    onHeroIndexChange: (Int) -> Unit,
    onCategoryOpen: (LiveCategoryCatalogItem) -> Unit,
    onChannelClick: (Channel) -> Unit,
    onRefreshChannels: () -> Unit
) {
    val searchResults = remember(channels, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) emptyList()
        else channels.filter {
            it.name.contains(q, ignoreCase = true) ||
                it.category.contains(q, ignoreCase = true) ||
                it.currentShow.contains(q, ignoreCase = true)
        }
    }

    val categoryRows = remember(catalogCategories) { catalogCategories.chunked(2) }
    val realCategoryCount = (catalogCategories.size - 1).coerceAtLeast(0)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CinemaBlack)
            .testTag("channels_screen_lazy_column")
    ) {
        // Premium Atmospheric Header
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(CinemaRed.copy(alpha = 0.22f), CinemaBlack)
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(
                                    Brush.linearGradient(listOf(CinemaRed, CinemaRed.copy(alpha = 0.65f)))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.LiveTv,
                                contentDescription = "Live TV",
                                tint = Color.White,
                                modifier = Modifier.size(23.dp)
                            )
                        }

                        Column {
                            Text(
                                text = if (useSwahili) "TV Live & Katalogi" else "Live TV & Catalog",
                                color = TextPrimary,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = if (useSwahili) "Chagua kitengo kutazama chaneli mubashara"
                                else "Pick a category to browse live channels",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(CinemaCard)
                                .border(1.dp, CinemaGreen.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .background(CinemaGreen, CircleShape)
                            )
                            Text(
                                text = "${channels.size} LIVE",
                                color = CinemaGreen,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        IconButton(
                            onClick = onRefreshChannels,
                            modifier = Modifier.testTag("live_refresh_channels_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = if (useSwahili) "Sasisha chaneli" else "Refresh channels",
                                tint = CinemaGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = if (useSwahili) "Tafuta chaneli (mf. Azam Sport, Wasafi, CNN)..." else "Search live channels...",
                            color = TextMuted,
                            fontSize = 13.sp
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Search, null, tint = CinemaGold, modifier = Modifier.size(20.dp))
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextMuted, modifier = Modifier.size(18.dp))
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("live_catalog_search_input"),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CinemaCard,
                        unfocusedContainerColor = CinemaDark,
                        focusedBorderColor = CinemaRed,
                        unfocusedBorderColor = CinemaBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
            }
        }

        if (searchQuery.trim().isNotEmpty()) {
            item {
                Text(
                    text = if (useSwahili) "Matokeo ya Utafutaji (${searchResults.size})"
                    else "Search Results (${searchResults.size})",
                    color = CinemaGold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            if (searchResults.isEmpty()) {
                item {
                    LiveEmptyStateCard(
                        title = if (useSwahili) "Hakuna chaneli iliyopatikana" else "No matching channels",
                        subtitle = if (useSwahili) "Jaribu jina lingine au chagua kitengo kwenye katalogi."
                        else "Try another search term or browse the category catalog."
                    )
                }
            } else {
                items(searchResults, key = { "search_${it.id}" }) { ch ->
                    ChannelCard(
                        channel = ch,
                        useSwahili = useSwahili,
                        onClick = { onChannelClick(ch) }
                    )
                }
            }
        } else {
            // Featured Live Hero Spotlight
            if (trendingChannels.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    LiveHeroSpotlightCard(
                        featuredChannels = trendingChannels,
                        selectedIndex = heroSelectedIndex.coerceIn(0, (trendingChannels.size - 1).coerceAtLeast(0)),
                        useSwahili = useSwahili,
                        onSelectIndex = onHeroIndexChange,
                        onWatchNow = onChannelClick
                    )
                }
            }

            // Category Catalog Section Title
            item {
                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (useSwahili) "Katalogi ya Vitengo" else "Category Catalog",
                            color = TextPrimary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = if (useSwahili) "Gusa kitengo kufungua ukurasa wake na kuchagua chaneli"
                            else "Tap any category to open its channel page",
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }
                    if (realCategoryCount > 0) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(CinemaGold.copy(alpha = 0.16f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "$realCategoryCount ${if (useSwahili) "Vitengo" else "Categories"}",
                                color = CinemaGold,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            if (catalogCategories.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        LiveEmptyStateCard(
                            title = if (useSwahili) "Inavuta chaneli za Live..." else "Syncing live channels...",
                            subtitle = if (useSwahili) "Chaneli zote zinatoka moja kwa moja kwenye unlimitedtv.online. Bonyeza Pakia Tena kama zimechelewa."
                            else "All channels load live from unlimitedtv.online. Tap Refresh if it takes a moment."
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onRefreshChannels,
                            colors = ButtonDefaults.buttonColors(containerColor = CinemaRed),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("live_empty_refresh_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (useSwahili) "Pakia Tena Chaneli" else "Refresh Channels",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            } else {
                // 2-column Category Catalog Grid
                items(categoryRows.size) { rowIndex ->
                    val pair = categoryRows[rowIndex]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LiveCategoryCatalogCard(
                            item = pair[0],
                            useSwahili = useSwahili,
                            onClick = { onCategoryOpen(pair[0]) },
                            modifier = Modifier.weight(1f)
                        )
                        if (pair.size > 1) {
                            LiveCategoryCatalogCard(
                                item = pair[1],
                                useSwahili = useSwahili,
                                onClick = { onCategoryOpen(pair[1]) },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Trending Live Channels Strip
            if (trendingChannels.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(22.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (useSwahili) "Inatazamwa Zaidi Sasa" else "Trending Live Now",
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        catalogCategories.firstOrNull()?.let { allCat ->
                            Text(
                                text = if (useSwahili) "Ona Zote →" else "See All →",
                                color = CinemaGold,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onCategoryOpen(allCat) }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LiveTrendingHorizontalRow(
                        channels = trendingChannels,
                        useSwahili = useSwahili,
                        onChannelClick = onChannelClick
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(92.dp))
        }
    }
}

@Composable
private fun LiveCategoryDetailPage(
    category: LiveCategoryCatalogItem,
    allCategories: List<LiveCategoryCatalogItem>,
    searchQuery: String,
    isGridView: Boolean,
    useSwahili: Boolean,
    onBack: () -> Unit,
    onSwitchCategory: (LiveCategoryCatalogItem) -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleViewMode: () -> Unit,
    onChannelClick: (Channel) -> Unit
) {
    val filteredChannels = remember(category.channels, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) category.channels
        else category.channels.filter {
            it.name.contains(q, ignoreCase = true) ||
                it.currentShow.contains(q, ignoreCase = true) ||
                it.nextShow.contains(q, ignoreCase = true)
        }
    }

    val channelRows = remember(filteredChannels) { filteredChannels.chunked(2) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CinemaBlack)
            .testTag("live_category_detail_page")
    ) {
        item {
            LiveCategoryDetailHeader(
                category = category,
                searchQuery = searchQuery,
                isGridView = isGridView,
                useSwahili = useSwahili,
                onBack = onBack,
                onSearchChange = onSearchChange,
                onToggleViewMode = onToggleViewMode
            )
        }

        // Quick Category Switcher Chips
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(allCategories, key = { "switch_${it.key}" }) { cat ->
                    val isSelected = cat.key == category.key
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (isSelected) cat.accent else CinemaDark)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) cat.accent else CinemaBorder,
                                shape = RoundedCornerShape(18.dp)
                            )
                            .clickable { onSwitchCategory(cat) }
                            .padding(horizontal = 13.dp, vertical = 8.dp)
                            .testTag("channel_cat_${cat.key}")
                    ) {
                        val onAccent = if (isSelected && (cat.accent == CinemaGreen || cat.accent == CinemaGold)) {
                            Color.Black
                        } else if (isSelected) {
                            Color.White
                        } else {
                            TextSecondary
                        }
                        Text(
                            text = "${cat.title} (${cat.channels.size})",
                            color = onAccent,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }

        if (filteredChannels.isEmpty()) {
            item {
                LiveEmptyStateCard(
                    title = if (useSwahili) "Hakuna chaneli kwenye utafutaji huu" else "No channels match your search",
                    subtitle = if (useSwahili) "Futa utafutaji kuona chaneli zote za ${category.title}."
                    else "Clear the search bar to view all channels in ${category.title}."
                )
            }
        } else if (isGridView) {
            items(channelRows.size) { rowIndex ->
                val pair = channelRows[rowIndex]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LiveChannelGridCard(
                        channel = pair[0],
                        accent = category.accent,
                        useSwahili = useSwahili,
                        onClick = { onChannelClick(pair[0]) },
                        modifier = Modifier.weight(1f)
                    )
                    if (pair.size > 1) {
                        LiveChannelGridCard(
                            channel = pair[1],
                            accent = category.accent,
                            useSwahili = useSwahili,
                            onClick = { onChannelClick(pair[1]) },
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        } else {
            items(filteredChannels, key = { "list_${it.id}" }) { channel ->
                ChannelCard(
                    channel = channel,
                    useSwahili = useSwahili,
                    onClick = { onChannelClick(channel) }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(92.dp))
        }
    }
}

@Composable
private fun LiveEmptyStateCard(
    title: String,
    subtitle: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, CinemaBorder, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = CinemaCard)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(CinemaDark, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.LiveTv, contentDescription = null, tint = CinemaGold, modifier = Modifier.size(26.dp))
            }
            Text(text = title, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(text = subtitle, color = TextMuted, fontSize = 12.sp)
        }
    }
}

@Composable
fun ChannelCard(
    channel: Channel,
    useSwahili: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .border(1.dp, CinemaBorder.copy(alpha = 0.6f), RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = CinemaCard)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Channel Logo / Thumbnail
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(CinemaDark)
            ) {
                AsyncImage(
                    model = channel.logoUrl,
                    contentDescription = channel.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp)
                        .background(CinemaRed, RoundedCornerShape(4.dp))
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = "LIVE",
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Info
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = channel.name,
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    Box(
                        modifier = Modifier
                            .background(CinemaDark, RoundedCornerShape(5.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = channel.resolution,
                            color = CinemaGold,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "${if (useSwahili) "Inaonyesha" else "Now"}: ${channel.currentShow}",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "${if (useSwahili) "Inayofuata" else "Next"}: ${channel.nextShow}",
                    color = TextMuted,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(CinemaGreen, CircleShape)
                    )
                    Text(
                        text = "${formatViewerCount(channel.viewersCount)} ${if (useSwahili) "watazamaji" else "viewers"}",
                        color = TextSecondary,
                        fontSize = 10.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Play Icon Badge
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(CinemaRed, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = if (useSwahili) "Tazama" else "Play",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
fun ChannelLivePlayerDialog(
    channel: Channel,
    useSwahili: Boolean,
    isCountdownEnabled: Boolean = true,
    isSubscribed: Boolean = false,
    isAdmin: Boolean = false,
    onTrialExpired: () -> Unit = {},
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val isTrialRestricted = isCountdownEnabled && !isSubscribed && !isAdmin
    var secondsRemaining by remember(channel.id) { mutableIntStateOf(90) }
    var availableQualities by remember(channel.id) { mutableStateOf<List<LiveVideoQuality>>(listOf(LiveVideoQuality("Auto", 0))) }
    var selectedQualityHeight by remember(channel.id) { mutableIntStateOf(0) }
    var activeVideoHeight by remember(channel.id) { mutableIntStateOf(0) }
    var isFullscreen by remember(channel.id) { mutableStateOf(false) }
    var showFullscreenQualityMenu by remember(channel.id) { mutableStateOf(false) }

    val qualityChips = remember(availableQualities, activeVideoHeight) {
        if (availableQualities.size > 1) {
            availableQualities
        } else if (activeVideoHeight > 0) {
            listOf(
                LiveVideoQuality("Auto", 0),
                LiveVideoQuality("${activeVideoHeight}p", activeVideoHeight)
            )
        } else {
            listOf(LiveVideoQuality("Auto", 0))
        }
    }

    LaunchedEffect(isTrialRestricted, channel.id) {
        if (isTrialRestricted) {
            while (secondsRemaining > 0) {
                delay(1000L)
                secondsRemaining--
            }
            onClose()
            onTrialExpired()
        }
    }

    // Restore portrait/unspecified orientation and system bars if dialog closes while in fullscreen
    DisposableEffect(activity) {
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            activity?.window?.let { win ->
                WindowCompat.getInsetsController(win, win.decorView).show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    Dialog(
        onDismissRequest = {
            if (isFullscreen) {
                isFullscreen = false
                showFullscreenQualityMenu = false
            } else {
                onClose()
            }
        },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        val dialogWindow = (LocalView.current.parent as? DialogWindowProvider)?.window
        val dialogView = LocalView.current

        BackHandler(enabled = isFullscreen) {
            isFullscreen = false
            showFullscreenQualityMenu = false
        }

        LaunchedEffect(isFullscreen, activity, dialogWindow) {
            val targetOrientation = if (isFullscreen) {
                ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            } else {
                ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
            activity?.requestedOrientation = targetOrientation

            listOfNotNull(activity?.window, dialogWindow).forEach { win ->
                runCatching {
                    val decor = if (win == dialogWindow) dialogView else win.decorView
                    val controller = WindowCompat.getInsetsController(win, decor)
                    controller.systemBarsBehavior =
                        WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                    if (isFullscreen) {
                        controller.hide(WindowInsetsCompat.Type.systemBars())
                    } else {
                        controller.show(WindowInsetsCompat.Type.systemBars())
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(if (isFullscreen) Color.Black else CinemaBlack.copy(alpha = 0.95f))
                .then(if (isFullscreen) Modifier else Modifier.padding(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .then(if (isFullscreen) Modifier.fillMaxSize() else Modifier.fillMaxWidth())
                    .clip(RoundedCornerShape(if (isFullscreen) 0.dp else 16.dp))
                    .testTag("channel_live_dialog"),
                colors = CardDefaults.cardColors(containerColor = if (isFullscreen) Color.Black else CinemaCard),
                shape = RoundedCornerShape(if (isFullscreen) 0.dp else 16.dp)
            ) {
                Column(modifier = if (isFullscreen) Modifier.fillMaxSize() else Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .then(
                                if (isFullscreen) Modifier.fillMaxSize()
                                else Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                            )
                            .background(Color.Black)
                    ) {
                        LiveStreamVideoPlayer(
                            channelId = channel.serverId ?: channel.id,
                            channelName = channel.name,
                            selectedQualityHeight = selectedQualityHeight,
                            isFullscreen = isFullscreen,
                            onToggleFullscreen = {
                                isFullscreen = !isFullscreen
                                showFullscreenQualityMenu = false
                            },
                            onAvailableQualitiesChanged = { availableQualities = it },
                            onActiveVideoHeightChanged = { activeVideoHeight = it },
                            modifier = Modifier.fillMaxSize(),
                            onClose = {
                                if (isFullscreen) {
                                    isFullscreen = false
                                    showFullscreenQualityMenu = false
                                } else {
                                    onClose()
                                }
                            }
                        )

                        if (isTrialRestricted) {
                            val mins = secondsRemaining / 60
                            val secs = secondsRemaining % 60
                            val isUrgent = secondsRemaining <= 20

                            Row(
                                modifier = Modifier
                                    .padding(top = 12.dp, end = 112.dp)
                                    .align(Alignment.TopEnd)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(if (isUrgent) CinemaRed else CinemaDark.copy(alpha = 0.9f))
                                    .border(1.dp, if (isUrgent) Color.White else CinemaGold, RoundedCornerShape(20.dp))
                                    .clickable { onTrialExpired() }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                                    .testTag("countdown_hud_pill"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Timer,
                                    contentDescription = "Muda wa Bure",
                                    tint = if (isUrgent) Color.White else CinemaGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "BURE: ${String.format("%02d:%02d", mins, secs)}",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .padding(top = 12.dp, end = 112.dp)
                                    .align(Alignment.TopEnd)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(CinemaDark.copy(alpha = 0.85f))
                                    .border(1.dp, CinemaGreen, RoundedCornerShape(20.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .background(CinemaGreen, CircleShape)
                                )
                                Text(
                                    text = if (isAdmin) "ADMIN VIP" else if (isSubscribed) "VIP UNLIMITED" else "LIVE",
                                    color = CinemaGreen,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Compact floating Quality selector button & bar in Fullscreen mode
                        if (isFullscreen) {
                            Column(
                                horizontalAlignment = Alignment.End,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 60.dp, end = 14.dp)
                            ) {
                                val currentLabel = if (selectedQualityHeight == 0) {
                                    if (activeVideoHeight > 0) "Auto (${activeVideoHeight}p)" else "Auto"
                                } else {
                                    "${selectedQualityHeight}p"
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(CinemaDark.copy(alpha = 0.82f))
                                        .border(1.dp, CinemaGold.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                                        .clickable { showFullscreenQualityMenu = !showFullscreenQualityMenu }
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                        .testTag("live_fullscreen_quality_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.HighQuality,
                                        contentDescription = "Quality",
                                        tint = CinemaGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = currentLabel,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                if (showFullscreenQualityMenu) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(CinemaDark.copy(alpha = 0.92f))
                                            .padding(6.dp)
                                    ) {
                                        items(qualityChips, key = { "fs_q_${it.height}" }) { q ->
                                            val isSelected = selectedQualityHeight == q.height
                                            Box(
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(if (isSelected) CinemaRed else CinemaCard)
                                                    .border(
                                                        1.dp,
                                                        if (isSelected) CinemaGold else CinemaBorder,
                                                        RoundedCornerShape(10.dp)
                                                    )
                                                    .clickable {
                                                        selectedQualityHeight = q.height
                                                        showFullscreenQualityMenu = false
                                                    }
                                                    .padding(horizontal = 12.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = q.label,
                                                    color = if (isSelected) Color.White else TextSecondary,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (!isFullscreen) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = channel.name,
                                color = TextPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.weight(1f)
                            )

                            if (isTrialRestricted) {
                                Button(
                                    onClick = onTrialExpired,
                                    colors = ButtonDefaults.buttonColors(containerColor = CinemaRed),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("upgrade_pass_btn")
                                ) {
                                    Icon(Icons.Default.Star, null, tint = CinemaGold, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (useSwahili) "Vifurushi" else "Passes",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Live Stream Adaptive Quality Selector
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.HighQuality,
                                contentDescription = null,
                                tint = CinemaGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (useSwahili) "Ubora wa Picha (Quality)" else "Stream Quality",
                                color = TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (activeVideoHeight > 0) {
                                Text(
                                    text = "• ${activeVideoHeight}p",
                                    color = CinemaGreen,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("live_quality_selector_row")
                        ) {
                            items(qualityChips, key = { "q_${it.height}" }) { q ->
                                val isSelected = selectedQualityHeight == q.height
                                Box(
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSelected) CinemaRed else CinemaDark)
                                        .border(
                                            1.dp,
                                            if (isSelected) CinemaGold else CinemaBorder,
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable { selectedQualityHeight = q.height }
                                        .padding(horizontal = 14.dp)
                                        .testTag("live_quality_chip_${q.height}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = q.label,
                                        color = if (isSelected) Color.White else TextSecondary,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "${if (useSwahili) "Kinachochezwa Sasa" else "Now Airing"}: ${channel.currentShow}",
                            color = CinemaGold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "${if (useSwahili) "Kipindi Kinachofuata" else "Coming Up"}: ${channel.nextShow}",
                            color = TextMuted,
                            fontSize = 12.sp
                        )

                        if (isTrialRestricted) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (useSwahili)
                                    "Unatazama jaribio la bure la dakika 1:30. Baada ya hapo, utahitaji kuwezesha kifurushi cha kuanzia TZS 1,000 tu."
                                else
                                    "You are watching a 1:30 free preview. Activate a daily pass for only TZS 1,000 for unlimited streams.",
                                color = TextMuted,
                                fontSize = 11.sp,
                                lineHeight = 15.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = channel.description,
                            color = TextSecondary,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }
                    }
                }
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
