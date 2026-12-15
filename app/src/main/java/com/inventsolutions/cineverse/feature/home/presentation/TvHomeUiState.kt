package com.inventsolutions.cineverse.feature.home.presentation

import com.inventsolutions.cineverse.domain.model.TvGenre
import com.inventsolutions.cineverse.domain.model.TvShow

data class TvHomeUiState(
    val isLoading: Boolean = true,
    val trending: List<TvShow> = emptyList(),
    val popular: List<TvShow> = emptyList(),
    val topRated: List<TvShow> = emptyList(),
    val airingToday: List<TvShow> = emptyList(),
    val onTheAir: List<TvShow> = emptyList(),
    val genres: List<TvGenre> = emptyList(),
    val selectedGenre: TvGenre? = null,
    val genreShows: List<TvShow> = emptyList(),
    val isLoadingGenre: Boolean = false,
    val popularPage: Int = 1,
    val isLoadingMorePopular: Boolean = false,
    val canLoadMorePopular: Boolean = true,
    val errors: Map<String, String> = emptyMap()
) {
    val featuredShow: TvShow?
        get() = trending.firstOrNull() ?: popular.firstOrNull() ?: topRated.firstOrNull()

    val hasAnyContent: Boolean
        get() = trending.isNotEmpty() || popular.isNotEmpty() || topRated.isNotEmpty() ||
            airingToday.isNotEmpty() || onTheAir.isNotEmpty() || genres.isNotEmpty()
}
