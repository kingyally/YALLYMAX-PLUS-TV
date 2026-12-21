package com.example.ui.components

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.PlayerView
import com.example.data.api.MovieApiService
import com.example.data.model.ActiveStreamSession
import com.example.data.model.ApiCaption
import com.example.ui.theme.CinemaBlack
import com.example.ui.theme.CinemaBorder
import com.example.ui.theme.CinemaCard
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.CinemaGreen
import com.example.ui.theme.CinemaRed
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(UnstableApi::class)
@Composable
fun MovieStreamPlayerDialog(
    session: ActiveStreamSession,
    useSwahili: Boolean,
    onSelectQuality: (Int) -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }

    val context = LocalContext.current
    val currentStream = session.currentStream
    val streamUrl = currentStream?.bestPlayableUrl.orEmpty()
    var selectedCaption by remember { mutableStateOf<ApiCaption?>(null) }
    var isBuffering by remember { mutableStateOf(true) }
    var playerError by remember { mutableStateOf<String?>(null) }
    var reloadKey by remember { mutableStateOf(0) }

    val exoPlayer = remember(context) {
        val dataSourceFactory = DefaultHttpDataSource.Factory()
            .setUserAgent(MovieApiService.BROWSER_USER_AGENT)
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(20_000)
            .setReadTimeoutMs(30_000)
            .setDefaultRequestProperties(mapOf("Accept" to "*/*"))

        val renderersFactory = androidx.media3.exoplayer.DefaultRenderersFactory(context)
            .setEnableDecoderFallback(true)
        val loadControl = androidx.media3.exoplayer.DefaultLoadControl.Builder()
            .setBufferDurationsMs(15_000, 50_000, 1_500, 3_500)
            .build()
        val audioAttributes = androidx.media3.common.AudioAttributes.Builder()
            .setUsage(androidx.media3.common.C.USAGE_MEDIA)
            .setContentType(androidx.media3.common.C.AUDIO_CONTENT_TYPE_MOVIE)
            .build()

        ExoPlayer.Builder(context, renderersFactory)
            .setLoadControl(loadControl)
            .setAudioAttributes(audioAttributes, true)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
            .build()
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    playerError = null
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                isBuffering = false
                playerError = if (useSwahili) {
                    "Video imeshindwa kucheza (${error.errorCodeName}). Jaribu quality nyingine au pakua."
                } else {
                    "Playback failed (${error.errorCodeName}). Try another quality or download."
                }
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    LaunchedEffect(streamUrl, selectedCaption, reloadKey) {
        if (streamUrl.isBlank()) {
            playerError = if (useSwahili) "Hakuna link ya kucheza." else "No playable stream URL."
            isBuffering = false
            return@LaunchedEffect
        }
        isBuffering = true
        playerError = null

        val builder = MediaItem.Builder().setUri(Uri.parse(streamUrl))
        selectedCaption?.let { cap ->
            val subConfig = MediaItem.SubtitleConfiguration.Builder(Uri.parse(cap.url))
                .setMimeType(MimeTypes.APPLICATION_SUBRIP)
                .setLanguage(cap.languageCode.ifBlank { "en" })
                .setLabel(cap.languageName)
                .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
                .build()
            builder.setSubtitleConfigurations(listOf(subConfig))
        }
        exoPlayer.setMediaItem(builder.build())
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CinemaBlack)
            .testTag("movie_stream_player_dialog")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CinemaSurface)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = session.title,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (session.subtitle.isNotBlank()) {
                        Text(
                            text = session.subtitle,
                            color = CinemaGold,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("close_movie_player_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = if (useSwahili) "Funga" else "Close",
                        tint = TextPrimary
                    )
                }
            }

            // Video viewport
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                AndroidView(
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            player = exoPlayer
                            useController = true
                            setShowBuffering(PlayerView.SHOW_BUFFERING_NEVER)
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )

                if (isBuffering && playerError == null) {
                    CircularProgressIndicator(
                        color = CinemaRed,
                        modifier = Modifier.size(44.dp)
                    )
                }

                playerError?.let { errMsg ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.85f))
                            .padding(20.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = errMsg,
                            color = TextPrimary,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { reloadKey++ },
                            colors = ButtonDefaults.buttonColors(containerColor = CinemaRed),
                            modifier = Modifier.testTag("retry_stream_button")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (useSwahili) "Jaribu Tena" else "Retry")
                        }
                    }
                }
            }

            // Controls & Quality / Captions / Download panel
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(CinemaBlack)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (session.streams.size > 1) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (useSwahili) "Chagua Ubora (Quality)" else "Select Quality",
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(end = 8.dp)
                        ) {
                            itemsIndexed(session.streams) { idx, option ->
                                val selected = idx == session.selectedIndex
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) CinemaRed else CinemaCard,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) CinemaRed else CinemaBorder
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onSelectQuality(idx) }
                                        .testTag("quality_chip_${option.resolution}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "${option.resolution}p",
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                        if (option.formattedSize.isNotBlank()) {
                                            Text(
                                                text = option.formattedSize,
                                                color = if (selected) Color.White.copy(alpha = 0.85f) else TextSecondary,
                                                fontSize = 10.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (session.captions.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.Subtitles,
                                contentDescription = null,
                                tint = CinemaGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (useSwahili) "Manukuu (Subtitles)" else "Subtitles",
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                val isOff = selectedCaption == null
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (isOff) CinemaGold else CinemaCard,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(20.dp))
                                        .clickable { selectedCaption = null }
                                ) {
                                    Text(
                                        text = if (useSwahili) "Zima" else "Off",
                                        color = if (isOff) CinemaBlack else TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    )
                                }
                            }
                            itemsIndexed(session.captions.take(10)) { _, cap ->
                                val isActive = selectedCaption?.id == cap.id
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (isActive) CinemaGold else CinemaCard,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(20.dp))
                                        .clickable { selectedCaption = cap }
                                ) {
                                    Text(
                                        text = cap.languageName,
                                        color = if (isActive) CinemaBlack else TextPrimary,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Actions: Download + Open in Browser
                val dlUrl = currentStream?.downloadUrl.orEmpty().ifBlank { streamUrl }
                if (dlUrl.isNotBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                enqueueSafeDownload(
                                    context = context,
                                    url = dlUrl,
                                    fileName = "${session.title}_${currentStream?.resolution ?: 360}p.mp4",
                                    useSwahili = useSwahili
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CinemaGreen.copy(alpha = 0.2f), contentColor = CinemaGreen),
                            border = BorderStroke(1.dp, CinemaGreen.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("player_download_button")
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (useSwahili) "Pakua (${currentStream?.resolution ?: 360}p)" else "Download (${currentStream?.resolution ?: 360}p)",
                                maxLines = 1,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(dlUrl)))
                                }
                            },
                            border = BorderStroke(1.dp, CinemaBorder),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("player_open_browser_button")
                        ) {
                            Icon(
                                Icons.Rounded.OpenInNew,
                                contentDescription = if (useSwahili) "Fungua kwenye Browser" else "Open in Browser",
                                tint = TextPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Helpful indicator
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CinemaSurface,
                    border = BorderStroke(1.dp, CinemaBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(CinemaGreen)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (session.isTrailer) {
                                if (useSwahili) "Unatazama Trailer Rasmi." else "Playing Official Trailer."
                            } else {
                                if (useSwahili) "Inatumia YALLYMOVIES PLUS Fast Stream (${currentStream?.label ?: "MP4"})."
                                else "Streaming via YALLYMOVIES PLUS Fast Proxy (${currentStream?.label ?: "MP4"})."
                            },
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

/**
 * Uses system DownloadManager without broad storage permissions (Play Policy compliant).
 */
fun enqueueSafeDownload(
    context: Context,
    url: String,
    fileName: String,
    useSwahili: Boolean
) {
    val cleanName = fileName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
    runCatching {
        val req = DownloadManager.Request(Uri.parse(url))
            .addRequestHeader("User-Agent", MovieApiService.BROWSER_USER_AGENT)
            .setTitle(cleanName)
            .setDescription(if (useSwahili) "Inapakuliwa na YALLYMOVIES PLUS" else "Downloading with YALLYMOVIES PLUS")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, cleanName)
        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        dm.enqueue(req)
        Toast.makeText(
            context,
            if (useSwahili) "Inaanza kupakua: $cleanName" else "Download started: $cleanName",
            Toast.LENGTH_SHORT
        ).show()
    }.onFailure {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
    }
}
