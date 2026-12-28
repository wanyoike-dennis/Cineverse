package com.inventsolutions.cineverse.feature.player.presentation

import com.inventsolutions.cineverse.data.local.dao.PlaybackProgressDao
import com.inventsolutions.cineverse.data.local.entity.PlaybackProgressEntity
import org.json.JSONObject

internal object VidApiWatchProgressStore {
    suspend fun read(
        dao: PlaybackProgressDao,
        key: String
    ): PlaybackProgressEntity? = dao.getProgress(key)?.takeUnless { it.isCompleted }

    fun parseEvent(
        key: String,
        tmdbId: Int,
        mediaType: String,
        season: Int?,
        episode: Int?,
        payload: String
    ): PlaybackProgressEntity? {
        val data = runCatching { JSONObject(payload) }.getOrNull() ?: return null
        val status = data.optString("player_status")
        val watched = data.optDouble("player_progress", 0.0).toLong().coerceAtLeast(0L)
        val duration = data.optDouble("player_duration", 0.0).toLong().coerceAtLeast(0L)
        if (status !in setOf("playing", "paused", "seeked", "completed") || duration <= 0L) return null

        val completed = status == "completed" || watched >= duration
        return PlaybackProgressEntity(
            progressKey = key,
            tmdbId = tmdbId,
            mediaType = mediaType,
            seasonNumber = season,
            episodeNumber = episode,
            watchedSeconds = if (completed) duration else watched,
            durationSeconds = duration,
            updatedAt = System.currentTimeMillis(),
            isCompleted = completed
        )
    }

    suspend fun saveEvent(
        dao: PlaybackProgressDao,
        key: String,
        tmdbId: Int,
        mediaType: String,
        season: Int?,
        episode: Int?,
        payload: String
    ) {
        val progress = parseEvent(key, tmdbId, mediaType, season, episode, payload)
        if (progress != null) {
            dao.saveProgress(progress)
        }
    }
}
