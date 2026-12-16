package com.inventsolutions.cineverse.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.inventsolutions.cineverse.data.local.dao.CachedMovieDao
import com.inventsolutions.cineverse.data.local.dao.CachedMovieDetailsDao
import com.inventsolutions.cineverse.data.local.dao.CachedTvDetailsDao
import com.inventsolutions.cineverse.data.local.dao.CachedMovieCollectionDao
import com.inventsolutions.cineverse.data.local.dao.CachedTvCollectionDao
import com.inventsolutions.cineverse.data.local.dao.SavedMovieDao
import com.inventsolutions.cineverse.data.local.dao.SavedTvShowDao
import com.inventsolutions.cineverse.data.local.dao.WatchedTvEpisodeDao
import com.inventsolutions.cineverse.data.local.entity.CachedMovieEntity
import com.inventsolutions.cineverse.data.local.entity.CachedMovieDetailsEntity
import com.inventsolutions.cineverse.data.local.entity.CachedTvDetailsEntity
import com.inventsolutions.cineverse.data.local.entity.CachedTvCollectionEntity
import com.inventsolutions.cineverse.data.local.entity.CachedMovieCollectionEntity
import com.inventsolutions.cineverse.data.local.entity.MovieCollectionConverters
import com.inventsolutions.cineverse.data.local.entity.SavedMovieEntity
import com.inventsolutions.cineverse.data.local.entity.SavedTvShowEntity
import com.inventsolutions.cineverse.data.local.entity.WatchedTvEpisodeEntity

@Database(
    entities = [
        SavedMovieEntity::class,
        CachedMovieEntity::class,
        CachedMovieCollectionEntity::class,
        SavedTvShowEntity::class,
        WatchedTvEpisodeEntity::class,
        CachedMovieDetailsEntity::class,
        CachedTvDetailsEntity::class,
        CachedTvCollectionEntity::class
    ],
    version = 8,
    exportSchema = true
)
@TypeConverters(MovieCollectionConverters::class)
abstract class CineverseDatabase : RoomDatabase() {
    abstract fun savedMovieDao(): SavedMovieDao
    abstract fun savedTvShowDao(): SavedTvShowDao
    abstract fun watchedTvEpisodeDao(): WatchedTvEpisodeDao
    abstract fun cachedMovieDao(): CachedMovieDao
    abstract fun cachedMovieCollectionDao(): CachedMovieCollectionDao
    abstract fun cachedMovieDetailsDao(): CachedMovieDetailsDao
    abstract fun cachedTvDetailsDao(): CachedTvDetailsDao
    abstract fun cachedTvCollectionDao(): CachedTvCollectionDao

    companion object {
        const val DATABASE_NAME = "cineverse_local.db"
    }
}
