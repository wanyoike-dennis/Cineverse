package com.inventsolutions.cineverse.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_movie_details")
data class CachedMovieDetailsEntity(
    @PrimaryKey val movieId: Int,
    val detailsJson: String,
    val cachedAt: Long
)
