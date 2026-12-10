package com.inventsolutions.cineverse.data.mapper

import com.inventsolutions.cineverse.data.local.entity.SavedMovieEntity
import com.inventsolutions.cineverse.domain.model.Movie

fun SavedMovieEntity.toDomain(): Movie = Movie(
    id = movieId,
    title = title,
    overview = overview,
    posterPath = posterPath,
    backdropPath = backdropPath,
    releaseDate = releaseDate,
    voteAverage = voteAverage,
    voteCount = voteCount,
    genreIds = genreIds,
    originalLanguage = originalLanguage,
    popularity = popularity,
    isAdult = isAdult
)

fun Movie.toSavedEntity(
    isFavorite: Boolean = false,
    isWatchlisted: Boolean = false,
    isWatched: Boolean = false,
    personalRating: Int? = null,
    savedAt: Long,
    updatedAt: Long
): SavedMovieEntity = SavedMovieEntity(
    movieId = id,
    title = title,
    overview = overview,
    posterPath = posterPath,
    backdropPath = backdropPath,
    releaseDate = releaseDate,
    voteAverage = voteAverage,
    voteCount = voteCount,
    genreIds = genreIds,
    originalLanguage = originalLanguage,
    popularity = popularity,
    isAdult = isAdult,
    isFavorite = isFavorite,
    isWatchlisted = isWatchlisted,
    isWatched = isWatched,
    personalRating = personalRating,
    savedAt = savedAt,
    updatedAt = updatedAt
)
