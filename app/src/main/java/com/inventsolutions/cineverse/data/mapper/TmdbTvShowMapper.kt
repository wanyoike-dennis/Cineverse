package com.inventsolutions.cineverse.data.mapper

import com.inventsolutions.cineverse.data.remote.dto.TmdbTvEpisodeDetailsDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbTvEpisodeDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbTvSeasonDetailsDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbTvSeasonDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbTvShowDetailsDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbTvShowDto
import com.inventsolutions.cineverse.domain.model.TvCastMember
import com.inventsolutions.cineverse.domain.model.TvCrewMember
import com.inventsolutions.cineverse.domain.model.TvEpisode
import com.inventsolutions.cineverse.domain.model.TvEpisodeDetails
import com.inventsolutions.cineverse.domain.model.TvGenre
import com.inventsolutions.cineverse.domain.model.TvSeason
import com.inventsolutions.cineverse.domain.model.TvSeasonDetails
import com.inventsolutions.cineverse.domain.model.TvShow
import com.inventsolutions.cineverse.domain.model.TvShowDetails
import com.inventsolutions.cineverse.domain.model.TvVideo

fun TmdbTvShowDto.toDomain(): TvShow = TvShow(
    id = id,
    name = name ?: originalName.orEmpty(),
    overview = overview.orEmpty(),
    posterPath = posterPath,
    backdropPath = backdropPath,
    firstAirDate = firstAirDate,
    voteAverage = voteAverage,
    voteCount = voteCount,
    genreIds = genreIds,
    originalLanguage = originalLanguage.orEmpty(),
    originCountry = originCountry,
    popularity = popularity
)

fun TmdbTvShowDetailsDto.toDetailsDomain(): TvShowDetails = TvShowDetails(
    show = TvShow(
        id = id,
        name = name ?: originalName.orEmpty(),
        overview = overview.orEmpty(),
        posterPath = posterPath,
        backdropPath = backdropPath,
        firstAirDate = firstAirDate,
        voteAverage = voteAverage,
        voteCount = voteCount,
        genreIds = genres.map { it.id }.ifEmpty { genreIds },
        originalLanguage = originalLanguage.orEmpty(),
        originCountry = originCountry,
        popularity = popularity
    ),
    originalName = originalName.orEmpty(),
    tagline = tagline.orEmpty(),
    status = status.orEmpty(),
    type = type.orEmpty(),
    lastAirDate = lastAirDate,
    episodeRunTimeMinutes = episodeRunTime.filter { it > 0 },
    numberOfSeasons = numberOfSeasons,
    numberOfEpisodes = numberOfEpisodes,
    inProduction = inProduction,
    genres = genres.map { TvGenre(it.id, it.name) },
    seasons = seasons.map { it.toDomain() }.sortedBy { it.seasonNumber },
    cast = credits?.cast.orEmpty().sortedBy { it.order }.map {
        TvCastMember(it.id, it.name, it.character, it.profilePath)
    },
    crew = credits?.crew.orEmpty().map {
        TvCrewMember(it.id, it.name, it.job, it.department, it.profilePath)
    },
    trailers = videos?.results.orEmpty()
        .filter { it.site.equals("YouTube", true) && it.key.isNotBlank() }
        .sortedByDescending { it.official }
        .map { TvVideo(it.id, it.key, it.name, it.site, it.type, it.official) },
    similarShows = similar?.results.orEmpty().map { it.toDomain() },
    recommendedShows = recommendations?.results.orEmpty().map { it.toDomain() }
)

fun TmdbTvSeasonDto.toDomain(): TvSeason = TvSeason(
    id = id,
    name = name.orEmpty(),
    overview = overview.orEmpty(),
    airDate = airDate,
    seasonNumber = seasonNumber,
    episodeCount = episodeCount,
    posterPath = posterPath
)

fun TmdbTvSeasonDetailsDto.toDomain(): TvSeasonDetails = TvSeasonDetails(
    id = id,
    name = name.orEmpty(),
    overview = overview.orEmpty(),
    airDate = airDate,
    seasonNumber = seasonNumber,
    posterPath = posterPath,
    episodes = episodes.map { it.toDomain() }.sortedBy { it.episodeNumber }
)

fun TmdbTvEpisodeDto.toDomain(): TvEpisode = TvEpisode(
    id = id,
    name = name.orEmpty(),
    overview = overview.orEmpty(),
    airDate = airDate,
    episodeNumber = episodeNumber,
    seasonNumber = seasonNumber,
    runtimeMinutes = runtime?.takeIf { it > 0 },
    stillPath = stillPath,
    voteAverage = voteAverage
)

fun TmdbTvEpisodeDetailsDto.toDetailsDomain(): TvEpisodeDetails = TvEpisodeDetails(
    episode = TvEpisode(
        id = id,
        name = name.orEmpty(),
        overview = overview.orEmpty(),
        airDate = airDate,
        episodeNumber = episodeNumber,
        seasonNumber = seasonNumber,
        runtimeMinutes = runtime?.takeIf { it > 0 },
        stillPath = stillPath,
        voteAverage = voteAverage
    ),
    voteCount = voteCount,
    guestStars = guestStars.sortedBy { it.order }.map {
        TvCastMember(it.id, it.name, it.character, it.profilePath)
    },
    crew = crew.map { TvCrewMember(it.id, it.name, it.job, it.department, it.profilePath) }
)
