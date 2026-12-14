package com.inventsolutions.cineverse.data.mapper

import com.inventsolutions.cineverse.data.remote.dto.TmdbPersonDetailsDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbPersonMovieCreditDto
import com.inventsolutions.cineverse.domain.model.PersonMovieCredit
import com.inventsolutions.cineverse.domain.model.PersonProfile

fun TmdbPersonDetailsDto.toProfileDomain(): PersonProfile {
    val credits = movieCredits
    return PersonProfile(
        id = id,
        name = name,
        biography = biography,
        birthday = birthday,
        deathday = deathday,
        placeOfBirth = placeOfBirth,
        profilePath = profilePath,
        knownForDepartment = knownForDepartment,
        popularity = popularity,
        actingCredits = credits?.cast.orEmpty()
            .distinctBy { it.creditId.ifBlank { "${it.id}:${it.character}" } }
            .sortedByDescending { it.releaseDate.orEmpty() }
            .map { it.toActingDomain() },
        directingCredits = credits?.crew.orEmpty()
            .filter { it.department.equals("Directing", ignoreCase = true) ||
                it.job.equals("Director", ignoreCase = true) }
            .distinctBy { it.creditId.ifBlank { "${it.id}:${it.job}" } }
            .sortedByDescending { it.releaseDate.orEmpty() }
            .map { it.toDirectingDomain() }
    )
}

private fun TmdbPersonMovieCreditDto.toActingDomain() = PersonMovieCredit(
    movieId = id,
    title = title ?: originalTitle.orEmpty(),
    character = character,
    job = null,
    department = "Acting",
    creditId = creditId,
    releaseDate = releaseDate,
    posterPath = posterPath,
    voteAverage = voteAverage
)

private fun TmdbPersonMovieCreditDto.toDirectingDomain() = PersonMovieCredit(
    movieId = id,
    title = title ?: originalTitle.orEmpty(),
    character = null,
    job = job,
    department = department,
    creditId = creditId,
    releaseDate = releaseDate,
    posterPath = posterPath,
    voteAverage = voteAverage
)
