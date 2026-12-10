package com.inventsolutions.cineverse.core.database

import android.content.Context
import androidx.room.Room
import com.inventsolutions.cineverse.data.local.CineverseDatabase
import com.inventsolutions.cineverse.data.local.dao.SavedMovieDao
import com.inventsolutions.cineverse.data.repository.RoomFavoriteRepository
import com.inventsolutions.cineverse.domain.repository.FavoriteRepository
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
    fun provideCineverseDatabase(
        @ApplicationContext context: Context
    ): CineverseDatabase =
        Room.databaseBuilder(
            context,
            CineverseDatabase::class.java,
            CineverseDatabase.DATABASE_NAME
        ).build()

    @Provides
    fun provideSavedMovieDao(database: CineverseDatabase): SavedMovieDao =
        database.savedMovieDao()

    @Provides
    @Singleton
    fun provideFavoriteRepository(
        repository: RoomFavoriteRepository
    ): FavoriteRepository = repository
}
