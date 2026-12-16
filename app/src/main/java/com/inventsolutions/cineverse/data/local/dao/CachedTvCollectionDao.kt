package com.inventsolutions.cineverse.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.inventsolutions.cineverse.data.local.entity.CachedTvCollectionEntity

@Dao
interface CachedTvCollectionDao {
    @Query("SELECT * FROM cached_tv_collections WHERE cacheKey = :cacheKey LIMIT 1")
    suspend fun getCollection(cacheKey: String): CachedTvCollectionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(collection: CachedTvCollectionEntity)

    @Query("DELETE FROM cached_tv_collections WHERE cacheKey = :cacheKey")
    suspend fun deleteCollection(cacheKey: String): Int

    @Query("DELETE FROM cached_tv_collections WHERE cachedAt < :cutoff")
    suspend fun deleteCollectionsBefore(cutoff: Long): Int
}
