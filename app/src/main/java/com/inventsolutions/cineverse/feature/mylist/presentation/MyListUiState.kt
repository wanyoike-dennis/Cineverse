package com.inventsolutions.cineverse.feature.mylist.presentation

import com.inventsolutions.cineverse.domain.model.Movie
import com.inventsolutions.cineverse.domain.model.TvShow

enum class MyListMedia(val label: String) {
    MOVIES("Movies"),
    TV_SHOWS("TV Shows")
}

enum class MyListTab(val label: String) {
    WATCHLIST("Watchlist"), FAVORITES("Favorites"), WATCHED("Watched")
}

data class MyListUiState(
    val selectedMedia: MyListMedia = MyListMedia.MOVIES,
    val selectedTab: MyListTab = MyListTab.WATCHLIST,
    val watchlist: List<Movie> = emptyList(),
    val favorites: List<Movie> = emptyList(),
    val watched: List<Movie> = emptyList(),
    val tvWatchlist: List<TvShow> = emptyList(),
    val tvFavorites: List<TvShow> = emptyList(),
    val tvWatched: List<TvShow> = emptyList()
) {
    val visibleMovies: List<Movie>
        get() = when (selectedTab) {
            MyListTab.WATCHLIST -> watchlist
            MyListTab.FAVORITES -> favorites
            MyListTab.WATCHED -> watched
        }

    val visibleTvShows: List<TvShow>
        get() = when (selectedTab) {
            MyListTab.WATCHLIST -> tvWatchlist
            MyListTab.FAVORITES -> tvFavorites
            MyListTab.WATCHED -> tvWatched
        }
}
