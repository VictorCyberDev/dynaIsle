package com.dynaisle.app.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dynaisle.app.ui.screens.DiagnosticsScreen
import com.dynaisle.app.ui.screens.HomeScreen
import com.dynaisle.app.ui.screens.IslandStudioScreen
import com.dynaisle.app.ui.screens.OnboardingScreen
import com.dynaisle.app.ui.screens.SettingsScreen

/**
 * Directive §16 Phase 2 "Navigation", extended in Phase 3 with the remaining §7.2 screens
 * (Onboarding, Settings, Island Studio) as each one was actually built — not stubbed ahead of
 * time as empty routes.
 */
object Routes {
    const val HOME = "home"
    const val DIAGNOSTICS = "diagnostics"
    const val ONBOARDING = "onboarding"
    const val SETTINGS = "settings"
    const val ISLAND_STUDIO = "island_studio"
}

@Composable
fun AppNavHost(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                onOpenDiagnostics = { navController.navigate(Routes.DIAGNOSTICS) },
                onOpenOnboarding = { navController.navigate(Routes.ONBOARDING) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                onOpenIslandStudio = { navController.navigate(Routes.ISLAND_STUDIO) },
            )
        }
        composable(Routes.DIAGNOSTICS) {
            DiagnosticsScreen()
        }
        composable(Routes.ONBOARDING) {
            OnboardingScreen()
        }
        composable(Routes.SETTINGS) {
            SettingsScreen()
        }
        composable(Routes.ISLAND_STUDIO) {
            IslandStudioScreen()
        }
    }
}
