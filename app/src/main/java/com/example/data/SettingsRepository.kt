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
    val accentColorKey: String = "purple",
    val surfaceStyleKey: String = "standard",
    val curatedThemeKey: String = "",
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
    // Local profile identity
    val profileName: String = "",
    // Hidden Advanced settings tab (unlocked by tapping offline note 7 times)
    val advancedSettingsUnlocked: Boolean = false,
    // Only optional feature toggle exposed in Advanced settings
    val advancedAnalyticsEnabled: Boolean = false,
    // Study direction mode & multi-answer support (always enabled in UI)
    val advancedFlashcardsEnabled: Boolean = true,
    val reverseFlashcardsEnabled: Boolean = false,
    // Always-enabled core features (kept for backward compatibility; no UI disable toggles)
    val hintsEnabled: Boolean = true,
    val spacedRepetitionEnabled: Boolean = true,
    val streaksEnabled: Boolean = true,
    val achievementsEnabled: Boolean = true,
    val insightsEnabled: Boolean = true,
    // Navigation visibility (Analytics moved under Profile / optional Advanced analytics)
    val showAnalyticsTab: Boolean = false,
    // One-time guide dismissal (persists permanently once X is tapped)
    val firstCardGuideDismissed: Boolean = false,
    // Home dashboard sections (always visible; no UI disable toggles)
    val homeShowStreak: Boolean = true,
    val homeShowContinueCard: Boolean = true,
    val homeShowTodayActivity: Boolean = true,
    val homeShowRecentDecks: Boolean = true,
    val homeShowSmartShortcuts: Boolean = true,
    val homeShowAttentionDecks: Boolean = true
)

val CARDS_PER_SESSION_OPTIONS = listOf(5, 10, 15, 20, 30, 0)
val DAILY_GOAL_OPTIONS = listOf(5, 10, 15, 20, 30, 50)
val WEEKLY_GOAL_OPTIONS = listOf(25, 50, 75, 100, 150, 200, 300)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_COLOR_KEY = stringPreferencesKey("accent_color_key")
        val SURFACE_STYLE_KEY = stringPreferencesKey("surface_style_key")
        val CURATED_THEME_KEY = stringPreferencesKey("curated_theme_key")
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
        val PROFILE_NAME = stringPreferencesKey("profile_name")
        val ADVANCED_SETTINGS_UNLOCKED = booleanPreferencesKey("advanced_settings_unlocked")
        val ADVANCED_ANALYTICS_ENABLED = booleanPreferencesKey("advanced_analytics_enabled")

        val ADVANCED_FLASHCARDS_ENABLED = booleanPreferencesKey("advanced_flashcards_enabled")
        val REVERSE_FLASHCARDS_ENABLED = booleanPreferencesKey("reverse_flashcards_enabled")
        val FIRST_CARD_GUIDE_DISMISSED = booleanPreferencesKey("first_card_guide_dismissed")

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
            accentColorKey = prefs[Keys.ACCENT_COLOR_KEY] ?: "purple",
            surfaceStyleKey = prefs[Keys.SURFACE_STYLE_KEY] ?: "standard",
            curatedThemeKey = prefs[Keys.CURATED_THEME_KEY].orEmpty(),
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
            profileName = prefs[Keys.PROFILE_NAME].orEmpty(),
            advancedSettingsUnlocked = prefs[Keys.ADVANCED_SETTINGS_UNLOCKED] ?: false,
            advancedAnalyticsEnabled = prefs[Keys.ADVANCED_ANALYTICS_ENABLED] ?: false,
            advancedFlashcardsEnabled = prefs[Keys.ADVANCED_FLASHCARDS_ENABLED] ?: true,
            reverseFlashcardsEnabled = prefs[Keys.REVERSE_FLASHCARDS_ENABLED] ?: false,
            hintsEnabled = true,
            spacedRepetitionEnabled = true,
            streaksEnabled = true,
            achievementsEnabled = true,
            insightsEnabled = true,
            showAnalyticsTab = false,
            firstCardGuideDismissed = prefs[Keys.FIRST_CARD_GUIDE_DISMISSED] ?: false,
            homeShowStreak = true,
            homeShowContinueCard = true,
            homeShowTodayActivity = true,
            homeShowRecentDecks = true,
            homeShowSmartShortcuts = true,
            homeShowAttentionDecks = true
        )
    }

    suspend fun getSettingsOnce(): AppSettings = settings.first()

    suspend fun setThemeMode(mode: ThemeMode) {
        context.settingsDataStore.edit { it[Keys.THEME_MODE] = mode.key }
    }

    suspend fun setAccentColorKey(key: String) {
        context.settingsDataStore.edit {
            it[Keys.ACCENT_COLOR_KEY] = key
            it[Keys.CURATED_THEME_KEY] = ""
        }
    }

    suspend fun setSurfaceStyleKey(key: String) {
        context.settingsDataStore.edit { it[Keys.SURFACE_STYLE_KEY] = key }
    }

    suspend fun setCuratedThemeKey(key: String) {
        context.settingsDataStore.edit { it[Keys.CURATED_THEME_KEY] = key }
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

    suspend fun setProfileName(name: String) {
        context.settingsDataStore.edit { it[Keys.PROFILE_NAME] = name.trim() }
    }

    suspend fun setAdvancedSettingsUnlocked(unlocked: Boolean) {
        context.settingsDataStore.edit { it[Keys.ADVANCED_SETTINGS_UNLOCKED] = unlocked }
    }

    suspend fun setAdvancedAnalyticsEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.ADVANCED_ANALYTICS_ENABLED] = enabled }
    }

    // Feature management setters
    suspend fun setAdvancedFlashcardsEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.ADVANCED_FLASHCARDS_ENABLED] = enabled }
    }

    suspend fun setReverseFlashcardsEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.REVERSE_FLASHCARDS_ENABLED] = enabled }
    }

    suspend fun setFirstCardGuideDismissed(dismissed: Boolean) {
        context.settingsDataStore.edit { it[Keys.FIRST_CARD_GUIDE_DISMISSED] = dismissed }
    }
}
