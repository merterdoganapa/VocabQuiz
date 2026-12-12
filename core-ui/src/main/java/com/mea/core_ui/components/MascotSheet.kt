package com.mea.core_ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mea.core_ui.theme.Spacing
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** A button on a mascot message; [run] happens after the sheet has slid away. */
class MascotAction(val label: String, val run: () -> Unit = {})

/** Something the mascot steps in to say. [id] keeps the same message from queueing twice. */
data class MascotMessage(
    val id: String,
    val title: String,
    val message: String,
    val mood: MascotMood = MascotMood.Happy,
    val primary: MascotAction,
    val secondary: MascotAction? = null,
)

/**
 * The one place the mascot speaks from. Screens hand it messages; [MascotSheetLayer] shows them one at a time.
 * [wasShown]/[markShown] remember tips across launches, by key and stamp (a date for once-a-day tips).
 */
@Stable
class MascotHost(
    private val wasShown: (key: String, stamp: String) -> Boolean = { _, _ -> true },
    private val markShown: (key: String, stamp: String) -> Unit = { _, _ -> },
) {
    private var queue by mutableStateOf<List<MascotMessage>>(emptyList())
    val current: MascotMessage? get() = queue.firstOrNull()

    fun show(message: MascotMessage) {
        if (queue.none { it.id == message.id }) queue = queue + message
    }

    /** Shows [message] only if [key] has not been shown with this [stamp]; returns whether it will appear. */
    fun showOnce(key: String, message: MascotMessage, stamp: String = "once"): Boolean {
        if (wasShown(key, stamp)) return false
        markShown(key, stamp)
        show(message)
        return true
    }

    fun dismiss(id: String) {
        queue = queue.filterNot { it.id == id }
    }
}

/** Without a host (previews, tests) nothing is ever shown. */
val LocalMascotHost = staticCompositionLocalOf { MascotHost() }

/**
 * The bottom sheet the mascot peeks out of. Put it last inside the app's root Box. It waits while [blocked]
 * (a full-screen celebration is up) and can be closed with a button, a downward drag, the scrim or back.
 */
@Composable
fun MascotSheetLayer(host: MascotHost, blocked: Boolean = false) {
    val message = host.current
    if (message == null || blocked) return
    key(message.id) { Sheet(message) { host.dismiss(message.id) } }
}

@Composable
private fun Sheet(message: MascotMessage, onGone: () -> Unit) {
    val scope = rememberCoroutineScope()
    // 0 = hidden below the screen, 1 = resting.
    val shown = remember { Animatable(0f) }
    val drag = remember { Animatable(0f) }
    var height by remember { mutableStateOf(1f) }
    var closing by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(60)
        shown.animateTo(1f, spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow))
    }
    fun close(then: () -> Unit) {
        if (closing) return
        closing = true
        scope.launch {
            shown.animateTo(0f, tween(240, easing = Motion.Leave))
            onGone()
            then()
        }
    }
    val dismiss = { close(message.secondary?.run ?: {}) }
    BackHandler { dismiss() }

    val scheme = MaterialTheme.colorScheme
    val corner = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = shown.value.coerceIn(0f, 1f) }
                .background(Color.Black.copy(alpha = 0.45f))
                .pointerInput(Unit) { detectTapGestures(onTap = { dismiss() }) },
        )
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .onSizeChanged { height = it.height.toFloat() }
                .graphicsLayer { translationY = (1f - shown.value) * height + drag.value }
                .draggable(
                    orientation = Orientation.Vertical,
                    state = rememberDraggableState { delta -> scope.launch { drag.snapTo((drag.value + delta).coerceAtLeast(0f)) } },
                    onDragStopped = { velocity ->
                        if (drag.value > height * 0.25f || velocity > 1200f) dismiss()
                        else drag.animateTo(0f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium))
                    },
                )
                .testTag("mascot_sheet"),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                Modifier
                    .padding(top = 72.dp)
                    .fillMaxWidth()
                    .background(scheme.surface, corner)
                    // Taps on the card itself must not reach the scrim behind it.
                    .pointerInput(Unit) { detectTapGestures(onTap = {}) }
                    .navigationBarsPadding()
                    .padding(start = Spacing.lg, end = Spacing.lg, bottom = Spacing.md, top = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                Box(Modifier.width(44.dp).height(5.dp).background(scheme.outlineVariant, CircleShape))
                Box(Modifier.height(38.dp))
                Text(message.title, style = MaterialTheme.typography.headlineSmall, color = scheme.onSurface, textAlign = TextAlign.Center, modifier = Modifier.staggeredEntrance(2, "ms-title-${message.id}"))
                Text(message.message, style = MaterialTheme.typography.bodyLarge, color = scheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.staggeredEntrance(3, "ms-text-${message.id}"))
                Box(Modifier.height(4.dp))
                LexiconButton(message.primary.label, onClick = { close(message.primary.run) }, modifier = Modifier.fillMaxWidth().staggeredEntrance(4, "ms-go-${message.id}"))
                message.secondary?.let { other ->
                    LexiconOutlinedButton(other.label, onClick = { close(other.run) }, modifier = Modifier.fillMaxWidth().staggeredEntrance(5, "ms-no-${message.id}"))
                }
            }
            Mascot(message.mood, Modifier.graphicsLayer { scaleX = shown.value; scaleY = shown.value }, size = 128.dp)
        }
    }
}
