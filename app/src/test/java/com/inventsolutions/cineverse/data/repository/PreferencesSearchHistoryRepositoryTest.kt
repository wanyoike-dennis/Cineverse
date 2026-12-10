package com.inventsolutions.cineverse.data.repository

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class PreferencesSearchHistoryRepositoryTest {

    @Test
    fun savesNewestFirstDeduplicatesAndLimitsHistory() {
        runBlocking {
            val file = File.createTempFile("cineverse-search", ".preferences_pb")
            file.delete()
            val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
            val dataStore = PreferenceDataStoreFactory.create(
                scope = scope,
                produceFile = { file }
            )
            val repository = PreferencesSearchHistoryRepository(dataStore)

            try {
                repository.saveSearch("Arrival")
                repository.saveSearch("Dune")
                repository.saveSearch("arrival")

                val deduplicated = repository.getRecentSearches().first()
                assertEquals("arrival", deduplicated.first())
                assertEquals(2, deduplicated.size)
                assertEquals(1, deduplicated.count { it.equals("arrival", ignoreCase = true) })

                (1..12).forEach { repository.saveSearch("Movie $it") }
                val searches = repository.getRecentSearches().first()

                assertEquals("Movie 12", searches.first())
                assertEquals(10, searches.size)
                assertTrue(searches.none { it.equals("arrival", ignoreCase = true) })

                repository.clearSearchHistory()
                assertEquals(emptyList<String>(), repository.getRecentSearches().first())
            } finally {
                scope.cancel()
                file.delete()
            }
        }
    }
}
