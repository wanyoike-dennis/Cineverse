package com.inventsolutions.cineverse.feature.home

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.inventsolutions.cineverse.core.designsystem.theme.CineverseTheme
import com.inventsolutions.cineverse.testing.ComposeTestActivity
import com.inventsolutions.cineverse.domain.model.Movie
import com.inventsolutions.cineverse.domain.model.MovieGenre
import com.inventsolutions.cineverse.domain.model.MovieDetails
import com.inventsolutions.cineverse.domain.model.MovieDiscoveryFilters
import com.inventsolutions.cineverse.domain.model.PagedResult
import com.inventsolutions.cineverse.domain.model.Person
import com.inventsolutions.cineverse.domain.repository.MovieRepository
import com.inventsolutions.cineverse.domain.usecase.GetHomeDiscoveryUseCase
import com.inventsolutions.cineverse.domain.usecase.GetMoviesByGenreUseCase
import com.inventsolutions.cineverse.domain.usecase.GetPopularMoviesUseCase
import com.inventsolutions.cineverse.feature.home.presentation.HomeScreen
import com.inventsolutions.cineverse.feature.home.presentation.HomeViewModel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComposeTestActivity>()

    @Test
    fun displaysHomeAndGenreSelectionResults() {
        val repository = FakeMovieRepository()
        val viewModel = repository.createViewModel()

        composeRule.setContent {
            CineverseTheme {
                HomeScreen(viewModel = viewModel)
            }
        }

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Trending today").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Trending today").assertIsDisplayed()
        composeRule.onNodeWithText("Explore by genre").assertIsDisplayed()
        composeRule.onNodeWithText("Action").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Action movies").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Action movies").assertIsDisplayed()

        composeRule.onNodeWithText("Action").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Action movies").fetchSemanticsNodes().isEmpty()
        }
    }

    @Test
    fun emptyHomeCanRecoverUsingTryAgain() {
        val repository = FakeMovieRepository().apply {
            showEmptyFeed = true
        }
        val viewModel = repository.createViewModel()

        composeRule.setContent {
            CineverseTheme {
                HomeScreen(viewModel = viewModel)
            }
        }

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Your discovery feed is taking a break")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Your discovery feed is taking a break").assertIsDisplayed()
        repository.showEmptyFeed = false
        composeRule.onNodeWithText("Try again").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Trending today").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Trending today").assertIsDisplayed()
    }

    private fun FakeMovieRepository.createViewModel() = HomeViewModel(
        getHomeDiscovery = GetHomeDiscoveryUseCase(this),
        getPopularMovies = GetPopularMoviesUseCase(this),
        getMoviesByGenre = GetMoviesByGenreUseCase(this)
    )

    private class FakeMovieRepository : MovieRepository {
        var showEmptyFeed = false
        private val sampleMovie = Movie(
            id = 1,
            title = "Sample movie",
            overview = "A sample movie for the Home UI test.",
            posterPath = null,
            backdropPath = null,
            releaseDate = "2026-01-01",
            voteAverage = 7.5,
            voteCount = 100,
            genreIds = listOf(28),
            originalLanguage = "en",
            popularity = 10.0,
            isAdult = false
        )

        override suspend fun getTrendingMovies() = Result.success(feed())
        override suspend fun getPopularMovies(page: Int) = Result.success(feed())
        override suspend fun getTopRatedMovies(page: Int) = Result.success(feed())
        override suspend fun getUpcomingMovies(page: Int) = Result.success(feed())
        override suspend fun getNowPlayingMovies(page: Int) = Result.success(feed())
        override suspend fun getMovieGenres() =
            Result.success(if (showEmptyFeed) emptyList() else listOf(MovieGenre(28, "Action")))
        override suspend fun discoverMoviesByGenre(genreId: Int, page: Int) =
            Result.success(feed())
        override suspend fun getMovieDetails(movieId: Int): Result<MovieDetails> =
            Result.success(
                MovieDetails(
                    movie = sampleMovie,
                    originalTitle = sampleMovie.title,
                    tagline = "",
                    status = "Released",
                    runtimeMinutes = null,
                    budget = 0L,
                    revenue = 0L,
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
            )
        override suspend fun discoverMovies(filters: MovieDiscoveryFilters, page: Int) = Result.success(PagedResult(feed(), page, 1, feed().size))
        override suspend fun searchMovies(query: String, page: Int) = Result.success(PagedResult(feed(), page, 1, feed().size))
        override suspend fun searchPeople(query: String, page: Int) = Result.success(PagedResult(emptyList<Person>(), page, 0, 0))

        private fun feed() = if (showEmptyFeed) emptyList() else listOf(sampleMovie)
    }
}
