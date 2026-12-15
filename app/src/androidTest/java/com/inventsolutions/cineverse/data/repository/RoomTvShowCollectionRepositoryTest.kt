package com.inventsolutions.cineverse.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.inventsolutions.cineverse.data.local.CineverseDatabase
import com.inventsolutions.cineverse.domain.model.TvShow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomTvShowCollectionRepositoryTest {

    private lateinit var database: CineverseDatabase
    private lateinit var repository: RoomTvShowCollectionRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, CineverseDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = RoomTvShowCollectionRepository(database.savedTvShowDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun addingTvShowToWatchlistPersistsAndAppearsInObservedCollection() = runBlocking {
        val show = tvShow(101)

        repository.addToWatchlist(show)

        assertEquals(listOf(show), repository.observeWatchlistShows().first())
        assertTrue(repository.observeCollectionState(show.id).first().isWatchlisted)
    }

    @Test
    fun favoriteAndWatchedCollectionsPersistIndependently() = runBlocking {
        val favorite = tvShow(202)
        val watched = tvShow(303)

        repository.addToFavorites(favorite)
        repository.addToWatched(watched)

        assertEquals(listOf(favorite), repository.observeFavoriteShows().first())
        assertEquals(listOf(watched), repository.observeWatchedShows().first())
        assertFalse(repository.observeCollectionState(favorite.id).first().isWatched)
        assertFalse(repository.observeCollectionState(watched.id).first().isFavorite)
    }

    @Test
    fun removingOneCollectionMembershipKeepsOtherMemberships() = runBlocking {
        val show = tvShow(404)
        repository.addToWatchlist(show)
        repository.addToFavorites(show)

        repository.removeFromWatchlist(show.id)

        assertTrue(repository.observeWatchlistShows().first().isEmpty())
        assertEquals(listOf(show), repository.observeFavoriteShows().first())
        assertTrue(repository.observeCollectionState(show.id).first().isFavorite)
    }

    private fun tvShow(id: Int) = TvShow(
        id = id,
        name = "Series $id",
        overview = "Test overview",
        posterPath = "/poster$id.jpg",
        backdropPath = null,
        firstAirDate = "2024-01-01",
        voteAverage = 8.1,
        voteCount = 120,
        genreIds = listOf(18, 10765),
        originalLanguage = "en",
        originCountry = listOf("US"),
        popularity = 25.0
    )
}
