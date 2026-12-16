package com.inventsolutions.cineverse.domain.usecase

import com.inventsolutions.cineverse.domain.repository.TvShowRepository
import javax.inject.Inject

class GetTvSeasonDetailsUseCase @Inject constructor(
    private val repository: TvShowRepository
) {
    suspend operator fun invoke(tvShowId: Int, seasonNumber: Int) =
        repository.getTvSeasonDetails(tvShowId, seasonNumber)
}
