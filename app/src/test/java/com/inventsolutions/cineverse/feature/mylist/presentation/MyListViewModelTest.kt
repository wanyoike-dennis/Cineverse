package com.inventsolutions.cineverse.feature.mylist.presentation

import com.inventsolutions.cineverse.domain.model.Movie
import com.inventsolutions.cineverse.domain.model.MovieCollectionEntry
import com.inventsolutions.cineverse.domain.model.MovieCollectionState
import com.inventsolutions.cineverse.domain.model.TvShow
import com.inventsolutions.cineverse.domain.model.TvShowCollectionState
import com.inventsolutions.cineverse.domain.model.TvEpisode
import com.inventsolutions.cineverse.domain.model.TvEpisodeDetails
import com.inventsolutions.cineverse.domain.model.TvGenre
import com.inventsolutions.cineverse.domain.model.TvSeasonDetails
import com.inventsolutions.cineverse.domain.model.TvShowDetails
import com.inventsolutions.cineverse.domain.model.PagedResult
import com.inventsolutions.cineverse.domain.repository.FavoriteRepository
import com.inventsolutions.cineverse.domain.repository.TvShowCollectionRepository
import com.inventsolutions.cineverse.domain.repository.TvEpisodeTrackingRepository
import com.inventsolutions.cineverse.domain.repository.TvShowRepository
import com.inventsolutions.cineverse.domain.usecase.GetTvShowDetailsUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MyListViewModelTest {

    @Test
    fun observesTvCollectionsAndRemovesShowFromCollection() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val show = tvShow(42)
            val tvRepository = FakeTvShowCollectionRepository(watchlist = listOf(show))
            val viewModel = createViewModel(tvRepository, listOf(show), watchedIds = setOf(100, 101, 102))
            advanceUntilIdle()

            assertEquals(listOf(show), viewModel.uiState.value.tvWatchlist)

            assertEquals(listOf(show), viewModel.uiState.value.visibleTvShows)
            val initialProgress = viewModel.uiState.value.tvShowProgress.getValue(show.id)
            assertEquals(3, initialProgress.watchedEpisodes)
            assertEquals(10, initialProgress.totalEpisodes)

            viewModel.removeTvShow(show.id)
            advanceUntilIdle()

            assertTrue(tvRepository.watchlist.value.isEmpty())
            assertTrue(viewModel.uiState.value.visibleTvShows.isEmpty())
            assertTrue(viewModel.uiState.value.tvShowProgress.isEmpty())
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun switchingCollectionTabShowsTheMatchingTvCollectionAlongsideMovieCollections() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val favorite = tvShow(7)
            val watched = tvShow(8)
            val viewModel = createViewModel(
                FakeTvShowCollectionRepository(favorites = listOf(favorite), watched = listOf(watched)),
                listOf(favorite, watched)
            )
            advanceUntilIdle()

            viewModel.selectTab(MyListTab.FAVORITES)
            assertEquals(listOf(favorite), viewModel.uiState.value.visibleTvShows)

            viewModel.selectTab(MyListTab.WATCHED)
            assertEquals(listOf(watched), viewModel.uiState.value.visibleTvShows)
        } finally {
            Dispatchers.resetMain()
        }
    }


    @Test
    fun progressObserverUpdatesWhenWatchedEpisodesChange() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val show = tvShow(99)
            val tracking = FakeTvEpisodeTrackingRepository()
            val viewModel = createViewModel(
                FakeTvShowCollectionRepository(watchlist = listOf(show)),
                listOf(show),
                trackingRepository = tracking
            )
            advanceUntilIdle()

            tracking.setWatchedIds(show.id, setOf(1, 2, 3, 4))
            advanceUntilIdle()

            val progress = viewModel.uiState.value.tvShowProgress.getValue(show.id)
            assertEquals(4, progress.watchedEpisodes)
            assertEquals(10, progress.totalEpisodes)
            assertEquals(0.4f, progress.progressFraction, 0.001f)
        } finally {
            Dispatchers.resetMain()
        }
    }

    private fun createViewModel(
        tvRepository: FakeTvShowCollectionRepository,
        shows: List<TvShow>,
        watchedIds: Set<Int> = emptySet(),
        trackingRepository: FakeTvEpisodeTrackingRepository = FakeTvEpisodeTrackingRepository(
            shows.associate { it.id to watchedIds }
        )
    ): MyListViewModel {
        val details = shows.associate { show ->
            show.id to TvShowDetails(
                show = show,
                originalName = show.name,
                tagline = "",
                status = "Returning Series",
                type = "Scripted",
                lastAirDate = null,
                episodeRunTimeMinutes = emptyList(),
                numberOfSeasons = 1,
                numberOfEpisodes = 10,
                inProduction = true,
                genres = emptyList(),
                seasons = emptyList(),
                cast = emptyList(),
                crew = emptyList(),
                trailers = emptyList(),
                similarShows = emptyList(),
                recommendedShows = emptyList()
            )
        }
        return MyListViewModel(
            FakeFavoriteRepository(),
            tvRepository,
            GetTvShowDetailsUseCase(FakeTvShowRepository(details)),
            trackingRepository
        )
    }

    private fun tvShow(id: Int) = TvShow(
        id = id,
        name = "Series $id",
        overview = "",
        posterPath = null,
        backdropPath = null,
        firstAirDate = "2024-01-01",
        voteAverage = 8.0,
        voteCount = 100,
        genreIds = emptyList(),
        originalLanguage = "en",
        originCountry = listOf("US"),
        popularity = 10.0
    )

    private class FakeFavoriteRepository : FavoriteRepository {
        override fun getFavoriteMovies(): Flow<List<Movie>> = flowOf(emptyList())
        override fun getWatchlistMovies(): Flow<List<Movie>> = flowOf(emptyList())
        override fun getWatchedMovies(): Flow<List<Movie>> = flowOf(emptyList())
        override fun observeCollectionEntries(): Flow<List<MovieCollectionEntry>> = flowOf(emptyList())
        override fun observeCollectionState(movieId: Int): Flow<MovieCollectionState> = flowOf(MovieCollectionState())
        override suspend fun addToFavorites(movie: Movie) = Unit
        override suspend fun removeFromFavorites(movieId: Int) = Unit
        override suspend fun isFavorite(movieId: Int): Boolean = false
        override suspend fun addToWatchlist(movie: Movie) = Unit
        override suspend fun removeFromWatchlist(movieId: Int) = Unit
        override suspend fun addToWatched(movie: Movie) = Unit
        override suspend fun removeFromWatched(movieId: Int) = Unit
        override suspend fun setPersonalRating(movie: Movie, rating: Int?) = Unit
    }

    private class FakeTvShowCollectionRepository(
        watchlist: List<TvShow> = emptyList(),
        favorites: List<TvShow> = emptyList(),
        watched: List<TvShow> = emptyList()
    ) : TvShowCollectionRepository {
        val watchlist = MutableStateFlow(watchlist)
        private val favorites = MutableStateFlow(favorites)
        private val watched = MutableStateFlow(watched)

        override fun observeFavoriteShows(): Flow<List<TvShow>> = favorites
        override fun observeWatchlistShows(): Flow<List<TvShow>> = watchlist
        override fun observeWatchedShows(): Flow<List<TvShow>> = watched
        override fun observeCollectionState(tvShowId: Int): Flow<TvShowCollectionState> =
            flowOf(TvShowCollectionState())

        override suspend fun addToFavorites(show: TvShow) { favorites.value = favorites.value + show }
        override suspend fun removeFromFavorites(tvShowId: Int) {
            favorites.value = favorites.value.filterNot { it.id == tvShowId }
        }
        override suspend fun addToWatchlist(show: TvShow) { watchlist.value = watchlist.value + show }
        override suspend fun removeFromWatchlist(tvShowId: Int) {
            watchlist.value = watchlist.value.filterNot { it.id == tvShowId }
        }
        override suspend fun addToWatched(show: TvShow) { watched.value = watched.value + show }
        override suspend fun removeFromWatched(tvShowId: Int) {
            watched.value = watched.value.filterNot { it.id == tvShowId }
        }
        override suspend fun setPersonalRating(show: TvShow, rating: Int?) = Unit
    }
    private class FakeTvEpisodeTrackingRepository(
        initial: Map<Int, Set<Int>> = emptyMap()
    ) : TvEpisodeTrackingRepository {
        private val states = initial.mapValues { MutableStateFlow(it.value) }.toMutableMap()

        override fun observeWatchedEpisodeIds(tvShowId: Int): Flow<Set<Int>> =
            states.getOrPut(tvShowId) { MutableStateFlow(emptySet()) }

        override suspend fun setEpisodeWatched(tvShowId: Int, episode: TvEpisode, watched: Boolean) {
            val state = states.getOrPut(tvShowId) { MutableStateFlow(emptySet()) }
            state.value = if (watched) state.value + episode.id else state.value - episode.id
        }

        fun setWatchedIds(tvShowId: Int, ids: Set<Int>) {
            states.getOrPut(tvShowId) { MutableStateFlow(emptySet()) }.value = ids
        }
    }

    private class FakeTvShowRepository(
        private val details: Map<Int, TvShowDetails>
    ) : TvShowRepository {
        override suspend fun getTrendingTvShows() = Result.success(emptyList<TvShow>())
        override suspend fun getPopularTvShows(page: Int) = Result.success(emptyList<TvShow>())
        override suspend fun getTopRatedTvShows(page: Int) = Result.success(emptyList<TvShow>())
        override suspend fun getAiringTodayTvShows(page: Int) = Result.success(emptyList<TvShow>())
        override suspend fun getOnTheAirTvShows(page: Int) = Result.success(emptyList<TvShow>())
        override suspend fun getTvGenres() = Result.success(emptyList<TvGenre>())
        override suspend fun discoverTvShowsByGenre(genreId: Int, page: Int) = Result.success(emptyList<TvShow>())
        override suspend fun searchTvShows(query: String, page: Int) =
            Result.success(PagedResult(emptyList<TvShow>(), page, 0, 0))
        override suspend fun getTvShowDetails(tvShowId: Int) =
            details[tvShowId]?.let { Result.success(it) }
                ?: Result.failure(IllegalArgumentException("Unknown show"))
        override suspend fun getTvSeasonDetails(tvShowId: Int, seasonNumber: Int) =
            Result.failure<TvSeasonDetails>(UnsupportedOperationException())
        override suspend fun getTvEpisodeDetails(tvShowId: Int, seasonNumber: Int, episodeNumber: Int) =
            Result.failure<TvEpisodeDetails>(UnsupportedOperationException())
    }

}
