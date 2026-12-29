package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.text.format.DateFormat
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.OfflinePin
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.AppSettings
import com.example.data.CARDS_PER_SESSION_OPTIONS
import com.example.data.DAILY_GOAL_OPTIONS
import com.example.data.ThemeMode
import com.example.data.WEEKLY_GOAL_OPTIONS
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.EditorialCard
import com.example.ui.theme.LocalStudyColors
import java.util.Calendar

/**
 * Organized Settings screen with Feature Management (optional features, navigation visibility,
 * Home dashboard widgets), Appearance, Study Goals, Reminders, JSON Format & Import Guide,
 * AI Flashcard Creation Guide, Beginner Walkthrough, and 100% Offline Backup & Data controls.
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    totalDecks: Int,
    totalCards: Int,
    currentStreak: Int,
    unlockedBadges: Int,
    onThemeModeChange: (ThemeMode) -> Unit,
    onShuffleChange: (Boolean) -> Unit,
    onCardsPerSessionChange: (Int) -> Unit,
    onDailyGoalChange: (Int) -> Unit,
    onWeeklyGoalChange: (Int) -> Unit,
    onGraceDayToggle: (Boolean) -> Unit,
    onRemindersToggle: (Boolean) -> Unit,
    onReminderTimeChange: (hour: Int, minute: Int) -> Unit,
    onHintsToggle: (Boolean) -> Unit,
    onSpacedRepetitionToggle: (Boolean) -> Unit,
    onStreaksToggle: (Boolean) -> Unit,
    onAchievementsToggle: (Boolean) -> Unit,
    onInsightsToggle: (Boolean) -> Unit,
    onShowStudyTabToggle: (Boolean) -> Unit,
    onShowAnalyticsTabToggle: (Boolean) -> Unit,
    onHomeShowStreakToggle: (Boolean) -> Unit,
    onHomeShowContinueCardToggle: (Boolean) -> Unit,
    onHomeShowTodayActivityToggle: (Boolean) -> Unit,
    onHomeShowRecentDecksToggle: (Boolean) -> Unit,
    onHomeShowSmartShortcutsToggle: (Boolean) -> Unit,
    onHomeShowAttentionDecksToggle: (Boolean) -> Unit,
    onOpenJsonGuide: () -> Unit,
    onOpenAiGuide: () -> Unit,
    onOpenGuide: () -> Unit,
    onImportClick: () -> Unit,
    onExportClick: () -> Unit,
    onResetAllProgress: () -> Unit,
    onDeleteAllData: () -> Unit,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (onBack != null) {
        BackHandler(onBack = onBack)
    }

    val context = LocalContext.current
    val studyColors = LocalStudyColors.current
    var showDeleteAllDialog by remember { mutableStateOf(false) }
    var showResetProgressDialog by remember { mutableStateOf(false) }
    var showTimePickerDialog by remember { mutableStateOf(false) }
    var showPermissionDeniedNote by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            showPermissionDeniedNote = false
            onRemindersToggle(true)
        } else {
            showPermissionDeniedNote = true
            onRemindersToggle(false)
        }
    }

    val handleReminderToggle: (Boolean) -> Unit = { wantEnabled ->
        if (!wantEnabled) {
            showPermissionDeniedNote = false
            onRemindersToggle(false)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                showPermissionDeniedNote = false
                onRemindersToggle(true)
            } else {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            showPermissionDeniedNote = false
            onRemindersToggle(true)
        }
    }

    val formattedTime = remember(settings.reminderHour, settings.reminderMinute) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, settings.reminderHour)
            set(Calendar.MINUTE, settings.reminderMinute)
        }
        DateFormat.getTimeFormat(context).format(cal.time)
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = if (onBack != null) WindowInsets.safeDrawing else WindowInsets(0, 0, 0, 0),
        topBar = {
            if (onBack != null) {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    ),
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("settings_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.back)
                            )
                        }
                    },
                    title = {
                        Text(
                            text = stringResource(R.string.nav_settings),
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
            ) {
                if (onBack == null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 16.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.nav_settings),
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.settings_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = 20.dp,
                        top = 4.dp,
                        bottom = 36.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Snapshot
                    item {
                        EditorialCard(cornerRadius = 22.dp) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Text(
                                    text = "YOUR STUDY SPACE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    SettingsMiniStat(totalDecks.toString(), "Decks", Modifier.weight(1f))
                                    SettingsMiniStat(totalCards.toString(), "Cards", Modifier.weight(1f))
                                    SettingsMiniStat("${currentStreak}d", "Streak", Modifier.weight(1f))
                                    SettingsMiniStat(unlockedBadges.toString(), "Badges", Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    // Appearance
                    item {
                        SettingsSection(title = stringResource(R.string.settings_appearance)) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Palette,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = stringResource(R.string.theme_label),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                val modes = listOf(
                                    ThemeMode.SYSTEM to stringResource(R.string.theme_system),
                                    ThemeMode.LIGHT to stringResource(R.string.theme_light),
                                    ThemeMode.DARK to stringResource(R.string.theme_dark)
                                )
                                SingleChoiceSegmentedButtonRow(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    modes.forEachIndexed { index, (mode, label) ->
                                        SegmentedButton(
                                            selected = settings.themeMode == mode,
                                            onClick = { onThemeModeChange(mode) },
                                            shape = SegmentedButtonDefaults.itemShape(
                                                index = index,
                                                count = modes.size
                                            ),
                                            modifier = Modifier.testTag("theme_option_${mode.key}")
                                        ) {
                                            Text(label)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Feature Management (optional features, nav tabs, Home dashboard widgets)
                    item {
                        SettingsSection(
                            title = "Feature management",
                            subtitle = "Turn features off or hide tabs anytime — your data is never deleted."
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                FeatureSubLabel("Optional features")
                                SettingsSwitchRow(
                                    title = "Flashcard hints",
                                    subtitle = "Allow optional clues hidden behind Show Hint during study",
                                    checked = settings.hintsEnabled,
                                    testTag = "feature_hints_switch",
                                    onCheckedChange = onHintsToggle
                                )
                                SettingsDivider()
                                SettingsSwitchRow(
                                    title = "Spaced repetition intervals",
                                    subtitle = "Show SM-2 next-review day previews on rating buttons",
                                    checked = settings.spacedRepetitionEnabled,
                                    testTag = "feature_sr_switch",
                                    onCheckedChange = onSpacedRepetitionToggle
                                )
                                SettingsDivider()
                                SettingsSwitchRow(
                                    title = "Streaks & milestones",
                                    subtitle = "Show daily streak hero, calendar, and milestone celebrations",
                                    checked = settings.streaksEnabled,
                                    testTag = "feature_streaks_switch",
                                    onCheckedChange = onStreaksToggle
                                )
                                SettingsDivider()
                                SettingsSwitchRow(
                                    title = "Achievements",
                                    subtitle = "Track badges earned from real study sessions",
                                    checked = settings.achievementsEnabled,
                                    testTag = "feature_achievements_switch",
                                    onCheckedChange = onAchievementsToggle
                                )
                                SettingsDivider()
                                SettingsSwitchRow(
                                    title = "Study insights",
                                    subtitle = "Display automatic tips inside Analytics from your history",
                                    checked = settings.insightsEnabled,
                                    testTag = "feature_insights_switch",
                                    onCheckedChange = onInsightsToggle
                                )

                                SettingsDivider()
                                FeatureSubLabel("Navigation bar tabs")
                                SettingsSwitchRow(
                                    title = "Show Study tab",
                                    subtitle = "Home, Library, and More always remain accessible",
                                    checked = settings.showStudyTab,
                                    testTag = "nav_show_study_switch",
                                    onCheckedChange = onShowStudyTabToggle
                                )
                                SettingsDivider()
                                SettingsSwitchRow(
                                    title = "Show Analytics tab",
                                    subtitle = "Hide charts from the bottom bar when you want a simpler UI",
                                    checked = settings.showAnalyticsTab,
                                    testTag = "nav_show_analytics_switch",
                                    onCheckedChange = onShowAnalyticsTabToggle
                                )

                                SettingsDivider()
                                FeatureSubLabel("Home dashboard widgets")
                                SettingsSwitchRow(
                                    title = "Streak & daily goal ring",
                                    subtitle = "Show your daily momentum card on Home",
                                    checked = settings.homeShowStreak,
                                    testTag = "home_widget_streak_switch",
                                    onCheckedChange = onHomeShowStreakToggle
                                )
                                SettingsDivider()
                                SettingsSwitchRow(
                                    title = "Continue studying card",
                                    subtitle = "Quick resume button for due cards and last deck",
                                    checked = settings.homeShowContinueCard,
                                    testTag = "home_widget_continue_switch",
                                    onCheckedChange = onHomeShowContinueCardToggle
                                )
                                SettingsDivider()
                                SettingsSwitchRow(
                                    title = "Today's activity",
                                    subtitle = "Compact summary of today's reviews, time, and accuracy",
                                    checked = settings.homeShowTodayActivity,
                                    testTag = "home_widget_today_switch",
                                    onCheckedChange = onHomeShowTodayActivityToggle
                                )
                                SettingsDivider()
                                SettingsSwitchRow(
                                    title = "Recently studied decks",
                                    subtitle = "Horizontal shortcut strip of recent decks",
                                    checked = settings.homeShowRecentDecks,
                                    testTag = "home_widget_recent_switch",
                                    onCheckedChange = onHomeShowRecentDecksToggle
                                )
                                SettingsDivider()
                                SettingsSwitchRow(
                                    title = "Quick mode shortcuts",
                                    subtitle = "Show Due, Difficult, and Favorites pills on Home",
                                    checked = settings.homeShowSmartShortcuts,
                                    testTag = "home_widget_shortcuts_switch",
                                    onCheckedChange = onHomeShowSmartShortcutsToggle
                                )
                                SettingsDivider()
                                SettingsSwitchRow(
                                    title = "Needs attention decks",
                                    subtitle = "Highlight decks with due cards or lower recall",
                                    checked = settings.homeShowAttentionDecks,
                                    testTag = "home_widget_attention_switch",
                                    onCheckedChange = onHomeShowAttentionDecksToggle
                                )
                            }
                        }
                    }

                    // JSON Format & External AI Creation Guide
                    item {
                        SettingsSection(title = "JSON Format & Import Guide") {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                SettingsActionRow(
                                    icon = Icons.Outlined.Code,
                                    title = "JSON Format & Import Guide",
                                    subtitle = "Exact schema, required/optional fields, hints, valid example, and sample .json download",
                                    iconTint = MaterialTheme.colorScheme.primary,
                                    titleColor = MaterialTheme.colorScheme.onSurface,
                                    testTag = "settings_json_guide_button",
                                    onClick = onOpenJsonGuide
                                )
                                SettingsDivider()
                                SettingsActionRow(
                                    icon = Icons.Outlined.AutoAwesome,
                                    title = "AI Flashcard Creation Guide",
                                    subtitle = "Copy a prompt for ChatGPT, Claude, or Gemini outside FlipDeck, then import the JSON",
                                    iconTint = studyColors.info,
                                    titleColor = MaterialTheme.colorScheme.onSurface,
                                    testTag = "settings_ai_guide_button",
                                    onClick = onOpenAiGuide
                                )
                            }
                        }
                    }

                    // Study Preferences, Goals & Grace Day
                    item {
                        SettingsSection(title = stringResource(R.string.settings_study)) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onShuffleChange(!settings.shuffleEnabled) }
                                        .padding(horizontal = 18.dp, vertical = 14.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Shuffle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = stringResource(R.string.shuffle_title),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = stringResource(R.string.shuffle_subtitle),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Switch(
                                        checked = settings.shuffleEnabled,
                                        onCheckedChange = onShuffleChange,
                                        modifier = Modifier.testTag("shuffle_switch")
                                    )
                                }

                                SettingsDivider()

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onGraceDayToggle(!settings.graceDayEnabled) }
                                        .padding(horizontal = 18.dp, vertical = 14.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Shield,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Streak grace day",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Protects up to 1 missed day per rolling 7-day window without breaking your streak.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Switch(
                                        checked = settings.graceDayEnabled,
                                        onCheckedChange = onGraceDayToggle,
                                        modifier = Modifier.testTag("grace_day_switch")
                                    )
                                }

                                SettingsDivider()

                                Column(modifier = Modifier.padding(18.dp)) {
                                    Text(
                                        text = stringResource(R.string.cards_per_session_title),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        CARDS_PER_SESSION_OPTIONS.forEach { count ->
                                            val label = if (count == 0) {
                                                stringResource(R.string.cards_per_session_all)
                                            } else {
                                                count.toString()
                                            }
                                            FilterChip(
                                                selected = settings.cardsPerSession == count,
                                                onClick = { onCardsPerSessionChange(count) },
                                                label = { Text(label) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                                ),
                                                modifier = Modifier.testTag("session_limit_$count")
                                            )
                                        }
                                    }
                                }

                                SettingsDivider()

                                Column(modifier = Modifier.padding(18.dp)) {
                                    Text(
                                        text = stringResource(R.string.daily_goal_title),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        DAILY_GOAL_OPTIONS.forEach { goal ->
                                            FilterChip(
                                                selected = settings.dailyGoal == goal,
                                                onClick = { onDailyGoalChange(goal) },
                                                label = { Text(goal.toString()) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                                ),
                                                modifier = Modifier.testTag("daily_goal_$goal")
                                            )
                                        }
                                    }
                                }

                                SettingsDivider()

                                Column(modifier = Modifier.padding(18.dp)) {
                                    Text(
                                        text = "Weekly review goal",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        WEEKLY_GOAL_OPTIONS.forEach { goal ->
                                            FilterChip(
                                                selected = settings.weeklyGoal == goal,
                                                onClick = { onWeeklyGoalChange(goal) },
                                                label = { Text(goal.toString()) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                                ),
                                                modifier = Modifier.testTag("weekly_goal_$goal")
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Reminders
                    item {
                        SettingsSection(title = stringResource(R.string.settings_reminders)) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { handleReminderToggle(!settings.remindersEnabled) }
                                        .padding(horizontal = 18.dp, vertical = 14.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Notifications,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = stringResource(R.string.daily_reminder_title),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = stringResource(R.string.daily_reminder_subtitle),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Switch(
                                        checked = settings.remindersEnabled,
                                        onCheckedChange = handleReminderToggle,
                                        modifier = Modifier.testTag("reminder_switch")
                                    )
                                }

                                if (showPermissionDeniedNote) {
                                    Text(
                                        text = stringResource(R.string.reminder_permission_denied),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp)
                                    )
                                }

                                SettingsDivider()

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { showTimePickerDialog = true }
                                        .padding(horizontal = 18.dp, vertical = 16.dp)
                                        .testTag("reminder_time_row")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Schedule,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = stringResource(R.string.reminder_time_label),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = formattedTime,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Getting Started & Help
                    item {
                        SettingsSection(title = "Getting started & help") {
                            SettingsActionRow(
                                icon = Icons.Outlined.HelpOutline,
                                title = "Beginner walkthrough",
                                subtitle = "Replay the guide covering decks, hints, JSON import, AI prompts, and analytics",
                                iconTint = MaterialTheme.colorScheme.primary,
                                titleColor = MaterialTheme.colorScheme.onSurface,
                                testTag = "settings_guide_button",
                                onClick = onOpenGuide
                            )
                        }
                    }

                    // Backup & data
                    item {
                        SettingsSection(title = stringResource(R.string.settings_backup)) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                SettingsActionRow(
                                    icon = Icons.Outlined.FileUpload,
                                    title = stringResource(R.string.import_backup_title),
                                    subtitle = stringResource(R.string.import_backup_subtitle),
                                    iconTint = MaterialTheme.colorScheme.primary,
                                    titleColor = MaterialTheme.colorScheme.onSurface,
                                    testTag = "settings_import_button",
                                    onClick = onImportClick
                                )
                                SettingsDivider()
                                SettingsActionRow(
                                    icon = Icons.Outlined.FileDownload,
                                    title = stringResource(R.string.export_backup_title),
                                    subtitle = stringResource(R.string.export_backup_subtitle),
                                    iconTint = MaterialTheme.colorScheme.primary,
                                    titleColor = MaterialTheme.colorScheme.onSurface,
                                    testTag = "settings_export_button",
                                    onClick = onExportClick
                                )
                                SettingsDivider()
                                SettingsActionRow(
                                    icon = Icons.Outlined.RestartAlt,
                                    title = "Reset study progress",
                                    subtitle = "Keep decks and cards, clear review history and analytics",
                                    iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    titleColor = MaterialTheme.colorScheme.onSurface,
                                    testTag = "settings_reset_progress_button",
                                    onClick = { showResetProgressDialog = true }
                                )
                                SettingsDivider()
                                SettingsActionRow(
                                    icon = Icons.Outlined.DeleteForever,
                                    title = stringResource(R.string.delete_all_data_title),
                                    subtitle = stringResource(R.string.delete_all_data_subtitle),
                                    iconTint = MaterialTheme.colorScheme.error,
                                    titleColor = MaterialTheme.colorScheme.error,
                                    testTag = "settings_delete_all_button",
                                    onClick = { showDeleteAllDialog = true }
                                )
                            }
                        }
                    }

                    // Offline privacy note
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.OfflinePin,
                                contentDescription = null,
                                tint = studyColors.knew,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "100% offline — no internet permission, no cloud sync, no API keys.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showTimePickerDialog) {
        val pickerState = rememberTimePickerState(
            initialHour = settings.reminderHour,
            initialMinute = settings.reminderMinute
        )
        AlertDialog(
            onDismissRequest = { showTimePickerDialog = false },
            title = { Text(stringResource(R.string.reminder_time_label)) },
            text = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    TimePicker(state = pickerState)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onReminderTimeChange(pickerState.hour, pickerState.minute)
                        showTimePickerDialog = false
                    },
                    modifier = Modifier.testTag("time_picker_save_button")
                ) {
                    Text(stringResource(R.string.save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePickerDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (showResetProgressDialog) {
        ConfirmActionDialog(
            title = stringResource(R.string.reset_all_progress_title),
            message = stringResource(R.string.reset_all_progress_message),
            confirmText = stringResource(R.string.reset),
            onDismiss = { showResetProgressDialog = false },
            onConfirm = {
                showResetProgressDialog = false
                onResetAllProgress()
            }
        )
    }

    if (showDeleteAllDialog) {
        ConfirmActionDialog(
            title = stringResource(R.string.delete_all_confirm_title),
            message = stringResource(R.string.delete_all_confirm_message),
            confirmText = stringResource(R.string.delete_all),
            onDismiss = { showDeleteAllDialog = false },
            onConfirm = {
                showDeleteAllDialog = false
                onDeleteAllData()
            }
        )
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant,
        modifier = Modifier.padding(horizontal = 18.dp)
    )
}

@Composable
private fun FeatureSubLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 2.dp)
    )
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun SettingsMiniStat(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum"
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SettingsSection(
    title: String,
    subtitle: String? = null,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Column(modifier = Modifier.padding(start = 6.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
            }
        }
        EditorialCard(cornerRadius = 22.dp) {
            content()
        }
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconTint: Color,
    titleColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = titleColor
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
