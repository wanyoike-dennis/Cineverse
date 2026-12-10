package com.inventsolutions.cineverse.domain.usecase

import com.inventsolutions.cineverse.domain.repository.SearchHistoryRepository
import javax.inject.Inject

class GetRecentSearchesUseCase @Inject constructor(
    private val repository: SearchHistoryRepository
) {
    operator fun invoke() = repository.getRecentSearches()
}
