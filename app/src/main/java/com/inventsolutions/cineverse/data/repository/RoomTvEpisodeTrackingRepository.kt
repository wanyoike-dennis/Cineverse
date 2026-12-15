package com.inventsolutions.cineverse.data.repository

import com.inventsolutions.cineverse.data.local.dao.WatchedTvEpisodeDao
import com.inventsolutions.cineverse.data.local.entity.WatchedTvEpisodeEntity
import com.inventsolutions.cineverse.domain.model.TvEpisode
import com.inventsolutions.cineverse.domain.repository.TvEpisodeTrackingRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomTvEpisodeTrackingRepository @Inject constructor(
    private val watchedTvEpisodeDao: WatchedTvEpisodeDao
) : TvEpisodeTrackingRepository {

    override fun observeWatchedEpisodeIds(tvShowId: Int): Flow<Set<Int>> =
        watchedTvEpisodeDao.observeWatchedEpisodes(tvShowId).map { episodes ->
            episodes.mapTo(mutableSetOf()) { it.episodeId }
        }

    override suspend fun setEpisodeWatched(
        tvShowId: Int,
        episode: TvEpisode,
        watched: Boolean
    ) {
        if (watched) {
            watchedTvEpisodeDao.markEpisodeWatched(
                WatchedTvEpisodeEntity(
                    tvShowId = tvShowId,
                    episodeId = episode.id,
                    seasonNumber = episode.seasonNumber,
                    episodeNumber = episode.episodeNumber,
                    watchedAt = System.currentTimeMillis()
                )
            )
        } else {
            watchedTvEpisodeDao.markEpisodeUnwatched(tvShowId, episode.id)
        }
    }
}
