package com.inventsolutions.cineverse.domain.repository

import com.inventsolutions.cineverse.core.preferences.ThemeMode
import kotlinx.coroutines.flow.Flow

interface ThemePreferencesRepository {
    fun observeThemeMode(): Flow<ThemeMode>
    suspend fun setThemeMode(themeMode: ThemeMode)
}
