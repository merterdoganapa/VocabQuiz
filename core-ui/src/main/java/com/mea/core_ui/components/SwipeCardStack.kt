package com.mea.core_ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.abs

enum class SwipeDirection { Left, Right }

/** Lets buttons trigger the same swipe-out a finger drag would. */
@Stable
class SwipeCardState {
    internal var offset: Animatable<Float, AnimationVector1D>? = null
    internal var widthPx: Float = 0f
    internal var onSwiped: (SwipeDirection) -> Unit = {}

    var isAnimating by mutableStateOf(false)
        private set

    suspend fun swipe(direction: SwipeDirection) {
        val target = offset ?: return
        if (isAnimating) return
        isAnimating = true
        try {
            val end = if (direction == SwipeDirection.Right) widthPx * 1.5f else -widthPx * 1.5f
            target.animateTo(end, tween(durationMillis = 300, easing = Motion.Leave))
            onSwiped(direction)
        } finally {
            isAnimating = false
        }
    }
}

@Composable
fun rememberSwipeCardState(): SwipeCardState = remember { SwipeCardState() }

private const val SWIPE_THRESHOLD = 0.3f
private const val MAX_ROTATION_DEGREES = 15f
private const val DEPTH_SCALE_STEP = 0.05f

/**
 * Stack of draggable cards: [items] from [currentIndex] on, the first on top. Dragging the top card
 * past 30% of the width (or calling [SwipeCardState.swipe]) throws it off and reports [onSwiped];
 * the caller then advances [currentIndex]. [card] gets a drag ratio (-1..1) for overlay hints.
 */
@Composable
fun <T> SwipeCardStack(
    items: List<T>,
    currentIndex: Int,
    state: SwipeCardState,
    onSwiped: (SwipeDirection) -> Unit,
    modifier: Modifier = Modifier,
    visibleCount: Int = 3,
    card: @Composable (item: T, index: Int, dragRatio: Float) -> Unit,
) {
    val scope = rememberCoroutineScope()
    BoxWithConstraints(modifier) {
        val widthPx = with(LocalDensity.current) { maxWidth.toPx() }
        val peekPx = with(LocalDensity.current) { 14.dp.toPx() }
        // A fresh offset per top card, so the next card never inherits the previous throw.
        val offset = remember(currentIndex) { Animatable(0f) }
        SideEffect {
            state.offset = offset
            state.widthPx = widthPx
            state.onSwiped = onSwiped
        }

        val lastVisible = minOf(items.lastIndex, currentIndex + visibleCount - 1)
        for (index in lastVisible downTo currentIndex) {
            key(index) {
                val depth = index - currentIndex
                val animatedDepth by animateFloatAsState(depth.toFloat(), spring(dampingRatio = 0.65f, stiffness = 300f), label = "cardDepth")
                val isTop = depth == 0
                val dragRatio = if (isTop && widthPx > 0f) offset.value / widthPx else 0f

                val gestures = if (isTop) {
                    Modifier.pointerInput(currentIndex) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                val x = offset.value
                                scope.launch {
                                    if (abs(x) > widthPx * SWIPE_THRESHOLD) {
                                        state.swipe(if (x > 0) SwipeDirection.Right else SwipeDirection.Left)
                                    } else {
                                        offset.animateTo(0f, spring(dampingRatio = 0.6f, stiffness = 420f))
                                    }
                                }
                            },
                            onDragCancel = { scope.launch { offset.animateTo(0f, spring()) } },
                            onHorizontalDrag = { change, dragAmount ->
                                if (!state.isAnimating) {
                                    change.consume()
                                    scope.launch { offset.snapTo(offset.value + dragAmount) }
                                }
                            },
                        )
                    }
                } else {
                    Modifier
                }

                androidx.compose.foundation.layout.Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val scale = 1f - DEPTH_SCALE_STEP * animatedDepth
                            scaleX = scale
                            scaleY = scale
                            translationY = peekPx * animatedDepth
                            if (isTop) {
                                translationX = offset.value
                                rotationZ = dragRatio * MAX_ROTATION_DEGREES
                            }
                        }
                        .then(gestures),
                ) {
                    card(items[index], index, dragRatio)
                }
            }
        }
    }
}
