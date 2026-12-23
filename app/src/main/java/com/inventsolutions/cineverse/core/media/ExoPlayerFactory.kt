package com.inventsolutions.cineverse.core.media

import android.content.Context
import androidx.media3.exoplayer.ExoPlayer
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Creates ExoPlayer instances for playback screens.
 *
 * The factory is application-scoped, but each returned player is owned by its caller.
 * A screen or playback component must release its player when its playback lifecycle ends.
 * Keeping player instances out of the singleton scope prevents unrelated screens from
 * accidentally sharing playback state.
 */
@Singleton
class ExoPlayerFactory @Inject constructor(
    @ApplicationContext private val context: Context
) {

    /**
     * Creates a new ExoPlayer using the application context.
     *
     * Call from the main thread, and pair every created instance with [ExoPlayer.release].
     */
    fun create(): ExoPlayer =
        ExoPlayer.Builder(context.applicationContext).build()
}
