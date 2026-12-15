package com.inventsolutions.cineverse.feature.mylist.presentation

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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.inventsolutions.cineverse.domain.model.Movie
import com.inventsolutions.cineverse.domain.model.TvShow
import com.inventsolutions.cineverse.domain.model.TvShowProgress
import kotlin.math.roundToInt

@Composable
fun MyListScreen(
    onMovieClick: (Int) -> Unit,
    onTvShowClick: (Int) -> Unit,
    onExploreClick: () -> Unit,
    viewModel: MyListViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var movieToRemove by remember { mutableStateOf<Movie?>(null) }
    var tvShowToRemove by remember { mutableStateOf<TvShow?>(null) }

    Column(Modifier.fillMaxSize().statusBarsPadding().background(MaterialTheme.colorScheme.background)) {
        Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 8.dp)) {
            Text("My List", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Your movies and TV shows, all in one place.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        PrimaryTabRow(
            selectedTabIndex = state.selectedTab.ordinal,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            MyListTab.entries.forEach { tab ->
                Tab(selected = state.selectedTab == tab, onClick = { viewModel.selectTab(tab) }, text = { Text(tab.label) })
            }
        }

        if (state.visibleMovies.isEmpty() && state.visibleTvShows.isEmpty()) {
            val (icon, title, message) = when (state.selectedTab) {
                MyListTab.WATCHLIST -> Triple(Icons.Outlined.BookmarkBorder, "Your watchlist is empty", "Save movies and TV shows to find them here.")
                MyListTab.FAVORITES -> Triple(Icons.Outlined.FavoriteBorder, "No favorites yet", "Add movies and TV shows you love to find them here.")
                MyListTab.WATCHED -> Triple(Icons.Filled.Visibility, "Nothing watched yet", "Mark movies and TV shows as watched and they will appear here.")
            }
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(tween(180)) + expandVertically(tween(220)),
                exit = fadeOut(tween(120)) + shrinkVertically(tween(160))
            ) {
                EmptyCollectionState(icon, title, message, state.selectedTab == MyListTab.WATCHLIST, onExploreClick) {
                    viewModel.selectTab(MyListTab.WATCHLIST)
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 148.dp),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                items(state.visibleMovies, key = { "movie-${it.id}" }) { movie ->
                    Box(modifier = Modifier.animateItem(fadeInSpec = tween(180), fadeOutSpec = tween(120))) {
                    MyListMovieCard(movie, onClick = { onMovieClick(movie.id) }, onRemove = { movieToRemove = movie })
                    }
                }
                items(state.visibleTvShows, key = { "tv-${it.id}" }) { show ->
                    Box(modifier = Modifier.animateItem(fadeInSpec = tween(180), fadeOutSpec = tween(120))) {
                    MyListTvShowCard(
                        show = show,
                        progress = state.tvShowProgress[show.id],
                        onClick = { onTvShowClick(show.id) },
                        onRemove = { tvShowToRemove = show }
                    )
                    }
                }
            }
        }
    }

    movieToRemove?.let { movie ->
        AlertDialog(
            onDismissRequest = { movieToRemove = null },
            title = { Text("Remove from ${state.selectedTab.label.lowercase()}?") },
            text = { Text("${movie.title} will be removed from this collection.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.removeMovie(movie.id)
                    movieToRemove = null
                }) { Text("Remove") }
            },
            dismissButton = { TextButton(onClick = { movieToRemove = null }) { Text("Cancel") } }
        )
    }

    tvShowToRemove?.let { show ->
        AlertDialog(
            onDismissRequest = { tvShowToRemove = null },
            title = { Text("Remove from ${state.selectedTab.label.lowercase()}?") },
            text = { Text("${show.name} will be removed from this collection.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.removeTvShow(show.id)
                    tvShowToRemove = null
                }) { Text("Remove") }
            },
            dismissButton = { TextButton(onClick = { tvShowToRemove = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun EmptyCollectionState(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    message: String,
    showExploreAction: Boolean,
    onExploreClick: () -> Unit,
    onViewWatchlist: () -> Unit
) {
    Box(Modifier.fillMaxSize().padding(28.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (showExploreAction) {
                Button(onClick = onExploreClick) { Text("Explore") }
            } else {
                Button(onClick = onViewWatchlist) { Text("View watchlist") }
            }
        }
    }
}

@Composable
private fun MyListMovieCard(movie: Movie, onClick: () -> Unit, onRemove: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column {
            AsyncImage(
                model = movie.posterPath?.let { "https://image.tmdb.org/t/p/w500$it" },
                contentDescription = "Poster for ${movie.title}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().aspectRatio(0.68f).clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            )
            Column(Modifier.padding(horizontal = 11.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("MOVIE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Text(movie.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    "${movie.releaseDate?.take(4)?.ifBlank { "Year unknown" } ?: "Year unknown"}  •  ★ ${"%.1f".format(movie.voteAverage)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Box(Modifier.fillMaxWidth().height(36.dp))
                TextButton(onClick = onRemove, contentPadding = PaddingValues(0.dp)) {
                    Text("Remove", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun MyListTvShowCard(show: TvShow, progress: TvShowProgress?, onClick: () -> Unit, onRemove: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column {
            AsyncImage(
                model = show.posterPath?.let { "https://image.tmdb.org/t/p/w500$it" },
                contentDescription = "Poster for ${show.name}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().aspectRatio(0.68f).clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            )
            Column(Modifier.padding(horizontal = 11.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("TV SHOW", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Text(show.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    "${show.firstAirDate?.take(4)?.ifBlank { "Year unknown" } ?: "Year unknown"}  •  ★ ${"%.1f".format(show.voteAverage)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Box(
                    modifier = Modifier.fillMaxWidth().height(36.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (progress != null && progress.totalEpisodes > 0) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "${progress.watchedEpisodes} of ${progress.totalEpisodes} episodes",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "${(progress.progressFraction * 100).roundToInt()}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            LinearProgressIndicator(
                                progress = progress.progressFraction,
                                modifier = Modifier.fillMaxWidth().height(3.dp),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surface
                            )
                        }
                    } else if (progress != null && progress.watchedEpisodes > 0) {
                        Text(
                            "${progress.watchedEpisodes} episodes watched",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                TextButton(onClick = onRemove, contentPadding = PaddingValues(0.dp)) {
                    Text("Remove", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
