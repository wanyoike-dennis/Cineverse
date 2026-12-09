package com.inventsolutions.cineverse.domain.usecase

import com.inventsolutions.cineverse.domain.model.Movie
import com.inventsolutions.cineverse.domain.model.MovieGenre
import com.inventsolutions.cineverse.domain.repository.MovieRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject

data class HomeDiscoveryData(
    val trending: Result<List<Movie>>,
    val popular: Result<List<Movie>>,
    val topRated: Result<List<Movie>>,
    val nowPlaying: Result<List<Movie>>,
    val upcoming: Result<List<Movie>>,
    val genres: Result<List<MovieGenre>>
)

class GetHomeDiscoveryUseCase @Inject constructor(
    private val repository: MovieRepository
) {
    suspend operator fun invoke(): HomeDiscoveryData = coroutineScope {
        val trending = async { repository.getTrendingMovies() }
        val popular = async { repository.getPopularMovies() }
        val topRated = async { repository.getTopRatedMovies() }
        val nowPlaying = async { repository.getNowPlayingMovies() }
        val upcoming = async { repository.getUpcomingMovies() }
        val genres = async { repository.getMovieGenres() }

        HomeDiscoveryData(
            trending = trending.await(),
            popular = popular.await(),
            topRated = topRated.await(),
            nowPlaying = nowPlaying.await(),
            upcoming = upcoming.await(),
            genres = genres.await()
        )
    }
}
