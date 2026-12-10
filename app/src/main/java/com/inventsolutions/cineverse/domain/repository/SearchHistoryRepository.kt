package com.inventsolutions.cineverse.domain.repository

import kotlinx.coroutines.flow.Flow

interface SearchHistoryRepository {
    fun getRecentSearches(): Flow<List<String>>
    suspend fun saveSearch(query: String)
    suspend fun clearSearchHistory()
}
