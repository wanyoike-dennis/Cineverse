package com.inventsolutions.cineverse.domain.repository

import com.inventsolutions.cineverse.domain.model.Movie
import com.inventsolutions.cineverse.domain.model.MovieCollectionState
import com.inventsolutions.cineverse.domain.model.MovieCollectionEntry
import kotlinx.coroutines.flow.Flow

/**
 * Contract for the user's locally managed movie collections.
 * Collection data is stored locally and remains available offline.
 */
interface FavoriteRepository {
    fun getFavoriteMovies(): Flow<List<Movie>>
    fun getWatchlistMovies(): Flow<List<Movie>>
    fun getWatchedMovies(): Flow<List<Movie>>
    fun observeCollectionEntries(): Flow<List<MovieCollectionEntry>>
    fun observeCollectionState(movieId: Int): Flow<MovieCollectionState>

    suspend fun addToFavorites(movie: Movie)
    suspend fun removeFromFavorites(movieId: Int)
    suspend fun isFavorite(movieId: Int): Boolean

    suspend fun addToWatchlist(movie: Movie)
    suspend fun removeFromWatchlist(movieId: Int)
    suspend fun addToWatched(movie: Movie)
    suspend fun removeFromWatched(movieId: Int)
    suspend fun setPersonalRating(movie: Movie, rating: Int?)
}
