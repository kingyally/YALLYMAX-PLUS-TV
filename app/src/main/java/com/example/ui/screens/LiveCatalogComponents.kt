package com.example.ui.screens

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Theaters
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.data.model.Channel
import com.example.ui.theme.CinemaBlack
import com.example.ui.theme.CinemaBorder
import com.example.ui.theme.CinemaCard
import com.example.ui.theme.CinemaCyan
import com.example.ui.theme.CinemaDark
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.CinemaGreen
import com.example.ui.theme.CinemaRed
import com.example.ui.theme.CinemaRedBright
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

const val LIVE_CATEGORY_ALL = "__ALL_CHANNELS__"

data class LiveCategoryCatalogItem(
    val key: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val channels: List<Channel>,
    val totalViewers: Int
)

fun buildLiveCategoryCatalog(
    channels: List<Channel>,
    useSwahili: Boolean
): List<LiveCategoryCatalogItem> {
    val grouped = channels.groupBy { ch ->
        ch.category.trim().ifEmpty { if (useSwahili) "Burudani & Tamthilia" else "Entertainment" }
    }

    val categoryItems = grouped.entries
        .sortedByDescending { it.value.size }
        .map { (name, list) ->
            val style = resolveCategoryVisualStyle(name, useSwahili)
            LiveCategoryCatalogItem(
                key = name,
                title = name,
                subtitle = style.subtitle,
                icon = style.icon,
                accent = style.accent,
                channels = list.sortedByDescending { it.viewersCount },
                totalViewers = list.sumOf { it.viewersCount }
            )
        }

    val allItem = LiveCategoryCatalogItem(
        key = LIVE_CATEGORY_ALL,
        title = if (useSwahili) "Chaneli Zote" else "All Channels",
        subtitle = if (useSwahili) "Katalogi kamili ya TV Live" else "Complete Live TV directory",
        icon = Icons.Default.LiveTv,
        accent = CinemaRed,
        channels = channels.sortedByDescending { it.viewersCount },
        totalViewers = channels.sumOf { it.viewersCount }
    )

    return if (channels.isEmpty()) emptyList() else listOf(allItem) + categoryItems
}

private data class CategoryVisualStyle(
    val icon: ImageVector,
    val accent: Color,
    val subtitle: String
)

private fun resolveCategoryVisualStyle(categoryName: String, useSwahili: Boolean): CategoryVisualStyle {
    val lower = categoryName.lowercase()
    return when {
        lower.contains("michezo") || lower.contains("sport") -> CategoryVisualStyle(
            icon = Icons.Default.SportsSoccer,
            accent = CinemaGreen,
            subtitle = if (useSwahili) "Ligi, mechi & michezo mubashara" else "Live leagues & matches"
        )
        lower.contains("bongo") -> CategoryVisualStyle(
            icon = Icons.Default.Movie,
            accent = CinemaRedBright,
            subtitle = if (useSwahili) "Filamu & vituo vya nyumbani" else "Local cinema & Swahili TV"
        )
        lower.contains("hollywood") || lower.contains("action") -> CategoryVisualStyle(
            icon = Icons.Default.Bolt,
            accent = CinemaGold,
            subtitle = if (useSwahili) "Sinema za kimataifa & action" else "Global movies & action"
        )
        lower.contains("habari") || lower.contains("news") || lower.contains("taarifa") -> CategoryVisualStyle(
            icon = Icons.Default.Newspaper,
            accent = CinemaCyan,
            subtitle = if (useSwahili) "Habari, dunia & makala" else "News & documentaries"
        )
        lower.contains("watoto") || lower.contains("uhuishaji") || lower.contains("kid") -> CategoryVisualStyle(
            icon = Icons.Default.ChildCare,
            accent = CinemaGold,
            subtitle = if (useSwahili) "Katuni & vipindi vya watoto" else "Cartoons & family shows"
        )
        lower.contains("burudani") || lower.contains("tamthilia") -> CategoryVisualStyle(
            icon = Icons.Default.Theaters,
            accent = CinemaRed,
            subtitle = if (useSwahili) "Tamthilia, muziki & burudani" else "Drama, music & variety"
        )
        lower.contains("dunia") || lower.contains("world") -> CategoryVisualStyle(
            icon = Icons.Default.Public,
            accent = CinemaCyan,
            subtitle = if (useSwahili) "Vituo vya kimataifa" else "International channels"
        )
        else -> CategoryVisualStyle(
            icon = Icons.Default.Category,
            accent = CinemaRedBright,
            subtitle = if (useSwahili) "Chaneli za moja kwa moja" else "Live streaming channels"
        )
    }
}

fun formatViewerCount(count: Int): String {
    return when {
        count >= 1000 -> String.format("%.1fK", count / 1000f)
        else -> count.toString()
    }
}

@Composable
fun LiveHeroSpotlightCard(
    featuredChannels: List<Channel>,
    selectedIndex: Int,
    useSwahili: Boolean,
    onSelectIndex: (Int) -> Unit,
    onWatchNow: (Channel) -> Unit
) {
    val active = featuredChannels.getOrNull(selectedIndex) ?: featuredChannels.firstOrNull() ?: return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(216.dp)
                .clip(RoundedCornerShape(22.dp))
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        listOf(CinemaRed.copy(alpha = 0.7f), CinemaGold.copy(alpha = 0.45f), CinemaBorder)
                    ),
                    shape = RoundedCornerShape(22.dp)
                )
                .clickable { onWatchNow(active) }
                .testTag("live_hero_spotlight_card"),
            colors = CardDefaults.cardColors(containerColor = CinemaCard)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                AsyncImage(
                    model = active.logoUrl,
                    contentDescription = active.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Layered cinematic scrim for legible text
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    CinemaBlack.copy(alpha = 0.35f),
                                    CinemaBlack.copy(alpha = 0.72f),
                                    CinemaBlack.copy(alpha = 0.96f)
                                )
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    CinemaRed.copy(alpha = 0.25f),
                                    Color.Transparent,
                                    CinemaBlack.copy(alpha = 0.3f)
                                )
                            )
                        )
                )

                // Top badges
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                        .align(Alignment.TopStart),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(CinemaRed)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .background(Color.White, CircleShape)
                        )
                        Text(
                            text = if (useSwahili) "MUBASHARA SASA" else "LIVE NOW",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(CinemaBlack.copy(alpha = 0.65f))
                                .border(1.dp, CinemaGold.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = active.resolution,
                                color = CinemaGold,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(CinemaBlack.copy(alpha = 0.65f))
                                .padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Visibility,
                                contentDescription = null,
                                tint = CinemaGreen,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = formatViewerCount(active.viewersCount),
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Bottom content & CTA
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = active.category.uppercase(),
                        color = CinemaGold,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = active.name,
                        color = TextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${if (useSwahili) "Sasa" else "Now"}: ${active.currentShow}",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { onWatchNow(active) },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("live_hero_watch_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (useSwahili) "Tazama Sasa" else "Watch Live",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        // Compact selector dots / mini switcher
                        if (featuredChannels.size > 1) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                featuredChannels.take(5).forEachIndexed { idx, ch ->
                                    val isCurrent = idx == selectedIndex
                                    Box(
                                        modifier = Modifier
                                            .size(if (isCurrent) 34.dp else 28.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .border(
                                                width = if (isCurrent) 2.dp else 1.dp,
                                                color = if (isCurrent) CinemaGold else Color.White.copy(alpha = 0.25f),
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .clickable { onSelectIndex(idx) }
                                    ) {
                                        AsyncImage(
                                            model = ch.logoUrl,
                                            contentDescription = ch.name,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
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
}

@Composable
fun LiveCategoryCatalogCard(
    item: LiveCategoryCatalogItem,
    useSwahili: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val previewLogos = item.channels.map { it.logoUrl }.distinct().take(3)

    Card(
        modifier = modifier
            .height(148.dp)
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, item.accent.copy(alpha = 0.38f), RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .testTag("live_catalog_cat_${item.key}"),
        colors = CardDefaults.cardColors(containerColor = CinemaSurface)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            item.accent.copy(alpha = 0.22f),
                            CinemaCard,
                            CinemaDark
                        )
                    )
                )
                .padding(14.dp)
        ) {
            // Top row: Icon badge + count pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopStart),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(item.accent.copy(alpha = 0.22f))
                        .border(1.dp, item.accent.copy(alpha = 0.55f), RoundedCornerShape(11.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title,
                        tint = item.accent,
                        modifier = Modifier.size(21.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(CinemaBlack.copy(alpha = 0.55f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${item.channels.size} ${if (useSwahili) "ch" else "ch"}",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            // Bottom: Title + subtitle + stacked logo avatars + chevron
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
            ) {
                Text(
                    text = item.title,
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.subtitle,
                    color = TextSecondary,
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
                    // Stacked channel logo previews
                    Box(modifier = Modifier.height(24.dp).width(60.dp)) {
                        previewLogos.forEachIndexed { idx, logoUrl ->
                            AsyncImage(
                                model = logoUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(24.dp)
                                    .offset(x = (idx * 16).dp)
                                    .clip(CircleShape)
                                    .border(1.5.dp, CinemaDark, CircleShape)
                                    .background(CinemaBlack)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = if (useSwahili) "Fungua" else "Open",
                            color = item.accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = item.accent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LiveTrendingHorizontalRow(
    channels: List<Channel>,
    useSwahili: Boolean,
    onChannelClick: (Channel) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(channels, key = { "trend_${it.id}" }) { channel ->
            Card(
                modifier = Modifier
                    .width(154.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, CinemaBorder.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                    .clickable { onChannelClick(channel) }
                    .testTag("live_trending_${channel.id}"),
                colors = CardDefaults.cardColors(containerColor = CinemaCard)
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(92.dp)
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
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, CinemaBlack.copy(alpha = 0.72f))
                                    )
                                )
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(6.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(CinemaRed)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "LIVE",
                                color = Color.White,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(6.dp)
                                .size(28.dp)
                                .background(CinemaRed.copy(alpha = 0.92f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Play",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = channel.name,
                            color = TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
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
                                text = "${formatViewerCount(channel.viewersCount)} ${if (useSwahili) "watazamaji" else "live"}",
                                color = TextMuted,
                                fontSize = 10.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LiveCategoryDetailHeader(
    category: LiveCategoryCatalogItem,
    searchQuery: String,
    isGridView: Boolean,
    useSwahili: Boolean,
    onBack: () -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleViewMode: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(category.accent.copy(alpha = 0.18f), CinemaBlack)
                )
            )
            .padding(top = 8.dp, bottom = 10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("live_category_back_btn")
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(CinemaCard)
                        .border(1.dp, CinemaBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = if (useSwahili) "Rudi Katalogi" else "Back to Catalog",
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.title,
                    color = TextPrimary,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${category.channels.size} ${if (useSwahili) "chaneli" else "channels"} • ${formatViewerCount(category.totalViewers)} ${if (useSwahili) "watazamaji" else "watching"}",
                    color = category.accent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            IconButton(
                onClick = onToggleViewMode,
                modifier = Modifier.testTag("live_toggle_layout_btn")
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(CinemaCard)
                        .border(1.dp, CinemaBorder, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isGridView) Icons.Default.ViewList else Icons.Default.GridView,
                        contentDescription = if (useSwahili) "Badili mwonekano" else "Switch layout",
                        tint = CinemaGold,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            singleLine = true,
            placeholder = {
                Text(
                    text = if (useSwahili) "Tafuta ndani ya ${category.title}..." else "Search in ${category.title}...",
                    color = TextMuted,
                    fontSize = 13.sp
                )
            },
            leadingIcon = {
                Icon(Icons.Default.Search, null, tint = category.accent, modifier = Modifier.size(20.dp))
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
                .padding(horizontal = 16.dp)
                .testTag("live_category_search_input"),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CinemaCard,
                unfocusedContainerColor = CinemaDark,
                focusedBorderColor = category.accent,
                unfocusedBorderColor = CinemaBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            )
        )
    }
}

@Composable
fun LiveChannelGridCard(
    channel: Channel,
    accent: Color,
    useSwahili: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, CinemaBorder.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .testTag("live_grid_channel_${channel.id}"),
        colors = CardDefaults.cardColors(containerColor = CinemaCard)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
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
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, CinemaBlack.copy(alpha = 0.78f))
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(7.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .background(CinemaRed)
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text("LIVE", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Black)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .background(CinemaBlack.copy(alpha = 0.75f))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(channel.resolution, color = CinemaGold, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(7.dp)
                        .size(30.dp)
                        .background(accent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = if (useSwahili) "Tazama" else "Play",
                        tint = if (accent == CinemaGreen || accent == CinemaGold || accent == CinemaCyan) Color.Black else Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = channel.name,
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = channel.currentShow,
                    color = TextSecondary,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(5.dp))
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
                        color = TextMuted,
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
