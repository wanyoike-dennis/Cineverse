package com.inventsolutions.cineverse

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.inventsolutions.cineverse.core.navigation.AppDestination
import com.inventsolutions.cineverse.feature.details.presentation.MovieDetailsScreen
import com.inventsolutions.cineverse.feature.explore.presentation.ExploreScreen
import com.inventsolutions.cineverse.feature.home.presentation.HomeScreen
import com.inventsolutions.cineverse.feature.search.presentation.SearchScreen

@Composable
fun CineverseApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (currentRoute != AppDestination.MovieDetails) {
                NavigationBar {
                    MainNavigationItem.entries.forEach { destination ->
                        NavigationBarItem(
                            selected = currentRoute == destination.route,
                            onClick = {
                                navController.navigate(destination.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Text(destination.symbol) },
                            label = { Text(destination.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppDestination.Home,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(route = AppDestination.Home) {
                HomeScreen(
                    onMovieClick = { movieId ->
                        navController.navigate(AppDestination.movieDetails(movieId))
                    }
                )
            }
            composable(route = AppDestination.Explore) {
                ExploreScreen(
                    onMovieClick = { movieId ->
                        navController.navigate(AppDestination.movieDetails(movieId))
                    }
                )
            }
            composable(route = AppDestination.Search) {
                SearchScreen(
                    onMovieClick = { movieId ->
                        navController.navigate(AppDestination.movieDetails(movieId))
                    }
                )
            }
            composable(
                route = AppDestination.MovieDetails,
                arguments = listOf(navArgument("movieId") { type = NavType.IntType })
            ) {
                MovieDetailsScreen(
                    onBack = { navController.popBackStack() },
                    onMovieClick = { movieId ->
                        navController.navigate(AppDestination.movieDetails(movieId))
                    }
                )
            }
        }
    }
}

private enum class MainNavigationItem(
    val route: String,
    val label: String,
    val symbol: String
) {
    HOME(AppDestination.Home, "Home", "⌂"),
    EXPLORE(AppDestination.Explore, "Explore", "◈"),
    SEARCH(AppDestination.Search, "Search", "⌕")
}
