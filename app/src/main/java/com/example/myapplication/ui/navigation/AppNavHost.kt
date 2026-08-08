package com.example.myapplication.ui.navigation

import android.net.Uri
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
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myapplication.ui.screens.ActivityScreen
import com.example.myapplication.ui.screens.LandingScreen
import com.example.myapplication.ui.screens.SettingsScreen
import com.example.myapplication.ui.screens.StatisticsScreen
import com.example.myapplication.ui.screens.challenge.ChallengeQuizScreen
import com.example.myapplication.ui.screens.learning.LearningPracticeScreen
import com.example.myapplication.ui.screens.learning.LearningTopicDetailScreen
import com.example.myapplication.ui.screens.learning.LearningTopicsScreen

private const val CHALLENGE_QUIZ_BASE_ROUTE = "challenge_quiz"
private const val CHALLENGE_QUIZ_ROUTE = "$CHALLENGE_QUIZ_BASE_ROUTE/{categoryId}/{categoryName}"
private const val NO_CATEGORY_ID = -1
private const val LEARNING_TOPICS_ROUTE = "learning_topics"
private const val LEARNING_TOPIC_DETAIL_ROUTE = "learning_topic/{topicId}"
private const val LEARNING_PRACTICE_ROUTE = "learning_practice/{topicId}"

private fun learningTopicDetailRoute(topicId: String): String =
    "learning_topic/${Uri.encode(topicId)}"

private fun learningPracticeRoute(topicId: String): String =
    "learning_practice/${Uri.encode(topicId)}"

private fun challengeQuizRoute(categoryId: Int?, categoryName: String): String =
    "$CHALLENGE_QUIZ_BASE_ROUTE/${categoryId ?: NO_CATEGORY_ID}/${Uri.encode(categoryName)}"

/**
 * Root composable: hosts a Scaffold with a bottom NavigationBar and a NavHost
 * that swaps between the four top-level screens, plus the (non-bottom-nav)
 * Challenge quiz screen reached from the Activity tab.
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
                ActivityScreen(
                    onNavigateToLearning = {
                        navController.navigate(LEARNING_TOPICS_ROUTE)
                    },
                    onNavigateToChallenge = { categoryId, categoryName ->
                        navController.navigate(
                            challengeQuizRoute(
                                categoryId,
                                categoryName
                            )
                        )
                    }
                )
            }

            composable(LEARNING_TOPICS_ROUTE) {
                LearningTopicsScreen(
                    onOpenTopic = { topicId ->
                        navController.navigate(
                            learningTopicDetailRoute(topicId)
                        )
                    },
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(
                route = LEARNING_TOPIC_DETAIL_ROUTE,
                arguments = listOf(
                    navArgument("topicId") {
                        type = NavType.StringType
                    }
                )
            ) { backStackEntry ->

                val topicId =
                    backStackEntry.arguments?.getString("topicId")
                        ?: return@composable

                LearningTopicDetailScreen(
                    topicId = topicId,
                    onStartPractice = {
                        navController.navigate(
                            learningPracticeRoute(topicId)
                        )
                    },
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(
                route = LEARNING_PRACTICE_ROUTE,
                arguments = listOf(
                    navArgument("topicId") {
                        type = NavType.StringType
                    }
                )
            ) { backStackEntry ->

                val topicId =
                    backStackEntry.arguments?.getString("topicId")
                        ?: return@composable

                LearningPracticeScreen(
                    topicId = topicId,
                    onFinish = {
                        navController.popBackStack()
                    }
                )
            }


            composable(Destination.Statistics.route) {
                StatisticsScreen()
            }

            composable(Destination.Settings.route) {
                SettingsScreen()
            }

            composable(
                route = CHALLENGE_QUIZ_ROUTE,
                arguments = listOf(
                    navArgument("categoryId") {
                        type = NavType.IntType
                    },
                    navArgument("categoryName") {
                        type = NavType.StringType
                    }
                )
            ) { backStackEntry ->

                val categoryId = backStackEntry.arguments
                    ?.getInt("categoryId")
                    ?.takeIf { it != NO_CATEGORY_ID }

                val categoryName =
                    backStackEntry.arguments
                        ?.getString("categoryName")
                        ?: "Random"

                ChallengeQuizScreen(
                    categoryId = categoryId,
                    categoryName = categoryName,
                    onFinish = {
                        navController.popBackStack()
                    }
                )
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