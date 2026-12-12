package com.mea.feature_main.data.model

import com.mea.core_network.Response

class StatsApiResponse : Response<StatsResponse>()

/** Wire format of /api/get-stats. Gson bypasses defaults, so lists may arrive null. */
data class StatsResponse(
    val summary: StatsSummaryDto?,
    val today: DayCountsDto?,
    val levels: List<LevelProgressDto>?,
    val activeDates: List<String>?,
    val daily: List<DailyDto>?,
    val weeklyAccuracy: List<WeekAccuracyDto>?,
    val hardWords: List<HardWordDto>?,
    val reviewDue: Int?,
    val badges: List<BadgeProgressDto>?,
    val quests: List<QuestDto>? = null,
    /** Which days of this week were studied, Monday first. */
    val week: List<Boolean>? = null,
    val lastLogin: String? = null,
    val recommended: List<com.mea.core_data.domain.WordDto>? = null,
)

data class QuestDto(val id: String?, val target: Int?, val current: Int?, val done: Boolean?)

data class StatsSummaryDto(
    val learnedCount: Int?,
    val quizMasteredCount: Int?,
    val totalWords: Int?,
    val streak: Int?,
    val longestStreak: Int?,
    val sessionsCompleted: Int?,
    val quizzesCompleted: Int?,
    val totalStudySec: Int?,
    val xp: Int?,
    val freezes: Int?,
)

data class DayCountsDto(val studied: Int?, val correct: Int?, val wrong: Int?)
data class LevelProgressDto(val level: String?, val learned: Int?, val total: Int?)
data class DailyDto(val date: String?, val studied: Int?, val correct: Int?, val wrong: Int?)
data class WeekAccuracyDto(val weekStart: String?, val correct: Int?, val wrong: Int?)
data class HardWordDto(
    val id: String?,
    val word: String?,
    val level: String?,
    val partOfSpeech: String?,
    /** Same shape as everywhere else: language code to translations. */
    val translations: Map<String, List<com.mea.core_data.data.model.WordTranslation>>?,
    val wrongCount: Int?,
)
data class BadgeProgressDto(
    val id: String?,
    val group: String?,
    val current: Int?,
    val target: Int?,
    val earned: Boolean?,
    val earnedAt: Long?,
)
