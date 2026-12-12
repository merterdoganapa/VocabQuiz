package com.mea.feature_main.ui

import kotlinx.coroutines.delay
import com.mea.core_ui.components.Motion
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import com.mea.core_ui.components.ambientBackground
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import com.mea.core_ui.components.LocalBottomBarInset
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import com.mea.core_data.notifications.LaunchDestination
import com.mea.core_data.notifications.LaunchTarget
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
private const val SHOP = "shop"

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
    onStartMatch: () -> Unit = {},
    onStartSpeed: () -> Unit = {},
    onStartSpell: () -> Unit = {},
) {
    composable(MAIN_ROUTE) {
        MainScreen(onStartFlashcards, onStartQuiz, onStartReview, onStartHardPractice, onLogout, onStartMatch, onStartSpeed, onStartSpell)
    }
}

/** Bottom-navigation shell. Its own NavHost holds the tabs plus the My Words detail page. */
/** First-run setup runs once before the tabs; everyone else goes straight in. */
@Composable
fun MainScreen(
    onStartFlashcards: () -> Unit,
    onStartQuiz: (QuizMode) -> Unit,
    onStartReview: () -> Unit,
    onStartHardPractice: () -> Unit,
    onLogout: () -> Unit,
    onStartMatch: () -> Unit = {},
    onStartSpeed: () -> Unit = {},
    onStartSpell: () -> Unit = {},
) {
    val onboarding: OnboardingViewModel = androidx.hilt.navigation.compose.hiltViewModel()
    val done by onboarding.done.collectAsStateWithLifecycle()
    if (!done) {
        OnboardingRoute(onboarding)
    } else {
        // A notification tap names the screen it wants; open it once the tabs are showing.
        val target by LaunchTarget.pending.collectAsStateWithLifecycle()
        LaunchedEffect(target) {
            when (target) {
                LaunchDestination.Learn -> onStartFlashcards()
                LaunchDestination.Review -> onStartReview()
                null -> return@LaunchedEffect
            }
            LaunchTarget.consume()
        }
        val tour = remember { AppTour(onboarding.tourSeen, onboarding::markTourSeen) }
        CompositionLocalProvider(LocalAppTour provides tour) {
            MainTabs(onStartFlashcards, onStartQuiz, onStartReview, onStartHardPractice, onLogout, onStartMatch, onStartSpeed, onStartSpell)
        }
    }
}

@Composable
private fun MainTabs(
    onStartFlashcards: () -> Unit,
    onStartQuiz: (QuizMode) -> Unit,
    onStartReview: () -> Unit,
    onStartHardPractice: () -> Unit,
    onLogout: () -> Unit,
    onStartMatch: () -> Unit = {},
    onStartSpeed: () -> Unit = {},
    onStartSpell: () -> Unit = {},
) {
    val navController = rememberNavController()
    val currentRoute by navController.currentBackStackEntryAsState()
    val route = currentRoute?.destination?.route

    val hazeState = remember { HazeState() }
    val tour = LocalAppTour.current
    fun openTab(target: String) = navController.navigate(target) {
        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
    // The first tour starts once Home has something to point at.
    val heroReady = tour.bounds.containsKey(TOUR_HERO)
    LaunchedEffect(heroReady) {
        if (heroReady && tour.pending && !tour.isRunning) {
            delay(600)
            tour.start()
        }
    }
    // Each stop lives on a tab; go there before lighting it up.
    LaunchedEffect(tour.step) {
        val tab = tour.stop?.tab ?: return@LaunchedEffect
        if (navController.currentDestination?.route != tab) openTab(tab)
    }
    val showBar = route != MY_WORDS && route != BADGES && route != SETTINGS && route != SHOP
    val glassTabs = tabs.map { GlassTab(it.route, stringResource(it.labelRes), it.icon) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
      Box(Modifier.fillMaxSize().ambientBackground()) {
        // Only the top inset is applied: content runs under the floating bar so the glass has something to blur.
        CompositionLocalProvider(LocalBottomBarInset provides if (showBar) GlassTabBarInset + androidx.compose.foundation.layout.WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() else 0.dp) {
        NavHost(
            navController,
            startDestination = TAB_HOME,
            modifier = Modifier.padding(top = padding.calculateTopPadding()).graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                .drawWithContent {
                    drawContent()
                    drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.Black), 0f, 16.dp.toPx()), blendMode = BlendMode.DstIn)
                }
                .haze(hazeState),
            // Moving between tabs slides in the direction of the tab order; pushing a sub-page slides in from the right.
            enterTransition = {
                val dir = tabDirection(initialState.destination.route, targetState.destination.route)
                slideInHorizontally(tween(420, easing = Motion.Arrive)) { it / 5 * dir } + fadeIn(tween(240, delayMillis = 70))
            },
            exitTransition = {
                val dir = tabDirection(initialState.destination.route, targetState.destination.route)
                slideOutHorizontally(tween(220, easing = Motion.Leave)) { -it / 10 * dir } + fadeOut(tween(110))
            },
            popEnterTransition = { slideInHorizontally(tween(420, easing = Motion.Arrive)) { -it / 6 } + fadeIn(tween(240, delayMillis = 70)) },
            popExitTransition = { slideOutHorizontally(tween(260, easing = Motion.Leave)) { it / 6 } + fadeOut(tween(160)) },
        ) {
            composable(TAB_HOME) {
                HomeRoute(onLearnClick = onStartFlashcards, onQuizClick = onStartQuiz, onReviewClick = onStartReview, onMatchClick = onStartMatch, onSpeedClick = onStartSpeed, onSpellClick = onStartSpell, onShopClick = { navController.navigate(SHOP) })
            }
            composable(TAB_STATS) {
                StatsRoute(onPracticeHard = onStartHardPractice, onReview = onStartReview)
            }
            composable(TAB_PROFILE) {
                ProfileRoute(
                    onTourClick = { openTab(TAB_HOME); tour.start() },
                    onMyWordsClick = { navController.navigate(MY_WORDS) },
                    onBadgesClick = { navController.navigate(BADGES) },
                    onSettingsClick = { navController.navigate(SETTINGS) },
                    onShopClick = { navController.navigate(SHOP) },
                    onLogoutClick = onLogout,
                )
            }
            composable(SETTINGS) {
                SettingsRoute(onBack = { navController.popBackStack() })
            }
            composable(SHOP) {
                OutfitRoute(onBack = { navController.popBackStack() })
            }
            composable(BADGES) {
                BadgesRoute(onBack = { navController.popBackStack() })
            }
            composable(MY_WORDS) {
                MyWordsRoute(onBack = { navController.popBackStack() })
            }
        }
        }
        val background = MaterialTheme.colorScheme.background
        // A scrim keeps the system navigation keys readable over whatever scrolls behind them.
        val navHeight = androidx.compose.foundation.layout.WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        Box(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(navHeight + 20.dp)
                .background(Brush.verticalGradient(0f to Color.Transparent, 0.45f to background.copy(alpha = 0.92f), 1f to background)),
        )
        if (showBar) {
            GlassTabBar(
                tabs = glassTabs,
                selectedRoute = route,
                hazeState = hazeState,
                onSelect = { openTab(it) },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
        AppTourOverlay(tour)
      }
    }
}

/** +1 when the destination is to the right of the origin in the tab order (or a sub-page), -1 when to the left. */
private fun tabDirection(from: String?, to: String?): Int {
    val order = listOf(TAB_HOME, TAB_STATS, TAB_PROFILE)
    val a = order.indexOf(from)
    val b = order.indexOf(to)
    return if (a >= 0 && b >= 0 && b < a) -1 else 1
}
