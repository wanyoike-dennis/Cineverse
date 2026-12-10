package com.inventsolutions.cineverse.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.inventsolutions.cineverse.domain.model.Movie

@Entity(
    tableName = "cached_movies",
    indices = [Index(value = ["cachedAt"])]
)
data class CachedMovieEntity(
    @PrimaryKey val movieId: Int,
    val title: String,
    val overview: String,
    val posterPath: String?,
    val backdropPath: String?,
    val releaseDate: String?,
    val voteAverage: Double,
    val voteCount: Int,
    val genreIds: List<Int>,
    val originalLanguage: String,
    val popularity: Double,
    val isAdult: Boolean,
    val cachedAt: Long
)

fun Movie.toCachedEntity(cachedAt: Long): CachedMovieEntity = CachedMovieEntity(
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
    cachedAt = cachedAt
)

fun CachedMovieEntity.toDomain(): Movie = Movie(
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
