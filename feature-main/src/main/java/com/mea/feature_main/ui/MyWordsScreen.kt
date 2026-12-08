package com.mea.feature_main.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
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
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(CoreR.string.my_words), style = MaterialTheme.typography.headlineSmall) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(CoreR.string.back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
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
            val words = state.visibleWords
            when {
                state.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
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
                    items(words, key = { it.id }) { word ->
                        LexiconCard(Modifier.fillMaxWidth()) {
                            Row2(word.partOfSpeech, word.level)
                            Text(
                                word.word,
                                style = MaterialTheme.typography.headlineSmall.copy(fontFamily = WordFontFamily),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                word.primaryTranslation(),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            word.firstExample()?.let {
                                Text(
                                    it.sentence,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = Spacing.xxs),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Row2(partOfSpeech: String, level: String) {
    androidx.compose.foundation.layout.Row(
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
        modifier = Modifier.padding(bottom = Spacing.xs),
    ) {
        PartOfSpeechChip(partOfSpeech)
        LevelBadge(level)
    }
}
