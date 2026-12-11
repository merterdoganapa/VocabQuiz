package com.mea.feature_main.ui

import androidx.compose.animation.core.animateFloat
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.drawBehind
import androidx.compose.runtime.remember
import com.mea.core_ui.components.staggeredEntrance
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.mea.core_data.R as CoreR
import com.mea.core_ui.components.LexiconCard
import com.mea.core_ui.theme.LexiconTheme
import com.mea.core_ui.components.LocalBottomBarInset
import com.mea.core_ui.theme.Spacing

@Composable
fun ProfileRoute(
    onMyWordsClick: () -> Unit,
    onBadgesClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onLogoutClick: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.refresh() }
    ProfileScreen(state, onMyWordsClick, onBadgesClick, onSettingsClick, onLogoutClick)
}

@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onMyWordsClick: () -> Unit,
    onBadgesClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = Spacing.md, top = Spacing.md, end = Spacing.md, bottom = Spacing.md + LocalBottomBarInset.current),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(Spacing.lg))
        Avatar(url = state.user?.profilePictureUrl)
        Spacer(Modifier.height(Spacing.md))
        state.user?.username?.let {
            Text(it, style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground)
        }
        state.learnedWordsCount?.let {
            Spacer(Modifier.height(Spacing.xxs))
            Text(
                stringResource(CoreR.string.learned_words_count, it),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(Spacing.xl))

        ProfileAction(
            modifier = Modifier.staggeredEntrance(1, "profile0"),
            icon = Icons.Rounded.MenuBook,
            title = stringResource(CoreR.string.my_words),
            subtitle = stringResource(CoreR.string.your_saved_vocabulary_list),
            onClick = onMyWordsClick,
        )
        Spacer(Modifier.height(Spacing.sm))
        ProfileAction(
            modifier = Modifier.staggeredEntrance(2, "profile1"),
            icon = Icons.Rounded.EmojiEvents,
            title = stringResource(CoreR.string.badges),
            subtitle = stringResource(CoreR.string.badges_your_collection),
            onClick = onBadgesClick,
        )
        Spacer(Modifier.height(Spacing.sm))
        ProfileAction(
            modifier = Modifier.staggeredEntrance(3, "profile2"),
            icon = Icons.Rounded.Settings,
            title = stringResource(CoreR.string.settings),
            subtitle = stringResource(CoreR.string.settings_subtitle),
            onClick = onSettingsClick,
        )
        Spacer(Modifier.height(Spacing.sm))
        ProfileAction(
            modifier = Modifier.staggeredEntrance(4, "profile3"),
            icon = Icons.AutoMirrored.Rounded.Logout,
            title = stringResource(CoreR.string.logout),
            subtitle = stringResource(CoreR.string.sign_out_of_your_account),
            onClick = onLogoutClick,
            iconTint = LexiconTheme.colors.danger,
            danger = true,
        )
    }
}

@Composable
private fun Avatar(url: String?) {
    val scale = remember { androidx.compose.animation.core.Animatable(0.6f) }
    LaunchedEffect(Unit) {
        scale.animateTo(1f, androidx.compose.animation.core.spring(androidx.compose.animation.core.Spring.DampingRatioMediumBouncy, androidx.compose.animation.core.Spring.StiffnessLow))
    }
    val spin by androidx.compose.animation.core.rememberInfiniteTransition(label = "avatarRing").animateFloat(
        0f, 360f,
        androidx.compose.animation.core.infiniteRepeatable(androidx.compose.animation.core.tween(6000, easing = androidx.compose.animation.core.LinearEasing)),
        label = "avatarSpin",
    )
    val primary = MaterialTheme.colorScheme.primary
    val ring = listOf(primary, LexiconTheme.colors.accentQuiz, LexiconTheme.colors.accentMatch, primary)
    Box(
        Modifier
            .graphicsLayer { scaleX = scale.value; scaleY = scale.value; alpha = scale.value.coerceIn(0f, 1f) }
            .size(124.dp)
            .drawBehind {
                rotate(spin) {
                    drawCircle(androidx.compose.ui.graphics.Brush.sweepGradient(ring), style = androidx.compose.ui.graphics.drawscope.Stroke(5.dp.toPx()))
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(112.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Person, null, modifier = Modifier.size(56.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
            if (!url.isNullOrBlank()) {
                AsyncImage(model = url, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            }
        }
    }
}

@Composable
private fun ProfileAction(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    iconTint: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    danger: Boolean = false,
) {
    LexiconCard(modifier = modifier.fillMaxWidth(), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Box(
                Modifier.size(44.dp).background(
                    if (danger) LexiconTheme.colors.dangerContainer else MaterialTheme.colorScheme.primaryContainer,
                    MaterialTheme.shapes.medium,
                ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, null, tint = iconTint, modifier = Modifier.size(26.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
