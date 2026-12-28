package com.inventsolutions.cineverse.core.database

import android.content.Context
import androidx.room.Room
import com.inventsolutions.cineverse.data.local.CacheDatabase
import com.inventsolutions.cineverse.data.local.PersonalDatabase
import com.inventsolutions.cineverse.data.local.dao.CachedMovieDao
import com.inventsolutions.cineverse.data.local.dao.CachedMovieDetailsDao
import com.inventsolutions.cineverse.data.local.dao.CachedTvDetailsDao
import com.inventsolutions.cineverse.data.local.dao.CachedMovieCollectionDao
import com.inventsolutions.cineverse.data.local.dao.CachedTvCollectionDao
import com.inventsolutions.cineverse.data.local.dao.PlaybackProgressDao
import com.inventsolutions.cineverse.data.local.dao.SavedMovieDao
import com.inventsolutions.cineverse.data.local.dao.SavedTvShowDao
import com.inventsolutions.cineverse.data.local.dao.WatchedTvEpisodeDao
import com.inventsolutions.cineverse.data.repository.RoomFavoriteRepository
import com.inventsolutions.cineverse.data.repository.RoomMovieCacheRepository
import com.inventsolutions.cineverse.data.repository.RoomTvShowCollectionRepository
import com.inventsolutions.cineverse.data.repository.RoomTvEpisodeTrackingRepository
import com.inventsolutions.cineverse.domain.repository.FavoriteRepository
import com.inventsolutions.cineverse.domain.repository.MovieCacheRepository
import com.inventsolutions.cineverse.domain.repository.TvShowCollectionRepository
import com.inventsolutions.cineverse.domain.repository.TvEpisodeTrackingRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun providePersonalDatabase(@ApplicationContext context: Context): PersonalDatabase {
        val database = Room.databaseBuilder(
            context,
            PersonalDatabase::class.java,
            PersonalDatabase.DATABASE_NAME
        ).addMigrations(PersonalDatabaseMigrations.MIGRATION_1_2).build()

        // Complete the legacy transfer before any personal-data DAO is exposed.
        LegacyPersonalDataMigration.migrateIfNeeded(context, database)
        return database
    }

    @Provides
    @Singleton
    fun provideCacheDatabase(@ApplicationContext context: Context): CacheDatabase =
        Room.databaseBuilder(
            context,
            CacheDatabase::class.java,
            CacheDatabase.DATABASE_NAME
        ).build()

    @Provides fun provideSavedMovieDao(database: PersonalDatabase): SavedMovieDao =
        database.savedMovieDao()

    @Provides fun provideSavedTvShowDao(database: PersonalDatabase): SavedTvShowDao =
        database.savedTvShowDao()

    @Provides fun provideWatchedTvEpisodeDao(database: PersonalDatabase): WatchedTvEpisodeDao =
        database.watchedTvEpisodeDao()

    @Provides fun providePlaybackProgressDao(database: PersonalDatabase): PlaybackProgressDao =
        database.playbackProgressDao()

    @Provides fun provideCachedMovieDao(database: CacheDatabase): CachedMovieDao =
        database.cachedMovieDao()

    @Provides fun provideCachedMovieCollectionDao(database: CacheDatabase): CachedMovieCollectionDao =
        database.cachedMovieCollectionDao()

    @Provides fun provideCachedMovieDetailsDao(database: CacheDatabase): CachedMovieDetailsDao =
        database.cachedMovieDetailsDao()

    @Provides fun provideCachedTvDetailsDao(database: CacheDatabase): CachedTvDetailsDao =
        database.cachedTvDetailsDao()

    @Provides fun provideCachedTvCollectionDao(database: CacheDatabase): CachedTvCollectionDao =
        database.cachedTvCollectionDao()

    @Provides
    @Singleton
    fun provideFavoriteRepository(repository: RoomFavoriteRepository): FavoriteRepository = repository

    @Provides
    @Singleton
    fun provideMovieCacheRepository(repository: RoomMovieCacheRepository): MovieCacheRepository = repository

    @Provides
    @Singleton
    fun provideTvShowCollectionRepository(repository: RoomTvShowCollectionRepository): TvShowCollectionRepository = repository

    @Provides
    @Singleton
    fun provideTvEpisodeTrackingRepository(repository: RoomTvEpisodeTrackingRepository): TvEpisodeTrackingRepository = repository
}
