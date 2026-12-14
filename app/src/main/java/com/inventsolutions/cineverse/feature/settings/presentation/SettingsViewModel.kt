package com.inventsolutions.cineverse.feature.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inventsolutions.cineverse.domain.usecase.ClearCachedMovieDataUseCase
import com.inventsolutions.cineverse.domain.usecase.ClearRecentSearchesUseCase
import com.inventsolutions.cineverse.domain.usecase.GetRecentSearchesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val getRecentSearches: GetRecentSearchesUseCase,
    private val clearRecentSearches: ClearRecentSearchesUseCase,
    private val clearCachedMovieDataUseCase: ClearCachedMovieDataUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getRecentSearches().collect { searches ->
                _uiState.update { it.copy(recentSearchCount = searches.size) }
            }
        }
    }

    fun clearSearchHistory() {
        viewModelScope.launch {
            clearRecentSearches()
        }
    }

    fun clearCachedMovieData() {
        if (_uiState.value.isClearingCache) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(isClearingCache = true, cacheClearMessage = null, cacheClearIsError = false)
            }
            try {
                clearCachedMovieDataUseCase()
                _uiState.update {
                    it.copy(
                        isClearingCache = false,
                        cacheClearMessage = "Cached movie data has been cleared.",
                        cacheClearIsError = false
                    )
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isClearingCache = false,
                        cacheClearMessage = "Couldn't clear cached movie data. Please try again.",
                        cacheClearIsError = true
                    )
                }
            }
        }
    }

    fun dismissCacheClearMessage() {
        _uiState.update { it.copy(cacheClearMessage = null, cacheClearIsError = false) }
    }
}
