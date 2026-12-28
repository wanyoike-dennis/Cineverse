package com.inventsolutions.cineverse.feature.home.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.inventsolutions.cineverse.domain.model.Movie
import com.inventsolutions.cineverse.domain.model.MovieGenre
import com.inventsolutions.cineverse.core.designsystem.components.ShimmerPlaceholder
import com.inventsolutions.cineverse.core.designsystem.components.DiscoveryMediaType
import com.inventsolutions.cineverse.core.designsystem.components.MediaTypeSelector
import com.inventsolutions.cineverse.feature.home.presentation.components.FeaturedMovieCard
import com.inventsolutions.cineverse.feature.home.presentation.components.MoviePosterCard

@Composable
fun HomeScreen(
    onMovieClick: (Int) -> Unit = {},
    onTvShowClick: (Int) -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    var selectedMedia by rememberSaveable { mutableStateOf(DiscoveryMediaType.MOVIES) }
    when (selectedMedia) {
        DiscoveryMediaType.MOVIES -> MovieHomeScreen(
            onMovieClick = onMovieClick,
            viewModel = viewModel,
            onSwitchToTv = { selectedMedia = DiscoveryMediaType.TV_SHOWS }
        )
        DiscoveryMediaType.TV_SHOWS -> TvHomeScreen(
            onSwitchToMovies = { selectedMedia = DiscoveryMediaType.MOVIES },
            onTvShowClick = onTvShowClick
        )
    }
}

@Composable
private fun MovieHomeScreen(
    onMovieClick: (Int) -> Unit,
    viewModel: HomeViewModel,
    onSwitchToTv: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        AnimatedVisibility(
            visible = state.isLoading && !state.hasAnyContent,
            enter = fadeIn(tween(180)) + expandVertically(tween(220)),
            exit = fadeOut(tween(120)) + shrinkVertically(tween(160))
        ) {
            HomeLoadingState(onSwitchToTv)
        }

        AnimatedVisibility(
            visible = !state.isLoading && !state.hasAnyContent,
            enter = fadeIn(tween(180)) + expandVertically(tween(220)),
            exit = fadeOut(tween(120)) + shrinkVertically(tween(160))
        ) {
            EmptyHomeState(
                message = state.errors.values.firstOrNull()
                    ?: "There are no movies to show right now.",
                onRetry = viewModel::refresh,
                onSwitchToTv = onSwitchToTv
            )
        }

        AnimatedVisibility(
            visible = state.hasAnyContent,
            enter = fadeIn(tween(220)),
            exit = fadeOut(tween(120))
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize()
                    .widthIn(max = 1440.dp)
                    .wrapContentWidth(Alignment.CenterHorizontally),
                contentPadding = PaddingValues(top = 22.dp, bottom = 40.dp),
                verticalArrangement = Arrangement.spacedBy(26.dp)
            ) {
                item {
                    HomeTopBar(
                        selected = DiscoveryMediaType.MOVIES,
                        onSelected = { if (it == DiscoveryMediaType.TV_SHOWS) onSwitchToTv() }
                    )
                }

                state.featuredMovie?.let { movie ->
                    item { FeaturedMovieCard(movie, onClick = { onMovieClick(movie.id) }) }
                }

                item {
                    GenreDiscoverySection(
                        genres = state.genres,
                        selectedGenreId = state.selectedGenre?.id,
                        error = state.errors["genres"],
                        onSelect = viewModel::selectGenre,
                        onRetry = viewModel::refresh
                    )
                }

                item {
                    if (state.isLoadingRecommendations && state.recommendations.isEmpty()) {
                        SectionLoading(title = if (state.hasPreferenceHistory) "Picked for You" else "Popular picks")
                    } else {
                        MovieSection(
                            title = if (state.hasPreferenceHistory) "Picked for You" else "Popular picks",
                            movies = state.recommendations,
                            error = state.recommendationError,
                            onRetry = viewModel::retryRecommendations,
                            onMovieClick = onMovieClick
                        )
                    }
                }

                state.selectedGenre?.let { genre ->
                    item {
                        if (state.isLoadingGenre) {
                            SectionLoading(title = "${genre.name} movies")
                        } else {
                            MovieSection(
                                title = "${genre.name} movies",
                                movies = state.genreMovies,
                                error = state.errors["genre_results"],
                                onRetry = viewModel::retrySelectedGenre,
                                onMovieClick = onMovieClick
                            )
                        }
                    }
                }

                item {
                    MovieSection(
                        title = "Trending today",
                        movies = state.trending,
                        error = state.errors["trending"],
                        onRetry = viewModel::refresh,
                        onMovieClick = onMovieClick
                    )
                }

                item {
                    MovieSection(
                        title = "Popular movies",
                        movies = state.popular,
                        error = state.errors["popular"],
                        onRetry = viewModel::retryPopular,
                        onMovieClick = onMovieClick,
                        footer = {
                            if (state.canLoadMorePopular) {
                                Button(
                                    onClick = viewModel::loadMorePopular,
                                    enabled = !state.isLoadingMorePopular,
                                    modifier = Modifier
                                        .width(138.dp)
                                        .height(202.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(12.dp)
                                ) {
                                    if (state.isLoadingMorePopular) {
                                        CircularProgressIndicator()
                                    } else {
                                        Text("Load more")
                                    }
                                }
                            }
                        }
                    )
                }

                item {
                    MovieSection(
                        title = "Top rated",
                        movies = state.topRated,
                        error = state.errors["top_rated"],
                        onRetry = viewModel::refresh,
                        onMovieClick = onMovieClick
                    )
                }

                item {
                    MovieSection(
                        title = "Now playing",
                        movies = state.nowPlaying,
                        error = state.errors["now_playing"],
                        onRetry = viewModel::refresh,
                        onMovieClick = onMovieClick
                    )
                }

                item {
                    MovieSection(
                        title = "Coming soon",
                        movies = state.upcoming,
                        error = state.errors["upcoming"],
                        onRetry = viewModel::refresh,
                        onMovieClick = onMovieClick
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeTopBar(
    selected: DiscoveryMediaType,
    onSelected: (DiscoveryMediaType) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("CINEVERSE", style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary, maxLines = 1)
            Text("Discover your next favourite", style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        MediaTypeSelector(selected = selected, onSelected = onSelected, compact = true,
            modifier = Modifier.width(132.dp))
    }
}

@Composable
private fun GenreDiscoverySection(
    genres: List<MovieGenre>,
    selectedGenreId: Int?,
    error: String?,
    onSelect: (MovieGenre) -> Unit,
    onRetry: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeading(title = "Explore by genre")
        when {
            error != null && genres.isEmpty() -> SectionError(error, onRetry)
            genres.isEmpty() -> Text(
                text = "Genres are not available right now.",
                modifier = Modifier.padding(horizontal = 20.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            else -> LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(genres, key = { it.id }) { genre ->
                    FilterChip(
                        selected = selectedGenreId == genre.id,
                        onClick = { onSelect(genre) },
                        label = { Text(genre.name) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MovieSection(
    title: String,
    movies: List<Movie>,
    error: String?,
    onRetry: () -> Unit,
    onMovieClick: (Int) -> Unit = {},
    footer: (@Composable () -> Unit)? = null
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeading(title)
        when {
            movies.isNotEmpty() -> {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(movies, key = { it.id }) { movie ->
                        MoviePosterCard(movie = movie, onClick = { onMovieClick(movie.id) })
                    }
                    if (footer != null) {
                        item { footer() }
                    }
                }
                if (error != null) {
                    SectionError(error, onRetry)
                }
            }
            error != null -> SectionError(error, onRetry)
            else -> Text(
                text = "No movies available right now.",
                modifier = Modifier.padding(horizontal = 20.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SectionHeading(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 20.dp)
    )
}

@Composable
private fun SectionError(message: String, onRetry: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = message,
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Button(onClick = onRetry) {
            Text("Retry")
        }
    }
}

@Composable
private fun SectionLoading(title: String) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeading(title)
        Row(
            modifier = Modifier.padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            repeat(3) {
                ShimmerPlaceholder(
                    modifier = Modifier
                        .width(138.dp)
                        .height(202.dp)
                )
            }
        }
    }
}

@Composable
private fun HomeLoadingState(onSwitchToTv: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        HomeTopBar(
            selected = DiscoveryMediaType.MOVIES,
            onSelected = { if (it == DiscoveryMediaType.TV_SHOWS) onSwitchToTv() }
        )
        Spacer(Modifier.height(8.dp))
        ShimmerPlaceholder(
            modifier = Modifier
                .width(160.dp)
                .height(30.dp),
            cornerRadius = 8.dp
        )
        ShimmerPlaceholder(
            modifier = Modifier
                .width(250.dp)
                .height(14.dp),
            cornerRadius = 6.dp
        )
        ShimmerPlaceholder(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp),
            cornerRadius = 22.dp
        )
        ShimmerPlaceholder(
            modifier = Modifier
                .width(150.dp)
                .height(24.dp),
            cornerRadius = 8.dp
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(4) {
                ShimmerPlaceholder(
                    modifier = Modifier
                        .width(76.dp)
                        .height(34.dp),
                    cornerRadius = 18.dp
                )
            }
        }
        ShimmerPlaceholder(
            modifier = Modifier
                .width(140.dp)
                .height(24.dp),
            cornerRadius = 8.dp
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(3) {
                ShimmerPlaceholder(
                    modifier = Modifier
                        .width(138.dp)
                        .height(202.dp)
                )
            }
        }
    }
}

@Composable
private fun EmptyHomeState(
    message: String,
    onRetry: () -> Unit,
    onSwitchToTv: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HomeTopBar(
            selected = DiscoveryMediaType.MOVIES,
            onSelected = { if (it == DiscoveryMediaType.TV_SHOWS) onSwitchToTv() }
        )
        Spacer(Modifier.height(20.dp))
        Text(
            text = "Your discovery feed is taking a break",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = message,
            modifier = Modifier.padding(top = 10.dp, bottom = 20.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Button(onClick = onRetry) {
            Text("Try again")
        }
    }
}
