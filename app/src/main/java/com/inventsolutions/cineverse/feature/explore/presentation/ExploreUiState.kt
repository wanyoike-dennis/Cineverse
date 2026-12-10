package com.inventsolutions.cineverse.feature.explore.presentation

import com.inventsolutions.cineverse.domain.model.Movie
import com.inventsolutions.cineverse.domain.model.MovieGenre

data class ExploreUiState(
    val genres: List<MovieGenre> = emptyList(),
    val selectedGenre: MovieGenre? = null,
    val selectedYear: Int? = null,
    val minimumRating: Double? = null,
    val sortBy: String = "popularity.desc",
    val movies: List<Movie> = emptyList(),
    val isLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    val page: Int = 1,
    val totalPages: Int = 0,
    val totalResults: Int = 0,
    val error: String? = null,
    val genreError: String? = null
) {
    val hasNextPage: Boolean
        get() = page < totalPages
}
