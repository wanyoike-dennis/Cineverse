package com.inventsolutions.cineverse.data.repository

import com.inventsolutions.cineverse.data.local.dao.CachedMovieCollectionDao
import com.inventsolutions.cineverse.data.local.dao.CachedMovieDao
import com.inventsolutions.cineverse.data.local.entity.CachedMovieCollectionEntity
import com.inventsolutions.cineverse.data.local.entity.toCachedEntity
import com.inventsolutions.cineverse.data.local.entity.toDomain
import com.inventsolutions.cineverse.domain.model.Movie
import com.inventsolutions.cineverse.domain.model.MovieDetails
import com.inventsolutions.cineverse.domain.model.MovieDiscoveryFilters
import com.inventsolutions.cineverse.domain.model.MovieGenre
import com.inventsolutions.cineverse.domain.model.PagedResult
import com.inventsolutions.cineverse.domain.model.Person
import com.inventsolutions.cineverse.domain.model.PersonProfile
import com.inventsolutions.cineverse.domain.repository.MovieRepository
import kotlinx.coroutines.CancellationException
import java.util.Locale
import javax.inject.Inject
import javax.inject.Named

/**
 * Coordinates TMDB and Room for movie catalogue requests.
 *
 * Successful remote responses refresh the local catalogue. When a request fails,
 * only the matching cached request is returned; unrelated feeds are never mixed.
 */
class OfflineFirstMovieRepository @Inject constructor(
    @Named("remote") private val remote: MovieRepository,
    private val cachedMovieDao: CachedMovieDao,
    private val cachedCollectionDao: CachedMovieCollectionDao
) : MovieRepository {

    override suspend fun getTrendingMovies(): Result<List<Movie>> =
        fetchList("trending:day:1") { remote.getTrendingMovies() }

    override suspend fun getPopularMovies(page: Int): Result<List<Movie>> =
        fetchList("popular:$page") { remote.getPopularMovies(page) }

    override suspend fun getTopRatedMovies(page: Int): Result<List<Movie>> =
        fetchList("top-rated:$page") { remote.getTopRatedMovies(page) }

    override suspend fun getUpcomingMovies(page: Int): Result<List<Movie>> =
        fetchList("upcoming:$page") { remote.getUpcomingMovies(page) }

    override suspend fun getNowPlayingMovies(page: Int): Result<List<Movie>> =
        fetchList("now-playing:$page") { remote.getNowPlayingMovies(page) }

    override suspend fun getMovieGenres(): Result<List<MovieGenre>> =
        remote.getMovieGenres()

    override suspend fun discoverMoviesByGenre(
        genreId: Int,
        page: Int
    ): Result<List<Movie>> = fetchList("genre:$genreId:$page") {
        remote.discoverMoviesByGenre(genreId, page)
    }

    override suspend fun discoverMovies(
        filters: MovieDiscoveryFilters,
        page: Int
    ): Result<PagedResult<Movie>> {
        val key = buildString {
            append("discover:")
            append(filters.genreId ?: "all")
            append(':')
            append(filters.releaseYear ?: "all")
            append(':')
            append(filters.minimumRating?.toString() ?: "all")
            append(':')
            append(filters.sortBy)
            append(':')
            append(page)
        }
        return fetchPaged(key) { remote.discoverMovies(filters, page) }
    }

    override suspend fun getMovieDetails(movieId: Int): Result<MovieDetails> =
        remote.getMovieDetails(movieId)

    override suspend fun searchMovies(
        query: String,
        page: Int
    ): Result<PagedResult<Movie>> {
        val normalizedQuery = query.trim().lowercase(Locale.ROOT)
        if (normalizedQuery.isBlank()) return remote.searchMovies(query, page)
        return fetchPaged("search-movies:$normalizedQuery:$page") {
            remote.searchMovies(query, page)
        }
    }

    override suspend fun searchPeople(
        query: String,
        page: Int
    ): Result<PagedResult<Person>> = remote.searchPeople(query, page)

    override suspend fun getPersonProfile(personId: Int): Result<PersonProfile> =
        remote.getPersonProfile(personId)

    private suspend fun fetchList(
        cacheKey: String,
        request: suspend () -> Result<List<Movie>>
    ): Result<List<Movie>> {
        val remoteResult = request()
        if (remoteResult.isSuccess) {
            val movies = remoteResult.getOrThrow()
            persist(cacheKey, movies, page = 1, totalPages = 1, totalResults = movies.size)
            return remoteResult
        }

        val failure = remoteResult.exceptionOrNull() ?: IllegalStateException("Movie request failed")
        if (failure is CancellationException) throw failure
        return readCachedMovies(cacheKey)?.let { Result.success(it) } ?: Result.failure(failure)
    }

    private suspend fun fetchPaged(
        cacheKey: String,
        request: suspend () -> Result<PagedResult<Movie>>
    ): Result<PagedResult<Movie>> {
        val remoteResult = request()
        if (remoteResult.isSuccess) {
            val page = remoteResult.getOrThrow()
            persist(
                cacheKey = cacheKey,
                movies = page.items,
                page = page.page,
                totalPages = page.totalPages,
                totalResults = page.totalResults
            )
            return remoteResult
        }

        val failure = remoteResult.exceptionOrNull() ?: IllegalStateException("Movie request failed")
        if (failure is CancellationException) throw failure
        val cachedMovies = readCachedMovies(cacheKey) ?: return Result.failure(failure)
        val cachedCollection = cachedCollectionDao.getCollection(cacheKey)
            ?: return Result.failure(failure)
        return Result.success(
            PagedResult(
                items = cachedMovies,
                page = cachedCollection.page,
                totalPages = cachedCollection.totalPages,
                totalResults = cachedCollection.totalResults
            )
        )
    }

    private suspend fun persist(
        cacheKey: String,
        movies: List<Movie>,
        page: Int,
        totalPages: Int,
        totalResults: Int
    ) {
        try {
            if (movies.isNotEmpty()) {
                cachedMovieDao.upsertAll(movies.map { it.toCachedEntity(System.currentTimeMillis()) })
            }
            cachedCollectionDao.upsert(
                CachedMovieCollectionEntity(
                    cacheKey = cacheKey,
                    movieIds = movies.map(Movie::id),
                    page = page,
                    totalPages = totalPages,
                    totalResults = totalResults,
                    cachedAt = System.currentTimeMillis()
                )
            )
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            // A cache write must not turn a successful online response into a failure.
        }
    }

    private suspend fun readCachedMovies(cacheKey: String): List<Movie>? {
        val collection = cachedCollectionDao.getCollection(cacheKey) ?: return null
        if (collection.movieIds.isEmpty()) return emptyList()

        val moviesById = cachedMovieDao.getMovies(collection.movieIds)
            .associateBy { it.movieId }
        if (collection.movieIds.distinct().any { it !in moviesById }) return null

        return collection.movieIds.mapNotNull { moviesById[it]?.toDomain() }
    }
}
