package com.inventsolutions.cineverse.data.repository

import com.inventsolutions.cineverse.data.local.dao.CachedMovieCollectionDao
import com.inventsolutions.cineverse.data.local.dao.CachedMovieDao
import com.inventsolutions.cineverse.data.local.entity.CachedMovieCollectionEntity
import com.inventsolutions.cineverse.data.local.entity.CachedMovieEntity
import com.inventsolutions.cineverse.domain.model.Movie
import com.inventsolutions.cineverse.domain.model.MovieDetails
import com.inventsolutions.cineverse.domain.model.MovieDiscoveryFilters
import com.inventsolutions.cineverse.domain.model.MovieGenre
import com.inventsolutions.cineverse.domain.model.PagedResult
import com.inventsolutions.cineverse.domain.model.Person
import com.inventsolutions.cineverse.domain.model.PersonProfile
import com.inventsolutions.cineverse.domain.repository.MovieRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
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
        val repository = OfflineFirstMovieRepository(remote, movies, collections)

        val result = repository.getPopularMovies()

        assertTrue(result.isSuccess)
        assertEquals("Remote movie", result.getOrThrow().single().title)
        assertEquals("Remote movie", movies.records[7]?.title)
        assertEquals(listOf(7), collections.records["popular:1"]?.movieIds)
    }

    @Test
    fun remoteFailureReturnsOnlyMatchingCachedCollectionInSavedOrder() = runBlocking {
        val remote = FakeMovieRepository().apply {
            popularResult = Result.failure(IOException("Offline"))
        }
        val movies = FakeCachedMovieDao().apply {
            records[1] = movie(1, "First").toEntity()
            records[2] = movie(2, "Second").toEntity()
        }
        val collections = FakeCachedMovieCollectionDao().apply {
            records["popular:1"] = collection("popular:1", listOf(2, 1))
            records["trending:day:1"] = collection("trending:day:1", listOf(1))
        }
        val repository = OfflineFirstMovieRepository(remote, movies, collections)

        val result = repository.getPopularMovies()

        assertTrue(result.isSuccess)
        assertEquals(listOf("Second", "First"), result.getOrThrow().map(Movie::title))
    }

    @Test
    fun remoteFailureWithoutMatchingCacheRemainsFailure() = runBlocking {
        val remote = FakeMovieRepository().apply {
            popularResult = Result.failure(IOException("Offline"))
        }
        val repository = OfflineFirstMovieRepository(
            remote,
            FakeCachedMovieDao(),
            FakeCachedMovieCollectionDao()
        )

        val result = repository.getPopularMovies()

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IOException)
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

    private class FakeCachedMovieCollectionDao : CachedMovieCollectionDao {
        val records = mutableMapOf<String, CachedMovieCollectionEntity>()

        override suspend fun getCollection(cacheKey: String) = records[cacheKey]
        override suspend fun upsert(collection: CachedMovieCollectionEntity) {
            records[collection.cacheKey] = collection
        }
        override suspend fun deleteCollectionsBefore(cutoff: Long): Int = 0
    }

    private class FakeMovieRepository : MovieRepository {
        var popularResult: Result<List<Movie>> = Result.success(emptyList())

        override suspend fun getTrendingMovies() = Result.success(emptyList<Movie>())
        override suspend fun getPopularMovies(page: Int) = popularResult
        override suspend fun getTopRatedMovies(page: Int) = Result.success(emptyList<Movie>())
        override suspend fun getUpcomingMovies(page: Int) = Result.success(emptyList<Movie>())
        override suspend fun getNowPlayingMovies(page: Int) = Result.success(emptyList<Movie>())
        override suspend fun getMovieGenres() = Result.success(emptyList<MovieGenre>())
        override suspend fun discoverMoviesByGenre(genreId: Int, page: Int) = Result.success(emptyList<Movie>())
        override suspend fun discoverMovies(filters: MovieDiscoveryFilters, page: Int) =
            Result.success(PagedResult<Movie>(emptyList(), page, page, 0))
        override suspend fun getMovieDetails(movieId: Int): Result<MovieDetails> =
            Result.failure(UnsupportedOperationException())
        override suspend fun searchMovies(query: String, page: Int): Result<PagedResult<Movie>> =
            Result.success(PagedResult(emptyList(), page, page, 0))
        override suspend fun searchPeople(query: String, page: Int): Result<PagedResult<Person>> =
            Result.success(PagedResult(emptyList(), page, page, 0))
        override suspend fun getPersonProfile(personId: Int): Result<PersonProfile> =
            Result.failure(UnsupportedOperationException())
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
        cachedAt = 1L
    )

    private fun collection(key: String, ids: List<Int>) = CachedMovieCollectionEntity(
        cacheKey = key,
        movieIds = ids,
        page = 1,
        totalPages = 3,
        totalResults = ids.size,
        cachedAt = 1L
    )
}
