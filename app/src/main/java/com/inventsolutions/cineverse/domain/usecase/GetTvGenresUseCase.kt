package com.inventsolutions.cineverse.domain.usecase

import com.inventsolutions.cineverse.domain.repository.TvShowRepository
import com.inventsolutions.cineverse.domain.model.PagedResult
import com.inventsolutions.cineverse.domain.model.TvGenre
import com.inventsolutions.cineverse.domain.model.TvShow
import javax.inject.Inject

class GetTvGenresUseCase @Inject constructor(private val repository: TvShowRepository) {
    suspend operator fun invoke(): Result<List<TvGenre>> = repository.getTvGenres()
}
