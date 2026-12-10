package com.inventsolutions.cineverse.feature.details.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.inventsolutions.cineverse.domain.model.Movie
import com.inventsolutions.cineverse.domain.model.MovieDetails\nimport com.inventsolutions.cineverse.domain.model.MovieCollectionState

@Composable
fun MovieDetailsScreen(onBack: () -> Unit, onMovieClick: (Int) -> Unit, viewModel: MovieDetailsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        when {
            state.isLoading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
            state.details != null -> DetailsContent(\n                details = state.details!!,\n                collection = state.collection,\n                onBack = onBack,\n                onMovieClick = onMovieClick,\n                onFavoriteClick = viewModel::toggleFavorite,\n                onWatchlistClick = viewModel::toggleWatchlist,\n                onWatchedClick = viewModel::toggleWatched,\n                onRatingChange = viewModel::setPersonalRating\n            )
            else -> Column(Modifier.align(Alignment.Center).padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(state.error ?: "Movie details are unavailable.", color = MaterialTheme.colorScheme.onSurface)
                Button(onClick = viewModel::retry) { Text("Try again") }
                TextButton(onClick = onBack) { Text("Go back") }
            }
        }
    }
}

@Composable
private fun DetailsContent(\n    details: MovieDetails,\n    collection: MovieCollectionState,\n    onBack: () -> Unit,\n    onMovieClick: (Int) -> Unit,\n    onFavoriteClick: () -> Unit,\n    onWatchlistClick: () -> Unit,\n    onWatchedClick: () -> Unit,\n    onRatingChange: (Int?) -> Unit\n) {
    val movie = details.movie
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 32.dp)) {
        item {
            Box(Modifier.fillMaxWidth().height(310.dp).background(MaterialTheme.colorScheme.surfaceVariant)) {
                val path = movie.backdropPath ?: movie.posterPath
                if (path != null) AsyncImage("https://image.tmdb.org/t/p/w1280$path", contentDescription = "Artwork for " + movie.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.58f)))
                TextButton(onClick = onBack, modifier = Modifier.align(Alignment.TopStart).statusBarsPadding().padding(start = 12.dp, top = 4.dp)) { Text("‹ Back", color = MaterialTheme.colorScheme.onSurface) }
                Column(Modifier.align(Alignment.BottomStart).padding(20.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(movie.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
                    if (details.tagline.isNotBlank()) Text(details.tagline, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    val runtime = details.runtimeMinutes?.let { (it / 60).toString() + "h " + (it % 60) + "m" } ?: "Runtime unavailable"
                    Text("★ %.1f  •  %s  •  %s".format(movie.voteAverage, movie.releaseDate?.take(4)?.ifBlank { "—" } ?: "—", runtime), color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
        item {
            Column(Modifier.padding(horizontal = 20.dp, vertical = 18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                if (details.genres.isNotEmpty()) Text(details.genres.joinToString("  •  ") { it.name }, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                Text("Your collection", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onFavoriteClick, modifier = Modifier.weight(1f)) {
                        Text(if (collection.isFavorite) "♥ Favorited" else "♡ Favorite")
                    }
                    OutlinedButton(onClick = onWatchlistClick, modifier = Modifier.weight(1f)) {
                        Text(if (collection.isWatchlisted) "✓ Watchlist" else "+ Watchlist")
                    }
                }
                OutlinedButton(onClick = onWatchedClick, modifier = Modifier.fillMaxWidth()) {
                    Text(if (collection.isWatched) "✓ Watched" else "Mark as watched")
                }
                Text("Your rating", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    (1..5).forEach { rating ->
                        TextButton(onClick = { onRatingChange(if (collection.personalRating == rating) null else rating) }) {
                            Text(
                                if (collection.personalRating != null && rating <= collection.personalRating) "★" else "☆",
                                color = if (collection.personalRating != null && rating <= collection.personalRating) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.headlineSmall
                            )
                        }
                    }
                    if (collection.personalRating != null) {
                        TextButton(onClick = { onRatingChange(null) }) { Text("Clear") }
                    }
                }
                Text("Overview", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(movie.overview.ifBlank { "No synopsis is available for this movie." }, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Movie information", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                InfoLine("Original title", details.originalTitle.ifBlank { movie.title })
                InfoLine("Status", details.status.ifBlank { "Not available" })
                InfoLine("Original language", movie.originalLanguage.uppercase().ifBlank { "Not available" })
                if (details.productionCountries.isNotEmpty()) InfoLine("Countries", details.productionCountries.joinToString())
                if (details.spokenLanguages.isNotEmpty()) InfoLine("Languages", details.spokenLanguages.joinToString())
                if (details.productionCompanies.isNotEmpty()) InfoLine("Production", details.productionCompanies.joinToString { it.name })
                if (details.budget > 0) InfoLine("Budget", "$" + "%,d".format(details.budget))
                if (details.revenue > 0) InfoLine("Revenue", "$" + "%,d".format(details.revenue))
            }
        }
        if (details.cast.isNotEmpty()) {
            item { SectionTitle("Top cast") }
            item {
                LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(details.cast.take(15), key = { it.id.toString() + it.character }) { person ->
                        Column(Modifier.width(112.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            AsyncImage(person.profilePath?.let { "https://image.tmdb.org/t/p/w185$it" }, contentDescription = person.name, modifier = Modifier.size(width = 112.dp, height = 140.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant), contentScale = ContentScale.Crop)
                            Text(person.name, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(person.character.ifBlank { "Cast" }, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
        val keyCrew = details.crew.filter { it.job in setOf("Director", "Writer", "Screenplay", "Producer") }.distinctBy { it.id to it.job }.take(8)
        if (keyCrew.isNotEmpty()) {
            item { SectionTitle("Key crew") }
            item { Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { keyCrew.forEach { InfoLine(it.job, it.name) } } }
        }
        if (details.trailers.isNotEmpty()) {
            item { SectionTitle("Trailers & videos") }
            item {
                val uriHandler = LocalUriHandler.current
                Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    details.trailers.take(5).forEach { video ->
                        OutlinedButton(onClick = { uriHandler.openUri("https://www.youtube.com/watch?v=" + video.key) }, modifier = Modifier.fillMaxWidth()) {
                            Text(video.name.ifBlank { "Watch trailer" }, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
        if (details.similarMovies.isNotEmpty()) {
            item { SectionTitle("Similar movies") }
            item { MovieRow(details.similarMovies, onMovieClick) }
        }
        if (details.recommendedMovies.isNotEmpty()) {
            item { SectionTitle("You may also like") }
            item { MovieRow(details.recommendedMovies, onMovieClick) }
        }
    }
}

@Composable
private fun MovieRow(movies: List<Movie>, onMovieClick: (Int) -> Unit) {
    LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(movies, key = { it.id }) { movie ->
            Column(
                modifier = Modifier.width(138.dp).clickable { onMovieClick(movie.id) },
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(
                    modifier = Modifier.width(138.dp).height(202.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    movie.posterPath?.let { path ->
                        AsyncImage(
                            model = "https://image.tmdb.org/t/p/w500" + path,
                            contentDescription = "Poster for " + movie.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                Text(movie.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text("★  " + "%.1f".format(movie.voteAverage), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
@Composable
private fun SectionTitle(title: String) {
    Text(title, modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 12.dp), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
}
@Composable
private fun InfoLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(label, modifier = Modifier.weight(0.8f), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        Text(value, modifier = Modifier.weight(1.2f), color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyMedium)
    }
}
