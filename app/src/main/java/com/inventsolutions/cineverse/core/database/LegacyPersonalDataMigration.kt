package com.inventsolutions.cineverse.core.database

import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import androidx.room.withTransaction
import com.inventsolutions.cineverse.data.local.PersonalDatabase
import com.inventsolutions.cineverse.data.local.entity.SavedMovieEntity
import com.inventsolutions.cineverse.data.local.entity.SavedTvShowEntity
import com.inventsolutions.cineverse.data.local.entity.WatchedTvEpisodeEntity
import kotlinx.coroutines.runBlocking
import java.io.File

/**
 * One-time, idempotent transfer from the former combined v8 Room database.
 *
 * The legacy file is retained until all personal rows have been committed to the
 * new database. Re-running the copy is safe because destination inserts replace
 * rows by their original primary keys.
 */
internal object LegacyPersonalDataMigration {
    private const val LEGACY_DATABASE_NAME = "cineverse_local.db"

    fun migrateIfNeeded(context: Context, personalDatabase: PersonalDatabase) {
        val legacyFile = context.getDatabasePath(LEGACY_DATABASE_NAME)
        if (!legacyFile.exists()) return

        val legacy = SQLiteDatabase.openDatabase(
            legacyFile.absolutePath,
            null,
            SQLiteDatabase.OPEN_READONLY
        )

        try {
            val movies = if (legacy.hasTable("saved_movies")) {
                legacy.readSavedMovies()
            } else {
                emptyList()
            }
            val shows = if (legacy.hasTable("saved_tv_shows")) {
                legacy.readSavedTvShows()
            } else {
                emptyList()
            }
            val episodes = if (legacy.hasTable("watched_tv_episodes")) {
                legacy.readWatchedEpisodes()
            } else {
                emptyList()
            }

            runBlocking {
                personalDatabase.withTransaction {
                    if (movies.isNotEmpty()) {
                        personalDatabase.savedMovieDao().insertAllForMigration(movies)
                    }
                    if (shows.isNotEmpty()) {
                        personalDatabase.savedTvShowDao().insertAllForMigration(shows)
                    }
                    if (episodes.isNotEmpty()) {
                        personalDatabase.watchedTvEpisodeDao().insertAllForMigration(episodes)
                    }
                }
            }
        } finally {
            legacy.close()
        }

        // Only discard the old combined database after the personal-data copy succeeds.
        if (!context.deleteDatabase(LEGACY_DATABASE_NAME)) {
            throw IllegalStateException("Personal data migrated, but the legacy database could not be removed.")
        }
    }

    private fun SQLiteDatabase.hasTable(tableName: String): Boolean =
        rawQuery(
            "SELECT 1 FROM sqlite_master WHERE type = 'table' AND name = ?",
            arrayOf(tableName)
        ).use { it.moveToFirst() }

    private fun SQLiteDatabase.readSavedMovies(): List<SavedMovieEntity> =
        rawQuery("SELECT * FROM saved_movies", null).use { cursor ->
            buildList {
                while (cursor.moveToNext()) {
                    add(
                        SavedMovieEntity(
                            movieId = cursor.int("movieId"),
                            title = cursor.string("title").orEmpty(),
                            overview = cursor.string("overview").orEmpty(),
                            posterPath = cursor.string("posterPath"),
                            backdropPath = cursor.string("backdropPath"),
                            releaseDate = cursor.string("releaseDate"),
                            voteAverage = cursor.double("voteAverage"),
                            voteCount = cursor.int("voteCount"),
                            genreIds = cursor.string("genreIds").toIntList(),
                            originalLanguage = cursor.string("originalLanguage").orEmpty(),
                            popularity = cursor.double("popularity"),
                            isAdult = cursor.int("isAdult") != 0,
                            isFavorite = cursor.int("isFavorite") != 0,
                            isWatchlisted = cursor.int("isWatchlisted") != 0,
                            isWatched = cursor.int("isWatched") != 0,
                            personalRating = cursor.nullableInt("personalRating"),
                            savedAt = cursor.long("savedAt"),
                            updatedAt = cursor.long("updatedAt")
                        )
                    )
                }
            }
        }

    private fun SQLiteDatabase.readSavedTvShows(): List<SavedTvShowEntity> =
        rawQuery("SELECT * FROM saved_tv_shows", null).use { cursor ->
            buildList {
                while (cursor.moveToNext()) {
                    add(
                        SavedTvShowEntity(
                            tvShowId = cursor.int("tvShowId"),
                            name = cursor.string("name").orEmpty(),
                            overview = cursor.string("overview").orEmpty(),
                            posterPath = cursor.string("posterPath"),
                            backdropPath = cursor.string("backdropPath"),
                            firstAirDate = cursor.string("firstAirDate"),
                            voteAverage = cursor.double("voteAverage"),
                            voteCount = cursor.int("voteCount"),
                            genreIds = cursor.string("genreIds").toIntList(),
                            originalLanguage = cursor.string("originalLanguage").orEmpty(),
                            originCountry = cursor.string("originCountry").toStringList(),
                            popularity = cursor.double("popularity"),
                            isFavorite = cursor.int("isFavorite") != 0,
                            isWatchlisted = cursor.int("isWatchlisted") != 0,
                            isWatched = cursor.int("isWatched") != 0,
                            personalRating = cursor.nullableInt("personalRating"),
                            savedAt = cursor.long("savedAt"),
                            updatedAt = cursor.long("updatedAt")
                        )
                    )
                }
            }
        }

    private fun SQLiteDatabase.readWatchedEpisodes(): List<WatchedTvEpisodeEntity> =
        rawQuery("SELECT * FROM watched_tv_episodes", null).use { cursor ->
            buildList {
                while (cursor.moveToNext()) {
                    add(
                        WatchedTvEpisodeEntity(
                            tvShowId = cursor.int("tvShowId"),
                            episodeId = cursor.int("episodeId"),
                            seasonNumber = cursor.int("seasonNumber"),
                            episodeNumber = cursor.int("episodeNumber"),
                            watchedAt = cursor.long("watchedAt")
                        )
                    )
                }
            }
        }

    private fun Cursor.int(column: String): Int = getInt(getColumnIndexOrThrow(column))
    private fun Cursor.long(column: String): Long = getLong(getColumnIndexOrThrow(column))
    private fun Cursor.double(column: String): Double = getDouble(getColumnIndexOrThrow(column))

    private fun Cursor.string(column: String): String? {
        val index = getColumnIndexOrThrow(column)
        return if (isNull(index)) null else getString(index)
    }

    private fun Cursor.nullableInt(column: String): Int? {
        val index = getColumnIndexOrThrow(column)
        return if (isNull(index)) null else getInt(index)
    }

    private fun String?.toIntList(): List<Int> =
        this.orEmpty().split(",").mapNotNull(String::toIntOrNull)

    private fun String?.toStringList(): List<String> =
        this.orEmpty().split(",").filter(String::isNotBlank)
}
