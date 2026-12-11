package com.mea.core_ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.mea.core_data.R as CoreR
import com.mea.core_data.badges.BadgeCatalog
import com.mea.core_data.session.EarnedBadge

/** Names of newly earned badges this app knows, as a card; nothing when there is nothing to show. */
@Composable
fun NewBadgesSection(newBadges: List<EarnedBadge>) {
    val defs = newBadges.mapNotNull { BadgeCatalog.find(it.id) }
    if (defs.isEmpty()) return
    val shown = defs.take(3).map { stringResource(it.nameRes) }
    val extra = defs.size - shown.size
    val detail = shown.joinToString(", ") + if (extra > 0) " " + stringResource(CoreR.string.new_badges_more, extra) else ""
    NewBadgesCard(
        title = if (defs.size == 1) stringResource(CoreR.string.new_badge_title) else stringResource(CoreR.string.new_badges_title, defs.size),
        detail = detail,
    )
}
