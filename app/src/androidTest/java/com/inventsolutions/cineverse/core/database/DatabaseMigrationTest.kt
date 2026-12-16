package com.inventsolutions.cineverse.core.database

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.inventsolutions.cineverse.data.local.CineverseDatabase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabaseMigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        CineverseDatabase::class.java,
        emptyList(),
        FrameworkSQLiteOpenHelperFactory()
    )

    @Test
    fun migrate1To2_preservesSavedMoviesAndCreatesCachedMovies() {
        helper.createDatabase(TEST_DATABASE, 1).apply {
            execSQL(
                """
                INSERT INTO saved_movies (
                    movieId, title, overview, posterPath, backdropPath, releaseDate,
                    voteAverage, voteCount, genreIds, originalLanguage, popularity,
                    isAdult, isFavorite, isWatchlisted, isWatched, personalRating,
                    savedAt, updatedAt
                ) VALUES (
                    42, 'Offline Test Movie', 'Saved before upgrade', NULL, NULL, '2026-01-01',
                    8.5, 120, '[]', 'en', 75.0,
                    0, 1, 1, 0, 5,
                    1767225600000, 1767225600000
                )
                """.trimIndent()
            )
            close()
        }

        val migratedDb = helper.runMigrationsAndValidate(
            TEST_DATABASE,
            2,
            true,
            DatabaseMigrations.MIGRATION_1_2
        )

        migratedDb.query(
            "SELECT title, isFavorite, isWatchlisted, personalRating FROM saved_movies WHERE movieId = 42"
        ).use { cursor ->
            assertTrue("Saved movie should survive migration", cursor.moveToFirst())
            assertEquals("Offline Test Movie", cursor.getString(0))
            assertEquals(1, cursor.getInt(1))
            assertEquals(1, cursor.getInt(2))
            assertEquals(5, cursor.getInt(3))
        }

        migratedDb.query(
            "SELECT name FROM sqlite_master WHERE type = 'table' AND name = 'cached_movies'"
        ).use { cursor ->
            assertTrue("cached_movies table should be created", cursor.moveToFirst())
        }

        migratedDb.close()
    }


    @Test
    fun migrate2To3_createsCachedMovieCollections() {
        helper.createDatabase(TEST_DATABASE_V2, 2).close()

        val migratedDb = helper.runMigrationsAndValidate(
            TEST_DATABASE_V2,
            3,
            true,
            DatabaseMigrations.MIGRATION_2_3
        )

        migratedDb.query(
            "SELECT name FROM sqlite_master WHERE type = 'table' AND name = 'cached_movie_collections'"
        ).use { cursor ->
            assertTrue("cached_movie_collections table should be created", cursor.moveToFirst())
        }
        migratedDb.close()
    }

    @Test
    fun migrate5To6CreatesMovieDetailsCacheTable() {
        helper.createDatabase("cineverse-v5-v6", 5).close()
        val db = helper.runMigrationsAndValidate(
            "cineverse-v5-v6", 6, true, DatabaseMigrations.MIGRATION_5_6
        )
        db.query("SELECT name FROM sqlite_master WHERE type='table' AND name='cached_movie_details'").use {
            assertTrue(it.moveToFirst())
        }
        db.close()
    }


    @Test
    fun migrate6To7CreatesTvDetailsCacheTable() {
        helper.createDatabase("cineverse-v6-v7", 6).close()
        val db = helper.runMigrationsAndValidate(
            "cineverse-v6-v7", 7, true, DatabaseMigrations.MIGRATION_6_7
        )
        db.query("SELECT name FROM sqlite_master WHERE type='table' AND name='cached_tv_details'").use {
            assertTrue(it.moveToFirst())
        }
        db.close()
    }

    @Test
    fun migrate7To8CreatesTvCatalogueCacheTable() {
        helper.createDatabase("cineverse-v7-v8", 7).close()
        val db = helper.runMigrationsAndValidate(
            "cineverse-v7-v8", 8, true, DatabaseMigrations.MIGRATION_7_8
        )
        db.query("SELECT name FROM sqlite_master WHERE type='table' AND name='cached_tv_collections'").use {
            assertTrue(it.moveToFirst())
        }
        db.close()
    }

    private companion object {
        const val TEST_DATABASE = "cineverse-migration-test-v1-v2"
        const val TEST_DATABASE_V2 = "cineverse-migration-test-v2-v3"
    }
}
