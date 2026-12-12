package com.mea.feature_main.ui

/** One placement question: an English word and three Turkish meanings. */
internal data class PlacementQuestion(val level: String, val word: String, val options: List<String>, val correct: Int)

/**
 * A short, offline level check: three words per level, easiest first. It is bundled with the app so it works
 * before anything has been loaded and costs no request.
 */
internal val PLACEMENT_QUESTIONS = listOf(
    PlacementQuestion("A1", "apple", listOf("elma", "masa", "yağmur"), 0),
    PlacementQuestion("A1", "cheap", listOf("uzak", "ucuz", "temiz"), 1),
    PlacementQuestion("A1", "borrow", listOf("satmak", "boyamak", "ödünç almak"), 2),
    PlacementQuestion("A2", "journey", listOf("yolculuk", "gazete", "komşu"), 0),
    PlacementQuestion("A2", "improve", listOf("ispatlamak", "geliştirmek", "ertelemek"), 1),
    PlacementQuestion("A2", "crowded", listOf("sessiz", "eğri", "kalabalık"), 2),
    PlacementQuestion("B1", "reliable", listOf("güvenilir", "kırılgan", "isteksiz"), 0),
    PlacementQuestion("B1", "achieve", listOf("vazgeçmek", "başarmak", "suçlamak"), 1),
    PlacementQuestion("B1", "nevertheless", listOf("bu nedenle", "bu arada", "yine de"), 2),
)

/** How many of a level's three words must be right to move past it. */
private const val PASS = 2

/**
 * The level to start new words at: the first one the learner has not mastered, or the highest if all were passed.
 * [answers] holds one entry per question reached; a missing entry counts as not known.
 */
internal fun placementLevel(answers: List<Boolean>): String {
    PLACEMENT_QUESTIONS.map { it.level }.distinct().forEach { level ->
        val right = PLACEMENT_QUESTIONS.indices.count { PLACEMENT_QUESTIONS[it].level == level && answers.getOrElse(it) { false } }
        if (right < PASS) return level
    }
    return PLACEMENT_QUESTIONS.last().level
}

/** True once a level is finished without passing it: harder words would only be guesses. */
internal fun placementFinished(answers: List<Boolean>): Boolean {
    if (answers.size >= PLACEMENT_QUESTIONS.size) return true
    if (answers.isEmpty() || answers.size % 3 != 0) return false
    return answers.takeLast(3).count { it } < PASS
}
