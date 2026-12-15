package com.inventsolutions.cineverse.core.navigation

object AppDestination {
    const val Home = "home"
    const val Explore = "explore"
    const val Search = "search"
    const val MyList = "my-list"
    const val Settings = "settings"
    const val About = "about"
    const val Privacy = "privacy"
    const val MovieDetails = "movie/{movieId}"
    const val TvShowDetails = "tv/{tvShowId}"
    const val PersonProfile = "person/{personId}"

    fun movieDetails(movieId: Int) = "movie/$movieId"
    fun tvShowDetails(tvShowId: Int) = "tv/$tvShowId"
    fun personProfile(personId: Int) = "person/$personId"
}
