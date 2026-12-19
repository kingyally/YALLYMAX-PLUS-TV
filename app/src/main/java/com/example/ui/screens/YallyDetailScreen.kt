package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.ApiCaption
import com.example.data.model.ApiMediaDetail
import com.example.data.model.ApiMediaItem
import com.example.data.model.ApiSeasonInfo
import com.example.data.model.ApiStreamOption
import com.example.ui.components.YallyPosterCard
import com.example.ui.components.YallySectionHeader
import com.example.ui.components.enqueueSafeDownload
import com.example.ui.theme.CinemaBlack
import com.example.ui.theme.CinemaBorder
import com.example.ui.theme.CinemaCard
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.CinemaGreen
import com.example.ui.theme.CinemaRed
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun YallyDetailScreen(
    item: ApiMediaItem,
    detail: ApiMediaDetail?,
    isDetailLoading: Boolean,
    seasons: List<ApiSeasonInfo>,
    selectedSeason: Int,
    selectedEpisode: Int,
    streams: List<ApiStreamOption>,
    captions: List<ApiCaption>,
    isStreamsLoading: Boolean,
    streamsError: String?,
    recommendations: List<ApiMediaItem>,
    isSaved: Boolean,
    useSwahili: Boolean,
    onBack: () -> Unit,
    onPlayClick: (Int) -> Unit,
    onTrailerClick: () -> Unit,
    onToggleSave: () -> Unit,
    onSelectEpisode: (Int, Int) -> Unit,
    onRetryStreams: () -> Unit,
    onStaffClick: (String) -> Unit,
    onRecommendationClick: (ApiMediaItem) -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val media = detail?.subject ?: item
    val backdropUrl = detail?.stillsUrls?.firstOrNull().orEmpty()
        .ifBlank { media.trailerCoverUrl }
        .ifBlank { media.coverUrl }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CinemaBlack)
            .testTag("yally_detail_screen")
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Backdrop Hero + Back / Save actions
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 10f)
                        .background(CinemaCard)
                ) {
                    AsyncImage(
                        model = backdropUrl,
                        contentDescription = media.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        CinemaBlack.copy(alpha = 0.65f),
                                        Color.Transparent,
                                        CinemaBlack
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp)
                            .align(Alignment.TopCenter),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = CinemaBlack.copy(alpha = 0.65f)
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.testTag("detail_back_button")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = if (useSwahili) "Rudi" else "Back",
                                    tint = Color.White
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = CinemaBlack.copy(alpha = 0.65f)
                        ) {
                            IconButton(
                                onClick = onToggleSave,
                                modifier = Modifier.testTag("detail_save_button")
                            ) {
                                Icon(
                                    if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = if (isSaved) "Saved" else "Save",
                                    tint = if (isSaved) CinemaGold else Color.White
                                )
                            }
                        }
                    }

                    // Title + Poster overlay bottom
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomStart)
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        AsyncImage(
                            model = media.coverUrl,
                            contentDescription = media.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .width(92.dp)
                                .aspectRatio(2f / 3f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(CinemaCard)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = media.title,
                                color = TextPrimary,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (media.rating.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = CinemaGold.copy(alpha = 0.2f),
                                        border = BorderStroke(1.dp, CinemaGold.copy(alpha = 0.5f))
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.Star,
                                                contentDescription = null,
                                                tint = CinemaGold,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(
                                                text = media.rating.take(3),
                                                color = CinemaGold,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                                if (media.year.isNotBlank()) {
                                    Text(text = media.year, color = TextSecondary, fontSize = 12.sp)
                                }
                                if (media.formattedDuration.isNotBlank()) {
                                    Text(text = "• ${media.formattedDuration}", color = TextSecondary, fontSize = 12.sp)
                                }
                            }
                            if (media.countryName.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = media.countryName,
                                    color = TextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            // Primary Watch & Trailer Buttons
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onPlayClick(0) },
                            enabled = streams.isNotEmpty() && !isStreamsLoading,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CinemaRed,
                                disabledContainerColor = CinemaCard
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("detail_watch_button")
                        ) {
                            if (isStreamsLoading) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (useSwahili) "Inatafuta..." else "Loading...", color = Color.White)
                            } else {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (seasons.isNotEmpty()) {
                                        if (useSwahili) "Tazama S${selectedSeason}:E${selectedEpisode}" else "Watch S${selectedSeason}:E${selectedEpisode}"
                                    } else {
                                        if (useSwahili) "Tazama Sasa" else "Watch Now"
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (media.trailerUrl.isNotBlank()) {
                            OutlinedButton(
                                onClick = onTrailerClick,
                                border = BorderStroke(1.dp, CinemaGold),
                                modifier = Modifier
                                    .height(50.dp)
                                    .testTag("detail_trailer_button")
                            ) {
                                Icon(Icons.Rounded.Movie, contentDescription = null, tint = CinemaGold, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "Trailer", color = CinemaGold, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Stream Quality / Download row
                    if (streams.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = CinemaSurface,
                            border = BorderStroke(1.dp, CinemaBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (useSwahili) "Ubora wa Video & Pakua" else "Streams & Downloads",
                                        color = TextPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (captions.isNotEmpty()) {
                                        Text(
                                            text = "${captions.size} Subtitles",
                                            color = CinemaGreen,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    itemsIndexed(streams) { idx, st ->
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = CinemaCard,
                                            border = BorderStroke(1.dp, CinemaBorder),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clip(RoundedCornerShape(10.dp))
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            ) {
                                                Column(
                                                    modifier = Modifier
                                                        .clickable { onPlayClick(idx) }
                                                        .padding(end = 8.dp)
                                                ) {
                                                    Text(
                                                        text = "${st.resolution}p",
                                                        color = TextPrimary,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.sp
                                                    )
                                                    if (st.formattedSize.isNotBlank()) {
                                                        Text(
                                                            text = st.formattedSize,
                                                            color = TextSecondary,
                                                            fontSize = 10.sp
                                                        )
                                                    }
                                                }
                                                IconButton(
                                                    onClick = {
                                                        val dlUrl = st.downloadUrl.ifBlank { st.bestPlayableUrl }
                                                        if (dlUrl.isNotBlank()) {
                                                            enqueueSafeDownload(
                                                                context = context,
                                                                url = dlUrl,
                                                                fileName = "${media.title}_${st.resolution}p.mp4",
                                                                useSwahili = useSwahili
                                                            )
                                                        }
                                                    },
                                                    modifier = Modifier.testTag("dl_quality_${st.resolution}")
                                                ) {
                                                    Icon(
                                                        Icons.Rounded.Download,
                                                        contentDescription = if (useSwahili) "Pakua ${st.resolution}p" else "Download ${st.resolution}p",
                                                        tint = CinemaGreen,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else if (!isStreamsLoading && streamsError != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CinemaSurface,
                            border = BorderStroke(1.dp, CinemaBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (useSwahili) "Link haikupatikana. Jaribu tena." else "Stream link unavailable.",
                                    color = TextSecondary,
                                    fontSize = 12.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = onRetryStreams) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = "Retry", tint = CinemaGold)
                                }
                            }
                        }
                    }
                }
            }

            // Genres chips
            if (media.genresList.isNotEmpty()) {
                item {
                    FlowRow(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        media.genresList.forEach { g ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = CinemaCard,
                                border = BorderStroke(1.dp, CinemaBorder)
                            ) {
                                Text(
                                    text = g,
                                    color = TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Synopsis
            if (media.description.isNotBlank()) {
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (useSwahili) "Maelezo" else "Storyline",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = media.description,
                            color = TextSecondary,
                            fontSize = 13.sp,
                            lineHeight = 20.sp
                        )
                    }
                }
            }

            // TV Seasons & Episodes Selector
            if (seasons.isNotEmpty()) {
                item {
                    val activeSeasonInfo = seasons.find { it.seasonNumber == selectedSeason } ?: seasons.first()
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        YallySectionHeader(
                            title = if (useSwahili) "Misimu na Vipindi (Seasons)" else "Seasons & Episodes"
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(seasons, key = { "se_${it.seasonNumber}" }) { se ->
                                val active = se.seasonNumber == selectedSeason
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (active) CinemaGold else CinemaCard,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { onSelectEpisode(se.seasonNumber, 1) }
                                ) {
                                    Text(
                                        text = "Season ${se.seasonNumber}",
                                        color = if (active) CinemaBlack else TextPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                        if (activeSeasonInfo.episodeCount > 0) {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items((1..activeSeasonInfo.episodeCount).toList()) { epNum ->
                                    val active = epNum == selectedEpisode
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (active) CinemaRed else CinemaSurface,
                                        border = BorderStroke(1.dp, if (active) CinemaRed else CinemaBorder),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { onSelectEpisode(selectedSeason, epNum) }
                                            .testTag("ep_chip_$epNum")
                                    ) {
                                        Text(
                                            text = "EP $epNum",
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Cast & Staff
            val stars = detail?.stars.orEmpty()
            if (stars.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        YallySectionHeader(
                            title = if (useSwahili) "Waigizaji (Cast)" else "Cast & Crew"
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(stars.take(16), key = { "${it.staffId}_${it.name}" }) { star ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .width(78.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onStaffClick(star.staffId) }
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = CinemaCard,
                                        border = BorderStroke(1.dp, CinemaBorder),
                                        modifier = Modifier.size(64.dp)
                                    ) {
                                        if (star.avatarUrl.isNotBlank()) {
                                            AsyncImage(
                                                model = star.avatarUrl,
                                                contentDescription = star.name,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        } else {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    Icons.Rounded.Person,
                                                    contentDescription = star.name,
                                                    tint = TextSecondary,
                                                    modifier = Modifier.size(28.dp)
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = star.name,
                                        color = TextPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (star.character.isNotBlank()) {
                                        Text(
                                            text = star.character,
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

            // Loading shimmer indicator when detail is still fetching
            if (isDetailLoading && detail == null) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = CinemaGold, modifier = Modifier.size(28.dp))
                    }
                }
            }

            // Recommendations
            if (recommendations.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        YallySectionHeader(
                            title = if (useSwahili) "Zinazofanana na Hii" else "More Like This"
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(recommendations, key = { "rec_${it.subjectId}" }) { rec ->
                                YallyPosterCard(item = rec, onClick = { onRecommendationClick(rec) })
                            }
                        }
                    }
                }
            }
        }
    }
}
