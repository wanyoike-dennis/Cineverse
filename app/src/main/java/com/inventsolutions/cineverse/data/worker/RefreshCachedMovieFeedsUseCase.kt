package com.inventsolutions.cineverse.data.worker

import com.inventsolutions.cineverse.data.local.dao.CachedMovieCollectionDao
import com.inventsolutions.cineverse.domain.model.Movie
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
            CachedFeed("trending:day:1") { movieRepository.getTrendingMovies() },
            CachedFeed("popular:1") { movieRepository.getPopularMovies() },
            CachedFeed("top-rated:1") { movieRepository.getTopRatedMovies() },
            CachedFeed("upcoming:1") { movieRepository.getUpcomingMovies() },
            CachedFeed("now-playing:1") { movieRepository.getNowPlayingMovies() }
        )

        var allSuccessful = true

        for (feed in feeds) {
            if (cachedMovieCollectionDao.getCollection(feed.cacheKey) == null) continue

            val result = try {
                feed.refresh()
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

    private data class CachedFeed(
        val cacheKey: String,
        val refresh: suspend () -> Result<List<Movie>>
    )
}
