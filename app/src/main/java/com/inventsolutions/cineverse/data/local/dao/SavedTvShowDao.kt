package com.inventsolutions.cineverse.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.inventsolutions.cineverse.data.local.entity.SavedTvShowEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedTvShowDao {
    @Query("SELECT * FROM saved_tv_shows")
    suspend fun getAllForMigration(): List<SavedTvShowEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllForMigration(shows: List<SavedTvShowEntity>)

    @Query("SELECT * FROM saved_tv_shows WHERE isFavorite = 1 ORDER BY updatedAt DESC")
    fun observeFavorites(): Flow<List<SavedTvShowEntity>>

    @Query("SELECT * FROM saved_tv_shows WHERE isWatchlisted = 1 ORDER BY updatedAt DESC")
    fun observeWatchlist(): Flow<List<SavedTvShowEntity>>

    @Query("SELECT * FROM saved_tv_shows WHERE isWatched = 1 ORDER BY updatedAt DESC")
    fun observeWatched(): Flow<List<SavedTvShowEntity>>

    @Query("SELECT * FROM saved_tv_shows WHERE tvShowId = :tvShowId LIMIT 1")
    fun observeShow(tvShowId: Int): Flow<SavedTvShowEntity?>

    @Query("SELECT * FROM saved_tv_shows WHERE tvShowId = :tvShowId LIMIT 1")
    suspend fun getShow(tvShowId: Int): SavedTvShowEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(show: SavedTvShowEntity)

    @Query("UPDATE saved_tv_shows SET isFavorite = :enabled, updatedAt = :updatedAt WHERE tvShowId = :tvShowId")
    suspend fun updateFavorite(tvShowId: Int, enabled: Boolean, updatedAt: Long)

    @Query("UPDATE saved_tv_shows SET isWatchlisted = :enabled, updatedAt = :updatedAt WHERE tvShowId = :tvShowId")
    suspend fun updateWatchlist(tvShowId: Int, enabled: Boolean, updatedAt: Long)

    @Query("UPDATE saved_tv_shows SET isWatched = :enabled, updatedAt = :updatedAt WHERE tvShowId = :tvShowId")
    suspend fun updateWatched(tvShowId: Int, enabled: Boolean, updatedAt: Long)

    @Query("UPDATE saved_tv_shows SET personalRating = :rating, updatedAt = :updatedAt WHERE tvShowId = :tvShowId")
    suspend fun updatePersonalRating(tvShowId: Int, rating: Int?, updatedAt: Long)

    @Query("DELETE FROM saved_tv_shows WHERE tvShowId = :tvShowId AND isFavorite = 0 AND isWatchlisted = 0 AND isWatched = 0 AND personalRating IS NULL")
    suspend fun deleteIfNoCollectionMembership(tvShowId: Int)
}
