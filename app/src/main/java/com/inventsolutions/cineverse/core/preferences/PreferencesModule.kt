package com.inventsolutions.cineverse.core.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.inventsolutions.cineverse.data.repository.PreferencesSearchHistoryRepository
import com.inventsolutions.cineverse.data.repository.PreferencesThemeRepository
import com.inventsolutions.cineverse.domain.repository.SearchHistoryRepository
import com.inventsolutions.cineverse.domain.repository.ThemePreferencesRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private val Context.searchHistoryDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "cineverse_search_history"
)

@Module
@InstallIn(SingletonComponent::class)
object PreferencesModule {

    @Provides
    @Singleton
    fun provideSearchHistoryDataStore(
        @ApplicationContext context: Context
    ): DataStore<Preferences> = context.searchHistoryDataStore

    @Provides
    @Singleton
    fun provideSearchHistoryRepository(
        repository: PreferencesSearchHistoryRepository
    ): SearchHistoryRepository = repository

    @Provides
    @Singleton
    fun provideThemePreferencesRepository(
        repository: PreferencesThemeRepository
    ): ThemePreferencesRepository = repository
}
