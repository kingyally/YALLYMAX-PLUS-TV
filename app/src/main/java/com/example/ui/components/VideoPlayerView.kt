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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.drm.DefaultDrmSessionManager
import androidx.media3.exoplayer.drm.FrameworkMediaDrm
import androidx.media3.exoplayer.drm.LocalMediaDrmCallback
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.PlayerView
import com.example.data.api.PlayStreamInfo
import com.example.data.api.UnlimitedChannelService
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.CinemaGreen
import com.example.ui.theme.CinemaRed
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

@OptIn(UnstableApi::class)
@Composable
fun LiveStreamVideoPlayer(
    channelId: String,
    channelName: String,
    modifier: Modifier = Modifier,
    onClose: () -> Unit = {}
) {
    val context = LocalContext.current

    var streamInfo by remember { mutableStateOf<PlayStreamInfo?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var retryTrigger by remember { mutableIntStateOf(0) }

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

    // Create and configure ExoPlayer when streamInfo is ready
    DisposableEffect(streamInfo) {
        val currentInfo = streamInfo
        if (currentInfo != null) {
            val httpDataSourceFactory = DefaultHttpDataSource.Factory()
                .setUserAgent("YALLYMAX PLUS TV / 1.0 (Android)")
                .setConnectTimeoutMs(15000)
                .setReadTimeoutMs(20000)
                .setAllowCrossProtocolRedirects(true)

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

            val player = ExoPlayer.Builder(context)
                .setMediaSourceFactory(mediaSourceFactoryBuilder)
                .build()
                .apply {
                    val mediaItemBuilder = MediaItem.Builder()
                        .setUri(currentInfo.streamUrl)

                    if (currentInfo.streamType.equals("dash", ignoreCase = true) || currentInfo.streamUrl.endsWith(".mpd")) {
                        mediaItemBuilder.setMimeType(MimeTypes.APPLICATION_MPD)
                    } else if (currentInfo.streamType.equals("hls", ignoreCase = true) || currentInfo.streamUrl.endsWith(".m3u8")) {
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

                        override fun onPlayerError(error: PlaybackException) {
                            isLoading = false
                            errorMessage = "Hitilafu ya kucheza: ${error.errorCodeName} (${error.message})"
                        }
                    })
                }

            exoPlayer = player

            onDispose {
                player.release()
                exoPlayer = null
            }
        } else {
            onDispose { }
        }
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
                        modifier = Modifier
                            .background(CinemaRed, CircleShape)
                            .size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Jaribu Tena",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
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
                horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                    fontWeight = FontWeight.Bold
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

            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .size(32.dp)
                    .background(Color.Black.copy(alpha = 0.6f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Funga",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
