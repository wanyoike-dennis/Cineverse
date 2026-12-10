package com.inventsolutions.cineverse.domain.usecase

import com.inventsolutions.cineverse.domain.repository.MovieRepository
import javax.inject.Inject

class SearchPeopleUseCase @Inject constructor(
    private val repository: MovieRepository
) {
    suspend operator fun invoke(query: String, page: Int = 1) =
        repository.searchPeople(query, page)
}
