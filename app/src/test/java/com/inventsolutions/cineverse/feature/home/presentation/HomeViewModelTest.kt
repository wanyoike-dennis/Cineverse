package com.inventsolutions.cineverse.feature.home.presentation

import com.inventsolutions.cineverse.domain.model.Movie
import com.inventsolutions.cineverse.domain.model.MovieGenre
import com.inventsolutions.cineverse.domain.model.MovieDetails
import com.inventsolutions.cineverse.domain.model.PagedResult
import com.inventsolutions.cineverse.domain.model.Person
import com.inventsolutions.cineverse.domain.repository.MovieRepository
import com.inventsolutions.cineverse.domain.repository.FavoriteRepository
import com.inventsolutions.cineverse.domain.model.MovieCollectionEntry
import com.inventsolutions.cineverse.domain.model.MovieCollectionState
import com.inventsolutions.cineverse.domain.usecase.GetHomeDiscoveryUseCase
import com.inventsolutions.cineverse.domain.usecase.GetMoviesByGenreUseCase
import com.inventsolutions.cineverse.domain.usecase.GetPopularMoviesUseCase
import com.inventsolutions.cineverse.domain.usecase.GetPersonalizedRecommendationsUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import java.io.IOException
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
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun loadsAllDiscoverySections() = runTest {
        val repository = FakeMovieRepository()
        val viewModel = repository.createViewModel()

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals("Movie 1", state.trending.single().title)
        assertEquals("Movie 1", state.popular.single().title)
        assertEquals("Movie 1", state.topRated.single().title)
        assertEquals("Movie 1", state.nowPlaying.single().title)
        assertEquals("Movie 1", state.upcoming.single().title)
        assertEquals("Action", state.genres.single().name)
        assertEquals("Movie 1", state.recommendations.single().title)
        assertFalse(state.isLoadingRecommendations)
        assertTrue(state.errors.isEmpty())
    }

    @Test
    fun keepsSuccessfulSectionsWhenAnotherCategoryFails() = runTest {
        val repository = FakeMovieRepository().apply {
            trendingResult = Result.failure(IOException("Trending unavailable"))
        }
        val viewModel = repository.createViewModel()

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertTrue(state.trending.isEmpty())
        assertEquals("Movie 1", state.popular.single().title)
        assertTrue(state.errors.containsKey("trending"))
        assertFalse(state.errors.containsKey("popular"))
        assertTrue(state.hasAnyContent)
    }

    @Test
    fun exposesEmptyStateWhenEveryCategoryIsEmpty() = runTest {
        val repository = FakeMovieRepository().apply {
            emptyAllCategories()
        }
        val viewModel = repository.createViewModel()

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertFalse(state.hasAnyContent)
        assertTrue(state.trending.isEmpty())
        assertTrue(state.genres.isEmpty())
    }

    @Test
    fun refreshRecoversAfterInitialCategoryFailure() = runTest {
        val repository = FakeMovieRepository().apply {
            trendingResult = Result.failure(IOException("Temporary failure"))
        }
        val viewModel = repository.createViewModel()
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.errors.containsKey("trending"))

        repository.trendingResult = Result.success(listOf(movie(2)))
        viewModel.refresh()
        advanceUntilIdle()

        assertEquals("Movie 2", viewModel.uiState.value.trending.single().title)
        assertFalse(viewModel.uiState.value.errors.containsKey("trending"))
    }

    @Test
    fun selectingAndDeselectingGenreUpdatesResults() = runTest {
        val repository = FakeMovieRepository()
        val viewModel = repository.createViewModel()
        advanceUntilIdle()
        val action = MovieGenre(id = 28, name = "Action")

        viewModel.selectGenre(action)
        advanceUntilIdle()

        assertEquals(action, viewModel.uiState.value.selectedGenre)
        assertEquals("Movie 1", viewModel.uiState.value.genreMovies.single().title)
        assertFalse(viewModel.uiState.value.isLoadingGenre)

        viewModel.selectGenre(action)
        advanceUntilIdle()

        assertEquals(null, viewModel.uiState.value.selectedGenre)
        assertTrue(viewModel.uiState.value.genreMovies.isEmpty())
        assertFalse(viewModel.uiState.value.isLoadingGenre)
    }

    @Test
    fun selectedGenreCanBeRetriedAfterFailure() = runTest {
        val repository = FakeMovieRepository().apply {
            genreResult = Result.failure(IOException("Genre unavailable"))
        }
        val viewModel = repository.createViewModel()
        advanceUntilIdle()
        val action = MovieGenre(id = 28, name = "Action")

        viewModel.selectGenre(action)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.errors.containsKey("genre_results"))

        repository.genreResult = Result.success(listOf(movie(3)))
        viewModel.retrySelectedGenre()
        advanceUntilIdle()

        assertEquals("Movie 3", viewModel.uiState.value.genreMovies.single().title)
        assertFalse(viewModel.uiState.value.errors.containsKey("genre_results"))
    }

    @Test
    fun loadsNextPopularPageAndStopsWhenPageIsShort() = runTest {
        val repository = FakeMovieRepository().apply {
            popularResult = Result.success((1..20).map(::movie))
            popularPages[2] = Result.success(listOf(movie(21)))
        }
        val viewModel = repository.createViewModel()
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.canLoadMorePopular)

        viewModel.loadMorePopular()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(21, state.popular.size)
        assertEquals(2, state.popularPage)
        assertFalse(state.canLoadMorePopular)
        assertFalse(state.isLoadingMorePopular)
    }

    @Test
    fun retriesFailedPopularPaginationWithoutResettingExistingMovies() = runTest {
        val repository = FakeMovieRepository().apply {
            popularResult = Result.success((1..20).map(::movie))
            popularPages[2] = Result.failure(IOException("Page unavailable"))
        }
        val viewModel = repository.createViewModel()
        advanceUntilIdle()

        viewModel.loadMorePopular()
        advanceUntilIdle()
        assertEquals(20, viewModel.uiState.value.popular.size)
        assertTrue(viewModel.uiState.value.errors.containsKey("popular"))

        repository.popularPages[2] = Result.success(listOf(movie(21)))
        viewModel.retryPopular()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(21, state.popular.size)
        assertEquals(2, state.popularPage)
        assertFalse(state.errors.containsKey("popular"))
    }

    @Test
    fun retriesInitialPopularFailureByRefreshingFeed() = runTest {
        val repository = FakeMovieRepository().apply {
            popularResult = Result.failure(IOException("Popular unavailable"))
        }
        val viewModel = repository.createViewModel()
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.errors.containsKey("popular"))

        repository.popularResult = Result.success(listOf(movie(9)))
        viewModel.retryPopular()
        advanceUntilIdle()

        assertEquals("Movie 9", viewModel.uiState.value.popular.single().title)
        assertFalse(viewModel.uiState.value.errors.containsKey("popular"))
    }

    private fun FakeMovieRepository.createViewModel() = HomeViewModel(
        getHomeDiscovery = GetHomeDiscoveryUseCase(this),
        getPopularMovies = GetPopularMoviesUseCase(this),
        getMoviesByGenre = GetMoviesByGenreUseCase(this),
        favoriteRepository = FakeFavoriteRepository(),
        getPersonalizedRecommendations = GetPersonalizedRecommendationsUseCase(this)
    )

    private class FakeFavoriteRepository : FavoriteRepository {
        override fun getFavoriteMovies(): Flow<List<Movie>> = MutableStateFlow(emptyList())
        override fun getWatchlistMovies(): Flow<List<Movie>> = MutableStateFlow(emptyList())
        override fun getWatchedMovies(): Flow<List<Movie>> = MutableStateFlow(emptyList())
        override fun observeCollectionEntries(): Flow<List<MovieCollectionEntry>> = MutableStateFlow(emptyList())
        override fun observeCollectionState(movieId: Int): Flow<MovieCollectionState> = MutableStateFlow(MovieCollectionState())
        override suspend fun addToFavorites(movie: Movie) = Unit
        override suspend fun removeFromFavorites(movieId: Int) = Unit
        override suspend fun isFavorite(movieId: Int) = false
        override suspend fun addToWatchlist(movie: Movie) = Unit
        override suspend fun removeFromWatchlist(movieId: Int) = Unit
        override suspend fun addToWatched(movie: Movie) = Unit
        override suspend fun removeFromWatched(movieId: Int) = Unit
        override suspend fun setPersonalRating(movie: Movie, rating: Int?) = Unit
    }

    private class FakeMovieRepository : MovieRepository {
        var trendingResult = Result.success(listOf(movie(1)))
        var popularResult = Result.success(listOf(movie(1)))
        var topRatedResult = Result.success(listOf(movie(1)))
        var nowPlayingResult = Result.success(listOf(movie(1)))
        var upcomingResult = Result.success(listOf(movie(1)))
        var genresResult = Result.success(listOf(MovieGenre(28, "Action")))
        var genreResult = Result.success(listOf(movie(1)))
        val popularPages = mutableMapOf<Int, Result<List<Movie>>>()

        fun emptyAllCategories() {
            trendingResult = Result.success(emptyList())
            popularResult = Result.success(emptyList())
            topRatedResult = Result.success(emptyList())
            nowPlayingResult = Result.success(emptyList())
            upcomingResult = Result.success(emptyList())
            genresResult = Result.success(emptyList())
        }

        override suspend fun getTrendingMovies() = trendingResult
        override suspend fun getPopularMovies(page: Int) =
            if (page == 1) popularResult else popularPages[page] ?: Result.success(emptyList())
        override suspend fun getTopRatedMovies(page: Int) = topRatedResult
        override suspend fun getUpcomingMovies(page: Int) = upcomingResult
        override suspend fun getNowPlayingMovies(page: Int) = nowPlayingResult
        override suspend fun getMovieGenres() = genresResult
        override suspend fun discoverMoviesByGenre(genreId: Int, page: Int) = genreResult
        override suspend fun getMovieDetails(movieId: Int): Result<MovieDetails> =
            Result.success(
                MovieDetails(
                    movie = movie(movieId),
                    originalTitle = "",
                    tagline = "",
                    status = "",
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
            )
        override suspend fun discoverMovies(filters: com.inventsolutions.cineverse.domain.model.MovieDiscoveryFilters, page: Int): Result<PagedResult<Movie>> = Result.success(PagedResult(emptyList(), page, 0, 0))
        override suspend fun searchMovies(query: String, page: Int): Result<PagedResult<Movie>> = Result.success(PagedResult(emptyList(), page, 0, 0))
        override suspend fun searchPeople(query: String, page: Int): Result<PagedResult<Person>> = Result.success(PagedResult(emptyList(), page, 0, 0))
        override suspend fun getPersonProfile(personId: Int): Result<com.inventsolutions.cineverse.domain.model.PersonProfile> =
            Result.failure(UnsupportedOperationException("Person profiles are not used by this test fake"))
    }

    private companion object {
        fun movie(id: Int) = Movie(
            id = id,
            title = "Movie $id",
            overview = "Overview $id",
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
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    val dispatcher: TestDispatcher = StandardTestDispatcher()
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(dispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}
