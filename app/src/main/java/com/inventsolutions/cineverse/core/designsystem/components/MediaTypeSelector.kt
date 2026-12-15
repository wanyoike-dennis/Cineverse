package com.inventsolutions.cineverse.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

enum class DiscoveryMediaType {
    MOVIES,
    TV_SHOWS
}

@Composable
fun MediaTypeSelector(
    selected: DiscoveryMediaType,
    onSelected: (DiscoveryMediaType) -> Unit,
    modifier: Modifier = Modifier
) {
    SingleChoiceSegmentedButtonRow(
        modifier = modifier.fillMaxWidth()
    ) {
        DiscoveryMediaType.entries.forEachIndexed { index, mediaType ->
            SegmentedButton(
                selected = selected == mediaType,
                onClick = { onSelected(mediaType) },
                shape = SegmentedButtonDefaults.itemShape(
                    index = index,
                    count = DiscoveryMediaType.entries.size
                ),
                label = {
                    Text(
                        when (mediaType) {
                            DiscoveryMediaType.MOVIES -> "Movies"
                            DiscoveryMediaType.TV_SHOWS -> "TV Shows"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            )
        }
    }
}
