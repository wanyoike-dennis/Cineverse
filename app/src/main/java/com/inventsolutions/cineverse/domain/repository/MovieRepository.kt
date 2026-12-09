package com.inventsolutions.cineverse.domain.repository

import com.inventsolutions.cineverse.domain.model.Movie
import com.inventsolutions.cineverse.domain.model.MovieDetails
import com.inventsolutions.cineverse.domain.model.MovieGenre

interface MovieRepository {
    suspend fun getTrendingMovies(): Result<List<Movie>>
    suspend fun getPopularMovies(page: Int = 1): Result<List<Movie>>
    suspend fun getTopRatedMovies(page: Int = 1): Result<List<Movie>>
    suspend fun getUpcomingMovies(page: Int = 1): Result<List<Movie>>
    suspend fun getNowPlayingMovies(page: Int = 1): Result<List<Movie>>
    suspend fun getMovieGenres(): Result<List<MovieGenre>>
    suspend fun discoverMoviesByGenre(genreId: Int, page: Int = 1): Result<List<Movie>>
    suspend fun getMovieDetails(movieId: Int): Result<MovieDetails>
    suspend fun searchMovies(query: String, page: Int = 1): Result<List<Movie>>
}
