package com.inventsolutions.cineverse.data.repository

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

class PreferencesSearchHistoryRepositoryTest {

    @Test
    fun savesNewestFirstDeduplicatesAndLimitsHistory() = runBlocking {
        val file = File.createTempFile("cineverse-search", ".preferences_pb")
        file.delete()
        val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        val dataStore = PreferenceDataStoreFactory.create(
            scope = scope,
            produceFile = { file }
        )
        val repository = PreferencesSearchHistoryRepository(dataStore)

        repository.saveSearch("Arrival")
        repository.saveSearch("Dune")
        repository.saveSearch("arrival")
        (1..12).forEach { repository.saveSearch("Movie $it") }

        val searches = repository.getRecentSearches().first()

        assertEquals("Movie 12", searches.first())
        assertEquals(10, searches.size)
        assertEquals(1, searches.count { it.equals("arrival", ignoreCase = true) })

        repository.clearSearchHistory()
        assertEquals(emptyList<String>(), repository.getRecentSearches().first())

        scope.cancel()
        file.delete()
    }
}
