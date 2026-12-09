package com.inventsolutions.cineverse.domain.repository

import com.inventsolutions.cineverse.domain.model.Movie

/**
 * Contract for remote movie discovery and catalogue operations.
 * Local collections are handled separately by FavoriteRepository.
 */
interface MovieRepository {
    suspend fun getTrendingMovies(): Result<List<Movie>>
    suspend fun getPopularMovies(page: Int = 1): Result<List<Movie>>
    suspend fun getMovieDetails(movieId: Int): Result<Movie>
    suspend fun searchMovies(query: String, page: Int = 1): Result<List<Movie>>
}
