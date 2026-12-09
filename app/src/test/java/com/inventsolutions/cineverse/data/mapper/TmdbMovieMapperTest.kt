package com.inventsolutions.cineverse.data.mapper

import com.inventsolutions.cineverse.data.remote.dto.TmdbMovieDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class TmdbMovieMapperTest {

    @Test
    fun mapsMovieFieldsIntoDomainModel() {
        val movie = TmdbMovieDto(
            id = 550,
            title = "Fight Club",
            overview = "An insomniac office worker.",
            posterPath = "/poster.jpg",
            backdropPath = "/backdrop.jpg",
            releaseDate = "1999-10-15",
            voteAverage = 8.4,
            voteCount = 25000,
            genreIds = listOf(18, 53),
            originalLanguage = "en",
            popularity = 70.5,
            isAdult = false
        ).toDomain()

        assertEquals(550, movie.id)
        assertEquals("Fight Club", movie.title)
        assertEquals("An insomniac office worker.", movie.overview)
        assertEquals("/poster.jpg", movie.posterPath)
        assertEquals("/backdrop.jpg", movie.backdropPath)
        assertEquals("1999-10-15", movie.releaseDate)
        assertEquals(8.4, movie.voteAverage, 0.0)
        assertEquals(25000, movie.voteCount)
        assertEquals(listOf(18, 53), movie.genreIds)
        assertEquals("en", movie.originalLanguage)
        assertEquals(70.5, movie.popularity, 0.0)
        assertFalse(movie.isAdult)
    }

    @Test
    fun usesOriginalTitleAndSafeDefaultsWhenOptionalFieldsAreMissing() {
        val movie = TmdbMovieDto(
            id = 42,
            originalTitle = "Original title"
        ).toDomain()

        assertEquals("Original title", movie.title)
        assertEquals("", movie.overview)
        assertEquals(emptyList<Int>(), movie.genreIds)
        assertEquals("", movie.originalLanguage)
    }
}
