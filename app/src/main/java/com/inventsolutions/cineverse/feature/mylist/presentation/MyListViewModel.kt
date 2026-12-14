package com.inventsolutions.cineverse.feature.mylist.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inventsolutions.cineverse.domain.repository.FavoriteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class MyListViewModel @Inject constructor(
    private val favoriteRepository: FavoriteRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(MyListUiState())
    val uiState: StateFlow<MyListUiState> = _uiState.asStateFlow()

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
}
