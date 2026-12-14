package com.inventsolutions.cineverse.feature.search.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inventsolutions.cineverse.domain.usecase.ClearRecentSearchesUseCase
import com.inventsolutions.cineverse.domain.usecase.GetRecentSearchesUseCase
import com.inventsolutions.cineverse.domain.usecase.SaveRecentSearchUseCase
import com.inventsolutions.cineverse.domain.usecase.SearchMoviesUseCase
import com.inventsolutions.cineverse.domain.usecase.SearchPeopleUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchMovies: SearchMoviesUseCase,
    private val searchPeople: SearchPeopleUseCase,
    private val getRecentSearches: GetRecentSearchesUseCase,
    private val saveRecentSearch: SaveRecentSearchUseCase,
    private val clearRecentSearches: ClearRecentSearchesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        viewModelScope.launch {
            getRecentSearches().collect { searches ->
                _uiState.update { it.copy(recentSearches = searches) }
            }
        }
    }

    fun onQueryChanged(query: String) {
        _uiState.update {
            it.copy(
                query = query,
                movieResults = emptyList(),
                peopleResults = emptyList(),
                hasSearched = false,
                isLoading = query.isNotBlank(),
                isLoadingMore = false,
                error = null,
                page = 1,
                totalPages = 0,
                totalResults = 0
            )
        }
        searchJob?.cancel()

        if (query.isBlank()) return

        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MILLIS)
            executeSearch(query.trim(), page = 1, append = false)
        }
    }

    fun submitSearch() {
        val query = _uiState.value.query.trim()
        if (query.isBlank()) return

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            saveRecentSearch(query)
            executeSearch(query, page = 1, append = false)
        }
    }

    fun selectTab(tab: SearchTab) {
        if (_uiState.value.selectedTab == tab) return
        _uiState.update {
            it.copy(
                selectedTab = tab,
                movieResults = emptyList(),
                peopleResults = emptyList(),
                isLoading = it.query.isNotBlank(),
                isLoadingMore = false,
                page = 1,
                totalPages = 0,
                totalResults = 0,
                hasSearched = false,
                error = null
            )
        }
        val query = _uiState.value.query.trim()
        if (query.isNotBlank()) {
            searchJob?.cancel()
            searchJob = viewModelScope.launch {
                executeSearch(query, page = 1, append = false)
            }
        }
    }

    fun selectRecentSearch(query: String) {
        _uiState.update { it.copy(query = query) }
        submitSearch()
    }

    fun clearHistory() {
        viewModelScope.launch { clearRecentSearches() }
    }

    fun loadMore() {
        val state = _uiState.value
        if (state.isLoading || state.isLoadingMore || !state.hasNextPage) return
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            executeSearch(state.query.trim(), page = state.page + 1, append = true)
        }
    }

    private suspend fun executeSearch(query: String, page: Int, append: Boolean) {
        if (query.isBlank()) return
        _uiState.update {
            it.copy(
                isLoading = !append,
                isLoadingMore = append,
                error = null,
                hasSearched = true
            )
        }

        if (_uiState.value.selectedTab == SearchTab.MOVIES) {
            searchMovies(query, page).fold(
                onSuccess = { result ->
                    _uiState.update { state ->
                        state.copy(
                            movieResults = if (append) state.movieResults + result.items else result.items,
                            peopleResults = if (append) state.peopleResults else emptyList(),
                            page = result.page,
                            totalPages = result.totalPages,
                            totalResults = result.totalResults,
                            isLoading = false,
                            isLoadingMore = false,
                            error = null
                        )
                    }
                },
                onFailure = { error ->
                    showError(error, append)
                }
            )
        } else {
            searchPeople(query, page).fold(
                onSuccess = { result ->
                    _uiState.update { state ->
                        state.copy(
                            peopleResults = if (append) state.peopleResults + result.items else result.items,
                            movieResults = if (append) state.movieResults else emptyList(),
                            page = result.page,
                            totalPages = result.totalPages,
                            totalResults = result.totalResults,
                            isLoading = false,
                            isLoadingMore = false,
                            error = null
                        )
                    }
                },
                onFailure = { error ->
                    showError(error, append)
                }
            )
        }
    }

    private fun showError(error: Throwable, append: Boolean) {
        _uiState.update {
            it.copy(
                isLoading = false,
                isLoadingMore = false,
                error = error.message?.takeIf(String::isNotBlank)
                    ?: "Search failed. Please try again.",
                hasSearched = !append || it.hasSearched
            )
        }
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MILLIS = 450L
    }
}
