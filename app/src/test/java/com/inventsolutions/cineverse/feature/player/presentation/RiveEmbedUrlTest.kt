package com.inventsolutions.cineverse.feature.player.presentation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class RiveEmbedUrlTest {

    @Test
    fun buildsMovieWatchUrlFromTmdbId() {
        assertEquals(
            "https://rivestream.xyz/watch?type=movie&id=550",
            buildRiveWatchUrl(
                tmdbId = 550,
                mediaType = "movie",
                season = null,
                episode = null
            )
        )
    }

    @Test
    fun buildsEpisodeWatchUrlFromTmdbIdAndEpisodeCoordinates() {
        assertEquals(
            "https://rivestream.xyz/watch?type=tv&id=1399&season=1&episode=2",
            buildRiveWatchUrl(
                tmdbId = 1399,
                mediaType = "tv",
                season = 1,
                episode = 2
            )
        )
    }

    @Test
    fun rejectsInvalidTmdbId() {
        assertThrows(IllegalArgumentException::class.java) {
            buildRiveWatchUrl(0, "movie", null, null)
        }
    }

    @Test
    fun rejectsTvPlaybackWithoutSeasonAndEpisode() {
        assertThrows(IllegalArgumentException::class.java) {
            buildRiveWatchUrl(1399, "tv", null, null)
        }
    }
}
