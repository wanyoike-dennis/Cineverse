
package com.inventsolutions.cineverse.domain.usecase

import com.inventsolutions.cineverse.domain.repository.MovieRepository
import javax.inject.Inject

class GetPopularMoviesUseCase @Inject constructor(
    private val repository: MovieRepository
) {
    suspend operator fun invoke(page: Int = 1) =
        repository.getPopularMovies(page)
}
