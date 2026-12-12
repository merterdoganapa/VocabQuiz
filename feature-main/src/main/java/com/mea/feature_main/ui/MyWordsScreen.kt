package com.mea.feature_main.ui

import com.mea.core_data.data.model.Word
import com.mea.core_ui.components.TactileChip
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import java.util.Locale
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.foundation.layout.Row
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.lazy.itemsIndexed
import com.mea.core_ui.components.staggeredEntrance
import com.mea.core_ui.components.rememberSpeaker
import com.mea.core_ui.components.TactileIconButton
import com.mea.core_ui.components.AnimatedCounter
import androidx.compose.ui.graphics.Color
import com.mea.core_ui.components.LexiconLoading
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mea.core_data.R as CoreR
import com.mea.core_data.data.model.firstExample
import com.mea.core_data.data.model.primaryTranslation
import com.mea.core_ui.components.LexiconCard
import com.mea.core_ui.components.LevelBadge
import com.mea.core_ui.components.MessageState
import com.mea.core_ui.components.PartOfSpeechChip
import com.mea.core_ui.theme.Spacing
import com.mea.core_ui.theme.WordFontFamily

/** A word can belong to several levels, written like "a1, b2". */
private fun Word.levels(): List<String> = level.split(',').map { it.trim().uppercase() }.filter { it.isNotEmpty() }

@Composable
fun MyWordsRoute(
    onBack: () -> Unit,
    viewModel: MyWordsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    MyWordsScreen(state, viewModel::onQueryChange, viewModel::load, onBack)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyWordsScreen(
    state: MyWordsUiState,
    onQueryChange: (String) -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(CoreR.string.my_words), style = MaterialTheme.typography.headlineSmall) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(CoreR.string.back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                // MainScreen already pads for the status bar; adding it here doubled the gap.
                windowInsets = WindowInsets(0),
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = state.query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.md),
                placeholder = { Text(stringResource(CoreR.string.search_words)) },
                leadingIcon = { Icon(Icons.Rounded.Search, null) },
                trailingIcon = {
                    if (state.query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Rounded.Close, stringResource(CoreR.string.clear))
                        }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.large,
            )
            var level by rememberSaveable { mutableStateOf<String?>(null) }
            // Only the levels the learner actually has words in are offered.
            val levels = remember(state.allWords) { state.allWords.flatMap { it.levels() }.distinct().sorted() }
            if (levels.size > 1) {
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = Spacing.md, vertical = Spacing.sm),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                ) {
                    TactileChip(stringResource(CoreR.string.level_all), level == null, { level = null })
                    levels.forEach { option -> TactileChip(option, level == option, { level = option }) }
                }
            }
            val words = state.visibleWords.filter { level == null || level in it.levels() }
            val speaker = rememberSpeaker()
            val wordsLabel = stringResource(CoreR.string.words)
            when {
                state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    LexiconLoading(color = MaterialTheme.colorScheme.secondary, mascot = true)
                }

                state.hasError -> MessageState(
                    message = stringResource(CoreR.string.error_generic),
                    actionText = stringResource(CoreR.string.retry),
                    onAction = onRetry,
                )

                words.isEmpty() -> MessageState(
                    message = stringResource(
                        if (state.query.isBlank()) CoreR.string.no_words_yet else CoreR.string.no_search_results,
                    ),
                    icon = Icons.Rounded.MenuBook,
                )

                else -> LazyColumn(
                    contentPadding = PaddingValues(Spacing.md),
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                ) {
                    item {
                        AnimatedCounter(words.size, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary) { "$it ${wordsLabel}" }
                    }
                    itemsIndexed(words, key = { _, w -> w.id }) { n, word ->
                        var open by rememberSaveable(word.id) { mutableStateOf(false) }
                        LexiconCard(
                            Modifier.fillMaxWidth().staggeredEntrance(n, "my-${word.id}"),
                            contentPadding = 12.dp,
                            onClick = { open = !open },
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        word.word,
                                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = WordFontFamily),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        word.primaryTranslation(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                LevelBadge(word.level)
                                TactileIconButton(Icons.Rounded.VolumeUp, stringResource(CoreR.string.speak_word), onClick = { speaker.speak(word.word, Locale.US) }, size = 40.dp)
                            }
                            AnimatedVisibility(open) {
                                Column(Modifier.padding(top = Spacing.xs), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                                    if (word.partOfSpeech.isNotBlank()) PartOfSpeechChip(word.partOfSpeech)
                                    word.firstExample()?.let {
                                        Text(it.sentence, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
