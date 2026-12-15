package com.inventsolutions.cineverse.data.repository

import com.inventsolutions.cineverse.data.local.dao.SavedTvShowDao
import com.inventsolutions.cineverse.data.mapper.toDomain
import com.inventsolutions.cineverse.data.mapper.toSavedEntity
import com.inventsolutions.cineverse.domain.model.TvShow
import com.inventsolutions.cineverse.domain.model.TvShowCollectionState
import com.inventsolutions.cineverse.domain.repository.TvShowCollectionRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomTvShowCollectionRepository @Inject constructor(
    private val savedTvShowDao: SavedTvShowDao
) : TvShowCollectionRepository {

    override fun observeFavoriteShows(): Flow<List<TvShow>> =
        savedTvShowDao.observeFavorites().map { shows -> shows.map { it.toDomain() } }

    override fun observeWatchlistShows(): Flow<List<TvShow>> =
        savedTvShowDao.observeWatchlist().map { shows -> shows.map { it.toDomain() } }

    override fun observeWatchedShows(): Flow<List<TvShow>> =
        savedTvShowDao.observeWatched().map { shows -> shows.map { it.toDomain() } }

    override fun observeCollectionState(tvShowId: Int): Flow<TvShowCollectionState> =
        savedTvShowDao.observeShow(tvShowId).map { show ->
            TvShowCollectionState(
                isFavorite = show?.isFavorite ?: false,
                isWatchlisted = show?.isWatchlisted ?: false,
                isWatched = show?.isWatched ?: false,
                personalRating = show?.personalRating
            )
        }

    override suspend fun addToFavorites(show: TvShow) {
        ensureShowExists(show)
        savedTvShowDao.updateFavorite(show.id, true, now())
    }

    override suspend fun removeFromFavorites(tvShowId: Int) {
        savedTvShowDao.updateFavorite(tvShowId, false, now())
        savedTvShowDao.deleteIfNoCollectionMembership(tvShowId)
    }

    override suspend fun addToWatchlist(show: TvShow) {
        ensureShowExists(show)
        savedTvShowDao.updateWatchlist(show.id, true, now())
    }

    override suspend fun removeFromWatchlist(tvShowId: Int) {
        savedTvShowDao.updateWatchlist(tvShowId, false, now())
        savedTvShowDao.deleteIfNoCollectionMembership(tvShowId)
    }

    override suspend fun addToWatched(show: TvShow) {
        ensureShowExists(show)
        savedTvShowDao.updateWatched(show.id, true, now())
    }

    override suspend fun removeFromWatched(tvShowId: Int) {
        savedTvShowDao.updateWatched(tvShowId, false, now())
        savedTvShowDao.deleteIfNoCollectionMembership(tvShowId)
    }

    override suspend fun setPersonalRating(show: TvShow, rating: Int?) {
        require(rating == null || rating in 1..5) {
            "Personal rating must be between 1 and 5, or null."
        }
        ensureShowExists(show)
        savedTvShowDao.updatePersonalRating(show.id, rating, now())
        savedTvShowDao.deleteIfNoCollectionMembership(show.id)
    }

    private suspend fun ensureShowExists(show: TvShow) {
        if (savedTvShowDao.getShow(show.id) == null) {
            val timestamp = now()
            savedTvShowDao.insert(show.toSavedEntity(timestamp, timestamp))
        }
    }

    private fun now(): Long = System.currentTimeMillis()
}
