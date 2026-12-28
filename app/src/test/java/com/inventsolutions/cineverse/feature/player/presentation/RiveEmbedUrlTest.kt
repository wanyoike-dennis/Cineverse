package com.inventsolutions.cineverse.feature.player.presentation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class RiveEmbedUrlTest {

    @Test
    fun buildsAggregatorMovieEmbedUrlFromTmdbId() {
        assertEquals(
            "https://watch.rivestream.app/embed/agg?type=movie&id=550",
            buildRiveEmbedUrl(
                tmdbId = 550,
                mediaType = "movie",
                season = null,
                episode = null
            )
        )
    }

    @Test
    fun buildsAggregatorEpisodeEmbedUrlFromTmdbIdAndEpisodeCoordinates() {
        assertEquals(
            "https://watch.rivestream.app/embed/agg?type=tv&id=1399&season=1&episode=2",
            buildRiveEmbedUrl(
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
            buildRiveEmbedUrl(0, "movie", null, null)
        }
    }

    @Test
    fun rejectsTvPlaybackWithoutSeasonAndEpisode() {
        assertThrows(IllegalArgumentException::class.java) {
            buildRiveEmbedUrl(1399, "tv", null, null)
        }
    }
}
