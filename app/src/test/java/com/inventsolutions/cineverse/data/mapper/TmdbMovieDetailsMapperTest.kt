package com.inventsolutions.cineverse.data.mapper

import com.inventsolutions.cineverse.data.remote.dto.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TmdbMovieDetailsMapperTest {
    @Test
    fun mapsDetailsCastTrailersAndRelatedMovies() {
        val details = TmdbMovieDetailsDto(
            id = 12, title = "Example", runtime = 121,
            genres = listOf(TmdbGenreDto(18, "Drama")),
            credits = TmdbCreditsDto(
                cast = listOf(TmdbCastMemberDto(4, "Actor", "Lead", "/actor.jpg", 0)),
                crew = listOf(TmdbCrewMemberDto(5, "Director", "Director", "Directing", null))
            ),
            videos = TmdbVideoListResponseDto(
                listOf(
                    TmdbVideoDto("v1", "youtube-key", "Official Trailer", "YouTube", "Trailer", true),
                    TmdbVideoDto("v2", "clip-key", "Exclusive Clip", "YouTube", "Clip", true),
                    TmdbVideoDto("v3", "teaser-key", "Teaser", "YouTube", "Teaser", true),
                    TmdbVideoDto("v4", "unofficial-key", "Trailer", "YouTube", "Trailer", false),
                    TmdbVideoDto("v5", "vimeo-key", "Official Trailer", "Vimeo", "Trailer", true)
                )
            ),
            similar = TmdbMovieListResponseDto(results = listOf(TmdbMovieDto(id = 13, title = "Similar"))),
            recommendations = TmdbMovieListResponseDto(results = listOf(TmdbMovieDto(id = 14, title = "Recommended")))
        ).toDetailsDomain()
        assertEquals("Example", details.movie.title)
        assertEquals(121, details.runtimeMinutes)
        assertEquals("Actor", details.cast.single().name)
        assertEquals("Director", details.crew.single().name)
        assertEquals(listOf("youtube-key", "unofficial-key"), details.trailers.map { it.key })
        assertTrue(details.trailers.first().official)
        assertEquals("Similar", details.similarMovies.single().title)
        assertEquals("Recommended", details.recommendedMovies.single().title)
    }

    @Test
    fun missingAppendedFieldsProduceSafeEmptyCollections() {
        val details = TmdbMovieDetailsDto(id = 99, title = "Sparse").toDetailsDomain()
        assertEquals("Sparse", details.movie.title)
        assertTrue(details.cast.isEmpty())
        assertTrue(details.crew.isEmpty())
        assertTrue(details.trailers.isEmpty())
        assertTrue(details.similarMovies.isEmpty())
        assertTrue(details.recommendedMovies.isEmpty())
        assertEquals(null, details.runtimeMinutes)
    }
}
