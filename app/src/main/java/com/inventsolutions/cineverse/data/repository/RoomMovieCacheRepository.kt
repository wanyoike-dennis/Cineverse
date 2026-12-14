package com.inventsolutions.cineverse.data.repository

import androidx.room.withTransaction
import com.inventsolutions.cineverse.data.local.CineverseDatabase
import com.inventsolutions.cineverse.domain.repository.MovieCacheRepository
import javax.inject.Inject

class RoomMovieCacheRepository @Inject constructor(
    private val database: CineverseDatabase
) : MovieCacheRepository {

    override suspend fun clearCachedMovieData() {
        database.withTransaction {
            database.cachedMovieCollectionDao().clearAllCollections()
            database.cachedMovieDao().clearCache()
        }
    }
}
