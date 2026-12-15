package com.inventsolutions.cineverse.feature.explore.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inventsolutions.cineverse.domain.model.MovieDiscoveryFilters
import com.inventsolutions.cineverse.domain.model.MovieGenre
import com.inventsolutions.cineverse.domain.usecase.DiscoverMoviesUseCase
import com.inventsolutions.cineverse.domain.usecase.GetMovieGenresUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ExploreViewModel @Inject constructor(
    private val getMovieGenres: GetMovieGenresUseCase,
    private val discoverMovies: DiscoverMoviesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExploreUiState())
    val uiState: StateFlow<ExploreUiState> = _uiState.asStateFlow()
    private var discoveryJob: Job? = null

    init {
        loadGenres()
        loadMovies()
    }

    fun selectGenre(genre: MovieGenre?) {
        _uiState.update { it.copy(selectedGenre = genre) }
        loadMovies()
    }

    fun selectYear(year: Int?) {
        _uiState.update { it.copy(selectedYear = year) }
        loadMovies()
    }

    fun selectMinimumRating(rating: Double?) {
        _uiState.update { it.copy(minimumRating = rating) }
        loadMovies()
    }

    fun selectSort(sortBy: String) {
        _uiState.update { it.copy(sortBy = sortBy) }
        loadMovies()
    }

    fun clearFilters() {
        _uiState.update {
            it.copy(
                selectedGenre = null,
                selectedYear = null,
                minimumRating = null,
                sortBy = MovieDiscoveryFilters.SORT_POPULARITY_DESC
            )
        }
        loadMovies()
    }

    fun retryGenres() {
        loadGenres()
    }

    fun retryMovies() {
        val state = _uiState.value
        if (state.movies.isNotEmpty() && state.hasNextPage) {
            loadMovies(page = state.page + 1, append = true)
        } else {
            loadMovies()
        }
    }

    fun loadMore() {
        val state = _uiState.value
        if (state.isLoading || state.isLoadingMore || !state.hasNextPage) return
        loadMovies(page = state.page + 1, append = true)
    }

    private fun loadGenres() {
        viewModelScope.launch {
            getMovieGenres().fold(
                onSuccess = { genres ->
                    _uiState.update { it.copy(genres = genres, genreError = null) }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(genreError = error.message ?: "Genres are unavailable.")
                    }
                }
            )
        }
    }

    private fun loadMovies(page: Int = 1, append: Boolean = false) {
        discoveryJob?.cancel()
        val state = _uiState.value
        val filters = MovieDiscoveryFilters(
            genreId = state.selectedGenre?.id,
            releaseYear = state.selectedYear,
            minimumRating = state.minimumRating,
            sortBy = state.sortBy
        )

        discoveryJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    movies = if (append) it.movies else emptyList(),
                    page = if (append) it.page else 1,
                    totalPages = if (append) it.totalPages else 0,
                    totalResults = if (append) it.totalResults else 0,
                    isLoading = !append,
                    isLoadingMore = append,
                    error = null
                )
            }
            discoverMovies(filters, page).fold(
                onSuccess = { result ->
                    _uiState.update { current ->
                        current.copy(
                            movies = if (append) current.movies + result.items else result.items,
                            page = result.page,
                            totalPages = result.totalPages,
                            totalResults = result.totalResults,
                            isLoading = false,
                            isLoadingMore = false,
                            error = null
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoadingMore = false,
                            error = error.message ?: "Unable to load movies. Please try again."
                        )
                    }
                }
            )
        }
    }
}
