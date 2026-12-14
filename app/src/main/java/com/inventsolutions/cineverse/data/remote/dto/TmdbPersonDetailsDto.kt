package com.inventsolutions.cineverse.data.remote.dto

import com.google.gson.annotations.SerializedName

data class TmdbPersonDetailsDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("name") val name: String = "",
    @SerializedName("biography") val biography: String = "",
    @SerializedName("birthday") val birthday: String? = null,
    @SerializedName("deathday") val deathday: String? = null,
    @SerializedName("place_of_birth") val placeOfBirth: String? = null,
    @SerializedName("profile_path") val profilePath: String? = null,
    @SerializedName("known_for_department") val knownForDepartment: String = "",
    @SerializedName("popularity") val popularity: Double = 0.0,
    @SerializedName("movie_credits") val movieCredits: TmdbPersonMovieCreditsDto? = null
)

data class TmdbPersonMovieCreditsDto(
    @SerializedName("cast") val cast: List<TmdbPersonMovieCreditDto> = emptyList(),
    @SerializedName("crew") val crew: List<TmdbPersonMovieCreditDto> = emptyList()
)

data class TmdbPersonMovieCreditDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("title") val title: String? = null,
    @SerializedName("original_title") val originalTitle: String? = null,
    @SerializedName("character") val character: String? = null,
    @SerializedName("job") val job: String? = null,
    @SerializedName("department") val department: String? = null,
    @SerializedName("credit_id") val creditId: String = "",
    @SerializedName("release_date") val releaseDate: String? = null,
    @SerializedName("poster_path") val posterPath: String? = null,
    @SerializedName("vote_average") val voteAverage: Double = 0.0
)
