package com.pkg.multimediadashboard.navigation

/**
 * Defines every destination in the app.
 * Using a sealed class ensures the compiler catches any missing route at compile time.
 */
sealed class Screen(val route: String) {
    data object Dashboard     : Screen("dashboard")
    data object Music         : Screen("music")
    data object Notifications : Screen("notifications")
    data object Settings      : Screen("settings")
}
