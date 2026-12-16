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

            val trendingResult = trending.await()
            val popularResult = popular.await()
            val topRatedResult = topRated.await()
            val airingTodayResult = airingToday.await()
            val onTheAirResult = onTheAir.await()
            val genresResult = genres.await()

            _uiState.update { current ->
                val errors = buildMap {
                    trendingResult.exceptionOrNull()?.let { put("trending", it.toUserMessage()) }
                    popularResult.exceptionOrNull()?.let { put("popular", it.toUserMessage()) }
                    topRatedResult.exceptionOrNull()?.let { put("top_rated", it.toUserMessage()) }
                    airingTodayResult.exceptionOrNull()?.let { put("airing_today", it.toUserMessage()) }
                    onTheAirResult.exceptionOrNull()?.let { put("on_the_air", it.toUserMessage()) }
                    genresResult.exceptionOrNull()?.let { put("genres", it.toUserMessage()) }
                }
                current.copy(
                    isLoading = false,
                    trending = trendingResult.getOrDefault(emptyList()),
                    popular = popularResult.getOrDefault(emptyList()),
                    topRated = topRatedResult.getOrDefault(emptyList()),
                    airingToday = airingTodayResult.getOrDefault(emptyList()),
                    onTheAir = onTheAirResult.getOrDefault(emptyList()),
                    genres = genresResult.getOrDefault(emptyList()),
                    errors = errors,
                    popularPage = 1,
                    canLoadMorePopular = popularResult.getOrNull()?.size == PAGE_SIZE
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
