package com.example.myapplication

import com.example.myapplication.ui.navigation.Destination
import com.example.myapplication.ui.navigation.bottomNavDestinations
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Sanity checks for the step-1 navigation scaffold: all four screens are
 * registered exactly once, with unique routes, for the bottom nav bar.
 */
class NavigationDestinationsTest {

    @Test
    fun `bottom nav contains exactly four destinations`() {
        assertEquals(4, bottomNavDestinations.size)
    }

    @Test
    fun `bottom nav routes are unique`() {
        val routes = bottomNavDestinations.map { it.route }
        assertEquals(routes.size, routes.distinct().size)
    }

    @Test
    fun `bottom nav includes all four expected screens`() {
        val routes = bottomNavDestinations.map { it.route }
        assertTrue(routes.containsAll(listOf(
            Destination.Landing.route,
            Destination.Activity.route,
            Destination.Statistics.route,
            Destination.Settings.route
        )))
    }
}
