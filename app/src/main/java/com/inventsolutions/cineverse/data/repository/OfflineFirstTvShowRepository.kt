package com.inventsolutions.cineverse.data.repository

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.inventsolutions.cineverse.data.local.dao.CachedTvCollectionDao
import com.inventsolutions.cineverse.data.local.dao.CachedTvDetailsDao
import com.inventsolutions.cineverse.data.local.entity.CachedTvCollectionEntity
import com.inventsolutions.cineverse.data.local.entity.CachedTvDetailsEntity
import com.inventsolutions.cineverse.domain.model.*
import com.inventsolutions.cineverse.domain.repository.TvShowRepository
import kotlinx.coroutines.CancellationException
import java.util.Locale
import javax.inject.Inject
import javax.inject.Named

class OfflineFirstTvShowRepository @Inject constructor(
    @Named("remote") private val remote: TvShowRepository,
    private val cache: CachedTvDetailsDao,
    private val collectionCache: CachedTvCollectionDao
) : TvShowRepository {
    private val gson = Gson()

    override suspend fun getTrendingTvShows(): Result<List<TvShow>> =
        fetchList("trending:1") { remote.getTrendingTvShows() }

    override suspend fun getPopularTvShows(page: Int): Result<List<TvShow>> =
        fetchList("popular:$page") { remote.getPopularTvShows(page) }

    override suspend fun getTopRatedTvShows(page: Int): Result<List<TvShow>> =
        fetchList("top-rated:$page") { remote.getTopRatedTvShows(page) }

    override suspend fun getAiringTodayTvShows(page: Int): Result<List<TvShow>> =
        fetchList("airing-today:$page") { remote.getAiringTodayTvShows(page) }

    override suspend fun getOnTheAirTvShows(page: Int): Result<List<TvShow>> =
        fetchList("on-the-air:$page") { remote.getOnTheAirTvShows(page) }

    override suspend fun getTvGenres(): Result<List<TvGenre>> =
        fetchJson("genres", object : TypeToken<List<TvGenre>>() {}.type) {
            remote.getTvGenres()
        }

    override suspend fun discoverTvShowsByGenre(genreId: Int, page: Int): Result<List<TvShow>> =
        fetchList("genre:$genreId:$page") { remote.discoverTvShowsByGenre(genreId, page) }

    override suspend fun searchTvShows(query: String, page: Int): Result<PagedResult<TvShow>> {
        val normalized = query.trim().lowercase(Locale.ROOT)
        if (normalized.isBlank()) return remote.searchTvShows(query, page)
        return fetchJson("search:$normalized:$page", object : TypeToken<PagedResult<TvShow>>() {}.type) {
            remote.searchTvShows(query, page)
        }
    }

    override suspend fun getTvShowDetails(tvShowId: Int): Result<TvShowDetails> =
        fetchDetails("show:$tvShowId", TvShowDetails::class.java) {
            remote.getTvShowDetails(tvShowId)
        }

    override suspend fun getTvSeasonDetails(tvShowId: Int, seasonNumber: Int): Result<TvSeasonDetails> =
        fetchDetails("season:$tvShowId:$seasonNumber", TvSeasonDetails::class.java) {
            remote.getTvSeasonDetails(tvShowId, seasonNumber)
        }

    override suspend fun getTvEpisodeDetails(
        tvShowId: Int,
        seasonNumber: Int,
        episodeNumber: Int
    ): Result<TvEpisodeDetails> =
        fetchDetails("episode:$tvShowId:$seasonNumber:$episodeNumber", TvEpisodeDetails::class.java) {
            remote.getTvEpisodeDetails(tvShowId, seasonNumber, episodeNumber)
        }

    private suspend fun fetchList(
        key: String,
        request: suspend () -> Result<List<TvShow>>
    ): Result<List<TvShow>> =
        fetchJson(key, object : TypeToken<List<TvShow>>() {}.type, request)

    private suspend fun <T> fetchJson(
        key: String,
        type: java.lang.reflect.Type,
        request: suspend () -> Result<T>
    ): Result<T> {
        val cached: CachedValue<T>? = readCollection<T>(key, type)
        if (cached != null && cached.ageMillis() <= FRESH_FOR_MILLIS) {
            @Suppress("UNCHECKED_CAST")
            return Result.success(cached.value as T)
        }

        val result = request()
        if (result.isSuccess) {
            val value = result.getOrThrow()
            try {
                val cachedAt = System.currentTimeMillis()
                val paged = value as? PagedResult<*>
                collectionCache.upsert(
                    CachedTvCollectionEntity(
                        cacheKey = key,
                        responseJson = gson.toJson(value),
                        page = paged?.page ?: 1,
                        totalPages = paged?.totalPages ?: 1,
                        totalResults = paged?.totalResults ?: ((value as? List<*>)?.size ?: 0),
                        cachedAt = cachedAt
                    )
                )
                collectionCache.deleteCollectionsBefore(cachedAt - MAX_STALE_MILLIS)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // A cache failure must not hide a successful network response.
            }
            return result
        }

        val failure = result.exceptionOrNull() ?: IllegalStateException("TV catalogue request failed")
        if (failure is CancellationException) throw failure
        if (cached != null && cached.ageMillis() <= MAX_STALE_MILLIS) {
            @Suppress("UNCHECKED_CAST")
            return Result.success(cached.value as T)
        }
        if (cached != null) {
            try {
                collectionCache.deleteCollection(key)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // Expired cache cleanup is best effort.
            }
        }
        return Result.failure(failure)
    }

    private suspend fun <T> readCollection(key: String, type: java.lang.reflect.Type): CachedValue<T>? =
        try {
            val row = collectionCache.getCollection(key) ?: return null
            val value = gson.fromJson<T>(row.responseJson, type) ?: return null
            CachedValue(value, row.cachedAt)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            null
        }

    private suspend fun <T : Any> fetchDetails(
        key: String,
        type: Class<T>,
        request: suspend () -> Result<T>
    ): Result<T> {
        val cachedRow = try {
            cache.getDetails(key)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            null
        }
        val now = System.currentTimeMillis()
        val cached = if (cachedRow != null &&
            (now - cachedRow.cachedAt).coerceAtLeast(0L) <= MAX_STALE_MILLIS
        ) {
            try {
                gson.fromJson(cachedRow.detailsJson, type)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                null
            }
        } else {
            null
        }
        if (cachedRow != null && cached == null) {
            try {
                cache.deleteDetails(key)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // Expired or unreadable cache cleanup is best effort.
            }
        }
        val result = request()
        if (result.isSuccess) {
            try {
                val cachedAt = System.currentTimeMillis()
                cache.upsert(
                    CachedTvDetailsEntity(key, gson.toJson(result.getOrThrow()), cachedAt)
                )
                cache.deleteDetailsBefore(cachedAt - MAX_STALE_MILLIS)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // Keep a successful remote response usable.
            }
            return result
        }
        val failure = result.exceptionOrNull() ?: IllegalStateException("TV details request failed")
        if (failure is CancellationException) throw failure
        return if (cached != null) Result.success(cached) else Result.failure(failure)
    }

    private data class CachedValue<T>(val value: T, val cachedAt: Long) {
        fun ageMillis() = (System.currentTimeMillis() - cachedAt).coerceAtLeast(0L)
    }

    private companion object {
        const val FRESH_FOR_MILLIS = 6L * 60 * 60 * 1_000
        const val MAX_STALE_MILLIS = 30L * 24 * 60 * 60 * 1_000
    }
}
