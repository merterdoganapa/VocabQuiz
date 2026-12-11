package com.mea.feature_splash.ui

import android.app.Activity
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.mea.core_data.R as CoreR
import com.mea.core_ui.components.LexiconLoading
import com.mea.core_ui.components.edge
import com.mea.core_ui.components.tactile
import com.mea.core_ui.theme.LexiconTheme
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

const val SPLASH_ROUTE = "splash"

private const val SPLASH_DURATION_MS = 2300L

private val SplashTop = Color(0xFF5B52F0)
private val SplashBottom = Color(0xFF28247A)

/** Words drifting in the background: (text, x fraction, y fraction, delay ms, float distance dp). */
private val FloatingWords = listOf(
    Triple("hello", 0.08f, 0.14f) to 0,
    Triple("kelime", 0.62f, 0.10f) to 180,
    Triple("learn", 0.70f, 0.30f) to 360,
    Triple("öğren", 0.05f, 0.36f) to 240,
    Triple("word", 0.12f, 0.70f) to 420,
    Triple("quiz", 0.66f, 0.66f) to 120,
    Triple("dil", 0.40f, 0.80f) to 300,
)

fun NavGraphBuilder.splashScreen(onFinished: () -> Unit) {
    composable(SPLASH_ROUTE) {
        SplashScreen(onFinished = onFinished)
    }
}

@Composable
fun SplashScreen(onFinished: () -> Unit, modifier: Modifier = Modifier) {
    val latestOnFinished = rememberUpdatedState(onFinished)
    LaunchedEffect(Unit) {
        delay(SPLASH_DURATION_MS)
        latestOnFinished.value()
    }

    // The gradient is dark, so the status and navigation bar icons must be light here whatever the theme is.
    val view = LocalView.current
    DisposableEffect(view) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val previousStatus = controller?.isAppearanceLightStatusBars
        val previousNav = controller?.isAppearanceLightNavigationBars
        controller?.isAppearanceLightStatusBars = false
        controller?.isAppearanceLightNavigationBars = false
        onDispose {
            if (previousStatus != null) controller.isAppearanceLightStatusBars = previousStatus
            if (previousNav != null) controller.isAppearanceLightNavigationBars = previousNav
        }
    }

    Box(
        modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SplashTop, SplashBottom))),
    ) {
        Backdrop()
        FloatingWords()
        Column(
            Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Logo()
            Titles()
        }
        LexiconLoading(
            Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 56.dp),
            color = Color.White,
            dotSize = 10.dp,
        )
    }
}

/** Soft concentric rings that pulse outward from the logo. */
@Composable
private fun Backdrop() {
    val t by rememberInfiniteTransition(label = "rings").animateFloat(
        0f, 1f, infiniteRepeatable(tween(2600, easing = LinearEasing)), label = "ringsT",
    )
    Canvas(Modifier.fillMaxSize()) {
        val center = androidx.compose.ui.geometry.Offset(size.width / 2, size.height / 2)
        repeat(3) { i ->
            val phase = (t + i / 3f) % 1f
            val radius = size.minDimension * (0.18f + 0.55f * phase)
            drawCircle(
                Color.White.copy(alpha = 0.16f * (1f - phase)),
                radius = radius,
                center = center,
                style = Stroke(2.dp.toPx()),
            )
        }
    }
}

@Composable
private fun Logo() {
    val scale = remember { Animatable(0.3f) }
    val rotation = remember { Animatable(-18f) }
    val alpha = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        alpha.animateTo(1f, tween(250))
    }
    LaunchedEffect(Unit) {
        scale.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow))
    }
    LaunchedEffect(Unit) {
        rotation.animateTo(0f, spring(Spring.DampingRatioLowBouncy, Spring.StiffnessLow))
    }
    val bob by rememberInfiniteTransition(label = "bob").animateFloat(
        -4f, 4f, infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "bobY",
    )
    val shape = RoundedCornerShape(30.dp)
    Box(
        Modifier
            .graphicsLayer {
                this.alpha = alpha.value
                scaleX = scale.value; scaleY = scale.value
                rotationZ = rotation.value
                translationY = bob.dp.toPx()
            }
            .size(112.dp)
            .tactile(shape, Color.White, Color.White.edge(0.18f), edge = 6.dp, borderColor = null),
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.Rounded.Bolt, null, tint = SplashTop, modifier = Modifier.size(68.dp))
    }
}

@Composable
private fun Titles() {
    val title = remember { Animatable(0f) }
    val tagline = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(380)
        title.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(Unit) {
        delay(700)
        tagline.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            "VocabQuiz",
            style = MaterialTheme.typography.displayMedium.copy(fontSize = 42.sp),
            color = Color.White,
            modifier = Modifier.graphicsLayer {
                alpha = title.value
                translationY = (1f - title.value) * 24.dp.toPx()
            },
        )
        Text(
            stringResource(CoreR.string.splash_tagline),
            style = MaterialTheme.typography.titleMedium,
            color = Color.White.copy(alpha = 0.8f),
            textAlign = TextAlign.Center,
            modifier = Modifier.graphicsLayer {
                alpha = tagline.value
                translationY = (1f - tagline.value) * 16.dp.toPx()
            },
        )
    }
}

@Composable
private fun FloatingWords() {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val w = constraints.maxWidth
        val h = constraints.maxHeight
        FloatingWords.forEachIndexed { i, (spec, delayMs) ->
            val (text, fx, fy) = spec
            val appear = remember { Animatable(0f) }
            LaunchedEffect(Unit) {
                delay(delayMs.toLong() + 200)
                appear.animateTo(1f, tween(600, easing = FastOutSlowInEasing))
            }
            val drift by rememberInfiniteTransition(label = "drift$i").animateFloat(
                -10f, 10f,
                infiniteRepeatable(tween(2200 + i * 260, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                label = "driftY$i",
            )
            Text(
                text,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.9f),
                modifier = Modifier
                    .offset { IntOffset((w * fx).roundToInt(), (h * fy).roundToInt() + drift.dp.roundToPx()) }
                    .graphicsLayer { alpha = appear.value * 0.9f; scaleX = 0.8f + 0.2f * appear.value; scaleY = 0.8f + 0.2f * appear.value }
                    .background(Color.White.copy(alpha = 0.14f), RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 7.dp),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SplashPreview() = LexiconTheme { SplashScreen(onFinished = {}) }
