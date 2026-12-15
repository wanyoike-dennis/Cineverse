package com.inventsolutions.cineverse.data.repository

import com.google.gson.Gson
import com.inventsolutions.cineverse.data.local.dao.CachedTvDetailsDao
import com.inventsolutions.cineverse.data.local.entity.CachedTvDetailsEntity
import com.inventsolutions.cineverse.domain.model.*
import com.inventsolutions.cineverse.domain.repository.TvShowRepository
import kotlinx.coroutines.CancellationException
import javax.inject.Inject
import javax.inject.Named

class OfflineFirstTvShowRepository @Inject constructor(
    @Named("remote") private val remote: TvShowRepository,
    private val cache: CachedTvDetailsDao
) : TvShowRepository {
    override suspend fun getTrendingTvShows() = remote.getTrendingTvShows()
    override suspend fun getPopularTvShows(page: Int) = remote.getPopularTvShows(page)
    override suspend fun getTopRatedTvShows(page: Int) = remote.getTopRatedTvShows(page)
    override suspend fun getAiringTodayTvShows(page: Int) = remote.getAiringTodayTvShows(page)
    override suspend fun getOnTheAirTvShows(page: Int) = remote.getOnTheAirTvShows(page)
    override suspend fun getTvGenres() = remote.getTvGenres()
    override suspend fun discoverTvShowsByGenre(genreId: Int, page: Int) =
        remote.discoverTvShowsByGenre(genreId, page)
    override suspend fun searchTvShows(query: String, page: Int) =
        remote.searchTvShows(query, page)

    override suspend fun getTvShowDetails(tvShowId: Int): Result<TvShowDetails> =
        fetch("show:$tvShowId", TvShowDetails::class.java) { remote.getTvShowDetails(tvShowId) }

    override suspend fun getTvSeasonDetails(
        tvShowId: Int,
        seasonNumber: Int
    ): Result<TvSeasonDetails> =
        fetch("season:$tvShowId:$seasonNumber", TvSeasonDetails::class.java) {
            remote.getTvSeasonDetails(tvShowId, seasonNumber)
        }

    override suspend fun getTvEpisodeDetails(
        tvShowId: Int,
        seasonNumber: Int,
        episodeNumber: Int
    ): Result<TvEpisodeDetails> =
        fetch("episode:$tvShowId:$seasonNumber:$episodeNumber", TvEpisodeDetails::class.java) {
            remote.getTvEpisodeDetails(tvShowId, seasonNumber, episodeNumber)
        }

    private suspend fun <T : Any> fetch(
        key: String,
        type: Class<T>,
        request: suspend () -> Result<T>
    ): Result<T> {
        val cached = try {
            cache.getDetails(key)?.let { Gson().fromJson(it.detailsJson, type) }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            null
        }

        val remoteResult = request()
        if (remoteResult.isSuccess) {
            val value = remoteResult.getOrThrow()
            try {
                cache.upsert(CachedTvDetailsEntity(key, Gson().toJson(value), System.currentTimeMillis()))
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // Keep a successful network response usable if local persistence fails.
            }
            return remoteResult
        }

        val failure = remoteResult.exceptionOrNull() ?: IllegalStateException("TV details request failed")
        if (failure is CancellationException) throw failure
        return if (cached != null) Result.success(cached) else Result.failure(failure)
    }
}
