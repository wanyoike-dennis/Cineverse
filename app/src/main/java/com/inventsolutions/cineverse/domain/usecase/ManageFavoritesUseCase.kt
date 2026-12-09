package com.inventsolutions.cineverse.domain.usecase

import com.inventsolutions.cineverse.domain.model.Movie
import com.inventsolutions.cineverse.domain.repository.FavoriteRepository

class ManageFavoritesUseCase(
    private val repository: FavoriteRepository
) {
    fun getFavorites() = repository.getFavoriteMovies()
    suspend fun add(movie: Movie) = repository.addToFavorites(movie)
    suspend fun remove(movieId: Int) = repository.removeFromFavorites(movieId)
    suspend fun isFavorite(movieId: Int) = repository.isFavorite(movieId)
}
