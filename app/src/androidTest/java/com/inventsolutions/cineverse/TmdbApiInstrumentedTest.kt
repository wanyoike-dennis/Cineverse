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

/**
 * Live endpoint checks using the same Retrofit and OkHttp configuration as the app.
 * These tests run on an Android device/emulator and require TMDB_API_KEY in local.properties.
 */
@RunWith(AndroidJUnit4::class)
class TmdbApiInstrumentedTest {

    @Test
    fun useAppContext() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.inventsolutions.cineverse", appContext.packageName)
    }

    @Test
    fun trendingEndpointReturnsMovies() = runBlocking {
        val service = api()
        val response = request { service.getTrendingMovies() }

        assertHasMovies(response.results.map { it.id to it.title })
        assertTrue("TMDB should report at least one trending result.", response.totalResults > 0)
    }

    @Test
    fun popularEndpointReturnsMovies() = runBlocking {
        val service = api()
        val response = request { service.getPopularMovies() }

        assertHasMovies(response.results.map { it.id to it.title })
        assertTrue("TMDB should report at least one popular result.", response.totalResults > 0)
    }

    @Test
    fun movieDetailsEndpointReturnsRequestedMovie() = runBlocking {
        // TMDB movie ID 550 is Fight Club.
        val service = api()
        val movie = request { service.getMovieDetails(movieId = 550) }

        assertEquals("The details response should match the requested movie ID.", 550, movie.id)
        assertTrue("The movie details response should include a title.", !movie.title.isNullOrBlank())
    }

    @Test
    fun movieSearchEndpointReturnsMatchingResults() = runBlocking {
        val service = api()
        val response = request { service.searchMovies(query = "The Matrix") }

        assertFalse("Movie search should return results for a known title.", response.results.isEmpty())
        assertTrue(
            "Search results should include The Matrix.",
            response.results.any { it.title.equals("The Matrix", ignoreCase = true) }
        )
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
