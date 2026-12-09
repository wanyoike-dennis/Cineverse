package com.inventsolutions.cineverse.data.mapper

import com.inventsolutions.cineverse.data.remote.dto.TmdbMovieDetailsDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbMovieDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbGenreDto
import com.inventsolutions.cineverse.domain.model.Movie

fun TmdbMovieDto.toDomain(): Movie = Movie(
    id = id,
    title = title ?: originalTitle.orEmpty(),
    overview = overview.orEmpty(),
    posterPath = posterPath,
    backdropPath = backdropPath,
    releaseDate = releaseDate,
    voteAverage = voteAverage,
    voteCount = voteCount,
    genreIds = genreIds,
    originalLanguage = originalLanguage.orEmpty(),
    popularity = popularity,
    isAdult = isAdult
)

fun TmdbMovieDetailsDto.toDomain(): Movie = Movie(
    id = id,
    title = title ?: originalTitle.orEmpty(),
    overview = overview.orEmpty(),
    posterPath = posterPath,
    backdropPath = backdropPath,
    releaseDate = releaseDate,
    voteAverage = voteAverage,
    voteCount = voteCount,
    genreIds = genres.map(TmdbGenreDto::id),
    originalLanguage = originalLanguage.orEmpty(),
    popularity = popularity,
    isAdult = isAdult
)
