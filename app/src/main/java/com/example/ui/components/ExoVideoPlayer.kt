package com.example.ui.components

import android.content.Context
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.FrameLayout
import com.example.R
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.PlayerView
import com.example.data.util.PlayerManager
import com.example.ui.theme.LiveBadgeRed
import com.example.ui.theme.RedPrimary
import com.example.ui.theme.TranslucentGlass
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(UnstableApi::class)
@Composable
fun ExoVideoPlayer(
    streamUrl: String,
    channelName: String,
    isLive: Boolean,
    modifier: Modifier = Modifier,
    autoPlay: Boolean = true,
    isFullscreen: Boolean = false,
    onToggleFullscreen: (() -> Unit)? = null,
    onPreviousChannel: (() -> Unit)? = null,
    onNextChannel: (() -> Unit)? = null,
    onBackClick: (() -> Unit)? = null,
    qualityPreference: String = "Auto",
    exoPlayerParam: Player? = null
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Retrieve singleton player from PlayerManager if not provided explicitly
    val activePlayer = exoPlayerParam ?: remember(context) { PlayerManager.getPlayer(context) }

    var isPlaying by remember { mutableStateOf(autoPlay) }
    var isLoading by remember { mutableStateOf(true) }
    var hasError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var playerStatusText by remember { mutableStateOf("Loading...") }
    var isMuted by remember { mutableStateOf(false) }
    var showControls by remember { mutableStateOf(true) }
    var showQualityDialog by remember { mutableStateOf(false) }
    var currentQuality by remember { mutableStateOf(qualityPreference) }

    // Controls autohide timer
    LaunchedEffect(showControls, isPlaying) {
        if (showControls && isPlaying) {
            delay(4000)
            showControls = false
        }
    }

    var currentStreamUrl by remember(streamUrl) { mutableStateOf(streamUrl) }
    var isUsingFallback by remember(streamUrl) { mutableStateOf(false) }

    // Reset stream state when property streamUrl changes
    LaunchedEffect(streamUrl) {
        currentStreamUrl = streamUrl
        isUsingFallback = false
    }

    // Prepare and load stream asynchronously on Dispatchers.IO
    LaunchedEffect(currentStreamUrl) {
        isLoading = true
        hasError = false
        playerStatusText = "Loading..."
        PlayerManager.prepareAndPlay(context, currentStreamUrl, autoPlay)
    }

    // Attach listener to active player
    DisposableEffect(activePlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_BUFFERING -> {
                        isLoading = true
                        hasError = false
                        playerStatusText = "Buffering"
                    }
                    Player.STATE_READY -> {
                        isLoading = false
                        hasError = false
                        playerStatusText = if (activePlayer.isPlaying) "Playing" else "Paused"
                    }
                    Player.STATE_ENDED -> {
                        isLoading = false
                        isPlaying = false
                        playerStatusText = "Paused"
                    }
                    Player.STATE_IDLE -> {
                        if (!hasError) {
                            playerStatusText = "Loading..."
                        }
                    }
                }
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
                if (!hasError && !isLoading) {
                    playerStatusText = if (playing) "Playing" else "Paused"
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                val causeMsg = error.cause?.message ?: error.message ?: "Network or source unavailable"
                val isTimeoutOrNetwork = error.cause is java.net.UnknownHostException || 
                                       error.cause is java.net.SocketTimeoutException ||
                                       causeMsg.contains("UnknownHostException", ignoreCase = true) ||
                                       causeMsg.contains("no network", ignoreCase = true) ||
                                       causeMsg.contains("timeout", ignoreCase = true)

                // If primary stream failed with network/timeout error, switch to backup stream automatically
                if (!isUsingFallback && currentStreamUrl != com.example.data.sample.SampleChannels.SAMPLE_HLS_BD_1) {
                    isUsingFallback = true
                    isLoading = true
                    hasError = false
                    playerStatusText = "Stream timed out (4s). Switching to Backup Stream..."
                    currentStreamUrl = com.example.data.sample.SampleChannels.SAMPLE_HLS_BD_1
                    return
                }

                isLoading = false
                hasError = true
                val codeName = error.errorCodeName
                playerStatusText = "Stream unavailable"
                errorMessage = if (isTimeoutOrNetwork) {
                    "Connection timed out (4s). Stream is unreachable or offline."
                } else {
                    "Playback error: $causeMsg [$codeName]"
                }
            }
        }
        activePlayer.addListener(listener)

        onDispose {
            activePlayer.removeListener(listener)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.Black)
            .testTag("player_container")
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                showControls = !showControls
            }
    ) {
        // ExoPlayer AndroidView using TextureView
        AndroidView(
            factory = { ctx ->
                (LayoutInflater.from(ctx).inflate(R.layout.player_view_texture, null, false) as PlayerView).apply {
                    player = activePlayer
                    keepScreenOn = true
                }
            },
            update = { playerView ->
                if (playerView.player != activePlayer) {
                    playerView.player = activePlayer
                }
            },
            onRelease = { playerView ->
                playerView.player = null
            },
            modifier = Modifier
                .fillMaxSize()
                .testTag("player_view")
        )

        // Loading Spinner
        if (isLoading && !hasError) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(
                        color = RedPrimary,
                        strokeWidth = 3.dp,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("player_loading_indicator")
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = playerStatusText,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Error Screen Overlay
        if (hasError) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0F172A))
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        color = RedPrimary.copy(alpha = 0.15f),
                        shape = CircleShape,
                        modifier = Modifier.size(56.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.SignalCellularOff,
                                contentDescription = "Error",
                                tint = RedPrimary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Stream Unavailable",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = errorMessage,
                        color = Color.LightGray,
                        fontSize = 12.sp,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                hasError = false
                                isLoading = true
                                playerStatusText = "Loading..."
                                coroutineScope.launch {
                                    PlayerManager.prepareAndPlay(context, currentStreamUrl, autoPlay)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RedPrimary),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.testTag("retry_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Retry",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Retry Stream", fontSize = 13.sp)
                        }

                        if (!isUsingFallback) {
                            OutlinedButton(
                                onClick = {
                                    isUsingFallback = true
                                    currentStreamUrl = com.example.data.sample.SampleChannels.SAMPLE_HLS_BD_1
                                },
                                shape = RoundedCornerShape(20.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                            ) {
                                Text("Switch Stream", fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }

        // Custom Floating Controls Overlay
        AnimatedVisibility(
            visible = showControls && !hasError,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f))
            ) {
                // Top Action Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (onBackClick != null || isFullscreen) {
                            IconButton(
                                onClick = {
                                    if (isFullscreen && onToggleFullscreen != null) {
                                        onToggleFullscreen()
                                    } else onBackClick?.invoke()
                                },
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(TranslucentGlass)
                                    .testTag("player_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                        }

                        Text(
                            text = channelName,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isLive) {
                            Surface(
                                color = LiveBadgeRed,
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(Color.White)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "LIVE",
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // Quality Selector Button
                        IconButton(
                            onClick = { showQualityDialog = true },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(TranslucentGlass)
                                .testTag("quality_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.HighQuality,
                                contentDescription = "Quality",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Mute/Unmute Button
                        IconButton(
                            onClick = {
                                isMuted = !isMuted
                                activePlayer.volume = if (isMuted) 0f else 1f
                            },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(TranslucentGlass)
                                .testTag("mute_button")
                        ) {
                            Icon(
                                imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = if (isMuted) "Unmute" else "Mute",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Center Playback Controls
                Row(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onPreviousChannel != null) {
                        IconButton(
                            onClick = onPreviousChannel,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(TranslucentGlass)
                                .testTag("prev_channel_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.SkipPrevious,
                                contentDescription = "Previous Channel",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }

                    // Main Play/Pause Button
                    IconButton(
                        onClick = {
                            if (isPlaying) {
                                activePlayer.pause()
                            } else {
                                activePlayer.play()
                            }
                        },
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(RedPrimary)
                            .testTag("play_pause_button")
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    if (onNextChannel != null) {
                        IconButton(
                            onClick = onNextChannel,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(TranslucentGlass)
                                .testTag("next_channel_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.SkipNext,
                                contentDescription = "Next Channel",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }

                    // Reload Button
                    IconButton(
                        onClick = {
                            coroutineScope.launch {
                                PlayerManager.prepareAndPlay(context, currentStreamUrl, autoPlay)
                            }
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(TranslucentGlass)
                            .testTag("reload_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reload Stream",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                // Bottom Controls Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isUsingFallback) "Backup Stream (720p HD)" else "Live Stream ($currentQuality)",
                        color = Color.LightGray,
                        fontSize = 11.sp
                    )

                    if (onToggleFullscreen != null) {
                        IconButton(
                            onClick = onToggleFullscreen,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(TranslucentGlass)
                                .testTag("fullscreen_button")
                        ) {
                            Icon(
                                imageVector = if (isFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                                contentDescription = if (isFullscreen) "Exit Fullscreen" else "Fullscreen",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // Quality Selection Dialog
    if (showQualityDialog) {
        AlertDialog(
            onDismissRequest = { showQualityDialog = false },
            title = { Text("Video Quality", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    listOf("Auto", "1080p Full HD", "720p HD", "480p SD", "360p Low").forEach { quality ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    currentQuality = quality
                                    showQualityDialog = false
                                }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = (currentQuality == quality),
                                onClick = {
                                    currentQuality = quality
                                    showQualityDialog = false
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = quality, fontSize = 14.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showQualityDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}
