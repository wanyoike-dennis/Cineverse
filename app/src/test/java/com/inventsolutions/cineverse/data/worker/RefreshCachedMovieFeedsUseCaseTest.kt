package com.inventsolutions.cineverse.data.worker

import com.inventsolutions.cineverse.data.local.dao.CachedMovieCollectionDao
import com.inventsolutions.cineverse.data.local.entity.CachedMovieCollectionEntity
import com.inventsolutions.cineverse.domain.model.Movie
import com.inventsolutions.cineverse.domain.model.MovieDetails
import com.inventsolutions.cineverse.domain.model.MovieDiscoveryFilters
import com.inventsolutions.cineverse.domain.model.MovieGenre
import com.inventsolutions.cineverse.domain.model.PagedResult
import com.inventsolutions.cineverse.domain.model.Person
import com.inventsolutions.cineverse.domain.model.PersonProfile
import com.inventsolutions.cineverse.domain.repository.MovieRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class RefreshCachedMovieFeedsUseCaseTest {

    @Test
    fun refreshesOnlyFeedsThatAlreadyHaveCachedSnapshots() = runBlocking {
        val repository = FakeMovieRepository()
        val collections = FakeCachedMovieCollectionDao(
            "trending:day:1",
            "popular:1"
        )

        val result = RefreshCachedMovieFeedsUseCase(repository, collections)()

        assertTrue(result)
        assertEquals(listOf("trending", "popular"), repository.calls)
    }

    @Test
    fun doesNotMakeRequestsWhenNoFeedHasBeenCached() = runBlocking {
        val repository = FakeMovieRepository()
        val result = RefreshCachedMovieFeedsUseCase(
            repository,
            FakeCachedMovieCollectionDao()
        )()

        assertTrue(result)
        assertTrue(repository.calls.isEmpty())
    }


    @Test
    fun retriesWhenRepositoryReturnsStaleFallbackWithoutRefreshingSnapshot() = runBlocking {
        val repository = FakeMovieRepository()
        val collections = FakeCachedMovieCollectionDao("popular:1")
        val staleCachedAt = System.currentTimeMillis() -
            com.inventsolutions.cineverse.data.repository.MovieCacheFreshnessPolicies.CATALOGUE.freshForMillis - 1_000L
        collections.records["popular:1"] = CachedMovieCollectionEntity(
            cacheKey = "popular:1",
            movieIds = emptyList(),
            page = 1,
            totalPages = 1,
            totalResults = 0,
            cachedAt = staleCachedAt
        )

        // The offline-first repository can return stale cached content as success
        // after its remote request fails. It does not update cachedAt in that case.
        val result = RefreshCachedMovieFeedsUseCase(repository, collections)()

        assertFalse(result)
        assertEquals(listOf("popular"), repository.calls)
    }

    @Test
    fun reportsFailureSoWorkManagerCanRetry() = runBlocking {
        val repository = FakeMovieRepository().apply {
            popularResult = Result.failure(IOException("Temporary network failure"))
        }
        val result = RefreshCachedMovieFeedsUseCase(
            repository,
            FakeCachedMovieCollectionDao("popular:1")
        )()

        assertFalse(result)
        assertEquals(listOf("popular"), repository.calls)
    }

    private class FakeCachedMovieCollectionDao(
        vararg keys: String
    ) : CachedMovieCollectionDao {
        val records = keys.associateWith { key ->
            CachedMovieCollectionEntity(
                cacheKey = key,
                movieIds = emptyList(),
                page = 1,
                totalPages = 1,
                totalResults = 0,
                cachedAt = System.currentTimeMillis()
            )
        }.toMutableMap()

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
        val calls = mutableListOf<String>()
        var popularResult: Result<List<Movie>> = Result.success(emptyList())

        override suspend fun getTrendingMovies(): Result<List<Movie>> {
            calls += "trending"
            return Result.success(emptyList())
        }

        override suspend fun getPopularMovies(page: Int): Result<List<Movie>> {
            calls += "popular"
            return popularResult
        }

        override suspend fun getTopRatedMovies(page: Int): Result<List<Movie>> {
            calls += "top-rated"
            return Result.success(emptyList())
        }

        override suspend fun getUpcomingMovies(page: Int): Result<List<Movie>> {
            calls += "upcoming"
            return Result.success(emptyList())
        }

        override suspend fun getNowPlayingMovies(page: Int): Result<List<Movie>> {
            calls += "now-playing"
            return Result.success(emptyList())
        }

        override suspend fun getMovieGenres(): Result<List<MovieGenre>> =
            Result.success(emptyList())

        override suspend fun discoverMoviesByGenre(
            genreId: Int,
            page: Int
        ): Result<List<Movie>> = Result.success(emptyList())

        override suspend fun discoverMovies(
            filters: MovieDiscoveryFilters,
            page: Int
        ): Result<PagedResult<Movie>> =
            Result.success(PagedResult(emptyList(), page, page, 0))

        override suspend fun getMovieDetails(movieId: Int): Result<MovieDetails> =
            Result.failure(UnsupportedOperationException())

        override suspend fun searchMovies(
            query: String,
            page: Int
        ): Result<PagedResult<Movie>> =
            Result.success(PagedResult(emptyList(), page, page, 0))

        override suspend fun searchPeople(
            query: String,
            page: Int
        ): Result<PagedResult<Person>> =
            Result.success(PagedResult(emptyList(), page, page, 0))

        override suspend fun getPersonProfile(personId: Int): Result<PersonProfile> =
            Result.failure(UnsupportedOperationException())
    }
}
