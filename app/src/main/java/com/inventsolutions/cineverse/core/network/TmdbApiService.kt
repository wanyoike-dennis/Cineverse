package com.inventsolutions.cineverse.core.network

import com.inventsolutions.cineverse.data.remote.dto.TmdbGenreListResponseDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbMovieDetailsDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbMovieListResponseDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbPersonDetailsDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbPersonSearchResponseDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbTvEpisodeDetailsDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbTvSeasonDetailsDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbTvShowDetailsDto
import com.inventsolutions.cineverse.data.remote.dto.TmdbTvShowListResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TmdbApiService {
    @GET("trending/movie/day")
    suspend fun getTrendingMovies(@Query("language") language: String = "en-US", @Query("page") page: Int = 1): TmdbMovieListResponseDto

    @GET("movie/popular")
    suspend fun getPopularMovies(@Query("language") language: String = "en-US", @Query("page") page: Int = 1): TmdbMovieListResponseDto

    @GET("movie/top_rated")
    suspend fun getTopRatedMovies(@Query("language") language: String = "en-US", @Query("page") page: Int = 1): TmdbMovieListResponseDto

    @GET("movie/upcoming")
    suspend fun getUpcomingMovies(@Query("language") language: String = "en-US", @Query("page") page: Int = 1): TmdbMovieListResponseDto

    @GET("movie/now_playing")
    suspend fun getNowPlayingMovies(@Query("language") language: String = "en-US", @Query("page") page: Int = 1): TmdbMovieListResponseDto

    @GET("genre/movie/list")
    suspend fun getMovieGenres(@Query("language") language: String = "en-US"): TmdbGenreListResponseDto

    @GET("discover/movie")
    suspend fun discoverMoviesByGenre(
        @Query("with_genres") genreId: Int,
        @Query("language") language: String = "en-US",
        @Query("page") page: Int = 1,
        @Query("sort_by") sortBy: String = "popularity.desc"
    ): TmdbMovieListResponseDto

    @GET("discover/movie")
    suspend fun discoverMovies(
        @Query("with_genres") genreId: Int?,
        @Query("primary_release_year") releaseYear: Int?,
        @Query("vote_average.gte") minimumRating: Double?,
        @Query("sort_by") sortBy: String,
        @Query("language") language: String = "en-US",
        @Query("page") page: Int = 1
    ): TmdbMovieListResponseDto

    @GET("search/movie")
    suspend fun searchMovies(
        @Query("query") query: String,
        @Query("include_adult") includeAdult: Boolean = false,
        @Query("language") language: String = "en-US",
        @Query("page") page: Int = 1
    ): TmdbMovieListResponseDto

    @GET("search/person")
    suspend fun searchPeople(
        @Query("query") query: String,
        @Query("include_adult") includeAdult: Boolean = false,
        @Query("language") language: String = "en-US",
        @Query("page") page: Int = 1
    ): TmdbPersonSearchResponseDto

    @GET("person/{person_id}")
    suspend fun getPersonDetails(
        @Path("person_id") personId: Int,
        @Query("language") language: String = "en-US",
        @Query("append_to_response") appendToResponse: String = "movie_credits"
    ): TmdbPersonDetailsDto

    @GET("trending/tv/day")
    suspend fun getTrendingTvShows(@Query("language") language: String = "en-US", @Query("page") page: Int = 1): TmdbTvShowListResponseDto

    @GET("tv/popular")
    suspend fun getPopularTvShows(@Query("language") language: String = "en-US", @Query("page") page: Int = 1): TmdbTvShowListResponseDto

    @GET("tv/top_rated")
    suspend fun getTopRatedTvShows(@Query("language") language: String = "en-US", @Query("page") page: Int = 1): TmdbTvShowListResponseDto

    @GET("tv/airing_today")
    suspend fun getAiringTodayTvShows(@Query("language") language: String = "en-US", @Query("page") page: Int = 1): TmdbTvShowListResponseDto

    @GET("tv/on_the_air")
    suspend fun getOnTheAirTvShows(@Query("language") language: String = "en-US", @Query("page") page: Int = 1): TmdbTvShowListResponseDto

    @GET("genre/tv/list")
    suspend fun getTvGenres(@Query("language") language: String = "en-US"): TmdbGenreListResponseDto

    @GET("discover/tv")
    suspend fun discoverTvShowsByGenre(
        @Query("with_genres") genreId: Int,
        @Query("language") language: String = "en-US",
        @Query("page") page: Int = 1,
        @Query("sort_by") sortBy: String = "popularity.desc"
    ): TmdbTvShowListResponseDto

    @GET("search/tv")
    suspend fun searchTvShows(
        @Query("query") query: String,
        @Query("language") language: String = "en-US",
        @Query("page") page: Int = 1
    ): TmdbTvShowListResponseDto

    @GET("tv/{series_id}")
    suspend fun getTvShowDetails(
        @Path("series_id") tvShowId: Int,
        @Query("language") language: String = "en-US",
        @Query("append_to_response") appendToResponse: String = "credits,videos,similar,recommendations"
    ): TmdbTvShowDetailsDto

    @GET("tv/{series_id}/season/{season_number}")
    suspend fun getTvSeasonDetails(
        @Path("series_id") tvShowId: Int,
        @Path("season_number") seasonNumber: Int,
        @Query("language") language: String = "en-US"
    ): TmdbTvSeasonDetailsDto

    @GET("tv/{series_id}/season/{season_number}/episode/{episode_number}")
    suspend fun getTvEpisodeDetails(
        @Path("series_id") tvShowId: Int,
        @Path("season_number") seasonNumber: Int,
        @Path("episode_number") episodeNumber: Int,
        @Query("language") language: String = "en-US"
    ): TmdbTvEpisodeDetailsDto

    @GET("movie/{movie_id}")
    suspend fun getMovieDetails(
        @Path("movie_id") movieId: Int,
        @Query("language") language: String = "en-US",
        @Query("append_to_response") appendToResponse: String = "credits,videos,similar,recommendations"
    ): TmdbMovieDetailsDto
}
