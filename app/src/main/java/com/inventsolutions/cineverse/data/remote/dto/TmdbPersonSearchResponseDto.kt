package com.inventsolutions.cineverse.data.remote.dto

import com.google.gson.annotations.SerializedName

data class TmdbPersonSearchResponseDto(
    @SerializedName("page") val page: Int = 1,
    @SerializedName("results") val results: List<TmdbPersonDto> = emptyList(),
    @SerializedName("total_pages") val totalPages: Int = 0,
    @SerializedName("total_results") val totalResults: Int = 0
)

data class TmdbPersonDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("name") val name: String = "",
    @SerializedName("known_for_department") val knownForDepartment: String = "",
    @SerializedName("profile_path") val profilePath: String? = null,
    @SerializedName("adult") val isAdult: Boolean = false,
    @SerializedName("popularity") val popularity: Double = 0.0,
    @SerializedName("known_for") val knownFor: List<TmdbMovieDto> = emptyList()
)
