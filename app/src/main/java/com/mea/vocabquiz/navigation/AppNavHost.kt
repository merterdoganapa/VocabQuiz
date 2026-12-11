package com.mea.vocabquiz.navigation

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
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = if (startWithLogout) loginRoute(isLogout = true) else SPLASH_ROUTE,
        modifier = modifier,
        enterTransition = { slideInHorizontally(tween(320)) { it / 6 } + fadeIn(tween(320)) },
        exitTransition = { slideOutHorizontally(tween(320)) { -it / 10 } + fadeOut(tween(200)) },
        popEnterTransition = { slideInHorizontally(tween(320)) { -it / 10 } + fadeIn(tween(320)) },
        popExitTransition = { slideOutHorizontally(tween(320)) { it / 6 } + fadeOut(tween(200)) },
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
        quizScreen(onExit = { navController.popBackStack() })
        matchScreen(onExit = { navController.popBackStack() })
        speedScreen(onExit = { navController.popBackStack() })
        spellScreen(onExit = { navController.popBackStack() })
        flashcardsScreen(onExit = { navController.popBackStack() })
        mainScreen(
            onStartFlashcards = { navController.navigate(FLASHCARDS_ROUTE) },
            onStartQuiz = { mode -> navController.navigate(quizRoute(mode)) },
            onStartReview = { navController.navigate(REVIEW_ROUTE) },
            onStartHardPractice = { navController.navigate(HARD_ROUTE) },
            onStartMatch = { navController.navigate(MATCH_ROUTE) },
            onStartSpeed = { navController.navigate(SPEED_ROUTE) },
            onStartSpell = { navController.navigate(SPELL_ROUTE) },
            onLogout = {
                navController.navigate(loginRoute(isLogout = true)) {
                    popUpTo(0) { inclusive = true }
                }
            },
        )
    }
}
