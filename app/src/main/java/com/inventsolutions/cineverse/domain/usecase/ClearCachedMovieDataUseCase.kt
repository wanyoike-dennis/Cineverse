package com.inventsolutions.cineverse.domain.usecase

import com.inventsolutions.cineverse.domain.repository.MovieCacheRepository
import javax.inject.Inject

class ClearCachedMovieDataUseCase @Inject constructor(
    private val repository: MovieCacheRepository
) {
    suspend operator fun invoke() = repository.clearCachedMovieData()
}
