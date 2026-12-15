package com.inventsolutions.cineverse.feature.explore.presentation

import com.inventsolutions.cineverse.domain.model.PagedResult
import com.inventsolutions.cineverse.domain.model.TvEpisodeDetails
import com.inventsolutions.cineverse.domain.model.TvGenre
import com.inventsolutions.cineverse.domain.model.TvSeasonDetails
import com.inventsolutions.cineverse.domain.model.TvShow
import com.inventsolutions.cineverse.domain.model.TvShowDetails
import com.inventsolutions.cineverse.domain.repository.TvShowRepository
import com.inventsolutions.cineverse.domain.usecase.GetPopularTvShowsUseCase
import com.inventsolutions.cineverse.domain.usecase.GetTvGenresUseCase
import com.inventsolutions.cineverse.domain.usecase.GetTvShowsByGenreUseCase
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
class TvExploreViewModelTest {

    @get:Rule
    val mainDispatcherRule = TvExploreMainDispatcherRule()

    @Test
    fun loadsGenresAndPopularShowsInitially() = runTest {
        val viewModel = createViewModel(FakeTvShowRepository())

        advanceUntilIdle()

        assertEquals("Drama", viewModel.uiState.value.genres.single().name)
        assertEquals(20, viewModel.uiState.value.shows.size)
        assertEquals("Show 1", viewModel.uiState.value.shows.first().name)
        assertFalse(viewModel.uiState.value.isLoading)
        assertTrue(viewModel.uiState.value.canLoadMore)
    }

    @Test
    fun selectingGenreLoadsShowsForThatGenre() = runTest {
        val repository = FakeTvShowRepository()
        val viewModel = createViewModel(repository)
        advanceUntilIdle()

        val genre = TvGenre(18, "Drama")
        viewModel.selectGenre(genre)
        advanceUntilIdle()

        assertEquals(genre, viewModel.uiState.value.selectedGenre)
        assertEquals(18, repository.lastGenreId)
        assertEquals("Show 1", viewModel.uiState.value.shows.first().name)
    }

    @Test
    fun loadMoreAppendsNextPage() = runTest {
        val repository = FakeTvShowRepository()
        val viewModel = createViewModel(repository)
        advanceUntilIdle()

        viewModel.loadMore()
        advanceUntilIdle()

        assertEquals(21, viewModel.uiState.value.shows.size)
        assertEquals("Show 21", viewModel.uiState.value.shows.last().name)
        assertEquals(2, viewModel.uiState.value.page)
        assertFalse(viewModel.uiState.value.canLoadMore)
        assertFalse(viewModel.uiState.value.isLoadingMore)
    }

    @Test
    fun retryShowsRecoversAfterInitialFailure() = runTest {
        val repository = FakeTvShowRepository().apply { failPopular = true }
        val viewModel = createViewModel(repository)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.error != null)
        assertTrue(viewModel.uiState.value.shows.isEmpty())

        repository.failPopular = false
        viewModel.retryShows()
        advanceUntilIdle()

        assertEquals("Show 1", viewModel.uiState.value.shows.first().name)
        assertEquals(null, viewModel.uiState.value.error)
    }

    @Test
    fun retryGenresRecoversAfterGenreFailure() = runTest {
        val repository = FakeTvShowRepository().apply { failGenres = true }
        val viewModel = createViewModel(repository)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.genreError != null)

        repository.failGenres = false
        viewModel.retryGenres()
        advanceUntilIdle()

        assertEquals("Drama", viewModel.uiState.value.genres.single().name)
        assertEquals(null, viewModel.uiState.value.genreError)
    }

    private fun createViewModel(repository: FakeTvShowRepository) = TvExploreViewModel(
        getPopular = GetPopularTvShowsUseCase(repository),
        getGenres = GetTvGenresUseCase(repository),
        getByGenre = GetTvShowsByGenreUseCase(repository)
    )

    private class FakeTvShowRepository : TvShowRepository {
        var lastGenreId: Int? = null
        var failPopular = false
        var failGenres = false

        private fun show(id: Int) = TvShow(
            id = id,
            name = "Show $id",
            overview = "Test TV show",
            posterPath = null,
            backdropPath = null,
            firstAirDate = "2026-01-01",
            voteAverage = 8.0,
            voteCount = 100,
            genreIds = listOf(18),
            originalLanguage = "en",
            originCountry = listOf("US"),
            popularity = 10.0
        )

        override suspend fun getTrendingTvShows(): Result<List<TvShow>> =
            Result.success(emptyList())

        override suspend fun getPopularTvShows(page: Int): Result<List<TvShow>> {
            if (failPopular) return Result.failure(IllegalStateException("Popular shows unavailable"))
            return Result.success(if (page == 1) (1..20).map(::show) else listOf(show(21)))
        }

        override suspend fun getTopRatedTvShows(page: Int): Result<List<TvShow>> =
            Result.success(emptyList())

        override suspend fun getAiringTodayTvShows(page: Int): Result<List<TvShow>> =
            Result.success(emptyList())

        override suspend fun getOnTheAirTvShows(page: Int): Result<List<TvShow>> =
            Result.success(emptyList())

        override suspend fun getTvGenres(): Result<List<TvGenre>> {
            if (failGenres) return Result.failure(IllegalStateException("TV genres unavailable"))
            return Result.success(listOf(TvGenre(18, "Drama")))
        }

        override suspend fun discoverTvShowsByGenre(genreId: Int, page: Int): Result<List<TvShow>> {
            lastGenreId = genreId
            return Result.success(if (page == 1) (1..20).map(::show) else listOf(show(21)))
        }

        override suspend fun searchTvShows(query: String, page: Int): Result<PagedResult<TvShow>> =
            Result.success(PagedResult(emptyList(), page, 0, 0))

        override suspend fun getTvShowDetails(tvShowId: Int): Result<TvShowDetails> =
            Result.failure(UnsupportedOperationException())

        override suspend fun getTvSeasonDetails(tvShowId: Int, seasonNumber: Int): Result<TvSeasonDetails> =
            Result.failure(UnsupportedOperationException())

        override suspend fun getTvEpisodeDetails(
            tvShowId: Int,
            seasonNumber: Int,
            episodeNumber: Int
        ): Result<TvEpisodeDetails> = Result.failure(UnsupportedOperationException())
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class TvExploreMainDispatcherRule(
    val dispatcher: TestDispatcher = StandardTestDispatcher()
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(dispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}
