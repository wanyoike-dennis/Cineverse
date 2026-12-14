package com.inventsolutions.cineverse.domain.usecase

import com.inventsolutions.cineverse.domain.model.Movie
import com.inventsolutions.cineverse.domain.model.MovieDetails
import com.inventsolutions.cineverse.domain.model.MovieGenre
import com.inventsolutions.cineverse.domain.model.MovieDiscoveryFilters
import com.inventsolutions.cineverse.domain.model.PagedResult
import com.inventsolutions.cineverse.domain.model.Person
import com.inventsolutions.cineverse.domain.repository.MovieRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GetHomeDiscoveryUseCaseTest {

    @Test
    fun loadsEveryHomeDiscoveryCategory() = runBlocking {
        val useCase = GetHomeDiscoveryUseCase(FakeMovieRepository())

        val result = useCase()

        assertTrue(result.trending.isSuccess)
        assertTrue(result.popular.isSuccess)
        assertTrue(result.topRated.isSuccess)
        assertTrue(result.nowPlaying.isSuccess)
        assertTrue(result.upcoming.isSuccess)
        assertTrue(result.genres.isSuccess)
        assertEquals("Sample movie", result.trending.getOrThrow().single().title)
        assertEquals("Action", result.genres.getOrThrow().single().name)
    }

    private class FakeMovieRepository : MovieRepository {
        private val movie = Movie(
            id = 1,
            title = "Sample movie",
            overview = "",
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

        override suspend fun getTrendingMovies() = Result.success(listOf(movie))
        override suspend fun getPopularMovies(page: Int) = Result.success(listOf(movie))
        override suspend fun getTopRatedMovies(page: Int) = Result.success(listOf(movie))
        override suspend fun getUpcomingMovies(page: Int) = Result.success(listOf(movie))
        override suspend fun getNowPlayingMovies(page: Int) = Result.success(listOf(movie))
        override suspend fun getMovieGenres() = Result.success(listOf(MovieGenre(28, "Action")))
        override suspend fun discoverMoviesByGenre(genreId: Int, page: Int) =
            Result.success(listOf(movie))

        override suspend fun getMovieDetails(movieId: Int): Result<MovieDetails> =
            Result.success(
                MovieDetails(
                    movie = movie,
                    originalTitle = movie.title,
                    tagline = "",
                    status = "Released",
                    runtimeMinutes = null,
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
            )

        override suspend fun discoverMovies(filters: MovieDiscoveryFilters, page: Int) = Result.success(PagedResult(listOf(movie), page, 1, 1))
        override suspend fun searchMovies(query: String, page: Int) = Result.success(PagedResult(listOf(movie), page, 1, 1))
        override suspend fun searchPeople(query: String, page: Int) = Result.success(PagedResult(emptyList<Person>(), page, 0, 0))
        override suspend fun getPersonProfile(personId: Int): Result<com.inventsolutions.cineverse.domain.model.PersonProfile> =
            Result.failure(UnsupportedOperationException("Person profiles are not used by this test fake"))
    }
}
