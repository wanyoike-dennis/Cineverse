package com.inventsolutions.cineverse.data.mapper

import com.inventsolutions.cineverse.data.remote.dto.TmdbTvShowDto
import com.inventsolutions.cineverse.domain.model.TvShow

fun TmdbTvShowDto.toDomain(): TvShow = TvShow(
    id = id,
    name = name ?: originalName.orEmpty(),
    overview = overview.orEmpty(),
    posterPath = posterPath,
    backdropPath = backdropPath,
    firstAirDate = firstAirDate,
    voteAverage = voteAverage,
    voteCount = voteCount,
    genreIds = genreIds,
    originalLanguage = originalLanguage.orEmpty(),
    originCountry = originCountry,
    popularity = popularity
)
