package com.inventsolutions.cineverse.feature.search.presentation

import com.inventsolutions.cineverse.domain.model.Movie
import com.inventsolutions.cineverse.domain.model.MovieDetails
import com.inventsolutions.cineverse.domain.model.MovieDiscoveryFilters
import com.inventsolutions.cineverse.domain.model.MovieGenre
import com.inventsolutions.cineverse.domain.model.PagedResult
import com.inventsolutions.cineverse.domain.model.Person
import com.inventsolutions.cineverse.domain.repository.MovieRepository
import com.inventsolutions.cineverse.domain.repository.SearchHistoryRepository
import com.inventsolutions.cineverse.domain.usecase.ClearRecentSearchesUseCase
import com.inventsolutions.cineverse.domain.usecase.GetRecentSearchesUseCase
import com.inventsolutions.cineverse.domain.usecase.SaveRecentSearchUseCase
import com.inventsolutions.cineverse.domain.usecase.SearchMoviesUseCase
import com.inventsolutions.cineverse.domain.usecase.SearchPeopleUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    @get:Rule
    val mainDispatcherRule = SearchMainDispatcherRule()

    @Test
    fun debouncesMovieSearchInput() = runTest {
        val repository = FakeMovieRepository()
        val viewModel = createViewModel(repository)

        viewModel.onQueryChanged("Dune")
        advanceTimeBy(449)
        assertEquals(0, repository.movieSearchCalls)

        advanceTimeBy(1)
        advanceUntilIdle()

        assertEquals(1, repository.movieSearchCalls)
        assertEquals("Dune", viewModel.uiState.value.query)
        assertEquals("Movie 1", viewModel.uiState.value.movieResults.single().title)
    }

    @Test
    fun switchingToPeopleSearchLoadsPeopleResults() = runTest {
        val repository = FakeMovieRepository()
        val viewModel = createViewModel(repository)

        viewModel.onQueryChanged("Jordan")
        advanceTimeBy(450)
        advanceUntilIdle()
        viewModel.selectTab(SearchTab.PEOPLE)
        advanceUntilIdle()

        assertEquals(SearchTab.PEOPLE, viewModel.uiState.value.selectedTab)
        assertEquals("Example Actor", viewModel.uiState.value.peopleResults.single().name)
    }

    @Test
    fun loadsNextSearchPageAndAppendsResults() = runTest {
        val viewModel = createViewModel(FakeMovieRepository())

        viewModel.onQueryChanged("Dune")
        advanceTimeBy(450)
        advanceUntilIdle()
        viewModel.loadMore()
        advanceUntilIdle()

        assertEquals(2, viewModel.uiState.value.movieResults.size)
        assertEquals(2, viewModel.uiState.value.page)
        assertFalse(viewModel.uiState.value.hasNextPage)
    }

    @Test
    fun submittedSearchIsSavedAndHistoryCanBeCleared() = runTest {
        val history = FakeSearchHistoryRepository()
        val viewModel = createViewModel(FakeMovieRepository(), history)

        viewModel.onQueryChanged("Arrival")
        viewModel.submitSearch()
        advanceUntilIdle()

        assertEquals(listOf("Arrival"), viewModel.uiState.value.recentSearches)

        viewModel.clearHistory()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.recentSearches.isEmpty())
    }

    private fun createViewModel(
        repository: FakeMovieRepository,
        history: FakeSearchHistoryRepository = FakeSearchHistoryRepository()
    ) = SearchViewModel(
        searchMovies = SearchMoviesUseCase(repository),
        searchPeople = SearchPeopleUseCase(repository),
        getRecentSearches = GetRecentSearchesUseCase(history),
        saveRecentSearch = SaveRecentSearchUseCase(history),
        clearRecentSearches = ClearRecentSearchesUseCase(history)
    )

    private class FakeSearchHistoryRepository : SearchHistoryRepository {
        private val searches = MutableStateFlow<List<String>>(emptyList())

        override fun getRecentSearches(): Flow<List<String>> = searches

        override suspend fun saveSearch(query: String) {
            searches.value = listOf(query) + searches.value.filterNot { it.equals(query, true) }
        }

        override suspend fun clearSearchHistory() {
            searches.value = emptyList()
        }
    }

    private class FakeMovieRepository : MovieRepository {
        var movieSearchCalls = 0

        private fun movie(id: Int) = Movie(
            id = id,
            title = "Movie $id",
            overview = "",
            posterPath = null,
            backdropPath = null,
            releaseDate = "2024-01-01",
            voteAverage = 7.0,
            voteCount = 10,
            genreIds = emptyList(),
            originalLanguage = "en",
            popularity = 10.0,
            isAdult = false
        )

        override suspend fun getTrendingMovies() = Result.success(emptyList<Movie>())
        override suspend fun getPopularMovies(page: Int) = Result.success(emptyList<Movie>())
        override suspend fun getTopRatedMovies(page: Int) = Result.success(emptyList<Movie>())
        override suspend fun getUpcomingMovies(page: Int) = Result.success(emptyList<Movie>())
        override suspend fun getNowPlayingMovies(page: Int) = Result.success(emptyList<Movie>())
        override suspend fun getMovieGenres() = Result.success(emptyList<MovieGenre>())
        override suspend fun discoverMoviesByGenre(genreId: Int, page: Int) = Result.success(emptyList<Movie>())
        override suspend fun discoverMovies(filters: MovieDiscoveryFilters, page: Int) =
            Result.success(PagedResult(emptyList<Movie>(), page, 0, 0))

        override suspend fun getMovieDetails(movieId: Int): Result<MovieDetails> =
            Result.failure(UnsupportedOperationException())

        override suspend fun searchMovies(query: String, page: Int): Result<PagedResult<Movie>> {
            movieSearchCalls++
            return Result.success(
                PagedResult(
                    items = listOf(movie(page)),
                    page = page,
                    totalPages = 2,
                    totalResults = 2
                )
            )
        }

        override suspend fun searchPeople(query: String, page: Int): Result<PagedResult<Person>> =
            Result.success(
                PagedResult(
                    items = listOf(Person(9, "Example Actor", "Acting", null, 10.0, listOf(movie(1)))),
                    page = page,
                    totalPages = 1,
                    totalResults = 1
                )
            )
        override suspend fun getPersonProfile(personId: Int): Result<com.inventsolutions.cineverse.domain.model.PersonProfile> =
            Result.failure(UnsupportedOperationException("Person profiles are not used by this test fake"))
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class SearchMainDispatcherRule(
    val dispatcher: TestDispatcher = StandardTestDispatcher()
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(dispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}
