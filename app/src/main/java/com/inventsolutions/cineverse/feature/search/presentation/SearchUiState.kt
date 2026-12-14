package com.inventsolutions.cineverse.feature.search.presentation

import com.inventsolutions.cineverse.domain.model.Movie
import com.inventsolutions.cineverse.domain.model.Person

enum class SearchTab {
    MOVIES,
    PEOPLE
}

data class SearchUiState(
    val query: String = "",
    val selectedTab: SearchTab = SearchTab.MOVIES,
    val movieResults: List<Movie> = emptyList(),
    val peopleResults: List<Person> = emptyList(),
    val recentSearches: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasSearched: Boolean = false,
    val error: String? = null,
    val page: Int = 1,
    val totalPages: Int = 0,
    val totalResults: Int = 0
) {
    val hasNextPage: Boolean
        get() = page < totalPages
}
