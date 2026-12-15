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

    /**
     * Adds request membership and ordering for offline catalogue responses.
     */
    val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS cached_movie_collections (
                    cacheKey TEXT NOT NULL,
                    movieIds TEXT NOT NULL,
                    page INTEGER NOT NULL,
                    totalPages INTEGER NOT NULL,
                    totalResults INTEGER NOT NULL,
                    cachedAt INTEGER NOT NULL,
                    PRIMARY KEY(cacheKey)
                )
                """.trimIndent()
            )
        }
    }

    /**
     * Adds an independent TV collection table. Movie collection data is untouched.
     */
    val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS saved_tv_shows (
                    tvShowId INTEGER NOT NULL,
                    name TEXT NOT NULL,
                    overview TEXT NOT NULL,
                    posterPath TEXT,
                    backdropPath TEXT,
                    firstAirDate TEXT,
                    voteAverage REAL NOT NULL,
                    voteCount INTEGER NOT NULL,
                    genreIds TEXT NOT NULL,
                    originalLanguage TEXT NOT NULL,
                    originCountry TEXT NOT NULL,
                    popularity REAL NOT NULL,
                    isFavorite INTEGER NOT NULL,
                    isWatchlisted INTEGER NOT NULL,
                    isWatched INTEGER NOT NULL,
                    personalRating INTEGER,
                    savedAt INTEGER NOT NULL,
                    updatedAt INTEGER NOT NULL,
                    PRIMARY KEY(tvShowId)
                )
                """.trimIndent()
            )
        }
    }

    /**
     * Stores watched TV episodes independently from movie and show collection records.
     */
    val MIGRATION_4_5 = object : Migration(4, 5) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS watched_tv_episodes (
                    tvShowId INTEGER NOT NULL,
                    episodeId INTEGER NOT NULL,
                    seasonNumber INTEGER NOT NULL,
                    episodeNumber INTEGER NOT NULL,
                    watchedAt INTEGER NOT NULL,
                    PRIMARY KEY(tvShowId, episodeId)
                )
                """.trimIndent()
            )
            database.execSQL(
                "CREATE INDEX IF NOT EXISTS index_watched_tv_episodes_tvShowId ON watched_tv_episodes(tvShowId)"
            )
        }
    }
    /**
     * Adds a persistent cache for full movie detail responses.
     */
    val MIGRATION_5_6 = object : Migration(5, 6) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS cached_movie_details (
                    movieId INTEGER NOT NULL,
                    detailsJson TEXT NOT NULL,
                    cachedAt INTEGER NOT NULL,
                    PRIMARY KEY(movieId)
                )
                """.trimIndent()
            )
        }
    }
    /**
     * Adds persistent TV show, season and episode detail caching.
     */
    val MIGRATION_6_7 = object : Migration(6, 7) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS cached_tv_details (
                    cacheKey TEXT NOT NULL,
                    detailsJson TEXT NOT NULL,
                    cachedAt INTEGER NOT NULL,
                    PRIMARY KEY(cacheKey)
                )
                """.trimIndent()
            )
        }
    }
}

