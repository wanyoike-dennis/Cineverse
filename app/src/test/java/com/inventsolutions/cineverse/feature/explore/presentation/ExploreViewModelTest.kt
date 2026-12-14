package com.inventsolutions.cineverse.feature.explore.presentation

import com.inventsolutions.cineverse.domain.model.Movie
import com.inventsolutions.cineverse.domain.model.MovieDetails
import com.inventsolutions.cineverse.domain.model.MovieDiscoveryFilters
import com.inventsolutions.cineverse.domain.model.MovieGenre
import com.inventsolutions.cineverse.domain.model.PagedResult
import com.inventsolutions.cineverse.domain.model.Person
import com.inventsolutions.cineverse.domain.repository.MovieRepository
import com.inventsolutions.cineverse.domain.usecase.DiscoverMoviesUseCase
import com.inventsolutions.cineverse.domain.usecase.GetMovieGenresUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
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
class ExploreViewModelTest {

    @get:Rule
    val mainDispatcherRule = ExploreMainDispatcherRule()

    @Test
    fun loadsGenresAndInitialDiscoveryResults() = runTest {
        val viewModel = createViewModel(FakeMovieRepository())

        advanceUntilIdle()

        assertEquals("Action", viewModel.uiState.value.genres.single().name)
        assertEquals("Movie 1", viewModel.uiState.value.movies.single().title)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun changingFiltersRequestsUpdatedDiscoveryResults() = runTest {
        val repository = FakeMovieRepository()
        val viewModel = createViewModel(repository)
        advanceUntilIdle()

        viewModel.selectGenre(MovieGenre(28, "Action"))
        advanceUntilIdle()
        viewModel.selectYear(2022)
        advanceUntilIdle()
        viewModel.selectMinimumRating(7.0)
        advanceUntilIdle()
        viewModel.selectSort(MovieDiscoveryFilters.SORT_RATING_DESC)
        advanceUntilIdle()

        assertEquals(28, repository.lastFilters?.genreId)
        assertEquals(2022, repository.lastFilters?.releaseYear)
        assertEquals(7.0, repository.lastFilters?.minimumRating)
        assertEquals(MovieDiscoveryFilters.SORT_RATING_DESC, repository.lastFilters?.sortBy)
    }

    @Test
    fun clearFiltersRestoresDefaultDiscoveryOptions() = runTest {
        val repository = FakeMovieRepository()
        val viewModel = createViewModel(repository)
        advanceUntilIdle()

        viewModel.selectGenre(MovieGenre(28, "Action"))
        viewModel.selectYear(2020)
        viewModel.selectMinimumRating(8.0)
        viewModel.clearFilters()
        advanceUntilIdle()

        assertEquals(null, viewModel.uiState.value.selectedGenre)
        assertEquals(null, viewModel.uiState.value.selectedYear)
        assertEquals(null, viewModel.uiState.value.minimumRating)
        assertEquals(MovieDiscoveryFilters.SORT_POPULARITY_DESC, repository.lastFilters?.sortBy)
    }

    @Test
    fun loadsNextDiscoveryPage() = runTest {
        val viewModel = createViewModel(FakeMovieRepository())
        advanceUntilIdle()

        viewModel.loadMore()
        advanceUntilIdle()

        assertEquals(2, viewModel.uiState.value.movies.size)
        assertEquals(2, viewModel.uiState.value.page)
        assertFalse(viewModel.uiState.value.hasNextPage)
    }

    private fun createViewModel(repository: FakeMovieRepository) = ExploreViewModel(
        getMovieGenres = GetMovieGenresUseCase(repository),
        discoverMovies = DiscoverMoviesUseCase(repository)
    )

    private class FakeMovieRepository : MovieRepository {
        var lastFilters: MovieDiscoveryFilters? = null

        private fun movie(id: Int) = Movie(
            id = id,
            title = "Movie $id",
            overview = "",
            posterPath = null,
            backdropPath = null,
            releaseDate = "2022-01-01",
            voteAverage = 7.0,
            voteCount = 10,
            genreIds = listOf(28),
            originalLanguage = "en",
            popularity = 10.0,
            isAdult = false
        )

        override suspend fun getTrendingMovies() = Result.success(emptyList<Movie>())
        override suspend fun getPopularMovies(page: Int) = Result.success(emptyList<Movie>())
        override suspend fun getTopRatedMovies(page: Int) = Result.success(emptyList<Movie>())
        override suspend fun getUpcomingMovies(page: Int) = Result.success(emptyList<Movie>())
        override suspend fun getNowPlayingMovies(page: Int) = Result.success(emptyList<Movie>())
        override suspend fun getMovieGenres() = Result.success(listOf(MovieGenre(28, "Action")))
        override suspend fun discoverMoviesByGenre(genreId: Int, page: Int) = Result.success(emptyList<Movie>())
        override suspend fun discoverMovies(filters: MovieDiscoveryFilters, page: Int): Result<PagedResult<Movie>> {
            lastFilters = filters
            return Result.success(PagedResult(listOf(movie(page)), page, 2, 2))
        }
        override suspend fun getMovieDetails(movieId: Int): Result<MovieDetails> =
            Result.failure(UnsupportedOperationException())
        override suspend fun searchMovies(query: String, page: Int) =
            Result.success(PagedResult(emptyList<Movie>(), page, 0, 0))
        override suspend fun searchPeople(query: String, page: Int) =
            Result.success(PagedResult(emptyList<Person>(), page, 0, 0))
        override suspend fun getPersonProfile(personId: Int): Result<com.inventsolutions.cineverse.domain.model.PersonProfile> =
            Result.failure(UnsupportedOperationException("Person profiles are not used by this test fake"))
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class ExploreMainDispatcherRule(
    val dispatcher: TestDispatcher = StandardTestDispatcher()
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(dispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}
