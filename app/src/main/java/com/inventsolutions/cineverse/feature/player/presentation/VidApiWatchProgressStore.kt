package com.inventsolutions.cineverse.feature.player.presentation

import android.content.Context
import org.json.JSONObject

internal data class VidApiWatchProgress(
    val watchedSeconds: Long,
    val durationSeconds: Long
)

internal object VidApiWatchProgressStore {
    private const val PREFERENCES = "vidapi_watch_progress"

    fun read(context: Context, key: String): VidApiWatchProgress? {
        val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
        val watched = preferences.getLong("${key}_watched", 0L)
        val duration = preferences.getLong("${key}_duration", 0L)
        return if (watched > 0L && duration > 0L && watched < duration) {
            VidApiWatchProgress(watched, duration)
        } else {
            null
        }
    }

    fun saveEvent(context: Context, key: String, payload: String) {
        val data = runCatching { JSONObject(payload) }.getOrNull() ?: return
        val status = data.optString("player_status")
        val watched = data.optDouble("player_progress", 0.0).toLong().coerceAtLeast(0L)
        val duration = data.optDouble("player_duration", 0.0).toLong().coerceAtLeast(0L)
        val editor = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit()

        if (status == "completed" || (duration > 0L && watched >= duration)) {
            editor.remove("${key}_watched").remove("${key}_duration").apply()
            return
        }
        if (status in setOf("playing", "paused", "seeked") && duration > 0L) {
            editor.putLong("${key}_watched", watched)
                .putLong("${key}_duration", duration)
                .apply()
        }
    }
}
