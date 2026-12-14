package com.inventsolutions.cineverse.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.inventsolutions.cineverse.data.local.entity.CachedMovieCollectionEntity

@Dao
interface CachedMovieCollectionDao {
    @Query("SELECT * FROM cached_movie_collections WHERE cacheKey = :cacheKey LIMIT 1")
    suspend fun getCollection(cacheKey: String): CachedMovieCollectionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(collection: CachedMovieCollectionEntity)

    @Query("DELETE FROM cached_movie_collections WHERE cacheKey = :cacheKey")
    suspend fun deleteCollection(cacheKey: String)

    @Query("DELETE FROM cached_movie_collections WHERE cachedAt < :cutoff")
    suspend fun deleteCollectionsBefore(cutoff: Long): Int

    @Query("DELETE FROM cached_movie_collections")
    suspend fun clearAllCollections()
}
