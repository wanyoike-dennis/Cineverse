package com.inventsolutions.cineverse.data.repository

import com.inventsolutions.cineverse.core.network.TmdbApiService
import com.inventsolutions.cineverse.data.mapper.toDomain
import com.inventsolutions.cineverse.domain.model.Movie
import com.inventsolutions.cineverse.domain.model.MovieGenre
import com.inventsolutions.cineverse.domain.repository.MovieRepository
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

class TmdbMovieRepository @Inject constructor(
    private val api: TmdbApiService
) : MovieRepository {

    override suspend fun getTrendingMovies(): Result<List<Movie>> =
        safeApiCall { api.getTrendingMovies().results.map { it.toDomain() } }

    override suspend fun getPopularMovies(page: Int): Result<List<Movie>> =
        safeApiCall { api.getPopularMovies(page = page).results.map { it.toDomain() } }

    override suspend fun getTopRatedMovies(page: Int): Result<List<Movie>> =
        safeApiCall { api.getTopRatedMovies(page = page).results.map { it.toDomain() } }

    override suspend fun getUpcomingMovies(page: Int): Result<List<Movie>> =
        safeApiCall { api.getUpcomingMovies(page = page).results.map { it.toDomain() } }

    override suspend fun getNowPlayingMovies(page: Int): Result<List<Movie>> =
        safeApiCall { api.getNowPlayingMovies(page = page).results.map { it.toDomain() } }

    override suspend fun getMovieGenres(): Result<List<MovieGenre>> =
        safeApiCall {
            api.getMovieGenres().genres.map { MovieGenre(id = it.id, name = it.name) }
        }

    override suspend fun discoverMoviesByGenre(
        genreId: Int,
        page: Int
    ): Result<List<Movie>> = safeApiCall {
        api.discoverMoviesByGenre(genreId = genreId, page = page).results.map { it.toDomain() }
    }

    override suspend fun getMovieDetails(movieId: Int): Result<Movie> =
        safeApiCall { api.getMovieDetails(movieId).toDomain() }

    override suspend fun searchMovies(query: String, page: Int): Result<List<Movie>> =
        safeApiCall { api.searchMovies(query = query, page = page).results.map { it.toDomain() } }

    private suspend fun <T> safeApiCall(request: suspend () -> T): Result<T> = try {
        Result.success(request())
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (exception: Exception) {
        Result.failure(exception)
    }
}
