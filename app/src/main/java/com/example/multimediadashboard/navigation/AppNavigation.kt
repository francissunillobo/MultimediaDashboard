package com.pkg.multimediadashboard.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.pkg.multimediadashboard.presentation.dashboard.DashboardScreen
import com.pkg.multimediadashboard.presentation.music.MusicScreen
import com.pkg.multimediadashboard.presentation.notification.NotificationsScreen
import com.pkg.multimediadashboard.presentation.settings.SettingsScreen
import com.pkg.multimediadashboard.ui.theme.CarCyan
import com.pkg.multimediadashboard.ui.theme.CarMuted
import com.pkg.multimediadashboard.ui.theme.CarSurface

/** Pairs a [Screen] route with its bottom-bar icon and label. */
private data class BottomNavItem(
    val screen: Screen,
    val icon: ImageVector,
    val label: String
)

private val bottomNavItems = listOf(
    BottomNavItem(Screen.Dashboard,     Icons.Default.Dashboard,           "Dashboard"),
    BottomNavItem(Screen.Music,         Icons.Default.MusicNote,           "Music"),
    BottomNavItem(Screen.Notifications, Icons.Default.NotificationsActive, "Alerts"),
    BottomNavItem(Screen.Settings,      Icons.Default.Settings,            "Settings"),
)

/**
 * Root composable that hosts the [NavHost] and the persistent [NavigationBar].
 *
 * Demonstrates:
 * - Navigation Compose (NavHost / NavController)
 * - Animated screen transitions
 * - currentBackStackEntryAsState for highlighting the active tab
 */
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = { CarBottomBar(navController) } ,
        content = { innerPadding ->
            NavHost(
                navController    = navController,
                startDestination = Screen.Dashboard.route,
                // Slide in from the right, slide out to the left
                enterTransition  = {
                    slideIntoContainer(
                        towards  = AnimatedContentTransitionScope.SlideDirection.Start,
                        animationSpec = tween(300)
                    )
                },
                exitTransition   = {
                    slideOutOfContainer(
                        towards  = AnimatedContentTransitionScope.SlideDirection.Start,
                        animationSpec = tween(300)
                    )
                },
                popEnterTransition = {
                    slideIntoContainer(
                        towards  = AnimatedContentTransitionScope.SlideDirection.End,
                        animationSpec = tween(300)
                    )
                },
                popExitTransition  = {
                    slideOutOfContainer(
                        towards  = AnimatedContentTransitionScope.SlideDirection.End,
                        animationSpec = tween(300)
                    )
                }
            ) {
                composable(Screen.Dashboard.route)     { DashboardScreen(innerPadding) }
                composable(Screen.Music.route)         { MusicScreen(innerPadding) }
                composable(Screen.Notifications.route) { NotificationsScreen(innerPadding) }
                composable(Screen.Settings.route)      { SettingsScreen(innerPadding) }
            }
        }
    )
}

@Composable
private fun CarBottomBar(navController: NavController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute   = backStackEntry?.destination?.route

    NavigationBar(containerColor = CarSurface) {
        bottomNavItems.forEach { item ->
            NavigationBarItem(
                selected  = currentRoute == item.screen.route,
                onClick   = {
                    if (currentRoute != item.screen.route) {
                        navController.navigate(item.screen.route) {
                            // Avoid building a large back stack
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState    = true
                        }
                    }
                },
                icon      = { Icon(item.icon, contentDescription = item.label) },
                label     = { Text(item.label) },
                colors    = NavigationBarItemDefaults.colors(
                    selectedIconColor   = CarCyan,
                    selectedTextColor   = CarCyan,
                    unselectedIconColor = CarMuted,
                    unselectedTextColor = CarMuted,
                    indicatorColor      = CarSurface
                )
            )
        }
    }
}
