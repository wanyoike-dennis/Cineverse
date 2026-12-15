package com.inventsolutions.cineverse.feature.mylist.presentation

import com.inventsolutions.cineverse.domain.model.Movie
import com.inventsolutions.cineverse.domain.model.MovieCollectionEntry
import com.inventsolutions.cineverse.domain.model.MovieCollectionState
import com.inventsolutions.cineverse.domain.model.TvShow
import com.inventsolutions.cineverse.domain.model.TvShowCollectionState
import com.inventsolutions.cineverse.domain.repository.FavoriteRepository
import com.inventsolutions.cineverse.domain.repository.TvShowCollectionRepository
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
    fun observesTvCollectionsAndRemovesShowFromSelectedCollection() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val show = tvShow(42)
            val tvRepository = FakeTvShowCollectionRepository(watchlist = listOf(show))
            val viewModel = MyListViewModel(FakeFavoriteRepository(), tvRepository)
            advanceUntilIdle()

            assertEquals(listOf(show), viewModel.uiState.value.tvWatchlist)

            viewModel.selectMedia(MyListMedia.TV_SHOWS)
            assertEquals(listOf(show), viewModel.uiState.value.visibleTvShows)

            viewModel.removeTvShow(show.id)
            advanceUntilIdle()

            assertTrue(tvRepository.watchlist.value.isEmpty())
            assertTrue(viewModel.uiState.value.visibleTvShows.isEmpty())
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun switchingCollectionTabShowsTheMatchingTvCollection() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val favorite = tvShow(7)
            val watched = tvShow(8)
            val viewModel = MyListViewModel(
                FakeFavoriteRepository(),
                FakeTvShowCollectionRepository(favorites = listOf(favorite), watched = listOf(watched))
            )
            advanceUntilIdle()

            viewModel.selectMedia(MyListMedia.TV_SHOWS)
            viewModel.selectTab(MyListTab.FAVORITES)
            assertEquals(listOf(favorite), viewModel.uiState.value.visibleTvShows)

            viewModel.selectTab(MyListTab.WATCHED)
            assertEquals(listOf(watched), viewModel.uiState.value.visibleTvShows)
        } finally {
            Dispatchers.resetMain()
        }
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
}
