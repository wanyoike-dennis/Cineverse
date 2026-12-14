package com.inventsolutions.cineverse.domain.model

/**
 * The user's local collection state for a movie.
 * Personal ratings are independent of TMDB's public vote average.
 */
data class MovieCollectionState(
    val isFavorite: Boolean = false,
    val isWatchlisted: Boolean = false,
    val isWatched: Boolean = false,
    val personalRating: Int? = null
) {
    init {
        require(personalRating == null || personalRating in 1..5) {
            "Personal rating must be between 1 and 5, or null."
        }
    }
}
