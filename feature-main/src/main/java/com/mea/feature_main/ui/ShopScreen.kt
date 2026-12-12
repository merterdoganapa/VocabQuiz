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
import androidx.compose.material.icons.rounded.Diamond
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
import com.mea.core_ui.components.AnimatedCounter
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
fun ShopRoute(onBack: () -> Unit, viewModel: ShopViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val wardrobe by viewModel.wardrobe.collectAsStateWithLifecycle()
    ShopScreen(state, wardrobe, onBack, viewModel::load, viewModel::buy, viewModel::wear, viewModel::takeOff)
}

@StringRes
private fun nameOf(item: Accessory): Int = when (item) {
    Accessory.BowTie -> CoreR.string.item_bow_tie
    Accessory.RoundGlasses -> CoreR.string.item_round_glasses
    Accessory.PartyHat -> CoreR.string.item_party_hat
    Accessory.Scarf -> CoreR.string.item_scarf
    Accessory.Sunglasses -> CoreR.string.item_sunglasses
    Accessory.Cap -> CoreR.string.item_cap
    Accessory.Headphones -> CoreR.string.item_headphones
    Accessory.StarGlasses -> CoreR.string.item_star_glasses
    Accessory.TopHat -> CoreR.string.item_top_hat
    Accessory.GraduationCap -> CoreR.string.item_graduation_cap
    Accessory.Cape -> CoreR.string.item_cape
    Accessory.Crown -> CoreR.string.item_crown
    Accessory.Tie -> CoreR.string.item_tie
    Accessory.Beanie -> CoreR.string.item_beanie
    Accessory.FlowerLei -> CoreR.string.item_flower_lei
    Accessory.HeartGlasses -> CoreR.string.item_heart_glasses
    Accessory.FlowerCrown -> CoreR.string.item_flower_crown
    Accessory.Monocle -> CoreR.string.item_monocle
    Accessory.Backpack -> CoreR.string.item_backpack
    Accessory.CowboyHat -> CoreR.string.item_cowboy_hat
    Accessory.PirateHat -> CoreR.string.item_pirate_hat
    Accessory.NeonVisor -> CoreR.string.item_neon_visor
    Accessory.GoldChain -> CoreR.string.item_gold_chain
    Accessory.Halo -> CoreR.string.item_halo
    Accessory.WizardHat -> CoreR.string.item_wizard_hat
    Accessory.AngelWings -> CoreR.string.item_angel_wings
    Accessory.DiamondCrown -> CoreR.string.item_diamond_crown
}

@StringRes
private fun nameOf(slot: AccessorySlot): Int = when (slot) {
    AccessorySlot.Head -> CoreR.string.shop_slot_head
    AccessorySlot.Face -> CoreR.string.shop_slot_face
    AccessorySlot.Neck -> CoreR.string.shop_slot_neck
    AccessorySlot.Back -> CoreR.string.shop_slot_back
}

/** The mascot's fitting room: tap an item to try it on, then buy, wear or take it off. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopScreen(
    state: ShopUiState,
    wardrobe: Wardrobe,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onBuy: (Accessory) -> Unit,
    onWear: (Accessory) -> Unit,
    onTakeOff: (AccessorySlot) -> Unit,
    modifier: Modifier = Modifier,
) {
    var picked by rememberSaveable { mutableStateOf<Accessory?>(null) }
    var filter by rememberSaveable { mutableStateOf<AccessorySlot?>(null) }
    var celebrating by remember { mutableStateOf(false) }
    // Purchases already celebrated, so coming back to the screen does not replay the last one.
    var seen by rememberSaveable { mutableIntStateOf(state.purchases) }
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(state.purchases) {
        if (state.purchases > seen) {
            seen = state.purchases
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            celebrating = true
            delay(1800)
            celebrating = false
        }
    }
    val money = LocalMonetization.current
    val isPro = money?.isPro?.collectAsStateWithLifecycle()?.value == true
    val scheme = MaterialTheme.colorScheme
    val balance = state.xp?.let(wardrobe::balance)
    val preview = picked?.let { wardrobe.worn + (it.slot to it) } ?: wardrobe.worn
    val items = Accessory.entries.filter { filter == null || it.slot == filter }

    Scaffold(
        modifier = modifier,
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(CoreR.string.shop_title), style = MaterialTheme.typography.headlineMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(CoreR.string.back)) }
                },
                actions = { if (balance != null) Balance(balance) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                // MainScreen already pads for the status bar.
                windowInsets = WindowInsets(0),
            )
        },
        bottomBar = {
            ActionBar(
                item = picked,
                wardrobe = wardrobe,
                balance = balance,
                failed = state.failed,
                buying = state.buying,
                buyFailed = state.buyFailed,
                isPro = isPro,
                onRetry = onRetry,
                onBuy = onBuy,
                onUnlockPro = { money?.openPaywall() },
                onWear = onWear,
                onTakeOff = { onTakeOff(it); picked = null },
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
                        owned = item in wardrobe.owned,
                        worn = wardrobe.worn[item.slot] == item,
                        affordable = balance != null && balance >= item.price && (!item.pro || isPro),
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
private fun Balance(balance: Int) {
    Row(
        Modifier
            .padding(end = Spacing.md)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), CircleShape)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(Icons.Rounded.Diamond, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        AnimatedCounter(balance, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary) { "$it XP" }
    }
}

@Composable
private fun ShelfItem(
    item: Accessory,
    owned: Boolean,
    worn: Boolean,
    affordable: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val name = stringResource(nameOf(item))
    val pop by animateFloatAsState(if (selected) 1.14f else 1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium), label = "shelfPop")
    TactileBox(
        modifier = modifier
            .testTag("shop_${item.wire}")
            .semantics { contentDescription = name; this.selected = selected },
        shape = RoundedCornerShape(20.dp),
        container = if (selected) scheme.primary.copy(alpha = 0.12f).compositeOver(scheme.surface) else scheme.surface,
        edgeColor = if (selected) scheme.primary else scheme.outlineVariant,
        onClick = onClick,
    ) {
        Column(Modifier.fillMaxWidth().padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            AccessoryIcon(item, Modifier.fillMaxWidth(0.82f).aspectRatio(1.25f).graphicsLayer { scaleX = pop; scaleY = pop })
            Text(name, style = MaterialTheme.typography.labelMedium, color = scheme.onSurface, maxLines = 1, textAlign = TextAlign.Center)
            if (owned) {
                Text(
                    stringResource(if (worn) CoreR.string.shop_worn else CoreR.string.shop_owned),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (worn) scheme.primary else scheme.onSurfaceVariant,
                )
            } else {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    val color = if (affordable) scheme.primary else scheme.onSurfaceVariant
                    Icon(Icons.Rounded.Diamond, null, tint = color, modifier = Modifier.size(13.dp))
                    Text("${item.price}", style = MaterialTheme.typography.labelSmall, color = color)
                }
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

/** What can be done with the picked item: buy it, put it on or take it off. */
@Composable
private fun ActionBar(
    item: Accessory?,
    wardrobe: Wardrobe,
    balance: Int?,
    failed: Boolean,
    buying: Boolean,
    buyFailed: Boolean,
    isPro: Boolean,
    onRetry: () -> Unit,
    onBuy: (Accessory) -> Unit,
    onUnlockPro: () -> Unit,
    onWear: (Accessory) -> Unit,
    onTakeOff: (AccessorySlot) -> Unit,
) {
    val full = Modifier.fillMaxWidth()
    Box(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = Spacing.md, vertical = Spacing.sm)) {
        val kind = when {
            failed -> "failed"
            item == null -> "hint"
            wardrobe.worn[item.slot] == item -> "worn"
            item in wardrobe.owned -> "owned"
            item.pro && !isPro -> "pro"
            balance != null && balance >= item.price -> "buy"
            else -> "short"
        }
        AnimatedContent(
            targetState = kind to item,
            transitionSpec = { (fadeIn() + scaleIn(initialScale = 0.92f)) togetherWith fadeOut() },
            label = "shopAction",
        ) { (state, target) ->
            when {
                state == "failed" -> LexiconOutlinedButton(stringResource(CoreR.string.retry), onRetry, full)
                target == null -> Text(
                    stringResource(CoreR.string.shop_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = full.padding(vertical = Spacing.sm),
                )
                state == "worn" -> LexiconOutlinedButton(stringResource(CoreR.string.shop_take_off), { onTakeOff(target.slot) }, full)
                state == "owned" -> LexiconButton(stringResource(CoreR.string.shop_wear), { onWear(target) }, full)
                state == "pro" -> LexiconButton(
                    stringResource(CoreR.string.shop_unlock_pro), onUnlockPro, full, icon = Icons.Rounded.WorkspacePremium,
                )
                state == "buy" -> Column(full, horizontalAlignment = Alignment.CenterHorizontally) {
                    if (buyFailed) {
                        Text(stringResource(CoreR.string.shop_buy_failed), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error)
                    }
                    LexiconButton(stringResource(CoreR.string.shop_buy, target.price), { if (!buying) onBuy(target) }, full, enabled = !buying)
                }
                else -> LexiconButton(
                    stringResource(CoreR.string.shop_short, (target.price - (balance ?: 0)).coerceAtLeast(0)),
                    {},
                    full,
                    enabled = false,
                )
            }
        }
    }
}
