package com.inventsolutions.cineverse.data.repository

import com.inventsolutions.cineverse.data.local.dao.CachedMovieCollectionDao
import com.inventsolutions.cineverse.data.local.dao.CachedMovieDao
import com.inventsolutions.cineverse.data.local.dao.CachedMovieDetailsDao
import com.inventsolutions.cineverse.data.local.entity.CachedMovieCollectionEntity
import com.inventsolutions.cineverse.data.local.entity.CachedMovieEntity
import com.inventsolutions.cineverse.data.local.entity.CachedMovieDetailsEntity
import com.inventsolutions.cineverse.domain.model.Movie
import com.inventsolutions.cineverse.domain.model.MovieDetails
import com.inventsolutions.cineverse.domain.model.MovieDiscoveryFilters
import com.inventsolutions.cineverse.domain.model.MovieGenre
import com.inventsolutions.cineverse.domain.model.PagedResult
import com.inventsolutions.cineverse.domain.model.Person
import com.inventsolutions.cineverse.domain.model.PersonProfile
import com.inventsolutions.cineverse.domain.repository.MovieRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class OfflineFirstMovieRepositoryTest {

    @Test
    fun successfulRemoteResponseIsCached() = runBlocking {
        val remote = FakeMovieRepository().apply {
            popularResult = Result.success(listOf(movie(7, "Remote movie")))
        }
        val movies = FakeCachedMovieDao()
        val collections = FakeCachedMovieCollectionDao()
        val repository = OfflineFirstMovieRepository(remote, movies, collections, FakeCachedMovieDetailsDao())

        val result = repository.getPopularMovies()

        assertTrue(result.isSuccess)
        assertEquals("Remote movie", result.getOrThrow().single().title)
        assertEquals("Remote movie", movies.records[7]?.title)
        assertEquals(listOf(7), collections.records["popular:1"]?.movieIds)
        assertEquals(1, remote.popularCalls)
    }

    @Test
    fun freshMatchingCacheIsReturnedWithoutRemoteRequest() = runBlocking {
        val remote = FakeMovieRepository().apply {
            popularResult = Result.failure(IOException("Should not be called"))
        }
        val movies = FakeCachedMovieDao().apply {
            records[7] = movie(7, "Fresh cached movie").toEntity()
        }
        val collections = FakeCachedMovieCollectionDao().apply {
            records["popular:1"] = collection("popular:1", listOf(7))
        }
        val repository = OfflineFirstMovieRepository(remote, movies, collections, FakeCachedMovieDetailsDao())

        val result = repository.getPopularMovies()

        assertTrue(result.isSuccess)
        assertEquals("Fresh cached movie", result.getOrThrow().single().title)
        assertEquals(0, remote.popularCalls)
    }

    @Test
    fun staleCacheIsUsedWhenRemoteRequestFailsWithinAllowedWindow() = runBlocking {
        val remote = FakeMovieRepository().apply {
            popularResult = Result.failure(IOException("Offline"))
        }
        val movies = FakeCachedMovieDao().apply {
            records[1] = movie(1, "First").toEntity()
            records[2] = movie(2, "Second").toEntity()
        }
        val staleAt = System.currentTimeMillis() -
            MovieCacheFreshnessPolicies.CATALOGUE.freshForMillis - 1_000L
        val collections = FakeCachedMovieCollectionDao().apply {
            records["popular:1"] = collection("popular:1", listOf(2, 1), cachedAt = staleAt)
            records["trending:day:1"] = collection("trending:day:1", listOf(1))
        }
        val repository = OfflineFirstMovieRepository(remote, movies, collections, FakeCachedMovieDetailsDao())

        val result = repository.getPopularMovies()

        assertTrue(result.isSuccess)
        assertEquals(listOf("Second", "First"), result.getOrThrow().map(Movie::title))
        assertEquals(1, remote.popularCalls)
    }

    @Test
    fun expiredCacheIsNotReturnedWhenRemoteRequestFails() = runBlocking {
        val remote = FakeMovieRepository().apply {
            popularResult = Result.failure(IOException("Offline"))
        }
        val movies = FakeCachedMovieDao().apply {
            records[7] = movie(7, "Expired cached movie").toEntity()
        }
        val expiredAt = System.currentTimeMillis() -
            MovieCacheFreshnessPolicies.CATALOGUE.maxStaleForMillis - 1L
        val collections = FakeCachedMovieCollectionDao().apply {
            records["popular:1"] = collection(
                "popular:1",
                listOf(7),
                cachedAt = expiredAt
            )
        }
        val repository = OfflineFirstMovieRepository(remote, movies, collections, FakeCachedMovieDetailsDao())

        val result = repository.getPopularMovies()

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IOException)
        assertFalse(collections.records.containsKey("popular:1"))
    }

    @Test
    fun pagedOfflineFallbackPreservesPaginationMetadata() = runBlocking {
        val remote = FakeMovieRepository().apply {
            searchMoviesResult = Result.failure(IOException("Offline"))
        }
        val movies = FakeCachedMovieDao().apply {
            records[22] = movie(22, "Cached result").toEntity()
        }
        val staleAt = System.currentTimeMillis() -
            MovieCacheFreshnessPolicies.SEARCH.freshForMillis - 1_000L
        val collections = FakeCachedMovieCollectionDao().apply {
            records["search-movies:alien:2"] = CachedMovieCollectionEntity(
                cacheKey = "search-movies:alien:2",
                movieIds = listOf(22),
                page = 2,
                totalPages = 5,
                totalResults = 41,
                cachedAt = staleAt
            )
        }
        val repository = OfflineFirstMovieRepository(remote, movies, collections, FakeCachedMovieDetailsDao())

        val result = repository.searchMovies("Alien", 2)

        assertTrue(result.isSuccess)
        assertEquals(listOf("Cached result"), result.getOrThrow().items.map(Movie::title))
        assertEquals(2, result.getOrThrow().page)
        assertEquals(5, result.getOrThrow().totalPages)
        assertEquals(41, result.getOrThrow().totalResults)
    }

    @Test
    fun remoteFailureWithoutMatchingCacheRemainsFailure() = runBlocking {
        val remote = FakeMovieRepository().apply {
            popularResult = Result.failure(IOException("Offline"))
        }
        val repository = OfflineFirstMovieRepository(
            remote,
            FakeCachedMovieDao(),
            FakeCachedMovieCollectionDao(),
            FakeCachedMovieDetailsDao()
        )

        val result = repository.getPopularMovies()

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IOException)
    }

    @Test(expected = CancellationException::class)
    fun cancellationIsNeverConvertedIntoCachedSuccess() {
        runBlocking {
            val remote = FakeMovieRepository().apply {
                popularResult = Result.failure(CancellationException("Cancelled"))
            }
            val movies = FakeCachedMovieDao().apply {
                records[7] = movie(7, "Cached movie").toEntity()
            }
            val staleAt = System.currentTimeMillis() -
                MovieCacheFreshnessPolicies.CATALOGUE.freshForMillis - 1_000L
            val collections = FakeCachedMovieCollectionDao().apply {
                records["popular:1"] = collection(
                    "popular:1",
                    listOf(7),
                    cachedAt = staleAt
                )
            }
            OfflineFirstMovieRepository(remote, movies, collections, FakeCachedMovieDetailsDao()).getPopularMovies()
        }
    }

    @Test
    fun movieDetailsAreCachedAfterSuccessfulRemoteResponse() = runBlocking {
        val expected = sampleMovieDetails()
        val remote = FakeMovieRepository().apply { movieDetailsResult = Result.success(expected) }
        val cache = FakeCachedMovieDetailsDao()
        val repository = OfflineFirstMovieRepository(
            remote, FakeCachedMovieDao(), FakeCachedMovieCollectionDao(), cache
        )

        val result = repository.getMovieDetails(expected.movie.id)

        assertTrue(result.isSuccess)
        assertEquals(expected, result.getOrThrow())
        assertTrue(cache.records.containsKey(expected.movie.id))
    }

    @Test
    fun cachedMovieDetailsAreReturnedWhenRemoteRequestFails() = runBlocking {
        val expected = sampleMovieDetails()
        val cache = FakeCachedMovieDetailsDao().apply {
            records[expected.movie.id] = CachedMovieDetailsEntity(
                expected.movie.id, com.google.gson.Gson().toJson(expected), System.currentTimeMillis()
            )
        }
        val remote = FakeMovieRepository().apply {
            movieDetailsResult = Result.failure(IOException("Unable to resolve host"))
        }
        val repository = OfflineFirstMovieRepository(
            remote, FakeCachedMovieDao(), FakeCachedMovieCollectionDao(), cache
        )

        val result = repository.getMovieDetails(expected.movie.id)

        assertTrue(result.isSuccess)
        assertEquals(expected, result.getOrThrow())
    }

    private class FakeCachedMovieDao : CachedMovieDao {
        val records = mutableMapOf<Int, CachedMovieEntity>()

        override suspend fun getMovie(movieId: Int) = records[movieId]
        override fun observeMovie(movieId: Int): Flow<CachedMovieEntity?> = flowOf(records[movieId])
        override suspend fun getMovies(movieIds: List<Int>) = movieIds.mapNotNull(records::get)
        override suspend fun upsert(movie: CachedMovieEntity) { records[movie.movieId] = movie }
        override suspend fun upsertAll(movies: List<CachedMovieEntity>) {
            movies.forEach { records[it.movieId] = it }
        }
        override suspend fun deleteCachedBefore(cutoff: Long): Int = 0
        override suspend fun clearCache() { records.clear() }
    }

    private class FakeCachedMovieDetailsDao : CachedMovieDetailsDao {
        val records = mutableMapOf<Int, CachedMovieDetailsEntity>()
        override suspend fun getDetails(movieId: Int) = records[movieId]
        override suspend fun upsert(details: CachedMovieDetailsEntity) { records[details.movieId] = details }
        override suspend fun deleteDetailsBefore(cutoff: Long): Int {
            val expiredIds = records.filterValues { it.cachedAt < cutoff }.keys.toList()
            expiredIds.forEach(records::remove)
            return expiredIds.size
        }
    }

    private class FakeCachedMovieCollectionDao : CachedMovieCollectionDao {
        val records = mutableMapOf<String, CachedMovieCollectionEntity>()

        override suspend fun getCollection(cacheKey: String) = records[cacheKey]
        override suspend fun upsert(collection: CachedMovieCollectionEntity) {
            records[collection.cacheKey] = collection
        }
        override suspend fun deleteCollection(cacheKey: String) {
            records.remove(cacheKey)
        }
        override suspend fun deleteCollectionsBefore(cutoff: Long): Int = 0
        override suspend fun clearAllCollections() { records.clear() }
    }

    private class FakeMovieRepository : MovieRepository {
        var popularResult: Result<List<Movie>> = Result.success(emptyList())
        var searchMoviesResult: Result<PagedResult<Movie>> =
            Result.success(PagedResult(emptyList(), 1, 1, 0))
        var popularCalls = 0
        var movieDetailsResult: Result<MovieDetails> = Result.failure(UnsupportedOperationException())

        override suspend fun getTrendingMovies() = Result.success(emptyList<Movie>())
        override suspend fun getPopularMovies(page: Int): Result<List<Movie>> {
            popularCalls++
            return popularResult
        }
        override suspend fun getTopRatedMovies(page: Int) = Result.success(emptyList<Movie>())
        override suspend fun getUpcomingMovies(page: Int) = Result.success(emptyList<Movie>())
        override suspend fun getNowPlayingMovies(page: Int) = Result.success(emptyList<Movie>())
        override suspend fun getMovieGenres() = Result.success(emptyList<MovieGenre>())
        override suspend fun discoverMoviesByGenre(genreId: Int, page: Int) = Result.success(emptyList<Movie>())
        override suspend fun discoverMovies(filters: MovieDiscoveryFilters, page: Int) =
            Result.success(PagedResult<Movie>(emptyList(), page, page, 0))
        override suspend fun getMovieDetails(movieId: Int): Result<MovieDetails> = movieDetailsResult
        override suspend fun searchMovies(query: String, page: Int): Result<PagedResult<Movie>> =
            searchMoviesResult
        override suspend fun searchPeople(query: String, page: Int): Result<PagedResult<Person>> =
            Result.success(PagedResult(emptyList(), page, page, 0))
        override suspend fun getPersonProfile(personId: Int): Result<PersonProfile> =
            Result.failure(UnsupportedOperationException())
    }

    private fun sampleMovieDetails(): MovieDetails {
        val movie = movie(99, "Offline test movie")
        return MovieDetails(
            movie = movie,
            originalTitle = movie.title,
            tagline = "",
            status = "Released",
            runtimeMinutes = 100,
            budget = 0L,
            revenue = 0L,
            genres = emptyList(),
            productionCompanies = emptyList(),
            productionCountries = emptyList(),
            spokenLanguages = emptyList(),
            cast = emptyList(),
            crew = emptyList(),
            trailers = emptyList(),
            similarMovies = emptyList(),
            recommendedMovies = emptyList()
        )
    }

    private fun movie(id: Int, title: String) = Movie(
        id = id,
        title = title,
        overview = "Overview",
        posterPath = null,
        backdropPath = null,
        releaseDate = null,
        voteAverage = 7.5,
        voteCount = 10,
        genreIds = emptyList(),
        originalLanguage = "en",
        popularity = 10.0,
        isAdult = false
    )

    private fun Movie.toEntity() = CachedMovieEntity(
        movieId = id,
        title = title,
        overview = overview,
        posterPath = posterPath,
        backdropPath = backdropPath,
        releaseDate = releaseDate,
        voteAverage = voteAverage,
        voteCount = voteCount,
        genreIds = genreIds,
        originalLanguage = originalLanguage,
        popularity = popularity,
        isAdult = isAdult,
        cachedAt = System.currentTimeMillis()
    )

    private fun collection(
        key: String,
        ids: List<Int>,
        cachedAt: Long = System.currentTimeMillis()
    ) = CachedMovieCollectionEntity(
        cacheKey = key,
        movieIds = ids,
        page = 1,
        totalPages = 3,
        totalResults = ids.size,
        cachedAt = cachedAt
    )
}
