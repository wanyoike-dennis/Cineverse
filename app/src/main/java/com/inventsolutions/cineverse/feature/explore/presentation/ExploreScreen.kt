package com.inventsolutions.cineverse.feature.explore.presentation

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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.inventsolutions.cineverse.domain.model.MovieDiscoveryFilters
import com.inventsolutions.cineverse.feature.home.presentation.components.MoviePosterCard
import java.util.Calendar

@Composable
fun ExploreScreen(
    onMovieClick: (Int) -> Unit,
    viewModel: ExploreViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val currentYear = remember { Calendar.getInstance().get(Calendar.YEAR) }

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding().padding(horizontal = 16.dp).padding(top = 18.dp)
    ) {
        Text("Explore", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterDropdown(
                label = "Genre",
                selected = state.selectedGenre?.name ?: "All",
                options = listOf("All") + state.genres.map { it.name },
                onSelected = { selected ->
                    viewModel.selectGenre(state.genres.firstOrNull { it.name == selected })
                }
            )
            FilterDropdown(
                label = "Year",
                selected = state.selectedYear?.toString() ?: "Any",
                options = listOf("Any") + (currentYear downTo 1970).map { it.toString() },
                onSelected = { viewModel.selectYear(it.toIntOrNull()) }
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterDropdown(
                label = "Rating",
                selected = state.minimumRating?.let { "${it.toInt()}+" } ?: "Any",
                options = listOf("Any", "5+", "6+", "7+", "8+"),
                onSelected = { viewModel.selectMinimumRating(it.removeSuffix("+").toDoubleOrNull()) }
            )
            FilterDropdown(
                label = "Sort",
                selected = sortLabel(state.sortBy),
                options = listOf("Popular", "Least popular", "Top rated", "Newest", "Oldest"),
                onSelected = { selected -> viewModel.selectSort(sortValue(selected)) }
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
            horizontalArrangement = Arrangement.End
        ) {
            androidx.compose.material3.TextButton(onClick = viewModel::clearFilters) { Text("Clear filters") }
        }

        if (state.genreError != null) {
            Text(state.genreError.orEmpty(), color = MaterialTheme.colorScheme.error)
            androidx.compose.material3.TextButton(onClick = viewModel::retryGenres) { Text("Retry genres") }
        }

        if (state.error != null && state.movies.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(state.error.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                androidx.compose.material3.TextButton(onClick = viewModel::retryMovies) { Text("Retry") }
            }
        }

        when {
            state.isLoading && state.movies.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            state.error != null && state.movies.isEmpty() -> Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text(state.error.orEmpty(), color = MaterialTheme.colorScheme.error)
                Button(onClick = viewModel::retryMovies) { Text("Try again") }
            }
            state.movies.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("No movies match these filters.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            else -> LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(state.movies, key = { it.id }) { movie ->
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                        MoviePosterCard(movie = movie, onClick = { onMovieClick(movie.id) })
                    }
                }
                if (state.isLoadingMore) item { Box(Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() } }
                else if (state.hasNextPage) item {
                    Box(Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
                        OutlinedButton(onClick = viewModel::loadMore) { Text("Load more") }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterDropdown(
    label: String,
    selected: String,
    options: List<String>,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }) {
            Text("$label: $selected")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        expanded = false
                        onSelected(option)
                    }
                )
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
