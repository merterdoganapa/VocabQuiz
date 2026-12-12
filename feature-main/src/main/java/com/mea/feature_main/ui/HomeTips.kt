package com.mea.feature_main.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.res.stringResource
import com.mea.core_data.R as CoreR
import com.mea.core_ui.components.LocalMascotHost
import com.mea.core_ui.components.LocalMascotName
import com.mea.core_ui.components.MascotAction
import com.mea.core_ui.components.MascotMessage
import com.mea.core_ui.components.MascotMood
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.delay

/** How many due words make a review worth interrupting for. */
internal const val REVIEW_NUDGE_FROM = 10
private const val EVENING_HOUR = 18

enum class HomeTip { Welcome, GoalReached, StreakAtRisk, ReviewWaiting }

/** The most useful thing to say on Home right now, in order of urgency. */
internal fun homeTips(state: HomeUiState, hour: Int): List<HomeTip> {
    if (state.isLoading || state.hasError) return emptyList()
    val streak = state.activity?.streak ?: 0
    return listOfNotNull(
        HomeTip.Welcome,
        HomeTip.GoalReached.takeIf { state.dailyGoal > 0 && state.todayStudied >= state.dailyGoal },
        HomeTip.StreakAtRisk.takeIf { streak > 0 && state.todayStudied == 0 && hour >= EVENING_HOUR },
        HomeTip.ReviewWaiting.takeIf { state.reviewDue >= REVIEW_NUDGE_FROM },
    )
}

/** Says hello once ever, then at most one tip a day. */
@Composable
internal fun HomeMascotTips(state: HomeUiState, onLearn: () -> Unit, onReview: () -> Unit) {
    val host = LocalMascotHost.current
    val name = LocalMascotName.current
    val ok = stringResource(CoreR.string.mascot_ok)
    val later = MascotAction(stringResource(CoreR.string.mascot_later))
    val streak = state.activity?.streak ?: 0
    val messages = mapOf(
        HomeTip.Welcome to MascotMessage(
            "welcome", stringResource(CoreR.string.mascot_welcome_title, name),
            stringResource(CoreR.string.mascot_welcome_text), MascotMood.Cheer, MascotAction(ok),
        ),
        HomeTip.GoalReached to MascotMessage(
            "goal", stringResource(CoreR.string.mascot_goal_title),
            stringResource(CoreR.string.mascot_goal_text, state.todayStudied), MascotMood.Cheer, MascotAction(ok),
        ),
        HomeTip.StreakAtRisk to MascotMessage(
            "streak", stringResource(CoreR.string.mascot_streak_title, streak),
            stringResource(CoreR.string.mascot_streak_text), MascotMood.Sleepy,
            MascotAction(stringResource(CoreR.string.mascot_learn_now), onLearn), later,
        ),
        HomeTip.ReviewWaiting to MascotMessage(
            "review", stringResource(CoreR.string.mascot_review_title, state.reviewDue),
            stringResource(CoreR.string.mascot_review_text), MascotMood.Happy,
            MascotAction(stringResource(CoreR.string.mascot_review_now), onReview), later,
        ),
    )
    val tips = homeTips(state, LocalTime.now().hour)
    LaunchedEffect(tips) {
        if (tips.isEmpty()) return@LaunchedEffect
        // Let the screen's own entrance finish first.
        delay(1200)
        if (host.showOnce("home_welcome", messages.getValue(HomeTip.Welcome))) return@LaunchedEffect
        val tip = tips.firstOrNull { it != HomeTip.Welcome } ?: return@LaunchedEffect
        host.showOnce("home_daily", messages.getValue(tip), LocalDate.now().toString())
    }
}
