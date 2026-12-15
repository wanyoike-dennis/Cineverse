package com.inventsolutions.cineverse.core.database

import android.content.Context
import androidx.room.Room
import com.inventsolutions.cineverse.data.local.CineverseDatabase
import com.inventsolutions.cineverse.data.local.dao.CachedMovieDao
import com.inventsolutions.cineverse.data.local.dao.CachedMovieDetailsDao
import com.inventsolutions.cineverse.data.local.dao.CachedTvDetailsDao
import com.inventsolutions.cineverse.data.local.dao.CachedMovieCollectionDao
import com.inventsolutions.cineverse.data.local.dao.CachedTvCollectionDao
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
    fun provideCineverseDatabase(@ApplicationContext context: Context): CineverseDatabase =
        Room.databaseBuilder(context, CineverseDatabase::class.java, CineverseDatabase.DATABASE_NAME)
            .addMigrations(
                DatabaseMigrations.MIGRATION_1_2,
                DatabaseMigrations.MIGRATION_2_3,
                DatabaseMigrations.MIGRATION_3_4,
                DatabaseMigrations.MIGRATION_4_5,
                DatabaseMigrations.MIGRATION_5_6,
                DatabaseMigrations.MIGRATION_6_7,
                DatabaseMigrations.MIGRATION_7_8
            )
            .build()

    @Provides fun provideSavedMovieDao(database: CineverseDatabase): SavedMovieDao = database.savedMovieDao()
    @Provides fun provideSavedTvShowDao(database: CineverseDatabase): SavedTvShowDao = database.savedTvShowDao()
    @Provides fun provideWatchedTvEpisodeDao(database: CineverseDatabase): WatchedTvEpisodeDao = database.watchedTvEpisodeDao()
    @Provides fun provideCachedMovieDao(database: CineverseDatabase): CachedMovieDao = database.cachedMovieDao()
    @Provides fun provideCachedMovieCollectionDao(database: CineverseDatabase): CachedMovieCollectionDao = database.cachedMovieCollectionDao()
    @Provides fun provideCachedMovieDetailsDao(database: CineverseDatabase): CachedMovieDetailsDao = database.cachedMovieDetailsDao()
    @Provides fun provideCachedTvDetailsDao(database: CineverseDatabase): CachedTvDetailsDao = database.cachedTvDetailsDao()
    @Provides fun provideCachedTvCollectionDao(database: CineverseDatabase): CachedTvCollectionDao = database.cachedTvCollectionDao()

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
