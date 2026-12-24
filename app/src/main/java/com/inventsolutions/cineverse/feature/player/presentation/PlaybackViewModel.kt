package com.inventsolutions.cineverse.feature.player.presentation

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.inventsolutions.cineverse.core.media.ExoPlayerFactory
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class PlaybackUiState(
    val title: String = "",
    val isBuffering: Boolean = true,
    val isPlaying: Boolean = false,
    val durationMs: Long = 0L,
    val positionMs: Long = 0L,
    val canRetry: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class PlaybackViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    playerFactory: ExoPlayerFactory
) : ViewModel() {

    private val mediaUrl = savedStateHandle.get<String>("mediaUrl").orEmpty()
    private val _uiState = MutableStateFlow(
        PlaybackUiState(title = savedStateHandle.get<String>("title").orEmpty())
    )
    val uiState = _uiState.asStateFlow()

    val player: ExoPlayer = playerFactory.create()

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _uiState.update { it.copy(isPlaying = isPlaying) }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            _uiState.update {
                it.copy(
                    isBuffering = playbackState == Player.STATE_BUFFERING,
                    durationMs = player.duration.takeIf { duration -> duration > 0L } ?: 0L
                )
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            val causeMessage = error.cause?.localizedMessage
                ?.takeIf { it.isNotBlank() && !it.equals("Source error", ignoreCase = true) }
            _uiState.update {
                it.copy(
                    isBuffering = false,
                    errorMessage = causeMessage
                        ?: "Couldn't load this video. Check your connection or try another stream."
                )
            }
        }
    }

    init {
        player.addListener(playerListener)
        val parsedUri = runCatching { Uri.parse(mediaUrl) }.getOrNull()
        if (parsedUri == null || parsedUri.scheme !in setOf("http", "https") || parsedUri.host.isNullOrBlank()) {
            _uiState.update {
                it.copy(
                    isBuffering = false,
                    errorMessage = "A valid HTTP or HTTPS video stream URL is required."
                )
            }
        } else {
            _uiState.update { it.copy(canRetry = true) }
            player.setMediaItem(MediaItem.fromUri(parsedUri))
            val resumePosition = savedStateHandle.get<Long>("resumePositionMs") ?: 0L
            if (resumePosition > 0L) player.seekTo(resumePosition)
            player.prepare()
            player.playWhenReady = true
        }
    }

    fun refreshProgress() {
        val duration = player.duration.takeIf { it > 0L } ?: 0L
        val currentPosition = player.currentPosition.coerceAtLeast(0L)
        savedStateHandle["resumePositionMs"] = currentPosition
        _uiState.update {
            it.copy(
                positionMs = currentPosition,
                durationMs = duration,
                isPlaying = player.isPlaying
            )
        }
    }

    fun togglePlayback() {
        if (player.isPlaying) {
            player.pause()
        } else {
            if (player.playbackState == Player.STATE_ENDED) player.seekTo(0L)
            player.play()
        }
    }

    fun seekTo(positionMs: Long) {
        player.seekTo(positionMs.coerceAtLeast(0L))
        savedStateHandle["resumePositionMs"] = positionMs.coerceAtLeast(0L)
        refreshProgress()
    }

    fun seekBy(offsetMs: Long) {
        val upperBound = player.duration.takeIf { it > 0L } ?: Long.MAX_VALUE
        seekTo((player.currentPosition + offsetMs).coerceIn(0L, upperBound))
    }

    fun retry() {
        _uiState.update { it.copy(errorMessage = null, isBuffering = true) }
        player.seekTo(savedStateHandle.get<Long>("resumePositionMs") ?: 0L)
        player.prepare()
        player.play()
    }

    override fun onCleared() {
        player.removeListener(playerListener)
        player.release()
        super.onCleared()
    }
}
