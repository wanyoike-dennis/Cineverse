package com.inventsolutions.cineverse.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.inventsolutions.cineverse.data.local.dao.CachedMovieDao
import com.inventsolutions.cineverse.data.local.dao.SavedMovieDao
import com.inventsolutions.cineverse.data.local.entity.CachedMovieEntity
import com.inventsolutions.cineverse.data.local.entity.MovieCollectionConverters
import com.inventsolutions.cineverse.data.local.entity.SavedMovieEntity

@Database(
    entities = [
        SavedMovieEntity::class,
        CachedMovieEntity::class
    ],
    version = 2,
    exportSchema = true
)
@TypeConverters(MovieCollectionConverters::class)
abstract class CineverseDatabase : RoomDatabase() {
    abstract fun savedMovieDao(): SavedMovieDao
    abstract fun cachedMovieDao(): CachedMovieDao

    companion object {
        const val DATABASE_NAME = "cineverse_local.db"
    }
}
