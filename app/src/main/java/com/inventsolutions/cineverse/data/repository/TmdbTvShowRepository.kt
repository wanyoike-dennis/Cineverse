package com.inventsolutions.cineverse.data.repository

import com.inventsolutions.cineverse.core.network.TmdbApiService
import com.inventsolutions.cineverse.data.mapper.toDetailsDomain
import com.inventsolutions.cineverse.data.mapper.toDomain
import com.inventsolutions.cineverse.domain.model.PagedResult
import com.inventsolutions.cineverse.domain.model.TvEpisodeDetails
import com.inventsolutions.cineverse.domain.model.TvGenre
import com.inventsolutions.cineverse.domain.model.TvSeasonDetails
import com.inventsolutions.cineverse.domain.model.TvShow
import com.inventsolutions.cineverse.domain.model.TvShowDetails
import com.inventsolutions.cineverse.domain.repository.TvShowRepository
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

class TmdbTvShowRepository @Inject constructor(
    private val api: TmdbApiService
) : TvShowRepository {

    override suspend fun getTrendingTvShows(): Result<List<TvShow>> =
        safeApiCall { api.getTrendingTvShows().results.map { it.toDomain() } }

    override suspend fun getPopularTvShows(page: Int): Result<List<TvShow>> =
        safeApiCall { api.getPopularTvShows(page = page).results.map { it.toDomain() } }

    override suspend fun getTopRatedTvShows(page: Int): Result<List<TvShow>> =
        safeApiCall { api.getTopRatedTvShows(page = page).results.map { it.toDomain() } }

    override suspend fun getAiringTodayTvShows(page: Int): Result<List<TvShow>> =
        safeApiCall { api.getAiringTodayTvShows(page = page).results.map { it.toDomain() } }

    override suspend fun getOnTheAirTvShows(page: Int): Result<List<TvShow>> =
        safeApiCall { api.getOnTheAirTvShows(page = page).results.map { it.toDomain() } }

    override suspend fun getTvGenres(): Result<List<TvGenre>> =
        safeApiCall { api.getTvGenres().genres.map { TvGenre(id = it.id, name = it.name) } }

    override suspend fun discoverTvShowsByGenre(genreId: Int, page: Int): Result<List<TvShow>> =
        safeApiCall { api.discoverTvShowsByGenre(genreId = genreId, page = page).results.map { it.toDomain() } }

    override suspend fun searchTvShows(query: String, page: Int): Result<PagedResult<TvShow>> =
        safeApiCall {
            val response = api.searchTvShows(query = query, page = page)
            PagedResult(
                items = response.results.map { it.toDomain() },
                page = response.page,
                totalPages = response.totalPages,
                totalResults = response.totalResults
            )
        }

    override suspend fun getTvShowDetails(tvShowId: Int): Result<TvShowDetails> =
        safeApiCall { api.getTvShowDetails(tvShowId).toDetailsDomain() }

    override suspend fun getTvSeasonDetails(
        tvShowId: Int,
        seasonNumber: Int
    ): Result<TvSeasonDetails> =
        safeApiCall { api.getTvSeasonDetails(tvShowId, seasonNumber).toDomain() }

    override suspend fun getTvEpisodeDetails(
        tvShowId: Int,
        seasonNumber: Int,
        episodeNumber: Int
    ): Result<TvEpisodeDetails> = safeApiCall {
        api.getTvEpisodeDetails(tvShowId, seasonNumber, episodeNumber).toDetailsDomain()
    }

    private suspend fun <T> safeApiCall(request: suspend () -> T): Result<T> = try {
        Result.success(request())
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (exception: Exception) {
        Result.failure(exception)
    }
}
