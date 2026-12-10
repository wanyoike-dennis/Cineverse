package com.inventsolutions.cineverse.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Stores the ordered movie IDs returned for one catalogue request.
 *
 * Movie records are shared in cached_movies; this table keeps feeds and searches
 * separate so an offline Popular response cannot accidentally show Trending rows.
 */
@Entity(tableName = "cached_movie_collections")
data class CachedMovieCollectionEntity(
    @PrimaryKey val cacheKey: String,
    val movieIds: List<Int>,
    val page: Int,
    val totalPages: Int,
    val totalResults: Int,
    val cachedAt: Long
)
