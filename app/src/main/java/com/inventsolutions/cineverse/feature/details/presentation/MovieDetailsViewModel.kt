package com.inventsolutions.cineverse.feature.details.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inventsolutions.cineverse.domain.model.Movie
import com.inventsolutions.cineverse.domain.repository.FavoriteRepository
import com.inventsolutions.cineverse.domain.usecase.GetMovieDetailsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class MovieDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getMovieDetails: GetMovieDetailsUseCase,
    private val favoriteRepository: FavoriteRepository
) : ViewModel() {
    private val movieId: Int = checkNotNull(savedStateHandle["movieId"])
    private val _uiState = MutableStateFlow(MovieDetailsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        observeCollection()
        load()
    }

    fun retry() = load()

    fun toggleFavorite() = updateCollection { movie, state ->
        if (state.isFavorite) favoriteRepository.removeFromFavorites(movie.id)
        else favoriteRepository.addToFavorites(movie)
    }

    fun toggleWatchlist() = updateCollection { movie, state ->
        if (state.isWatchlisted) favoriteRepository.removeFromWatchlist(movie.id)
        else favoriteRepository.addToWatchlist(movie)
    }

    fun toggleWatched() = updateCollection { movie, state ->
        if (state.isWatched) favoriteRepository.removeFromWatched(movie.id)
        else favoriteRepository.addToWatched(movie)
    }

    fun setPersonalRating(rating: Int?) = updateCollection { movie, _ ->
        favoriteRepository.setPersonalRating(movie, rating)
    }

    private fun observeCollection() {
        viewModelScope.launch {
            favoriteRepository.observeCollectionState(movieId).collect { collection ->
                _uiState.update { it.copy(collection = collection) }
            }
        }
    }

    private fun updateCollection(
        action: suspend (Movie, com.inventsolutions.cineverse.domain.model.MovieCollectionState) -> Unit
    ) {
        viewModelScope.launch {
            val details = _uiState.value.details ?: return@launch
            action(details.movie, _uiState.value.collection)
        }
    }

    private fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            getMovieDetails(movieId).fold(
                onSuccess = { _uiState.update { state -> state.copy(isLoading = false, details = it) } },
                onFailure = { _uiState.update { state -> state.copy(isLoading = false, error = it.message ?: "Unable to load movie details. Please try again.") } }
            )
        }
    }
}
