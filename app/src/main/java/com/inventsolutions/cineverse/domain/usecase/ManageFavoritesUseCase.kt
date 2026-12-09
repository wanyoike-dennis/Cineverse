
package com.inventsolutions.cineverse.domain.usecase

import com.inventsolutions.cineverse.domain.repository.MovieRepository

class ManageFavoritesUseCase(
    private val repository: MovieRepository
) {
    fun getFavorites() = repository.getFavoriteMovies()

    suspend fun add(movie: com.inventsolutions.cineverse.domain.model.Movie) =
        repository.addToFavorites(movie)

    suspend fun remove(movieId: Int) =
        repository.removeFromFavorites(movieId)

    suspend fun isFavorite(movieId: Int) =
        repository.isFavorite(movieId)
}
