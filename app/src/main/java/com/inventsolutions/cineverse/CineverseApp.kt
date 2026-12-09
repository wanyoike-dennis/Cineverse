package com.inventsolutions.cineverse

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.inventsolutions.cineverse.core.navigation.AppDestination
import com.inventsolutions.cineverse.feature.details.presentation.MovieDetailsScreen
import com.inventsolutions.cineverse.feature.home.presentation.HomeScreen

@Composable
fun CineverseApp() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = AppDestination.Home) {
        composable(route = AppDestination.Home) {
            HomeScreen(onMovieClick = { movieId -> navController.navigate(AppDestination.movieDetails(movieId)) })
        }
        composable(route = AppDestination.MovieDetails, arguments = listOf(navArgument("movieId") { type = NavType.IntType })) {
            MovieDetailsScreen(
                onBack = { navController.popBackStack() },
                onMovieClick = { movieId -> navController.navigate(AppDestination.movieDetails(movieId)) }
            )
        }
    }
}
