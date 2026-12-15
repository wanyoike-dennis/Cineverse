package com.inventsolutions.cineverse.core.database

import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.inventsolutions.cineverse.data.local.PersonalDatabase
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LegacyPersonalDataMigrationTest {

    @Test
    fun migrateLegacyDatabase_preservesPersonalMoviesShowsAndEpisodeProgress() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        context.deleteDatabase("cineverse_local.db")
        context.deleteDatabase(TEST_PERSONAL_DATABASE)

        val legacyFile = context.getDatabasePath("cineverse_local.db")
        legacyFile.parentFile?.mkdirs()
        val legacy = SQLiteDatabase.openOrCreateDatabase(legacyFile, null)

        legacy.execSQL(
            """
            CREATE TABLE saved_movies (
                movieId INTEGER NOT NULL PRIMARY KEY, title TEXT NOT NULL, overview TEXT NOT NULL,
                posterPath TEXT, backdropPath TEXT, releaseDate TEXT, voteAverage REAL NOT NULL,
                voteCount INTEGER NOT NULL, genreIds TEXT NOT NULL, originalLanguage TEXT NOT NULL,
                popularity REAL NOT NULL, isAdult INTEGER NOT NULL, isFavorite INTEGER NOT NULL,
                isWatchlisted INTEGER NOT NULL, isWatched INTEGER NOT NULL, personalRating INTEGER,
                savedAt INTEGER NOT NULL, updatedAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        legacy.execSQL(
            """
            INSERT INTO saved_movies VALUES (
                42, 'Saved Movie', 'Keep this movie', NULL, NULL, '2026-01-01',
                8.5, 100, '12,18', 'en', 55.0, 0, 1, 1, 0, 5, 1000, 2000
            )
            """.trimIndent()
        )
        legacy.execSQL(
            """
            CREATE TABLE saved_tv_shows (
                tvShowId INTEGER NOT NULL PRIMARY KEY, name TEXT NOT NULL, overview TEXT NOT NULL,
                posterPath TEXT, backdropPath TEXT, firstAirDate TEXT, voteAverage REAL NOT NULL,
                voteCount INTEGER NOT NULL, genreIds TEXT NOT NULL, originalLanguage TEXT NOT NULL,
                originCountry TEXT NOT NULL, popularity REAL NOT NULL, isFavorite INTEGER NOT NULL,
                isWatchlisted INTEGER NOT NULL, isWatched INTEGER NOT NULL, personalRating INTEGER,
                savedAt INTEGER NOT NULL, updatedAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        legacy.execSQL(
            """
            INSERT INTO saved_tv_shows VALUES (
                77, 'Saved Show', 'Keep this show', NULL, NULL, '2025-01-01',
                9.0, 200, '18,35', 'en', 'US,GB', 80.0, 1, 0, 0, 4, 3000, 4000
            )
            """.trimIndent()
        )
        legacy.execSQL(
            """
            CREATE TABLE watched_tv_episodes (
                tvShowId INTEGER NOT NULL, episodeId INTEGER NOT NULL, seasonNumber INTEGER NOT NULL,
                episodeNumber INTEGER NOT NULL, watchedAt INTEGER NOT NULL,
                PRIMARY KEY(tvShowId, episodeId)
            )
            """.trimIndent()
        )
        legacy.execSQL(
            "INSERT INTO watched_tv_episodes VALUES (77, 7701, 2, 3, 5000)"
        )
        legacy.close()

        val personal = Room.databaseBuilder(
            context,
            PersonalDatabase::class.java,
            TEST_PERSONAL_DATABASE
        ).build()

        try {
            LegacyPersonalDataMigration.migrateIfNeeded(context, personal)
            // A second startup must not duplicate or erase already migrated records.
            LegacyPersonalDataMigration.migrateIfNeeded(context, personal)

            val movie = personal.savedMovieDao().getAllForMigration().single()
            assertEquals(42, movie.movieId)
            assertEquals("Saved Movie", movie.title)
            assertTrue(movie.isFavorite)
            assertTrue(movie.isWatchlisted)
            assertEquals(5, movie.personalRating)
            assertEquals(listOf(12, 18), movie.genreIds)

            val show = personal.savedTvShowDao().getAllForMigration().single()
            assertEquals(77, show.tvShowId)
            assertEquals("Saved Show", show.name)
            assertTrue(show.isFavorite)
            assertEquals(4, show.personalRating)
            assertEquals(listOf("US", "GB"), show.originCountry)

            val episode = personal.watchedTvEpisodeDao().getAllForMigration().single()
            assertEquals(7701, episode.episodeId)
            assertEquals(2, episode.seasonNumber)
            assertEquals(3, episode.episodeNumber)

            assertTrue("Legacy database should be removed after a successful copy",
                !legacyFile.exists())
        } finally {
            personal.close()
            context.deleteDatabase(TEST_PERSONAL_DATABASE)
            context.deleteDatabase("cineverse_local.db")
        }
    }

    private companion object {
        const val TEST_PERSONAL_DATABASE = "cineverse_personal_migration_test.db"
    }
}
