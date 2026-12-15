package com.inventsolutions.cineverse.data.mapper

import com.inventsolutions.cineverse.data.remote.dto.TmdbCastMemberDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbCreditsDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbGenreDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbTvEpisodeDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbTvSeasonDetailsDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbTvSeasonDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbTvShowDetailsDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbVideoDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbVideoListResponseDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TmdbTvShowDetailsMapperTest {

    @Test
    fun mapsTvDetailsIncludingSeasonsCreditsAndTrailers() {
        val details = TmdbTvShowDetailsDto(
            id = 1399,
            name = "Game of Thrones",
            originalName = "Game of Thrones",
            overview = "Nine noble families fight for control.",
            firstAirDate = "2011-04-17",
            lastAirDate = "2019-05-19",
            voteAverage = 8.4,
            voteCount = 22000,
            genres = listOf(TmdbGenreDto(18, "Drama"), TmdbGenreDto(10765, "Sci-Fi & Fantasy")),
            numberOfSeasons = 8,
            numberOfEpisodes = 73,
            inProduction = false,
            seasons = listOf(
                TmdbTvSeasonDto(
                    id = 1,
                    name = "Season 1",
                    seasonNumber = 1,
                    episodeCount = 10,
                    airDate = "2011-04-17"
                )
            ),
            credits = TmdbCreditsDto(
                cast = listOf(TmdbCastMemberDto(id = 10, name = "Actor", character = "Jon Snow", order = 0))
            ),
            videos = TmdbVideoListResponseDto(
                results = listOf(
                    TmdbVideoDto(id = "trailer", key = "abc123", name = "Official Trailer", site = "YouTube", type = "Trailer", official = true)
                )
            )
        ).toDetailsDomain()

        assertEquals(1399, details.show.id)
        assertEquals("Game of Thrones", details.show.name)
        assertEquals(8, details.numberOfSeasons)
        assertEquals(73, details.numberOfEpisodes)
        assertEquals("Drama", details.genres.first().name)
        assertEquals(1, details.seasons.single().seasonNumber)
        assertEquals("Jon Snow", details.cast.single().character)
        assertEquals("abc123", details.trailers.single().key)
    }

    @Test
    fun mapsSeasonEpisodesInEpisodeOrderAndHandlesMissingOptionalValues() {
        val season = TmdbTvSeasonDetailsDto(
            id = 100,
            name = "Season 1",
            seasonNumber = 1,
            episodes = listOf(
                TmdbTvEpisodeDto(id = 2, name = "Second", episodeNumber = 2, seasonNumber = 1, runtime = 54),
                TmdbTvEpisodeDto(id = 1, name = "First", episodeNumber = 1, seasonNumber = 1)
            )
        ).toDomain()

        assertEquals(1, season.episodes.first().episodeNumber)
        assertEquals("First", season.episodes.first().name)
        assertEquals(54, season.episodes.last().runtimeMinutes)
        assertTrue(season.overview.isEmpty())
    }
}
