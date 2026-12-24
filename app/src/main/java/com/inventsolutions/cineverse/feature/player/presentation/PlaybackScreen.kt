package com.inventsolutions.cineverse.feature.player.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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

private enum class PlayerPanel { NONE, AUDIO_SUBTITLES, STREAM }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaybackScreen(onBack: () -> Unit, viewModel: PlaybackViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    var isScrubbing by remember { mutableStateOf(false) }
    var scrubPosition by remember { mutableFloatStateOf(0f) }
    var showRemainingTime by remember { mutableStateOf(false) }
    var controlsLocked by remember { mutableStateOf(false) }
    var playbackSpeed by remember { mutableFloatStateOf(1f) }
    var fillVideo by remember { mutableStateOf(false) }
    var panel by remember { mutableStateOf(PlayerPanel.NONE) }
    var trackSnapshot by remember { mutableStateOf<Tracks?>(null) }
    var playerView by remember { mutableStateOf<PlayerView?>(null) }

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

    BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black)) {
        val landscape = maxWidth > maxHeight
        if (landscape) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { PlayerView(context).apply {
                    useController = false
                    resizeMode = if (fillVideo) AspectRatioFrameLayout.RESIZE_MODE_ZOOM else AspectRatioFrameLayout.RESIZE_MODE_FIT
                    player = viewModel.player; keepScreenOn = true; playerView = this
                } },
                update = { it.player = viewModel.player; it.resizeMode = if (fillVideo) AspectRatioFrameLayout.RESIZE_MODE_ZOOM else AspectRatioFrameLayout.RESIZE_MODE_FIT },
                onRelease = { it.player = null; it.keepScreenOn = false; playerView = null }
            )
            if (controlsLocked) UnlockControl(Modifier.align(Alignment.TopEnd)) { controlsLocked = false }
            else PlayerControlsOverlay(
                title = state.title, isPlaying = state.isPlaying, isBuffering = state.isBuffering,
                errorMessage = state.errorMessage, canRetry = state.canRetry, positionMs = state.positionMs,
                durationMs = state.durationMs, isScrubbing = isScrubbing, scrubPosition = scrubPosition,
                showRemainingTime = showRemainingTime, onBack = onBack, onPlay = viewModel::togglePlayback,
                onBack10 = { viewModel.seekBy(-10_000L) }, onForward10 = { viewModel.seekBy(10_000L) },
                onScrubStart = { isScrubbing = true; scrubPosition = state.positionMs.toFloat() },
                onScrubChange = { scrubPosition = it }, onScrubFinish = { viewModel.seekTo(scrubPosition.toLong()); isScrubbing = false },
                onToggleTime = { showRemainingTime = !showRemainingTime }, onAudio = { panel = PlayerPanel.AUDIO_SUBTITLES },
                onStream = { panel = PlayerPanel.STREAM }, onAspect = { fillVideo = !fillVideo },
                onLock = { controlsLocked = true }, isFill = fillVideo, onRetry = viewModel::retry
            )
        } else {
            Column(Modifier.fillMaxSize()) {
                Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f).background(Color.Black)) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { PlayerView(context).apply {
                            useController = false
                            resizeMode = if (fillVideo) AspectRatioFrameLayout.RESIZE_MODE_ZOOM else AspectRatioFrameLayout.RESIZE_MODE_FIT
                            player = viewModel.player; keepScreenOn = true; playerView = this
                        } },
                        update = { it.player = viewModel.player; it.resizeMode = if (fillVideo) AspectRatioFrameLayout.RESIZE_MODE_ZOOM else AspectRatioFrameLayout.RESIZE_MODE_FIT },
                        onRelease = { it.player = null; it.keepScreenOn = false; playerView = null }
                    )
                    if (controlsLocked) UnlockControl(Modifier.align(Alignment.TopEnd)) { controlsLocked = false }
                    else PlayerControlsOverlay(
                        title = state.title, isPlaying = state.isPlaying, isBuffering = state.isBuffering,
                        errorMessage = state.errorMessage, canRetry = state.canRetry, positionMs = state.positionMs,
                        durationMs = state.durationMs, isScrubbing = isScrubbing, scrubPosition = scrubPosition,
                        showRemainingTime = showRemainingTime, onBack = onBack, onPlay = viewModel::togglePlayback,
                        onBack10 = { viewModel.seekBy(-10_000L) }, onForward10 = { viewModel.seekBy(10_000L) },
                        onScrubStart = { isScrubbing = true; scrubPosition = state.positionMs.toFloat() },
                        onScrubChange = { scrubPosition = it }, onScrubFinish = { viewModel.seekTo(scrubPosition.toLong()); isScrubbing = false },
                        onToggleTime = { showRemainingTime = !showRemainingTime }, onAudio = { panel = PlayerPanel.AUDIO_SUBTITLES },
                        onStream = { panel = PlayerPanel.STREAM }, onAspect = { fillVideo = !fillVideo },
                        onLock = { controlsLocked = true }, isFill = fillVideo, onRetry = viewModel::retry
                    )
                }
                Column(
                    Modifier.fillMaxWidth().weight(1f)
                        .background(Color(0xFF0B0C10))
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "NOW PLAYING",
                            color = Color(0xFFE9DFC9),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = MaterialTheme.typography.labelSmall.letterSpacing * 1.25f
                        )
                        Text(
                            state.title.ifBlank { "Your video" },
                            color = Color.White,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "PLAYBACK OPTIONS",
                            color = Color(0xFF858A96),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = MaterialTheme.typography.labelSmall.letterSpacing
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = false,
                                onClick = { panel = PlayerPanel.AUDIO_SUBTITLES },
                                label = { Text("Audio & subtitles") },
                                colors = FilterChipDefaults.filterChipColors(
                                    labelColor = Color.White,
                                    selectedContainerColor = Color(0xFFE9DFC9),
                                    selectedLabelColor = Color(0xFF171511)
                                )
                            )
                            FilterChip(
                                selected = false,
                                onClick = { panel = PlayerPanel.STREAM },
                                label = { Text("Stream") },
                                colors = FilterChipDefaults.filterChipColors(labelColor = Color.White)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = playbackSpeed != 1f,
                                onClick = {
                                    playbackSpeed = if (playbackSpeed >= 2f) 1f else playbackSpeed + 0.25f
                                    viewModel.player.setPlaybackSpeed(playbackSpeed)
                                },
                                label = { Text("Speed  ${playbackSpeed}x") },
                                colors = FilterChipDefaults.filterChipColors(
                                    labelColor = Color.White,
                                    selectedContainerColor = Color(0xFFE9DFC9),
                                    selectedLabelColor = Color(0xFF171511)
                                )
                            )
                            FilterChip(
                                selected = fillVideo,
                                onClick = {
                                    fillVideo = !fillVideo
                                    playerView?.resizeMode = if (fillVideo) AspectRatioFrameLayout.RESIZE_MODE_ZOOM else AspectRatioFrameLayout.RESIZE_MODE_FIT
                                },
                                label = { Text(if (fillVideo) "Fill screen" else "Fit screen") },
                                colors = FilterChipDefaults.filterChipColors(
                                    labelColor = Color.White,
                                    selectedContainerColor = Color(0xFFE9DFC9),
                                    selectedLabelColor = Color(0xFF171511)
                                )
                            )
                        }
                    }
                    Text(
                        "Playback controls are available over the video. Rotate your phone for an immersive fullscreen view.",
                        color = Color(0xFF858A96),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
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
    onAudio: () -> Unit, onStream: () -> Unit, onAspect: () -> Unit, onLock: () -> Unit, isFill: Boolean,
    onRetry: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().background(Brush.verticalGradient(colorStops = arrayOf(
            0f to Color.Black.copy(alpha = 0.84f), 0.25f to Color.Transparent,
            0.62f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.9f)
        ))).padding(horizontal = 16.dp, vertical = 8.dp).statusBarsPadding().navigationBarsPadding(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, "Back", tint = Color.White) }
            Column(Modifier.weight(1f)) {
                Text(title.ifBlank { "Now playing" }, color = Color.White, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("CINEVERSE", color = Color.White.copy(alpha = 0.62f), style = MaterialTheme.typography.labelSmall)
            }
            TextButton(onClick = onStream) {
                Text("Settings", color = Color(0xFFE9DFC9), fontWeight = FontWeight.SemiBold)
            }
            TextButton(onClick = onLock) { Text("Lock", color = Color.White) }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (isBuffering && errorMessage == null) CircularProgressIndicator(Modifier.size(42.dp), color = Color(0xFFE9DFC9), strokeWidth = 3.dp)
            if (errorMessage != null) {
                Text("Playback unavailable", color = Color.White, fontWeight = FontWeight.Bold)
                Text(errorMessage, color = Color.White.copy(alpha = 0.78f), style = MaterialTheme.typography.bodySmall)
                if (canRetry) Button(onClick = onRetry) { Icon(Icons.Filled.Replay10, null); Text("Retry") }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(30.dp)) {
                    IconButton(onClick = onBack10, modifier = Modifier.size(56.dp)) {
                        Icon(Icons.Filled.Replay10, "Back 10 seconds", tint = Color.White, modifier = Modifier.size(36.dp))
                    }
                    Surface(onClick = onPlay, modifier = Modifier.size(82.dp), shape = CircleShape, color = Color.White.copy(alpha = 0.2f)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow, if (isPlaying) "Pause" else "Play", tint = Color.White, modifier = Modifier.size(58.dp))
                        }
                    }
                    IconButton(onClick = onForward10, modifier = Modifier.size(56.dp)) {
                        Icon(Icons.Filled.Forward10, "Forward 10 seconds", tint = Color.White, modifier = Modifier.size(36.dp))
                    }
                }
            }
        }
        if (errorMessage == null) {
            Column {
                val maxPosition = durationMs.coerceAtLeast(1L).toFloat()
                val shown = (if (isScrubbing) scrubPosition else positionMs.toFloat()).coerceIn(0f, maxPosition)
                if (isScrubbing) Text(formatPlaybackTime(shown.toLong()), color = Color(0xFFE9DFC9), modifier = Modifier.align(Alignment.CenterHorizontally), fontWeight = FontWeight.Bold)
                Slider(
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    value = shown,
                    onValueChange = { if (!isScrubbing) onScrubStart(); onScrubChange(it) },
                    onValueChangeFinished = onScrubFinish,
                    valueRange = 0f..maxPosition,
                    enabled = durationMs > 0L
                )
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(formatPlaybackTime(shown.toLong()), color = Color.White.copy(alpha = 0.88f), style = MaterialTheme.typography.labelSmall)
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = onToggleTime) {
                        val remaining = (durationMs - shown.toLong()).coerceAtLeast(0L)
                        Text(if (showRemainingTime) "-${formatPlaybackTime(remaining)}" else formatPlaybackTime(durationMs), color = Color.White.copy(alpha = 0.88f), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickPlayerAction(title: String, value: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(modifier.clickable(onClick = onClick), color = Color(0xFF1B1E27), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, color = Color(0xFF9DA2B0), style = MaterialTheme.typography.labelSmall)
            Text(value, color = Color.White, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun UnlockControl(modifier: Modifier = Modifier, onUnlock: () -> Unit) {
    Surface(onClick = onUnlock, modifier = modifier.padding(14.dp).statusBarsPadding(), color = Color.Black.copy(alpha = 0.7f), shape = CircleShape) {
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
