package com.dynaisle.app.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dynaisle.app.ui.screens.DiagnosticsScreen
import com.dynaisle.app.ui.screens.HomeScreen

/**
 * Directive §16 Phase 2 "Navigation". Two real destinations (Home, Diagnostics) — enough to
 * prove the navigation graph works end-to-end; the rest of §7.2's screens (Island Studio,
 * Themes, Settings, Onboarding) are added as Phase 3 actually builds each one, not stubbed here
 * as empty routes ahead of time.
 */
object Routes {
    const val HOME = "home"
    const val DIAGNOSTICS = "diagnostics"
}

@Composable
fun AppNavHost(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(onOpenDiagnostics = { navController.navigate(Routes.DIAGNOSTICS) })
        }
        composable(Routes.DIAGNOSTICS) {
            DiagnosticsScreen()
        }
    }
}
