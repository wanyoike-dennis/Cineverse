package com.inventsolutions.cineverse.feature.home.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.inventsolutions.cineverse.core.designsystem.components.cineverseTvFocusable
import com.inventsolutions.cineverse.domain.model.Movie

@Composable
fun FeaturedMovieCard(movie: Movie, onClick: () -> Unit = {}) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.985f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "featuredPressScale"
    )
    val cardShape = RoundedCornerShape(22.dp)
    val imageFallback = ColorPainter(MaterialTheme.colorScheme.surfaceVariant)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(310.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            // Keep the focus decoration outside the artwork clipping and
            // observe focus before clickable creates its focus target.
            .cineverseTvFocusable()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick
            )
            .background(MaterialTheme.colorScheme.surfaceVariant, cardShape)
    ) {
        val backdropUrl = movie.backdropPath?.let {
            "https://image.tmdb.org/t/p/w1280$it"
        } ?: movie.posterPath?.let {
            "https://image.tmdb.org/t/p/w780$it"
        }

        if (backdropUrl != null) {
            AsyncImage(
                model = backdropUrl,
                contentDescription = "Featured movie artwork for ${movie.title}",
                contentScale = ContentScale.Crop,
                placeholder = imageFallback,
                error = imageFallback,
                modifier = Modifier.matchParentSize().clip(cardShape)
            )
        }

        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(cardShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.18f),
                            Color.Black.copy(alpha = 0.94f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "FEATURED TODAY",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = movie.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = buildString {
                    append("★  %.1f".format(movie.voteAverage))
                    movie.releaseDate?.take(4)?.takeIf(String::isNotBlank)?.let {
                        append("    •    ")
                        append(it)
                    }
                },
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (movie.overview.isNotBlank()) {
                Text(
                    text = movie.overview,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.9f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
