package com.inventsolutions.cineverse.feature.home.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.focus.focusGroup
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.inventsolutions.cineverse.core.designsystem.components.cineverseTvFocusable
import com.inventsolutions.cineverse.core.designsystem.components.DiscoveryMediaType
import com.inventsolutions.cineverse.core.designsystem.components.MediaTypeSelector
import com.inventsolutions.cineverse.core.designsystem.components.ShimmerPlaceholder
import com.inventsolutions.cineverse.domain.model.TvShow

@Composable
fun TvHomeScreen(
    onSwitchToMovies: () -> Unit,
    onTvShowClick: (Int) -> Unit,
    viewModel: TvHomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        if (state.isLoading && !state.hasAnyContent) {
            TvHomeLoading(onSwitchToMovies)
        } else if (!state.isLoading && !state.hasAnyContent) {
            Column(
                modifier = Modifier.fillMaxSize().padding(28.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                TvHomeTopBar(onSwitchToMovies)
                Column(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("TV discovery is unavailable right now.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(14.dp))
                    Button(onClick = viewModel::refresh) { Text("Try again") }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().focusGroup(),
                contentPadding = PaddingValues(top = 18.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(25.dp)
            ) {
                item { TvHomeTopBar(onSwitchToMovies) }
                state.featuredShow?.let { show ->
                    item { FeaturedTvShow(show) { onTvShowClick(show.id) } }
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        TvSectionHeading("Explore by genre")
                        LazyRow(
                            modifier = Modifier.focusGroup(),
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(state.genres, key = { it.id }) { genre ->
                                FilterChip(
                                    selected = state.selectedGenre?.id == genre.id,
                                    onClick = { viewModel.selectGenre(genre) },
                                    label = { Text(genre.name) },
                                    modifier = Modifier.cineverseTvFocusable()
                                )
                            }
                        }
                        state.errors["genres"]?.let { TvInlineError(it, viewModel::refresh) }
                    }
                }
                state.selectedGenre?.let { genre ->
                    item {
                        if (state.isLoadingGenre) TvSectionLoading("${genre.name} series")
                        else TvShowSection(
                            title = "${genre.name} series",
                            shows = state.genreShows,
                            error = state.errors["genre_results"],
                            onRetry = viewModel::retrySelectedGenre,
                            onTvShowClick = onTvShowClick
                        )
                    }
                }
                item {
                    TvShowSection(
                        title = "Trending today",
                        shows = state.trending,
                        error = state.errors["trending"],
                        onRetry = viewModel::refresh,
                        onTvShowClick = onTvShowClick
                    )
                }
                item {
                    TvShowSection(
                        title = "Popular TV shows",
                        shows = state.popular,
                        error = state.errors["popular"],
                        onRetry = viewModel::refresh,
                        onTvShowClick = onTvShowClick,
                        footer = {
                            if (state.canLoadMorePopular) {
                                Button(
                                    onClick = viewModel::loadMorePopular,
                                    enabled = !state.isLoadingMorePopular,
                                    modifier = Modifier.width(138.dp).height(202.dp),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    if (state.isLoadingMorePopular) CircularProgressIndicator()
                                    else Text("Load more")
                                }
                            }
                        }
                    )
                }
                item {
                    TvShowSection("Top rated", state.topRated, state.errors["top_rated"], viewModel::refresh, onTvShowClick)
                }
                item {
                    TvShowSection("Airing today", state.airingToday, state.errors["airing_today"], viewModel::refresh, onTvShowClick)
                }
                item {
                    TvShowSection("Currently on air", state.onTheAir, state.errors["on_the_air"], viewModel::refresh, onTvShowClick)
                }
            }
        }
    }
}

@Composable
private fun FeaturedTvShow(show: TvShow, onClick: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
            .height(230.dp).clip(RoundedCornerShape(22.dp)).clickable(onClick = onClick)
            .then(Modifier.cineverseTvFocusable())
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        AsyncImage(
            model = show.backdropPath?.let { "https://image.tmdb.org/t/p/w780$it" },
            contentDescription = "Backdrop for ${show.name}",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth()
                .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.72f))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text("FEATURED SERIES", style = MaterialTheme.typography.labelSmall,
                color = Color.White, fontWeight = FontWeight.Bold)
            Text(show.name, style = MaterialTheme.typography.headlineSmall,
                color = Color.White, fontWeight = FontWeight.Bold,
                maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text("★  ${"%.1f".format(show.voteAverage)}  •  ${show.firstAirDate?.take(4).orEmpty()}",
                style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.82f))
        }
    }
}

@Composable
private fun TvShowSection(
    title: String,
    shows: List<TvShow>,
    error: String?,
    onRetry: () -> Unit,
    onTvShowClick: (Int) -> Unit = {},
    footer: (@Composable () -> Unit)? = null
) {
    Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
        TvSectionHeading(title)
        when {
            shows.isNotEmpty() -> {
                LazyRow(
                    modifier = Modifier.focusGroup(),
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(shows, key = { it.id }) { show -> TvPosterCard(show) { onTvShowClick(show.id) } }
                    if (footer != null) item { footer() }
                }
                if (error != null) TvInlineError(error, onRetry)
            }
            error != null -> TvInlineError(error, onRetry)
            else -> Text("No TV shows available right now.",
                modifier = Modifier.padding(horizontal = 20.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun TvPosterCard(show: TvShow, onClick: () -> Unit) {
    Column(modifier = Modifier.width(138.dp).clickable(onClick = onClick).then(Modifier.cineverseTvFocusable()), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        AsyncImage(
            model = show.posterPath?.let { "https://image.tmdb.org/t/p/w342$it" },
            contentDescription = "Poster for ${show.name}",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(202.dp)
                .clip(RoundedCornerShape(13.dp)).background(MaterialTheme.colorScheme.surfaceVariant)
        )
        Text(show.name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold,
            maxLines = 2, overflow = TextOverflow.Ellipsis)
        Text("★  ${"%.1f".format(show.voteAverage)}  •  ${show.firstAirDate?.take(4).orEmpty()}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
    }
}

@Composable
private fun TvSectionHeading(title: String) {
    Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 20.dp))
}

@Composable
private fun TvInlineError(message: String, onRetry: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(message, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Button(onClick = onRetry) { Text("Retry") }
    }
}

@Composable
private fun TvSectionLoading(title: String) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TvSectionHeading(title)
        Row(modifier = Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(3) {
                ShimmerPlaceholder(Modifier.width(138.dp).height(202.dp))
            }
        }
    }
}

@Composable
private fun TvHomeLoading(onSwitchToMovies: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(top = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TvHomeTopBar(onSwitchToMovies)
        Spacer(Modifier.height(4.dp))
        ShimmerPlaceholder(Modifier.fillMaxWidth().padding(horizontal = 20.dp).height(220.dp), cornerRadius = 22.dp)
        ShimmerPlaceholder(Modifier.padding(start = 20.dp).width(150.dp).height(24.dp), cornerRadius = 8.dp)
        Row(modifier = Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(3) { ShimmerPlaceholder(Modifier.width(138.dp).height(202.dp)) }
        }
    }
}

@Composable
private fun TvHomeTopBar(onSwitchToMovies: () -> Unit) {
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
        MediaTypeSelector(selected = DiscoveryMediaType.TV_SHOWS,
            onSelected = { if (it == DiscoveryMediaType.MOVIES) onSwitchToMovies() },
            compact = true, modifier = Modifier.width(132.dp))
    }
}
