package com.inventsolutions.cineverse.feature.home.presentation

import com.inventsolutions.cineverse.domain.model.Movie
import com.inventsolutions.cineverse.domain.model.MovieGenre

data class HomeUiState(
    val isLoading: Boolean = true,
    val recommendations: List<Movie> = emptyList(),
    val isLoadingRecommendations: Boolean = false,
    val hasPreferenceHistory: Boolean = false,
    val hasLoaded: Boolean = false,
    val trending: List<Movie> = emptyList(),
    val popular: List<Movie> = emptyList(),
    val topRated: List<Movie> = emptyList(),
    val nowPlaying: List<Movie> = emptyList(),
    val upcoming: List<Movie> = emptyList(),
    val genres: List<MovieGenre> = emptyList(),
    val errors: Map<String, String> = emptyMap(),
    val popularPage: Int = 1,
    val canLoadMorePopular: Boolean = true,
    val isLoadingMorePopular: Boolean = false,
    val selectedGenre: MovieGenre? = null,
    val genreMovies: List<Movie> = emptyList(),
    val isLoadingGenre: Boolean = false,
    val recommendationError: String? = null
) {
    val featuredMovie: Movie?
        get() = trending.firstOrNull()
            ?: popular.firstOrNull()
            ?: topRated.firstOrNull()

    val hasAnyContent: Boolean
        get() = recommendations.isNotEmpty() || trending.isNotEmpty() || popular.isNotEmpty() ||
            topRated.isNotEmpty() || nowPlaying.isNotEmpty() ||
            upcoming.isNotEmpty() || genres.isNotEmpty()
}
