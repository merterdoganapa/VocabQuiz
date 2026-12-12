package com.mea.core_data.settings

import android.content.Context
import android.content.SharedPreferences
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/** Daily reminder preference. Time is the device's local time. */
data class Reminder(val enabled: Boolean = false, val hour: Int = 20, val minute: Int = 0)

const val DEFAULT_DAILY_GOAL = 10
const val DEFAULT_MASCOT = "fox"
const val DEFAULT_MASCOT_NAME = "Lexi"
const val MASCOT_NAME_MAX = 12
val DAILY_GOAL_OPTIONS = listOf(5, 10, 20)
val FLASHCARD_LEVELS = listOf("A1", "A2", "B1", "B2")

/** Which color scheme the app uses; System follows the device setting. */
enum class ThemeMode(val wire: String) {
    System("system"), Light("light"), Dark("dark");

    companion object {
        fun fromWire(value: String?): ThemeMode = entries.firstOrNull { it.wire == value } ?: System
    }
}

/** Word types the server understands in `category`. */
val FLASHCARD_CATEGORIES = listOf("noun", "verb", "adjective", "adverb")

/** Topics the server can filter new words by (`topic`), in display order. */
val FLASHCARD_TOPICS = listOf("food", "travel", "home", "family", "work", "health", "school", "nature", "shopping", "tech", "sports", "feelings")

/** Small on-device preferences: the daily word goal, the reminder and the last study day. */
interface SettingsStore {
    val dailyGoal: StateFlow<Int>
    val reminder: StateFlow<Reminder>

    /** CEFR level new flashcards are limited to (A1, A2, B1, B2), or null for all levels. */
    val flashcardLevel: StateFlow<String?>

    /** Word type new flashcards are limited to (noun, verb, adjective, adverb), or null for all. */
    val flashcardCategory: StateFlow<String?>

    /** Topic new flashcards are limited to (one of [FLASHCARD_TOPICS]), or null for all. */
    val flashcardTopic: StateFlow<String?> get() = MutableStateFlow(null)

    val themeMode: StateFlow<ThemeMode>

    /** Whether games answer a right or wrong choice with a sound. */
    val soundEffects: StateFlow<Boolean> get() = MutableStateFlow(true)
    fun setSoundEffects(enabled: Boolean) {}

    /** Which creature accompanies the learner (a `MascotKind` wire value). */
    val mascot: StateFlow<String> get() = MutableStateFlow(DEFAULT_MASCOT)

    /** The name the learner gave it; may be blank while being edited, then [DEFAULT_MASCOT_NAME] is shown. */
    val mascotName: StateFlow<String> get() = MutableStateFlow(DEFAULT_MASCOT_NAME)
    fun setMascot(mascot: String) {}

    /** Whether the mascot already gave tip [key] for [stamp] (a date for daily tips). Fakes and tests say yes. */
    fun wasTipShown(key: String, stamp: String): Boolean = true
    fun markTipShown(key: String, stamp: String) {}
    fun setMascotName(name: String) {}

    /** yyyy-MM-dd of the last finished session on this device; lets the reminder skip a day already studied. */
    var lastStudyDate: String?

    /**
     * What the device last learned about the user's day (from Home and finished sessions). The reminder worker and the
     * home-screen widget read it because they cannot call the server. [knownDate] is the day those numbers are from.
     */
    var knownStreak: Int
        get() = 0
        set(_) {}
    var knownReviewDue: Int
        get() = 0
        set(_) {}
    var knownTodayStudied: Int
        get() = 0
        set(_) {}
    var knownDate: String?
        get() = null
        set(_) {}

    /** Whether the first-run setup was finished or skipped. Fakes and tests default to done. */
    var onboardingDone: Boolean
        get() = true
        set(_) {}

    /** yyyy-MM-dd of the last notification shown, so at most one goes out per day. */
    var lastNotifiedDate: String?
        get() = null
        set(_) {}

    /** Lessons ever finished on this device; decides when an ad may follow one. */
    var lessonsFinished: Int
        get() = 0
        set(_) {}

    fun setDailyGoal(goal: Int)
    fun setReminder(reminder: Reminder)
    fun setFlashcardLevel(level: String?)
    fun setFlashcardCategory(category: String?)
    fun setFlashcardTopic(topic: String?) {}
    fun setThemeMode(mode: ThemeMode)
}

@Singleton
class SharedPrefsSettingsStore(private val prefs: SharedPreferences) : SettingsStore {

    @Inject
    constructor(@ApplicationContext context: Context) : this(context.getSharedPreferences(FILE, Context.MODE_PRIVATE))

    private val _dailyGoal = MutableStateFlow(prefs.getInt(GOAL, DEFAULT_DAILY_GOAL))
    override val dailyGoal: StateFlow<Int> = _dailyGoal.asStateFlow()

    private val _reminder = MutableStateFlow(
        Reminder(prefs.getBoolean(REMINDER_ON, false), prefs.getInt(REMINDER_HOUR, 20), prefs.getInt(REMINDER_MINUTE, 0)),
    )
    override val reminder: StateFlow<Reminder> = _reminder.asStateFlow()

    private val _flashcardLevel = MutableStateFlow(prefs.getString(LEVEL, null))
    override val flashcardLevel: StateFlow<String?> = _flashcardLevel.asStateFlow()

    private val _flashcardCategory = MutableStateFlow(prefs.getString(CATEGORY, null))
    override val flashcardCategory: StateFlow<String?> = _flashcardCategory.asStateFlow()

    override fun setFlashcardCategory(category: String?) {
        prefs.edit().putString(CATEGORY, category).apply()
        _flashcardCategory.value = category
    }

    private val _flashcardTopic = MutableStateFlow(prefs.getString(TOPIC, null))
    override val flashcardTopic: StateFlow<String?> = _flashcardTopic.asStateFlow()

    override fun setFlashcardTopic(topic: String?) {
        prefs.edit().putString(TOPIC, topic).apply()
        _flashcardTopic.value = topic
    }

    private val _themeMode = MutableStateFlow(ThemeMode.fromWire(prefs.getString(THEME, null)))
    override val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    override fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(THEME, mode.wire).apply()
        _themeMode.value = mode
    }

    private val _soundEffects = MutableStateFlow(prefs.getBoolean(SOUNDS, true))
    override val soundEffects: StateFlow<Boolean> = _soundEffects.asStateFlow()

    override fun setSoundEffects(enabled: Boolean) {
        prefs.edit().putBoolean(SOUNDS, enabled).apply()
        _soundEffects.value = enabled
    }

    private val _mascot = MutableStateFlow(prefs.getString(MASCOT, null) ?: DEFAULT_MASCOT)
    override val mascot: StateFlow<String> = _mascot.asStateFlow()

    override fun setMascot(mascot: String) {
        prefs.edit().putString(MASCOT, mascot).apply()
        _mascot.value = mascot
    }

    private val _mascotName = MutableStateFlow(prefs.getString(MASCOT_NAME, null) ?: DEFAULT_MASCOT_NAME)
    override val mascotName: StateFlow<String> = _mascotName.asStateFlow()

    override fun setMascotName(name: String) {
        val value = name.take(MASCOT_NAME_MAX)
        prefs.edit().putString(MASCOT_NAME, value).apply()
        _mascotName.value = value
    }

    override fun wasTipShown(key: String, stamp: String): Boolean = prefs.getString("tip_$key", null) == stamp

    override fun markTipShown(key: String, stamp: String) {
        prefs.edit().putString("tip_$key", stamp).apply()
    }

    override fun setFlashcardLevel(level: String?) {
        prefs.edit().putString(LEVEL, level).apply()
        _flashcardLevel.value = level
    }

    override var lessonsFinished: Int
        get() = prefs.getInt("lessons_finished", 0)
        set(value) = prefs.edit().putInt("lessons_finished", value).apply()

    override var lastStudyDate: String?
        get() = prefs.getString(LAST_STUDY, null)
        set(value) = prefs.edit().putString(LAST_STUDY, value).apply()

    override var knownStreak: Int
        get() = prefs.getInt(KNOWN_STREAK, 0)
        set(value) = prefs.edit().putInt(KNOWN_STREAK, value).apply()

    override var knownReviewDue: Int
        get() = prefs.getInt(KNOWN_REVIEW, 0)
        set(value) = prefs.edit().putInt(KNOWN_REVIEW, value).apply()

    override var knownTodayStudied: Int
        get() = prefs.getInt(KNOWN_TODAY, 0)
        set(value) = prefs.edit().putInt(KNOWN_TODAY, value).apply()

    override var knownDate: String?
        get() = prefs.getString(KNOWN_DATE, null)
        set(value) = prefs.edit().putString(KNOWN_DATE, value).apply()

    /** People who already studied on this device before onboarding existed are not shown it. */
    override var onboardingDone: Boolean
        get() = if (prefs.contains(ONBOARDING)) prefs.getBoolean(ONBOARDING, false) else lastStudyDate != null
        set(value) = prefs.edit().putBoolean(ONBOARDING, value).apply()

    override var lastNotifiedDate: String?
        get() = prefs.getString(LAST_NOTIFIED, null)
        set(value) = prefs.edit().putString(LAST_NOTIFIED, value).apply()

    override fun setDailyGoal(goal: Int) {
        prefs.edit().putInt(GOAL, goal).apply()
        _dailyGoal.value = goal
    }

    override fun setReminder(reminder: Reminder) {
        prefs.edit()
            .putBoolean(REMINDER_ON, reminder.enabled)
            .putInt(REMINDER_HOUR, reminder.hour)
            .putInt(REMINDER_MINUTE, reminder.minute)
            .apply()
        _reminder.value = reminder
    }

    companion object {
        const val FILE = "vocabquiz_settings"
        private const val GOAL = "daily_goal"
        private const val REMINDER_ON = "reminder_on"
        private const val REMINDER_HOUR = "reminder_hour"
        private const val REMINDER_MINUTE = "reminder_minute"
        private const val LEVEL = "flashcard_level"
        private const val CATEGORY = "flashcard_category"
        private const val THEME = "theme_mode"
        private const val SOUNDS = "sound_effects"
        private const val MASCOT = "mascot"
        private const val MASCOT_NAME = "mascot_name"
        private const val LAST_STUDY = "last_study_date"
        private const val KNOWN_STREAK = "known_streak"
        private const val KNOWN_REVIEW = "known_review_due"
        private const val KNOWN_TODAY = "known_today_studied"
        private const val KNOWN_DATE = "known_date"
        private const val TOPIC = "flashcard_topic"
        private const val ONBOARDING = "onboarding_done"
        private const val LAST_NOTIFIED = "last_notified_date"
    }
}

@Module
@InstallIn(SingletonComponent::class)
internal abstract class SettingsModule {
    @Binds
    abstract fun bindSettingsStore(impl: SharedPrefsSettingsStore): SettingsStore
}
