package com.mea.core_ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.mea.core_ui.theme.Spacing

/** Tactile surface card (hairline border with a thicker lower lip), the base container for content blocks. */
@Composable
fun LexiconCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentPadding: Dp = Spacing.md,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    TactileBox(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        container = containerColor,
        edgeColor = MaterialTheme.colorScheme.outlineVariant,
        onClick = onClick,
    ) {
        Column(Modifier.fillMaxWidth().padding(contentPadding), content = content)
    }
}
