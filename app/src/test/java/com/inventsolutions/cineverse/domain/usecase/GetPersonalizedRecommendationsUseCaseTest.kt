package com.inventsolutions.cineverse.domain.usecase

import com.inventsolutions.cineverse.domain.model.Movie
import com.inventsolutions.cineverse.domain.model.MovieCollectionEntry
import com.inventsolutions.cineverse.domain.model.MovieDetails
import com.inventsolutions.cineverse.domain.model.MovieDiscoveryFilters
import com.inventsolutions.cineverse.domain.model.MovieGenre
import com.inventsolutions.cineverse.domain.model.PagedResult
import com.inventsolutions.cineverse.domain.model.Person
import com.inventsolutions.cineverse.domain.repository.MovieRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class GetPersonalizedRecommendationsUseCaseTest {

    @Test
    fun ranksMoviesByGenresFromFavoritesAndHighlyRatedWatchedMovies() = runTest {
        val actionPick = movie(10, genres = listOf(ACTION), rating = 6.0)
        val comedyPick = movie(11, genres = listOf(COMEDY), rating = 9.8)
        val repository = FakeMovieRepository(
            genreCandidates = mapOf(ACTION to listOf(actionPick), COMEDY to listOf(comedyPick))
        )
        val useCase = GetPersonalizedRecommendationsUseCase(repository)
        val collection = listOf(
            entry(movie(1, genres = listOf(ACTION)), favorite = true),
            entry(movie(2, genres = listOf(ACTION)), watched = true, personalRating = 5),
            entry(movie(3, genres = listOf(COMEDY)), watched = true, personalRating = 3)
        )

        val result = useCase(collection).getOrThrow()

        assertEquals(actionPick.id, result.first().id)
    }

    @Test
    fun excludesMoviesAlreadyInCollectionsAndAdultCandidates() = runTest {
        val alreadySaved = movie(1, genres = listOf(ACTION))
        val adult = movie(2, genres = listOf(ACTION), adult = true)
        val eligible = movie(3, genres = listOf(ACTION))
        val repository = FakeMovieRepository(
            genreCandidates = mapOf(ACTION to listOf(alreadySaved, adult, eligible))
        )

        val result = GetPersonalizedRecommendationsUseCase(repository)(
            listOf(entry(alreadySaved, favorite = true))
        ).getOrThrow()

        assertEquals(listOf(eligible.id), result.map { it.id })
        assertFalse(result.any { it.isAdult })
    }

    @Test
    fun usesTrendingFallbackWhenThereIsNoPositivePreferenceHistory() = runTest {
        val fallback = movie(20, genres = listOf(COMEDY))
        val repository = FakeMovieRepository(trending = listOf(fallback))
        val lowRated = entry(movie(1, genres = listOf(ACTION)), watched = true, personalRating = 1)

        val result = GetPersonalizedRecommendationsUseCase(repository)(listOf(lowRated)).getOrThrow()

        assertEquals(listOf(fallback.id), result.map { it.id })
    }

    @Test
    fun appliesRequestedResultLimit() = runTest {
        val candidates = (10..14).map { movie(it, genres = listOf(ACTION)) }
        val repository = FakeMovieRepository(genreCandidates = mapOf(ACTION to candidates))

        val result = GetPersonalizedRecommendationsUseCase(repository)(
            listOf(entry(movie(1, genres = listOf(ACTION)), favorite = true)),
            limit = 2
        ).getOrThrow()

        assertEquals(2, result.size)
    }

    private class FakeMovieRepository(
        private val genreCandidates: Map<Int, List<Movie>> = emptyMap(),
        private val trending: List<Movie> = emptyList(),
        private val popular: List<Movie> = emptyList()
    ) : MovieRepository {
        override suspend fun getTrendingMovies() = Result.success(trending)
        override suspend fun getPopularMovies(page: Int) = Result.success(popular)
        override suspend fun getTopRatedMovies(page: Int) = Result.success(emptyList<Movie>())
        override suspend fun getUpcomingMovies(page: Int) = Result.success(emptyList<Movie>())
        override suspend fun getNowPlayingMovies(page: Int) = Result.success(emptyList<Movie>())
        override suspend fun getMovieGenres() = Result.success(emptyList<MovieGenre>())
        override suspend fun discoverMoviesByGenre(genreId: Int, page: Int) =
            Result.success(genreCandidates[genreId].orEmpty())
        override suspend fun discoverMovies(filters: MovieDiscoveryFilters, page: Int) =
            Result.success(PagedResult(emptyList<Movie>(), page, 0, 0))
        override suspend fun getMovieDetails(movieId: Int): Result<MovieDetails> =
            Result.failure(UnsupportedOperationException())
        override suspend fun searchMovies(query: String, page: Int) =
            Result.success(PagedResult(emptyList<Movie>(), page, 0, 0))
        override suspend fun searchPeople(query: String, page: Int) =
            Result.success(PagedResult(emptyList<Person>(), page, 0, 0))
        override suspend fun getPersonProfile(personId: Int) =
            Result.failure<com.inventsolutions.cineverse.domain.model.PersonProfile>(UnsupportedOperationException())
    }

    private companion object {
        const val ACTION = 28
        const val COMEDY = 35

        fun entry(
            movie: Movie,
            favorite: Boolean = false,
            watched: Boolean = false,
            watchlist: Boolean = false,
            personalRating: Int? = null
        ) = MovieCollectionEntry(movie, favorite, watchlist, watched, personalRating)

        fun movie(
            id: Int,
            genres: List<Int>,
            rating: Double = 7.0,
            adult: Boolean = false
        ) = Movie(
            id = id,
            title = "Movie $id",
            overview = "",
            posterPath = null,
            backdropPath = null,
            releaseDate = null,
            voteAverage = rating,
            voteCount = 100,
            genreIds = genres,
            originalLanguage = "en",
            popularity = 10.0,
            isAdult = adult
        )
    }
}
