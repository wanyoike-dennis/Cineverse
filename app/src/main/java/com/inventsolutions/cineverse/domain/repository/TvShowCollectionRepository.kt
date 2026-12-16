package com.inventsolutions.cineverse.domain.repository

import com.inventsolutions.cineverse.domain.model.TvShow
import com.inventsolutions.cineverse.domain.model.TvShowCollectionState
import kotlinx.coroutines.flow.Flow

interface TvShowCollectionRepository {
    fun observeFavoriteShows(): Flow<List<TvShow>>
    fun observeWatchlistShows(): Flow<List<TvShow>>
    fun observeWatchedShows(): Flow<List<TvShow>>
    fun observeCollectionState(tvShowId: Int): Flow<TvShowCollectionState>

    suspend fun addToFavorites(show: TvShow)
    suspend fun removeFromFavorites(tvShowId: Int)
    suspend fun addToWatchlist(show: TvShow)
    suspend fun removeFromWatchlist(tvShowId: Int)
    suspend fun addToWatched(show: TvShow)
    suspend fun removeFromWatched(tvShowId: Int)
    suspend fun setPersonalRating(show: TvShow, rating: Int?)
}
