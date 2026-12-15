package com.inventsolutions.cineverse.feature.explore.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inventsolutions.cineverse.domain.model.TvGenre
import com.inventsolutions.cineverse.domain.usecase.GetPopularTvShowsUseCase
import com.inventsolutions.cineverse.domain.usecase.GetTvGenresUseCase
import com.inventsolutions.cineverse.domain.usecase.GetTvShowsByGenreUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class TvExploreViewModel @Inject constructor(
    private val getPopular: GetPopularTvShowsUseCase,
    private val getGenres: GetTvGenresUseCase,
    private val getByGenre: GetTvShowsByGenreUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TvExploreUiState())
    val uiState: StateFlow<TvExploreUiState> = _uiState.asStateFlow()
    private var loadJob: Job? = null

    init {
        loadGenres()
        loadShows()
    }

    fun selectGenre(genre: TvGenre?) {
        _uiState.update { it.copy(selectedGenre = genre) }
        loadShows()
    }

    fun retryGenres() = loadGenres()
    fun retryShows() {
        val state = _uiState.value
        if (state.shows.isNotEmpty() && state.canLoadMore) {
            loadShows(page = state.page + 1, append = true)
        } else {
            loadShows()
        }
    }

    fun loadMore() {
        val current = _uiState.value
        if (current.isLoading || current.isLoadingMore || !current.canLoadMore) return
        loadShows(page = current.page + 1, append = true)
    }

    private fun loadGenres() {
        viewModelScope.launch {
            getGenres().fold(
                onSuccess = { genres -> _uiState.update { it.copy(genres = genres, genreError = null) } },
                onFailure = { error ->
                    _uiState.update { it.copy(genreError = error.message ?: "TV genres are unavailable.") }
                }
            )
        }
    }

    private fun loadShows(page: Int = 1, append: Boolean = false) {
        loadJob?.cancel()
        val genreId = _uiState.value.selectedGenre?.id
        loadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    shows = if (append) it.shows else emptyList(),
                    page = if (append) it.page else 1,
                    isLoading = !append,
                    isLoadingMore = append,
                    error = null
                )
            }
            val result = if (genreId == null) getPopular(page) else getByGenre(genreId, page)
            result.fold(
                onSuccess = { shows ->
                    _uiState.update {
                        it.copy(
                            shows = if (append) it.shows + shows else shows,
                            page = page,
                            isLoading = false,
                            isLoadingMore = false,
                            canLoadMore = shows.size >= PAGE_SIZE,
                            error = null
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(isLoading = false, isLoadingMore = false,
                            error = error.message ?: "Unable to load TV shows.")
                    }
                }
            )
        }
    }

    private companion object {
        const val PAGE_SIZE = 20
    }
}
