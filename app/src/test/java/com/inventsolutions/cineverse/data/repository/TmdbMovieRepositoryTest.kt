package com.inventsolutions.cineverse.data.repository

import com.inventsolutions.cineverse.core.network.TmdbApiService
import com.inventsolutions.cineverse.data.remote.dto.TmdbGenreDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbGenreListResponseDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbMovieDetailsDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbMovieDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbMovieListResponseDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbPersonDetailsDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbPersonDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbPersonMovieCreditDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbPersonMovieCreditsDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbPersonSearchResponseDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbTvShowDetailsDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbTvSeasonDetailsDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbTvEpisodeDetailsDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbTvShowListResponseDto
import com.inventsolutions.cineverse.domain.model.MovieDiscoveryFilters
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
    fun searchMoviesPreservesPaginationMetadata() = runBlocking {
        val repository = TmdbMovieRepository(FakeTmdbApiService())
        val result = repository.searchMovies("test", page = 2)

        assertTrue(result.isSuccess)
        assertEquals("Test Movie", result.getOrThrow().items.single().title)
        assertEquals(2, result.getOrThrow().page)
        assertEquals(4, result.getOrThrow().totalPages)
        assertEquals(61, result.getOrThrow().totalResults)
        assertTrue(result.getOrThrow().hasNextPage)
    }

    @Test
    fun discoverMoviesMapsFiltersAndPagination() = runBlocking {
        val repository = TmdbMovieRepository(FakeTmdbApiService())
        val result = repository.discoverMovies(
            MovieDiscoveryFilters(genreId = 28, releaseYear = 2024, minimumRating = 7.0),
            page = 2
        )

        assertTrue(result.isSuccess)
        assertEquals(2, result.getOrThrow().page)
        assertEquals("Test Movie", result.getOrThrow().items.single().title)
    }

    @Test
    fun searchPeopleMapsKnownForMovies() = runBlocking {
        val repository = TmdbMovieRepository(FakeTmdbApiService())
        val result = repository.searchPeople("Test", page = 1)

        assertTrue(result.isSuccess)
        assertEquals("Test Actor", result.getOrThrow().items.single().name)
        assertEquals("Test Movie", result.getOrThrow().items.single().knownFor.single().title)
        assertEquals(1, result.getOrThrow().totalPages)
    }

    @Test
    fun getPersonProfileSeparatesActingAndDirectingCredits() = runBlocking {
        val repository = TmdbMovieRepository(FakeTmdbApiService())
        val result = repository.getPersonProfile(9)

        assertTrue(result.isSuccess)
        val profile = result.getOrThrow()
        assertEquals("Test Actor", profile.name)
        assertEquals("Biography", profile.biography)
        assertEquals("Hero", profile.actingCredits.single().character)
        assertEquals("Director", profile.directingCredits.single().job)
        assertEquals(2, profile.directingCredits.single().movieId)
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

        private fun response(page: Int = 1) = TmdbMovieListResponseDto(
            page = page,
            results = listOf(TmdbMovieDto(id = 1, title = "Test Movie")),
            totalPages = 4,
            totalResults = 61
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

        override suspend fun discoverMovies(
            genreId: Int?,
            releaseYear: Int?,
            minimumRating: Double?,
            sortBy: String,
            language: String,
            page: Int
        ) = response(page)

        override suspend fun getMovieDetails(movieId: Int, language: String, appendToResponse: String) =
            TmdbMovieDetailsDto(
                id = movieId,
                title = "Test Movie",
                runtime = 90,
                genres = listOf(TmdbGenreDto(28, "Action"))
            )

        override suspend fun searchMovies(
            query: String,
            includeAdult: Boolean,
            language: String,
            page: Int
        ) = response(page)

        override suspend fun searchPeople(
            query: String,
            includeAdult: Boolean,
            language: String,
            page: Int
        ) = TmdbPersonSearchResponseDto(
            page = page,
            results = listOf(
                TmdbPersonDto(
                    id = 9,
                    name = "Test Actor",
                    knownForDepartment = "Acting",
                    knownFor = listOf(TmdbMovieDto(id = 1, title = "Test Movie"))
                )
            ),
            totalPages = 1,
            totalResults = 1
        )

        private fun tvResponse(page: Int = 1) = TmdbTvShowListResponseDto(
            page = page,
            results = emptyList(),
            totalPages = 1,
            totalResults = 0
        )

        override suspend fun getTrendingTvShows(language: String, page: Int) = tvResponse(page)
        override suspend fun getPopularTvShows(language: String, page: Int) = tvResponse(page)
        override suspend fun getTopRatedTvShows(language: String, page: Int) = tvResponse(page)
        override suspend fun getAiringTodayTvShows(language: String, page: Int) = tvResponse(page)
        override suspend fun getOnTheAirTvShows(language: String, page: Int) = tvResponse(page)

        override suspend fun getTvGenres(language: String) =
            TmdbGenreListResponseDto(genres = emptyList())

        override suspend fun discoverTvShowsByGenre(
            genreId: Int,
            language: String,
            page: Int,
            sortBy: String
        ) = tvResponse(page)

        override suspend fun searchTvShows(
            query: String,
            language: String,
            page: Int
        ) = tvResponse(page)

        override suspend fun getTvShowDetails(
            tvShowId: Int,
            language: String,
            appendToResponse: String
        ) = TmdbTvShowDetailsDto(id = tvShowId, name = "Test Series")

        override suspend fun getTvSeasonDetails(
            tvShowId: Int,
            seasonNumber: Int,
            language: String
        ) = TmdbTvSeasonDetailsDto(id = tvShowId, seasonNumber = seasonNumber)

        override suspend fun getTvEpisodeDetails(
            tvShowId: Int,
            seasonNumber: Int,
            episodeNumber: Int,
            language: String
        ) = TmdbTvEpisodeDetailsDto(
            id = episodeNumber,
            seasonNumber = seasonNumber,
            episodeNumber = episodeNumber
        )

        override suspend fun getPersonDetails(
            personId: Int,
            language: String,
            appendToResponse: String
        ) = TmdbPersonDetailsDto(
            id = personId,
            name = "Test Actor",
            biography = "Biography",
            movieCredits = TmdbPersonMovieCreditsDto(
                cast = listOf(
                    TmdbPersonMovieCreditDto(
                        id = 1,
                        title = "Test Movie",
                        character = "Hero",
                        creditId = "cast-1"
                    )
                ),
                crew = listOf(
                    TmdbPersonMovieCreditDto(
                        id = 2,
                        title = "Directed Movie",
                        job = "Director",
                        department = "Directing",
                        creditId = "crew-1"
                    ),
                    TmdbPersonMovieCreditDto(
                        id = 3,
                        title = "Written Movie",
                        job = "Writer",
                        department = "Writing",
                        creditId = "crew-2"
                    )
                )
            )
        )
    }
}
