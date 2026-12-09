package com.inventsolutions.cineverse.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * TMDB's shared movie-list response shape.
 * Defaults keep partially populated API responses safe to deserialize.
 */
data class TmdbMovieDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("title") val title: String? = null,
    @SerializedName("original_title") val originalTitle: String? = null,
    @SerializedName("overview") val overview: String? = null,
    @SerializedName("poster_path") val posterPath: String? = null,
    @SerializedName("backdrop_path") val backdropPath: String? = null,
    @SerializedName("release_date") val releaseDate: String? = null,
    @SerializedName("vote_average") val voteAverage: Double = 0.0,
    @SerializedName("vote_count") val voteCount: Int = 0,
    @SerializedName("genre_ids") val genreIds: List<Int> = emptyList(),
    @SerializedName("original_language") val originalLanguage: String? = null,
    @SerializedName("popularity") val popularity: Double = 0.0,
    @SerializedName("adult") val isAdult: Boolean = false
)
