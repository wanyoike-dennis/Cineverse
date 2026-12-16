package com.inventsolutions.cineverse.domain.usecase

import com.inventsolutions.cineverse.domain.model.TvSeasonDetails
import com.inventsolutions.cineverse.domain.model.TvSeasonProgress
import com.inventsolutions.cineverse.domain.model.TvShowProgress
import javax.inject.Inject

class CalculateTvShowProgressUseCase @Inject constructor() {
    operator fun invoke(
        seasons: Collection<TvSeasonDetails>,
        watchedEpisodeIds: Set<Int>
    ): TvShowProgress {
        val orderedSeasons = seasons
            .filter { it.seasonNumber > 0 }
            .distinctBy { it.seasonNumber }
            .sortedBy { it.seasonNumber }

        val seasonProgress = orderedSeasons.associate { season ->
            val episodes = season.episodes.distinctBy { it.id }
            season.seasonNumber to TvSeasonProgress(
                seasonNumber = season.seasonNumber,
                watchedEpisodes = episodes.count { it.id in watchedEpisodeIds },
                totalEpisodes = episodes.size
            )
        }

        val allEpisodes = orderedSeasons
            .flatMap { it.episodes }
            .distinctBy { it.id }
            .sortedWith(compareBy({ it.seasonNumber }, { it.episodeNumber }))

        return TvShowProgress(
            watchedEpisodes = allEpisodes.count { it.id in watchedEpisodeIds },
            totalEpisodes = allEpisodes.size,
            seasonProgress = seasonProgress,
            nextEpisode = allEpisodes.firstOrNull { it.id !in watchedEpisodeIds }
        )
    }
}
