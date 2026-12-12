package com.mea.core_ui.components

import com.mea.core_data.avatar.Accessory
import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mea.core_ui.theme.LexiconTheme
import com.mea.core_ui.theme.Spacing
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class CelebrationKind { Badge, Level, Streak, Freeze, Outfit }

/** One full-screen moment. [big] is an optional large figure such as the streak length. */
data class CelebrationItem(
    val kind: CelebrationKind,
    val title: String,
    val detail: String,
    val big: String? = null,
    /** An outfit that just opened, drawn in place of the icon. */
    val accessory: Accessory? = null,
)

/**
 * Celebrations are drawn by one layer that sits above the whole app, so the scrim runs under the status and navigation
 * bars like everything else (a separate Dialog window cannot do that reliably). [CelebrationHost] owns what is showing.
 */
@Stable
class CelebrationHost {
    var items by mutableStateOf<List<CelebrationItem>>(emptyList())
        private set
    var continueLabel by mutableStateOf("")
        private set
    private var finished: (() -> Unit)? = null

    val isShowing: Boolean get() = items.isNotEmpty()

    fun show(items: List<CelebrationItem>, continueLabel: String, onFinished: () -> Unit) {
        this.items = items
        this.continueLabel = continueLabel
        finished = onFinished
    }

    fun finish() {
        val done = finished
        items = emptyList()
        finished = null
        done?.invoke()
    }
}

val LocalCelebrationHost = staticCompositionLocalOf<CelebrationHost?> { null }

/** Shows [items] one after another as full-screen celebrations; [onFinished] runs after the last. */
@Composable
fun CelebrationOverlay(items: List<CelebrationItem>, continueLabel: String, onFinished: () -> Unit) {
    if (items.isEmpty()) return
    val host = LocalCelebrationHost.current
    if (host != null) {
        val finish = rememberUpdatedState(onFinished)
        LaunchedEffect(items) { host.show(items, continueLabel) { finish.value() } }
        return
    }
    // No host (previews, tests): fall back to a plain dialog.
    Dialog(onDismissRequest = {}, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        CelebrationContent(items, continueLabel, onFinished)
    }
}

/** The layer [CelebrationHost] draws; put it last inside the app's root Box. */
@Composable
fun CelebrationLayer(host: CelebrationHost) {
    if (host.isShowing) CelebrationContent(host.items, host.continueLabel, host::finish)
}

@Composable
private fun CelebrationContent(items: List<CelebrationItem>, continueLabel: String, onFinished: () -> Unit) {
    var index by remember(items) { mutableIntStateOf(0) }
    val item = items[index.coerceAtMost(items.lastIndex)]
    val haptic = LocalHapticFeedback.current
    LaunchedEffect(index) { haptic.performHapticFeedback(HapticFeedbackType.LongPress) }
    val accent = accentFor(item.kind)
    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xE60E1015))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
        contentAlignment = Alignment.Center,
    ) {
        if (!reducedMotion()) Confetti(accent, key = index)
        Column(
            Modifier.fillMaxWidth().padding(horizontal = Spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Medal(item, accent, key = index)
            Text(item.title, style = MaterialTheme.typography.headlineLarge, color = Color.White, textAlign = TextAlign.Center)
            Text(item.detail, style = MaterialTheme.typography.bodyLarge, color = Color.White.copy(alpha = 0.72f), textAlign = TextAlign.Center)
        }
        LexiconButton(
            text = continueLabel,
            onClick = { if (index < items.lastIndex) index++ else onFinished() },
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(Spacing.lg).fillMaxWidth(),
        )
    }
}

@Composable
private fun accentFor(kind: CelebrationKind): Color = when (kind) {
    CelebrationKind.Badge -> LexiconTheme.colors.streak
    CelebrationKind.Level, CelebrationKind.Outfit -> MaterialTheme.colorScheme.primary
    CelebrationKind.Streak -> LexiconTheme.colors.streak
    CelebrationKind.Freeze -> Color(0xFF4FC3F7)
}

private fun iconFor(kind: CelebrationKind): ImageVector = when (kind) {
    CelebrationKind.Badge -> Icons.Rounded.EmojiEvents
    CelebrationKind.Level, CelebrationKind.Outfit -> Icons.Rounded.Star
    CelebrationKind.Streak -> Icons.Rounded.LocalFireDepartment
    CelebrationKind.Freeze -> Icons.Rounded.AcUnit
}

@Composable
private fun Medal(item: CelebrationItem, accent: Color, key: Int) {
    val scale = remember(key) { Animatable(0.3f) }
    LaunchedEffect(key) {
        scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
    }
    Box(
        Modifier.size(168.dp).scale(scale.value).clip(CircleShape).background(accent.copy(alpha = 0.18f)),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(128.dp).clip(CircleShape).background(accent), contentAlignment = Alignment.Center) {
            if (item.accessory != null) {
                // On white, so every colour of the outfit reads against the accent ring.
                Box(Modifier.size(104.dp).background(Color.White, CircleShape), contentAlignment = Alignment.Center) {
                    AccessoryIcon(item.accessory, Modifier.size(80.dp))
                }
            } else if (item.big != null) {
                Text(item.big, style = MaterialTheme.typography.displayMedium, color = Color.White)
            } else {
                Icon(iconFor(item.kind), null, tint = Color.White, modifier = Modifier.size(72.dp))
            }
        }
    }
}

@Composable
private fun reducedMotion(): Boolean {
    val context = LocalContext.current
    return remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
}

private class Particle(
    val angle: Float,
    val speed: Float,
    val size: Float,
    val spin: Float,
    val color: Color,
)

/** Confetti that bursts from the middle and falls; drawn on a Canvas, no assets. */
@Composable
private fun Confetti(accent: Color, key: Int) {
    val palette = listOf(accent, Color(0xFFFFFFFF), Color(0xFF8C93FF), Color(0xFFFFC857), Color(0xFF3DD68C))
    val particles = remember(key) {
        val random = Random(key + 7)
        List(70) {
            Particle(
                angle = (random.nextFloat() * 2f * PI).toFloat(),
                speed = 0.35f + random.nextFloat() * 0.75f,
                size = 6f + random.nextFloat() * 8f,
                spin = random.nextFloat() * 6f,
                color = palette[random.nextInt(palette.size)],
            )
        }
    }
    val time = remember(key) { Animatable(0f) }
    LaunchedEffect(key) { time.animateTo(1f, tween(2600)) }
    Canvas(Modifier.fillMaxSize()) {
        val t = time.value
        val cx = size.width / 2f
        val cy = size.height * 0.36f
        val reach = size.minDimension * 0.9f
        particles.forEach { p ->
            val x = cx + cos(p.angle) * p.speed * reach * t
            val y = cy + sin(p.angle) * p.speed * reach * t + 0.55f * size.height * t * t
            val alpha = (1f - t).coerceIn(0f, 1f)
            val s = p.size.dp.toPx()
            val rotation = p.spin * t * 360f
            rotate(rotation, pivot = Offset(x, y)) {
                drawRect(p.color.copy(alpha = alpha), topLeft = Offset(x - s / 2, y - s / 4), size = Size(s, s / 2))
            }
        }
    }
}
