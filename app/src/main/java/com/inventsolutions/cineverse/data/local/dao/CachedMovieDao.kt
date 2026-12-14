package com.inventsolutions.cineverse.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.inventsolutions.cineverse.data.local.entity.CachedMovieEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CachedMovieDao {
    @Query("SELECT * FROM cached_movies WHERE movieId = :movieId LIMIT 1")
    suspend fun getMovie(movieId: Int): CachedMovieEntity?

    @Query("SELECT * FROM cached_movies WHERE movieId = :movieId LIMIT 1")
    fun observeMovie(movieId: Int): Flow<CachedMovieEntity?>

    @Query("SELECT * FROM cached_movies WHERE movieId IN (:movieIds)")
    suspend fun getMovies(movieIds: List<Int>): List<CachedMovieEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(movie: CachedMovieEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(movies: List<CachedMovieEntity>)

    @Query("DELETE FROM cached_movies WHERE cachedAt < :cutoff")
    suspend fun deleteCachedBefore(cutoff: Long): Int

    @Query("DELETE FROM cached_movies")
    suspend fun clearCache()
}
