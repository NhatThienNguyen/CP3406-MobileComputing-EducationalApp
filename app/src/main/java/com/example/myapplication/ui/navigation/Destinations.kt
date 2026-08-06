package com.example.myapplication.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Every top-level screen the app can navigate to, plus the info the bottom
 * navigation bar needs to render itself (route, label, icon).
 */
sealed class Destination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    data object Landing : Destination("landing", "Home", Icons.Filled.Home)
    data object Activity : Destination("activity", "Activity", Icons.Filled.PlayArrow)
    data object Statistics : Destination("statistics", "Stats", Icons.Filled.BarChart)
    data object Settings : Destination("settings", "Settings", Icons.Filled.Settings)
}

val bottomNavDestinations = listOf(
    Destination.Landing,
    Destination.Activity,
    Destination.Statistics,
    Destination.Settings
)
