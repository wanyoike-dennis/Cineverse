package com.inventsolutions.cineverse.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.inventsolutions.cineverse.data.local.dao.SavedMovieDao
import com.inventsolutions.cineverse.data.local.entity.MovieCollectionConverters
import com.inventsolutions.cineverse.data.local.entity.SavedMovieEntity

@Database(
    entities = [SavedMovieEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(MovieCollectionConverters::class)
abstract class CineverseDatabase : RoomDatabase() {
    abstract fun savedMovieDao(): SavedMovieDao

    companion object {
        const val DATABASE_NAME = "cineverse_local.db"
    }
}
