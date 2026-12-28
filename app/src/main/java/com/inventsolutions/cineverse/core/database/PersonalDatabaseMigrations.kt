package com.inventsolutions.cineverse.core.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object PersonalDatabaseMigrations {
    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS playback_progress (
                    progressKey TEXT NOT NULL,
                    tmdbId INTEGER NOT NULL,
                    mediaType TEXT NOT NULL,
                    seasonNumber INTEGER,
                    episodeNumber INTEGER,
                    watchedSeconds INTEGER NOT NULL,
                    durationSeconds INTEGER NOT NULL,
                    updatedAt INTEGER NOT NULL,
                    isCompleted INTEGER NOT NULL,
                    PRIMARY KEY(progressKey)
                )
                """.trimIndent()
            )
            database.execSQL(
                """
                CREATE UNIQUE INDEX IF NOT EXISTS index_playback_progress_tmdbId_mediaType_seasonNumber_episodeNumber
                ON playback_progress (tmdbId, mediaType, seasonNumber, episodeNumber)
                """.trimIndent()
            )
        }
    }
}
