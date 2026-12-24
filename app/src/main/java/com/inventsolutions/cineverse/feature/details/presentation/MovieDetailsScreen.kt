package com.inventsolutions.cineverse.feature.details.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.inventsolutions.cineverse.domain.model.Movie
import com.inventsolutions.cineverse.domain.model.MovieDetails
import com.inventsolutions.cineverse.domain.model.MovieCollectionState
import com.inventsolutions.cineverse.core.designsystem.components.ShimmerPlaceholder

@Composable
fun MovieDetailsScreen(
    onBack: () -> Unit,
    onMovieClick: (Int) -> Unit,
    onTrailerClick: (String, String) -> Unit,
    onPlayMovie: (Int, String) -> Unit,
    viewModel: MovieDetailsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Box(
        modifier = Modifier.fillMaxSize().background(Color(0xFF09090B)),
        contentAlignment = Alignment.Center
    ) {
        when {
            state.isLoading -> MovieDetailsLoadingState()
            state.details != null -> DetailsContent(
                details = state.details!!,
                collection = state.collection,
                onBack = onBack,
                onMovieClick = onMovieClick,
                onTrailerClick = onTrailerClick,
                onPlayMovie = onPlayMovie,
                onFavoriteClick = viewModel::toggleFavorite,
                onWatchlistClick = viewModel::toggleWatchlist,
                onWatchedClick = viewModel::toggleWatched,
                onRatingChange = viewModel::setPersonalRating
            )
            else -> Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(36.dp))
                Text(state.error ?: "Movie details are unavailable.", color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyLarge)
                Button(onClick = viewModel::retry) { Text("Try again") }
                TextButton(onClick = onBack) { Text("Go back") }
            }
        }
    }
}

@Composable
private fun MovieDetailsLoadingState() {
    LazyColumn(
        modifier = Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 40.dp)
    ) {
        item {
            Box(
                modifier = Modifier.fillMaxWidth()
                    .height(470.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                ShimmerPlaceholder(
                    modifier = Modifier.fillMaxSize(),
                    cornerRadius = 0.dp
                )
                ShimmerPlaceholder(
                    modifier = Modifier.align(Alignment.TopStart)
                        .padding(start = 18.dp, top = 18.dp)
                        .size(44.dp),
                    cornerRadius = 22.dp
                )
                Row(
                    modifier = Modifier.align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(17.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    ShimmerPlaceholder(
                        modifier = Modifier.width(116.dp).height(172.dp),
                        cornerRadius = 16.dp
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ShimmerPlaceholder(Modifier.fillMaxWidth(0.92f).height(27.dp), 8.dp)
                        ShimmerPlaceholder(Modifier.fillMaxWidth(0.68f).height(15.dp), 7.dp)
                        ShimmerPlaceholder(Modifier.fillMaxWidth(0.48f).height(14.dp), 7.dp)
                        ShimmerPlaceholder(Modifier.width(142.dp).height(42.dp), 12.dp)
                    }
                }
            }
        }
        item {
            Column(
                modifier = Modifier.fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(26.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
                    ShimmerPlaceholder(Modifier.width(92.dp).height(12.dp), 6.dp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        repeat(3) {
                            ShimmerPlaceholder(Modifier.width(76.dp).height(32.dp), 16.dp)
                        }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ShimmerPlaceholder(Modifier.width(132.dp).height(12.dp), 6.dp)
                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        repeat(3) {
                            ShimmerPlaceholder(
                                Modifier.weight(1f).height(76.dp),
                                16.dp
                            )
                        }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ShimmerPlaceholder(Modifier.width(104.dp).height(12.dp), 6.dp)
                    repeat(3) { index ->
                        ShimmerPlaceholder(
                            Modifier.fillMaxWidth(if (index == 2) 0.72f else 1f).height(15.dp),
                            7.dp
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ShimmerPlaceholder(Modifier.width(86.dp).height(12.dp), 6.dp)
                    ShimmerPlaceholder(Modifier.fillMaxWidth(0.55f).height(21.dp), 8.dp)
                    LazyRow(
                        contentPadding = PaddingValues(end = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(13.dp)
                    ) {
                        items(4) {
                            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                ShimmerPlaceholder(
                                    Modifier.width(116.dp).height(146.dp),
                                    15.dp
                                )
                                ShimmerPlaceholder(Modifier.width(94.dp).height(12.dp), 6.dp)
                                ShimmerPlaceholder(Modifier.width(72.dp).height(10.dp), 6.dp)
                            }
                        }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ShimmerPlaceholder(Modifier.width(112.dp).height(12.dp), 6.dp)
                    ShimmerPlaceholder(Modifier.fillMaxWidth(0.7f).height(21.dp), 8.dp)
                    repeat(2) {
                        ShimmerPlaceholder(Modifier.fillMaxWidth().height(48.dp), 12.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailsContent(
    details: MovieDetails,
    collection: MovieCollectionState,
    onBack: () -> Unit,
    onMovieClick: (Int) -> Unit,
    onTrailerClick: (String, String) -> Unit,
    onPlayMovie: (Int, String) -> Unit,
    onFavoriteClick: () -> Unit,
    onWatchlistClick: () -> Unit,
    onWatchedClick: () -> Unit,
    onRatingChange: (Int?) -> Unit
) {
    val movie = details.movie
    val trailer = details.trailers.firstOrNull { it.site.equals("YouTube", ignoreCase = true) && it.type.equals("Trailer", ignoreCase = true) && it.official && it.key.isNotBlank() }
        ?: details.trailers.firstOrNull { it.site.equals("YouTube", ignoreCase = true) && it.type.equals("Trailer", ignoreCase = true) && it.key.isNotBlank() }
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color(0xFF09090B)).statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 40.dp)
    ) {
        item {
            MovieHero(
                details = details,
                collection = collection,
                onBack = onBack,
                onTrailerClick = {
                    trailer?.let { onTrailerClick(it.key, it.name.ifBlank { movie.title }) }
                },
                onPlayMovie = { onPlayMovie(movie.id, movie.title) },
                onFavoriteClick = onFavoriteClick,
                onWatchlistClick = onWatchlistClick,
                onWatchedClick = onWatchedClick
            )
        }
        item {
            Column(
                modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp).padding(horizontal = 20.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeading("YOUR RATING", "How many stars would you give it?")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        (1..5).forEach { rating ->
                            IconButton(onClick = { onRatingChange(if (collection.personalRating == rating) null else rating) }) {
                                Icon(
                                    imageVector = if (collection.personalRating != null && rating <= collection.personalRating) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                    contentDescription = rating.toString() + " star rating",
                                    tint = if (collection.personalRating != null && rating <= collection.personalRating) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        if (collection.personalRating != null) TextButton(onClick = { onRatingChange(null) }) { Text("Clear") }
                    }
                }
                OverviewSection(movie.overview)
                if (details.cast.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeading("TOP CAST", "The people who brought this story to life")
                        LazyRow(contentPadding = PaddingValues(end = 4.dp), horizontalArrangement = Arrangement.spacedBy(13.dp)) {
                            items(details.cast.take(15), key = { it.id.toString() + it.character }) { person ->
                                Column(modifier = Modifier.width(116.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    AsyncImage(
                                        model = person.profilePath?.let { "https://image.tmdb.org/t/p/w342$it" },
                                        contentDescription = "Portrait of " + person.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(width = 116.dp, height = 146.dp).clip(RoundedCornerShape(15.dp)).background(MaterialTheme.colorScheme.surfaceVariant)
                                    )
                                    Text(person.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Text(person.character.ifBlank { "Cast" }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
                val crewByRole = details.crew
                    .filter { it.job in setOf("Director", "Writer", "Screenplay", "Producer") }
                    .distinctBy { it.id to it.job }
                    .groupBy { if (it.job == "Screenplay") "Writer" else it.job }
                    .mapValues { (_, people) -> people.map { it.name }.distinct() }
                    .toList()
                    .sortedBy { listOf("Director", "Writer", "Producer").indexOf(it.first).let { index -> if (index < 0) Int.MAX_VALUE else index } }
                if (crewByRole.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeading("BEHIND THE FILM", "The creative team")
                        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            crewByRole.forEach { (role, names) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(role, modifier = Modifier.width(92.dp), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                                    Text(names.joinToString(", "), modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }
                }
                if (details.trailers.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeading("TRAILERS", "")
                        LazyRow(
                            contentPadding = PaddingValues(end = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(details.trailers.take(8), key = { it.key + it.site + it.type }) { video ->
                                val playable = video.site.equals("YouTube", ignoreCase = true) && video.key.isNotBlank()
                                Column(
                                    modifier = Modifier.width(224.dp)
                                        .clickable(enabled = playable) {
                                            onTrailerClick(video.key, video.name.ifBlank { movie.title })
                                        },
                                    verticalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth().height(126.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (playable) {
                                            AsyncImage(
                                                model = "https://img.youtube.com/vi/${video.key}/hqdefault.jpg",
                                                contentDescription = "Thumbnail for ${video.name.ifBlank { movie.title }}",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                        Box(
                                            modifier = Modifier.size(38.dp).clip(CircleShape)
                                                .background(Color.Black.copy(alpha = 0.34f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Filled.PlayArrow, contentDescription = "Play trailer", tint = Color.White.copy(alpha = 0.96f), modifier = Modifier.size(24.dp))
                                        }
                                        Surface(
                                            modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp),
                                            shape = RoundedCornerShape(6.dp),
                                            color = Color.Black.copy(alpha = 0.62f)
                                        ) {
                                            Text(
                                                video.type.uppercase().ifBlank { "VIDEO" },
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Text(video.name.ifBlank { "Movie video" }, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(video.type.ifBlank { video.site }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
                if (details.similarMovies.isNotEmpty() || details.recommendedMovies.isNotEmpty()) {
                    var showRecommended by remember(movie.id) { mutableStateOf(false) }
                    val similarAvailable = details.similarMovies.isNotEmpty()
                    val recommendedAvailable = details.recommendedMovies.isNotEmpty()
                    val selectedMovies = if (showRecommended && recommendedAvailable) details.recommendedMovies else details.similarMovies
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SectionHeading("MORE LIKE THIS", "Discover your next watch")
                            if (similarAvailable && recommendedAvailable) {
                                Row(
                                    modifier = Modifier.clip(RoundedCornerShape(20.dp))
                                        .background(Color.White.copy(alpha = 0.07f))
                                        .padding(3.dp),
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    RecommendationTab("Similar", !showRecommended) { showRecommended = false }
                                    RecommendationTab("For you", showRecommended) { showRecommended = true }
                                }
                            }
                        }
                        MovieShelf(selectedMovies, onMovieClick)
                    }
                }
                MovieInformation(details)
            }
        }
    }
}

@Composable
private fun MovieHero(
    details: MovieDetails,
    collection: MovieCollectionState,
    onBack: () -> Unit,
    onTrailerClick: () -> Unit,
    onPlayMovie: () -> Unit,
    onFavoriteClick: () -> Unit,
    onWatchlistClick: () -> Unit,
    onWatchedClick: () -> Unit
) {
    val movie = details.movie
    val backdrop = movie.backdropPath ?: movie.posterPath
    val trailerAvailable = details.trailers.any {
        it.site.equals("YouTube", ignoreCase = true) &&
            it.type.equals("Trailer", ignoreCase = true) && it.key.isNotBlank()
    }
    val runtime = details.runtimeMinutes?.let { minutes ->
        if (minutes >= 60) "${minutes / 60}h ${minutes % 60}m" else "${minutes}m"
    }
    val metadata = buildList {
        movie.releaseDate?.take(4)?.takeIf { it.isNotBlank() }?.let { add(it) }
        runtime?.let { add(it) }
        details.genres.take(2).map { it.name }.takeIf { it.isNotEmpty() }?.let { add(it.joinToString(", ")) }
    }.joinToString("  ·  ")

    Box(
        modifier = Modifier.fillMaxWidth()
            .height(570.dp)
            .background(Color(0xFF09090B))
    ) {
        if (backdrop != null) {
            AsyncImage(
                model = "https://image.tmdb.org/t/p/w1280$backdrop",
                contentDescription = "Backdrop artwork for " + movie.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(430.dp)
            )
        }
        Box(
            modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color.Black.copy(alpha = 0.18f),
                        0.34f to Color.Black.copy(alpha = 0.20f),
                        0.62f to Color(0xFF09090B).copy(alpha = 0.68f),
                        0.82f to Color(0xFF09090B).copy(alpha = 0.96f),
                        1.0f to Color(0xFF09090B)
                    )
                )
            )
        )
        Surface(
            modifier = Modifier.align(Alignment.TopStart)
                .padding(start = 18.dp, top = 16.dp)
                .size(42.dp)
                .clickable(onClick = onBack),
            shape = CircleShape,
            color = Color.Black.copy(alpha = 0.42f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Go back", tint = Color.White)
            }
        }
        Column(
            modifier = Modifier.align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Text(
                movie.title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (details.tagline.isNotBlank()) {
                Text(
                    details.tagline,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.76f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Filled.Star, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
                Text("%.1f".format(movie.voteAverage), color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                if (metadata.isNotBlank()) {
                    Text("·", color = Color.White.copy(alpha = 0.55f))
                    Text(metadata, color = Color.White.copy(alpha = 0.78f), style = MaterialTheme.typography.labelMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            Button(
                onClick = onPlayMovie,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                contentPadding = PaddingValues(horizontal = 18.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 1.dp, pressedElevation = 0.dp)
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(21.dp))
                Text("  Play", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeroIconAction(
                    icon = Icons.Filled.PlayArrow,
                    label = "Trailer",
                    selected = false,
                    enabled = trailerAvailable,
                    onClick = onTrailerClick
                )
                HeroIconAction(
                    icon = if (collection.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    label = "Favorite",
                    selected = collection.isFavorite,
                    onClick = onFavoriteClick
                )
                HeroIconAction(
                    icon = if (collection.isWatchlisted) Icons.Filled.BookmarkAdd else Icons.Outlined.BookmarkBorder,
                    label = "Watchlist",
                    selected = collection.isWatchlisted,
                    onClick = onWatchlistClick
                )
                HeroIconAction(
                    icon = if (collection.isWatched) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircleOutline,
                    label = "Watched",
                    selected = collection.isWatched,
                    onClick = onWatchedClick
                )
            }
        }
    }
}

@Composable
private fun HeroIconAction(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier.clickable(enabled = enabled, onClick = onClick).padding(horizontal = 8.dp, vertical = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = when {
                !enabled -> Color.White.copy(alpha = 0.30f)
                selected -> MaterialTheme.colorScheme.primary
                else -> Color.White.copy(alpha = 0.82f)
            },
            modifier = Modifier.size(22.dp)
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = if (enabled) Color.White.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.30f)
        )
    }
}

@Composable
private fun CollectionAction(
    modifier: Modifier,
    label: String,
    selectedLabel: String,
    selected: Boolean,
    icon: ImageVector,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) colors.primaryContainer else colors.surface,
        tonalElevation = if (selected) 2.dp else 0.dp
    ) {
        Column(
            modifier = Modifier.padding(vertical = 13.dp, horizontal = 4.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant, modifier = Modifier.size(21.dp))
            Text(if (selected) selectedLabel else label, style = MaterialTheme.typography.labelSmall, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, color = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun OverviewSection(overview: String) {
    var expanded by remember(overview) { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        SectionHeading("THE STORY", "A glimpse into the film")
        Text(
            text = overview.ifBlank { "No synopsis is available for this movie." },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = if (expanded) Int.MAX_VALUE else 4,
            overflow = TextOverflow.Ellipsis
        )
        if (overview.length > 220) {
            TextButton(onClick = { expanded = !expanded }, contentPadding = PaddingValues(horizontal = 0.dp, vertical = 2.dp)) {
                Text(if (expanded) "Show less" else "Read full synopsis")
                Icon(if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null, modifier = Modifier.padding(start = 4.dp).size(18.dp))
            }
        }
    }
}

private fun formatCompactMoney(amount: Long): String {
    val value = amount.toDouble()
    return when {
        amount >= 1_000_000_000L -> "$" + String.format(java.util.Locale.US, "%.2fB", value / 1_000_000_000.0).trimEnd('0').trimEnd('.')
        amount >= 1_000_000L -> "$" + String.format(java.util.Locale.US, "%.2fM", value / 1_000_000.0).trimEnd('0').trimEnd('.')
        amount >= 1_000L -> "$" + String.format(java.util.Locale.US, "%.1fK", value / 1_000.0).trimEnd('0').trimEnd('.')
        else -> "$" + amount.toString()
    }
}

@Composable
private fun MovieInformation(details: MovieDetails) {
    val fields = buildList {
        add("Original title" to details.originalTitle.ifBlank { details.movie.title })
        add("Status" to details.status.ifBlank { "Not available" })
        if (details.productionCountries.isNotEmpty()) add("Countries" to details.productionCountries.joinToString())
        if (details.spokenLanguages.isNotEmpty()) add("Languages" to details.spokenLanguages.joinToString())
        if (details.productionCompanies.isNotEmpty()) add("Production" to details.productionCompanies.joinToString { it.name })
        if (details.budget > 0) add("Budget" to formatCompactMoney(details.budget))
        if (details.revenue > 0) add("Gross" to formatCompactMoney(details.revenue))
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeading("MOVIE DETAILS", "")
        Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                fields.chunked(2).forEach { rowFields ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        rowFields.forEach { (label, value) ->
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        if (rowFields.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(if (subtitle.isBlank()) 0.dp else 4.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold, letterSpacing = MaterialTheme.typography.labelLarge.letterSpacing * 1.15f)
        if (subtitle.isNotBlank()) {
            Text(subtitle, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(label, modifier = Modifier.width(112.dp), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        Text(value, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun RecommendationTab(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) Color(0xFF8B9CFF) else Color.Transparent
    ) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) Color(0xFF09090B) else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun MovieShelf(movies: List<Movie>, onMovieClick: (Int) -> Unit) {
    LazyRow(contentPadding = PaddingValues(end = 4.dp), horizontalArrangement = Arrangement.spacedBy(13.dp)) {
        items(movies.distinctBy { it.id }, key = { it.id }) { movie ->
            val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
            val releaseDate = movie.releaseDate?.takeIf { it.length >= 10 }?.take(10)
            val unreleased = releaseDate == null || releaseDate > today
            val showRating = movie.voteAverage > 0.0 && !unreleased
            Column(
                modifier = Modifier.width(138.dp).clickable { onMovieClick(movie.id) },
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(modifier = Modifier.width(138.dp).height(204.dp).clip(RoundedCornerShape(15.dp)).background(MaterialTheme.colorScheme.surfaceVariant)) {
                    movie.posterPath?.let { path ->
                        AsyncImage(
                            model = "https://image.tmdb.org/t/p/w500$path",
                            contentDescription = "Poster for " + movie.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                Text(
                    movie.title,
                    modifier = Modifier.fillMaxWidth().height(40.dp),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.height(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (showRating) {
                        Icon(Icons.Filled.Star, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(14.dp))
                        Text("%.1f".format(java.util.Locale.US, movie.voteAverage), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        Text("TBA", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}
