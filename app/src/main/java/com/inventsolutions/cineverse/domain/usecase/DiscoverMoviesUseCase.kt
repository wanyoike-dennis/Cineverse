package com.inventsolutions.cineverse.domain.usecase

import com.inventsolutions.cineverse.domain.model.MovieDiscoveryFilters
import com.inventsolutions.cineverse.domain.repository.MovieRepository
import javax.inject.Inject

class DiscoverMoviesUseCase @Inject constructor(
    private val repository: MovieRepository
) {
    suspend operator fun invoke(
        filters: MovieDiscoveryFilters,
        page: Int = 1
    ) = repository.discoverMovies(filters, page)
}
