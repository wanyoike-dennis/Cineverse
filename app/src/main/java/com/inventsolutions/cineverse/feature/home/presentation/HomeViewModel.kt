package com.inventsolutions.cineverse.feature.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inventsolutions.cineverse.domain.model.MovieGenre
import com.inventsolutions.cineverse.domain.repository.FavoriteRepository
import com.inventsolutions.cineverse.domain.usecase.GetPersonalizedRecommendationsUseCase
import kotlinx.coroutines.flow.collectLatest
import com.inventsolutions.cineverse.domain.usecase.GetHomeDiscoveryUseCase
import com.inventsolutions.cineverse.domain.usecase.GetMoviesByGenreUseCase
import com.inventsolutions.cineverse.domain.usecase.GetPopularMoviesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getHomeDiscovery: GetHomeDiscoveryUseCase,
    private val getPopularMovies: GetPopularMoviesUseCase,
    private val getMoviesByGenre: GetMoviesByGenreUseCase,
    private val favoriteRepository: FavoriteRepository,
    private val getPersonalizedRecommendations: GetPersonalizedRecommendationsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var genreJob: Job? = null
    private var recommendationsJob: Job? = null

    init {
        refresh()
        observePersonalizedRecommendations()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, hasLoaded = true) }
            val data = getHomeDiscovery()
            _uiState.update { current ->
                val errors = buildMap {
                    data.trending.exceptionOrNull()?.let { put(TRENDING, it.toUserMessage()) }
                    data.popular.exceptionOrNull()?.let { put(POPULAR, it.toUserMessage()) }
                    data.topRated.exceptionOrNull()?.let { put(TOP_RATED, it.toUserMessage()) }
                    data.nowPlaying.exceptionOrNull()?.let { put(NOW_PLAYING, it.toUserMessage()) }
                    data.upcoming.exceptionOrNull()?.let { put(UPCOMING, it.toUserMessage()) }
                    data.genres.exceptionOrNull()?.let { put(GENRES, it.toUserMessage()) }
                }
                current.copy(
                    isLoading = false,
                    trending = data.trending.getOrDefault(emptyList()),
                    popular = data.popular.getOrDefault(emptyList()),
                    topRated = data.topRated.getOrDefault(emptyList()),
                    nowPlaying = data.nowPlaying.getOrDefault(emptyList()),
                    upcoming = data.upcoming.getOrDefault(emptyList()),
                    genres = data.genres.getOrDefault(emptyList()),
                    errors = errors,
                    popularPage = 1,
                    canLoadMorePopular = data.popular.getOrNull()?.size == PAGE_SIZE
                )
            }
        }
    }

    fun retryRecommendations() {
        recommendationsJob?.cancel()
        observePersonalizedRecommendations()
    }

    private fun observePersonalizedRecommendations() {
        recommendationsJob?.cancel()
        recommendationsJob = viewModelScope.launch {
            favoriteRepository.observeCollectionEntries().collectLatest { entries ->
                _uiState.update {
                    it.copy(
                        isLoadingRecommendations = true,
                        hasPreferenceHistory = entries.any { entry ->
                            entry.isFavorite || entry.isWatched || entry.isWatchlisted || entry.personalRating != null
                        },
                        recommendationError = null
                    )
                }
                getPersonalizedRecommendations(entries).fold(
                    onSuccess = { movies ->
                        _uiState.update {
                            it.copy(recommendations = movies, isLoadingRecommendations = false, recommendationError = null)
                        }
                    },
                    onFailure = { error ->
                        _uiState.update {
                            it.copy(isLoadingRecommendations = false, recommendationError = error.toUserMessage())
                        }
                    }
                )
            }
        }
    }

    fun retryPopular() {
        if (_uiState.value.popular.isEmpty()) {
            refresh()
        } else {
            loadMorePopular()
        }
    }

    fun loadMorePopular() {
        val current = _uiState.value
        if (current.isLoadingMorePopular || !current.canLoadMorePopular) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMorePopular = true) }
            val nextPage = current.popularPage + 1
            val result = getPopularMovies(nextPage)
            _uiState.update { state ->
                result.fold(
                    onSuccess = { movies ->
                        state.copy(
                            popular = state.popular + movies,
                            popularPage = if (movies.isNotEmpty()) nextPage else state.popularPage,
                            canLoadMorePopular = movies.size >= PAGE_SIZE,
                            isLoadingMorePopular = false,
                            errors = state.errors - POPULAR
                        )
                    },
                    onFailure = { error ->
                        state.copy(
                            isLoadingMorePopular = false,
                            errors = state.errors + (POPULAR to error.toUserMessage())
                        )
                    }
                )
            }
        }
    }

    fun selectGenre(genre: MovieGenre) {
        if (_uiState.value.selectedGenre?.id == genre.id) {
            genreJob?.cancel()
            _uiState.update {
                it.copy(
                    selectedGenre = null,
                    genreMovies = emptyList(),
                    isLoadingGenre = false,
                    errors = it.errors - GENRE_RESULTS
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                selectedGenre = genre,
                genreMovies = emptyList(),
                isLoadingGenre = true,
                errors = it.errors - GENRE_RESULTS
            )
        }
        loadGenre(genre)
    }

    fun retrySelectedGenre() {
        _uiState.value.selectedGenre?.let { genre ->
            _uiState.update { it.copy(isLoadingGenre = true, errors = it.errors - GENRE_RESULTS) }
            loadGenre(genre)
        }
    }

    private fun loadGenre(genre: MovieGenre) {
        genreJob?.cancel()
        genreJob = viewModelScope.launch {
            val result = getMoviesByGenre(genre.id)
            _uiState.update { state ->
                result.fold(
                    onSuccess = {
                        state.copy(genreMovies = it, isLoadingGenre = false)
                    },
                    onFailure = {
                        state.copy(
                            isLoadingGenre = false,
                            errors = state.errors + (GENRE_RESULTS to it.toUserMessage())
                        )
                    }
                )
            }
        }
    }

    private fun Throwable.toUserMessage(): String =
        message?.takeIf(String::isNotBlank) ?: "Something went wrong. Please try again."

    private companion object {
        const val PAGE_SIZE = 20
        const val TRENDING = "trending"
        const val POPULAR = "popular"
        const val TOP_RATED = "top_rated"
        const val NOW_PLAYING = "now_playing"
        const val UPCOMING = "upcoming"
        const val GENRES = "genres"
        const val GENRE_RESULTS = "genre_results"
    }
}
