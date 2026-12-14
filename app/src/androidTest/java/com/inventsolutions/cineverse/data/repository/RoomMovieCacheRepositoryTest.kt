package com.inventsolutions.cineverse.data.repository

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import android.content.Context
import com.inventsolutions.cineverse.data.local.CineverseDatabase
import com.inventsolutions.cineverse.data.local.entity.CachedMovieCollectionEntity
import com.inventsolutions.cineverse.data.local.entity.CachedMovieEntity
import com.inventsolutions.cineverse.data.local.entity.SavedMovieEntity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomMovieCacheRepositoryTest {

    private lateinit var database: CineverseDatabase

    @Before
    fun createDatabase() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext<Context>(),
            CineverseDatabase::class.java
        ).allowMainThreadQueries().build()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun clearCachedMovieData_removesOnlyCacheAndPreservesPersonalCollections() = runBlocking {
        val movieId = 42
        database.cachedMovieDao().upsert(
            CachedMovieEntity(
                movieId = movieId,
                title = "Cached Movie",
                overview = "Cached overview",
                posterPath = null,
                backdropPath = null,
                releaseDate = "2026-01-01",
                voteAverage = 8.0,
                voteCount = 100,
                genreIds = listOf(18),
                originalLanguage = "en",
                popularity = 50.0,
                isAdult = false,
                cachedAt = 1_767_225_600_000
            )
        )
        database.cachedMovieCollectionDao().upsert(
            CachedMovieCollectionEntity(
                cacheKey = "trending:day:1",
                movieIds = listOf(movieId),
                page = 1,
                totalPages = 1,
                totalResults = 1,
                cachedAt = 1_767_225_600_000
            )
        )
        database.savedMovieDao().insert(
            SavedMovieEntity(
                movieId = movieId,
                title = "Personal Movie",
                overview = "Saved by the user",
                posterPath = null,
                backdropPath = null,
                releaseDate = "2026-01-01",
                voteAverage = 8.0,
                voteCount = 100,
                genreIds = listOf(18),
                originalLanguage = "en",
                popularity = 50.0,
                isAdult = false,
                isFavorite = true,
                isWatchlisted = true,
                isWatched = true,
                personalRating = 5,
                savedAt = 1_767_225_600_000,
                updatedAt = 1_767_225_600_000
            )
        )

        RoomMovieCacheRepository(database).clearCachedMovieData()

        assertNull(database.cachedMovieDao().getMovie(movieId))
        assertNull(database.cachedMovieCollectionDao().getCollection("trending:day:1"))

        val savedMovie = database.savedMovieDao().getMovie(movieId)
        assertEquals("Personal Movie", savedMovie?.title)
        assertTrue(savedMovie?.isFavorite == true)
        assertTrue(savedMovie?.isWatchlisted == true)
        assertTrue(savedMovie?.isWatched == true)
        assertEquals(5, savedMovie?.personalRating)
        assertFalse(savedMovie == null)
    }
}
