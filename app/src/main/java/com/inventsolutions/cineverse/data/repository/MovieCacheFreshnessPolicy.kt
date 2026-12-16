package com.inventsolutions.cineverse.data.repository

/**
 * Fresh-cache windows avoid unnecessary repeat requests. The stale window is the
 * maximum age allowed for an offline fallback after a refresh has failed.
 */
data class MovieCacheFreshnessPolicy(
    val freshForMillis: Long,
    val maxStaleForMillis: Long
)

object MovieCacheFreshnessPolicies {
    const val MAX_CACHE_RETENTION_MILLIS = 7L * 24 * 60 * 60 * 1_000
    const val DETAILS_MAX_STALE_MILLIS = 30L * 24 * 60 * 60 * 1_000

    val TRENDING = MovieCacheFreshnessPolicy(
        freshForMillis = 30L * 60 * 1_000,
        maxStaleForMillis = 24L * 60 * 60 * 1_000
    )

    val CATALOGUE = MovieCacheFreshnessPolicy(
        freshForMillis = 6L * 60 * 60 * 1_000,
        maxStaleForMillis = MAX_CACHE_RETENTION_MILLIS
    )

    val SEARCH = MovieCacheFreshnessPolicy(
        freshForMillis = 1L * 60 * 60 * 1_000,
        maxStaleForMillis = 2L * 24 * 60 * 60 * 1_000
    )

    fun forCacheKey(cacheKey: String): MovieCacheFreshnessPolicy = when {
        cacheKey.startsWith("trending:") -> TRENDING
        cacheKey.startsWith("search-movies:") -> SEARCH
        else -> CATALOGUE
    }
}
