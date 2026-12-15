package com.inventsolutions.cineverse.domain.model

data class TvShowCollectionState(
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
