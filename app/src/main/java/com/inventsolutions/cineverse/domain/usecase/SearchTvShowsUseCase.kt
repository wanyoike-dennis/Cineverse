package com.inventsolutions.cineverse.domain.usecase

import com.inventsolutions.cineverse.domain.repository.TvShowRepository
import com.inventsolutions.cineverse.domain.model.PagedResult
import com.inventsolutions.cineverse.domain.model.TvGenre
import com.inventsolutions.cineverse.domain.model.TvShow
import javax.inject.Inject

class SearchTvShowsUseCase @Inject constructor(private val repository: TvShowRepository) {
    suspend operator fun invoke(query: String, page: Int = 1): Result<PagedResult<TvShow>> =
        repository.searchTvShows(query, page)
}
