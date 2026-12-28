package com.inventsolutions.cineverse.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.inventsolutions.cineverse.data.local.entity.PlaybackProgressEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaybackProgressDao {
    @Query("SELECT * FROM playback_progress WHERE progressKey = :progressKey LIMIT 1")
    fun observeProgress(progressKey: String): Flow<PlaybackProgressEntity?>

    @Query("SELECT * FROM playback_progress WHERE progressKey = :progressKey LIMIT 1")
    suspend fun getProgress(progressKey: String): PlaybackProgressEntity?

    @Query("SELECT * FROM playback_progress WHERE tmdbId = :tmdbId AND mediaType = 'tv' ORDER BY seasonNumber, episodeNumber")
    fun observeShowProgress(tmdbId: Int): Flow<List<PlaybackProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProgress(progress: PlaybackProgressEntity)

    @Query("DELETE FROM playback_progress WHERE progressKey = :progressKey")
    suspend fun clearProgress(progressKey: String)

    @Query("DELETE FROM playback_progress")
    suspend fun clearAll()
}
