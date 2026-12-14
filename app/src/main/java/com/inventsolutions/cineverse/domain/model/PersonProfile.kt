package com.inventsolutions.cineverse.domain.model

data class PersonProfile(
    val id: Int,
    val name: String,
    val biography: String,
    val birthday: String?,
    val deathday: String?,
    val placeOfBirth: String?,
    val profilePath: String?,
    val knownForDepartment: String,
    val popularity: Double,
    val actingCredits: List<PersonMovieCredit>,
    val directingCredits: List<PersonMovieCredit>
)

data class PersonMovieCredit(
    val movieId: Int,
    val title: String,
    val character: String?,
    val job: String?,
    val department: String?,
    val creditId: String,
    val releaseDate: String?,
    val posterPath: String?,
    val voteAverage: Double
)
