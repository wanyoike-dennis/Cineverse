package com.inventsolutions.cineverse.data.remote.dto

import com.google.gson.annotations.SerializedName

data class TmdbTvEpisodeDetailsDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("name") val name: String? = null,
    @SerializedName("overview") val overview: String? = null,
    @SerializedName("air_date") val airDate: String? = null,
    @SerializedName("episode_number") val episodeNumber: Int = 0,
    @SerializedName("season_number") val seasonNumber: Int = 0,
    @SerializedName("runtime") val runtime: Int? = null,
    @SerializedName("still_path") val stillPath: String? = null,
    @SerializedName("vote_average") val voteAverage: Double = 0.0,
    @SerializedName("vote_count") val voteCount: Int = 0,
    @SerializedName("guest_stars") val guestStars: List<TmdbCastMemberDto> = emptyList(),
    @SerializedName("crew") val crew: List<TmdbCrewMemberDto> = emptyList()
)
