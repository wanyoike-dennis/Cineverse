package com.inventsolutions.cineverse.domain.usecase

import com.inventsolutions.cineverse.domain.repository.TvShowRepository
import javax.inject.Inject

class GetTvEpisodeDetailsUseCase @Inject constructor(
    private val repository: TvShowRepository
) {
    suspend operator fun invoke(tvShowId: Int, seasonNumber: Int, episodeNumber: Int) =
        repository.getTvEpisodeDetails(tvShowId, seasonNumber, episodeNumber)
}
