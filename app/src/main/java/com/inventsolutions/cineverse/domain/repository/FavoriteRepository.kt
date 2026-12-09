package com.inventsolutions.cineverse.domain.repository

import com.inventsolutions.cineverse.domain.model.Movie
import kotlinx.coroutines.flow.Flow

/**
 * Contract for the user's locally managed favourite movies.
 * The implementation will be backed by Room in Phase 6.
 */
interface FavoriteRepository {
    fun getFavoriteMovies(): Flow<List<Movie>>
    suspend fun addToFavorites(movie: Movie)
    suspend fun removeFromFavorites(movieId: Int)
    suspend fun isFavorite(movieId: Int): Boolean
}
