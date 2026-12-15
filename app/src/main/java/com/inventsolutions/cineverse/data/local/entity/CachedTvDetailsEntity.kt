package com.inventsolutions.cineverse.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_tv_details")
data class CachedTvDetailsEntity(
    @PrimaryKey val cacheKey: String,
    val detailsJson: String,
    val cachedAt: Long
)
