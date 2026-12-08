package com.mea.core_data.badges

import androidx.annotation.StringRes
import com.mea.core_data.R

enum class BadgeGroup { Words, Streak, Quiz, Level }

/** How a badge looks and reads. The server decides when it is earned; ids must match its rules. */
data class BadgeDefinition(
    val id: String,
    val group: BadgeGroup,
    @StringRes val nameRes: Int,
    @StringRes val descriptionRes: Int,
)

object BadgeCatalog {
    val all: List<BadgeDefinition> = listOf(
        BadgeDefinition("first_page", BadgeGroup.Words, R.string.badge_first_page, R.string.badge_first_page_desc),
        BadgeDefinition("pocket_dictionary", BadgeGroup.Words, R.string.badge_pocket_dictionary, R.string.badge_pocket_dictionary_desc),
        BadgeDefinition("dictionary", BadgeGroup.Words, R.string.badge_dictionary, R.string.badge_dictionary_desc),
        BadgeDefinition("encyclopedia", BadgeGroup.Words, R.string.badge_encyclopedia, R.string.badge_encyclopedia_desc),
        BadgeDefinition("warm_up", BadgeGroup.Streak, R.string.badge_warm_up, R.string.badge_warm_up_desc),
        BadgeDefinition("full_week", BadgeGroup.Streak, R.string.badge_full_week, R.string.badge_full_week_desc),
        BadgeDefinition("habit", BadgeGroup.Streak, R.string.badge_habit, R.string.badge_habit_desc),
        BadgeDefinition("first_quiz", BadgeGroup.Quiz, R.string.badge_first_quiz, R.string.badge_first_quiz_desc),
        BadgeDefinition("flawless", BadgeGroup.Quiz, R.string.badge_flawless, R.string.badge_flawless_desc),
        BadgeDefinition("sharp_eye", BadgeGroup.Quiz, R.string.badge_sharp_eye, R.string.badge_sharp_eye_desc),
        BadgeDefinition("a1_done", BadgeGroup.Level, R.string.badge_a1_done, R.string.badge_a1_done_desc),
        BadgeDefinition("a2_done", BadgeGroup.Level, R.string.badge_a2_done, R.string.badge_a2_done_desc),
        BadgeDefinition("b1_done", BadgeGroup.Level, R.string.badge_b1_done, R.string.badge_b1_done_desc),
    )

    private val byId = all.associateBy { it.id }

    /** Null for an id this app version does not know (a badge added on the server later). */
    fun find(id: String): BadgeDefinition? = byId[id]
}
