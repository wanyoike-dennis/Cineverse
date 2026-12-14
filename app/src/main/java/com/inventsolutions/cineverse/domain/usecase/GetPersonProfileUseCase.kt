package com.inventsolutions.cineverse.domain.usecase

import com.inventsolutions.cineverse.domain.repository.MovieRepository
import javax.inject.Inject

class GetPersonProfileUseCase @Inject constructor(
    private val repository: MovieRepository
) {
    suspend operator fun invoke(personId: Int) = repository.getPersonProfile(personId)
}
