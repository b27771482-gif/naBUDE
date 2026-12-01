package com.nabude.app.navigation

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.nabude.app.R
import com.nabude.app.feature.device.DeviceScreen
import com.nabude.app.feature.home.HomeScreen
import com.nabude.app.feature.presets.PresetsScreen
import com.nabude.app.feature.settings.SettingsScreen
import com.nabude.app.feature.tools.ToolsScreen

enum class TopDestination(val route: String, @StringRes val label: Int, val icon: ImageVector) {
    Home("home", R.string.nav_home, Icons.Filled.Home),
    Tools("tools", R.string.nav_tools, Icons.Filled.Build),
    Presets("presets", R.string.nav_presets, Icons.Filled.Star),
    Device("device", R.string.nav_device, Icons.Filled.Info),
    Settings("settings", R.string.nav_settings, Icons.Filled.Settings),
}

private fun NavHostController.navigateTopLevel(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun NaBudeRoot(animationsEnabled: Boolean) {
    val navController = rememberNavController()
    val snackbar = remember { SnackbarHostState() }
    val backStack by navController.currentBackStackEntryAsState()
    val destination = backStack?.destination

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                TopDestination.entries.forEach { item ->
                    val selected = destination?.hierarchy?.any { it.route == item.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = { navController.navigateTopLevel(item.route) },
                        icon = { Icon(item.icon, contentDescription = null) },
                        label = { Text(stringResource(item.label), maxLines = 1) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                            selectedTextColor = MaterialTheme.colorScheme.secondary,
                            indicatorColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                    )
                }
            }
        },
    ) { padding ->
        val enter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
            if (animationsEnabled) fadeIn(tween(260)) + slideInVertically(tween(260)) { it / 24 } else EnterTransition.None
        }
        val exit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
            if (animationsEnabled) fadeOut(tween(160)) else ExitTransition.None
        }
        NavHost(
            navController = navController,
            startDestination = TopDestination.Home.route,
            modifier = Modifier.padding(padding),
            enterTransition = enter,
            exitTransition = exit,
            popEnterTransition = enter,
            popExitTransition = exit,
        ) {
            composable(TopDestination.Home.route) {
                HomeScreen(
                    onOpenSettings = { navController.navigateTopLevel(TopDestination.Settings.route) },
                    onOpenPresets = { navController.navigateTopLevel(TopDestination.Presets.route) },
                )
            }
            composable(TopDestination.Tools.route) { ToolsScreen() }
            composable(TopDestination.Presets.route) { PresetsScreen(snackbar) }
            composable(TopDestination.Device.route) { DeviceScreen() }
            composable(TopDestination.Settings.route) { SettingsScreen(snackbar) }
        }
    }
}
