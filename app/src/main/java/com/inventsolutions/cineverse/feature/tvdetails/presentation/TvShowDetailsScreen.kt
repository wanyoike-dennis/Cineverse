package com.inventsolutions.cineverse.feature.tvdetails.presentation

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.inventsolutions.cineverse.core.designsystem.components.ShimmerPlaceholder
import com.inventsolutions.cineverse.domain.model.TvEpisode
import com.inventsolutions.cineverse.domain.model.TvShow
import com.inventsolutions.cineverse.domain.model.TvShowCollectionState
import com.inventsolutions.cineverse.domain.model.TvShowDetails
import com.inventsolutions.cineverse.domain.model.TvShowProgress
import com.inventsolutions.cineverse.domain.model.TvVideo

@Composable
fun TvShowDetailsScreen(
    onBack: () -> Unit,
    onTvShowClick: (Int) -> Unit,
    onPlayEpisode: (Int, String, Int, Int, String) -> Unit,
    viewModel: TvShowDetailsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Box(Modifier.fillMaxSize().background(Color(0xFF09090B)), contentAlignment = Alignment.Center) {
        when {
            state.isLoading -> TvDetailsLoadingState()
            state.details != null -> TvDetailsContent(
                details = state.details!!,
                collection = state.collection,
                selectedSeasonNumber = state.selectedSeasonNumber,
                seasonDetails = state.seasonDetails,
                isLoadingSeason = state.isLoadingSeason,
                seasonError = state.seasonError,
                showProgress = state.showProgress,
                isLoadingSeasonCatalog = state.isLoadingSeasonCatalog,
                watchedEpisodeIds = state.watchedEpisodeIds,
                selectedEpisode = state.selectedEpisode,
                episodeDetails = state.episodeDetails,
                isLoadingEpisodeDetails = state.isLoadingEpisodeDetails,
                episodeDetailsError = state.episodeDetailsError,
                canNavigatePrevious = viewModel.canNavigateEpisode(-1),
                canNavigateNext = viewModel.canNavigateEpisode(1),
                onBack = onBack,
                onSeasonSelected = viewModel::selectSeason,
                onRetrySeason = { state.selectedSeasonNumber?.let(viewModel::selectSeason) },
                onFavoriteClick = viewModel::toggleFavorite,
                onWatchlistClick = viewModel::toggleWatchlist,
                onWatchedClick = viewModel::toggleWatched,
                onRatingChange = viewModel::setPersonalRating,
                onEpisodeWatchedChange = viewModel::setEpisodeWatched,
                onEpisodeClick = viewModel::openEpisode,
                onEpisodeDialogDismiss = viewModel::closeEpisode,
                onRetryEpisodeDetails = viewModel::retryEpisodeDetails,
                onPreviousEpisode = { viewModel.navigateEpisode(-1) },
                onNextEpisode = { viewModel.navigateEpisode(1) },
                onTvShowClick = onTvShowClick,
                onPlayEpisode = onPlayEpisode
            )
            else -> Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(Icons.Outlined.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(38.dp))
                Text(state.error ?: "TV show details are unavailable.", color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyLarge)
                Button(onClick = viewModel::retry) { Text("Try again") }
                TextButton(onClick = onBack) { Text("Go back") }
            }
        }
    }
}

@Composable
private fun TvDetailsLoadingState() {
    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        item {
            Box(Modifier.fillMaxWidth().height(440.dp)) {
                ShimmerPlaceholder(Modifier.fillMaxSize(), cornerRadius = 0.dp)
                ShimmerPlaceholder(Modifier.align(Alignment.BottomStart).padding(20.dp).width(126.dp).height(180.dp), cornerRadius = 15.dp)
            }
        }
        item {
            Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ShimmerPlaceholder(Modifier.width(180.dp).height(25.dp), 8.dp)
                ShimmerPlaceholder(Modifier.fillMaxWidth(0.75f).height(14.dp), 7.dp)
                ShimmerPlaceholder(Modifier.fillMaxWidth().height(70.dp), 10.dp)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    repeat(3) { ShimmerPlaceholder(Modifier.weight(1f).height(54.dp), 12.dp) }
                }
            }
        }
        item {
            Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ShimmerPlaceholder(Modifier.width(120.dp).height(20.dp), 7.dp)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    repeat(3) { ShimmerPlaceholder(Modifier.width(112.dp).height(150.dp), 14.dp) }
                }
            }
        }
        item {
            Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ShimmerPlaceholder(Modifier.width(130.dp).height(20.dp), 7.dp)
                repeat(3) { ShimmerPlaceholder(Modifier.fillMaxWidth().height(88.dp), 14.dp) }
            }
        }
    }
}

@Composable
private fun TvDetailsContent(
    details: TvShowDetails,
    collection: TvShowCollectionState,
    selectedSeasonNumber: Int?,
    seasonDetails: com.inventsolutions.cineverse.domain.model.TvSeasonDetails?,
    isLoadingSeason: Boolean,
    seasonError: String?,
    showProgress: TvShowProgress,
    isLoadingSeasonCatalog: Boolean,
    watchedEpisodeIds: Set<Int>,
    selectedEpisode: TvEpisode?,
    episodeDetails: com.inventsolutions.cineverse.domain.model.TvEpisodeDetails?,
    isLoadingEpisodeDetails: Boolean,
    episodeDetailsError: String?,
    canNavigatePrevious: Boolean,
    canNavigateNext: Boolean,
    onBack: () -> Unit,
    onSeasonSelected: (Int) -> Unit,
    onRetrySeason: () -> Unit,
    onFavoriteClick: () -> Unit,
    onWatchlistClick: () -> Unit,
    onWatchedClick: () -> Unit,
    onRatingChange: (Int?) -> Unit,
    onEpisodeWatchedChange: (TvEpisode, Boolean) -> Unit,
    onEpisodeClick: (TvEpisode) -> Unit,
    onEpisodeDialogDismiss: () -> Unit,
    onRetryEpisodeDetails: () -> Unit,
    onPreviousEpisode: () -> Unit,
    onNextEpisode: () -> Unit,
    onTvShowClick: (Int) -> Unit,
    onPlayEpisode: (Int, String, Int, Int, String) -> Unit
) {
    val uriHandler = LocalUriHandler.current
    var showAllUpcoming by remember(selectedSeasonNumber) { mutableStateOf(false) }
    var showAllEpisodes by remember(selectedSeasonNumber) { mutableStateOf(false) }
    var videoFilter by remember { mutableStateOf("All") }
    val heroNextEpisode = showProgress.nextEpisode ?: seasonDetails?.episodes?.firstOrNull { it.id !in watchedEpisodeIds }
    val trailer = details.trailers.firstOrNull { it.site.equals("YouTube", true) && it.type.equals("Trailer", true) && it.official }
        ?: details.trailers.firstOrNull { it.site.equals("YouTube", true) && it.type.equals("Trailer", true) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color(0xFF09090B)).statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            TvShowHero(
                details = details,
                nextEpisode = heroNextEpisode,
                onBack = onBack,
                onPlayEpisode = { episode -> onPlayEpisode(details.show.id, details.show.name, episode.seasonNumber, episode.episodeNumber, episode.name) },
                onEpisodeClick = onEpisodeClick,
                collection = collection,
                onFavoriteClick = onFavoriteClick,
                onWatchlistClick = onWatchlistClick,
                onWatchedClick = onWatchedClick,
                onTrailerClick = { trailer?.let { uriHandler.openUri("https://www.youtube.com/watch?v=" + it.key) } }
            )
        }
        item {
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (details.tagline.isNotBlank()) {
                    Text("“" + details.tagline + "”", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium)
                }
                TvDetailsHeading("THE STORY", "A little about this series")
                Text(details.show.overview.ifBlank { "No overview is available for this series yet." }, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3, overflow = TextOverflow.Ellipsis)
            }
        }
        if (details.seasons.isNotEmpty()) {
            item {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    TvDetailsHeading("SEASONS & EPISODES", "Choose a season to explore its episodes", Modifier.padding(horizontal = 20.dp))
                    Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        details.seasons.filter { it.seasonNumber > 0 }.forEach { season ->
                            FilterChip(selected = selectedSeasonNumber == season.seasonNumber, onClick = { onSeasonSelected(season.seasonNumber) }, label = { Text("Season " + season.seasonNumber) })
                        }
                    }
                    when {
                        isLoadingSeason -> Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            repeat(3) { ShimmerPlaceholder(Modifier.fillMaxWidth().height(72.dp), 14.dp) }
                        }
                        seasonError != null -> Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                            Text(seasonError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            TextButton(onClick = onRetrySeason) { Text("Retry season") }
                        }
                        seasonDetails != null -> Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            val releasedEpisodes = seasonDetails.episodes.filterNot { it.isUnaired() }.sortedBy { it.episodeNumber }
                            val upcomingEpisodes = seasonDetails.episodes.filter { it.isUnaired() }.sortedBy { it.airDate }
                            val seasonProgress = showProgress.seasonProgress[selectedSeasonNumber]
                            Surface(shape = RoundedCornerShape(15.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.62f)) {
                                Column(Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 11.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            if (details.numberOfSeasons > 1) Text("OVERALL  ${showProgress.watchedEpisodes}/${showProgress.totalEpisodes}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                                            Text("SEASON ${selectedSeasonNumber ?: seasonDetails.seasonNumber}  ${seasonProgress?.watchedEpisodes ?: releasedEpisodes.count { it.id in watchedEpisodeIds }}/${seasonProgress?.totalEpisodes ?: releasedEpisodes.size}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        }
                                        TextButton(onClick = {
                                            val markWatched = releasedEpisodes.any { it.id !in watchedEpisodeIds }
                                            releasedEpisodes.forEach { episode ->
                                                if ((episode.id in watchedEpisodeIds) != markWatched) onEpisodeWatchedChange(episode, markWatched)
                                            }
                                        }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)) {
                                            Text(if (releasedEpisodes.isNotEmpty() && releasedEpisodes.all { it.id in watchedEpisodeIds }) "Mark unwatched" else "Mark season")
                                        }
                                    }
                                    if (details.numberOfSeasons > 1) LinearProgressIndicator(progress = showProgress.progressFraction, modifier = Modifier.fillMaxWidth().height(3.dp))
                                    LinearProgressIndicator(progress = seasonProgress?.progressFraction ?: if (releasedEpisodes.isEmpty()) 0f else releasedEpisodes.count { it.id in watchedEpisodeIds }.toFloat() / releasedEpisodes.size, modifier = Modifier.fillMaxWidth().height(3.dp))
                                    if (isLoadingSeasonCatalog) Text("Calculating overall progress…", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            seasonDetails.overview.takeIf { it.isNotBlank() }?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis) }
                            val visibleEpisodes = if (showAllEpisodes) releasedEpisodes else releasedEpisodes.take(5)
                            visibleEpisodes.forEach { episode ->
                                TvEpisodeCard(episode, episode.id in watchedEpisodeIds, { watched -> onEpisodeWatchedChange(episode, watched) }, { onPlayEpisode(details.show.id, details.show.name, episode.seasonNumber, episode.episodeNumber, episode.name) })
                            }
                            if (releasedEpisodes.size > 5) TextButton(onClick = { showAllEpisodes = !showAllEpisodes }) {
                                Text(if (showAllEpisodes) "Show fewer episodes" else "Show all ${releasedEpisodes.size}")
                            }
                            if (upcomingEpisodes.isNotEmpty()) {
                                Spacer(Modifier.height(2.dp))
                                Text("UPCOMING", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                                val visibleUpcoming = if (showAllUpcoming) upcomingEpisodes else upcomingEpisodes.take(2)
                                visibleUpcoming.forEach { TvUpcomingEpisodeRow(it) }
                                if (upcomingEpisodes.size > 2) TextButton(onClick = { showAllUpcoming = !showAllUpcoming }) {
                                    Text(if (showAllUpcoming) "Show less" else "Show upcoming (${upcomingEpisodes.size - 2} more)")
                                }
                            }
                        }
                    }
                }
            }
        }
        item {
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("YOUR RATING", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        (1..5).forEach { rating ->
                            IconButton(onClick = { onRatingChange(if (collection.personalRating == rating) null else rating) }) {
                                Icon(
                                    imageVector = if (collection.personalRating != null && rating <= collection.personalRating) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                    contentDescription = "Rate $rating out of 5",
                                    tint = if (collection.personalRating != null && rating <= collection.personalRating) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (collection.personalRating != null) {
                            TextButton(onClick = { onRatingChange(null) }) { Text("Clear") }
                        }
                    }
                }
            }
        }
        if (details.cast.isNotEmpty()) {
            item {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    TvDetailsHeading("TOP CAST", "The people who bring this story to life", Modifier.padding(horizontal = 20.dp))
                    LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(13.dp)) {
                        items(details.cast.take(15), key = { it.id.toString() + it.character }) { person ->
                            Column(Modifier.width(112.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                AsyncImage(model = person.profilePath?.let { "https://image.tmdb.org/t/p/w342" + it }, contentDescription = "Portrait of " + person.name, contentScale = ContentScale.Crop, modifier = Modifier.size(width = 112.dp, height = 142.dp).clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.surfaceVariant))
                                Text(person.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(person.character.ifBlank { "Cast" }, modifier = Modifier.heightIn(min = 32.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
        if (details.trailers.isNotEmpty()) {
            item {
                val videoTypes = details.trailers.take(12)
                val visibleVideos = when (videoFilter) {
                    "Trailers" -> videoTypes.filter { it.type.equals("Trailer", true) || it.type.equals("Teaser", true) }
                    "Extras" -> videoTypes.filterNot { it.type.equals("Trailer", true) || it.type.equals("Teaser", true) }
                    else -> videoTypes
                }
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    TvDetailsHeading("VIDEOS", "Trailers and behind-the-scenes", Modifier.padding(horizontal = 20.dp))
                    Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        listOf("All", "Trailers", "Extras").forEach { filter -> FilterChip(selected = videoFilter == filter, onClick = { videoFilter = filter }, label = { Text(filter) }) }
                    }
                    LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(visibleVideos, key = { it.key + it.type }) { video ->
                            TvVideoCard(video) { if (video.site.equals("YouTube", true)) uriHandler.openUri("https://www.youtube.com/watch?v=" + video.key) }
                        }
                    }
                }
            }
        }
        val related = (details.recommendedShows + details.similarShows).distinctBy { it.id }.take(12)
        if (related.isNotEmpty()) {
            item {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    TvDetailsHeading("YOU MAY ALSO LIKE", "More series to discover", Modifier.padding(horizontal = 20.dp))
                    LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(related, key = { it.id }) { show -> TvRelatedShowCard(show) { onTvShowClick(show.id) } }
                    }
                }
            }
        }
        val keyCrew = listOf(
            "Executive Producers" to details.crew.filter { it.job.equals("Executive Producer", true) }.distinctBy { it.id }.joinToString(", ") { it.name },
            "Producers" to details.crew.filter { it.job.equals("Producer", true) }.distinctBy { it.id }.joinToString(", ") { it.name }
        ).filter { it.second.isNotBlank() }
        if (keyCrew.isNotEmpty()) {
            item {
                Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    TvDetailsHeading("BEHIND THE SERIES", "The people behind the production")
                    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface) {
                        Column(Modifier.padding(horizontal = 14.dp)) {
                            keyCrew.forEachIndexed { index, (role, names) ->
                                Column(Modifier.fillMaxWidth().padding(vertical = 11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(role.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                                    Text(names, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, maxLines = 3, overflow = TextOverflow.Ellipsis)
                                }
                                if (index != keyCrew.lastIndex) androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                            }
                        }
                    }
                }
            }
        }
    }
    selectedEpisode?.let { episode ->
        TvEpisodeDetailsDialog(
            episode, episodeDetails, isLoadingEpisodeDetails, episodeDetailsError,
            episode.id in watchedEpisodeIds, canNavigatePrevious, canNavigateNext,
            { watched -> onEpisodeWatchedChange(episode, watched) },
            onEpisodeDialogDismiss, onRetryEpisodeDetails, onPreviousEpisode, onNextEpisode,
            { onPlayEpisode(details.show.id, details.show.name, episode.seasonNumber, episode.episodeNumber, episode.name) }
        )
    }
}

@Composable
private fun TvCollectionAction(
    label: String,
    selectedLabel: String,
    selected: Boolean,
    selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(15.dp),
        color = if (selected) colors.primaryContainer else colors.surface,
        tonalElevation = if (selected) 2.dp else 0.dp
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 3.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(if (selected) selectedIcon else unselectedIcon, contentDescription = null, tint = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant, modifier = Modifier.size(20.dp))
            Text(if (selected) selectedLabel else label, style = MaterialTheme.typography.labelSmall, color = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun TvShowHero(
    details: TvShowDetails,
    nextEpisode: TvEpisode?,
    onBack: () -> Unit,
    onPlayEpisode: (TvEpisode) -> Unit,
    onEpisodeClick: (TvEpisode) -> Unit,
    collection: TvShowCollectionState,
    onFavoriteClick: () -> Unit,
    onWatchlistClick: () -> Unit,
    onWatchedClick: () -> Unit,
    onTrailerClick: () -> Unit
) {
    val show = details.show
    val canvas = Color(0xFF09090B)
    val runtime = details.episodeRunTimeMinutes.distinct().sorted().let { values ->
        when (values.size) {
            0 -> null
            1 -> "${values.first()}m"
            else -> "${values.first()}–${values.last()}m"
        }
    }
    val metadata = buildList {
        show.firstAirDate?.take(4)?.takeIf { it.isNotBlank() }?.let(::add)
        runtime?.let(::add)
        details.genres.take(2).map { it.name }.takeIf { it.isNotEmpty() }?.let { add(it.joinToString(" / ")) }
    }.joinToString("  ·  ")
    val seasonLabel = details.numberOfSeasons.toString() + if (details.numberOfSeasons == 1) " season" else " seasons"
    val seriesContext = listOfNotNull("$seasonLabel · ${details.numberOfEpisodes} episodes", details.status.takeIf { it.isNotBlank() }).joinToString(" · ")

    Box(
        Modifier.fillMaxWidth().height(550.dp).background(canvas)
    ) {
        AsyncImage(
            model = show.backdropPath?.let { "https://image.tmdb.org/t/p/w1280" + it },
            contentDescription = "Backdrop for " + show.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(440.dp)
        )
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color.Black.copy(alpha = 0.16f),
                        0.28f to Color.Black.copy(alpha = 0.22f),
                        0.52f to canvas.copy(alpha = 0.58f),
                        0.72f to canvas.copy(alpha = 0.88f),
                        0.88f to canvas,
                        1.0f to canvas
                    )
                )
            )
        )
        Surface(
            modifier = Modifier.align(Alignment.TopStart).padding(start = 18.dp, top = 16.dp).statusBarsPadding().size(42.dp).clickable(onClick = onBack),
            shape = CircleShape,
            color = Color.Black.copy(alpha = 0.42f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Go back", tint = Color.White)
            }
        }
        Column(
            Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(horizontal = 22.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Text(
                show.name,
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Filled.Star, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
                Text("%.1f".format(show.voteAverage), color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                if (metadata.isNotBlank()) {
                    Text("·", color = Color.White.copy(alpha = 0.55f))
                    Text(metadata, color = Color.White.copy(alpha = 0.82f), style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Text(seriesContext, color = Color.White.copy(alpha = 0.68f), style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (nextEpisode != null) {
                val upcoming = nextEpisode.isUnaired()
                Button(
                    onClick = { if (upcoming) onEpisodeClick(nextEpisode) else onPlayEpisode(nextEpisode) },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
                    elevation = androidx.compose.material3.ButtonDefaults.buttonElevation(defaultElevation = 1.dp, pressedElevation = 0.dp)
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(21.dp))
                    Text(if (upcoming) "  Up next · S${nextEpisode.seasonNumber} E${nextEpisode.episodeNumber}" else "  Play S${nextEpisode.seasonNumber} E${nextEpisode.episodeNumber}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TvHeroIconAction(Icons.Filled.PlayArrow, "Trailer", false, details.trailers.any { it.site.equals("YouTube", true) }, onTrailerClick)
                TvHeroIconAction(if (collection.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder, "Favorite", collection.isFavorite, true, onFavoriteClick)
                TvHeroIconAction(if (collection.isWatchlisted) Icons.Filled.BookmarkAdd else Icons.Outlined.BookmarkBorder, "Watchlist", collection.isWatchlisted, true, onWatchlistClick)
                TvHeroIconAction(if (collection.isWatched) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircleOutline, "Watched", collection.isWatched, true, onWatchedClick)
            }
        }
    }
}

@Composable
private fun TvHeroIconAction(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Column(
        Modifier.clickable(enabled = enabled, onClick = onClick).padding(horizontal = 8.dp, vertical = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = when {
                !enabled -> Color.White.copy(alpha = 0.30f)
                selected -> MaterialTheme.colorScheme.primary
                else -> Color.White.copy(alpha = 0.82f)
            },
            modifier = Modifier.size(22.dp)
        )
        Text(label, style = MaterialTheme.typography.labelSmall, color = if (enabled) Color.White.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.30f))
    }
}

@Composable
private fun TvEpisodeCard(episode: TvEpisode, isWatched: Boolean, onWatchedChange: (Boolean) -> Unit, onClick: () -> Unit) {
    Surface(modifier = Modifier.clickable(onClick = onClick), shape = RoundedCornerShape(13.dp), color = MaterialTheme.colorScheme.surface) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 9.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(model = episode.stillPath?.let { "https://image.tmdb.org/t/p/w342" + it }, contentDescription = "Still from " + episode.name, contentScale = ContentScale.Crop, modifier = Modifier.size(width = 88.dp, height = 58.dp).clip(RoundedCornerShape(9.dp)).background(MaterialTheme.colorScheme.surfaceVariant))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("E" + episode.episodeNumber + "  ·  " + episode.name.ifBlank { "Untitled episode" }, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(listOfNotNull(episode.airDate?.let(::formatAirDate), episode.runtimeMinutes?.let { "$it min" }).joinToString("  •  "), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = { onWatchedChange(!isWatched) }, modifier = Modifier.size(38.dp)) {
                Icon(imageVector = if (isWatched) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircleOutline, contentDescription = if (isWatched) "Mark episode unwatched" else "Mark episode watched", tint = if (isWatched) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun TvEpisodeDetailsDialog(
    episode: TvEpisode,
    details: com.inventsolutions.cineverse.domain.model.TvEpisodeDetails?,
    isLoading: Boolean,
    error: String?,
    isWatched: Boolean,
    canNavigatePrevious: Boolean,
    canNavigateNext: Boolean,
    onWatchedChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    onRetry: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onPlayEpisode: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(episode.name.ifBlank { "Untitled episode" }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Season " + episode.seasonNumber + " • Episode " + episode.episodeNumber, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        text = {
            Column(Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                AsyncImage(
                    model = (details?.episode?.stillPath ?: episode.stillPath)?.let { "https://image.tmdb.org/t/p/w780" + it },
                    contentDescription = "Still from " + episode.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.surfaceVariant)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("★ %.1f".format(details?.episode?.voteAverage ?: episode.voteAverage), color = MaterialTheme.colorScheme.tertiary, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    (details?.episode?.runtimeMinutes ?: episode.runtimeMinutes)?.let { Text(it.toString() + " min", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    (details?.episode?.airDate ?: episode.airDate)?.let { Text(formatAirDate(it), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
                if (isLoading) {
                    ShimmerPlaceholder(Modifier.fillMaxWidth().height(72.dp), 10.dp)
                    Text("Loading episode credits…", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else if (error != null) {
                    Text(error, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = onRetry) { Text("Retry") }
                }
                Text("EPISODE OVERVIEW", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Text(details?.episode?.overview?.takeIf { it.isNotBlank() } ?: episode.overview.ifBlank { "No episode overview is available." }, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (!episode.isUnaired()) {
                    Button(onClick = onPlayEpisode, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Text("  Play episode with VidAPI")
                    }
                } else {
                    Text("Available " + (episode.airDate?.let(::formatAirDate) ?: "when released"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                val guestStars = details?.guestStars.orEmpty()
                if (guestStars.isNotEmpty()) {
                    Text("GUEST STARS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    guestStars.take(12).forEach { person ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(model = person.profilePath?.let { "https://image.tmdb.org/t/p/w185" + it }, contentDescription = "Portrait of " + person.name, contentScale = ContentScale.Crop, modifier = Modifier.size(42.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant))
                            Column {
                                Text(person.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text(person.character, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                val keyCrew = details?.crew.orEmpty().filter { it.job.isNotBlank() }.distinctBy { it.id to it.job }.take(8)
                if (keyCrew.isNotEmpty()) {
                    Text("EPISODE CREDITS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    keyCrew.forEach { person -> Text(person.job + ": " + person.name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = onPrevious, enabled = canNavigatePrevious) { Text("Previous") }
                    TextButton(onClick = onNext, enabled = canNavigateNext) { Text("Next") }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onWatchedChange(!isWatched) }, enabled = !episode.isUnaired() || isWatched) { Text(if (isWatched) "Mark unwatched" else "Mark watched") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}

@Composable
private fun TvVideoCard(video: TvVideo, onClick: () -> Unit) {
    Column(Modifier.width(190.dp).clickable(onClick = onClick), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.fillMaxWidth().height(107.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
            AsyncImage(model = if (video.site.equals("YouTube", true)) "https://img.youtube.com/vi/${video.key}/hqdefault.jpg" else null, contentDescription = "Preview for " + video.name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            Box(Modifier.size(32.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.52f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.PlayArrow, contentDescription = "Play video", tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
        Text(video.name.ifBlank { "TV show video" }, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(video.type.ifBlank { video.site }, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun TvRelatedShowCard(show: TvShow, onClick: () -> Unit) {
    Column(Modifier.width(126.dp).clickable(onClick = onClick), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        AsyncImage(model = show.posterPath?.let { "https://image.tmdb.org/t/p/w342" + it }, contentDescription = "Poster for " + show.name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(184.dp).clip(RoundedCornerShape(13.dp)).background(MaterialTheme.colorScheme.surfaceVariant))
        Text(show.name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Text("★ " + "%.1f".format(show.voteAverage), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun TvInfoTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
        Column(Modifier.padding(horizontal = 10.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun TvUpcomingEpisodeRow(episode: TvEpisode) {
    Row(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            .padding(horizontal = 13.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("E${episode.episodeNumber}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(episode.name.ifBlank { "Upcoming episode" }, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(episode.airDate?.let(::formatAirDate) ?: "Air date TBA", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text("UPCOMING", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f))
    }
}

private fun TvEpisode.isUnaired(): Boolean {
    val date = airDate?.take(10)?.takeIf { it.length == 10 } ?: return false
    val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
    return date > today
}

private fun formatAirDate(value: String): String {
    val parsed = runCatching {
        java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).parse(value.take(10))
    }.getOrNull() ?: return value
    return java.text.SimpleDateFormat("MMM d", java.util.Locale.getDefault()).format(parsed)
}

@Composable
private fun TvDetailsHeading(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        Text(subtitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}
