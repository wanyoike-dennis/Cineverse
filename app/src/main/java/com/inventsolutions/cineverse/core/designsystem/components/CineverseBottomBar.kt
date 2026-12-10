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
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.inventsolutions.cineverse.core.navigation.AppDestination

private val NavigationBlack = Color(0xFF050505)
private val NavigationOrange = Color(0xFFF04B16)
private val NavigationMuted = Color(0xFF858585)

@Composable
fun CineverseBottomBar(
    currentRoute: String?,
    onDestinationClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 12.dp, end = 12.dp, top = 14.dp, bottom = 8.dp)
            .height(70.dp)
    ) {
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(62.dp)
                .shadow(elevation = 12.dp, shape = RoundedCornerShape(20.dp)),
            color = NavigationBlack,
            shape = RoundedCornerShape(20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ActiveNavigationItem(
                    label = "Home",
                    icon = Icons.Outlined.Home,
                    selected = currentRoute == AppDestination.Home,
                    modifier = Modifier.weight(1f),
                    onClick = { onDestinationClick(AppDestination.Home) }
                )
                ActiveNavigationItem(
                    label = "Search",
                    icon = Icons.Outlined.Search,
                    selected = currentRoute == AppDestination.Search,
                    modifier = Modifier.weight(1f),
                    onClick = { onDestinationClick(AppDestination.Search) }
                )

                Spacer(Modifier.weight(1f))

                FutureNavigationItem(
                    label = "My List",
                    icon = Icons.Outlined.BookmarkBorder,
                    modifier = Modifier.weight(1f)
                )
                FutureNavigationItem(
                    label = "Settings",
                    icon = Icons.Outlined.Settings,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Surface(
            onClick = { onDestinationClick(AppDestination.Explore) },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(64.dp)
                .offset(y = (-2).dp)
                .semantics { contentDescription = "Explore" },
            shape = CircleShape,
            color = NavigationOrange,
            border = BorderStroke(4.dp, Color.White),
            shadowElevation = 10.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.Videocam,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )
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
    Column(
        modifier = modifier.height(62.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.size(44.dp).semantics {
                contentDescription = label
            }
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) NavigationOrange else NavigationMuted,
                modifier = Modifier.size(23.dp)
            )
        }
        Box(
            modifier = Modifier
                .padding(top = 1.dp)
                .size(width = 12.dp, height = 3.dp)
                .background(
                    color = if (selected) NavigationOrange else Color.Transparent,
                    shape = CircleShape
                )
        )
    }
}

@Composable
private fun FutureNavigationItem(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .height(62.dp)
            .alpha(0.38f)
            .semantics { contentDescription = "$label coming soon" },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(44.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = NavigationMuted,
                modifier = Modifier.size(23.dp)
            )
        }
        Box(
            modifier = Modifier
                .padding(top = 1.dp)
                .size(width = 12.dp, height = 3.dp)
                .background(Color.Transparent, CircleShape)
        )
    }
}
