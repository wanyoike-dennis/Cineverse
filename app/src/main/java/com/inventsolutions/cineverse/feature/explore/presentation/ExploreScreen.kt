package com.inventsolutions.cineverse.feature.explore.presentation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Tune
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.inventsolutions.cineverse.core.adaptive.DeviceFormFactor
import com.inventsolutions.cineverse.core.adaptive.rememberDeviceFormFactor
import com.inventsolutions.cineverse.core.designsystem.components.cineverseTvFocusable
import com.inventsolutions.cineverse.domain.model.MovieDiscoveryFilters
import com.inventsolutions.cineverse.core.designsystem.components.DiscoveryMediaType
import com.inventsolutions.cineverse.core.designsystem.components.MediaTypeSelector
import com.inventsolutions.cineverse.core.designsystem.components.ShimmerPlaceholder
import java.util.Calendar

@Composable
fun ExploreScreen(
    onMovieClick: (Int) -> Unit,
    onTvShowClick: (Int) -> Unit = {},
    viewModel: ExploreViewModel = hiltViewModel()
) {
    var selectedMedia by rememberSaveable { mutableStateOf(DiscoveryMediaType.MOVIES) }
    when (selectedMedia) {
        DiscoveryMediaType.MOVIES -> MovieExploreScreen(
            onMovieClick = onMovieClick,
            viewModel = viewModel,
            onSwitchToTv = { selectedMedia = DiscoveryMediaType.TV_SHOWS }
        )
        DiscoveryMediaType.TV_SHOWS -> TvExploreScreen(
            onSwitchToMovies = { selectedMedia = DiscoveryMediaType.MOVIES },
            onTvShowClick = onTvShowClick
        )
    }
}

@Composable
private fun MovieExploreScreen(
    onMovieClick: (Int) -> Unit,
    viewModel: ExploreViewModel,
    onSwitchToTv: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val gridMinPosterSize = when (rememberDeviceFormFactor()) {
        DeviceFormFactor.PHONE -> 112.dp
        DeviceFormFactor.TABLET -> 176.dp
        DeviceFormFactor.TV -> 184.dp
    }
    val currentYear = remember { Calendar.getInstance().get(Calendar.YEAR) }
    val hasActiveFilters = state.selectedGenre != null ||
        state.selectedYear != null ||
        state.minimumRating != null ||
        state.sortBy != MovieDiscoveryFilters.SORT_POPULARITY_DESC

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .widthIn(max = 1440.dp)
            .wrapContentWidth(Alignment.CenterHorizontally)
            .padding(horizontal = 24.dp)
            .padding(top = 22.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Explore",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Find films worth your time",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            MediaTypeSelector(
                selected = DiscoveryMediaType.MOVIES,
                onSelected = { if (it == DiscoveryMediaType.TV_SHOWS) onSwitchToTv() },
                compact = true,
                modifier = Modifier.width(132.dp)
            )
        }

        Spacer(Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Outlined.Tune,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(19.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                "Refine your discovery",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.weight(1f))
            if (hasActiveFilters) {
                TextButton(
                    onClick = viewModel::clearFilters,
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                ) {
                    Icon(
                        Icons.Outlined.RestartAlt,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Reset", color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        Spacer(Modifier.height(9.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterDropdown(
                label = "Genre",
                selected = state.selectedGenre?.name ?: "All",
                options = listOf("All genres") + state.genres.map { it.name },
                onSelected = { selected ->
                    viewModel.selectGenre(state.genres.firstOrNull { it.name == selected })
                },
                compact = true,
                modifier = Modifier.weight(1.15f)
            )
            FilterDropdown(
                label = "Year",
                selected = state.selectedYear?.toString() ?: "Any",
                options = listOf("Any year") + (currentYear downTo 1970).map { it.toString() },
                onSelected = { viewModel.selectYear(it.toIntOrNull()) },
                compact = true,
                modifier = Modifier.weight(0.85f)
            )
            FilterDropdown(
                label = "Rating",
                selected = state.minimumRating?.let { "${it.toInt()}+" } ?: "Any",
                options = listOf("Any rating", "5+ stars", "6+ stars", "7+ stars", "8+ stars"),
                onSelected = {
                    viewModel.selectMinimumRating(
                        it.substringBefore(" ").removeSuffix("+").toDoubleOrNull()
                    )
                },
                compact = true,
                modifier = Modifier.weight(0.9f)
            )
            FilterDropdown(
                label = "Sort",
                selected = sortLabel(state.sortBy),
                options = listOf("Popular", "Least popular", "Top rated", "Newest", "Oldest"),
                onSelected = { viewModel.selectSort(sortValue(it)) },
                compact = true,
                modifier = Modifier.weight(1.1f)
            )
        }

        Spacer(Modifier.height(12.dp))

        if (state.genreError != null) {
            Spacer(Modifier.height(8.dp))
            InlineNotice(
                message = state.genreError.orEmpty(),
                action = "Retry",
                onAction = viewModel::retryGenres
            )
        }

        Spacer(Modifier.height(15.dp))

        when {
            state.isLoading && state.movies.isEmpty() -> ExploreLoading(gridMinPosterSize)

            state.error != null && state.movies.isEmpty() -> ExploreError(
                message = state.error.orEmpty(),
                onRetry = viewModel::retryMovies
            )

            state.movies.isEmpty() -> ExploreEmpty()

            else -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            "Discover movies",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "${state.totalResults} titles to explore",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 2.dp
                        )
                    }
                }

                if (state.error != null) {
                    InlineNotice(
                        message = state.error.orEmpty(),
                        action = "Retry",
                        onAction = viewModel::retryMovies
                    )
                    Spacer(Modifier.height(8.dp))
                }

                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = gridMinPosterSize),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 28.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.movies, key = { it.id }) { movie ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItem(fadeInSpec = tween(180), fadeOutSpec = tween(120)),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            ExploreMovieCard(movie = movie, onClick = { onMovieClick(movie.id) })
                        }
                    }
                    if (state.isLoadingMore) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.dp
                                )
                            }
                        }
                    } else if (state.hasNextPage) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp, bottom = 20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                TextButton(
                                    onClick = viewModel::loadMore,
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        "Load more movies",
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Icon(
                                        imageVector = Icons.Outlined.KeyboardArrowDown,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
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
private fun ExploreMovieCard(
    movie: com.inventsolutions.cineverse.domain.model.Movie,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick)
            .then(Modifier.cineverseTvFocusable()),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        val posterModel = movie.posterPath?.takeIf { it.isNotBlank() }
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
                    contentDescription = "Poster for ${movie.title}",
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
        Text(
            movie.title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            "★  ${"%.1f".format(movie.voteAverage)}  •  ${movie.releaseDate?.take(4).orEmpty()}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun FilterDropdown(
    label: String,
    selected: String,
    options: List<String>,
    onSelected: (String) -> Unit,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    var expanded by remember { mutableStateOf(false) }
    val isFiltered = selected != "All genres" &&
        selected != "Any year" &&
        selected != "Any rating" &&
        selected != "Popular"

    Box(modifier = modifier) {
        Surface(
            color = if (isFiltered) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(13.dp),
            modifier = Modifier
                .clip(RoundedCornerShape(13.dp))
                .clickable { expanded = true }
                .then(Modifier.cineverseTvFocusable())
        ) {
            Row(
                modifier = Modifier.padding(horizontal = if (compact) 7.dp else 12.dp, vertical = if (compact) 9.dp else 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (leadingIcon != null) {
                    Icon(
                        leadingIcon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(7.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                    Text(
                        selected,
                        style = if (compact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge,
                        color = if (isFiltered) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    Icons.Outlined.ExpandMore,
                    contentDescription = "Choose $label",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(if (compact) 15.dp else 18.dp)
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            option,
                            fontWeight = if (option == selected) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    trailingIcon = if (option == selected) {
                        {
                            Icon(
                                Icons.Outlined.Check,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    } else null,
                    onClick = {
                        expanded = false
                        onSelected(option)
                    }
                )
            }
        }
    }
}

@Composable
private fun ExploreLoading(minPosterSize: androidx.compose.ui.unit.Dp) {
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

@Composable
private fun ExploreEmpty() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 28.dp)
        ) {
            Icon(
                Icons.Outlined.Movie,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(42.dp)
            )
            Spacer(Modifier.height(14.dp))
            Text(
                "No movies found",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Try adjusting your filters to discover more titles.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun ExploreError(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(message, color = MaterialTheme.colorScheme.error)
        Spacer(Modifier.height(12.dp))
        Button(onClick = onRetry, shape = RoundedCornerShape(12.dp)) {
            Text("Try again")
        }
    }
}

@Composable
private fun InlineNotice(
    message: String,
    action: String,
    onAction: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                message,
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            TextButton(onClick = onAction) {
                Text(action, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

private fun sortLabel(sortBy: String): String = when (sortBy) {
    MovieDiscoveryFilters.SORT_POPULARITY_ASC -> "Least popular"
    MovieDiscoveryFilters.SORT_RATING_DESC -> "Top rated"
    MovieDiscoveryFilters.SORT_RELEASE_DATE_DESC -> "Newest"
    MovieDiscoveryFilters.SORT_RELEASE_DATE_ASC -> "Oldest"
    else -> "Popular"
}

private fun sortValue(label: String): String = when (label) {
    "Least popular" -> MovieDiscoveryFilters.SORT_POPULARITY_ASC
    "Top rated" -> MovieDiscoveryFilters.SORT_RATING_DESC
    "Newest" -> MovieDiscoveryFilters.SORT_RELEASE_DATE_DESC
    "Oldest" -> MovieDiscoveryFilters.SORT_RELEASE_DATE_ASC
    else -> MovieDiscoveryFilters.SORT_POPULARITY_DESC
}
