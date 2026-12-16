package com.inventsolutions.cineverse.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.inventsolutions.cineverse.data.local.entity.CachedMovieDetailsEntity

@Dao
interface CachedMovieDetailsDao {
    @Query("SELECT * FROM cached_movie_details WHERE movieId = :movieId LIMIT 1")
    suspend fun getDetails(movieId: Int): CachedMovieDetailsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(details: CachedMovieDetailsEntity)

    @Query("DELETE FROM cached_movie_details WHERE cachedAt < :cutoff")
    suspend fun deleteDetailsBefore(cutoff: Long): Int
}
