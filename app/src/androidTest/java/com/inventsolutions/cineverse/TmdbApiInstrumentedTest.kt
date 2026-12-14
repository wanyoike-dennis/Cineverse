package com.inventsolutions.cineverse

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.inventsolutions.cineverse.core.network.NetworkModule
import com.inventsolutions.cineverse.core.network.TmdbApiService
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TmdbApiInstrumentedTest {

    @Test
    fun useAppContext() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.inventsolutions.cineverse", appContext.packageName)
    }

    @Test
    fun trendingEndpointReturnsMovies() = runBlocking {
        val response = request { api().getTrendingMovies() }
        assertHasMovies(response.results.map { it.id to it.title })
        assertTrue(response.totalResults > 0)
    }

    @Test
    fun popularEndpointReturnsMovies() = runBlocking {
        val response = request { api().getPopularMovies() }
        assertHasMovies(response.results.map { it.id to it.title })
        assertTrue(response.totalResults > 0)
    }

    @Test
    fun topRatedEndpointReturnsMovies() = runBlocking {
        val response = request { api().getTopRatedMovies() }
        assertHasMovies(response.results.map { it.id to it.title })
        assertTrue(response.totalResults > 0)
    }

    @Test
    fun upcomingEndpointReturnsMovies() = runBlocking {
        val response = request { api().getUpcomingMovies() }
        assertHasMovies(response.results.map { it.id to it.title })
    }

    @Test
    fun nowPlayingEndpointReturnsMovies() = runBlocking {
        val response = request { api().getNowPlayingMovies() }
        assertHasMovies(response.results.map { it.id to it.title })
    }

    @Test
    fun movieGenresEndpointReturnsGenres() = runBlocking {
        val response = request { api().getMovieGenres() }
        assertFalse("TMDB should return movie genres.", response.genres.isEmpty())
        assertTrue("Genre IDs should be valid.", response.genres.all { it.id > 0 })
    }

    @Test
    fun genreDiscoveryEndpointReturnsMoviesForGenre() = runBlocking {
        // 28 is the TMDB Action genre.
        val response = request { api().discoverMoviesByGenre(genreId = 28) }
        assertHasMovies(response.results.map { it.id to it.title })
    }

    @Test
    fun movieDetailsEndpointReturnsRequestedMovie() = runBlocking {
        val movie = request { api().getMovieDetails(movieId = 550) }
        assertEquals(550, movie.id)
        assertTrue(!movie.title.isNullOrBlank())
    }

    @Test
    fun movieSearchEndpointReturnsMatchingResults() = runBlocking {
        val response = request { api().searchMovies(query = "The Matrix") }
        assertFalse(response.results.isEmpty())
        assertTrue(response.results.any { it.title.equals("The Matrix", ignoreCase = true) })
    }

    @Test
    fun peopleSearchEndpointReturnsPeople() = runBlocking {
        val response = request { api().searchPeople(query = "Keanu Reeves") }
        assertFalse("TMDB should return people for a known actor.", response.results.isEmpty())
        assertTrue(response.results.any { it.name.contains("Keanu", ignoreCase = true) })
    }

    @Test
    fun filteredDiscoveryEndpointAcceptsExploreFilters() = runBlocking {
        val response = request {
            api().discoverMovies(
                genreId = 28,
                releaseYear = 2024,
                minimumRating = 6.0,
                sortBy = "vote_average.desc"
            )
        }
        assertTrue("TMDB should report the requested first page.", response.page == 1)
        assertTrue("The filtered result should not exceed the TMDB result cap.", response.results.size <= 20)
    }

    private fun api(): TmdbApiService {
        assumeTrue(
            "Configure TMDB_API_KEY in local.properties to run live API tests.",
            BuildConfig.TMDB_API_KEY.isNotBlank()
        )
        return NetworkModule.provideTmdbApiService(
            NetworkModule.provideRetrofit(NetworkModule.provideOkHttpClient())
        )
    }

    private suspend fun <T> request(block: suspend () -> T): T =
        try {
            withTimeout(30_000L) { block() }
        } catch (exception: Exception) {
            throw AssertionError(
                "TMDB request failed. Check device internet access and local API configuration.",
                exception
            )
        }

    private fun assertHasMovies(movies: List<Pair<Int, String?>>) {
        assertFalse("TMDB should return at least one movie.", movies.isEmpty())
        assertTrue("The first movie should have a valid TMDB ID.", movies.first().first > 0)
        assertTrue("The first movie should have a title.", !movies.first().second.isNullOrBlank())
    }
}
