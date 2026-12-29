package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "flipdeck_settings"
)

enum class ThemeMode(val key: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromKey(value: String?): ThemeMode {
            return entries.firstOrNull { it.key == value } ?: SYSTEM
        }
    }
}

/**
 * User preferences and feature-management toggles stored locally with Jetpack DataStore.
 * Hiding a tab or turning off an optional feature never deletes user data.
 * `cardsPerSession == 0` means study all cards in the session.
 */
data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val shuffleEnabled: Boolean = false,
    val cardsPerSession: Int = 20,
    val dailyGoal: Int = 10,
    val weeklyGoal: Int = 50,
    val remindersEnabled: Boolean = false,
    val reminderHour: Int = 19,
    val reminderMinute: Int = 0,
    val onboardingCompleted: Boolean = false,
    val graceDayEnabled: Boolean = true,
    val lastCelebratedMilestone: Int = 0,
    val lastStudiedLabelId: Long = -1L,
    // Optional Feature Management toggles
    val hintsEnabled: Boolean = true,
    val spacedRepetitionEnabled: Boolean = true,
    val streaksEnabled: Boolean = true,
    val achievementsEnabled: Boolean = true,
    val insightsEnabled: Boolean = true,
    // Navigation visibility (Home, Library, More always remain accessible)
    val showStudyTab: Boolean = true,
    val showAnalyticsTab: Boolean = true,
    // Home dashboard widget customization (calm defaults)
    val homeShowStreak: Boolean = true,
    val homeShowContinueCard: Boolean = true,
    val homeShowTodayActivity: Boolean = true,
    val homeShowRecentDecks: Boolean = true,
    val homeShowSmartShortcuts: Boolean = false,
    val homeShowAttentionDecks: Boolean = false
)

val CARDS_PER_SESSION_OPTIONS = listOf(5, 10, 15, 20, 30, 0)
val DAILY_GOAL_OPTIONS = listOf(5, 10, 15, 20, 30, 50)
val WEEKLY_GOAL_OPTIONS = listOf(25, 50, 75, 100, 150, 200, 300)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val SHUFFLE_ENABLED = booleanPreferencesKey("shuffle_enabled")
        val CARDS_PER_SESSION = intPreferencesKey("cards_per_session")
        val DAILY_GOAL = intPreferencesKey("daily_goal")
        val WEEKLY_GOAL = intPreferencesKey("weekly_goal")
        val REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val GRACE_DAY_ENABLED = booleanPreferencesKey("grace_day_enabled")
        val LAST_CELEBRATED_MILESTONE = intPreferencesKey("last_celebrated_milestone")
        val LAST_STUDIED_LABEL_ID = longPreferencesKey("last_studied_label_id")

        val HINTS_ENABLED = booleanPreferencesKey("hints_enabled")
        val SPACED_REPETITION_ENABLED = booleanPreferencesKey("spaced_repetition_enabled")
        val STREAKS_ENABLED = booleanPreferencesKey("streaks_enabled")
        val ACHIEVEMENTS_ENABLED = booleanPreferencesKey("achievements_enabled")
        val INSIGHTS_ENABLED = booleanPreferencesKey("insights_enabled")

        val SHOW_STUDY_TAB = booleanPreferencesKey("show_study_tab")
        val SHOW_ANALYTICS_TAB = booleanPreferencesKey("show_analytics_tab")

        val HOME_SHOW_STREAK = booleanPreferencesKey("home_show_streak")
        val HOME_SHOW_CONTINUE_CARD = booleanPreferencesKey("home_show_continue_card")
        val HOME_SHOW_TODAY_ACTIVITY = booleanPreferencesKey("home_show_today_activity")
        val HOME_SHOW_RECENT_DECKS = booleanPreferencesKey("home_show_recent_decks")
        val HOME_SHOW_SMART_SHORTCUTS = booleanPreferencesKey("home_show_smart_shortcuts")
        val HOME_SHOW_ATTENTION_DECKS = booleanPreferencesKey("home_show_attention_decks")
    }

    val settings: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        AppSettings(
            themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE]),
            shuffleEnabled = prefs[Keys.SHUFFLE_ENABLED] ?: false,
            cardsPerSession = prefs[Keys.CARDS_PER_SESSION] ?: 20,
            dailyGoal = prefs[Keys.DAILY_GOAL] ?: 10,
            weeklyGoal = prefs[Keys.WEEKLY_GOAL] ?: 50,
            remindersEnabled = prefs[Keys.REMINDERS_ENABLED] ?: false,
            reminderHour = prefs[Keys.REMINDER_HOUR] ?: 19,
            reminderMinute = prefs[Keys.REMINDER_MINUTE] ?: 0,
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            graceDayEnabled = prefs[Keys.GRACE_DAY_ENABLED] ?: true,
            lastCelebratedMilestone = prefs[Keys.LAST_CELEBRATED_MILESTONE] ?: 0,
            lastStudiedLabelId = prefs[Keys.LAST_STUDIED_LABEL_ID] ?: -1L,
            hintsEnabled = prefs[Keys.HINTS_ENABLED] ?: true,
            spacedRepetitionEnabled = prefs[Keys.SPACED_REPETITION_ENABLED] ?: true,
            streaksEnabled = prefs[Keys.STREAKS_ENABLED] ?: true,
            achievementsEnabled = prefs[Keys.ACHIEVEMENTS_ENABLED] ?: true,
            insightsEnabled = prefs[Keys.INSIGHTS_ENABLED] ?: true,
            showStudyTab = prefs[Keys.SHOW_STUDY_TAB] ?: true,
            showAnalyticsTab = prefs[Keys.SHOW_ANALYTICS_TAB] ?: true,
            homeShowStreak = prefs[Keys.HOME_SHOW_STREAK] ?: true,
            homeShowContinueCard = prefs[Keys.HOME_SHOW_CONTINUE_CARD] ?: true,
            homeShowTodayActivity = prefs[Keys.HOME_SHOW_TODAY_ACTIVITY] ?: true,
            homeShowRecentDecks = prefs[Keys.HOME_SHOW_RECENT_DECKS] ?: true,
            homeShowSmartShortcuts = prefs[Keys.HOME_SHOW_SMART_SHORTCUTS] ?: false,
            homeShowAttentionDecks = prefs[Keys.HOME_SHOW_ATTENTION_DECKS] ?: false
        )
    }

    suspend fun getSettingsOnce(): AppSettings = settings.first()

    suspend fun setThemeMode(mode: ThemeMode) {
        context.settingsDataStore.edit { it[Keys.THEME_MODE] = mode.key }
    }

    suspend fun setShuffleEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.SHUFFLE_ENABLED] = enabled }
    }

    suspend fun setCardsPerSession(count: Int) {
        context.settingsDataStore.edit { it[Keys.CARDS_PER_SESSION] = count }
    }

    suspend fun setDailyGoal(goal: Int) {
        context.settingsDataStore.edit { it[Keys.DAILY_GOAL] = goal.coerceAtLeast(1) }
    }

    suspend fun setWeeklyGoal(goal: Int) {
        context.settingsDataStore.edit { it[Keys.WEEKLY_GOAL] = goal.coerceAtLeast(5) }
    }

    suspend fun setRemindersEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.REMINDERS_ENABLED] = enabled }
    }

    suspend fun setReminderTime(hour: Int, minute: Int) {
        context.settingsDataStore.edit {
            it[Keys.REMINDER_HOUR] = hour.coerceIn(0, 23)
            it[Keys.REMINDER_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.settingsDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setGraceDayEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.GRACE_DAY_ENABLED] = enabled }
    }

    suspend fun setLastCelebratedMilestone(milestone: Int) {
        context.settingsDataStore.edit { it[Keys.LAST_CELEBRATED_MILESTONE] = milestone }
    }

    suspend fun setLastStudiedLabelId(labelId: Long) {
        context.settingsDataStore.edit { it[Keys.LAST_STUDIED_LABEL_ID] = labelId }
    }

    // Feature management setters
    suspend fun setHintsEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.HINTS_ENABLED] = enabled }
    }

    suspend fun setSpacedRepetitionEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.SPACED_REPETITION_ENABLED] = enabled }
    }

    suspend fun setStreaksEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.STREAKS_ENABLED] = enabled }
    }

    suspend fun setAchievementsEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.ACHIEVEMENTS_ENABLED] = enabled }
    }

    suspend fun setInsightsEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.INSIGHTS_ENABLED] = enabled }
    }

    suspend fun setShowStudyTab(visible: Boolean) {
        context.settingsDataStore.edit { it[Keys.SHOW_STUDY_TAB] = visible }
    }

    suspend fun setShowAnalyticsTab(visible: Boolean) {
        context.settingsDataStore.edit { it[Keys.SHOW_ANALYTICS_TAB] = visible }
    }

    suspend fun setHomeShowStreak(visible: Boolean) {
        context.settingsDataStore.edit { it[Keys.HOME_SHOW_STREAK] = visible }
    }

    suspend fun setHomeShowContinueCard(visible: Boolean) {
        context.settingsDataStore.edit { it[Keys.HOME_SHOW_CONTINUE_CARD] = visible }
    }

    suspend fun setHomeShowTodayActivity(visible: Boolean) {
        context.settingsDataStore.edit { it[Keys.HOME_SHOW_TODAY_ACTIVITY] = visible }
    }

    suspend fun setHomeShowRecentDecks(visible: Boolean) {
        context.settingsDataStore.edit { it[Keys.HOME_SHOW_RECENT_DECKS] = visible }
    }

    suspend fun setHomeShowSmartShortcuts(visible: Boolean) {
        context.settingsDataStore.edit { it[Keys.HOME_SHOW_SMART_SHORTCUTS] = visible }
    }

    suspend fun setHomeShowAttentionDecks(visible: Boolean) {
        context.settingsDataStore.edit { it[Keys.HOME_SHOW_ATTENTION_DECKS] = visible }
    }
}
