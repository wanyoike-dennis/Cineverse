package com.inventsolutions.cineverse.domain.usecase

import com.inventsolutions.cineverse.domain.repository.MovieRepository
import javax.inject.Inject

class GetMoviesByGenreUseCase @Inject constructor(
    private val repository: MovieRepository
) {
    suspend operator fun invoke(genreId: Int, page: Int = 1) =
        repository.discoverMoviesByGenre(genreId, page)
}
