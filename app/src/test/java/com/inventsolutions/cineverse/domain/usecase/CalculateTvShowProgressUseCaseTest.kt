package com.inventsolutions.cineverse.domain.usecase

import com.inventsolutions.cineverse.domain.model.TvEpisode
import com.inventsolutions.cineverse.domain.model.TvSeasonDetails
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CalculateTvShowProgressUseCaseTest {
    private val calculateProgress = CalculateTvShowProgressUseCase()

    @Test
    fun calculatesSeasonAndOverallProgressAndFindsNextEpisodeInViewingOrder() {
        val seasonOne = season(
            1,
            episode(101, 1, 1),
            episode(102, 1, 2),
            episode(103, 1, 3)
        )
        val seasonTwo = season(
            2,
            episode(201, 2, 1),
            episode(202, 2, 2)
        )

        val progress = calculateProgress(
            seasons = listOf(seasonTwo, seasonOne),
            watchedEpisodeIds = setOf(101, 102, 201)
        )

        assertEquals(3, progress.watchedEpisodes)
        assertEquals(5, progress.totalEpisodes)
        assertEquals(2, progress.seasonProgress.getValue(1).watchedEpisodes)
        assertEquals(3, progress.seasonProgress.getValue(1).totalEpisodes)
        assertEquals(1, progress.seasonProgress.getValue(2).watchedEpisodes)
        assertEquals(103, progress.nextEpisode?.id)
    }

    @Test
    fun returnsNoNextEpisodeWhenEveryAvailableEpisodeIsWatched() {
        val episodes = listOf(episode(1, 1, 1), episode(2, 1, 2))
        val progress = calculateProgress(listOf(season(1, *episodes.toTypedArray())), setOf(1, 2))

        assertEquals(2, progress.watchedEpisodes)
        assertEquals(2, progress.totalEpisodes)
        assertNull(progress.nextEpisode)
    }

    @Test
    fun ignoresSpecialsAndDuplicateEpisodeIds() {
        val regularSeason = season(1, episode(10, 1, 1), episode(10, 1, 1))
        val specialSeason = season(0, episode(20, 0, 1))

        val progress = calculateProgress(listOf(specialSeason, regularSeason), emptySet())

        assertEquals(1, progress.totalEpisodes)
        assertEquals(setOf(1), progress.seasonProgress.keys)
    }

    private fun season(number: Int, vararg episodes: TvEpisode) = TvSeasonDetails(
        id = number,
        name = "Season $number",
        overview = "",
        airDate = null,
        seasonNumber = number,
        posterPath = null,
        episodes = episodes.toList()
    )

    private fun episode(id: Int, season: Int, number: Int) = TvEpisode(
        id = id,
        name = "Episode $number",
        overview = "",
        airDate = null,
        episodeNumber = number,
        seasonNumber = season,
        runtimeMinutes = null,
        stillPath = null,
        voteAverage = 0.0
    )
}
