package com.inventsolutions.cineverse.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.inventsolutions.cineverse.data.local.entity.CachedTvDetailsEntity

@Dao
interface CachedTvDetailsDao {
    @Query("SELECT * FROM cached_tv_details WHERE cacheKey = :cacheKey LIMIT 1")
    suspend fun getDetails(cacheKey: String): CachedTvDetailsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(details: CachedTvDetailsEntity)

    @Query("DELETE FROM cached_tv_details WHERE cachedAt < :cutoff")
    suspend fun deleteDetailsBefore(cutoff: Long): Int

    @Query("DELETE FROM cached_tv_details WHERE cacheKey = :cacheKey")
    suspend fun deleteDetails(cacheKey: String): Int
}
