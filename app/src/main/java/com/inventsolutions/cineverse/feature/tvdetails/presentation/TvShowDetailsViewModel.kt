package com.inventsolutions.cineverse.feature.tvdetails.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inventsolutions.cineverse.domain.model.TvEpisode
import com.inventsolutions.cineverse.domain.model.TvShow
import com.inventsolutions.cineverse.domain.model.TvShowCollectionState
import com.inventsolutions.cineverse.domain.repository.TvEpisodeTrackingRepository
import com.inventsolutions.cineverse.domain.repository.TvShowCollectionRepository
import com.inventsolutions.cineverse.domain.usecase.CalculateTvShowProgressUseCase
import com.inventsolutions.cineverse.domain.usecase.GetTvEpisodeDetailsUseCase
import com.inventsolutions.cineverse.domain.usecase.GetTvSeasonDetailsUseCase
import com.inventsolutions.cineverse.domain.usecase.GetTvShowDetailsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class TvShowDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getTvShowDetails: GetTvShowDetailsUseCase,
    private val getTvSeasonDetails: GetTvSeasonDetailsUseCase,
    private val getTvEpisodeDetails: GetTvEpisodeDetailsUseCase,
    private val tvShowCollectionRepository: TvShowCollectionRepository,
    private val tvEpisodeTrackingRepository: TvEpisodeTrackingRepository,
    private val calculateTvShowProgress: CalculateTvShowProgressUseCase
) : ViewModel() {
    private val tvShowId: Int = checkNotNull(savedStateHandle["tvShowId"])
    private val _uiState = MutableStateFlow(TvShowDetailsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        observeCollection()
        observeEpisodeTracking()
        load()
    }

    fun retry() = load()

    fun toggleFavorite() = updateCollection { show, state ->
        if (state.isFavorite) tvShowCollectionRepository.removeFromFavorites(show.id)
        else tvShowCollectionRepository.addToFavorites(show)
    }

    fun toggleWatchlist() = updateCollection { show, state ->
        if (state.isWatchlisted) tvShowCollectionRepository.removeFromWatchlist(show.id)
        else tvShowCollectionRepository.addToWatchlist(show)
    }

    fun toggleWatched() = updateCollection { show, state ->
        if (state.isWatched) tvShowCollectionRepository.removeFromWatched(show.id)
        else tvShowCollectionRepository.addToWatched(show)
    }

    fun setPersonalRating(rating: Int?) = updateCollection { show, _ ->
        tvShowCollectionRepository.setPersonalRating(show, rating)
    }

    fun openEpisode(episode: TvEpisode) {
        _uiState.update { it.copy(selectedEpisode = episode, episodeDetails = null, isLoadingEpisodeDetails = true, episodeDetailsError = null) }
        viewModelScope.launch {
            getTvEpisodeDetails(tvShowId, episode.seasonNumber, episode.episodeNumber).fold(
                onSuccess = { result ->
                    _uiState.update { state ->
                        if (state.selectedEpisode?.id == episode.id) state.copy(episodeDetails = result, isLoadingEpisodeDetails = false) else state
                    }
                },
                onFailure = { failure ->
                    _uiState.update { state ->
                        if (state.selectedEpisode?.id == episode.id) state.copy(isLoadingEpisodeDetails = false, episodeDetailsError = failure.message ?: "Episode details are unavailable. Check your connection and try again.") else state
                    }
                }
            )
        }
    }

    fun closeEpisode() {
        _uiState.update { it.copy(selectedEpisode = null, episodeDetails = null, isLoadingEpisodeDetails = false, episodeDetailsError = null) }
    }

    fun retryEpisodeDetails() {
        _uiState.value.selectedEpisode?.let(::openEpisode)
    }

    fun canNavigateEpisode(direction: Int): Boolean {
        val state = _uiState.value
        val current = state.selectedEpisode ?: return false
        val episodes = state.seasonDetailsByNumber.values.flatMap { it.episodes }
            .distinctBy { it.id }
            .sortedWith(compareBy<TvEpisode> { it.seasonNumber }.thenBy { it.episodeNumber })
        val index = episodes.indexOfFirst { it.id == current.id }
        return index >= 0 && episodes.getOrNull(index + direction) != null
    }

    fun navigateEpisode(direction: Int) {
        val state = _uiState.value
        val current = state.selectedEpisode ?: return
        val episodes = state.seasonDetailsByNumber.values.flatMap { it.episodes }
            .distinctBy { it.id }
            .sortedWith(compareBy<TvEpisode> { it.seasonNumber }.thenBy { it.episodeNumber })
        val index = episodes.indexOfFirst { it.id == current.id }
        if (index < 0) return
        val target = episodes.getOrNull(index + direction) ?: return
        openEpisode(target)
    }

    fun setEpisodeWatched(episode: TvEpisode, watched: Boolean) {
        viewModelScope.launch {
            tvEpisodeTrackingRepository.setEpisodeWatched(tvShowId, episode, watched)
        }
    }

    fun selectSeason(seasonNumber: Int) {
        val state = _uiState.value
        if (state.selectedSeasonNumber == seasonNumber &&
            (state.seasonDetails != null || state.isLoadingSeason)
        ) return

        val cachedSeason = state.seasonDetailsByNumber[seasonNumber]
        if (cachedSeason != null) {
            _uiState.update {
                it.copy(
                    selectedSeasonNumber = seasonNumber,
                    seasonDetails = cachedSeason,
                    isLoadingSeason = false,
                    seasonError = null
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    selectedSeasonNumber = seasonNumber,
                    seasonDetails = null,
                    isLoadingSeason = it.isLoadingSeasonCatalog,
                    seasonError = null
                )
            }
            if (!state.isLoadingSeasonCatalog) loadSeason(seasonNumber)
        }
    }

    private fun observeCollection() {
        viewModelScope.launch {
            tvShowCollectionRepository.observeCollectionState(tvShowId).collect { collection ->
                _uiState.update { it.copy(collection = collection) }
            }
        }
    }

    private fun observeEpisodeTracking() {
        viewModelScope.launch {
            tvEpisodeTrackingRepository.observeWatchedEpisodeIds(tvShowId).collect { watchedIds ->
                _uiState.update { state ->
                    state.copy(
                        watchedEpisodeIds = watchedIds,
                        showProgress = calculateTvShowProgress(
                            state.seasonDetailsByNumber.values,
                            watchedIds
                        )
                    )
                }
            }
        }
    }

    private fun updateCollection(
        action: suspend (TvShow, TvShowCollectionState) -> Unit
    ) {
        viewModelScope.launch {
            val show = _uiState.value.details?.show ?: return@launch
            action(show, _uiState.value.collection)
        }
    }

    private fun load() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    details = null,
                    error = null,
                    selectedSeasonNumber = null,
                    seasonDetails = null,
                    seasonDetailsByNumber = emptyMap(),
                    isLoadingSeason = false,
                    isLoadingSeasonCatalog = false,
                    seasonError = null,
                    showProgress = calculateTvShowProgress(emptyList(), it.watchedEpisodeIds)
                )
            }
            getTvShowDetails(tvShowId).fold(
                onSuccess = { details ->
                    val firstSeason = details.seasons
                        .filter { it.seasonNumber > 0 }
                        .minByOrNull { it.seasonNumber }
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            details = details,
                            selectedSeasonNumber = firstSeason?.seasonNumber,
                            isLoadingSeason = firstSeason != null,
                            isLoadingSeasonCatalog = firstSeason != null
                        )
                    }
                    if (firstSeason != null) loadSeasonCatalog(details)
                },
                onFailure = { failure ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = failure.message ?: "Unable to load TV show details. Please try again."
                        )
                    }
                }
            )
        }
    }

    /**
     * Loads regular seasons one at a time to avoid a burst of TMDB requests.
     * The selected season becomes visible as soon as its response arrives.
     */
    private suspend fun loadSeasonCatalog(details: com.inventsolutions.cineverse.domain.model.TvShowDetails) {
        val seasons = details.seasons
            .filter { it.seasonNumber > 0 }
            .distinctBy { it.seasonNumber }
            .sortedBy { it.seasonNumber }

        seasons.forEach { season ->
            getTvSeasonDetails(tvShowId, season.seasonNumber).fold(
                onSuccess = { seasonDetails ->
                    _uiState.update { state ->
                        val catalog = state.seasonDetailsByNumber + (season.seasonNumber to seasonDetails)
                        state.copy(
                            seasonDetailsByNumber = catalog,
                            seasonDetails = if (state.selectedSeasonNumber == season.seasonNumber) seasonDetails else state.seasonDetails,
                            isLoadingSeason = if (state.selectedSeasonNumber == season.seasonNumber) false else state.isLoadingSeason,
                            seasonError = if (state.selectedSeasonNumber == season.seasonNumber) null else state.seasonError,
                            showProgress = calculateTvShowProgress(catalog.values, state.watchedEpisodeIds)
                        )
                    }
                },
                onFailure = { failure ->
                    _uiState.update { state ->
                        if (state.selectedSeasonNumber == season.seasonNumber &&
                            state.seasonDetailsByNumber[season.seasonNumber] == null
                        ) {
                            state.copy(
                                isLoadingSeason = false,
                                seasonError = failure.message ?: "Unable to load this season."
                            )
                        } else state
                    }
                }
            )
        }

        _uiState.update { state ->
            state.copy(
                isLoadingSeasonCatalog = false,
                isLoadingSeason = if (state.seasonDetailsByNumber[state.selectedSeasonNumber] != null) false else state.isLoadingSeason,
                seasonError = if (
                    state.selectedSeasonNumber != null &&
                    state.seasonDetailsByNumber[state.selectedSeasonNumber] == null &&
                    state.seasonError == null
                ) "Unable to load this season. Please try again." else state.seasonError
            )
        }
    }

    private fun loadSeason(seasonNumber: Int) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    selectedSeasonNumber = seasonNumber,
                    seasonDetails = null,
                    isLoadingSeason = true,
                    seasonError = null
                )
            }
            getTvSeasonDetails(tvShowId, seasonNumber).fold(
                onSuccess = { season ->
                    _uiState.update { state ->
                        val catalog = state.seasonDetailsByNumber + (seasonNumber to season)
                        state.copy(
                            seasonDetailsByNumber = catalog,
                            seasonDetails = if (state.selectedSeasonNumber == seasonNumber) season else state.seasonDetails,
                            isLoadingSeason = if (state.selectedSeasonNumber == seasonNumber) false else state.isLoadingSeason,
                            seasonError = if (state.selectedSeasonNumber == seasonNumber) null else state.seasonError,
                            showProgress = calculateTvShowProgress(catalog.values, state.watchedEpisodeIds)
                        )
                    }
                },
                onFailure = { failure ->
                    _uiState.update {
                        if (it.selectedSeasonNumber == seasonNumber) {
                            it.copy(
                                isLoadingSeason = false,
                                seasonError = failure.message ?: "Unable to load this season."
                            )
                        } else it
                    }
                }
            )
        }
    }
}
