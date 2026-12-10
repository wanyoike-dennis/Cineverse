package com.inventsolutions.cineverse.domain.model

data class MovieDiscoveryFilters(
    val genreId: Int? = null,
    val releaseYear: Int? = null,
    val minimumRating: Double? = null,
    val sortBy: String = SORT_POPULARITY_DESC
) {
    companion object {
        const val SORT_POPULARITY_DESC = "popularity.desc"
        const val SORT_POPULARITY_ASC = "popularity.asc"
        const val SORT_RATING_DESC = "vote_average.desc"
        const val SORT_RELEASE_DATE_DESC = "primary_release_date.desc"
        const val SORT_RELEASE_DATE_ASC = "primary_release_date.asc"

        val supportedSortOptions = listOf(
            SORT_POPULARITY_DESC,
            SORT_POPULARITY_ASC,
            SORT_RATING_DESC,
            SORT_RELEASE_DATE_DESC,
            SORT_RELEASE_DATE_ASC
        )
    }
}
