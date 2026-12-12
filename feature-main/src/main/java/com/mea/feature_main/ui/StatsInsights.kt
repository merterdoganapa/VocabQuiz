package com.mea.feature_main.ui

import com.mea.feature_main.domain.model.DailyCount
import java.time.DayOfWeek
import java.time.LocalDate

/** Answers over a run of days; [studied] is every answer, right or wrong. */
data class PeriodSummary(val studied: Int, val correct: Int, val wrong: Int, val activeDays: Int) {
    /** Percentage of right answers, null when nothing was answered. */
    val accuracy: Int? get() = if (correct + wrong == 0) null else Math.round(correct * 100f / (correct + wrong))
}

internal fun summarize(days: List<DailyCount>) = PeriodSummary(
    studied = days.sumOf { it.studied },
    correct = days.sumOf { it.correct },
    wrong = days.sumOf { it.wrong },
    activeDays = days.count { it.studied > 0 },
)

/** The last seven days of [daily] (oldest first) and the seven before them. */
internal fun weekOverWeek(daily: List<DailyCount>): Pair<PeriodSummary, PeriodSummary> =
    summarize(daily.takeLast(7)) to summarize(daily.dropLast(7).takeLast(7))

/** The weekday with the most answers; null until there are three study days to compare. */
internal fun busiestWeekday(daily: List<DailyCount>): DayOfWeek? {
    val active = daily.filter { it.studied > 0 }
    if (active.size < 3) return null
    return active
        .mapNotNull { day -> runCatching { LocalDate.parse(day.date).dayOfWeek }.getOrNull()?.let { it to day.studied } }
        .groupBy({ it.first }, { it.second })
        .maxByOrNull { it.value.sum() }
        ?.key
}
