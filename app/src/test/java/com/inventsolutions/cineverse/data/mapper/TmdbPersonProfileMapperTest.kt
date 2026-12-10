package com.inventsolutions.cineverse.data.mapper

import com.inventsolutions.cineverse.data.remote.dto.TmdbPersonDetailsDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbPersonMovieCreditDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbPersonMovieCreditsDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TmdbPersonProfileMapperTest {

    @Test
    fun mapsProfileAndSeparatesActingFromDirectingCredits() {
        val profile = TmdbPersonDetailsDto(
            id = 42,
            name = "Example Filmmaker",
            biography = "A short biography.",
            birthday = "1970-01-01",
            placeOfBirth = "Nairobi, Kenya",
            movieCredits = TmdbPersonMovieCreditsDto(
                cast = listOf(
                    TmdbPersonMovieCreditDto(
                        id = 10,
                        title = "Acting Title",
                        character = "Lead",
                        creditId = "cast-10"
                    )
                ),
                crew = listOf(
                    TmdbPersonMovieCreditDto(
                        id = 20,
                        title = "Directed Title",
                        job = "Director",
                        department = "Directing",
                        creditId = "crew-20"
                    ),
                    TmdbPersonMovieCreditDto(
                        id = 30,
                        title = "Written Title",
                        job = "Writer",
                        department = "Writing",
                        creditId = "crew-30"
                    )
                )
            )
        ).toProfileDomain()

        assertEquals(42, profile.id)
        assertEquals("A short biography.", profile.biography)
        assertEquals("Nairobi, Kenya", profile.placeOfBirth)
        assertEquals("Acting Title", profile.actingCredits.single().title)
        assertEquals("Lead", profile.actingCredits.single().character)
        assertEquals("Directed Title", profile.directingCredits.single().title)
        assertEquals("Director", profile.directingCredits.single().job)
        assertTrue(profile.directingCredits.none { it.title == "Written Title" })
    }

    @Test
    fun missingCreditsMapToEmptyFilmographies() {
        val profile = TmdbPersonDetailsDto(id = 1, name = "Unknown").toProfileDomain()

        assertTrue(profile.actingCredits.isEmpty())
        assertTrue(profile.directingCredits.isEmpty())
        assertTrue(profile.biography.isEmpty())
    }
}
