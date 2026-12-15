package com.inventsolutions.cineverse.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.inventsolutions.cineverse.core.navigation.AppDestination

private val NavigationOrange = androidx.compose.ui.graphics.Color(0xFFF04B16)

@Composable
fun CineverseBottomBar(
    currentRoute: String?,
    onDestinationClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxWidth().navigationBarsPadding()
            .padding(start = 12.dp, end = 12.dp, top = 14.dp, bottom = 8.dp).height(70.dp)
    ) {
        Surface(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(62.dp)
                .shadow(elevation = 12.dp, shape = RoundedCornerShape(20.dp)),
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ActiveNavigationItem("Home", Icons.Outlined.Home, currentRoute == AppDestination.Home, Modifier.weight(1f)) { onDestinationClick(AppDestination.Home) }
                ActiveNavigationItem("Search", Icons.Outlined.Search, currentRoute == AppDestination.Search, Modifier.weight(1f)) { onDestinationClick(AppDestination.Search) }
                Spacer(Modifier.weight(1f))
                ActiveNavigationItem("My List", Icons.Outlined.BookmarkBorder, currentRoute == AppDestination.MyList, Modifier.weight(1f)) { onDestinationClick(AppDestination.MyList) }
                ActiveNavigationItem("Settings", Icons.Outlined.Settings, currentRoute == AppDestination.Settings, Modifier.weight(1f)) { onDestinationClick(AppDestination.Settings) }
            }
        }
        Surface(
            onClick = { onDestinationClick(AppDestination.Explore) },
            modifier = Modifier.align(Alignment.TopCenter).size(64.dp).offset(y = (-2).dp)
                .semantics { contentDescription = "Explore" },
            shape = CircleShape,
            color = NavigationOrange,
            border = BorderStroke(4.dp, MaterialTheme.colorScheme.surface),
            shadowElevation = 10.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Videocam, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
            }
        }
    }
}

@Composable
private fun ActiveNavigationItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(modifier = modifier.height(62.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        IconButton(onClick = onClick, modifier = Modifier.size(44.dp).semantics { contentDescription = label }) {
            Icon(icon, contentDescription = null, tint = if (selected) NavigationOrange else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(23.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) NavigationOrange else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}
