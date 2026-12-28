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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.inventsolutions.cineverse.core.adaptive.DeviceFormFactor
import com.inventsolutions.cineverse.core.adaptive.rememberDeviceFormFactor
import coil.compose.AsyncImage
import com.inventsolutions.cineverse.core.designsystem.components.cineverseTvFocusable
import com.inventsolutions.cineverse.domain.model.Movie

@Composable
fun MoviePosterCard(
    movie: Movie,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val formFactor = rememberDeviceFormFactor()
    val posterWidth = when (formFactor) {
        DeviceFormFactor.PHONE -> 138.dp
        DeviceFormFactor.TABLET -> 164.dp
        DeviceFormFactor.TV -> 184.dp
    }
    val posterHeight = when (formFactor) {
        DeviceFormFactor.PHONE -> 202.dp
        DeviceFormFactor.TABLET -> 240.dp
        DeviceFormFactor.TV -> 270.dp
    }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = tween(durationMillis = 110),
        label = "posterPressScale"
    )

    Column(
        modifier = modifier
            .width(posterWidth)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            // The focus observer must precede clickable's focus target.
            .cineverseTvFocusable()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick
            ),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val imageFallback = ColorPainter(MaterialTheme.colorScheme.surfaceVariant)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(posterHeight)
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            val posterUrl = movie.posterPath?.let { "https://image.tmdb.org/t/p/w500$it" }
            if (posterUrl != null) {
                AsyncImage(
                    model = posterUrl,
                    contentDescription = "Poster for ${movie.title}",
                    contentScale = ContentScale.Crop,
                    placeholder = imageFallback,
                    error = imageFallback,
                    modifier = Modifier.matchParentSize()
                )
            } else {
                Text(
                    text = "CINEVERSE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Text(
            text = movie.title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = movie.releaseDate?.take(4)?.takeIf(String::isNotBlank)?.let { "★  ${"%.1f".format(movie.voteAverage)}  •  $it" }
                ?: "★  ${"%.1f".format(movie.voteAverage)}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(2.dp))
    }
}
