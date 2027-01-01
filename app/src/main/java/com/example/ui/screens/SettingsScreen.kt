package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.text.format.DateFormat
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.OfflinePin
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.AppSettings
import com.example.data.ThemeMode
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.theme.AccentColorOption
import com.example.ui.theme.CuratedTheme
import com.example.ui.theme.LocalStudyColors
import com.example.ui.theme.LocalSurfaceStyle
import com.example.ui.theme.SurfaceStyle
import kotlinx.coroutines.launch
import java.util.Calendar

private enum class SettingsTab(val label: String, val testTag: String) {
    GENERAL("General", "settings_tab_general"),
    ADVANCED("Advanced", "settings_tab_advanced")
}

private data class NumericSettingDialogConfig(
    val title: String,
    val helperText: String,
    val currentValue: Int,
    val minValue: Int,
    val maxValue: Int = 9999,
    val onSave: (Int) -> Unit
)

private const val ADVANCED_UNLOCK_TAPS = 7

/**
 * Settings screen housing Appearance, Study defaults (with grouped numeric goal inputs),
 * Reminders, Backup & import, JSON & external AI, App guide, Data management,
 * and a hidden Advanced tab unlocked by tapping the offline note 7 times.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    onAdvancedAnalyticsToggle: (Boolean) -> Unit,
    onUnlockAdvancedSettings: () -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onCuratedThemeChange: (CuratedTheme?) -> Unit,
    onShuffleChange: (Boolean) -> Unit,
    onCardsPerSessionChange: (Int) -> Unit,
    onDailyGoalChange: (Int) -> Unit,
    onWeeklyGoalChange: (Int) -> Unit,
    onGraceDayToggle: (Boolean) -> Unit,
    onRemindersToggle: (Boolean) -> Unit,
    onReminderTimeChange: (hour: Int, minute: Int) -> Unit,
    onReverseFlashcardsToggle: (Boolean) -> Unit,
    onOpenThemes: () -> Unit,
    onOpenBackup: () -> Unit,
    onOpenAiGuide: () -> Unit,
    onOpenGuide: () -> Unit,
    onResetAllProgress: () -> Unit,
    onDeleteAllData: () -> Unit,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (onBack != null) {
        BackHandler(onBack = onBack)
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedTab by remember { mutableStateOf(SettingsTab.GENERAL) }
    var unlockTapCount by remember { mutableIntStateOf(0) }
    var showDeleteAllDialog by remember { mutableStateOf(false) }
    var showResetProgressDialog by remember { mutableStateOf(false) }
    var showTimePickerDialog by remember { mutableStateOf(false) }
    var showPermissionDeniedNote by remember { mutableStateOf(false) }
    var numericDialogConfig by remember { mutableStateOf<NumericSettingDialogConfig?>(null) }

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

    val handleOfflineNoteTap: () -> Unit = {
        if (!settings.advancedSettingsUnlocked) {
            unlockTapCount += 1
            val remaining = ADVANCED_UNLOCK_TAPS - unlockTapCount
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                if (remaining <= 0) {
                    unlockTapCount = 0
                    onUnlockAdvancedSettings()
                    selectedTab = SettingsTab.ADVANCED
                    snackbarHostState.showSnackbar("Advanced settings unlocked")
                } else if (unlockTapCount >= 3) {
                    snackbarHostState.showSnackbar(
                        "Tap $remaining more time${if (remaining == 1) "" else "s"} to unlock Advanced settings"
                    )
                }
            }
        }
    }

    val formattedTime = remember(settings.reminderHour, settings.reminderMinute) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, settings.reminderHour)
            set(Calendar.MINUTE, settings.reminderMinute)
        }
        DateFormat.getTimeFormat(context).format(cal.time)
    }

    val activeTab = if (settings.advancedSettingsUnlocked) selectedTab else SettingsTab.GENERAL
    val isGlass = LocalSurfaceStyle.current == SurfaceStyle.GLASS

    Scaffold(
        modifier = modifier,
        containerColor = if (isGlass) Color.Transparent else MaterialTheme.colorScheme.background,
        contentWindowInsets = if (onBack != null) WindowInsets.safeDrawing else WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (onBack != null) {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = if (isGlass) Color.Transparent else MaterialTheme.colorScheme.background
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

                if (settings.advancedSettingsUnlocked) {
                    val tabs = SettingsTab.entries
                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp)
                    ) {
                        tabs.forEachIndexed { index, tab ->
                            SegmentedButton(
                                selected = activeTab == tab,
                                onClick = { selectedTab = tab },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = tabs.size
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            ) {
                                Text(tab.label)
                            }
                        }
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
                    if (activeTab == SettingsTab.GENERAL) {
                        // Appearance
                        item {
                            val currentAccent = AccentColorOption.fromKey(settings.accentColorKey)
                            val currentSurface = SurfaceStyle.fromKey(settings.surfaceStyleKey)
                            val currentCurated = if (settings.advancedSettingsUnlocked) {
                                CuratedTheme.fromKeyOrNull(settings.curatedThemeKey)
                            } else {
                                null
                            }
                            val themesSummary = buildString {
                                append(currentCurated?.displayName ?: currentAccent.displayName)
                                if (currentSurface == SurfaceStyle.GLASS) append(" · Glass")
                            }
                            SettingsSection(title = stringResource(R.string.settings_appearance)) {
                                Column(modifier = Modifier.fillMaxWidth()) {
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
                                    SettingsDivider()
                                    SettingsActionRow(
                                        icon = Icons.Outlined.Palette,
                                        title = "Themes",
                                        subtitle = "Primary color, Glass style · $themesSummary",
                                        iconTint = MaterialTheme.colorScheme.primary,
                                        titleColor = MaterialTheme.colorScheme.onSurface,
                                        testTag = "settings_themes_row",
                                        showChevron = true,
                                        onClick = onOpenThemes
                                    )
                                }
                            }
                        }

                        // Study Defaults & Grouped Numeric Goals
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
                                            .clickable {
                                                onReverseFlashcardsToggle(!settings.reverseFlashcardsEnabled)
                                            }
                                            .padding(horizontal = 16.dp, vertical = 12.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.SwapHoriz,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = stringResource(R.string.reverse_flashcards_title),
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = stringResource(R.string.reverse_flashcards_subtitle),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Switch(
                                            checked = settings.reverseFlashcardsEnabled,
                                            onCheckedChange = onReverseFlashcardsToggle,
                                            modifier = Modifier.testTag("reverse_flashcards_switch")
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

                                    NumericInputRow(
                                        label = stringResource(R.string.cards_per_session_title),
                                        valueText = if (settings.cardsPerSession == 0) {
                                            stringResource(R.string.cards_per_session_all)
                                        } else {
                                            settings.cardsPerSession.toString()
                                        },
                                        testTag = "session_limit_value",
                                        onClick = {
                                            numericDialogConfig = NumericSettingDialogConfig(
                                                title = context.getString(R.string.cards_per_session_title),
                                                helperText = "Enter 0 to study all cards in a session.",
                                                currentValue = settings.cardsPerSession,
                                                minValue = 0,
                                                onSave = onCardsPerSessionChange
                                            )
                                        }
                                    )

                                    SettingsDivider()

                                    NumericInputRow(
                                        label = stringResource(R.string.daily_goal_title),
                                        valueText = settings.dailyGoal.toString(),
                                        testTag = "daily_goal_value",
                                        onClick = {
                                            numericDialogConfig = NumericSettingDialogConfig(
                                                title = context.getString(R.string.daily_goal_title),
                                                helperText = "Target number of cards to review each day (minimum 1).",
                                                currentValue = settings.dailyGoal,
                                                minValue = 1,
                                                onSave = onDailyGoalChange
                                            )
                                        }
                                    )

                                    SettingsDivider()

                                    NumericInputRow(
                                        label = "Weekly review goal",
                                        valueText = settings.weeklyGoal.toString(),
                                        testTag = "weekly_goal_value",
                                        onClick = {
                                            numericDialogConfig = NumericSettingDialogConfig(
                                                title = "Weekly review goal",
                                                helperText = "Target number of cards to review each week (minimum 5).",
                                                currentValue = settings.weeklyGoal,
                                                minValue = 5,
                                                onSave = onWeeklyGoalChange
                                            )
                                        }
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

                        // Backup (dedicated subpage containing Import and Export with options)
                        item {
                            SettingsSection(title = "Backup") {
                                SettingsActionRow(
                                    icon = Icons.Outlined.Backup,
                                    title = "Backup",
                                    subtitle = "Import and export decks, progress, or settings",
                                    iconTint = MaterialTheme.colorScheme.primary,
                                    titleColor = MaterialTheme.colorScheme.onSurface,
                                    testTag = "settings_backup_row",
                                    showChevron = true,
                                    onClick = onOpenBackup
                                )
                            }
                        }

                        // JSON & external AI (moved from Profile)
                        item {
                            SettingsSection(title = "JSON & external AI") {
                                SettingsActionRow(
                                    icon = Icons.Outlined.AutoAwesome,
                                    title = "External AI prompt",
                                    subtitle = "AI prompt, JSON format reference, examples, and sample download",
                                    iconTint = MaterialTheme.colorScheme.primary,
                                    titleColor = MaterialTheme.colorScheme.onSurface,
                                    testTag = "settings_ai_guide_row",
                                    showChevron = true,
                                    onClick = onOpenAiGuide
                                )
                            }
                        }

                        // App guide (moved from Profile)
                        item {
                            SettingsSection(title = "App") {
                                SettingsActionRow(
                                    icon = Icons.AutoMirrored.Rounded.HelpOutline,
                                    title = "Getting started guide",
                                    subtitle = "Replay the quick walkthrough",
                                    iconTint = MaterialTheme.colorScheme.primary,
                                    titleColor = MaterialTheme.colorScheme.onSurface,
                                    testTag = "settings_guide_row",
                                    showChevron = true,
                                    onClick = onOpenGuide
                                )
                            }
                        }

                        // Data management
                        item {
                            SettingsSection(title = "Data management") {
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

                        // Clickable offline note — tap 7 times to unlock hidden Advanced tab
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(onClick = handleOfflineNoteTap)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .padding(horizontal = 8.dp, vertical = 10.dp)
                                    .testTag("settings_offline_unlock_row"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.OfflinePin,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Offline only. No internet permission, accounts, or tracking. All data stays on this device.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        // Hidden Advanced tab
                        item {
                            SettingsSection(title = "Analytics") {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onAdvancedAnalyticsToggle(!settings.advancedAnalyticsEnabled)
                                        }
                                        .padding(horizontal = 16.dp, vertical = 12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.BarChart,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Advanced analytics",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Show full charts, retention trends, and insights from Profile",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Switch(
                                        checked = settings.advancedAnalyticsEnabled,
                                        onCheckedChange = onAdvancedAnalyticsToggle,
                                        modifier = Modifier.testTag("feature_advanced_analytics_switch")
                                    )
                                }
                            }
                        }

                        // 12 Curated Themes (only visible inside unlocked Advanced tab)
                        item {
                            val activeCurated = CuratedTheme.fromKeyOrNull(settings.curatedThemeKey)
                            val isDark = LocalStudyColors.current.isDark
                            SettingsSection(
                                title = "Advanced themes",
                                subtitle = "12 handcrafted themes available only in Advanced settings"
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    if (activeCurated != null) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "Active: ${activeCurated.displayName}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            TextButton(
                                                onClick = { onCuratedThemeChange(null) },
                                                modifier = Modifier.testTag("advanced_themes_reset_button")
                                            ) {
                                                Text("Reset")
                                            }
                                        }
                                    }
                                    CuratedThemesGrid(
                                        selectedTheme = activeCurated,
                                        isDark = isDark,
                                        onSelect = { onCuratedThemeChange(it) }
                                    )
                                }
                            }
                        }

                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Tune,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Experimental and future advanced settings will appear in this tab.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    numericDialogConfig?.let { config ->
        NumericSettingDialog(
            config = config,
            onDismiss = { numericDialogConfig = null },
            onSave = { value ->
                config.onSave(value)
                numericDialogConfig = null
            }
        )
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

@Composable
private fun NumericInputRow(
    label: String,
    valueText: String,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .defaultMinSize(minHeight = 56.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag(testTag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
        ) {
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum"
                ),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun NumericSettingDialog(
    config: NumericSettingDialogConfig,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit
) {
    var input by remember(config.currentValue) { mutableStateOf(config.currentValue.toString()) }
    val parsed = input.trim().toIntOrNull()
    val errorText = when {
        input.isBlank() -> "Enter a number"
        parsed == null -> "Digits only"
        parsed < config.minValue -> "Must be at least ${config.minValue}"
        parsed > config.maxValue -> "Must be ${config.maxValue} or less"
        else -> null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(config.title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = config.helperText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = input,
                    onValueChange = { raw ->
                        if (raw.all { it.isDigit() } && raw.length <= 4) {
                            input = raw
                        }
                    },
                    singleLine = true,
                    isError = errorText != null,
                    supportingText = errorText?.let { err -> { Text(err) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("numeric_setting_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (parsed != null && errorText == null) {
                        onSave(parsed)
                    }
                },
                enabled = parsed != null && errorText == null,
                modifier = Modifier.testTag("numeric_setting_save_button")
            ) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
