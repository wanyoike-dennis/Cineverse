package com.inventsolutions.cineverse

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.inventsolutions.cineverse.core.network.NetworkModule
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented checks that exercise the configured app networking stack on a real
 * Android runtime. The live TMDB check is skipped when no local API key is configured.
 */
@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {

    @Test
    fun useAppContext() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.inventsolutions.cineverse", appContext.packageName)
    }

    @Test
    fun trendingEndpointReturnsMoviesThroughConfiguredNetworkModule() = runBlocking {
        assumeTrue(
            "Configure TMDB_API_KEY in local.properties to run the live API smoke test.",
            BuildConfig.TMDB_API_KEY.isNotBlank()
        )

        val api = NetworkModule.provideTmdbApiService(
            NetworkModule.provideRetrofit(NetworkModule.provideOkHttpClient())
        )

        val response = try {
            withTimeout(30_000L) {
                api.getTrendingMovies()
            }
        } catch (_: Exception) {
            throw AssertionError(
                "TMDB live request failed. Check device internet access and local API configuration."
            )
        }

        assertTrue("TMDB should return at least one result.", response.totalResults > 0)
        assertFalse("Trending results should not be empty.", response.results.isEmpty())
        assertTrue("The first movie should have a valid TMDB ID.", response.results.first().id > 0)
        assertTrue(
            "The first movie should have a title.",
            !response.results.first().title.isNullOrBlank()
        )
    }
}
