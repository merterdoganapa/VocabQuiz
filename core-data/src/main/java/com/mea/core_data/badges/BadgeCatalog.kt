package com.mea.core_data.badges

import androidx.annotation.StringRes
import com.mea.core_data.R

enum class BadgeGroup { Words, Streak, Quiz, Level, Xp, Activity, Time, Match, Quests, Speed, Spell }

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
        BadgeDefinition("word_collector", BadgeGroup.Words, R.string.badge_word_collector, R.string.badge_word_collector_desc),
        BadgeDefinition("pocket_dictionary", BadgeGroup.Words, R.string.badge_pocket_dictionary, R.string.badge_pocket_dictionary_desc),
        BadgeDefinition("scholar", BadgeGroup.Words, R.string.badge_scholar, R.string.badge_scholar_desc),
        BadgeDefinition("dictionary", BadgeGroup.Words, R.string.badge_dictionary, R.string.badge_dictionary_desc),
        BadgeDefinition("encyclopedia", BadgeGroup.Words, R.string.badge_encyclopedia, R.string.badge_encyclopedia_desc),
        BadgeDefinition("warm_up", BadgeGroup.Streak, R.string.badge_warm_up, R.string.badge_warm_up_desc),
        BadgeDefinition("full_week", BadgeGroup.Streak, R.string.badge_full_week, R.string.badge_full_week_desc),
        BadgeDefinition("two_weeks", BadgeGroup.Streak, R.string.badge_two_weeks, R.string.badge_two_weeks_desc),
        BadgeDefinition("habit", BadgeGroup.Streak, R.string.badge_habit, R.string.badge_habit_desc),
        BadgeDefinition("two_months", BadgeGroup.Streak, R.string.badge_two_months, R.string.badge_two_months_desc),
        BadgeDefinition("centurion", BadgeGroup.Streak, R.string.badge_centurion, R.string.badge_centurion_desc),
        BadgeDefinition("year_round", BadgeGroup.Streak, R.string.badge_year_round, R.string.badge_year_round_desc),
        BadgeDefinition("first_quiz", BadgeGroup.Quiz, R.string.badge_first_quiz, R.string.badge_first_quiz_desc),
        BadgeDefinition("quiz_regular", BadgeGroup.Quiz, R.string.badge_quiz_regular, R.string.badge_quiz_regular_desc),
        BadgeDefinition("quiz_veteran", BadgeGroup.Quiz, R.string.badge_quiz_veteran, R.string.badge_quiz_veteran_desc),
        BadgeDefinition("quiz_master", BadgeGroup.Quiz, R.string.badge_quiz_master, R.string.badge_quiz_master_desc),
        BadgeDefinition("flawless", BadgeGroup.Quiz, R.string.badge_flawless, R.string.badge_flawless_desc),
        BadgeDefinition("sharp_eye", BadgeGroup.Quiz, R.string.badge_sharp_eye, R.string.badge_sharp_eye_desc),
        BadgeDefinition("perfectionist", BadgeGroup.Quiz, R.string.badge_perfectionist, R.string.badge_perfectionist_desc),
        BadgeDefinition("a1_done", BadgeGroup.Level, R.string.badge_a1_done, R.string.badge_a1_done_desc),
        BadgeDefinition("a2_done", BadgeGroup.Level, R.string.badge_a2_done, R.string.badge_a2_done_desc),
        BadgeDefinition("b1_done", BadgeGroup.Level, R.string.badge_b1_done, R.string.badge_b1_done_desc),
        BadgeDefinition("b2_done", BadgeGroup.Level, R.string.badge_b2_done, R.string.badge_b2_done_desc),
        BadgeDefinition("rising_star", BadgeGroup.Xp, R.string.badge_rising_star, R.string.badge_rising_star_desc),
        BadgeDefinition("achiever", BadgeGroup.Xp, R.string.badge_achiever, R.string.badge_achiever_desc),
        BadgeDefinition("legend", BadgeGroup.Xp, R.string.badge_legend, R.string.badge_legend_desc),
        BadgeDefinition("seedling", BadgeGroup.Words, R.string.badge_seedling, R.string.badge_seedling_desc),
        BadgeDefinition("word_hoarder", BadgeGroup.Words, R.string.badge_word_hoarder, R.string.badge_word_hoarder_desc),
        BadgeDefinition("walking_dictionary", BadgeGroup.Words, R.string.badge_walking_dictionary, R.string.badge_walking_dictionary_desc),
        BadgeDefinition("lexicon_master", BadgeGroup.Words, R.string.badge_lexicon_master, R.string.badge_lexicon_master_desc),
        BadgeDefinition("three_weeks", BadgeGroup.Streak, R.string.badge_three_weeks, R.string.badge_three_weeks_desc),
        BadgeDefinition("half_year", BadgeGroup.Streak, R.string.badge_half_year, R.string.badge_half_year_desc),
        BadgeDefinition("quiz_legend", BadgeGroup.Quiz, R.string.badge_quiz_legend, R.string.badge_quiz_legend_desc),
        BadgeDefinition("mastermind", BadgeGroup.Quiz, R.string.badge_mastermind, R.string.badge_mastermind_desc),
        BadgeDefinition("newcomer", BadgeGroup.Xp, R.string.badge_newcomer, R.string.badge_newcomer_desc),
        BadgeDefinition("champion", BadgeGroup.Xp, R.string.badge_champion, R.string.badge_champion_desc),
        BadgeDefinition("immortal", BadgeGroup.Xp, R.string.badge_immortal, R.string.badge_immortal_desc),
        BadgeDefinition("regular", BadgeGroup.Activity, R.string.badge_regular, R.string.badge_regular_desc),
        BadgeDefinition("dedicated", BadgeGroup.Activity, R.string.badge_dedicated, R.string.badge_dedicated_desc),
        BadgeDefinition("tireless", BadgeGroup.Activity, R.string.badge_tireless, R.string.badge_tireless_desc),
        BadgeDefinition("unstoppable", BadgeGroup.Activity, R.string.badge_unstoppable, R.string.badge_unstoppable_desc),
        BadgeDefinition("first_hour", BadgeGroup.Time, R.string.badge_first_hour, R.string.badge_first_hour_desc),
        BadgeDefinition("ten_hours", BadgeGroup.Time, R.string.badge_ten_hours, R.string.badge_ten_hours_desc),
        BadgeDefinition("fifty_hours", BadgeGroup.Time, R.string.badge_fifty_hours, R.string.badge_fifty_hours_desc),
        BadgeDefinition("hundred_hours", BadgeGroup.Time, R.string.badge_hundred_hours, R.string.badge_hundred_hours_desc),
        BadgeDefinition("pair_up", BadgeGroup.Match, R.string.badge_pair_up, R.string.badge_pair_up_desc),
        BadgeDefinition("matchmaker", BadgeGroup.Match, R.string.badge_matchmaker, R.string.badge_matchmaker_desc),
        BadgeDefinition("match_pro", BadgeGroup.Match, R.string.badge_match_pro, R.string.badge_match_pro_desc),
        BadgeDefinition("perfect_pair", BadgeGroup.Match, R.string.badge_perfect_pair, R.string.badge_perfect_pair_desc),
        BadgeDefinition("sharp_pairs", BadgeGroup.Match, R.string.badge_sharp_pairs, R.string.badge_sharp_pairs_desc),
        BadgeDefinition("quest_starter", BadgeGroup.Quests, R.string.badge_quest_starter, R.string.badge_quest_starter_desc),
        BadgeDefinition("quest_hunter", BadgeGroup.Quests, R.string.badge_quest_hunter, R.string.badge_quest_hunter_desc),
        BadgeDefinition("quest_master", BadgeGroup.Quests, R.string.badge_quest_master, R.string.badge_quest_master_desc),
        BadgeDefinition("speed_starter", BadgeGroup.Speed, R.string.badge_speed_starter, R.string.badge_speed_starter_desc),
        BadgeDefinition("speed_racer", BadgeGroup.Speed, R.string.badge_speed_racer, R.string.badge_speed_racer_desc),
        BadgeDefinition("speed_demon", BadgeGroup.Speed, R.string.badge_speed_demon, R.string.badge_speed_demon_desc),
        BadgeDefinition("lightning", BadgeGroup.Speed, R.string.badge_lightning, R.string.badge_lightning_desc),
        BadgeDefinition("speller", BadgeGroup.Spell, R.string.badge_speller, R.string.badge_speller_desc),
        BadgeDefinition("spelling_bee", BadgeGroup.Spell, R.string.badge_spelling_bee, R.string.badge_spelling_bee_desc),
        BadgeDefinition("perfect_speller", BadgeGroup.Spell, R.string.badge_perfect_speller, R.string.badge_perfect_speller_desc),
        BadgeDefinition("word_wizard", BadgeGroup.Spell, R.string.badge_word_wizard, R.string.badge_word_wizard_desc),
    )

    private val byId = all.associateBy { it.id }

    /** Null for an id this app version does not know (a badge added on the server later). */
    fun find(id: String): BadgeDefinition? = byId[id]
}
