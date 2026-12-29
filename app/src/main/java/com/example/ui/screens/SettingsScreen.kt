package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.text.format.DateFormat
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.outlined.DeleteForever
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.AppSettings
import com.example.data.CARDS_PER_SESSION_OPTIONS
import com.example.data.DAILY_GOAL_OPTIONS
import com.example.data.ThemeMode
import com.example.data.WEEKLY_GOAL_OPTIONS
import com.example.ui.components.ConfirmActionDialog
import java.util.Calendar

/**
 * Focused Settings screen: Appearance, Study defaults, Reminders, collapsible Feature & Layout
 * visibility controls, and Data management. Backups & guides live in More to avoid duplication.
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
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
    onResetAllProgress: () -> Unit,
    onDeleteAllData: () -> Unit,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (onBack != null) {
        BackHandler(onBack = onBack)
    }

    val context = LocalContext.current
    var showDeleteAllDialog by remember { mutableStateOf(false) }
    var showResetProgressDialog by remember { mutableStateOf(false) }
    var showTimePickerDialog by remember { mutableStateOf(false) }
    var showPermissionDeniedNote by remember { mutableStateOf(false) }
    var expandVisibilitySection by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        showPermissionDeniedNote = !granted
        onRemindersToggle(granted)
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
                        Spacer(modifier = Modifier.height(2.dp))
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
                        top = 6.dp,
                        bottom = 36.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Appearance
                    item {
                        SettingsSection(title = stringResource(R.string.settings_appearance)) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Palette,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.theme_label),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                val modes = listOf(
                                    ThemeMode.SYSTEM to stringResource(R.string.theme_system),
                                    ThemeMode.LIGHT to stringResource(R.string.theme_light),
                                    ThemeMode.DARK to stringResource(R.string.theme_dark)
                                )
                                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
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

                    // Study Defaults & Goals
                    item {
                        SettingsSection(title = stringResource(R.string.settings_study)) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onShuffleChange(!settings.shuffleEnabled) }
                                        .padding(horizontal = 16.dp, vertical = 12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Shuffle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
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
                                        .padding(horizontal = 16.dp, vertical = 12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Shield,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Streak grace day",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Protect 1 missed day per 7-day window",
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

                                ChipSettingBlock(
                                    title = stringResource(R.string.cards_per_session_title),
                                    options = CARDS_PER_SESSION_OPTIONS,
                                    selectedValue = settings.cardsPerSession,
                                    labelFor = { if (it == 0) stringResource(R.string.cards_per_session_all) else it.toString() },
                                    tagPrefix = "session_limit_",
                                    onSelect = onCardsPerSessionChange
                                )

                                SettingsDivider()

                                ChipSettingBlock(
                                    title = stringResource(R.string.daily_goal_title),
                                    options = DAILY_GOAL_OPTIONS,
                                    selectedValue = settings.dailyGoal,
                                    labelFor = { it.toString() },
                                    tagPrefix = "daily_goal_",
                                    onSelect = onDailyGoalChange
                                )

                                SettingsDivider()

                                ChipSettingBlock(
                                    title = "Weekly review goal",
                                    options = WEEKLY_GOAL_OPTIONS,
                                    selectedValue = settings.weeklyGoal,
                                    labelFor = { it.toString() },
                                    tagPrefix = "weekly_goal_",
                                    onSelect = onWeeklyGoalChange
                                )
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
                                        .padding(horizontal = 16.dp, vertical = 12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Notifications,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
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
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                                    )
                                }

                                SettingsDivider()

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { showTimePickerDialog = true }
                                        .padding(horizontal = 16.dp, vertical = 14.dp)
                                        .testTag("reminder_time_row")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Schedule,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = stringResource(R.string.reminder_time_label),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = formattedTime,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Collapsible Feature & Layout visibility controls
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Interface & visibility",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                            SettingsExpandableSection(
                                title = "Features, tabs & Home layout",
                                subtitle = "Hide optional elements without deleting data",
                                expanded = expandVisibilitySection,
                                onToggle = { expandVisibilitySection = !expandVisibilitySection },
                                testTag = "settings_visibility_expand_row"
                            ) {
                                FeatureSubLabel("Optional features")
                                SettingsSwitchRow(
                                    title = "Flashcard hints",
                                    subtitle = "Allow optional clues hidden during study",
                                    checked = settings.hintsEnabled,
                                    testTag = "feature_hints_switch",
                                    onCheckedChange = onHintsToggle
                                )
                                SettingsDivider()
                                SettingsSwitchRow(
                                    title = "Interval previews",
                                    subtitle = "Show next-review days on rating buttons",
                                    checked = settings.spacedRepetitionEnabled,
                                    testTag = "feature_sr_switch",
                                    onCheckedChange = onSpacedRepetitionToggle
                                )
                                SettingsDivider()
                                SettingsSwitchRow(
                                    title = "Streaks & milestones",
                                    subtitle = "Show streak counter, calendar, and celebrations",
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
                                    title = "Analytics insights",
                                    subtitle = "Show summary tips from your review history",
                                    checked = settings.insightsEnabled,
                                    testTag = "feature_insights_switch",
                                    onCheckedChange = onInsightsToggle
                                )

                                SettingsDivider()
                                FeatureSubLabel("Navigation tabs")
                                SettingsSwitchRow(
                                    title = "Study tab",
                                    subtitle = "Home, Decks, and More stay visible",
                                    checked = settings.showStudyTab,
                                    testTag = "nav_show_study_switch",
                                    onCheckedChange = onShowStudyTabToggle
                                )
                                SettingsDivider()
                                SettingsSwitchRow(
                                    title = "Analytics tab",
                                    subtitle = "Hide charts from the bottom bar",
                                    checked = settings.showAnalyticsTab,
                                    testTag = "nav_show_analytics_switch",
                                    onCheckedChange = onShowAnalyticsTabToggle
                                )

                                SettingsDivider()
                                FeatureSubLabel("Home sections")
                                SettingsSwitchRow(
                                    title = "Streak & daily goal",
                                    subtitle = "Daily progress ring on Home",
                                    checked = settings.homeShowStreak,
                                    testTag = "home_widget_streak_switch",
                                    onCheckedChange = onHomeShowStreakToggle
                                )
                                SettingsDivider()
                                SettingsSwitchRow(
                                    title = "Continue studying",
                                    subtitle = "Quick resume for due cards and last deck",
                                    checked = settings.homeShowContinueCard,
                                    testTag = "home_widget_continue_switch",
                                    onCheckedChange = onHomeShowContinueCardToggle
                                )
                                SettingsDivider()
                                SettingsSwitchRow(
                                    title = "Today's activity",
                                    subtitle = "Today's reviews, time, and accuracy",
                                    checked = settings.homeShowTodayActivity,
                                    testTag = "home_widget_today_switch",
                                    onCheckedChange = onHomeShowTodayActivityToggle
                                )
                                SettingsDivider()
                                SettingsSwitchRow(
                                    title = "Recently studied decks",
                                    subtitle = "Horizontal shortcut list",
                                    checked = settings.homeShowRecentDecks,
                                    testTag = "home_widget_recent_switch",
                                    onCheckedChange = onHomeShowRecentDecksToggle
                                )
                                SettingsDivider()
                                SettingsSwitchRow(
                                    title = "Quick mode shortcuts",
                                    subtitle = "Due, Difficult, and Favorites buttons",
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

                    // Data management
                    item {
                        SettingsSection(
                            title = "Data management",
                            subtitle = "Import, export, and JSON guides are available under More."
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                SettingsActionRow(
                                    icon = Icons.Outlined.RestartAlt,
                                    title = "Reset study progress",
                                    subtitle = "Keep decks and cards, clear review history",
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

                    // Offline note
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
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Offline only — no internet permission, cloud sync, or API keys.",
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
                onResetAllProgress()
                showResetProgressDialog = false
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
                onDeleteAllData()
                showDeleteAllDialog = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChipSettingBlock(
    title: String,
    options: List<Int>,
    selectedValue: Int,
    labelFor: @Composable (Int) -> String,
    tagPrefix: String,
    onSelect: (Int) -> Unit
) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            options.forEach { option ->
                FilterChip(
                    selected = selectedValue == option,
                    onClick = { onSelect(option) },
                    label = { Text(labelFor(option)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier.testTag("$tagPrefix$option")
                )
            }
        }
    }
}
