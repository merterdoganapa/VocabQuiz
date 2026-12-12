package com.mea.feature_main.ui

import com.mea.core_ui.components.GemPicture
import com.mea.core_ui.components.FlamePicture
import com.mea.core_ui.components.LexiconLoading
import com.mea.core_ui.components.LexiconProgressBar
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.clickable
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.mea.core_ui.components.ConfirmDialog
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.LocalFireDepartment
import com.mea.core_data.session.XpLevel
import com.mea.feature_main.domain.model.Stats
import com.mea.core_ui.components.AnimatedCounter
import com.mea.core_ui.components.ProgressRing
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
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.LocalContext
import com.mea.core_ui.components.LocalMonetization
import com.mea.core_ui.components.findActivity
import com.mea.core_ui.components.LexiconCard
import com.mea.core_ui.components.LocalMascotName
import androidx.compose.material.icons.rounded.Storefront
import com.mea.core_ui.theme.LexiconTheme
import com.mea.core_ui.components.LocalBottomBarInset
import com.mea.core_ui.theme.Spacing

@Composable
fun ProfileRoute(
    onMyWordsClick: () -> Unit,
    onBadgesClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onTourClick: () -> Unit = {},
    onShopClick: () -> Unit = {},
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.refresh() }
    // The level and streak come from the same source as the statistics tab.
    val statsViewModel: StatsViewModel = hiltViewModel()
    val stats by statsViewModel.uiState.collectAsStateWithLifecycle()
    // A deleted account has nothing left to show; leaving also clears the sign-in kept on the device.
    LaunchedEffect(state.deletion) { if (state.deletion == Deletion.Done) onLogoutClick() }
    ProfileScreen(
        state, onMyWordsClick, onBadgesClick, onSettingsClick, onLogoutClick,
        stats = stats.stats,
        onTourClick = onTourClick,
        onShopClick = onShopClick,
        onDeleteAccount = viewModel::deleteAccount,
        onDismissDeletionError = viewModel::dismissDeletionError,
    )
}

@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onMyWordsClick: () -> Unit,
    onBadgesClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier,
    stats: Stats? = null,
    onTourClick: () -> Unit = {},
    onDeleteAccount: () -> Unit = {},
    onDismissDeletionError: () -> Unit = {},
    onShopClick: () -> Unit = {},
) {
    var confirmLogout by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    if (confirmLogout) {
        ConfirmDialog(
            title = stringResource(CoreR.string.logout),
            message = stringResource(CoreR.string.logout_confirmation),
            confirmText = stringResource(CoreR.string.logout),
            dismissText = stringResource(CoreR.string.cancel),
            onConfirm = { confirmLogout = false; onLogoutClick() },
            onDismiss = { confirmLogout = false },
        )
    }
    if (confirmDelete) {
        ConfirmDialog(
            title = stringResource(CoreR.string.delete_account),
            message = stringResource(CoreR.string.delete_account_confirmation),
            confirmText = stringResource(CoreR.string.delete_account_confirm),
            dismissText = stringResource(CoreR.string.cancel),
            onConfirm = { confirmDelete = false; onDeleteAccount() },
            onDismiss = { confirmDelete = false },
        )
    }
    if (state.deletion == Deletion.Failed) {
        ConfirmDialog(
            title = stringResource(CoreR.string.delete_account),
            message = stringResource(CoreR.string.delete_account_failed),
            confirmText = stringResource(CoreR.string.retry),
            dismissText = stringResource(CoreR.string.cancel),
            onConfirm = onDeleteAccount,
            onDismiss = onDismissDeletionError,
        )
    }
    val uriHandler = LocalUriHandler.current
    val privacyUrl = stringResource(CoreR.string.privacy_policy_url)
    val scheme = MaterialTheme.colorScheme
    val danger = LexiconTheme.colors.danger
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = Spacing.md, top = Spacing.md, end = Spacing.md, bottom = Spacing.md + LocalBottomBarInset.current),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        IdentityCard(state, stats, Modifier.staggeredEntrance(0, "profile-level"))
        stats?.let { StatTiles(it, Modifier.staggeredEntrance(1, "profile-tiles")) }

        MenuGroup(stringResource(CoreR.string.profile_group_learning), Modifier.staggeredEntrance(2, "profile0")) {
            MenuRow(
                Icons.Rounded.MenuBook,
                stringResource(CoreR.string.my_words),
                (stats?.learnedCount ?: state.learnedWordsCount)?.let { stringResource(CoreR.string.learned_words_count, it) }
                    ?: stringResource(CoreR.string.your_saved_vocabulary_list),
                onMyWordsClick,
            )
            MenuDivider()
            MenuRow(
                Icons.Rounded.EmojiEvents,
                stringResource(CoreR.string.badges),
                stats?.takeIf { it.badges.isNotEmpty() }?.let { stringResource(CoreR.string.badges_earned_count, it.earnedBadges, it.badges.size) }
                    ?: stringResource(CoreR.string.badges_your_collection),
                onBadgesClick,
            )
            MenuDivider()
            MenuRow(
                Icons.Rounded.Storefront,
                stringResource(CoreR.string.shop_title),
                stringResource(CoreR.string.shop_row_subtitle, LocalMascotName.current),
                onShopClick,
            )
        }
        val money = LocalMonetization.current
        if (money != null) {
            val pro by money.isPro.collectAsState()
            MenuGroup(stringResource(CoreR.string.pro_title), Modifier.staggeredEntrance(3, "profile-pro")) {
                MenuRow(
                    Icons.Rounded.WorkspacePremium,
                    stringResource(if (pro) CoreR.string.pro_manage else CoreR.string.pro_upgrade),
                    stringResource(if (pro) CoreR.string.pro_active else CoreR.string.pro_row_subtitle),
                    onClick = { if (pro) uriHandler.openUri(MANAGE_SUBSCRIPTION_URL) else money.openPaywall() },
                )
                val consent by money.adPrivacyOptions.collectAsState()
                val activity = LocalContext.current.findActivity()
                if (consent && activity != null) {
                    MenuDivider()
                    MenuRow(Icons.Rounded.Tune, stringResource(CoreR.string.ad_privacy_options), null, onClick = { money.showAdPrivacyOptions(activity) })
                }
            }
        }
        MenuGroup(stringResource(CoreR.string.profile_group_app), Modifier.staggeredEntrance(3, "profile1")) {
            MenuRow(Icons.Rounded.Settings, stringResource(CoreR.string.settings), stringResource(CoreR.string.settings_subtitle), onSettingsClick)
            MenuDivider()
            MenuRow(Icons.Rounded.Explore, stringResource(CoreR.string.tour_replay), stringResource(CoreR.string.tour_replay_subtitle), onTourClick)
            MenuDivider()
            MenuRow(Icons.Rounded.Policy, stringResource(CoreR.string.privacy_policy), null, onClick = { uriHandler.openUri(privacyUrl) })
        }
        MenuGroup(stringResource(CoreR.string.profile_group_account), Modifier.staggeredEntrance(4, "profile3")) {
            MenuRow(Icons.AutoMirrored.Rounded.Logout, stringResource(CoreR.string.logout), null, onClick = { confirmLogout = true })
            MenuDivider()
            if (state.deletion == Deletion.Running) {
                Box(Modifier.fillMaxWidth().padding(Spacing.md), contentAlignment = Alignment.Center) { LexiconLoading(color = danger) }
            } else {
                MenuRow(Icons.Rounded.DeleteForever, stringResource(CoreR.string.delete_account), null, onClick = { confirmDelete = true }, tint = danger)
            }
        }
    }
}

private const val MANAGE_SUBSCRIPTION_URL = "https://play.google.com/store/account/subscriptions?package=com.mea.vocabquiz"

/** Who is signed in and how far the level has come. */
@Composable
private fun IdentityCard(state: ProfileUiState, stats: Stats?, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    LexiconCard(modifier.fillMaxWidth(), contentPadding = 20.dp) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Avatar(url = state.user?.profilePictureUrl)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                state.user?.username?.let {
                    Text(it, style = MaterialTheme.typography.headlineSmall, color = scheme.onSurface)
                }
                if (stats != null) {
                    val level = XpLevel.forXp(stats.xp)
                    Text(stringResource(CoreR.string.level_label, level.level), style = MaterialTheme.typography.titleMedium, color = scheme.primary)
                    LexiconProgressBar(level.ratio, color = scheme.primary, height = 10.dp)
                    Text("${level.xpIntoLevel} / ${level.xpForNext} XP", style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant)
                } else {
                    // The words count stands in while the level is unavailable.
                    state.learnedWordsCount?.let {
                        Text(stringResource(CoreR.string.learned_words_count, it), style = MaterialTheme.typography.bodyLarge, color = scheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTiles(stats: Stats, modifier: Modifier = Modifier) {
    val lexicon = LexiconTheme.colors
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        StatTile({ FlamePicture(it, lit = stats.streak > 0) }, stats.streak, stringResource(CoreR.string.stats_streak), Modifier.weight(1f))
        StatTile({ GemPicture(it) }, stats.xp, "XP", Modifier.weight(1f))
        StatTile({ Icon(Icons.Rounded.MenuBook, null, tint = lexicon.success, modifier = it) }, stats.learnedCount, stringResource(CoreR.string.words), Modifier.weight(1f))
    }
}

@Composable
private fun StatTile(picture: @Composable (Modifier) -> Unit, value: Int, label: String, modifier: Modifier) {
    LexiconCard(modifier, contentPadding = 12.dp) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            picture(Modifier.size(28.dp))
            AnimatedCounter(value, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
private fun Avatar(url: String?) {
    val primary = MaterialTheme.colorScheme.primary
    val ring = listOf(primary, LexiconTheme.colors.accentQuiz, LexiconTheme.colors.accentMatch, primary)
    Box(
        Modifier
            .size(84.dp)
            .drawBehind {
                drawCircle(androidx.compose.ui.graphics.Brush.sweepGradient(ring), style = androidx.compose.ui.graphics.drawscope.Stroke(4.dp.toPx()))
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(74.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Person, null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
            if (!url.isNullOrBlank()) {
                AsyncImage(model = url, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            }
        }
    }
}

/** A titled card holding related rows, so the screen reads as a few groups instead of a stack of buttons. */
@Composable
private fun MenuGroup(title: String, modifier: Modifier = Modifier, rows: @Composable () -> Unit) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        Text(
            title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = Spacing.xs, top = Spacing.xs),
        )
        LexiconCard(Modifier.fillMaxWidth(), contentPadding = 0.dp) { rows() }
    }
}

@Composable
private fun MenuDivider() = HorizontalDivider(Modifier.padding(horizontal = Spacing.md), color = MaterialTheme.colorScheme.outlineVariant)

@Composable
private fun MenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    onClick: () -> Unit,
    tint: Color = MaterialTheme.colorScheme.primary,
) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = Spacing.md, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        Box(Modifier.size(40.dp).background(tint.copy(alpha = 0.12f), MaterialTheme.shapes.medium), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(22.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            subtitle?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
