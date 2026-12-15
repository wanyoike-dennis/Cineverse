package com.inventsolutions.cineverse.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.inventsolutions.cineverse.data.local.entity.WatchedTvEpisodeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WatchedTvEpisodeDao {
    @Query("SELECT * FROM watched_tv_episodes")
    suspend fun getAllForMigration(): List<WatchedTvEpisodeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllForMigration(episodes: List<WatchedTvEpisodeEntity>)

    @Query("SELECT * FROM watched_tv_episodes WHERE tvShowId = :tvShowId ORDER BY seasonNumber, episodeNumber")
    fun observeWatchedEpisodes(tvShowId: Int): Flow<List<WatchedTvEpisodeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markEpisodeWatched(episode: WatchedTvEpisodeEntity)

    @Query("DELETE FROM watched_tv_episodes WHERE tvShowId = :tvShowId AND episodeId = :episodeId")
    suspend fun markEpisodeUnwatched(tvShowId: Int, episodeId: Int)
}
