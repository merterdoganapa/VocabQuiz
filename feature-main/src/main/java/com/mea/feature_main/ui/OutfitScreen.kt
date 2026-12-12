package com.mea.feature_main.ui

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mea.core_data.R as CoreR
import com.mea.core_data.avatar.Accessory
import com.mea.core_data.avatar.AccessorySlot
import com.mea.core_data.avatar.Wardrobe
import com.mea.core_ui.components.AccessoryIcon
import com.mea.core_data.session.XpLevel
import com.mea.core_ui.components.LexiconProgressBar
import com.mea.core_ui.components.LocalBottomBarInset
import com.mea.core_ui.components.accessoryName
import com.mea.core_ui.components.LexiconButton
import com.mea.core_ui.components.LexiconOutlinedButton
import com.mea.core_ui.components.LocalMonetization
import com.mea.core_ui.components.Mascot
import com.mea.core_ui.components.MascotMood
import com.mea.core_ui.components.TactileBox
import com.mea.core_ui.components.TactileChip
import com.mea.core_ui.components.staggeredEntrance
import com.mea.core_ui.theme.Spacing
import kotlinx.coroutines.delay

@Composable
fun OutfitRoute(onBack: (() -> Unit)? = null, viewModel: OutfitViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val wardrobe by viewModel.wardrobe.collectAsStateWithLifecycle()
    OutfitScreen(state, wardrobe, onBack, viewModel::wear, viewModel::takeOff)
}

@StringRes
private fun nameOf(slot: AccessorySlot): Int = when (slot) {
    AccessorySlot.Head -> CoreR.string.shop_slot_head
    AccessorySlot.Face -> CoreR.string.shop_slot_face
    AccessorySlot.Neck -> CoreR.string.shop_slot_neck
    AccessorySlot.Back -> CoreR.string.shop_slot_back
}

/** The mascot's fitting room: tap an item to try it on, then wear it once its level is reached. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OutfitScreen(
    state: OutfitUiState,
    wardrobe: Wardrobe,
    onBack: (() -> Unit)?,
    onWear: (Accessory, Boolean) -> Unit,
    onTakeOff: (AccessorySlot) -> Unit,
    modifier: Modifier = Modifier,
) {
    var picked by rememberSaveable { mutableStateOf<Accessory?>(null) }
    var filter by rememberSaveable { mutableStateOf<AccessorySlot?>(null) }
    var dressed by remember { mutableIntStateOf(0) }
    var celebrating by remember { mutableStateOf(false) }
    LaunchedEffect(dressed) {
        if (dressed > 0) {
            celebrating = true
            delay(1800)
            celebrating = false
        }
    }
    val haptics = LocalHapticFeedback.current
    val money = LocalMonetization.current
    val isPro = money?.isPro?.collectAsStateWithLifecycle()?.value == true
    val scheme = MaterialTheme.colorScheme
    val level = XpLevel.forXp(state.xp).level
    val worn = wardrobe.visible(isPro)
    val preview = picked?.let { worn + (it.slot to it) } ?: worn
    // In the order they open, with the Pro ones at the end.
    val items = Accessory.entries.filter { filter == null || it.slot == filter }.sortedWith(compareBy({ it.pro }, { it.level }))

    Scaffold(
        modifier = modifier,
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(CoreR.string.shop_title), style = MaterialTheme.typography.headlineMedium) },
                navigationIcon = {
                    // As a tab there is nothing to go back to.
                    if (onBack != null) IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(CoreR.string.back)) }
                },
                actions = { LevelBadge(level) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                // MainScreen already pads for the status bar.
                windowInsets = WindowInsets(0),
            )
        },
        bottomBar = {
            ActionBar(
                item = picked,
                worn = worn,
                xp = state.xp,
                isPro = isPro,
                onWear = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onWear(it, isPro)
                    dressed++
                },
                onTakeOff = { onTakeOff(it); picked = null },
                onUnlockPro = { money?.openPaywall() },
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            // The stage stays put while the shelves scroll, so every try-on is in view.
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(208.dp)
                    .padding(horizontal = Spacing.md)
                    .background(Brush.verticalGradient(listOf(scheme.primary.copy(alpha = 0.16f), scheme.primary.copy(alpha = 0.04f))), RoundedCornerShape(28.dp)),
                contentAlignment = Alignment.BottomCenter,
            ) {
                Mascot(
                    if (celebrating) MascotMood.Cheer else MascotMood.Happy,
                    Modifier.padding(bottom = 14.dp),
                    size = 150.dp,
                    outfit = preview,
                )
            }
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = Spacing.md, vertical = Spacing.sm),
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
            ) {
                TactileChip(stringResource(CoreR.string.shop_all), filter == null, { filter = null })
                AccessorySlot.entries.forEach { slot ->
                    TactileChip(stringResource(nameOf(slot)), filter == slot, { filter = slot })
                }
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = Spacing.md, end = Spacing.md, bottom = Spacing.md),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                itemsIndexed(items, key = { _, item -> item.wire }) { index, item ->
                    ShelfItem(
                        item = item,
                        locked = !item.unlocked(level, isPro),
                        worn = worn[item.slot] == item,
                        selected = picked == item,
                        onClick = { picked = if (picked == item) null else item },
                        modifier = Modifier.animateItem().staggeredEntrance(index, "shop-${item.wire}"),
                    )
                }
            }
        }
    }
}

@Composable
private fun LevelBadge(level: Int) {
    Text(
        stringResource(CoreR.string.level_label, level),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .padding(end = Spacing.md)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), CircleShape)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    )
}

@Composable
private fun ShelfItem(
    item: Accessory,
    locked: Boolean,
    worn: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val name = stringResource(accessoryName(item))
    val pop by animateFloatAsState(if (selected) 1.14f else 1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium), label = "shelfPop")
    TactileBox(
        modifier = modifier
            .testTag("outfit_${item.wire}")
            .semantics { contentDescription = name; this.selected = selected },
        shape = RoundedCornerShape(20.dp),
        // The press surface paints its edge underneath, so a see-through fill would show as solid.
        container = if (selected) scheme.primary.copy(alpha = 0.12f).compositeOver(scheme.surface) else scheme.surface,
        edgeColor = if (selected) scheme.primary else scheme.outlineVariant,
        onClick = onClick,
    ) {
        Column(Modifier.fillMaxWidth().padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            AccessoryIcon(
                item,
                Modifier.fillMaxWidth(0.82f).aspectRatio(1.25f)
                    .graphicsLayer { scaleX = pop; scaleY = pop; alpha = if (locked) 0.45f else 1f },
            )
            Text(name, style = MaterialTheme.typography.labelMedium, color = scheme.onSurface, maxLines = 1, textAlign = TextAlign.Center)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                if (locked) Icon(Icons.Rounded.Lock, null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(12.dp))
                Text(
                    when {
                        worn -> stringResource(CoreR.string.shop_worn)
                        !locked -> stringResource(CoreR.string.shop_open)
                        item.pro -> "Pro"
                        else -> stringResource(CoreR.string.level_label, item.level)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (worn) scheme.primary else scheme.onSurfaceVariant,
                )
            }
        }
        if (item.pro) {
            Text(
                "PRO",
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onPrimary,
                modifier = Modifier.align(Alignment.TopStart).padding(6.dp)
                    .background(scheme.primary, CircleShape).padding(horizontal = 6.dp, vertical = 1.dp),
            )
        }
        if (worn) {
            Icon(Icons.Rounded.CheckCircle, null, tint = scheme.primary, modifier = Modifier.align(Alignment.TopEnd).padding(6.dp).size(18.dp))
        }
    }
}

/** What can be done with the picked item: put it on, take it off, or what still opens it. */
@Composable
private fun ActionBar(
    item: Accessory?,
    worn: Map<AccessorySlot, Accessory>,
    xp: Int,
    isPro: Boolean,
    onWear: (Accessory) -> Unit,
    onTakeOff: (AccessorySlot) -> Unit,
    onUnlockPro: () -> Unit,
) {
    val full = Modifier.fillMaxWidth()
    // Above the tab bar when there is one, above the system keys otherwise.
    val barInset = LocalBottomBarInset.current
    val clear = if (barInset > 0.dp) Modifier.padding(bottom = barInset) else Modifier.navigationBarsPadding()
    Box(Modifier.fillMaxWidth().then(clear).padding(horizontal = Spacing.md, vertical = Spacing.sm)) {
        val kind = when {
            item == null -> "hint"
            worn[item.slot] == item -> "worn"
            item.unlocked(XpLevel.forXp(xp).level, isPro) -> "open"
            item.pro -> "pro"
            else -> "locked"
        }
        AnimatedContent(
            targetState = kind to item,
            transitionSpec = { (fadeIn() + scaleIn(initialScale = 0.92f)) togetherWith fadeOut() },
            label = "outfitAction",
        ) { (state, target) ->
            when {
                target == null -> Text(
                    stringResource(CoreR.string.shop_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = full.padding(vertical = Spacing.sm),
                )
                state == "worn" -> LexiconOutlinedButton(stringResource(CoreR.string.shop_take_off), { onTakeOff(target.slot) }, full)
                state == "open" -> LexiconButton(stringResource(CoreR.string.shop_wear), { onWear(target) }, full)
                state == "pro" -> LexiconButton(
                    stringResource(CoreR.string.shop_unlock_pro), onUnlockPro, full, icon = Icons.Rounded.WorkspacePremium,
                )
                else -> {
                    val needed = XpLevel.totalFor(target.level)
                    Column(full, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            stringResource(CoreR.string.shop_locked, target.level, needed),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        LexiconProgressBar(xp.toFloat() / needed, full, height = 12.dp)
                        Text(
                            stringResource(CoreR.string.shop_more, (needed - xp).coerceAtLeast(0)),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
