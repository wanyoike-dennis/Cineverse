package com.inventsolutions.cineverse.core.navigation

object AppDestination {
    const val Home = "home"
    const val MovieDetails = "movie/{movieId}"
    fun movieDetails(movieId: Int) = "movie/$movieId"
}
