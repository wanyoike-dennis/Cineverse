package com.inventsolutions.cineverse.domain.repository

import com.inventsolutions.cineverse.domain.model.PagedResult
import com.inventsolutions.cineverse.domain.model.TvGenre
import com.inventsolutions.cineverse.domain.model.TvEpisodeDetails
import com.inventsolutions.cineverse.domain.model.TvSeasonDetails
import com.inventsolutions.cineverse.domain.model.TvShow
import com.inventsolutions.cineverse.domain.model.TvShowDetails

interface TvShowRepository {
    suspend fun getTrendingTvShows(): Result<List<TvShow>>
    suspend fun getPopularTvShows(page: Int = 1): Result<List<TvShow>>
    suspend fun getTopRatedTvShows(page: Int = 1): Result<List<TvShow>>
    suspend fun getAiringTodayTvShows(page: Int = 1): Result<List<TvShow>>
    suspend fun getOnTheAirTvShows(page: Int = 1): Result<List<TvShow>>
    suspend fun getTvGenres(): Result<List<TvGenre>>
    suspend fun discoverTvShowsByGenre(genreId: Int, page: Int = 1): Result<List<TvShow>>
    suspend fun searchTvShows(query: String, page: Int = 1): Result<PagedResult<TvShow>>
    suspend fun getTvShowDetails(tvShowId: Int): Result<TvShowDetails>
    suspend fun getTvSeasonDetails(tvShowId: Int, seasonNumber: Int): Result<TvSeasonDetails>
    suspend fun getTvEpisodeDetails(tvShowId: Int, seasonNumber: Int, episodeNumber: Int): Result<TvEpisodeDetails>
}
