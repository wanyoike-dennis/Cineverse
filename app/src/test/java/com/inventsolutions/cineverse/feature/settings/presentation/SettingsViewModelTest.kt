package com.inventsolutions.cineverse.feature.settings.presentation

import com.inventsolutions.cineverse.domain.repository.MovieCacheRepository
import com.inventsolutions.cineverse.domain.repository.SearchHistoryRepository
import com.inventsolutions.cineverse.domain.usecase.ClearCachedMovieDataUseCase
import com.inventsolutions.cineverse.domain.usecase.ClearRecentSearchesUseCase
import com.inventsolutions.cineverse.domain.usecase.GetRecentSearchesUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @Test
    fun exposesSearchCountAndClearsHistory() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        try {
            val history = FakeSearchHistoryRepository(listOf("Dune", "Arrival"))
            val viewModel = createViewModel(history, FakeMovieCacheRepository())

            assertEquals(2, viewModel.uiState.value.recentSearchCount)

            viewModel.clearSearchHistory()
            advanceUntilIdle()

            assertEquals(0, viewModel.uiState.value.recentSearchCount)
            assertTrue(history.getRecentSearches().let { flow ->
                kotlinx.coroutines.flow.first(flow).isEmpty()
            })
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun clearsCachedMovieDataAndReportsSuccess() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        try {
            val cache = FakeMovieCacheRepository()
            val viewModel = createViewModel(FakeSearchHistoryRepository(), cache)

            viewModel.clearCachedMovieData()
            advanceUntilIdle()

            assertEquals(1, cache.clearCalls)
            assertFalse(viewModel.uiState.value.isClearingCache)
            assertEquals(
                "Cached movie data has been cleared.",
                viewModel.uiState.value.cacheClearMessage
            )
            assertNull(viewModel.uiState.value.takeIf { it.cacheClearIsError })
        } finally {
            Dispatchers.resetMain()
        }
    }

    private fun createViewModel(
        history: FakeSearchHistoryRepository,
        cache: FakeMovieCacheRepository
    ) = SettingsViewModel(
        getRecentSearches = GetRecentSearchesUseCase(history),
        clearRecentSearches = ClearRecentSearchesUseCase(history),
        clearCachedMovieData = ClearCachedMovieDataUseCase(cache)
    )

    private class FakeSearchHistoryRepository(initial: List<String> = emptyList()) :
        SearchHistoryRepository {
        private val searches = MutableStateFlow(initial)

        override fun getRecentSearches(): Flow<List<String>> = searches

        override suspend fun saveSearch(query: String) {
            searches.value = listOf(query) + searches.value
        }

        override suspend fun clearSearchHistory() {
            searches.value = emptyList()
        }
    }

    private class FakeMovieCacheRepository : MovieCacheRepository {
        var clearCalls: Int = 0

        override suspend fun clearCachedMovieData() {
            clearCalls++
        }
    }
}
