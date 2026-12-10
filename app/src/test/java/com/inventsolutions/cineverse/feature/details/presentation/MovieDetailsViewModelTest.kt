package com.inventsolutions.cineverse.feature.details.presentation

import androidx.lifecycle.SavedStateHandle
import com.inventsolutions.cineverse.domain.model.Movie
import com.inventsolutions.cineverse.domain.model.MovieDetails
import com.inventsolutions.cineverse.domain.model.MovieGenre
import com.inventsolutions.cineverse.domain.model.MovieDiscoveryFilters
import com.inventsolutions.cineverse.domain.model.PagedResult
import com.inventsolutions.cineverse.domain.model.Person
import com.inventsolutions.cineverse.domain.repository.MovieRepository
import com.inventsolutions.cineverse.domain.usecase.GetMovieDetailsUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestRule
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class MovieDetailsViewModelTest {
    @get:Rule
    val mainDispatcherRule: TestRule = DetailsMainDispatcherRule()

    @Test
    fun loadsDetailsForMovieIdFromNavigationArguments() = runTest {
        val repository = FakeMovieRepository(Result.success(details(42)))
        val viewModel = createViewModel(repository)

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.error)
        assertNotNull(state.details)
        assertEquals(42, state.details?.movie?.id)
        assertEquals("Movie 42", state.details?.movie?.title)
    }

    @Test
    fun exposesErrorWhenDetailsRequestFails() = runTest {
        val repository = FakeMovieRepository(Result.failure(IOException("Network unavailable")))
        val viewModel = createViewModel(repository)

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.details)
        assertTrue(state.error?.contains("Network unavailable") == true)
    }

    private fun createViewModel(repository: FakeMovieRepository) = MovieDetailsViewModel(
        savedStateHandle = SavedStateHandle(mapOf("movieId" to 42)),
        getMovieDetails = GetMovieDetailsUseCase(repository)
    )

    private class FakeMovieRepository(
        private val detailsResult: Result<MovieDetails>
    ) : MovieRepository {
        override suspend fun getTrendingMovies() = Result.success(emptyList<Movie>())
        override suspend fun getPopularMovies(page: Int) = Result.success(emptyList<Movie>())
        override suspend fun getTopRatedMovies(page: Int) = Result.success(emptyList<Movie>())
        override suspend fun getUpcomingMovies(page: Int) = Result.success(emptyList<Movie>())
        override suspend fun getNowPlayingMovies(page: Int) = Result.success(emptyList<Movie>())
        override suspend fun getMovieGenres() = Result.success(emptyList<MovieGenre>())
        override suspend fun discoverMoviesByGenre(genreId: Int, page: Int) = Result.success(emptyList<Movie>())
        override suspend fun getMovieDetails(movieId: Int) = detailsResult
        override suspend fun discoverMovies(filters: MovieDiscoveryFilters, page: Int) = Result.success(PagedResult(emptyList<Movie>(), page, 0, 0))
        override suspend fun searchMovies(query: String, page: Int) = Result.success(PagedResult(emptyList<Movie>(), page, 0, 0))
        override suspend fun searchPeople(query: String, page: Int) = Result.success(PagedResult(emptyList<Person>(), page, 0, 0))
    }

    private companion object {
        fun details(id: Int) = MovieDetails(
            movie = Movie(id, "Movie $id", "Overview", null, null, null, 7.5, 10, emptyList(), "en", 1.0, false),
            originalTitle = "Movie $id",
            tagline = "",
            status = "Released",
            runtimeMinutes = null,
            budget = 0,
            revenue = 0,
            genres = emptyList(),
            productionCompanies = emptyList(),
            productionCountries = emptyList(),
            spokenLanguages = emptyList(),
            cast = emptyList(),
            crew = emptyList(),
            trailers = emptyList(),
            similarMovies = emptyList(),
            recommendedMovies = emptyList()
        )
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
private class DetailsMainDispatcherRule(
    private val dispatcher: TestDispatcher = StandardTestDispatcher()
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(dispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}
