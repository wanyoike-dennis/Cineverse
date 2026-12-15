package com.inventsolutions.cineverse.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Stores a serialized TV catalogue response for one feed, filter, query and page.
 * Separate keys prevent unrelated Explore lists from being mixed offline.
 */
@Entity(tableName = "cached_tv_collections")
data class CachedTvCollectionEntity(
    @PrimaryKey val cacheKey: String,
    val responseJson: String,
    val page: Int,
    val totalPages: Int,
    val totalResults: Int,
    val cachedAt: Long
)
