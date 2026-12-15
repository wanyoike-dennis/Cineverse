package com.inventsolutions.cineverse.domain.repository

interface MovieCacheRepository {
    suspend fun clearCachedMovieData()
}
