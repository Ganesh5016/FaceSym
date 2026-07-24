package com.facesym.ai.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.runtime.Composable
import androidx.navigation.*
import androidx.navigation.compose.*
import com.facesym.ai.ui.screens.*

sealed class Screen(val route: String) {
    object Splash       : Screen("splash")
    object Onboarding   : Screen("onboarding")
    object Home         : Screen("home")
    object Camera       : Screen("camera")
    object Result       : Screen("result/{scanId}") {
        fun createRoute(scanId: Long) = "result/$scanId"
    }
    object Heatmap      : Screen("heatmap/{scanId}") {
        fun createRoute(scanId: Long) = "heatmap/$scanId"
    }
    object Visualization: Screen("visualization/{scanId}") {
        fun createRoute(scanId: Long) = "visualization/$scanId"
    }
    object Progress     : Screen("progress")
    object Settings     : Screen("settings")
}

@Composable
fun FaceSymNavHost(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        enterTransition = {
            fadeIn(animationSpec = tween(300)) +
                    slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(300))
        },
        exitTransition = {
            fadeOut(animationSpec = tween(200)) +
                    slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(300))
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(300)) +
                    slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(300))
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(200)) +
                    slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(300))
        }
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onFinish = {
                    navController.navigate(Screen.Onboarding.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onFinish = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Home.route) {
            HomeScreen(
                onStartScan = { navController.navigate(Screen.Camera.route) },
                onViewProgress = { navController.navigate(Screen.Progress.route) },
                onSettings = { navController.navigate(Screen.Settings.route) },
                onViewResult = { id -> navController.navigate(Screen.Result.createRoute(id)) }
            )
        }
        composable(Screen.Camera.route) {
            CameraScreen(
                onBack = { navController.popBackStack() },
                onScanComplete = { scanId ->
                    navController.navigate(Screen.Result.createRoute(scanId)) {
                        popUpTo(Screen.Camera.route) { inclusive = true }
                    }
                }
            )
        }
        composable(
            route = Screen.Result.route,
            arguments = listOf(navArgument("scanId") { type = NavType.LongType })
        ) { backStack ->
            val scanId = backStack.arguments?.getLong("scanId") ?: 0L
            ResultScreen(
                scanId = scanId,
                onBack = { navController.popBackStack() },
                onViewHeatmap = { navController.navigate(Screen.Heatmap.createRoute(scanId)) },
                onView3D = { navController.navigate(Screen.Visualization.createRoute(scanId)) }
            )
        }
        composable(
            route = Screen.Heatmap.route,
            arguments = listOf(navArgument("scanId") { type = NavType.LongType })
        ) { backStack ->
            val scanId = backStack.arguments?.getLong("scanId") ?: 0L
            HeatmapScreen(scanId = scanId, onBack = { navController.popBackStack() })
        }
        composable(
            route = Screen.Visualization.route,
            arguments = listOf(navArgument("scanId") { type = NavType.LongType })
        ) { backStack ->
            val scanId = backStack.arguments?.getLong("scanId") ?: 0L
            VisualizationScreen(scanId = scanId, onBack = { navController.popBackStack() })
        }
        composable(Screen.Progress.route) {
            ProgressScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Settings.route) {
            SettingsScreen(onBack = { navController.popBackStack() })
        }
    }
}
