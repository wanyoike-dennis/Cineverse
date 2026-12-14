package com.inventsolutions.cineverse.feature.people.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inventsolutions.cineverse.domain.usecase.GetPersonProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class PersonProfileViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getPersonProfile: GetPersonProfileUseCase
) : ViewModel() {
    private val personId: Int = checkNotNull(savedStateHandle["personId"])
    private val _uiState = MutableStateFlow(PersonProfileUiState())
    val uiState = _uiState.asStateFlow()

    init {
        load()
    }

    fun retry() {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            getPersonProfile(personId).fold(
                onSuccess = { profile ->
                    _uiState.update { it.copy(isLoading = false, profile = profile) }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = error.message?.takeIf(String::isNotBlank)
                                ?: "Unable to load this profile. Please try again."
                        )
                    }
                }
            )
        }
    }
}
