package com.inventsolutions.cineverse.feature.tvdetails.presentation

import com.inventsolutions.cineverse.domain.model.TvEpisode
import com.inventsolutions.cineverse.domain.model.TvEpisodeDetails
import com.inventsolutions.cineverse.domain.model.TvSeasonDetails
import com.inventsolutions.cineverse.domain.model.TvShowCollectionState
import com.inventsolutions.cineverse.domain.model.TvShowDetails
import com.inventsolutions.cineverse.domain.model.TvShowProgress

data class TvShowDetailsUiState(
    val isLoading: Boolean = true,
    val details: TvShowDetails? = null,
    val error: String? = null,
    val selectedSeasonNumber: Int? = null,
    val seasonDetails: TvSeasonDetails? = null,
    val seasonDetailsByNumber: Map<Int, TvSeasonDetails> = emptyMap(),
    val isLoadingSeason: Boolean = false,
    val isLoadingSeasonCatalog: Boolean = false,
    val seasonError: String? = null,
    val watchedEpisodeIds: Set<Int> = emptySet(),
    val showProgress: TvShowProgress = TvShowProgress(),
    val selectedEpisode: TvEpisode? = null,
    val episodeDetails: TvEpisodeDetails? = null,
    val isLoadingEpisodeDetails: Boolean = false,
    val episodeDetailsError: String? = null,
    val collection: TvShowCollectionState = TvShowCollectionState()
)
