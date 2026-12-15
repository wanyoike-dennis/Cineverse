package com.inventsolutions.cineverse.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.inventsolutions.cineverse.data.local.entity.SavedMovieEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedMovieDao {
    @Query("SELECT * FROM saved_movies")
    suspend fun getAllForMigration(): List<SavedMovieEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllForMigration(movies: List<SavedMovieEntity>)

    @Query("SELECT * FROM saved_movies WHERE isFavorite = 1 ORDER BY updatedAt DESC")
    fun observeFavorites(): Flow<List<SavedMovieEntity>>

    @Query("SELECT * FROM saved_movies WHERE isWatchlisted = 1 ORDER BY updatedAt DESC")
    fun observeWatchlist(): Flow<List<SavedMovieEntity>>

    @Query("SELECT * FROM saved_movies WHERE isWatched = 1 ORDER BY updatedAt DESC")
    fun observeWatched(): Flow<List<SavedMovieEntity>>

    @Query("SELECT * FROM saved_movies ORDER BY updatedAt DESC")
    fun observeAllSavedMovies(): Flow<List<SavedMovieEntity>>

    @Query("SELECT * FROM saved_movies WHERE movieId = :movieId LIMIT 1")
    fun observeMovie(movieId: Int): Flow<SavedMovieEntity?>

    @Query("SELECT * FROM saved_movies WHERE movieId = :movieId LIMIT 1")
    suspend fun getMovie(movieId: Int): SavedMovieEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(movie: SavedMovieEntity)

    @Query("UPDATE saved_movies SET isFavorite = :enabled, updatedAt = :updatedAt WHERE movieId = :movieId")
    suspend fun updateFavorite(movieId: Int, enabled: Boolean, updatedAt: Long)

    @Query("UPDATE saved_movies SET isWatchlisted = :enabled, updatedAt = :updatedAt WHERE movieId = :movieId")
    suspend fun updateWatchlist(movieId: Int, enabled: Boolean, updatedAt: Long)

    @Query("UPDATE saved_movies SET isWatched = :enabled, updatedAt = :updatedAt WHERE movieId = :movieId")
    suspend fun updateWatched(movieId: Int, enabled: Boolean, updatedAt: Long)

    @Query("UPDATE saved_movies SET personalRating = :rating, updatedAt = :updatedAt WHERE movieId = :movieId")
    suspend fun updatePersonalRating(movieId: Int, rating: Int?, updatedAt: Long)

    @Query("DELETE FROM saved_movies WHERE movieId = :movieId")
    suspend fun deleteMovie(movieId: Int)

    @Query("DELETE FROM saved_movies WHERE movieId = :movieId AND isFavorite = 0 AND isWatchlisted = 0 AND isWatched = 0 AND personalRating IS NULL")
    suspend fun deleteIfNoCollectionMembership(movieId: Int)
}
