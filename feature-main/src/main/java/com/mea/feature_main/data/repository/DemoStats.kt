package com.mea.feature_main.data.repository

import android.content.Context
import android.content.pm.ApplicationInfo
import com.mea.core_data.data.model.Example
import com.mea.core_data.data.model.Word
import com.mea.core_data.data.model.WordTranslation
import com.mea.feature_main.domain.model.BadgeStatus
import com.mea.feature_main.domain.model.DailyCount
import com.mea.feature_main.domain.model.HardWord
import com.mea.feature_main.domain.model.LevelProgress
import com.mea.feature_main.domain.model.Quest
import com.mea.feature_main.domain.model.Stats
import com.mea.feature_main.domain.model.WeekAccuracy
import java.io.File
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Made-up statistics for store screenshots, so a real account never has to be filled with test data or shown.
 * Only a debuggable build with a `demo-stats` file in its private folder uses them; a release build never does.
 * Turn on: `adb shell run-as com.mea.vocabquiz touch files/demo-stats`, off: `rm files/demo-stats`.
 */
object DemoStats {
    fun enabled(context: Context): Boolean =
        context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0 && File(context.filesDir, "demo-stats").exists()

    /** A made-up profile, so the real account name and photo never show in a screenshot. */
    fun user(): com.mea.core_data.data.UserData = com.mea.core_data.data.UserData("", "demo", "Alex", null)

    private data class Sample(val id: String, val word: String, val level: String, val pos: String, val tr: String, val es: String, val sentence: String, val sentenceTr: String, val sentenceEs: String)

    private val samples = listOf(
        Sample("demo1", "bicycle", "A1", "noun", "bisiklet", "bicicleta", "I ride my bicycle to school.", "Okula bisikletimle gidiyorum.", "Voy al colegio en bicicleta."),
        Sample("demo2", "journey", "A2", "noun", "yolculuk", "viaje", "The journey took three hours.", "Yolculuk üç saat sürdü.", "El viaje duró tres horas."),
        Sample("demo3", "borrow", "A2", "verb", "ödünç almak", "pedir prestado", "Can I borrow your pen?", "Kalemini ödünç alabilir miyim?", "¿Puedo pedirte prestado el bolígrafo?"),
    )

    private fun word(s: Sample, language: String): Word {
        val (meaning, example) = if (language == "es") s.es to s.sentenceEs else s.tr to s.sentenceTr
        return Word(s.id, s.word, s.level, s.pos, hashMapOf(language to listOf(WordTranslation(meaning, listOf(Example(s.sentence, example))))))
    }

    fun stats(language: String, today: LocalDate = LocalDate.now()): Stats {
        val lang = if (language == "es") "es" else "tr"
        val monday = today.minusDays((today.dayOfWeek.value - 1).toLong())
        val streak = 12
        val studiedPerDay = listOf(10, 14, 8, 12, 15, 9, 11, 13, 10, 16, 12, 7)
        val days = (0 until streak).map { today.minusDays(it.toLong()) }
        val earned = mapOf("first_page" to 10, "word_collector" to 50, "pocket_dictionary" to 100, "warm_up" to 3, "full_week" to 7, "two_weeks" to 14, "first_quiz" to 1, "quiz_regular" to 10, "rising_star" to 5)
        val targets = mapOf("scholar" to (164 to 250), "habit" to (21 to 30), "quiz_veteran" to (31 to 50), "achiever" to (5 to 10), "three_weeks" to (21 to 21))
        return Stats(
            learnedCount = 164, quizMasteredCount = 96, totalWords = 3442, streak = streak, longestStreak = 21,
            sessionsCompleted = 47, quizzesCompleted = 31, totalStudySec = 38_400, todayStudied = 7,
            levels = listOf(LevelProgress("A1", 110, 988), LevelProgress("A2", 38, 895), LevelProgress("B1", 14, 811), LevelProgress("B2", 2, 727)),
            activeDates = days.map { it.toString() }.toSet(),
            daily = (13 downTo 0).map { back ->
                val day = today.minusDays(back.toLong())
                val index = back
                val studied = if (index < streak) studiedPerDay[index] else 0
                DailyCount(day.toString(), studied, correct = studied * 4 / 5, wrong = studied / 5)
            },
            weeklyAccuracy = listOf(70, 74, 78, 81, 84, 88).mapIndexed { i, pct ->
                WeekAccuracy(monday.minus(5L - i, ChronoUnit.WEEKS).toString(), pct, 100 - pct)
            },
            hardWords = listOf(
                HardWord("demo4", "although", "B1", if (lang == "es") "aunque" else "rağmen", 4),
                HardWord("demo5", "borrow", "A2", if (lang == "es") "pedir prestado" else "ödünç almak", 3),
                HardWord("demo6", "tidy", "B1", if (lang == "es") "ordenado" else "derli toplu", 3),
            ),
            reviewDue = 24,
            badges = earned.map { (id, target) -> BadgeStatus(id, target, target, true) } +
                targets.map { (id, pair) -> BadgeStatus(id, pair.first, pair.second, pair.first >= pair.second) },
            xp = 1240, freezes = 2,
            quests = listOf(Quest("words", 7, 10, false), Quest("quiz", 2, 2, true), Quest("review", 5, 10, false)),
            week = List(7) { !monday.plusDays(it.toLong()).isAfter(today) },
            lastLogin = today.toString(),
            recommended = samples.map { word(it, lang) },
        )
    }
}
