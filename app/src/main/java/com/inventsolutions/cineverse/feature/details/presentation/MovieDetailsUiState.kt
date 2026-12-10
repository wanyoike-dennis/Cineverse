package com.inventsolutions.cineverse.feature.details.presentation

import com.inventsolutions.cineverse.domain.model.MovieCollectionState
import com.inventsolutions.cineverse.domain.model.MovieDetails

data class MovieDetailsUiState(
    val isLoading: Boolean = true,
    val details: MovieDetails? = null,
    val error: String? = null,
    val collection: MovieCollectionState = MovieCollectionState()
)
