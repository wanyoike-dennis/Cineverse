package com.inventsolutions.cineverse.data.mapper

import com.inventsolutions.cineverse.data.local.entity.SavedTvShowEntity
import com.inventsolutions.cineverse.domain.model.TvShow

fun SavedTvShowEntity.toDomain(): TvShow = TvShow(
    id = tvShowId,
    name = name,
    overview = overview,
    posterPath = posterPath,
    backdropPath = backdropPath,
    firstAirDate = firstAirDate,
    voteAverage = voteAverage,
    voteCount = voteCount,
    genreIds = genreIds,
    originalLanguage = originalLanguage,
    originCountry = originCountry,
    popularity = popularity
)

fun TvShow.toSavedEntity(savedAt: Long, updatedAt: Long): SavedTvShowEntity =
    SavedTvShowEntity(
        tvShowId = id,
        name = name,
        overview = overview,
        posterPath = posterPath,
        backdropPath = backdropPath,
        firstAirDate = firstAirDate,
        voteAverage = voteAverage,
        voteCount = voteCount,
        genreIds = genreIds,
        originalLanguage = originalLanguage,
        originCountry = originCountry,
        popularity = popularity,
        savedAt = savedAt,
        updatedAt = updatedAt
    )
