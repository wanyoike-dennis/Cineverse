package com.inventsolutions.cineverse.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "playback_progress",
    indices = [Index(value = ["tmdbId", "mediaType", "seasonNumber", "episodeNumber"], unique = true)]
)
data class PlaybackProgressEntity(
    @PrimaryKey val progressKey: String,
    val tmdbId: Int,
    val mediaType: String,
    val seasonNumber: Int?,
    val episodeNumber: Int?,
    val watchedSeconds: Long,
    val durationSeconds: Long,
    val updatedAt: Long,
    val isCompleted: Boolean
)
