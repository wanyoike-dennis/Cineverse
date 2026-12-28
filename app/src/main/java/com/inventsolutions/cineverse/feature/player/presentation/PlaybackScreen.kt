package com.inventsolutions.cineverse.feature.player.presentation

import android.app.Activity
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.content.Context
import android.content.ContextWrapper
import android.media.AudioManager
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.CropFree
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.Tracks
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

private enum class PlayerPanel { NONE, AUDIO_SUBTITLES, STREAM, SPEED, ASPECT, VOLUME }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaybackScreen(onBack: () -> Unit, viewModel: PlaybackViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val activity = remember(context) { context.findActivity() }
    val originalRequestedOrientation = remember(activity) {
        activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
    }
    val hostView = LocalView.current
    var isScrubbing by remember { mutableStateOf(false) }
    var scrubPosition by remember { mutableFloatStateOf(0f) }
    var showRemainingTime by remember { mutableStateOf(false) }
    var controlsLocked by remember { mutableStateOf(false) }
    var controlsVisible by remember { mutableStateOf(true) }
    var playbackSpeed by remember { mutableFloatStateOf(1f) }
    var fillVideo by remember { mutableStateOf(false) }
    var panel by remember { mutableStateOf(PlayerPanel.NONE) }
    val audioManager = remember(context) { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val maxVolume = remember(audioManager) { audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1).toFloat() }
    var volumeLevel by remember(audioManager) { mutableFloatStateOf(audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat()) }
    var trackSnapshot by remember { mutableStateOf<Tracks?>(null) }
    var playerView by remember { mutableStateOf<PlayerView?>(null) }

    DisposableEffect(activity) {
        onDispose { activity?.requestedOrientation = originalRequestedOrientation }
    }

    DisposableEffect(hostView) {
        val window = (context.findActivity())?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, hostView) }
        controller?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller?.hide(WindowInsetsCompat.Type.systemBars())
        onDispose { controller?.show(WindowInsetsCompat.Type.systemBars()) }
    }

    DisposableEffect(viewModel.player, lifecycleOwner) {
        var resumeOnForeground = false
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> { resumeOnForeground = viewModel.player.isPlaying; viewModel.player.pause() }
                Lifecycle.Event.ON_START -> if (resumeOnForeground) { viewModel.player.play(); resumeOnForeground = false }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    DisposableEffect(viewModel.player) {
        val listener = object : Player.Listener {
            override fun onTracksChanged(tracks: Tracks) { trackSnapshot = tracks }
        }
        viewModel.player.addListener(listener)
        trackSnapshot = viewModel.player.currentTracks
        onDispose { viewModel.player.removeListener(listener) }
    }
    LaunchedEffect(viewModel) {
        while (isActive) { viewModel.refreshProgress(); delay(400L) }
    }
    LaunchedEffect(state.isPlaying, controlsVisible, panel, controlsLocked) {
        if (state.isPlaying && controlsVisible && panel == PlayerPanel.NONE && !controlsLocked) {
            delay(3_000L)
            controlsVisible = false
        }
    }

    val audioLanguages = remember(trackSnapshot) {
        trackSnapshot?.groups.orEmpty().filter { it.type == C.TRACK_TYPE_AUDIO }
            .flatMap { group -> (0 until group.length).mapNotNull { group.getTrackFormat(it).language?.takeIf { it.isNotBlank() && it != "und" } } }.distinct()
    }
    val subtitleLanguages = remember(trackSnapshot) {
        trackSnapshot?.groups.orEmpty().filter { it.type == C.TRACK_TYPE_TEXT }
            .flatMap { group -> (0 until group.length).mapNotNull { group.getTrackFormat(it).language?.takeIf { it.isNotBlank() && it != "und" } } }.distinct()
    }
    val currentSubtitle = remember(trackSnapshot) {
        trackSnapshot?.groups.orEmpty().filter { it.type == C.TRACK_TYPE_TEXT }
            .flatMap { group -> (0 until group.length).filter { group.isTrackSelected(it) }.mapNotNull { group.getTrackFormat(it).language } }.firstOrNull()
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { PlayerView(context).apply {
                useController = false
                resizeMode = if (fillVideo) AspectRatioFrameLayout.RESIZE_MODE_ZOOM else AspectRatioFrameLayout.RESIZE_MODE_FIT
                player = viewModel.player
                keepScreenOn = true
                playerView = this
            } },
            update = {
                it.player = viewModel.player
                it.resizeMode = if (fillVideo) AspectRatioFrameLayout.RESIZE_MODE_ZOOM else AspectRatioFrameLayout.RESIZE_MODE_FIT
            },
            onRelease = {
                it.player = null
                it.keepScreenOn = false
                playerView = null
            }
        )

        Box(
            Modifier.fillMaxSize().clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { controlsVisible = true }
        )

        if (controlsVisible) {
            if (controlsLocked) {
                UnlockControl(Modifier.align(Alignment.TopEnd)) { controlsLocked = false; controlsVisible = true }
            } else {
                PlayerControlsOverlay(
                    title = state.title,
                    isPlaying = state.isPlaying,
                    isBuffering = state.isBuffering,
                    errorMessage = state.errorMessage,
                    canRetry = state.canRetry,
                    positionMs = state.positionMs,
                    durationMs = state.durationMs,
                    isScrubbing = isScrubbing,
                    scrubPosition = scrubPosition,
                    showRemainingTime = showRemainingTime,
                    onBack = onBack,
                    onPlay = viewModel::togglePlayback,
                    onBack10 = { viewModel.seekBy(-10_000L) },
                    onForward10 = { viewModel.seekBy(10_000L) },
                    onScrubStart = { isScrubbing = true; scrubPosition = state.positionMs.toFloat() },
                    onScrubChange = { scrubPosition = it },
                    onScrubFinish = { viewModel.seekTo(scrubPosition.toLong()); isScrubbing = false },
                    onToggleTime = { showRemainingTime = !showRemainingTime },
                    onAudio = { panel = PlayerPanel.AUDIO_SUBTITLES },
                    onStream = { panel = PlayerPanel.STREAM },
                    onLock = { controlsLocked = true },
                    onRetry = viewModel::retry,
                    onSpeed = { panel = PlayerPanel.SPEED },
                    onAspect = { panel = PlayerPanel.ASPECT },
                    onVolume = { volumeLevel = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat(); panel = PlayerPanel.VOLUME },
                    onRotate = {
                        activity?.requestedOrientation = if (configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
                            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                        } else {
                            ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                        }
                    },
                    isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
                )
            }
        }
    }

    if (panel == PlayerPanel.AUDIO_SUBTITLES) {
        ModalBottomSheet(
            onDismissRequest = { panel = PlayerPanel.NONE },
            containerColor = Color(0xFF191B22)
        ) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Audio", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Choose an available audio language.", color = Color(0xFF9DA2B0), style = MaterialTheme.typography.bodySmall)
                if (audioLanguages.isEmpty()) {
                    Text("Audio track selection is managed by the stream.", color = Color.White.copy(alpha = 0.7f))
                } else {
                    audioLanguages.forEach { language ->
                        TextButton(onClick = {
                            viewModel.player.trackSelectionParameters =
                                viewModel.player.trackSelectionParameters.buildUpon().setPreferredAudioLanguage(language).build()
                        }) { Text(language.uppercase(), color = Color.White) }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("Subtitles", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                TextButton(onClick = {
                    viewModel.player.trackSelectionParameters =
                        viewModel.player.trackSelectionParameters.buildUpon().setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true).build()
                }) { Text("Off", color = if (currentSubtitle == null) Color(0xFFE9DFC9) else Color.White) }
                subtitleLanguages.forEach { language ->
                    TextButton(onClick = {
                        viewModel.player.trackSelectionParameters =
                            viewModel.player.trackSelectionParameters.buildUpon()
                                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                                .setPreferredTextLanguage(language).build()
                    }) { Text(language.uppercase(), color = if (currentSubtitle == language) Color(0xFFE9DFC9) else Color.White) }
                }
                if (subtitleLanguages.isEmpty()) {
                    Text("No selectable subtitle tracks in this stream.", color = Color.White.copy(alpha = 0.7f))
                }
                TextButton(onClick = { panel = PlayerPanel.NONE }) { Text("Done", color = Color(0xFFE9DFC9)) }
            }
        }
    }

    if (panel == PlayerPanel.SPEED || panel == PlayerPanel.ASPECT || panel == PlayerPanel.VOLUME) {
        ModalBottomSheet(onDismissRequest = { panel = PlayerPanel.NONE }, containerColor = Color(0xFF191B22)) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                if (panel == PlayerPanel.SPEED) {
                    Text("Playback speed", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(0.5f, 0.75f, 1f, 1.25f, 1.5f, 1.75f, 2f).forEach { speed ->
                            FilterChip(selected = playbackSpeed == speed, onClick = { playbackSpeed = speed; viewModel.player.setPlaybackSpeed(speed) }, label = { Text("${speed}x") })
                        }
                    }
                } else if (panel == PlayerPanel.ASPECT) {
                    Text("Aspect ratio", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = !fillVideo, onClick = { fillVideo = false; playerView?.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT }, label = { Text("Fit") })
                        FilterChip(selected = fillVideo, onClick = { fillVideo = true; playerView?.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM }, label = { Text("Fill") })
                    }
                } else {
                    Text("Volume", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Slider(
                        value = volumeLevel,
                        onValueChange = {
                            volumeLevel = it
                            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, it.toInt(), 0)
                        },
                        valueRange = 0f..maxVolume
                    )
                    Text("${(volumeLevel / maxVolume * 100).toInt()}%", color = Color(0xFF9DA2B0), style = MaterialTheme.typography.labelMedium)
                }
                TextButton(onClick = { panel = PlayerPanel.NONE }) { Text("Done", color = Color(0xFFE9DFC9)) }
            }
        }
    }

    if (panel == PlayerPanel.STREAM) {
        ModalBottomSheet(
            onDismissRequest = { panel = PlayerPanel.NONE },
            containerColor = Color(0xFF191B22)
        ) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Playback settings", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("STREAM", color = Color(0xFFE9DFC9), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                Text(
                    "Playing from the stream supplied by Cineverse. Additional licensed sources and quality options will appear here when available.",
                    color = Color.White.copy(alpha = 0.72f), style = MaterialTheme.typography.bodySmall
                )
                HorizontalDivider(color = Color.White.copy(alpha = 0.10f))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Audio & subtitles", color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text("Choose language and captions", color = Color(0xFF9DA2B0), style = MaterialTheme.typography.bodySmall)
                    }
                    TextButton(onClick = { panel = PlayerPanel.AUDIO_SUBTITLES }) {
                        Text("Open", color = Color(0xFFE9DFC9))
                    }
                }
                Text("PLAYBACK SPEED", color = Color(0xFF9DA2B0), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(1f, 1.25f, 1.5f, 1.75f, 2f).forEach { speed ->
                        FilterChip(
                            selected = playbackSpeed == speed,
                            onClick = { playbackSpeed = speed; viewModel.player.setPlaybackSpeed(speed) },
                            label = { Text("${speed}x") }
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("SCREEN FIT", color = Color(0xFF9DA2B0), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !fillVideo,
                            onClick = { fillVideo = false; playerView?.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT },
                            label = { Text("Fit") }
                        )
                        FilterChip(
                            selected = fillVideo,
                            onClick = { fillVideo = true; playerView?.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM },
                            label = { Text("Fill") }
                        )
                    }
                }
                TextButton(onClick = { panel = PlayerPanel.NONE }) { Text("Done", color = Color(0xFFE9DFC9)) }
            }
        }
    }
}

@Composable
private fun PlayerControlsOverlay(
    title: String, isPlaying: Boolean, isBuffering: Boolean, errorMessage: String?, canRetry: Boolean,
    positionMs: Long, durationMs: Long, isScrubbing: Boolean, scrubPosition: Float, showRemainingTime: Boolean,
    onBack: () -> Unit, onPlay: () -> Unit, onBack10: () -> Unit, onForward10: () -> Unit,
    onScrubStart: () -> Unit, onScrubChange: (Float) -> Unit, onScrubFinish: () -> Unit, onToggleTime: () -> Unit,
    onAudio: () -> Unit, onStream: () -> Unit, onLock: () -> Unit, onRetry: () -> Unit,
    onSpeed: () -> Unit, onAspect: () -> Unit, onVolume: () -> Unit,
    onRotate: () -> Unit, isLandscape: Boolean
) {
    BoxWithConstraints(
        Modifier.fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0f to Color.Black.copy(alpha = 0.84f),
                        0.18f to Color.Black.copy(alpha = 0.34f),
                        0.42f to Color.Transparent,
                        0.68f to Color.Transparent,
                        1f to Color.Black.copy(alpha = 0.92f)
                    )
                )
            )
            .padding(horizontal = if (isLandscape) 36.dp else 20.dp, vertical = if (isLandscape) 22.dp else 16.dp)
    ) {
        Row(
            Modifier.align(Alignment.TopStart).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onBack,
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.38f)
            ) {
                Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
            }
            Column(Modifier.weight(1f).padding(start = 14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    title.ifBlank { "Now playing" },
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "CINEVERSE",
                    color = Color.White.copy(alpha = 0.58f),
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.8f.sp
                )
            }
            Surface(
                onClick = onLock,
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.38f)
            ) {
                Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Lock, contentDescription = "Lock controls", tint = Color.White, modifier = Modifier.size(19.dp))
                }
            }
        }

        if (errorMessage != null) {
            Surface(
                modifier = Modifier.align(Alignment.Center).widthIn(max = 380.dp),
                shape = RoundedCornerShape(20.dp),
                color = Color(0xE6121720),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
            ) {
                Column(
                    Modifier.padding(horizontal = 28.dp, vertical = 26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Playback unavailable", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(errorMessage, color = Color.White.copy(alpha = 0.76f), style = MaterialTheme.typography.bodyMedium)
                    Button(onClick = onRetry, enabled = canRetry) {
                        Icon(Icons.Filled.Replay10, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Try again")
                    }
                }
            }
        } else {
            Row(
                Modifier.align(Alignment.Center),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (isLandscape) 54.dp else 34.dp)
            ) {
                Surface(
                    onClick = onBack10,
                    modifier = Modifier.size(if (isLandscape) 58.dp else 52.dp),
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.30f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Replay10, contentDescription = "Back 10 seconds", tint = Color.White, modifier = Modifier.size(30.dp))
                    }
                }
                Surface(
                    onClick = onPlay,
                    modifier = Modifier.size(if (isLandscape) 76.dp else 68.dp),
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.96f),
                    shadowElevation = 16.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isBuffering) {
                            CircularProgressIndicator(Modifier.size(30.dp), color = Color(0xFF10141C), strokeWidth = 2.5.dp)
                        } else {
                            Icon(
                                if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                tint = Color(0xFF10141C),
                                modifier = Modifier.size(42.dp)
                            )
                        }
                    }
                }
                Surface(
                    onClick = onForward10,
                    modifier = Modifier.size(if (isLandscape) 58.dp else 52.dp),
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.30f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Forward10, contentDescription = "Forward 10 seconds", tint = Color.White, modifier = Modifier.size(30.dp))
                    }
                }
            }
        }

        if (errorMessage == null) {
            if (isLandscape) {
                Row(
                    Modifier.align(Alignment.BottomCenter)
                        .widthIn(max = 1_200.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    PlaybackTimeline(
                        modifier = Modifier.weight(1.35f),
                        positionMs = positionMs,
                        durationMs = durationMs,
                        isScrubbing = isScrubbing,
                        scrubPosition = scrubPosition,
                        showRemainingTime = showRemainingTime,
                        onScrubStart = onScrubStart,
                        onScrubChange = onScrubChange,
                        onScrubFinish = onScrubFinish,
                        onToggleTime = onToggleTime,
                        compact = true
                    )
                    Column(
                        Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            QuickRailItem(Icons.Filled.ClosedCaption, "Audio", onAudio, compact = true)
                            QuickRailItem(Icons.Filled.MoreHoriz, "More", onStream, compact = true)
                            QuickRailItem(Icons.Filled.Speed, "Speed", onSpeed, compact = true)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            QuickRailItem(Icons.Filled.CropFree, "Fit", onAspect, compact = true)
                            QuickRailItem(Icons.Filled.VolumeUp, "Volume", onVolume, compact = true)
                            QuickRailItem(Icons.Filled.ScreenRotation, "Portrait", onRotate, compact = true)
                        }
                    }
                }
            } else {
                Column(
                    Modifier.align(Alignment.BottomCenter)
                        .widthIn(max = 620.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    PlaybackTimeline(
                        positionMs = positionMs,
                        durationMs = durationMs,
                        isScrubbing = isScrubbing,
                        scrubPosition = scrubPosition,
                        showRemainingTime = showRemainingTime,
                        onScrubStart = onScrubStart,
                        onScrubChange = onScrubChange,
                        onScrubFinish = onScrubFinish,
                        onToggleTime = onToggleTime
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        QuickRailItem(Icons.Filled.ClosedCaption, "Audio", onAudio)
                        QuickRailItem(Icons.Filled.MoreHoriz, "More", onStream)
                        QuickRailItem(Icons.Filled.Speed, "Speed", onSpeed)
                        QuickRailItem(Icons.Filled.CropFree, "Fit", onAspect)
                        QuickRailItem(Icons.Filled.VolumeUp, "Volume", onVolume)
                        QuickRailItem(Icons.Filled.ScreenRotation, "Rotate", onRotate)
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaybackTimeline(
    modifier: Modifier = Modifier,
    positionMs: Long,
    durationMs: Long,
    isScrubbing: Boolean,
    scrubPosition: Float,
    showRemainingTime: Boolean,
    onScrubStart: () -> Unit,
    onScrubChange: (Float) -> Unit,
    onScrubFinish: () -> Unit,
    onToggleTime: () -> Unit,
    compact: Boolean = false
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(if (compact) 1.dp else 3.dp)
    ) {
        val maxPosition = durationMs.coerceAtLeast(1L).toFloat()
        val shown = (if (isScrubbing) scrubPosition else positionMs.toFloat()).coerceIn(0f, maxPosition)
        Slider(
            modifier = Modifier.fillMaxWidth().height(if (compact) 22.dp else 24.dp),
            value = shown,
            onValueChange = {
                if (!isScrubbing) onScrubStart()
                onScrubChange(it)
            },
            onValueChangeFinished = onScrubFinish,
            valueRange = 0f..maxPosition,
            enabled = durationMs > 0L,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = Color(0xFFE8E2D5),
                inactiveTrackColor = Color.White.copy(alpha = 0.32f),
                activeTickColor = Color.Transparent,
                inactiveTickColor = Color.Transparent
            )
        )
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                formatPlaybackTime(shown.toLong()),
                color = Color.White,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.weight(1f))
            TextButton(
                onClick = onToggleTime,
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
            ) {
                val remaining = (durationMs - shown.toLong()).coerceAtLeast(0L)
                Text(
                    if (showRemainingTime) "-${formatPlaybackTime(remaining)}" else formatPlaybackTime(durationMs),
                    color = Color.White.copy(alpha = 0.86f),
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@Composable
private fun QuickRailItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    compact: Boolean = false
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.widthIn(min = if (compact) 44.dp else 48.dp).height(if (compact) 46.dp else 54.dp),
        color = Color.Transparent,
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            Modifier.padding(horizontal = if (compact) 3.dp else 5.dp, vertical = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = Color.White.copy(alpha = 0.92f), modifier = Modifier.size(if (compact) 18.dp else 20.dp))
            Spacer(Modifier.height(if (compact) 2.dp else 4.dp))
            Text(
                label,
                color = Color.White.copy(alpha = 0.72f),
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1
            )
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
private fun UnlockControl(modifier: Modifier = Modifier, onUnlock: () -> Unit) {
    Surface(onClick = onUnlock, modifier = modifier.padding(14.dp), color = Color.Black.copy(alpha = 0.7f), shape = CircleShape) {
        Text("Unlock controls", color = Color.White, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
    }
}

internal fun formatPlaybackTime(timeMs: Long): String {
    val seconds = timeMs.coerceAtLeast(0L) / 1_000L
    val hours = seconds / 3_600L
    val minutes = (seconds % 3_600L) / 60L
    val remainder = seconds % 60L
    return if (hours > 0L) "%d:%02d:%02d".format(hours, minutes, remainder) else "%d:%02d".format(minutes, remainder)
}
