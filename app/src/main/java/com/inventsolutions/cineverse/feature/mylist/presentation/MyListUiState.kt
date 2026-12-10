package com.inventsolutions.cineverse.feature.mylist.presentation

import com.inventsolutions.cineverse.domain.model.Movie

enum class MyListTab(val label: String) {
    WATCHLIST("Watchlist"), FAVORITES("Favorites"), WATCHED("Watched")
}

data class MyListUiState(
    val selectedTab: MyListTab = MyListTab.WATCHLIST,
    val watchlist: List<Movie> = emptyList(),
    val favorites: List<Movie> = emptyList(),
    val watched: List<Movie> = emptyList()
) {
    val visibleMovies: List<Movie>
        get() = when (selectedTab) {
            MyListTab.WATCHLIST -> watchlist
            MyListTab.FAVORITES -> favorites
            MyListTab.WATCHED -> watched
        }
}
