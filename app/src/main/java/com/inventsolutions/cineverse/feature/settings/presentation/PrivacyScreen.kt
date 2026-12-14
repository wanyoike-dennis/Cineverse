package com.inventsolutions.cineverse.feature.settings.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PrivacyScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TextButton(onClick = onBack) { Text("Back to Settings") }
                Text("Privacy", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "How Cineverse handles information in this version of the app.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item {
            PrivacySection(
                title = "No Cineverse account required",
                body = "You can use the current Cineverse app without creating an account or signing in. Personal collections are not currently synchronized to a Cineverse cloud account."
            )
        }
        item {
            PrivacySection(
                title = "Information stored on your device",
                body = "Cineverse stores recent searches (up to 10), your favourites, watchlist, watched status, personal ratings, and cached movie listings on your device. These features use Android app storage, DataStore, and the local Room database."
            )
        }
        item {
            PrivacySection(
                title = "Information sent to TMDB",
                body = "Cineverse connects to The Movie Database (TMDB) to retrieve movie, cast, crew, and related discovery information. Search terms and request details needed to provide results are sent to TMDB. TMDB handles those requests under its own terms and privacy practices."
            )
        }
        item {
            PrivacySection(
                title = "Your choices",
                body = "Use Settings to clear recent search history or cached movie data. Clearing cached movie data does not remove favourites, watchlist entries, watched status, or personal ratings. To remove all app data, use the app storage controls in Android Settings or uninstall Cineverse."
            )
        }
        item {
            PrivacySection(
                title = "Device backups",
                body = "Android backup and device-transfer behavior is controlled by Android and your device settings. Review your device's backup settings if you want to manage whether app data is included."
            )
        }
        item {
            PrivacySection(
                title = "Changes to this information",
                body = "This page describes the current app behavior. It will be updated if Cineverse adds accounts, cloud synchronization, or other features that change how information is handled."
            )
        }
        item {
            Text(
                "For more information about TMDB, visit themoviedb.org.",
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PrivacySection(
    title: String,
    body: String
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
