package com.inventsolutions.cineverse.data.mapper

import com.inventsolutions.cineverse.data.remote.dto.TmdbTvShowDto
import org.junit.Assert.assertEquals
import org.junit.Test

class TmdbTvShowMapperTest {

    @Test
    fun mapsTvShowFieldsIntoDomainModel() {
        val show = TmdbTvShowDto(
            id = 1399,
            name = "Game of Thrones",
            overview = "Nine noble families fight for control.",
            posterPath = "/poster.jpg",
            backdropPath = "/backdrop.jpg",
            firstAirDate = "2011-04-17",
            voteAverage = 8.4,
            voteCount = 22000,
            genreIds = listOf(18, 10765),
            originalLanguage = "en",
            originCountry = listOf("US"),
            popularity = 180.5
        ).toDomain()

        assertEquals(1399, show.id)
        assertEquals("Game of Thrones", show.name)
        assertEquals("Nine noble families fight for control.", show.overview)
        assertEquals("/poster.jpg", show.posterPath)
        assertEquals("/backdrop.jpg", show.backdropPath)
        assertEquals("2011-04-17", show.firstAirDate)
        assertEquals(8.4, show.voteAverage, 0.0)
        assertEquals(22000, show.voteCount)
        assertEquals(listOf(18, 10765), show.genreIds)
        assertEquals("en", show.originalLanguage)
        assertEquals(listOf("US"), show.originCountry)
        assertEquals(180.5, show.popularity, 0.0)
    }

    @Test
    fun fallsBackToOriginalNameAndSafeDefaults() {
        val show = TmdbTvShowDto(
            id = 1,
            originalName = "Original series name"
        ).toDomain()

        assertEquals("Original series name", show.name)
        assertEquals("", show.overview)
        assertEquals(emptyList<Int>(), show.genreIds)
        assertEquals("", show.originalLanguage)
        assertEquals(emptyList<String>(), show.originCountry)
    }
}
