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
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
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
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 40.dp)
    ) {
        item {
            MovieHero(
                details = details,
                onBack = onBack,
                onTrailerClick = {
                    trailer?.let { onTrailerClick(it.key, it.name.ifBlank { movie.title }) }
                },
                onPlayMovie = { onPlayMovie(movie.id, movie.title) }
            )
        }
        item {
            Column(
                modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp).padding(horizontal = 20.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                if (details.genres.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeading("GENRES", "The kind of story you're stepping into")
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            details.genres.forEach { genre ->
                                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
                                    Text(genre.name, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeading("YOUR COLLECTION", "Keep track of your movie journey")
                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        CollectionAction(Modifier.weight(1f), "Favorite", "Favorited", collection.isFavorite, if (collection.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder, onFavoriteClick)
                        CollectionAction(Modifier.weight(1f), "Watchlist", "Saved", collection.isWatchlisted, if (collection.isWatchlisted) Icons.Filled.BookmarkAdd else Icons.Outlined.BookmarkBorder, onWatchlistClick)
                        CollectionAction(Modifier.weight(1f), "Watched", "Watched", collection.isWatched, if (collection.isWatched) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircleOutline, onWatchedClick)
                    }
                }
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
                val keyCrew = details.crew.filter { it.job in setOf("Director", "Writer", "Screenplay", "Producer") }.distinctBy { it.id to it.job }.take(8)
                if (keyCrew.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeading("BEHIND THE FILM", "Key creative contributors")
                        Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface) {
                            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                                keyCrew.forEachIndexed { index, member ->
                                    InfoLine(member.job, member.name)
                                    if (index != keyCrew.lastIndex) {
                                        androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                                    }
                                }
                            }
                        }
                    }
                }
                if (details.trailers.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeading("TRAILERS", "Official trailer first, followed by other available trailers")
                        details.trailers.take(5).forEach { video ->
                            Surface(
                                modifier = Modifier.fillMaxWidth().clickable(
                                    enabled = video.site.equals("YouTube", ignoreCase = true) && video.key.isNotBlank()
                                ) {
                                    onTrailerClick(video.key, video.name.ifBlank { movie.title })
                                },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Box(modifier = Modifier.size(46.dp).clip(RoundedCornerShape(13.dp)).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                                        Icon(Icons.Filled.PlayArrow, contentDescription = "Play video", tint = MaterialTheme.colorScheme.onPrimaryContainer)
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(video.name.ifBlank { "Movie video" }, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(video.type.ifBlank { video.site }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
                if (details.similarMovies.isNotEmpty()) MovieShelf("SIMILAR MOVIES", "More films with a similar feel", details.similarMovies, onMovieClick)
                if (details.recommendedMovies.isNotEmpty()) MovieShelf("PICKED FOR YOU", "You might enjoy these next", details.recommendedMovies, onMovieClick)
                MovieInformation(details)
            }
        }
    }
}

@Composable
private fun MovieHero(details: MovieDetails, onBack: () -> Unit, onTrailerClick: () -> Unit, onPlayMovie: () -> Unit) {
    val movie = details.movie
    val backdrop = movie.backdropPath ?: movie.posterPath
    Box(modifier = Modifier.fillMaxWidth().height(470.dp).background(MaterialTheme.colorScheme.surfaceVariant)) {
        if (backdrop != null) {
            AsyncImage(
                model = "https://image.tmdb.org/t/p/w1280$backdrop",
                contentDescription = "Backdrop artwork for " + movie.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Box(
            modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    colors = listOf(Color.Black.copy(alpha = 0.42f), Color.Black.copy(alpha = 0.08f), Color.Black.copy(alpha = 0.48f), Color.Black.copy(alpha = 0.96f))
                )
            )
        )
        Surface(
            modifier = Modifier.align(Alignment.TopStart).padding(start = 18.dp, top = 44.dp).size(44.dp).clickable(onClick = onBack),
            shape = CircleShape,
            color = Color.Black.copy(alpha = 0.42f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Go back", tint = Color.White)
            }
        }
        Row(
            modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(17.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            AsyncImage(
                model = movie.posterPath?.let { "https://image.tmdb.org/t/p/w500$it" },
                contentDescription = "Poster for " + movie.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.width(116.dp).height(172.dp).clip(RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = 0.12f))
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(movie.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = Color.White, maxLines = 3, overflow = TextOverflow.Ellipsis)
                if (details.tagline.isNotBlank()) {
                    Text(details.tagline, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.78f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFFFFC46B), modifier = Modifier.size(17.dp))
                    Text("%.1f".format(movie.voteAverage), color = Color.White, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Text("  •  " + (movie.releaseDate?.take(4)?.ifBlank { "Year unknown" } ?: "Year unknown"), color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelMedium)
                }
                val runtime = details.runtimeMinutes?.let { if (it >= 60) (it / 60).toString() + "h " + (it % 60) + "m" else it.toString() + "m" }
                if (runtime != null) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Icon(Icons.Filled.Schedule, contentDescription = null, tint = Color.White.copy(alpha = 0.78f), modifier = Modifier.size(15.dp))
                        Text(runtime, color = Color.White.copy(alpha = 0.82f), style = MaterialTheme.typography.labelMedium)
                    }
                }
                Button(
                    onClick = onPlayMovie,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 11.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 2.dp,
                        pressedElevation = 0.dp
                    )
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                    Text("  Play", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
                if (details.trailers.any { it.site.equals("YouTube", ignoreCase = true) && it.type.equals("Trailer", ignoreCase = true) && it.key.isNotBlank() }) {
                    TextButton(
                        onClick = onTrailerClick,
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Icon(
                            Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = Color.White.copy(alpha = 0.88f)
                        )
                        Text(
                            "  Watch trailer",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                }
            }
        }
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

@Composable
private fun MovieInformation(details: MovieDetails) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeading("MOVIE DETAILS", "A few more details about this production")
        Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                InfoLine("Original title", details.originalTitle.ifBlank { details.movie.title })
                InfoLine("Status", details.status.ifBlank { "Not available" })
                InfoLine("Language", details.movie.originalLanguage.uppercase().ifBlank { "Not available" })
                if (details.productionCountries.isNotEmpty()) InfoLine("Countries", details.productionCountries.joinToString())
                if (details.spokenLanguages.isNotEmpty()) InfoLine("Spoken languages", details.spokenLanguages.joinToString())
                if (details.productionCompanies.isNotEmpty()) InfoLine("Production", details.productionCompanies.joinToString { it.name })
                if (details.budget > 0) InfoLine("Budget", "$" + "%,d".format(details.budget))
                if (details.revenue > 0) InfoLine("Revenue", "$" + "%,d".format(details.revenue))
            }
        }
    }
}

@Composable
private fun SectionHeading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold, letterSpacing = MaterialTheme.typography.labelLarge.letterSpacing * 1.15f)
        Text(subtitle, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.SemiBold)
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
private fun MovieShelf(title: String, subtitle: String, movies: List<Movie>, onMovieClick: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeading(title, subtitle)
        LazyRow(contentPadding = PaddingValues(end = 4.dp), horizontalArrangement = Arrangement.spacedBy(13.dp)) {
            items(movies, key = { it.id }) { movie ->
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
                    Text(movie.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Filled.Star, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(14.dp))
                        Text("%.1f".format(movie.voteAverage), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
