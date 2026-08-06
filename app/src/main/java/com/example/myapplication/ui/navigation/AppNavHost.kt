package com.example.myapplication.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.ui.screens.ActivityScreen
import com.example.myapplication.ui.screens.LandingScreen
import com.example.myapplication.ui.screens.SettingsScreen
import com.example.myapplication.ui.screens.StatisticsScreen

/**
 * Root composable: hosts a Scaffold with a bottom NavigationBar and a NavHost
 * that swaps between the four top-level screens. This is the single entry
 * point MainActivity calls into.
 */
@Composable
fun AppNavHost() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            AppBottomBar(navController)
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Destination.Landing.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Destination.Landing.route) {
                LandingScreen()
            }
            composable(Destination.Activity.route) {
                ActivityScreen()
            }
            composable(Destination.Statistics.route) {
                StatisticsScreen()
            }
            composable(Destination.Settings.route) {
                SettingsScreen()
            }
        }
    }
}

@Composable
private fun AppBottomBar(navController: androidx.navigation.NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    NavigationBar {
        bottomNavDestinations.forEach { destination ->
            val selected = currentDestination?.hierarchy?.any { it.route == destination.route } == true
            NavigationBarItem(
                selected = selected,
                onClick = {
                    navController.navigate(destination.route) {
                        // Avoid piling up a huge back stack when hopping between tabs.
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(destination.icon, contentDescription = destination.label) },
                label = { androidx.compose.material3.Text(destination.label) }
            )
        }
    }
}
