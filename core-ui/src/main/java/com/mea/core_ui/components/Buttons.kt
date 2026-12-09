package com.mea.core_ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

private val ButtonHeight = 52.dp
private val PillShape = RoundedCornerShape(50)

@Composable
private fun TactileButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier,
    icon: ImageVector?,
    enabled: Boolean,
    loading: Boolean,
    container: Color,
    content: Color,
    edgeColor: Color,
    borderColor: Color?,
) {
    val active = enabled && !loading
    val scheme = MaterialTheme.colorScheme
    TactileBox(
        modifier = modifier.defaultMinSize(minHeight = ButtonHeight),
        shape = PillShape,
        container = if (enabled) container else scheme.surfaceVariant,
        edgeColor = if (enabled) edgeColor else scheme.outlineVariant,
        borderColor = if (enabled) borderColor else null,
        onClick = onClick,
        enabled = active,
        role = Role.Button,
    ) {
        CompositionLocalProvider(LocalContentColor provides if (enabled) content else scheme.onSurfaceVariant.copy(alpha = 0.6f)) {
            Row(
                Modifier.defaultMinSize(minHeight = ButtonHeight - TactileEdge).padding(horizontal = 28.dp).align(Alignment.Center),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (loading) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = LocalContentColor.current)
                } else if (icon != null) {
                    Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
                }
                Text(text, style = MaterialTheme.typography.labelLarge, color = LocalContentColor.current)
            }
        }
    }
}

/** Primary action: indigo pill with a darker lower edge. */
@Composable
fun LexiconButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    val scheme = MaterialTheme.colorScheme
    TactileButton(text, onClick, modifier, icon, enabled, loading, scheme.primary, scheme.onPrimary, scheme.primary.edge(), null)
}

/** Navy action for rewards and "start" moments. */
@Composable
fun LexiconAccentButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    val navy = com.mea.core_ui.theme.LexiconTheme.colors.navy
    TactileButton(text, onClick, modifier, icon, enabled, false, navy, Color.White, navy.edge(0.4f), null)
}

@Composable
fun LexiconOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    val scheme = MaterialTheme.colorScheme
    TactileButton(text, onClick, modifier, icon, enabled, false, scheme.surface, scheme.onSurface, scheme.outlineVariant, scheme.outlineVariant)
}

/** Round icon button with a tactile lip; [container] tints it (e.g. success / danger containers). */
@Composable
fun TactileIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 48.dp,
    container: Color = MaterialTheme.colorScheme.surface,
    content: Color = MaterialTheme.colorScheme.onSurface,
    edgeColor: Color = MaterialTheme.colorScheme.outlineVariant,
    borderColor: Color? = MaterialTheme.colorScheme.outlineVariant,
    lip: androidx.compose.ui.unit.Dp = 2.dp,
) {
    TactileBox(
        modifier = modifier.size(size),
        shape = CircleShape,
        container = container,
        edgeColor = edgeColor,
        borderColor = borderColor,
        onClick = onClick,
        role = Role.Button,
        edge = lip,
    ) {
        Icon(icon, contentDescription, tint = content, modifier = Modifier.align(Alignment.Center).size(size / 2.2f))
    }
}

/** Selectable pill used for filters and option sets. */
@Composable
fun TactileChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    TactileBox(
        modifier = modifier.defaultMinSize(minHeight = 40.dp),
        shape = PillShape,
        container = if (selected) scheme.primary else scheme.surface,
        edgeColor = if (selected) scheme.primary.edge() else scheme.outlineVariant,
        borderColor = if (selected) null else scheme.outlineVariant,
        onClick = onClick,
        role = Role.RadioButton,
        edge = 2.dp,
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) scheme.onPrimary else scheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.Center).padding(horizontal = 16.dp, vertical = 8.dp),
        )
    }
}
