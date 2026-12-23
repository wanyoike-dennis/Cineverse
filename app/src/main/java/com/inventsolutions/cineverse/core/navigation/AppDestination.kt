package com.inventsolutions.cineverse.core.navigation

import android.net.Uri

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
    const val Player = "player?mediaUrl={mediaUrl}&title={title}"
    const val YouTubeTrailer = "trailer?videoId={videoId}&title={title}"

    fun movieDetails(movieId: Int) = "movie/$movieId"
    fun tvShowDetails(tvShowId: Int) = "tv/$tvShowId"
    fun personProfile(personId: Int) = "person/$personId"
    fun player(mediaUrl: String, title: String = "") =
        "player?mediaUrl=${Uri.encode(mediaUrl)}&title=${Uri.encode(title)}"
    fun youTubeTrailer(videoId: String, title: String = "") = "trailer?videoId=${Uri.encode(videoId)}&title=${Uri.encode(title)}"
}
