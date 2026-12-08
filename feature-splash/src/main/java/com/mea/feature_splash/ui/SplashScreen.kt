package com.mea.feature_splash.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.mea.core_ui.theme.LexiconTheme
import kotlinx.coroutines.delay

const val SPLASH_ROUTE = "splash"

private const val FADE_IN_MS = 600
private const val SPLASH_DURATION_MS = 1500L

fun NavGraphBuilder.splashScreen(onFinished: () -> Unit) {
    composable(SPLASH_ROUTE) {
        SplashScreen(onFinished = onFinished)
    }
}

@Composable
fun SplashScreen(onFinished: () -> Unit, modifier: Modifier = Modifier) {
    val alpha = remember { Animatable(0f) }
    val latestOnFinished = rememberUpdatedState(onFinished)

    LaunchedEffect(Unit) {
        alpha.animateTo(1f, tween(durationMillis = FADE_IN_MS))
        delay(SPLASH_DURATION_MS - FADE_IN_MS)
        latestOnFinished.value()
    }

    Box(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier.alpha(alpha.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "VocabQuiz",
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Box(
                Modifier
                    .height(4.dp)
                    .width(56.dp)
                    .background(MaterialTheme.colorScheme.secondary, MaterialTheme.shapes.extraSmall),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SplashPreview() = LexiconTheme { SplashScreen(onFinished = {}) }
