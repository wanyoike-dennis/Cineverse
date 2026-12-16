package com.inventsolutions.cineverse.data.local.entity

import androidx.room.Entity
import androidx.room.Index

@Entity(
    tableName = "watched_tv_episodes",
    primaryKeys = ["tvShowId", "episodeId"],
    indices = [Index(value = ["tvShowId"])]
)
data class WatchedTvEpisodeEntity(
    val tvShowId: Int,
    val episodeId: Int,
    val seasonNumber: Int,
    val episodeNumber: Int,
    val watchedAt: Long
)
