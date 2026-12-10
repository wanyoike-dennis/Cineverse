package com.inventsolutions.cineverse.data.worker

import com.inventsolutions.cineverse.data.local.dao.CachedMovieCollectionDao
import com.inventsolutions.cineverse.domain.repository.MovieRepository
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

/**
 * Refreshes only standard catalogue feeds that already have a local snapshot.
 *
 * The repository remains responsible for TTL checks, cache writes, and stale-cache
 * fallback. This use case deliberately avoids creating background caches for feeds
 * the user has never opened.
 */
class RefreshCachedMovieFeedsUseCase @Inject constructor(
    private val movieRepository: MovieRepository,
    private val cachedMovieCollectionDao: CachedMovieCollectionDao
) {

    suspend operator fun invoke(): Boolean {
        val feeds = listOf(
            "trending:day:1" to { movieRepository.getTrendingMovies() },
            "popular:1" to { movieRepository.getPopularMovies() },
            "top-rated:1" to { movieRepository.getTopRatedMovies() },
            "upcoming:1" to { movieRepository.getUpcomingMovies() },
            "now-playing:1" to { movieRepository.getNowPlayingMovies() }
        )

        var allSuccessful = true

        for ((cacheKey, refresh) in feeds) {
            if (cachedMovieCollectionDao.getCollection(cacheKey) == null) continue

            val result = try {
                refresh()
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                allSuccessful = false
                continue
            }

            if (result.isFailure) {
                val failure = result.exceptionOrNull()
                if (failure is CancellationException) throw failure
                allSuccessful = false
            }
        }

        return allSuccessful
    }
}
