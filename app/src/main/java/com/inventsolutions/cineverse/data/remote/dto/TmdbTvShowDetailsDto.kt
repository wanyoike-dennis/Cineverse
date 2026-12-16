package com.inventsolutions.cineverse.data.remote.dto

import com.google.gson.annotations.SerializedName

data class TmdbTvShowDetailsDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("name") val name: String? = null,
    @SerializedName("original_name") val originalName: String? = null,
    @SerializedName("overview") val overview: String? = null,
    @SerializedName("poster_path") val posterPath: String? = null,
    @SerializedName("backdrop_path") val backdropPath: String? = null,
    @SerializedName("first_air_date") val firstAirDate: String? = null,
    @SerializedName("last_air_date") val lastAirDate: String? = null,
    @SerializedName("vote_average") val voteAverage: Double = 0.0,
    @SerializedName("vote_count") val voteCount: Int = 0,
    @SerializedName("genres") val genres: List<TmdbGenreDto> = emptyList(),
    @SerializedName("genre_ids") val genreIds: List<Int> = emptyList(),
    @SerializedName("original_language") val originalLanguage: String? = null,
    @SerializedName("origin_country") val originCountry: List<String> = emptyList(),
    @SerializedName("popularity") val popularity: Double = 0.0,
    @SerializedName("tagline") val tagline: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("type") val type: String? = null,
    @SerializedName("episode_run_time") val episodeRunTime: List<Int> = emptyList(),
    @SerializedName("number_of_seasons") val numberOfSeasons: Int = 0,
    @SerializedName("number_of_episodes") val numberOfEpisodes: Int = 0,
    @SerializedName("in_production") val inProduction: Boolean = false,
    @SerializedName("seasons") val seasons: List<TmdbTvSeasonDto> = emptyList(),
    @SerializedName("credits") val credits: TmdbCreditsDto? = null,
    @SerializedName("videos") val videos: TmdbVideoListResponseDto? = null,
    @SerializedName("similar") val similar: TmdbTvShowListResponseDto? = null,
    @SerializedName("recommendations") val recommendations: TmdbTvShowListResponseDto? = null
)

data class TmdbTvSeasonDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("name") val name: String? = null,
    @SerializedName("overview") val overview: String? = null,
    @SerializedName("air_date") val airDate: String? = null,
    @SerializedName("season_number") val seasonNumber: Int = 0,
    @SerializedName("episode_count") val episodeCount: Int = 0,
    @SerializedName("poster_path") val posterPath: String? = null
)

data class TmdbTvSeasonDetailsDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("name") val name: String? = null,
    @SerializedName("overview") val overview: String? = null,
    @SerializedName("air_date") val airDate: String? = null,
    @SerializedName("season_number") val seasonNumber: Int = 0,
    @SerializedName("poster_path") val posterPath: String? = null,
    @SerializedName("episodes") val episodes: List<TmdbTvEpisodeDto> = emptyList()
)

data class TmdbTvEpisodeDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("name") val name: String? = null,
    @SerializedName("overview") val overview: String? = null,
    @SerializedName("air_date") val airDate: String? = null,
    @SerializedName("episode_number") val episodeNumber: Int = 0,
    @SerializedName("season_number") val seasonNumber: Int = 0,
    @SerializedName("runtime") val runtime: Int? = null,
    @SerializedName("still_path") val stillPath: String? = null,
    @SerializedName("vote_average") val voteAverage: Double = 0.0
)
