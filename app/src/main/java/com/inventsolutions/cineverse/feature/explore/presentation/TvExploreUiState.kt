package com.inventsolutions.cineverse.feature.explore.presentation

import com.inventsolutions.cineverse.domain.model.TvGenre
import com.inventsolutions.cineverse.domain.model.TvShow

data class TvExploreUiState(
    val genres: List<TvGenre> = emptyList(),
    val selectedGenre: TvGenre? = null,
    val shows: List<TvShow> = emptyList(),
    val isLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    val page: Int = 1,
    val error: String? = null,
    val genreError: String? = null,
    val canLoadMore: Boolean = false
)
