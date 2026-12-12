package com.mea.feature_main.domain.model

import com.mea.core_data.data.mapper.toDomain
import com.mea.core_data.data.model.Word
import com.mea.core_data.data.model.learnerEntries
import com.mea.core_data.badges.BadgeCatalog
import com.mea.core_data.session.XpLevel
import com.mea.feature_main.data.model.StatsResponse

data class Stats(
    val learnedCount: Int = 0,
    val quizMasteredCount: Int = 0,
    val totalWords: Int = 0,
    val streak: Int = 0,
    val longestStreak: Int = 0,
    val sessionsCompleted: Int = 0,
    val quizzesCompleted: Int = 0,
    val totalStudySec: Int = 0,
    val todayStudied: Int = 0,
    val levels: List<LevelProgress> = emptyList(),
    val activeDates: Set<String> = emptySet(),
    val daily: List<DailyCount> = emptyList(),
    val weeklyAccuracy: List<WeekAccuracy> = emptyList(),
    val hardWords: List<HardWord> = emptyList(),
    val reviewDue: Int = 0,
    val badges: List<BadgeStatus> = emptyList(),
    val xp: Int = 0,
    val freezes: Int = 0,
    val quests: List<Quest> = emptyList(),
    val week: List<Boolean> = emptyList(),
    val lastLogin: String = "",
    val recommended: List<Word> = emptyList(),
) {
    /** Nothing studied yet: the screen shows guidance instead of empty charts. */
    val isEmpty: Boolean get() = learnedCount == 0 && sessionsCompleted == 0
    val earnedBadges: Int get() = badges.count { it.earned }
    val xpLevel: XpLevel get() = XpLevel.forXp(xp)

    /** The unearned badge closest to done (ignoring one-shot goals), for the "next badge" card. */
    val nextBadge: BadgeStatus?
        get() = badges.filter { !it.earned && it.target > 1 && BadgeCatalog.find(it.id) != null }.maxByOrNull { it.ratio }
}

/** One of the day's quests; [id] is "words", "quiz" or "review". */
data class Quest(val id: String, val current: Int, val target: Int, val done: Boolean) {
    val ratio: Float get() = if (target == 0) 0f else (current.toFloat() / target).coerceIn(0f, 1f)
}

data class LevelProgress(val level: String, val learned: Int, val total: Int) {
    val ratio: Float get() = if (total == 0) 0f else (learned.toFloat() / total).coerceIn(0f, 1f)
}

data class DailyCount(val date: String, val studied: Int, val correct: Int = 0, val wrong: Int = 0)

data class WeekAccuracy(val weekStart: String, val correct: Int, val wrong: Int) {
    val total: Int get() = correct + wrong
    /** Null when no quiz answers were recorded that week. */
    val ratio: Float? get() = if (total == 0) null else correct.toFloat() / total
}

data class HardWord(
    val id: String,
    val word: String,
    val level: String,
    val translation: String,
    val wrongCount: Int,
)

data class BadgeStatus(
    val id: String,
    val current: Int,
    val target: Int,
    val earned: Boolean,
) {
    val ratio: Float get() = if (target == 0) 0f else (current.toFloat() / target).coerceIn(0f, 1f)
}

fun StatsResponse.toDomain(): Stats = Stats(
    learnedCount = summary?.learnedCount ?: 0,
    quizMasteredCount = summary?.quizMasteredCount ?: 0,
    totalWords = summary?.totalWords ?: 0,
    streak = summary?.streak ?: 0,
    longestStreak = summary?.longestStreak ?: 0,
    sessionsCompleted = summary?.sessionsCompleted ?: 0,
    quizzesCompleted = summary?.quizzesCompleted ?: 0,
    totalStudySec = summary?.totalStudySec ?: 0,
    xp = summary?.xp ?: 0,
    freezes = summary?.freezes ?: 0,
    quests = quests.orEmpty().mapNotNull { q ->
        q.id?.let { Quest(it, q.current ?: 0, q.target ?: 0, q.done == true) }
    },
    todayStudied = today?.studied ?: 0,
    levels = levels.orEmpty().mapNotNull { l ->
        l.level?.let { LevelProgress(it, l.learned ?: 0, l.total ?: 0) }
    },
    activeDates = activeDates.orEmpty().toSet(),
    daily = daily.orEmpty().mapNotNull { d -> d.date?.let { DailyCount(it, d.studied ?: 0, d.correct ?: 0, d.wrong ?: 0) } },
    weeklyAccuracy = weeklyAccuracy.orEmpty().mapNotNull { w ->
        w.weekStart?.let { WeekAccuracy(it, w.correct ?: 0, w.wrong ?: 0) }
    },
    hardWords = hardWords.orEmpty().mapNotNull { h ->
        val id = h.id ?: return@mapNotNull null
        HardWord(id, h.word.orEmpty(), h.level.orEmpty(), h.translations?.learnerEntries()?.firstOrNull()?.translation.orEmpty(), h.wrongCount ?: 0)
    },
    reviewDue = reviewDue ?: 0,
    week = List(7) { week?.getOrNull(it) == true },
    lastLogin = lastLogin.orEmpty(),
    recommended = recommended.orEmpty().map { it.toDomain() },
    badges = badges.orEmpty().mapNotNull { b ->
        b.id?.let { BadgeStatus(it, b.current ?: 0, b.target ?: 0, b.earned == true) }
    },
)
