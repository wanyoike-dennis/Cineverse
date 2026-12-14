package com.inventsolutions.cineverse.domain.model

data class MovieDetails(
    val movie: Movie, val originalTitle: String, val tagline: String, val status: String,
    val runtimeMinutes: Int?, val budget: Long, val revenue: Long, val genres: List<MovieGenre>,
    val productionCompanies: List<ProductionCompany>, val productionCountries: List<String>,
    val spokenLanguages: List<String>, val cast: List<MovieCastMember>, val crew: List<MovieCrewMember>,
    val trailers: List<MovieVideo>, val similarMovies: List<Movie>, val recommendedMovies: List<Movie>
)
data class ProductionCompany(val id: Int, val name: String, val logoPath: String?)
data class MovieCastMember(val id: Int, val name: String, val character: String, val profilePath: String?)
data class MovieCrewMember(val id: Int, val name: String, val job: String, val department: String, val profilePath: String?)
data class MovieVideo(val id: String, val key: String, val name: String, val site: String, val type: String, val official: Boolean)
