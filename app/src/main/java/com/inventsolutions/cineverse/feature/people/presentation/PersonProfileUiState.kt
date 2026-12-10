package com.inventsolutions.cineverse.feature.people.presentation

import com.inventsolutions.cineverse.domain.model.PersonProfile

data class PersonProfileUiState(
    val isLoading: Boolean = true,
    val profile: PersonProfile? = null,
    val error: String? = null
)
