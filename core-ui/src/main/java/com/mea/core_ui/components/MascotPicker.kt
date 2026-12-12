package com.mea.core_ui.components

import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Box
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.mea.core_data.R as CoreR
import com.mea.core_data.settings.MASCOT_NAME_MAX
import com.mea.core_ui.theme.Spacing

/** Choosing the companion and naming it: a 3x3 grid of creatures above a name field. */
@Composable
fun MascotPicker(
    selected: MascotKind,
    name: String,
    onSelect: (MascotKind) -> Unit,
    onNameChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val focus = LocalFocusManager.current
    // Typed text lives here so the cursor does not jump while the stored value round-trips.
    var typed by rememberSaveable { mutableStateOf(name) }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        MascotKind.entries.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                row.forEach { kind ->
                    val on = kind == selected
                    val label = stringResource(mascotLabel(kind))
                    val line = if (on) scheme.primary else scheme.outlineVariant
                    TactileBox(
                        modifier = Modifier.weight(1f).popWhen(on).testTag("mascot_${kind.wire}")
                            .semantics { this.selected = on; contentDescription = label },
                        shape = MaterialTheme.shapes.large,
                        container = if (on) scheme.primaryContainer else scheme.surface,
                        edgeColor = line,
                        borderColor = line,
                        borderWidth = 2.dp,
                        onClick = { onSelect(kind) },
                    ) {
                        if (on) {
                            Icon(
                                Icons.Rounded.CheckCircle, null, tint = scheme.primary,
                                modifier = Modifier.align(Alignment.TopEnd).padding(6.dp).size(18.dp).popOnChange(Unit),
                            )
                        }
                        Column(Modifier.fillMaxWidth().padding(vertical = Spacing.xs), horizontalAlignment = Alignment.CenterHorizontally) {
                            val halo by animateFloatAsState(if (on) 1f else 0.6f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium), label = "halo")
                            Box(contentAlignment = Alignment.Center) {
                                Box(
                                    Modifier.size(70.dp).graphicsLayer { scaleX = halo; scaleY = halo }
                                        .background(Brush.radialGradient(listOf(kind.body.copy(alpha = 0.55f), kind.body.copy(alpha = 0f))), CircleShape),
                                )
                                Mascot(if (on) MascotMood.Happy else MascotMood.Idle, size = 68.dp, kind = kind)
                            }
                            Text(label, style = MaterialTheme.typography.labelMedium, color = scheme.onSurface)
                        }
                    }
                }
            }
        }
        OutlinedTextField(
            value = typed,
            onValueChange = { typed = it.take(MASCOT_NAME_MAX); onNameChange(typed) },
            modifier = Modifier.fillMaxWidth().testTag("mascot_name"),
            label = { Text(stringResource(CoreR.string.mascot_name_label)) },
            placeholder = { Text(com.mea.core_data.settings.DEFAULT_MASCOT_NAME) },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { focus.clearFocus() }),
        )
    }
}

private fun mascotLabel(kind: MascotKind): Int = when (kind) {
    MascotKind.Bird -> CoreR.string.mascot_kind_bird
    MascotKind.Cat -> CoreR.string.mascot_kind_cat
    MascotKind.Fox -> CoreR.string.mascot_kind_fox
    MascotKind.Frog -> CoreR.string.mascot_kind_frog
    MascotKind.Panda -> CoreR.string.mascot_kind_panda
    MascotKind.Robot -> CoreR.string.mascot_kind_robot
    MascotKind.Rabbit -> CoreR.string.mascot_kind_rabbit
    MascotKind.Koala -> CoreR.string.mascot_kind_koala
    MascotKind.Dragon -> CoreR.string.mascot_kind_dragon
}
