package com.inventsolutions.cineverse.data.repository

import com.inventsolutions.cineverse.data.local.dao.SavedMovieDao
import com.inventsolutions.cineverse.data.mapper.toDomain
import com.inventsolutions.cineverse.data.mapper.toSavedEntity
import com.inventsolutions.cineverse.domain.model.Movie
import com.inventsolutions.cineverse.domain.model.MovieCollectionState
import com.inventsolutions.cineverse.domain.model.MovieCollectionEntry
import com.inventsolutions.cineverse.domain.repository.FavoriteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class RoomFavoriteRepository @Inject constructor(
    private val savedMovieDao: SavedMovieDao
) : FavoriteRepository {

    override fun getFavoriteMovies(): Flow<List<Movie>> =
        savedMovieDao.observeFavorites().map { movies -> movies.map { it.toDomain() } }

    override fun getWatchlistMovies(): Flow<List<Movie>> =
        savedMovieDao.observeWatchlist().map { movies -> movies.map { it.toDomain() } }

    override fun getWatchedMovies(): Flow<List<Movie>> =
        savedMovieDao.observeWatched().map { movies -> movies.map { it.toDomain() } }

    override fun observeCollectionEntries(): Flow<List<MovieCollectionEntry>> =
        savedMovieDao.observeAllSavedMovies().map { entries ->
            entries.map { entity ->
                MovieCollectionEntry(
                    movie = entity.toDomain(),
                    isFavorite = entity.isFavorite,
                    isWatchlisted = entity.isWatchlisted,
                    isWatched = entity.isWatched,
                    personalRating = entity.personalRating
                )
            }
        }

    override fun observeCollectionState(movieId: Int): Flow<MovieCollectionState> =
        savedMovieDao.observeMovie(movieId).map { movie ->
            MovieCollectionState(
                isFavorite = movie?.isFavorite ?: false,
                isWatchlisted = movie?.isWatchlisted ?: false,
                isWatched = movie?.isWatched ?: false,
                personalRating = movie?.personalRating
            )
        }

    override suspend fun addToFavorites(movie: Movie) {
        ensureMovieExists(movie)
        savedMovieDao.updateFavorite(movie.id, true, now())
    }

    override suspend fun removeFromFavorites(movieId: Int) {
        savedMovieDao.updateFavorite(movieId, false, now())
        savedMovieDao.deleteIfNoCollectionMembership(movieId)
    }

    override suspend fun isFavorite(movieId: Int): Boolean =
        savedMovieDao.getMovie(movieId)?.isFavorite == true

    override suspend fun addToWatchlist(movie: Movie) {
        ensureMovieExists(movie)
        savedMovieDao.updateWatchlist(movie.id, true, now())
    }

    override suspend fun removeFromWatchlist(movieId: Int) {
        savedMovieDao.updateWatchlist(movieId, false, now())
        savedMovieDao.deleteIfNoCollectionMembership(movieId)
    }

    override suspend fun addToWatched(movie: Movie) {
        ensureMovieExists(movie)
        savedMovieDao.updateWatched(movie.id, true, now())
    }

    override suspend fun removeFromWatched(movieId: Int) {
        savedMovieDao.updateWatched(movieId, false, now())
        savedMovieDao.deleteIfNoCollectionMembership(movieId)
    }

    override suspend fun setPersonalRating(movie: Movie, rating: Int?) {
        require(rating == null || rating in 1..5) {
            "Personal rating must be between 1 and 5, or null."
        }
        ensureMovieExists(movie)
        savedMovieDao.updatePersonalRating(movie.id, rating, now())
        savedMovieDao.deleteIfNoCollectionMembership(movie.id)
    }

    private suspend fun ensureMovieExists(movie: Movie) {
        if (savedMovieDao.getMovie(movie.id) == null) {
            val timestamp = now()
            savedMovieDao.insert(
                movie.toSavedEntity(
                    savedAt = timestamp,
                    updatedAt = timestamp
                )
            )
        }
    }

    private fun now(): Long = System.currentTimeMillis()
}
