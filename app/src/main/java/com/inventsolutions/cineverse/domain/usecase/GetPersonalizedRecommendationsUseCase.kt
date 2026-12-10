package com.inventsolutions.cineverse.domain.usecase

import com.inventsolutions.cineverse.domain.model.Movie
import com.inventsolutions.cineverse.domain.model.MovieCollectionEntry
import com.inventsolutions.cineverse.domain.repository.MovieRepository
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

/**
 * Builds a small, explainable recommendation feed from locally stored collection signals.
 * TMDB supplies candidates; the user's collection determines their ranking.
 */
class GetPersonalizedRecommendationsUseCase @Inject constructor(
    private val movieRepository: MovieRepository
) {
    suspend operator fun invoke(
        collection: List<MovieCollectionEntry>,
        limit: Int = DEFAULT_LIMIT
    ): Result<List<Movie>> = try {
        require(limit > 0) { "Recommendation limit must be positive." }

        val excludedIds = collection.mapTo(mutableSetOf()) { it.movie.id }
        val genreAffinity = buildGenreAffinity(collection)
        val preferredGenres = genreAffinity
            .filterValues { it > 0.0 }
            .entries
            .sortedByDescending { it.value }
            .take(MAX_GENRES)
            .map { it.key }

        val candidates = if (preferredGenres.isEmpty()) {
            fallbackCandidates()
        } else {
            val discovered = coroutineScope {
                preferredGenres.map { genreId ->
                    async { movieRepository.discoverMoviesByGenre(genreId) }
                }.mapNotNull { deferred ->
                    deferred.await().getOrNull()
                }.flatten()
            }
            if (discovered.isEmpty()) fallbackCandidates() else discovered
        }

        val recommendations = candidates.asSequence()
            .filterNot { it.id in excludedIds || it.isAdult }
            .distinctBy { it.id }
            .map { movie ->
                movie to score(movie, genreAffinity)
            }
            .sortedWith(
                compareByDescending<Pair<Movie, Double>> { it.second }
                    .thenByDescending { it.first.voteAverage }
                    .thenByDescending { it.first.popularity }
            )
            .take(limit)
            .map { it.first }
            .toList()
        Result.success(recommendations)
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (exception: Exception) {
        Result.failure(exception)
    }

    private suspend fun fallbackCandidates(): List<Movie> {
        val trending = movieRepository.getTrendingMovies()
        if (trending.isSuccess && trending.getOrThrow().isNotEmpty()) {
            return trending.getOrThrow()
        }
        return movieRepository.getPopularMovies().getOrThrow()
    }

    private fun buildGenreAffinity(collection: List<MovieCollectionEntry>): Map<Int, Double> {
        val affinity = mutableMapOf<Int, Double>()
        collection.forEach { entry ->
            val contribution = when {
                entry.personalRating == 1 -> -4.0
                entry.personalRating == 2 -> -2.5
                entry.personalRating == 3 -> 1.0
                entry.personalRating == 4 -> 4.0
                entry.personalRating == 5 -> 5.0
                entry.isFavorite -> 4.0
                entry.isWatched -> 2.0
                entry.isWatchlisted -> 1.0
                else -> 0.0
            }
            entry.movie.genreIds.distinct().forEach { genreId ->
                affinity[genreId] = (affinity[genreId] ?: 0.0) + contribution
            }
        }
        return affinity
    }

    private fun score(movie: Movie, affinity: Map<Int, Double>): Double {
        val genreScore = movie.genreIds.distinct().sumOf { affinity[it] ?: 0.0 }
        val qualityScore = (movie.voteAverage.coerceIn(0.0, 10.0) / 10.0) * QUALITY_WEIGHT
        return genreScore + qualityScore
    }

    private companion object {
        const val DEFAULT_LIMIT = 20
        const val MAX_GENRES = 3
        const val QUALITY_WEIGHT = 0.5
    }
}
