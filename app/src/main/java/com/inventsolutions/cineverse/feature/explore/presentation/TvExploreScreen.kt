package com.inventsolutions.cineverse.feature.explore.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material.icons.outlined.BrokenImage
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.inventsolutions.cineverse.core.adaptive.DeviceFormFactor
import com.inventsolutions.cineverse.core.adaptive.rememberDeviceFormFactor
import com.inventsolutions.cineverse.core.designsystem.components.cineverseTvFocusable
import com.inventsolutions.cineverse.core.designsystem.components.DiscoveryMediaType
import com.inventsolutions.cineverse.core.designsystem.components.MediaTypeSelector
import com.inventsolutions.cineverse.domain.model.TvShow
import com.inventsolutions.cineverse.core.designsystem.components.ShimmerPlaceholder

@Composable
fun TvExploreScreen(
    onSwitchToMovies: () -> Unit,
    onTvShowClick: (Int) -> Unit,
    viewModel: TvExploreViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val gridMinPosterSize = when (rememberDeviceFormFactor()) {
        DeviceFormFactor.PHONE -> 112.dp
        DeviceFormFactor.TABLET -> 156.dp
        DeviceFormFactor.TV -> 184.dp
    }
    val selectedGenre = state.selectedGenre

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .statusBarsPadding().padding(horizontal = 18.dp).padding(top = 18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Explore TV Shows", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Find your next favourite series", style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            MediaTypeSelector(
                selected = DiscoveryMediaType.TV_SHOWS,
                onSelected = { if (it == DiscoveryMediaType.MOVIES) onSwitchToMovies() },
                compact = true,
                modifier = Modifier.width(132.dp)
            )
        }
        Spacer(Modifier.height(18.dp))
        TvGenreDropdown(
            selected = selectedGenre?.name ?: "All genres",
            genres = state.genres.map { it.name },
            onSelected = { name ->
                viewModel.selectGenre(state.genres.firstOrNull { it.name == name })
            }
        )
        state.genreError?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp))
            TextButton(onClick = viewModel::retryGenres) { Text("Retry genres") }
        }
        Spacer(Modifier.height(14.dp))
        when {
            state.isLoading && state.shows.isEmpty() -> TvExploreLoading(gridMinPosterSize)
            state.error != null && state.shows.isEmpty() -> Column(
                modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(state.error.orEmpty(), color = MaterialTheme.colorScheme.error)
                Button(onClick = viewModel::retryShows, modifier = Modifier.padding(top = 12.dp)) { Text("Try again") }
            }
            state.shows.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No TV shows found for this genre.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            else -> {
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(if (selectedGenre == null) "Popular TV shows" else selectedGenre.name,
                            style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${state.shows.size} shows loaded", style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (state.isLoadingMore) CircularProgressIndicator(modifier = Modifier.size(18.dp))
                }
                if (state.error != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                state.error.orEmpty(),
                                modifier = Modifier.weight(1f),
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            TextButton(onClick = viewModel::retryShows) { Text("Retry") }
                        }
                    }
                }
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = gridMinPosterSize),
                    modifier = Modifier.fillMaxSize().focusRestorer(),
                    contentPadding = PaddingValues(bottom = 28.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.shows, key = { it.id }) { show ->
                        Column(
                            modifier = Modifier.fillMaxWidth().clickable { onTvShowClick(show.id) }
                                .then(Modifier.cineverseTvFocusable()),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            val posterModel = show.posterPath?.takeIf { it.isNotBlank() }
                                ?.let { "https://image.tmdb.org/t/p/w342$it" }
                            var posterFailed by remember(posterModel) { mutableStateOf(posterModel == null) }
                            Box(
                                modifier = Modifier.fillMaxWidth().aspectRatio(0.68f)
                                    .clip(RoundedCornerShape(11.dp)).background(MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!posterFailed) {
                                    AsyncImage(
                                        model = posterModel,
                                        contentDescription = "Poster for ${show.name}",
                                        contentScale = ContentScale.Crop,
                                        onError = { posterFailed = true },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Icon(
                                        Icons.Outlined.BrokenImage,
                                        contentDescription = "Poster unavailable",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                            }
                            Text(show.name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold,
                                maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text("★  ${"%.1f".format(show.voteAverage)}  •  ${show.firstAirDate?.take(4).orEmpty()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                        }
                    }
                    if (state.isLoadingMore) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Box(Modifier.fillMaxWidth().padding(vertical = 18.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }
                    } else if (state.canLoadMore) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Box(Modifier.fillMaxWidth().padding(vertical = 14.dp), contentAlignment = Alignment.Center) {
                                TextButton(onClick = viewModel::loadMore) {
                                    Text(if (state.error != null) "Retry loading more" else "Load more TV shows")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TvGenreDropdown(
    selected: String,
    genres: List<String>,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Surface(
            shape = RoundedCornerShape(13.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth().clickable { expanded = true }
                .then(Modifier.cineverseTvFocusable())
        ) {
            Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Text("Genre", color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.width(12.dp))
                Text(selected, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("⌄", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(text = { Text("All genres") }, onClick = {
                expanded = false
                onSelected("All genres")
            })
            genres.forEach { genre ->
                DropdownMenuItem(text = { Text(genre) }, onClick = {
                    expanded = false
                    onSelected(genre)
                })
            }
        }
    }
}


@Composable
private fun TvExploreLoading(minPosterSize: androidx.compose.ui.unit.Dp) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ShimmerPlaceholder(Modifier.width(142.dp).height(19.dp), cornerRadius = 6.dp)
                ShimmerPlaceholder(Modifier.width(188.dp).height(12.dp), cornerRadius = 5.dp)
            }
            ShimmerPlaceholder(Modifier.size(34.dp), cornerRadius = 17.dp)
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = minPosterSize),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            userScrollEnabled = false
        ) {
            items(12) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    ShimmerPlaceholder(
                        modifier = Modifier.fillMaxWidth().aspectRatio(0.68f),
                        cornerRadius = 11.dp
                    )
                    ShimmerPlaceholder(
                        modifier = Modifier.fillMaxWidth(0.84f).height(12.dp),
                        cornerRadius = 5.dp
                    )
                    ShimmerPlaceholder(
                        modifier = Modifier.fillMaxWidth(0.58f).height(9.dp),
                        cornerRadius = 5.dp
                    )
                }
            }
        }
    }
}
