package com.mea.feature_main.ui

/** One placement question: an English word; [correct] is the right one of its three meanings (R.array.placement_options). */
internal data class PlacementQuestion(val level: String, val word: String, val correct: Int)

/**
 * A short, offline level check: three words per level, easiest first. It is bundled with the app so it works
 * before anything has been loaded and costs no request.
 */
internal val PLACEMENT_QUESTIONS = listOf(
    PlacementQuestion("A1", "apple", correct = 1),
    PlacementQuestion("A1", "cheap", correct = 2),
    PlacementQuestion("A1", "borrow", correct = 0),
    PlacementQuestion("A2", "journey", correct = 2),
    PlacementQuestion("A2", "improve", correct = 1),
    PlacementQuestion("A2", "crowded", correct = 2),
    PlacementQuestion("B1", "reliable", correct = 1),
    PlacementQuestion("B1", "achieve", correct = 1),
    PlacementQuestion("B1", "nevertheless", correct = 0),
    PlacementQuestion("B2", "capable", correct = 1),
    PlacementQuestion("B2", "harmful", correct = 0),
    PlacementQuestion("B2", "distribute", correct = 2),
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
