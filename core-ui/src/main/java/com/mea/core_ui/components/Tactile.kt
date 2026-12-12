package com.mea.core_ui.components

import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Thickness of the darker lower edge that makes surfaces look pressable. */
val TactileEdge = 4.dp

/** A darker shade of this colour for the lower edge of a coloured button or tile. */
fun Color.edge(amount: Float = 0.28f): Color = lerp(this, Color.Black, amount)

/**
 * The shared "tactile" look: a [container] face resting on a darker [edgeColor] lip of height [edge]. A hairline in
 * [borderColor] runs around the face. The content is padded so it never sits on the lip.
 */
fun Modifier.tactile(
    shape: Shape,
    container: Color,
    edgeColor: Color,
    edge: Dp = TactileEdge,
    borderColor: Color? = edgeColor,
    borderWidth: Dp = 1.dp,
): Modifier = this
    .drawBehind {
        val edgePx = edge.toPx()
        val face = Size(size.width, (size.height - edgePx).coerceAtLeast(0f))
        drawOutline(shape.createOutline(size, layoutDirection, this), edgeColor)
        drawOutline(shape.createOutline(face, layoutDirection, this), container)
        if (borderColor != null) {
            drawOutline(shape.createOutline(face, layoutDirection, this), borderColor, style = Stroke(borderWidth.toPx()))
        }
    }
    .padding(bottom = edge)

/**
 * A pressable tactile surface: the face sinks (lip halves) while pressed, like a physical key.
 */
@Composable
fun TactileBox(
    modifier: Modifier = Modifier,
    shape: Shape,
    container: Color,
    edgeColor: Color,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    role: Role? = null,
    borderColor: Color? = edgeColor,
    borderWidth: Dp = 1.dp,
    edge: Dp = TactileEdge,
    content: @Composable BoxScope.() -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val lip by animateDpAsState(if (pressed && enabled) edge / 2 else edge, label = "tactileEdge")
    val press by animateFloatAsState(
        if (pressed && enabled) 0.96f else 1f,
        spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium),
        label = "tactilePress",
    )
    val haptics = LocalHapticFeedback.current
    val click = if (onClick != null) {
        Modifier.clickable(source, null, enabled = enabled, role = role) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        }
    } else Modifier
    Box(
        modifier
            .graphicsLayer { scaleX = press; scaleY = press }
            .tactile(shape, container, edgeColor, lip, borderColor, borderWidth)
            .then(click),
        content = content,
    )
}
