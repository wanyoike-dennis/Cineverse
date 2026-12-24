package com.inventsolutions.cineverse.core.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.PersonSearch
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

enum class DiscoveryMediaType {
    MOVIES,
    TV_SHOWS
}

@Composable
fun MediaTypeSelector(
    selected: DiscoveryMediaType,
    onSelected: (DiscoveryMediaType) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    secondLabel: String = "TV Shows",
    secondIcon: ImageVector = Icons.Outlined.Tv
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(if (compact) 11.dp else 18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
    ) {
        Row(
            modifier = Modifier.padding(if (compact) 0.dp else 4.dp),
            horizontalArrangement = Arrangement.spacedBy(if (compact) 0.dp else 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DiscoveryMediaType.entries.forEach { mediaType ->
                val isSelected = selected == mediaType
                val containerColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0f)
                    },
                    label = "mediaSelectorContainer"
                )
                val contentColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    label = "mediaSelectorContent"
                )

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(if (compact) 11.dp else 14.dp))
                        .clickable(role = Role.Tab) { onSelected(mediaType) },
                    shape = RoundedCornerShape(if (compact) 11.dp else 14.dp),
                    color = containerColor
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = if (compact) 5.dp else 12.dp,
                            vertical = if (compact) 7.dp else 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!compact) {
                            Icon(
                                imageVector = when (mediaType) {
                                    DiscoveryMediaType.MOVIES -> Icons.Outlined.Movie
                                    DiscoveryMediaType.TV_SHOWS -> secondIcon
                                },
                                contentDescription = null,
                                modifier = Modifier.size(19.dp),
                                tint = contentColor
                            )
                        }
                        Text(
                            text = when (mediaType) {
                                DiscoveryMediaType.MOVIES -> "Movies"
                                DiscoveryMediaType.TV_SHOWS -> secondLabel
                            },
                            modifier = Modifier.padding(start = if (compact) 0.dp else 8.dp),
                            style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelLarge,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = contentColor
                        )
                    }
                }
            }
        }
    }
}
