package com.inventsolutions.cineverse.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.inventsolutions.cineverse.domain.repository.SearchHistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class PreferencesSearchHistoryRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : SearchHistoryRepository {

    override fun getRecentSearches(): Flow<List<String>> =
        dataStore.data.map { preferences ->
            preferences[RECENT_SEARCHES]
                .orEmpty()
                .split(SEARCH_SEPARATOR)
                .filter(String::isNotBlank)
        }

    override suspend fun saveSearch(query: String) {
        val normalizedQuery = query.trim().replace(SEARCH_SEPARATOR, " ")
        if (normalizedQuery.isBlank()) return

        dataStore.edit { preferences ->
            val current = preferences[RECENT_SEARCHES]
                .orEmpty()
                .split(SEARCH_SEPARATOR)
                .filter(String::isNotBlank)

            val updated = buildList {
                add(normalizedQuery)
                addAll(current.filterNot { it.equals(normalizedQuery, ignoreCase = true) })
            }.take(MAX_RECENT_SEARCHES)

            preferences[RECENT_SEARCHES] = updated.joinToString(SEARCH_SEPARATOR)
        }
    }

    override suspend fun clearSearchHistory() {
        dataStore.edit { preferences ->
            preferences.remove(RECENT_SEARCHES)
        }
    }

    private companion object {
        val RECENT_SEARCHES = stringPreferencesKey("recent_searches")
        const val SEARCH_SEPARATOR = "\u001F"
        const val MAX_RECENT_SEARCHES = 10
    }
}
