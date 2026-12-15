package com.inventsolutions.cineverse.domain.model

data class TvShowDetails(
    val show: TvShow,
    val originalName: String,
    val tagline: String,
    val status: String,
    val type: String,
    val lastAirDate: String?,
    val episodeRunTimeMinutes: List<Int>,
    val numberOfSeasons: Int,
    val numberOfEpisodes: Int,
    val inProduction: Boolean,
    val genres: List<TvGenre>,
    val seasons: List<TvSeason>,
    val cast: List<TvCastMember>,
    val crew: List<TvCrewMember>,
    val trailers: List<TvVideo>,
    val similarShows: List<TvShow>,
    val recommendedShows: List<TvShow>
)

data class TvSeason(
    val id: Int,
    val name: String,
    val overview: String,
    val airDate: String?,
    val seasonNumber: Int,
    val episodeCount: Int,
    val posterPath: String?
)

data class TvSeasonDetails(
    val id: Int,
    val name: String,
    val overview: String,
    val airDate: String?,
    val seasonNumber: Int,
    val posterPath: String?,
    val episodes: List<TvEpisode>
)

data class TvEpisode(
    val id: Int,
    val name: String,
    val overview: String,
    val airDate: String?,
    val episodeNumber: Int,
    val seasonNumber: Int,
    val runtimeMinutes: Int?,
    val stillPath: String?,
    val voteAverage: Double
)

data class TvCastMember(
    val id: Int,
    val name: String,
    val character: String,
    val profilePath: String?
)

data class TvCrewMember(
    val id: Int,
    val name: String,
    val job: String,
    val department: String,
    val profilePath: String?
)

data class TvVideo(
    val id: String,
    val key: String,
    val name: String,
    val site: String,
    val type: String,
    val official: Boolean
)
