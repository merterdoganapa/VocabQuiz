package com.mea.vocabquiz.navigation

import android.os.Bundle
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.navigation.NavController
import com.mea.core_data.Analytics
import com.mea.core_data.NoAnalytics
import com.mea.core_ui.components.Motion
import com.mea.feature_auth.ui.LOGIN_ROUTE
import androidx.compose.animation.scaleOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.mea.feature_auth.ui.loginRoute
import com.mea.feature_auth.ui.loginScreen
import com.mea.feature_flashcards.ui.FLASHCARDS_ROUTE
import com.mea.feature_flashcards.ui.HARD_ROUTE
import com.mea.feature_flashcards.ui.REVIEW_ROUTE
import com.mea.feature_flashcards.ui.flashcardsScreen
import com.mea.feature_main.ui.MAIN_ROUTE
import com.mea.feature_main.ui.mainScreen
import com.mea.feature_quiz.ui.quizRoute
import com.mea.feature_quiz.ui.MATCH_ROUTE
import com.mea.feature_quiz.ui.matchScreen
import com.mea.feature_quiz.ui.SPEED_ROUTE
import com.mea.feature_quiz.ui.SPELL_ROUTE
import com.mea.feature_quiz.ui.speedScreen
import com.mea.feature_quiz.ui.spellScreen
import com.mea.feature_quiz.ui.quizScreen
import com.mea.feature_splash.ui.SPLASH_ROUTE
import com.mea.feature_splash.ui.splashScreen

/** Single navigation graph for the whole app. */
@Composable
fun AppNavHost(
    startWithLogout: Boolean,
    modifier: Modifier = Modifier,
    analytics: Analytics = NoAnalytics,
    /** The tabs are showing to a signed-in user. */
    onHome: () -> Unit = {},
    /** Back on the tabs after a lesson that was finished. */
    onLessonClosed: () -> Unit = {},
    lessonsFinished: () -> Int = { 0 },
    /** Asked before a lesson that costs energy; answers false after showing why it cannot start. */
    startLesson: () -> Boolean = { true },
    /** Drawn over the screens; [review] opens a review, which is always free. */
    energySheet: @Composable (review: () -> Unit) -> Unit = {},
) {
    val navController = rememberNavController()

    // One place sees every learning session open; finishing is logged where the result is saved.
    val scope = rememberCoroutineScope()
    var lessonsAtStart by rememberSaveable { mutableIntStateOf(-1) }
    DisposableEffect(navController) {
        val listener = NavController.OnDestinationChangedListener { _, destination, arguments ->
            val lesson = sessionName(destination.route, arguments)
            if (lesson != null) {
                analytics.log("lesson_start", mapOf("type" to lesson))
                lessonsAtStart = lessonsFinished()
            } else if (destination.route == MAIN_ROUTE) {
                onHome()
                if (lessonsAtStart >= 0 && lessonsFinished() > lessonsAtStart) {
                    scope.launch {
                        // "Review now" passes through home on its way to another lesson; no ad in between.
                        delay(600)
                        if (navController.currentDestination?.route == MAIN_ROUTE) onLessonClosed()
                    }
                }
                lessonsAtStart = -1
            }
        }
        navController.addOnDestinationChangedListener(listener)
        onDispose { navController.removeOnDestinationChangedListener(listener) }
    }

    // The mascot's "review now" after a weak result: the finished session is swapped for a review.
    val reviewInstead: () -> Unit = {
        navController.popBackStack()
        navController.navigate(REVIEW_ROUTE)
    }

    fun lesson(route: String) {
        if (startLesson()) navController.navigate(route)
    }

    NavHost(
        navController = navController,
        startDestination = if (startWithLogout) loginRoute(isLogout = true) else SPLASH_ROUTE,
        modifier = modifier,
        enterTransition = {
            if (isActivity(targetState.destination.route)) {
                slideInVertically(tween(460, easing = Motion.Arrive)) { it / 4 } + scaleIn(tween(460, easing = Motion.Arrive), initialScale = 0.9f) + fadeIn(tween(220))
            } else {
                slideInHorizontally(tween(420, easing = Motion.Arrive)) { it / 5 } + fadeIn(tween(260, delayMillis = 60))
            }
        },
        // The screen underneath steps back a little instead of just sliding off.
        exitTransition = { scaleOut(tween(300, easing = Motion.Leave), targetScale = 0.95f) + fadeOut(tween(200)) },
        popEnterTransition = { scaleIn(tween(420, easing = Motion.Arrive), initialScale = 0.95f) + fadeIn(tween(300)) },
        popExitTransition = {
            if (isActivity(initialState.destination.route)) {
                slideOutVertically(tween(300, easing = Motion.Leave)) { it / 4 } + scaleOut(tween(300), targetScale = 0.92f) + fadeOut(tween(260, delayMillis = 40))
            } else {
                slideOutHorizontally(tween(300, easing = Motion.Leave)) { it / 5 } + fadeOut(tween(220))
            }
        },
    ) {
        splashScreen(
            onFinished = {
                navController.navigate(loginRoute()) {
                    popUpTo(SPLASH_ROUTE) { inclusive = true }
                }
            },
        )
        loginScreen(
            onLoginSuccess = {
                navController.navigate(MAIN_ROUTE) {
                    popUpTo(0) { inclusive = true }
                }
            },
        )
        quizScreen(onExit = { navController.popBackStack() }, onReview = reviewInstead)
        matchScreen(onExit = { navController.popBackStack() }, onReview = reviewInstead)
        speedScreen(onExit = { navController.popBackStack() }, onReview = reviewInstead)
        spellScreen(onExit = { navController.popBackStack() }, onReview = reviewInstead)
        flashcardsScreen(onExit = { navController.popBackStack() })
        mainScreen(
            onStartFlashcards = { lesson(FLASHCARDS_ROUTE) },
            onStartQuiz = { mode -> lesson(quizRoute(mode)) },
            onStartReview = { navController.navigate(REVIEW_ROUTE) },
            onStartHardPractice = { lesson(HARD_ROUTE) },
            onStartMatch = { lesson(MATCH_ROUTE) },
            onStartSpeed = { lesson(SPEED_ROUTE) },
            onStartSpell = { lesson(SPELL_ROUTE) },
            onLogout = {
                navController.navigate(loginRoute(isLogout = true)) {
                    popUpTo(0) { inclusive = true }
                }
            },
        )
    }
    energySheet { navController.navigate(REVIEW_ROUTE) }
}

/** The session type a destination starts, or null for screens that are not a session. */
private fun sessionName(route: String?, arguments: Bundle?): String? {
    if (!isActivity(route)) return null
    val name = route!!.substringBefore('?')
    if (name != "flashcards") return name
    fun flag(key: String) = arguments?.get(key).toString() == "true"
    return when {
        flag("review") -> "review"
        flag("hard") -> "hard"
        else -> "flashcard"
    }
}

/** Learning sessions (quiz, cards, games) open like a sheet rising over the tabs. */
private fun isActivity(route: String?): Boolean =
    route != null && route != SPLASH_ROUTE && route != MAIN_ROUTE && !route.startsWith(LOGIN_ROUTE)
