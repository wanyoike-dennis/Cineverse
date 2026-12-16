package com.inventsolutions.cineverse.domain.repository

import com.inventsolutions.cineverse.domain.model.TvEpisode
import kotlinx.coroutines.flow.Flow

interface TvEpisodeTrackingRepository {
    fun observeWatchedEpisodeIds(tvShowId: Int): Flow<Set<Int>>

    suspend fun setEpisodeWatched(
        tvShowId: Int,
        episode: TvEpisode,
        watched: Boolean
    )
}
