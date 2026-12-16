package com.inventsolutions.cineverse.feature.settings.presentation

data class SettingsUiState(
    val recentSearchCount: Int = 0,
    val isClearingCache: Boolean = false,
    val cacheClearMessage: String? = null,
    val cacheClearIsError: Boolean = false
)
