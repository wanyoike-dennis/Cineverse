package com.inventsolutions.cineverse.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter

@Entity(tableName = "saved_movies")
data class SavedMovieEntity(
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
    val isFavorite: Boolean = false,
    val isWatchlisted: Boolean = false,
    val isWatched: Boolean = false,
    val personalRating: Int? = null,
    val savedAt: Long,
    val updatedAt: Long
)

class MovieCollectionConverters {
    @TypeConverter
    fun fromGenreIds(value: List<Int>): String = value.joinToString(",")

    @TypeConverter
    fun toGenreIds(value: String): List<Int> =
        value.split(",").mapNotNull { it.toIntOrNull() }

    @TypeConverter
    fun fromStringList(value: List<String>): String = value.joinToString(",")

    @TypeConverter
    fun toStringList(value: String): List<String> =
        value.split(",").filter { it.isNotBlank() }
}
