package com.inventsolutions.cineverse.domain.model

data class Person(
    val id: Int,
    val name: String,
    val knownForDepartment: String,
    val profilePath: String?,
    val popularity: Double,
    val knownFor: List<Movie>
)
