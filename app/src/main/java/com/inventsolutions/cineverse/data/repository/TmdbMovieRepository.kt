package com.inventsolutions.cineverse.data.repository

import com.inventsolutions.cineverse.core.network.TmdbApiService
import com.inventsolutions.cineverse.data.mapper.toDetailsDomain
import com.inventsolutions.cineverse.data.mapper.toDomain
import com.inventsolutions.cineverse.data.mapper.toProfileDomain
import com.inventsolutions.cineverse.domain.model.Movie
import com.inventsolutions.cineverse.domain.model.MovieDetails
import com.inventsolutions.cineverse.domain.model.MovieDiscoveryFilters
import com.inventsolutions.cineverse.domain.model.MovieGenre
import com.inventsolutions.cineverse.domain.model.PagedResult
import com.inventsolutions.cineverse.domain.model.Person
import com.inventsolutions.cineverse.domain.model.PersonProfile
import com.inventsolutions.cineverse.domain.repository.MovieRepository
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

class TmdbMovieRepository @Inject constructor(private val api: TmdbApiService) : MovieRepository {
    override suspend fun getTrendingMovies(): Result<List<Movie>> = safeApiCall { api.getTrendingMovies().results.map { it.toDomain() } }
    override suspend fun getPopularMovies(page: Int): Result<List<Movie>> = safeApiCall { api.getPopularMovies(page = page).results.map { it.toDomain() } }
    override suspend fun getTopRatedMovies(page: Int): Result<List<Movie>> = safeApiCall { api.getTopRatedMovies(page = page).results.map { it.toDomain() } }
    override suspend fun getUpcomingMovies(page: Int): Result<List<Movie>> = safeApiCall { api.getUpcomingMovies(page = page).results.map { it.toDomain() } }
    override suspend fun getNowPlayingMovies(page: Int): Result<List<Movie>> = safeApiCall { api.getNowPlayingMovies(page = page).results.map { it.toDomain() } }
    override suspend fun getMovieGenres(): Result<List<MovieGenre>> = safeApiCall { api.getMovieGenres().genres.map { MovieGenre(it.id, it.name) } }
    override suspend fun discoverMoviesByGenre(genreId: Int, page: Int): Result<List<Movie>> =
        safeApiCall { api.discoverMoviesByGenre(genreId = genreId, page = page).results.map { it.toDomain() } }

    override suspend fun discoverMovies(filters: MovieDiscoveryFilters, page: Int): Result<PagedResult<Movie>> =
        safeApiCall {
            val response = api.discoverMovies(
                genreId = filters.genreId,
                releaseYear = filters.releaseYear,
                minimumRating = filters.minimumRating,
                sortBy = filters.sortBy,
                page = page
            )
            PagedResult(
                items = response.results.map { it.toDomain() },
                page = response.page,
                totalPages = response.totalPages,
                totalResults = response.totalResults
            )
        }

    override suspend fun getMovieDetails(movieId: Int): Result<MovieDetails> = safeApiCall { api.getMovieDetails(movieId).toDetailsDomain() }

    override suspend fun searchMovies(query: String, page: Int): Result<PagedResult<Movie>> =
        safeApiCall {
            val response = api.searchMovies(query = query, page = page)
            PagedResult(
                items = response.results.map { it.toDomain() },
                page = response.page,
                totalPages = response.totalPages,
                totalResults = response.totalResults
            )
        }

    override suspend fun searchPeople(query: String, page: Int): Result<PagedResult<Person>> =
        safeApiCall {
            val response = api.searchPeople(query = query, page = page)
            PagedResult(
                items = response.results.map { it.toDomain() },
                page = response.page,
                totalPages = response.totalPages,
                totalResults = response.totalResults
            )
        }

    override suspend fun getPersonProfile(personId: Int): Result<PersonProfile> =
        safeApiCall { api.getPersonDetails(personId).toProfileDomain() }

    private suspend fun <T> safeApiCall(request: suspend () -> T): Result<T> = try {
        Result.success(request())
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (exception: Exception) {
        Result.failure(exception)
    }
}
