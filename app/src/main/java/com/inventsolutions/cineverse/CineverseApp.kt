package com.inventsolutions.cineverse

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.inventsolutions.cineverse.core.navigation.AppDestination
import com.inventsolutions.cineverse.feature.home.presentation.FoundationScreen

@Composable
fun CineverseApp() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppDestination.Home
    ) {
        composable(route = AppDestination.Home) {
            FoundationScreen()
        }
    }
}
