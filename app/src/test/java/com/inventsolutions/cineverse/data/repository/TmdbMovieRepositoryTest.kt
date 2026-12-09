package com.inventsolutions.cineverse.data.repository

import com.inventsolutions.cineverse.core.network.TmdbApiService
import com.inventsolutions.cineverse.data.remote.dto.TmdbGenreDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbGenreListResponseDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbMovieDetailsDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbMovieDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbMovieListResponseDto
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class TmdbMovieRepositoryTest {

    @Test
    fun getPopularMoviesMapsApiResults() = runBlocking {
        val repository = TmdbMovieRepository(FakeTmdbApiService())
        val result = repository.getPopularMovies()

        assertTrue(result.isSuccess)
        assertEquals("Test Movie", result.getOrThrow().single().title)
    }

    @Test
    fun getMovieDetailsMapsRichApiResponse() = runBlocking {
        val repository = TmdbMovieRepository(FakeTmdbApiService())
        val result = repository.getMovieDetails(550)

        assertTrue(result.isSuccess)
        assertEquals("Test Movie", result.getOrThrow().movie.title)
        assertEquals(90, result.getOrThrow().runtimeMinutes)
        assertEquals("Action", result.getOrThrow().genres.single().name)
    }

    @Test
    fun getMovieGenresMapsApiResults() = runBlocking {
        val repository = TmdbMovieRepository(FakeTmdbApiService())
        val result = repository.getMovieGenres()

        assertTrue(result.isSuccess)
        assertEquals("Action", result.getOrThrow().single().name)
        assertEquals(28, result.getOrThrow().single().id)
    }

    @Test
    fun returnsFailureWhenApiRequestFails() = runBlocking {
        val repository = TmdbMovieRepository(
            FakeTmdbApiService().apply { shouldFail = true }
        )

        val result = repository.getTrendingMovies()

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IOException)
    }

    private class FakeTmdbApiService : TmdbApiService {
        var shouldFail: Boolean = false

        private fun response() = TmdbMovieListResponseDto(
            results = listOf(TmdbMovieDto(id = 1, title = "Test Movie"))
        )

        private fun maybeFail(): TmdbMovieListResponseDto {
            if (shouldFail) throw IOException("Network unavailable")
            return response()
        }

        override suspend fun getTrendingMovies(language: String, page: Int) = maybeFail()
        override suspend fun getPopularMovies(language: String, page: Int) = maybeFail()
        override suspend fun getTopRatedMovies(language: String, page: Int) = maybeFail()
        override suspend fun getUpcomingMovies(language: String, page: Int) = maybeFail()
        override suspend fun getNowPlayingMovies(language: String, page: Int) = maybeFail()

        override suspend fun getMovieGenres(language: String) =
            TmdbGenreListResponseDto(genres = listOf(TmdbGenreDto(id = 28, name = "Action")))

        override suspend fun discoverMoviesByGenre(
            genreId: Int,
            language: String,
            page: Int,
            sortBy: String
        ) = maybeFail()

        override suspend fun getMovieDetails(movieId: Int, language: String, appendToResponse: String) =
            TmdbMovieDetailsDto(id = movieId, title = "Test Movie", runtime = 90, genres = listOf(TmdbGenreDto(28, "Action")) )

        override suspend fun searchMovies(
            query: String,
            includeAdult: Boolean,
            language: String,
            page: Int
        ) = maybeFail()
    }
}
