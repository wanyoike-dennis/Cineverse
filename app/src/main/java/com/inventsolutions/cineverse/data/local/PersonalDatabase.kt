package com.inventsolutions.cineverse.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.inventsolutions.cineverse.data.local.dao.PlaybackProgressDao
import com.inventsolutions.cineverse.data.local.dao.SavedMovieDao
import com.inventsolutions.cineverse.data.local.dao.SavedTvShowDao
import com.inventsolutions.cineverse.data.local.dao.WatchedTvEpisodeDao
import com.inventsolutions.cineverse.data.local.entity.MovieCollectionConverters
import com.inventsolutions.cineverse.data.local.entity.PlaybackProgressEntity
import com.inventsolutions.cineverse.data.local.entity.SavedMovieEntity
import com.inventsolutions.cineverse.data.local.entity.SavedTvShowEntity
import com.inventsolutions.cineverse.data.local.entity.WatchedTvEpisodeEntity

@Database(
    entities = [
        SavedMovieEntity::class,
        SavedTvShowEntity::class,
        WatchedTvEpisodeEntity::class,
        PlaybackProgressEntity::class
    ],
    version = 2,
    exportSchema = true
)
@TypeConverters(MovieCollectionConverters::class)
abstract class PersonalDatabase : RoomDatabase() {
    abstract fun savedMovieDao(): SavedMovieDao
    abstract fun savedTvShowDao(): SavedTvShowDao
    abstract fun watchedTvEpisodeDao(): WatchedTvEpisodeDao
    abstract fun playbackProgressDao(): PlaybackProgressDao

    companion object {
        const val DATABASE_NAME = "cineverse_personal.db"
    }
}
