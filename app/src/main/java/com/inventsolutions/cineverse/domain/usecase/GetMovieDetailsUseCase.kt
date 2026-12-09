package com.inventsolutions.cineverse.domain.usecase

import com.inventsolutions.cineverse.domain.repository.MovieRepository
import javax.inject.Inject

class GetMovieDetailsUseCase @Inject constructor(private val repository: MovieRepository) {
    suspend operator fun invoke(movieId: Int) = repository.getMovieDetails(movieId)
}
