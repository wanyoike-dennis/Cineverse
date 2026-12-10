package com.inventsolutions.cineverse.domain.model

/**
 * A movie together with the collection signals used by personalized discovery.
 */
data class MovieCollectionEntry(
    val movie: Movie,
    val isFavorite: Boolean,
    val isWatchlisted: Boolean,
    val isWatched: Boolean,
    val personalRating: Int?
) {
    init {
        require(personalRating == null || personalRating in 1..5) {
            "Personal rating must be between 1 and 5, or null."
        }
    }
}
