package com.example.ui.components

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.drm.DefaultDrmSessionManager
import androidx.media3.exoplayer.drm.FrameworkMediaDrm
import androidx.media3.exoplayer.drm.LocalMediaDrmCallback
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.ui.PlayerView
import com.example.data.api.PlayStreamInfo
import com.example.data.api.UnlimitedChannelService
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.CinemaGreen
import com.example.ui.theme.CinemaRed
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

data class LiveVideoQuality(
    val label: String,
    val height: Int,
    val group: Tracks.Group? = null,
    val trackIndex: Int = -1,
    val bitrate: Int = 0
)

@OptIn(UnstableApi::class)
@Composable
fun LiveStreamVideoPlayer(
    channelId: String,
    channelName: String,
    modifier: Modifier = Modifier,
    selectedQualityHeight: Int = 0,
    isFullscreen: Boolean = false,
    onToggleFullscreen: (() -> Unit)? = null,
    onAvailableQualitiesChanged: (List<LiveVideoQuality>) -> Unit = {},
    onActiveVideoHeightChanged: (Int) -> Unit = {},
    onClose: () -> Unit = {}
) {
    val context = LocalContext.current

    var streamInfo by remember { mutableStateOf<PlayStreamInfo?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var retryTrigger by remember { mutableIntStateOf(0) }
    var availableQualities by remember { mutableStateOf<List<LiveVideoQuality>>(listOf(LiveVideoQuality("Auto", 0))) }

    // Fetch stream details from Unlimited Server API
    LaunchedEffect(channelId, retryTrigger) {
        isLoading = true
        errorMessage = null
        val result = UnlimitedChannelService.getPlayStream(channelId)
        result.onSuccess { info ->
            streamInfo = info
            isLoading = false
        }.onFailure { err ->
            errorMessage = err.message ?: "Hitilafu wakati wa kupakia matangazo ya $channelName"
            isLoading = false
        }
    }

    var exoPlayer by remember { mutableStateOf<ExoPlayer?>(null) }
    var trackSelectorRef by remember { mutableStateOf<DefaultTrackSelector?>(null) }

    // Create and configure ExoPlayer when streamInfo is ready
    DisposableEffect(streamInfo) {
        val currentInfo = streamInfo
        if (currentInfo != null) {
            val httpDataSourceFactory = DefaultHttpDataSource.Factory()
                .setUserAgent(
                    currentInfo.headers.entries.firstOrNull { it.key.equals("User-Agent", ignoreCase = true) }?.value
                        ?: "YALLYMOVIES PLUS / 1.0 (Android)"
                )
                .setConnectTimeoutMs(15000)
                .setReadTimeoutMs(20000)
                .setAllowCrossProtocolRedirects(true)
            if (currentInfo.headers.isNotEmpty()) {
                val filteredHeaders = currentInfo.headers.filterKeys { !it.equals("User-Agent", ignoreCase = true) }
                if (filteredHeaders.isNotEmpty()) {
                    httpDataSourceFactory.setDefaultRequestProperties(filteredHeaders)
                }
            }

            val mediaSourceFactoryBuilder = DefaultMediaSourceFactory(httpDataSourceFactory)

            // ClearKey DRM configuration if present
            val jwksJson = currentInfo.buildClearKeyJwksJson()
            if (jwksJson != null) {
                try {
                    val drmCallback = LocalMediaDrmCallback(jwksJson.toByteArray(Charsets.UTF_8))
                    val drmSessionManager = DefaultDrmSessionManager.Builder()
                        .setUuidAndExoMediaDrmProvider(C.CLEARKEY_UUID, FrameworkMediaDrm.DEFAULT_PROVIDER)
                        .setMultiSession(false)
                        .build(drmCallback)
                    mediaSourceFactoryBuilder.setDrmSessionManagerProvider { drmSessionManager }
                } catch (e: Exception) {
                    android.util.Log.e("LiveStreamVideoPlayer", "Failed to setup ClearKey DRM", e)
                }
            }

            val renderersFactory = DefaultRenderersFactory(context)
                .setEnableDecoderFallback(true)
            val loadControl = DefaultLoadControl.Builder()
                .setBufferDurationsMs(15_000, 45_000, 1_500, 3_000)
                .build()
            val audioAttributes = AudioAttributes.Builder()
                .setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                .build()
            val trackSelector = DefaultTrackSelector(context)
            val player = ExoPlayer.Builder(context, renderersFactory)
                .setTrackSelector(trackSelector)
                .setLoadControl(loadControl)
                .setAudioAttributes(audioAttributes, true)
                .setMediaSourceFactory(mediaSourceFactoryBuilder)
                .build()
                .apply {
                    val mediaItemBuilder = MediaItem.Builder()
                        .setUri(currentInfo.streamUrl)

                    if (currentInfo.streamType.equals("dash", ignoreCase = true) ||
                        currentInfo.streamType.equals("mpd", ignoreCase = true) ||
                        currentInfo.streamUrl.contains(".mpd", ignoreCase = true)
                    ) {
                        mediaItemBuilder.setMimeType(MimeTypes.APPLICATION_MPD)
                    } else if (currentInfo.streamType.equals("hls", ignoreCase = true) ||
                        currentInfo.streamType.equals("m3u8", ignoreCase = true) ||
                        currentInfo.streamUrl.contains(".m3u8", ignoreCase = true)
                    ) {
                        mediaItemBuilder.setMimeType(MimeTypes.APPLICATION_M3U8)
                    }

                    setMediaItem(mediaItemBuilder.build())
                    prepare()
                    playWhenReady = true

                    addListener(object : Player.Listener {
                        override fun onIsPlayingChanged(playing: Boolean) {
                            isPlaying = playing
                        }

                        override fun onPlaybackStateChanged(playbackState: Int) {
                            if (playbackState == Player.STATE_BUFFERING) {
                                isLoading = true
                            } else if (playbackState == Player.STATE_READY) {
                                isLoading = false
                            }
                        }

                        override fun onTracksChanged(tracks: Tracks) {
                            val byHeight = linkedMapOf<Int, LiveVideoQuality>()
                            for (group in tracks.groups) {
                                if (group.type != C.TRACK_TYPE_VIDEO || !group.isSupported) continue
                                for (i in 0 until group.length) {
                                    if (!group.isTrackSupported(i)) continue
                                    val format = group.getTrackFormat(i)
                                    val h = format.height
                                    if (h <= 0) continue
                                    val br = format.bitrate.coerceAtLeast(0)
                                    val existing = byHeight[h]
                                    if (existing == null || br > existing.bitrate) {
                                        val label = when {
                                            h >= 2160 -> "${h}p 4K"
                                            h >= 1080 -> "${h}p HD"
                                            h >= 720 -> "${h}p HD"
                                            else -> "${h}p"
                                        }
                                        byHeight[h] = LiveVideoQuality(
                                            label = label,
                                            height = h,
                                            group = group,
                                            trackIndex = i,
                                            bitrate = br
                                        )
                                    }
                                }
                            }
                            val list = listOf(LiveVideoQuality("Auto", 0)) +
                                byHeight.values.sortedByDescending { it.height }
                            availableQualities = list
                            onAvailableQualitiesChanged(list)
                        }

                        override fun onVideoSizeChanged(videoSize: VideoSize) {
                            if (videoSize.height > 0) {
                                onActiveVideoHeightChanged(videoSize.height)
                            }
                        }

                        override fun onPlayerError(error: PlaybackException) {
                            isLoading = false
                            errorMessage = "Hitilafu ya kucheza: ${error.errorCodeName} (${error.message})"
                        }
                    })
                }

            trackSelectorRef = trackSelector
            exoPlayer = player

            onDispose {
                player.release()
                exoPlayer = null
                trackSelectorRef = null
                availableQualities = listOf(LiveVideoQuality("Auto", 0))
                onAvailableQualitiesChanged(listOf(LiveVideoQuality("Auto", 0)))
                onActiveVideoHeightChanged(0)
            }
        } else {
            onDispose { }
        }
    }

    // Apply user-selected quality without restarting the live stream
    LaunchedEffect(selectedQualityHeight, availableQualities, exoPlayer) {
        val selector = trackSelectorRef ?: return@LaunchedEffect
        val builder = selector.buildUponParameters()
            .clearOverridesOfType(C.TRACK_TYPE_VIDEO)
        if (selectedQualityHeight <= 0) {
            builder.setMaxVideoSize(Int.MAX_VALUE, Int.MAX_VALUE)
        } else {
            val match = availableQualities.firstOrNull {
                it.height == selectedQualityHeight && it.group != null && it.trackIndex >= 0
            }
            if (match?.group != null) {
                builder.addOverride(TrackSelectionOverride(match.group.mediaTrackGroup, match.trackIndex))
            }
            builder.setMaxVideoSize(Int.MAX_VALUE, selectedQualityHeight)
        }
        selector.parameters = builder.build()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        val player = exoPlayer
        if (player != null && errorMessage == null) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        this.player = player
                        useController = true
                        setShowBuffering(PlayerView.SHOW_BUFFERING_NEVER)
                        layoutParams = FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                    }
                },
                update = { view ->
                    view.player = player
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        // Loading Indicator
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator(color = CinemaRed, strokeWidth = 3.dp)
                    Text(
                        text = "Inaunganisha $channelName...",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Error State View
        if (errorMessage != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.85f))
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ErrorOutline,
                        contentDescription = "Error",
                        tint = CinemaRed,
                        modifier = Modifier.size(36.dp)
                    )
                    Text(
                        text = "Imeshindwa kucheza matangazo",
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = errorMessage ?: "",
                        color = TextMuted,
                        fontSize = 11.sp,
                        maxLines = 3
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    IconButton(
                        onClick = { retryTrigger++ },
                        modifier = Modifier.background(CinemaRed, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Jaribu Tena",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        // Top Header Overlay with Channel Name and LIVE badge
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.4f))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .background(CinemaRed, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "LIVE",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                Text(
                    text = channelName,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                streamInfo?.streamType?.let { st ->
                    Text(
                        text = st.uppercase(),
                        color = CinemaGold,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (onToggleFullscreen != null) {
                    IconButton(
                        onClick = onToggleFullscreen,
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                            .testTag("live_fullscreen_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (isFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                            contentDescription = if (isFullscreen) "Toka Fullscreen" else "Fullscreen",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                        .testTag("live_player_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Funga",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
