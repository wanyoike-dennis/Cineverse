package com.inventsolutions.cineverse.feature.tvdetails.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inventsolutions.cineverse.domain.model.TvShow
import com.inventsolutions.cineverse.domain.model.TvShowCollectionState
import com.inventsolutions.cineverse.domain.repository.TvShowCollectionRepository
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
    private val tvShowCollectionRepository: TvShowCollectionRepository
) : ViewModel() {
    private val tvShowId: Int = checkNotNull(savedStateHandle["tvShowId"])
    private val _uiState = MutableStateFlow(TvShowDetailsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        observeCollection()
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

    fun selectSeason(seasonNumber: Int) {
        if (_uiState.value.selectedSeasonNumber == seasonNumber &&
            (_uiState.value.seasonDetails != null || _uiState.value.isLoadingSeason)
        ) return
        loadSeason(seasonNumber)
    }

    private fun observeCollection() {
        viewModelScope.launch {
            tvShowCollectionRepository.observeCollectionState(tvShowId).collect { collection ->
                _uiState.update { it.copy(collection = collection) }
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
                it.copy(isLoading = true, details = null, error = null, selectedSeasonNumber = null, seasonDetails = null, seasonError = null)
            }
            getTvShowDetails(tvShowId).fold(
                onSuccess = { details ->
                    val firstSeason = details.seasons.firstOrNull { it.seasonNumber > 0 }
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            details = details,
                            selectedSeasonNumber = firstSeason?.seasonNumber
                        )
                    }
                    firstSeason?.let { loadSeason(it.seasonNumber) }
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
                    _uiState.update {
                        if (it.selectedSeasonNumber == seasonNumber) {
                            it.copy(isLoadingSeason = false, seasonDetails = season)
                        } else it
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
