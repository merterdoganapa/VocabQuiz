package com.mea.feature_main.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Abc
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CalendarViewWeek
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.EventRepeat
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Hiking
import androidx.compose.material.icons.rounded.HistoryToggleOff
import androidx.compose.material.icons.rounded.Hive
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.HourglassFull
import androidx.compose.material.icons.rounded.ImportContacts
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.SportsScore
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TravelExplore
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WavingHand
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.ui.graphics.vector.ImageVector

/** One badge's own picture and the short number it was won for (words, days, level...). */
internal data class BadgeLook(val icon: ImageVector, val mark: String)

/** Listed easiest first within each family; that order also picks the rim metal. */
internal val badgeLooks: Map<String, BadgeLook> = linkedMapOf(
    "first_page" to BadgeLook(Icons.Rounded.AutoStories, "10"),
    "seedling" to BadgeLook(Icons.Rounded.Spa, "25"),
    "word_collector" to BadgeLook(Icons.Rounded.CollectionsBookmark, "50"),
    "pocket_dictionary" to BadgeLook(Icons.Rounded.ImportContacts, "100"),
    "scholar" to BadgeLook(Icons.Rounded.School, "250"),
    "dictionary" to BadgeLook(Icons.Rounded.MenuBook, "500"),
    "encyclopedia" to BadgeLook(Icons.Rounded.Public, "1K"),
    "word_hoarder" to BadgeLook(Icons.Rounded.Inventory2, "1.5K"),
    "walking_dictionary" to BadgeLook(Icons.Rounded.DirectionsWalk, "2K"),
    "lexicon_master" to BadgeLook(Icons.Rounded.WorkspacePremium, "3K"),
    "warm_up" to BadgeLook(Icons.Rounded.LocalCafe, "3"),
    "full_week" to BadgeLook(Icons.Rounded.CalendarViewWeek, "7"),
    "two_weeks" to BadgeLook(Icons.Rounded.DateRange, "14"),
    "three_weeks" to BadgeLook(Icons.Rounded.EventRepeat, "21"),
    "habit" to BadgeLook(Icons.Rounded.CalendarMonth, "30"),
    "two_months" to BadgeLook(Icons.Rounded.LocalFireDepartment, "60"),
    "centurion" to BadgeLook(Icons.Rounded.Shield, "100"),
    "half_year" to BadgeLook(Icons.Rounded.WbSunny, "180"),
    "year_round" to BadgeLook(Icons.Rounded.Autorenew, "365"),
    "first_quiz" to BadgeLook(Icons.Rounded.Quiz, "1"),
    "quiz_regular" to BadgeLook(Icons.Rounded.FactCheck, "10"),
    "quiz_veteran" to BadgeLook(Icons.Rounded.MilitaryTech, "50"),
    "quiz_master" to BadgeLook(Icons.Rounded.Psychology, "200"),
    "quiz_legend" to BadgeLook(Icons.Rounded.EmojiEvents, "500"),
    "flawless" to BadgeLook(Icons.Rounded.CheckCircle, "1"),
    "sharp_eye" to BadgeLook(Icons.Rounded.Visibility, "5"),
    "perfectionist" to BadgeLook(Icons.Rounded.Verified, "20"),
    "mastermind" to BadgeLook(Icons.Rounded.Lightbulb, "50"),
    "a1_done" to BadgeLook(Icons.Rounded.ChildCare, "A1"),
    "a2_done" to BadgeLook(Icons.Rounded.DirectionsBike, "A2"),
    "b1_done" to BadgeLook(Icons.Rounded.Hiking, "B1"),
    "b2_done" to BadgeLook(Icons.Rounded.Landscape, "B2"),
    "newcomer" to BadgeLook(Icons.Rounded.WavingHand, "3"),
    "rising_star" to BadgeLook(Icons.Rounded.Star, "5"),
    "achiever" to BadgeLook(Icons.Rounded.Stars, "10"),
    "champion" to BadgeLook(Icons.Rounded.Leaderboard, "15"),
    "legend" to BadgeLook(Icons.Rounded.AutoAwesome, "25"),
    "immortal" to BadgeLook(Icons.Rounded.Diamond, "50"),
    "regular" to BadgeLook(Icons.Rounded.Repeat, "10"),
    "dedicated" to BadgeLook(Icons.Rounded.Favorite, "50"),
    "tireless" to BadgeLook(Icons.Rounded.FitnessCenter, "200"),
    "unstoppable" to BadgeLook(Icons.Rounded.RocketLaunch, "500"),
    "first_hour" to BadgeLook(Icons.Rounded.HourglassBottom, "1"),
    "ten_hours" to BadgeLook(Icons.Rounded.Schedule, "10"),
    "fifty_hours" to BadgeLook(Icons.Rounded.HistoryToggleOff, "50"),
    "hundred_hours" to BadgeLook(Icons.Rounded.HourglassFull, "100"),
    "pair_up" to BadgeLook(Icons.Rounded.SwapHoriz, "1"),
    "matchmaker" to BadgeLook(Icons.Rounded.Link, "10"),
    "match_pro" to BadgeLook(Icons.Rounded.Extension, "50"),
    "perfect_pair" to BadgeLook(Icons.Rounded.Handshake, "6"),
    "sharp_pairs" to BadgeLook(Icons.Rounded.CenterFocusStrong, "10"),
    "quest_starter" to BadgeLook(Icons.Rounded.Flag, "1"),
    "quest_hunter" to BadgeLook(Icons.Rounded.TravelExplore, "10"),
    "quest_master" to BadgeLook(Icons.Rounded.Map, "50"),
    "speed_starter" to BadgeLook(Icons.Rounded.Timer, "1"),
    "speed_racer" to BadgeLook(Icons.Rounded.SportsScore, "10"),
    "speed_demon" to BadgeLook(Icons.Rounded.Speed, "25"),
    "lightning" to BadgeLook(Icons.Rounded.Bolt, "40"),
    "speller" to BadgeLook(Icons.Rounded.Abc, "1"),
    "spelling_bee" to BadgeLook(Icons.Rounded.Hive, "10"),
    "perfect_speller" to BadgeLook(Icons.Rounded.Spellcheck, "8"),
    "word_wizard" to BadgeLook(Icons.Rounded.AutoFixHigh, "10"),
)
