package com.mea.feature_main.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mea.core_data.R as CoreR
import com.mea.core_data.session.QuizMode

const val MAIN_ROUTE = "main"

private const val TAB_HOME = "home"
private const val TAB_STATS = "stats"
private const val TAB_PROFILE = "profile"
private const val MY_WORDS = "my_words"
private const val BADGES = "badges"
private const val SETTINGS = "settings"

private data class Tab(val route: String, val labelRes: Int, val icon: ImageVector)

private val tabs = listOf(
    Tab(TAB_HOME, CoreR.string.home, Icons.Rounded.Home),
    Tab(TAB_STATS, CoreR.string.statistics, Icons.Rounded.BarChart),
    Tab(TAB_PROFILE, CoreR.string.profile, Icons.Rounded.Person),
)

fun NavGraphBuilder.mainScreen(
    onStartFlashcards: () -> Unit,
    onStartQuiz: (QuizMode) -> Unit,
    onStartReview: () -> Unit,
    onStartHardPractice: () -> Unit,
    onLogout: () -> Unit,
) {
    composable(MAIN_ROUTE) {
        MainScreen(onStartFlashcards, onStartQuiz, onStartReview, onStartHardPractice, onLogout)
    }
}

/** Bottom-navigation shell. Its own NavHost holds the tabs plus the My Words detail page. */
@Composable
fun MainScreen(
    onStartFlashcards: () -> Unit,
    onStartQuiz: (QuizMode) -> Unit,
    onStartReview: () -> Unit,
    onStartHardPractice: () -> Unit,
    onLogout: () -> Unit,
) {
    val navController = rememberNavController()
    val currentRoute by navController.currentBackStackEntryAsState()
    val route = currentRoute?.destination?.route

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            // My Words is a detail page with its own back button, so the bar hides there.
            if (route != MY_WORDS && route != BADGES && route != SETTINGS) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = route == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(stringResource(tab.labelRes)) },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.onSurface,
                            ),
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(navController, startDestination = TAB_HOME, modifier = Modifier.padding(padding)) {
            composable(TAB_HOME) {
                HomeRoute(onLearnClick = onStartFlashcards, onQuizClick = onStartQuiz, onReviewClick = onStartReview)
            }
            composable(TAB_STATS) {
                StatsRoute(onPracticeHard = onStartHardPractice)
            }
            composable(TAB_PROFILE) {
                ProfileRoute(
                    onMyWordsClick = { navController.navigate(MY_WORDS) },
                    onBadgesClick = { navController.navigate(BADGES) },
                    onSettingsClick = { navController.navigate(SETTINGS) },
                    onLogoutClick = onLogout,
                )
            }
            composable(SETTINGS) {
                SettingsRoute(onBack = { navController.popBackStack() })
            }
            composable(BADGES) {
                BadgesRoute(onBack = { navController.popBackStack() })
            }
            composable(MY_WORDS) {
                MyWordsRoute(onBack = { navController.popBackStack() })
            }
        }
    }
}
