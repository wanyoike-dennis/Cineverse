package com.inventsolutions.cineverse.feature.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inventsolutions.cineverse.domain.model.TvGenre
import com.inventsolutions.cineverse.domain.usecase.GetAiringTodayTvShowsUseCase
import com.inventsolutions.cineverse.domain.usecase.GetOnTheAirTvShowsUseCase
import com.inventsolutions.cineverse.domain.usecase.GetPopularTvShowsUseCase
import com.inventsolutions.cineverse.domain.usecase.GetTopRatedTvShowsUseCase
import com.inventsolutions.cineverse.domain.usecase.GetTrendingTvShowsUseCase
import com.inventsolutions.cineverse.domain.usecase.GetTvGenresUseCase
import com.inventsolutions.cineverse.domain.usecase.GetTvShowsByGenreUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@HiltViewModel
class TvHomeViewModel @Inject constructor(
    private val getTrending: GetTrendingTvShowsUseCase,
    private val getPopular: GetPopularTvShowsUseCase,
    private val getTopRated: GetTopRatedTvShowsUseCase,
    private val getAiringToday: GetAiringTodayTvShowsUseCase,
    private val getOnTheAir: GetOnTheAirTvShowsUseCase,
    private val getGenres: GetTvGenresUseCase,
    private val getByGenre: GetTvShowsByGenreUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TvHomeUiState())
    val uiState: StateFlow<TvHomeUiState> = _uiState.asStateFlow()
    private var genreJob: Job? = null

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val trending = async { getTrending() }
            val popular = async { getPopular() }
            val topRated = async { getTopRated() }
            val airingToday = async { getAiringToday() }
            val onTheAir = async { getOnTheAir() }
            val genres = async { getGenres() }

            val results = listOf(
                "trending" to trending.await(),
                "popular" to popular.await(),
                "top_rated" to topRated.await(),
                "airing_today" to airingToday.await(),
                "on_the_air" to onTheAir.await(),
                "genres" to genres.await()
            )
            _uiState.update { current ->
                val errors = results.mapNotNull { (key, result) ->
                    result.exceptionOrNull()?.let { key to it.toUserMessage() }
                }.toMap()
                current.copy(
                    isLoading = false,
                    trending = results[0].second.getOrDefault(emptyList()),
                    popular = results[1].second.getOrDefault(emptyList()),
                    topRated = results[2].second.getOrDefault(emptyList()),
                    airingToday = results[3].second.getOrDefault(emptyList()),
                    onTheAir = results[4].second.getOrDefault(emptyList()),
                    genres = results[5].second.getOrDefault(emptyList()),
                    errors = errors,
                    popularPage = 1,
                    canLoadMorePopular = results[1].second.getOrNull()?.size == PAGE_SIZE
                )
            }
        }
    }

    fun selectGenre(genre: TvGenre) {
        if (_uiState.value.selectedGenre?.id == genre.id) {
            genreJob?.cancel()
            _uiState.update {
                it.copy(selectedGenre = null, genreShows = emptyList(), isLoadingGenre = false,
                    errors = it.errors - "genre_results")
            }
            return
        }
        _uiState.update {
            it.copy(selectedGenre = genre, genreShows = emptyList(), isLoadingGenre = true,
                errors = it.errors - "genre_results")
        }
        loadGenre(genre)
    }

    fun retrySelectedGenre() {
        _uiState.value.selectedGenre?.let { genre ->
            _uiState.update { it.copy(isLoadingGenre = true, errors = it.errors - "genre_results") }
            loadGenre(genre)
        }
    }

    private fun loadGenre(genre: TvGenre) {
        genreJob?.cancel()
        genreJob = viewModelScope.launch {
            getByGenre(genre.id).fold(
                onSuccess = { shows ->
                    _uiState.update { it.copy(genreShows = shows, isLoadingGenre = false) }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(isLoadingGenre = false,
                            errors = it.errors + ("genre_results" to error.toUserMessage()))
                    }
                }
            )
        }
    }

    fun loadMorePopular() {
        val current = _uiState.value
        if (current.isLoadingMorePopular || !current.canLoadMorePopular) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMorePopular = true) }
            val nextPage = current.popularPage + 1
            getPopular(nextPage).fold(
                onSuccess = { shows ->
                    _uiState.update {
                        it.copy(
                            popular = it.popular + shows,
                            popularPage = if (shows.isNotEmpty()) nextPage else it.popularPage,
                            canLoadMorePopular = shows.size >= PAGE_SIZE,
                            isLoadingMorePopular = false,
                            errors = it.errors - "popular"
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(isLoadingMorePopular = false,
                            errors = it.errors + ("popular" to error.toUserMessage()))
                    }
                }
            )
        }
    }

    private fun Throwable.toUserMessage(): String =
        message?.takeIf(String::isNotBlank) ?: "Something went wrong. Please try again."

    private companion object {
        const val PAGE_SIZE = 20
    }
}
