package com.inventsolutions.cineverse.feature.tvdetails.presentation

import com.inventsolutions.cineverse.domain.model.TvSeasonDetails
import com.inventsolutions.cineverse.domain.model.TvShowCollectionState
import com.inventsolutions.cineverse.domain.model.TvShowDetails

data class TvShowDetailsUiState(
    val isLoading: Boolean = true,
    val details: TvShowDetails? = null,
    val error: String? = null,
    val selectedSeasonNumber: Int? = null,
    val seasonDetails: TvSeasonDetails? = null,
    val isLoadingSeason: Boolean = false,
    val seasonError: String? = null,
    val collection: TvShowCollectionState = TvShowCollectionState()
)
