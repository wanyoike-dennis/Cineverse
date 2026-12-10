package com.inventsolutions.cineverse.core.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object DatabaseMigrations {
    /**
     * Adds the independent movie catalogue cache.
     *
     * Personal collection records remain in saved_movies and are not modified.
     */
    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS cached_movies (
                    movieId INTEGER NOT NULL,
                    title TEXT NOT NULL,
                    overview TEXT NOT NULL,
                    posterPath TEXT,
                    backdropPath TEXT,
                    releaseDate TEXT,
                    voteAverage REAL NOT NULL,
                    voteCount INTEGER NOT NULL,
                    genreIds TEXT NOT NULL,
                    originalLanguage TEXT NOT NULL,
                    popularity REAL NOT NULL,
                    isAdult INTEGER NOT NULL,
                    cachedAt INTEGER NOT NULL,
                    PRIMARY KEY(movieId)
                )
                """.trimIndent()
            )
            database.execSQL(
                "CREATE INDEX IF NOT EXISTS index_cached_movies_cachedAt ON cached_movies(cachedAt)"
            )
        }
    }
}
