
package com.inventsolutions.cineverse.domain.repository

import com.inventsolutions.cineverse.domain.model.Movie
import kotlinx.coroutines.flow.Flow

interface MovieRepository {

    suspend fun getTrendingMovies(): Result<List<Movie>>

    suspend fun getPopularMovies(page: Int = 1): Result<List<Movie>>

    suspend fun getMovieDetails(movieId: Int): Result<Movie>

    suspend fun searchMovies(
        query: String,
        page: Int = 1
    ): Result<List<Movie>>

    fun getFavoriteMovies(): Flow<List<Movie>>

    suspend fun addToFavorites(movie: Movie)

    suspend fun removeFromFavorites(movieId: Int)

    suspend fun isFavorite(movieId: Int): Boolean
}
