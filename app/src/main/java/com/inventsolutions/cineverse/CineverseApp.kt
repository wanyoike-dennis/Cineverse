package com.inventsolutions.cineverse

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.weight
import androidx.compose.material3.Scaffold
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.inventsolutions.cineverse.core.adaptive.DeviceFormFactor
import com.inventsolutions.cineverse.core.adaptive.rememberDeviceFormFactor
import com.inventsolutions.cineverse.core.designsystem.components.CineverseBottomBar
import com.inventsolutions.cineverse.core.designsystem.components.CineverseTabletNavigationRail
import com.inventsolutions.cineverse.core.designsystem.components.CineverseTvNavigationRail
import com.inventsolutions.cineverse.core.designsystem.components.OfflineStatusBanner
import com.inventsolutions.cineverse.core.navigation.AppDestination
import com.inventsolutions.cineverse.core.preferences.ThemeMode
import com.inventsolutions.cineverse.feature.connectivity.ConnectivityViewModel
import com.inventsolutions.cineverse.feature.details.presentation.MovieDetailsScreen
import com.inventsolutions.cineverse.feature.tvdetails.presentation.TvShowDetailsScreen
import com.inventsolutions.cineverse.feature.explore.presentation.ExploreScreen
import com.inventsolutions.cineverse.feature.home.presentation.HomeScreen
import com.inventsolutions.cineverse.feature.mylist.presentation.MyListScreen
import com.inventsolutions.cineverse.feature.people.presentation.PersonProfileScreen
import com.inventsolutions.cineverse.feature.player.presentation.PlaybackScreen
import com.inventsolutions.cineverse.feature.player.presentation.YouTubeTrailerScreen
import com.inventsolutions.cineverse.feature.player.presentation.VidApiPlaybackScreen
import com.inventsolutions.cineverse.feature.search.presentation.SearchScreen
import com.inventsolutions.cineverse.feature.settings.presentation.SettingsScreen
import com.inventsolutions.cineverse.feature.settings.presentation.AboutScreen
import com.inventsolutions.cineverse.feature.settings.presentation.PrivacyScreen

@Composable
fun CineverseApp(
    themeMode: ThemeMode,
    onThemeModeSelected: (ThemeMode) -> Unit
) {
    val connectivityViewModel: ConnectivityViewModel = hiltViewModel()
    val isOnline by connectivityViewModel.isOnline.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val deviceFormFactor = rememberDeviceFormFactor()
    val showPrimaryNavigation = currentRoute != AppDestination.MovieDetails &&
        currentRoute != AppDestination.TvShowDetails &&
        currentRoute != AppDestination.PersonProfile &&
        currentRoute != AppDestination.About &&
        currentRoute != AppDestination.Privacy &&
        currentRoute != AppDestination.Player &&
        currentRoute != AppDestination.YouTubeTrailer &&
        currentRoute != AppDestination.VidApiPlayer

    Scaffold(
        topBar = {
            if (isOnline == false) {
                OfflineStatusBanner(modifier = Modifier.statusBarsPadding())
            }
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (deviceFormFactor == DeviceFormFactor.PHONE && showPrimaryNavigation) {
                CineverseBottomBar(
                    currentRoute = currentRoute,
                    onDestinationClick = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            if (showPrimaryNavigation) when (deviceFormFactor) {
                DeviceFormFactor.PHONE -> Unit
                DeviceFormFactor.TABLET -> CineverseTabletNavigationRail(
                    currentRoute = currentRoute,
                    onDestinationClick = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
                DeviceFormFactor.TV -> CineverseTvNavigationRail(
                    currentRoute = currentRoute,
                    onDestinationClick = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        NavHost(
            navController = navController,
            startDestination = AppDestination.Home,
            modifier = Modifier.weight(1f),
            enterTransition = {
                fadeIn(animationSpec = tween(180)) +
                    slideInHorizontally(
                        initialOffsetX = { fullWidth -> fullWidth / 16 },
                        animationSpec = tween(220)
                    )
            },
            exitTransition = {
                fadeOut(animationSpec = tween(120)) +
                    slideOutHorizontally(
                        targetOffsetX = { fullWidth -> -fullWidth / 24 },
                        animationSpec = tween(160)
                    )
            },
            popEnterTransition = {
                fadeIn(animationSpec = tween(180)) +
                    slideInHorizontally(
                        initialOffsetX = { fullWidth -> -fullWidth / 24 },
                        animationSpec = tween(220)
                    )
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(120)) +
                    slideOutHorizontally(
                        targetOffsetX = { fullWidth -> fullWidth / 16 },
                        animationSpec = tween(160)
                    )
            }
        ) {
            composable(route = AppDestination.Home) {
                HomeScreen(
                    onMovieClick = { movieId -> navController.navigate(AppDestination.movieDetails(movieId)) },
                    onTvShowClick = { tvShowId -> navController.navigate(AppDestination.tvShowDetails(tvShowId)) }
                )
            }
            composable(route = AppDestination.Explore) {
                ExploreScreen(
                    onMovieClick = { movieId -> navController.navigate(AppDestination.movieDetails(movieId)) },
                    onTvShowClick = { tvShowId -> navController.navigate(AppDestination.tvShowDetails(tvShowId)) }
                )
            }
            composable(route = AppDestination.Search) {
                SearchScreen(
                    onMovieClick = { movieId -> navController.navigate(AppDestination.movieDetails(movieId)) },
                    onPersonClick = { personId -> navController.navigate(AppDestination.personProfile(personId)) }
                )
            }
            composable(route = AppDestination.MyList) {
                MyListScreen(
                    onMovieClick = { movieId -> navController.navigate(AppDestination.movieDetails(movieId)) },
                    onTvShowClick = { tvShowId -> navController.navigate(AppDestination.tvShowDetails(tvShowId)) },
                    onExploreClick = { navController.navigate(AppDestination.Explore) }
                )
            }
            composable(route = AppDestination.Settings) {
                SettingsScreen(
                    themeMode = themeMode,
                    onThemeModeSelected = onThemeModeSelected,
                    onAboutClick = { navController.navigate(AppDestination.About) },
                    onPrivacyClick = { navController.navigate(AppDestination.Privacy) },
                    onMedia3TestClick = {
                        navController.navigate(
                            AppDestination.player(
                                "https://storage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                                "Media3 player test"
                            )
                        )
                    },
                    modifier = if (isOnline == false) Modifier else Modifier.statusBarsPadding()
                )
            }
            composable(route = AppDestination.About) {
                AboutScreen(onBack = { navController.popBackStack() })
            }
            composable(route = AppDestination.Privacy) {
                PrivacyScreen(onBack = { navController.popBackStack() })
            }
            composable(
                route = AppDestination.PersonProfile,
                arguments = listOf(navArgument("personId") { type = NavType.IntType })
            ) {
                PersonProfileScreen(
                    onBack = { navController.popBackStack() },
                    onMovieClick = { movieId -> navController.navigate(AppDestination.movieDetails(movieId)) }
                )
            }
            composable(
                route = AppDestination.MovieDetails,
                arguments = listOf(navArgument("movieId") { type = NavType.IntType })
            ) {
                MovieDetailsScreen(
                    onBack = { navController.popBackStack() },
                    onMovieClick = { movieId -> navController.navigate(AppDestination.movieDetails(movieId)) },
                    onTrailerClick = { videoId, title ->
                        navController.navigate(AppDestination.youTubeTrailer(videoId, title))
                    },
                    onPlayMovie = { movieId, title ->
                        navController.navigate(AppDestination.vidApiPlayback(movieId, "movie", title))
                    }
                )
            }
            composable(
                route = AppDestination.Player,
                arguments = listOf(
                    navArgument("mediaUrl") { type = NavType.StringType; defaultValue = "" },
                    navArgument("title") { type = NavType.StringType; defaultValue = "" }
                )
            ) {
                PlaybackScreen(onBack = { navController.popBackStack() })
            }
            composable(
                route = AppDestination.YouTubeTrailer,
                arguments = listOf(
                    navArgument("videoId") { type = NavType.StringType },
                    navArgument("title") { type = NavType.StringType; defaultValue = "" }
                )
            ) { entry ->
                YouTubeTrailerScreen(
                    videoId = entry.arguments?.getString("videoId").orEmpty(),
                    title = entry.arguments?.getString("title").orEmpty(),
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = AppDestination.VidApiPlayer,
                arguments = listOf(
                    navArgument("tmdbId") { type = NavType.IntType },
                    navArgument("mediaType") { type = NavType.StringType; defaultValue = "movie" },
                    navArgument("title") { type = NavType.StringType; defaultValue = "" },
                    navArgument("season") { type = NavType.IntType; defaultValue = 0 },
                    navArgument("episode") { type = NavType.IntType; defaultValue = 0 }
                )
            ) { entry ->
                VidApiPlaybackScreen(
                    tmdbId = entry.arguments?.getInt("tmdbId") ?: 0,
                    mediaType = entry.arguments?.getString("mediaType").orEmpty(),
                    title = entry.arguments?.getString("title").orEmpty(),
                    season = entry.arguments?.getInt("season")?.takeIf { it > 0 },
                    episode = entry.arguments?.getInt("episode")?.takeIf { it > 0 },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = AppDestination.TvShowDetails,
                arguments = listOf(navArgument("tvShowId") { type = NavType.IntType })
            ) {
                TvShowDetailsScreen(
                    onBack = { navController.popBackStack() },
                    onTvShowClick = { tvShowId -> navController.navigate(AppDestination.tvShowDetails(tvShowId)) },
                    onPlayEpisode = { tvShowId, showTitle, season, episode, episodeTitle ->
                        navController.navigate(AppDestination.vidApiPlayback(tvShowId, "tv", "$showTitle • $episodeTitle", season, episode))
                    }
                )
            }
        }
        }
    }
}
