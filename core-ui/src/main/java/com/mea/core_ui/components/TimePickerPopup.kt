package com.mea.core_ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mea.core_data.R as CoreR

/** The reminder time chooser in the app's popup style (replaces the stock Android dialog). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LexiconTimePickerDialog(
    title: String,
    hour: Int,
    minute: Int,
    onConfirm: (hour: Int, minute: Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val state = rememberTimePickerState(initialHour = hour, initialMinute = minute, is24Hour = true)
    val scheme = MaterialTheme.colorScheme
    LexiconDialog(
        title = title,
        mood = null,
        onDismiss = onDismiss,
        buttons = {
            LexiconButton(stringResource(CoreR.string.dialog_ok), onClick = { onConfirm(state.hour, state.minute) }, modifier = Modifier.fillMaxWidth())
            LexiconOutlinedButton(stringResource(CoreR.string.cancel), onClick = onDismiss, modifier = Modifier.fillMaxWidth())
        },
    ) {
        TimePicker(
            state,
            colors = TimePickerDefaults.colors(
                clockDialColor = scheme.surfaceVariant,
                selectorColor = scheme.primary,
                timeSelectorSelectedContainerColor = scheme.primaryContainer,
                timeSelectorSelectedContentColor = scheme.onPrimaryContainer,
                timeSelectorUnselectedContainerColor = scheme.surfaceVariant,
            ),
        )
    }
}
