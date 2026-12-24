package com.inventsolutions.cineverse.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.inventsolutions.cineverse.core.navigation.AppDestination

private val NavigationOrange = Color(0xFFF04B16)

private data class NavigationItem(
    val label: String,
    val route: String,
    val icon: ImageVector
)

private val navigationItems = listOf(
    NavigationItem("Home", AppDestination.Home, Icons.Outlined.Home),
    NavigationItem("Explore", AppDestination.Explore, Icons.Filled.Videocam),
    NavigationItem("Search", AppDestination.Search, Icons.Outlined.Search),
    NavigationItem("My List", AppDestination.MyList, Icons.Outlined.BookmarkBorder),
    NavigationItem("Settings", AppDestination.Settings, Icons.Outlined.Settings)
)

@Composable
fun CineverseTabletNavigationRail(
    currentRoute: String?,
    onDestinationClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationRail(
        modifier = modifier.fillMaxHeight(),
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        navigationItems.forEach { item ->
            val selected = currentRoute == item.route
            NavigationRailItem(
                selected = selected,
                onClick = { onDestinationClick(item.route) },
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label, maxLines = 1) },
                alwaysShowLabel = false
            )
        }
    }
}

@Composable
fun CineverseTvNavigationRail(
    currentRoute: String?,
    onDestinationClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxHeight(),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 28.dp)
                .size(width = 104.dp, height = 560.dp)
                .focusGroup(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
        ) {
            navigationItems.forEach { item ->
                TvNavigationItem(
                    item = item,
                    selected = currentRoute == item.route,
                    onClick = { onDestinationClick(item.route) }
                )
            }
        }
    }
}

@Composable
private fun TvNavigationItem(
    item: NavigationItem,
    selected: Boolean,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(16.dp)
    val highlighted = selected || focused
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(76.dp)
            .clip(shape)
            .onFocusChanged { focused = it.isFocused }
            .then(
                when {
                    focused -> Modifier.border(BorderStroke(4.dp, NavigationOrange), shape)
                    selected -> Modifier.border(BorderStroke(2.dp, NavigationOrange.copy(alpha = 0.9f)), shape)
                    else -> Modifier
                }
            ),
        shape = shape,
        color = when {
            focused -> NavigationOrange.copy(alpha = 0.24f)
            selected -> NavigationOrange.copy(alpha = 0.13f)
            else -> Color.Transparent
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = null,
                tint = if (highlighted) NavigationOrange else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(27.dp)
            )
            Text(
                text = item.label,
                color = if (highlighted) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1
            )
        }
    }
}
