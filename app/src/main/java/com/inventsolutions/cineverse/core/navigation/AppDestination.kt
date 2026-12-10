package com.inventsolutions.cineverse.core.navigation

object AppDestination {
    const val Home = "home"
    const val Explore = "explore"
    const val Search = "search"
    const val MyList = "my-list"
    const val MovieDetails = "movie/{movieId}"

    fun movieDetails(movieId: Int) = "movie/$movieId"
}
