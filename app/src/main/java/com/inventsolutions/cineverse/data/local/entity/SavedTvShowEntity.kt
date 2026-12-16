package com.inventsolutions.cineverse.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_tv_shows")
data class SavedTvShowEntity(
    @PrimaryKey val tvShowId: Int,
    val name: String,
    val overview: String,
    val posterPath: String?,
    val backdropPath: String?,
    val firstAirDate: String?,
    val voteAverage: Double,
    val voteCount: Int,
    val genreIds: List<Int>,
    val originalLanguage: String,
    val originCountry: List<String>,
    val popularity: Double,
    val isFavorite: Boolean = false,
    val isWatchlisted: Boolean = false,
    val isWatched: Boolean = false,
    val personalRating: Int? = null,
    val savedAt: Long,
    val updatedAt: Long
)
