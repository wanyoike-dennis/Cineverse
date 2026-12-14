package com.inventsolutions.cineverse.domain.usecase

import com.inventsolutions.cineverse.domain.repository.SearchHistoryRepository
import javax.inject.Inject

class SaveRecentSearchUseCase @Inject constructor(
    private val repository: SearchHistoryRepository
) {
    suspend operator fun invoke(query: String) = repository.saveSearch(query)
}
