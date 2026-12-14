package com.inventsolutions.cineverse.feature.people.presentation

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.inventsolutions.cineverse.domain.model.PersonMovieCredit
import com.inventsolutions.cineverse.domain.model.PersonProfile

@Composable
fun PersonProfileScreen(
    onBack: () -> Unit,
    onMovieClick: (Int) -> Unit,
    viewModel: PersonProfileViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        when {
            state.isLoading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
            state.profile != null -> PersonProfileContent(
                profile = state.profile!!,
                onBack = onBack,
                onMovieClick = onMovieClick
            )
            else -> Column(
                modifier = Modifier.align(Alignment.Center).padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    state.error ?: "This profile is unavailable.",
                    color = MaterialTheme.colorScheme.onSurface
                )
                Button(onClick = viewModel::retry) { Text("Try again") }
                TextButton(onClick = onBack) { Text("Go back") }
            }
        }
    }
}

@Composable
private fun PersonProfileContent(
    profile: PersonProfile,
    onBack: () -> Unit,
    onMovieClick: (Int) -> Unit
) {
    var biographyExpanded by remember(profile.id) { mutableStateOf(false) }
    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBack) { Text("‹ Back") }
                Text(
                    "Person profile",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                AsyncImage(
                    model = profile.profilePath?.let { "https://image.tmdb.org/t/p/w342$it" },
                    contentDescription = "Portrait of ${profile.name}",
                    modifier = Modifier.size(width = 124.dp, height = 164.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentScale = ContentScale.Crop
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Text(
                        profile.name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        profile.knownForDepartment.ifBlank { "Film professional" },
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelLarge
                    )
                    profile.birthday?.let { InfoLine("Born", it) }
                    profile.deathday?.let { InfoLine("Died", it) }
                    profile.placeOfBirth?.takeIf(String::isNotBlank)?.let {
                        InfoLine("Birthplace", it)
                    }
                }
            }
        }
        if (profile.biography.isNotBlank()) {
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Biography", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        profile.biography,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = if (biographyExpanded) Int.MAX_VALUE else 5,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (profile.biography.length > 260) {
                        TextButton(onClick = { biographyExpanded = !biographyExpanded }) {
                            Text(if (biographyExpanded) "Show less" else "Read more")
                        }
                    }
                }
            }
        }
        item {
            FilmographySection(
                title = "Acting",
                credits = profile.actingCredits,
                emptyMessage = "No acting credits available.",
                onMovieClick = onMovieClick
            )
        }
        item {
            FilmographySection(
                title = "Directing",
                credits = profile.directingCredits,
                emptyMessage = "No directing credits available.",
                onMovieClick = onMovieClick
            )
        }
    }
}

@Composable
private fun FilmographySection(
    title: String,
    credits: List<PersonMovieCredit>,
    emptyMessage: String,
    onMovieClick: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            title,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        if (credits.isEmpty()) {
            Text(
                emptyMessage,
                modifier = Modifier.padding(horizontal = 20.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(credits, key = { it.creditId }) { credit ->
                    Column(
                        modifier = Modifier.width(132.dp).clickable {
                            onMovieClick(credit.movieId)
                        },
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        AsyncImage(
                            model = credit.posterPath?.let { "https://image.tmdb.org/t/p/w342$it" },
                            contentDescription = "Poster for ${credit.title}",
                            modifier = Modifier.fillMaxWidth().height(190.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentScale = ContentScale.Crop
                        )
                        Text(
                            credit.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        val detail = credit.releaseDate?.take(4)?.takeIf(String::isNotBlank)
                            ?: credit.character?.takeIf(String::isNotBlank)
                            ?: credit.job.orEmpty()
                        if (detail.isNotBlank()) {
                            Text(
                                detail,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}
