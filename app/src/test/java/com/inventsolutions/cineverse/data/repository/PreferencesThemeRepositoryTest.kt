package com.inventsolutions.cineverse.data.repository

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.inventsolutions.cineverse.core.preferences.ThemeMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

class PreferencesThemeRepositoryTest {

    @Test
    fun persistsSelectedThemeMode() = runBlocking {
        val file = File.createTempFile("cineverse-theme", ".preferences_pb")
        file.delete()
        val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        val dataStore = PreferenceDataStoreFactory.create(
            scope = scope,
            produceFile = { file }
        )
        val repository = PreferencesThemeRepository(dataStore)

        try {
            assertEquals(ThemeMode.SYSTEM, repository.observeThemeMode().first())

            repository.setThemeMode(ThemeMode.LIGHT)
            assertEquals(ThemeMode.LIGHT, repository.observeThemeMode().first())

            repository.setThemeMode(ThemeMode.DARK)
            assertEquals(ThemeMode.DARK, repository.observeThemeMode().first())
        } finally {
            scope.cancel()
            file.delete()
        }
    }
}
