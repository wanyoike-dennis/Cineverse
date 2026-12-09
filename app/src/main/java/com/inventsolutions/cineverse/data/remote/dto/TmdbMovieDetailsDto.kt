package com.inventsolutions.cineverse.data.remote.dto

import com.google.gson.annotations.SerializedName

data class TmdbMovieDetailsDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("title") val title: String? = null,
    @SerializedName("original_title") val originalTitle: String? = null,
    @SerializedName("overview") val overview: String? = null,
    @SerializedName("poster_path") val posterPath: String? = null,
    @SerializedName("backdrop_path") val backdropPath: String? = null,
    @SerializedName("release_date") val releaseDate: String? = null,
    @SerializedName("vote_average") val voteAverage: Double = 0.0,
    @SerializedName("vote_count") val voteCount: Int = 0,
    @SerializedName("genres") val genres: List<TmdbGenreDto> = emptyList(),
    @SerializedName("original_language") val originalLanguage: String? = null,
    @SerializedName("popularity") val popularity: Double = 0.0,
    @SerializedName("adult") val isAdult: Boolean = false,
    @SerializedName("runtime") val runtime: Int? = null,
    @SerializedName("tagline") val tagline: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("budget") val budget: Long = 0,
    @SerializedName("revenue") val revenue: Long = 0,
    @SerializedName("production_companies") val productionCompanies: List<TmdbProductionCompanyDto> = emptyList(),
    @SerializedName("production_countries") val productionCountries: List<TmdbProductionCountryDto> = emptyList(),
    @SerializedName("spoken_languages") val spokenLanguages: List<TmdbSpokenLanguageDto> = emptyList(),
    @SerializedName("credits") val credits: TmdbCreditsDto? = null,
    @SerializedName("videos") val videos: TmdbVideoListResponseDto? = null,
    @SerializedName("similar") val similar: TmdbMovieListResponseDto? = null,
    @SerializedName("recommendations") val recommendations: TmdbMovieListResponseDto? = null
)

data class TmdbGenreDto(@SerializedName("id") val id: Int = 0, @SerializedName("name") val name: String = "")
data class TmdbProductionCompanyDto(@SerializedName("id") val id: Int = 0, @SerializedName("name") val name: String = "", @SerializedName("logo_path") val logoPath: String? = null)
data class TmdbProductionCountryDto(@SerializedName("iso_3166_1") val code: String = "", @SerializedName("name") val name: String = "")
data class TmdbSpokenLanguageDto(@SerializedName("english_name") val englishName: String = "", @SerializedName("name") val name: String = "")
data class TmdbCreditsDto(@SerializedName("cast") val cast: List<TmdbCastMemberDto> = emptyList(), @SerializedName("crew") val crew: List<TmdbCrewMemberDto> = emptyList())
data class TmdbCastMemberDto(@SerializedName("id") val id: Int = 0, @SerializedName("name") val name: String = "", @SerializedName("character") val character: String = "", @SerializedName("profile_path") val profilePath: String? = null, @SerializedName("order") val order: Int = 0)
data class TmdbCrewMemberDto(@SerializedName("id") val id: Int = 0, @SerializedName("name") val name: String = "", @SerializedName("job") val job: String = "", @SerializedName("department") val department: String = "", @SerializedName("profile_path") val profilePath: String? = null)
data class TmdbVideoListResponseDto(@SerializedName("results") val results: List<TmdbVideoDto> = emptyList())
data class TmdbVideoDto(@SerializedName("id") val id: String = "", @SerializedName("key") val key: String = "", @SerializedName("name") val name: String = "", @SerializedName("site") val site: String = "", @SerializedName("type") val type: String = "", @SerializedName("official") val official: Boolean = false)
