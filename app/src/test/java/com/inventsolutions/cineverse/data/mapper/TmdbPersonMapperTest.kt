package com.inventsolutions.cineverse.data.mapper

import com.inventsolutions.cineverse.data.remote.dto.TmdbMovieDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbPersonDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TmdbPersonMapperTest {

    @Test
    fun mapsPersonAndKnownForMovies() {
        val person = TmdbPersonDto(
            id = 42,
            name = "Example Actor",
            knownForDepartment = "Acting",
            profilePath = "/profile.jpg",
            popularity = 12.5,
            knownFor = listOf(TmdbMovieDto(id = 7, title = "Known Movie"))
        ).toDomain()

        assertEquals(42, person.id)
        assertEquals("Example Actor", person.name)
        assertEquals("Acting", person.knownForDepartment)
        assertEquals("/profile.jpg", person.profilePath)
        assertEquals("Known Movie", person.knownFor.single().title)
    }

    @Test
    fun missingProfileAndKnownForDataMapsSafely() {
        val person = TmdbPersonDto(id = 1, name = "Unknown").toDomain()

        assertEquals(null, person.profilePath)
        assertTrue(person.knownFor.isEmpty())
    }
}
