package com.inventsolutions.cineverse.data.repository

import com.inventsolutions.cineverse.data.local.dao.CachedMovieCollectionDao
import com.inventsolutions.cineverse.data.local.dao.CachedMovieDao
import com.inventsolutions.cineverse.data.local.dao.CachedMovieDetailsDao
import com.inventsolutions.cineverse.data.local.entity.CachedMovieCollectionEntity
import com.inventsolutions.cineverse.data.local.entity.CachedMovieDetailsEntity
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
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import java.util.Locale
import javax.inject.Inject
import javax.inject.Named

/**
 * Coordinates TMDB and Room for movie catalogue requests.
 *
 * Fresh matching cache entries are served immediately. Older entries are refreshed
 * from TMDB, with a bounded stale-cache fallback if the request fails. Feed keys
 * remain isolated so unrelated catalogue results are never mixed.
 */
class OfflineFirstMovieRepository @Inject constructor(
    @Named("remote") private val remote: MovieRepository,
    private val cachedMovieDao: CachedMovieDao,
    private val cachedCollectionDao: CachedMovieCollectionDao,
    private val cachedMovieDetailsDao: CachedMovieDetailsDao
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

    override suspend fun getMovieDetails(movieId: Int): Result<MovieDetails> {
        val cachedRow = try {
            cachedMovieDetailsDao.getDetails(movieId)
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            null
        }
        val now = System.currentTimeMillis()
        val cached = if (cachedRow != null &&
            (now - cachedRow.cachedAt).coerceAtLeast(0L) <=
            MovieCacheFreshnessPolicies.DETAILS_MAX_STALE_MILLIS
        ) {
            try {
                Gson().fromJson(cachedRow.detailsJson, MovieDetails::class.java)
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                null
            }
        } else {
            null
        }
        if (cachedRow != null && cached == null) {
            try {
                cachedMovieDetailsDao.deleteDetailsBefore(
                    now - MovieCacheFreshnessPolicies.DETAILS_MAX_STALE_MILLIS
                )
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                // Cache cleanup must not block a network request.
            }
        }

        val remoteResult = remote.getMovieDetails(movieId)
        if (remoteResult.isSuccess) {
            val details = remoteResult.getOrThrow()
            try {
                val cachedAt = System.currentTimeMillis()
                cachedMovieDetailsDao.upsert(
                    CachedMovieDetailsEntity(movieId, Gson().toJson(details), cachedAt)
                )
                cachedMovieDetailsDao.deleteDetailsBefore(
                    cachedAt - MovieCacheFreshnessPolicies.DETAILS_MAX_STALE_MILLIS
                )
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                // A local cache failure must not hide a successful network response.
            }
            return remoteResult
        }

        val failure = remoteResult.exceptionOrNull() ?: IllegalStateException("Movie details request failed")
        if (failure is CancellationException) throw failure
        return if (cached != null) Result.success(cached) else Result.failure(failure)
    }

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
        val policy = MovieCacheFreshnessPolicies.forCacheKey(cacheKey)
        val cached = readCachedSnapshot(cacheKey)
        if (cached != null && cached.ageMillis() <= policy.freshForMillis) {
            return Result.success(cached.movies)
        }

        val remoteResult = request()
        if (remoteResult.isSuccess) {
            val movies = remoteResult.getOrThrow()
            persist(cacheKey, movies, page = 1, totalPages = 1, totalResults = movies.size)
            return remoteResult
        }

        val failure = remoteResult.exceptionOrNull() ?: IllegalStateException("Movie request failed")
        if (failure is CancellationException) throw failure
        if (cached != null && cached.ageMillis() <= policy.maxStaleForMillis) {
            return Result.success(cached.movies)
        }
        if (cached != null) cachedCollectionDao.deleteCollection(cacheKey)
        return Result.failure(failure)
    }

    private suspend fun fetchPaged(
        cacheKey: String,
        request: suspend () -> Result<PagedResult<Movie>>
    ): Result<PagedResult<Movie>> {
        val policy = MovieCacheFreshnessPolicies.forCacheKey(cacheKey)
        val cached = readCachedSnapshot(cacheKey)
        if (cached != null && cached.ageMillis() <= policy.freshForMillis) {
            return Result.success(cached.toPagedResult())
        }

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
        if (cached != null && cached.ageMillis() <= policy.maxStaleForMillis) {
            return Result.success(cached.toPagedResult())
        }
        if (cached != null) cachedCollectionDao.deleteCollection(cacheKey)
        return Result.failure(failure)
    }

    private suspend fun persist(
        cacheKey: String,
        movies: List<Movie>,
        page: Int,
        totalPages: Int,
        totalResults: Int
    ) {
        try {
            val cachedAt = System.currentTimeMillis()
            if (movies.isNotEmpty()) {
                cachedMovieDao.upsertAll(movies.map { it.toCachedEntity(cachedAt) })
            }
            cachedCollectionDao.upsert(
                CachedMovieCollectionEntity(
                    cacheKey = cacheKey,
                    movieIds = movies.map(Movie::id),
                    page = page,
                    totalPages = totalPages,
                    totalResults = totalResults,
                    cachedAt = cachedAt
                )
            )

            // Prune only data older than the longest supported stale window.
            // Movie rows are refreshed whenever a newer collection references them.
            val retentionCutoff =
                cachedAt - MovieCacheFreshnessPolicies.MAX_CACHE_RETENTION_MILLIS
            cachedCollectionDao.deleteCollectionsBefore(retentionCutoff)
            cachedMovieDao.deleteCachedBefore(retentionCutoff)
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            // A cache write must not turn a successful online response into a failure.
        }
    }

    private suspend fun readCachedSnapshot(cacheKey: String): CachedMoviesSnapshot? {
        val collection = cachedCollectionDao.getCollection(cacheKey) ?: return null
        if (collection.movieIds.isEmpty()) return CachedMoviesSnapshot(emptyList(), collection)

        val moviesById = cachedMovieDao.getMovies(collection.movieIds)
            .associateBy { it.movieId }
        if (collection.movieIds.distinct().any { it !in moviesById }) return null

        val movies = collection.movieIds.mapNotNull { moviesById[it]?.toDomain() }
        return CachedMoviesSnapshot(movies, collection)
    }

    private data class CachedMoviesSnapshot(
        val movies: List<Movie>,
        val collection: CachedMovieCollectionEntity
    ) {
        fun ageMillis(): Long =
            (System.currentTimeMillis() - collection.cachedAt).coerceAtLeast(0L)

        fun toPagedResult(): PagedResult<Movie> = PagedResult(
            items = movies,
            page = collection.page,
            totalPages = collection.totalPages,
            totalResults = collection.totalResults
        )
    }
}
