package com.inventsolutions.cineverse.feature.mylist.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inventsolutions.cineverse.domain.model.TvShowProgress
import com.inventsolutions.cineverse.domain.repository.FavoriteRepository
import com.inventsolutions.cineverse.domain.repository.TvEpisodeTrackingRepository
import com.inventsolutions.cineverse.domain.repository.TvShowCollectionRepository
import com.inventsolutions.cineverse.domain.usecase.GetTvShowDetailsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class MyListViewModel @Inject constructor(
    private val favoriteRepository: FavoriteRepository,
    private val tvShowCollectionRepository: TvShowCollectionRepository,
    private val getTvShowDetails: GetTvShowDetailsUseCase,
    private val tvEpisodeTrackingRepository: TvEpisodeTrackingRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(MyListUiState())
    val uiState: StateFlow<MyListUiState> = _uiState.asStateFlow()
    private val progressJobs = mutableMapOf<Int, Job>()

    init {
        viewModelScope.launch {
            favoriteRepository.getWatchlistMovies().collect { movies ->
                _uiState.update { it.copy(watchlist = movies) }
            }
        }
        viewModelScope.launch {
            favoriteRepository.getFavoriteMovies().collect { movies ->
                _uiState.update { it.copy(favorites = movies) }
            }
        }
        viewModelScope.launch {
            favoriteRepository.getWatchedMovies().collect { movies ->
                _uiState.update { it.copy(watched = movies) }
            }
        }
        viewModelScope.launch {
            tvShowCollectionRepository.observeWatchlistShows().collect { shows ->
                _uiState.update { it.copy(tvWatchlist = shows) }
                syncTvShowProgressObservers()
            }
        }
        viewModelScope.launch {
            tvShowCollectionRepository.observeFavoriteShows().collect { shows ->
                _uiState.update { it.copy(tvFavorites = shows) }
                syncTvShowProgressObservers()
            }
        }
        viewModelScope.launch {
            tvShowCollectionRepository.observeWatchedShows().collect { shows ->
                _uiState.update { it.copy(tvWatched = shows) }
                syncTvShowProgressObservers()
            }
        }
    }

    fun selectTab(tab: MyListTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun removeMovie(movieId: Int) {
        viewModelScope.launch {
            when (_uiState.value.selectedTab) {
                MyListTab.WATCHLIST -> favoriteRepository.removeFromWatchlist(movieId)
                MyListTab.FAVORITES -> favoriteRepository.removeFromFavorites(movieId)
                MyListTab.WATCHED -> favoriteRepository.removeFromWatched(movieId)
            }
        }
    }

    fun removeTvShow(tvShowId: Int) {
        viewModelScope.launch {
            when (_uiState.value.selectedTab) {
                MyListTab.WATCHLIST -> tvShowCollectionRepository.removeFromWatchlist(tvShowId)
                MyListTab.FAVORITES -> tvShowCollectionRepository.removeFromFavorites(tvShowId)
                MyListTab.WATCHED -> tvShowCollectionRepository.removeFromWatched(tvShowId)
            }
        }
    }
    /**
     * Shares one progress observer per saved show, including shows present in
     * multiple collections. Watched counts come from Room; the total comes
     * from the lightweight TV show details response.
     */
    private fun syncTvShowProgressObservers() {
        val savedShowIds = (
            _uiState.value.tvWatchlist +
                _uiState.value.tvFavorites +
                _uiState.value.tvWatched
            ).mapTo(mutableSetOf()) { it.id }

        val removedIds = progressJobs.keys - savedShowIds
        removedIds.forEach { id -> progressJobs.remove(id)?.cancel() }
        if (removedIds.isNotEmpty()) {
            _uiState.update { it.copy(tvShowProgress = it.tvShowProgress - removedIds) }
        }

        (savedShowIds - progressJobs.keys).forEach { tvShowId ->
            progressJobs[tvShowId] = viewModelScope.launch {
                val details = getTvShowDetails(tvShowId).getOrNull()
                val regularSeasonEpisodeCount = details?.seasons
                    ?.filter { it.seasonNumber > 0 }
                    ?.sumOf { it.episodeCount }
                    ?: 0
                val totalEpisodes = (regularSeasonEpisodeCount.takeIf { it > 0 }
                    ?: details?.numberOfEpisodes
                    ?: 0).coerceAtLeast(0)

                tvEpisodeTrackingRepository.observeWatchedEpisodeIds(tvShowId).collect { watchedIds ->
                    val watchedCount = if (totalEpisodes > 0) {
                        watchedIds.size.coerceAtMost(totalEpisodes)
                    } else {
                        watchedIds.size
                    }
                    _uiState.update { state ->
                        state.copy(
                            tvShowProgress = state.tvShowProgress + (
                                tvShowId to TvShowProgress(
                                    watchedEpisodes = watchedCount,
                                    totalEpisodes = totalEpisodes
                                )
                            )
                        )
                    }
                }
            }
        }
    }

}
