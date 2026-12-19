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
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.model.Channel
import com.example.ui.components.LiveStreamVideoPlayer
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
fun ChannelsScreen(
    channels: List<Channel>,
    activeChannel: Channel?,
    language: String,
    onChannelClick: (Channel) -> Unit,
    onCloseChannel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val useSwahili = language == "sw"
    var selectedCategory by remember { mutableStateOf("Zote") }

    val categories = listOf("Zote", "Bongo Movies", "Burudani & Tamthilia", "Hollywood Action", "Sayansi & Njozi", "Uhuishaji & Watoto")

    val filteredChannels = if (selectedCategory == "Zote") {
        channels
    } else {
        channels.filter { it.category.contains(selectedCategory, ignoreCase = true) }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CinemaBlack)
            .testTag("channels_screen_lazy_column")
    ) {
        // Header
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(CinemaRed, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LiveTv,
                            contentDescription = "Live TV",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column {
                        Text(
                            text = if (useSwahili) "Chaneli za Runinga & Sinema" else "TV & Movie Channels",
                            color = TextPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = if (useSwahili) "Masaa 24 ya filamu, vipindi na burudani moja kwa moja" else "24/7 Live movie channels and shows",
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Category Filter Chips
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                items(categories) { cat ->
                    val isSelected = cat == selectedCategory
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) CinemaRed else CinemaDark)
                            .clickable { selectedCategory = cat }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("channel_cat_$cat")
                    ) {
                        Text(
                            text = if (cat == "Zote" && !useSwahili) "All" else cat,
                            color = if (isSelected) Color.White else TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Channels List
        items(filteredChannels) { channel ->
            ChannelCard(
                channel = channel,
                useSwahili = useSwahili,
                onClick = { onChannelClick(channel) }
            )
        }

        item {
            Spacer(modifier = Modifier.height(80.dp))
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
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .border(1.dp, CinemaBorder.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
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
                    .clip(RoundedCornerShape(10.dp))
                    .background(CinemaDark)
            ) {
                AsyncImage(
                    model = channel.logoUrl,
                    contentDescription = channel.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // LIVE badge on top of logo
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp)
                        .background(CinemaRed, RoundedCornerShape(3.dp))
                        .padding(horizontal = 4.dp, vertical = 1.dp)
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
                        overflow = TextOverflow.Ellipsis
                    )

                    Box(
                        modifier = Modifier
                            .background(CinemaDark, RoundedCornerShape(4.dp))
                            .padding(horizontal = 5.dp, vertical = 1.dp)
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
                        text = "${channel.viewersCount} ${if (useSwahili) "watazamaji" else "viewers"}",
                        color = TextSecondary,
                        fontSize = 10.sp
                    )
                }
            }

            // Play Icon Button
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(CinemaRed, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Tazama",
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
    val isTrialRestricted = isCountdownEnabled && !isSubscribed && !isAdmin
    var secondsRemaining by remember(channel.id) { mutableIntStateOf(90) } // Exactly 1 minute 30 seconds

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

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CinemaBlack.copy(alpha = 0.95f))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .testTag("channel_live_dialog"),
                colors = CardDefaults.cardColors(containerColor = CinemaCard)
            ) {
                Column {
                    // Video stream view with ExoPlayer Live Streaming
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .background(Color.Black)
                    ) {
                        LiveStreamVideoPlayer(
                            channelId = channel.serverId ?: channel.id,
                            channelName = channel.name,
                            modifier = Modifier.fillMaxSize(),
                            onClose = onClose
                        )

                        // Floating Trial Countdown or VIP status HUD
                        if (isTrialRestricted) {
                            val mins = secondsRemaining / 60
                            val secs = secondsRemaining % 60
                            val isUrgent = secondsRemaining <= 20

                            Row(
                                modifier = Modifier
                                    .padding(10.dp)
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
                                    .padding(10.dp)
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
                    }

                    // Channel Information & Upgrade Callout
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
                                    modifier = Modifier.testTag("upgrade_pass_btn")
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

                        Spacer(modifier = Modifier.height(4.dp))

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
                                    "⏱️ Unatazama jaribio la bure la dakika 1:30. Baada ya hapo, utahitaji kuwezesha kifurushi cha kuanzia TZS 1,000 tu."
                                else
                                    "⏱️ You are watching a 1:30 free preview. Activate a daily pass for only TZS 1,000 for unlimited streams.",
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
