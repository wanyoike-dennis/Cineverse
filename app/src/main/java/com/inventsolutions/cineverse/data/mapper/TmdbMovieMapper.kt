package com.inventsolutions.cineverse.data.mapper

import com.inventsolutions.cineverse.data.remote.dto.*
import com.inventsolutions.cineverse.domain.model.*

fun TmdbMovieDto.toDomain(): Movie = Movie(
    id = id, title = title ?: originalTitle.orEmpty(), overview = overview.orEmpty(),
    posterPath = posterPath, backdropPath = backdropPath, releaseDate = releaseDate,
    voteAverage = voteAverage, voteCount = voteCount, genreIds = genreIds,
    originalLanguage = originalLanguage.orEmpty(), popularity = popularity, isAdult = isAdult
)

fun TmdbMovieDetailsDto.toDomain(): Movie = Movie(
    id = id, title = title ?: originalTitle.orEmpty(), overview = overview.orEmpty(),
    posterPath = posterPath, backdropPath = backdropPath, releaseDate = releaseDate,
    voteAverage = voteAverage, voteCount = voteCount, genreIds = genres.map(TmdbGenreDto::id),
    originalLanguage = originalLanguage.orEmpty(), popularity = popularity, isAdult = isAdult
)

fun TmdbMovieDetailsDto.toDetailsDomain(): MovieDetails = MovieDetails(
    movie = toDomain(), originalTitle = originalTitle.orEmpty(), tagline = tagline.orEmpty(),
    status = status.orEmpty(), runtimeMinutes = runtime?.takeIf { it > 0 }, budget = budget, revenue = revenue,
    genres = genres.map { MovieGenre(it.id, it.name) },
    productionCompanies = productionCompanies.map { ProductionCompany(it.id, it.name, it.logoPath) },
    productionCountries = productionCountries.map { it.name }.filter(String::isNotBlank),
    spokenLanguages = spokenLanguages.map { it.englishName.ifBlank { it.name } }.filter(String::isNotBlank),
    cast = credits?.cast.orEmpty().sortedBy { it.order }.map { MovieCastMember(it.id, it.name, it.character, it.profilePath) },
    crew = credits?.crew.orEmpty().map { MovieCrewMember(it.id, it.name, it.job, it.department, it.profilePath) },
    trailers = videos?.results.orEmpty().filter { it.site.equals("YouTube", true) && it.key.isNotBlank() && it.type.equals("Trailer", true) }
        .sortedByDescending { it.official }.map { MovieVideo(it.id, it.key, it.name, it.site, it.type, it.official) },
    similarMovies = similar?.results.orEmpty().map { it.toDomain() },
    recommendedMovies = recommendations?.results.orEmpty().map { it.toDomain() }
)
