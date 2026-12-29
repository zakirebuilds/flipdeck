package com.example.ui

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.BackupJsonCodec
import com.example.reminders.ReminderScheduler
import com.example.ui.components.AchievementUnlockDialog
import com.example.ui.components.JsonImportPreviewDialog
import com.example.ui.components.MilestoneCelebrationDialog
import com.example.ui.screens.AnalyticsSection
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JsonGuideScreen
import com.example.ui.screens.JsonGuideTab
import com.example.ui.screens.LabelDetailScreen
import com.example.ui.screens.LabelProgressScreen
import com.example.ui.screens.LabelsScreen
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SearchFilter
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StudyHubScreen
import com.example.ui.screens.StudyScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Top-level destinations rendered across NavigationBar (< 600.dp) and NavigationRail (>= 600.dp).
 * Home, Decks, and More remain accessible; Study and Analytics can be hidden in Settings.
 */
enum class HomeTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME("Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home_tab"),
    DECKS("Decks", Icons.Rounded.Style, Icons.Outlined.Style, "nav_labels_tab"),
    STUDY("Study", Icons.Rounded.PlayCircle, Icons.Outlined.PlayCircleOutline, "nav_study_tab"),
    ANALYTICS("Analytics", Icons.Rounded.BarChart, Icons.Outlined.BarChart, "nav_progress_tab"),
    MORE("More", Icons.Rounded.MoreHoriz, Icons.Outlined.MoreHoriz, "nav_more_tab")
}

private sealed interface AppScreen {
    data class Home(
        val tab: HomeTab,
        val analyticsInitialSection: AnalyticsSection = AnalyticsSection.OVERVIEW
    ) : AppScreen

    data class LabelDetail(val labelId: Long, val returnTo: AppScreen) : AppScreen
    data class LabelProgress(val labelId: Long, val returnTo: AppScreen) : AppScreen
    data class Search(val initialFilter: SearchFilter, val returnTo: AppScreen) : AppScreen
    data class Study(val returnTo: AppScreen) : AppScreen
    data class Settings(val returnTo: AppScreen) : AppScreen
    data class JsonGuide(val initialTab: JsonGuideTab, val returnTo: AppScreen) : AppScreen
    data class Awards(val returnTo: AppScreen) : AppScreen
}

@Composable
fun FlipdeckApp(
    viewModel: FlashcardViewModel,
    onboardingCompleted: Boolean
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val labels by viewModel.labels.collectAsStateWithLifecycle()
    val overallProgress by viewModel.overallProgress.collectAsStateWithLifecycle()
    val streakSummary by viewModel.streakSummary.collectAsStateWithLifecycle()
    val analytics by viewModel.analytics.collectAsStateWithLifecycle()
    val achievements by viewModel.achievements.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val studyState by viewModel.studyState.collectAsStateWithLifecycle()
    val feedback by viewModel.feedback.collectAsStateWithLifecycle()
    val celebration by viewModel.celebration.collectAsStateWithLifecycle()
    val importPreview by viewModel.importPreview.collectAsStateWithLifecycle()

    var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.Home(HomeTab.HOME)) }
    var showGuideOverlay by remember { mutableStateOf(false) }

    val visibleTabs = remember(settings.showStudyTab, settings.showAnalyticsTab) {
        HomeTab.entries.filter { tab ->
            when (tab) {
                HomeTab.STUDY -> settings.showStudyTab
                HomeTab.ANALYTICS -> settings.showAnalyticsTab
                else -> true
            }
        }
    }

    LaunchedEffect(visibleTabs) {
        val active = currentScreen
        if (active is AppScreen.Home && active.tab !in visibleTabs) {
            currentScreen = AppScreen.Home(HomeTab.HOME)
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val (fileName, rawText) = withContext(Dispatchers.IO) {
                val name = resolveDisplayName(context, uri) ?: "Selected JSON file"
                val text = try {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use {
                        it.readText()
                    }
                } catch (_: Exception) {
                    null
                }
                name to text
            }
            if (rawText == null) {
                viewModel.showError("Could not read the selected file.")
            } else {
                viewModel.prepareImportPreview(rawText, fileName)
            }
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            try {
                val json = viewModel.buildExportJson()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use {
                        it.write(json)
                    } ?: error("Output stream unavailable")
                }
                viewModel.onExportFinished(
                    labelCount = labels.size,
                    cardCount = overallProgress.totalCards
                )
            } catch (_: Exception) {
                viewModel.showError("Could not write the backup file.")
            }
        }
    }

    val sampleJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            try {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use {
                        it.write(BackupJsonCodec.SAMPLE_VALID_JSON)
                    } ?: error("Output stream unavailable")
                }
                viewModel.showInfo("Sample Flipdeck JSON file saved.")
            } catch (_: Exception) {
                viewModel.showError("Could not save the sample JSON file.")
            }
        }
    }

    val launchImport = {
        importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
    }
    val launchExport = {
        exportLauncher.launch("flipdeck-backup.json")
    }
    val launchDownloadSample = {
        sampleJsonLauncher.launch("flipdeck-sample.json")
    }

    LaunchedEffect(feedback) {
        val current = feedback
        if (current is BackupFeedback.Info) {
            snackbarHostState.showSnackbar(current.message)
            viewModel.clearFeedback()
        }
    }

    if (!onboardingCompleted || showGuideOverlay) {
        val isReplay = onboardingCompleted && showGuideOverlay
        OnboardingScreen(
            isReplay = isReplay,
            onFinish = {
                if (isReplay) showGuideOverlay = false else viewModel.completeOnboarding()
            },
            onDismissReplay = { showGuideOverlay = false }
        )
        return
    }

    AnimatedContent(
        targetState = currentScreen,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "screen_transition"
    ) { screen ->
        when (screen) {
            is AppScreen.Home -> {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useRail = maxWidth >= 600.dp

                    val contentBody: @Composable (Modifier) -> Unit = { bodyModifier ->
                        Box(modifier = bodyModifier.fillMaxSize()) {
                            when (screen.tab) {
                                HomeTab.HOME -> {
                                    HomeScreen(
                                        labels = labels,
                                        overall = overallProgress,
                                        streak = streakSummary,
                                        analytics = analytics,
                                        dailyGoal = settings.dailyGoal,
                                        weeklyGoal = settings.weeklyGoal,
                                        lastStudiedLabelId = settings.lastStudiedLabelId,
                                        settings = settings,
                                        onStudyDueToday = {
                                            viewModel.startStudySession(StudySource.DueTodayCards)
                                            currentScreen = AppScreen.Study(returnTo = AppScreen.Home(HomeTab.HOME))
                                        },
                                        onStudyDifficult = {
                                            viewModel.startStudySession(StudySource.DifficultCards)
                                            currentScreen = AppScreen.Study(returnTo = AppScreen.Home(HomeTab.HOME))
                                        },
                                        onStudyFavorites = {
                                            viewModel.startStudySession(StudySource.FavoriteCards)
                                            currentScreen = AppScreen.Study(returnTo = AppScreen.Home(HomeTab.HOME))
                                        },
                                        onStudyLabel = { label ->
                                            viewModel.startStudySession(
                                                StudySource.LabelCards(label.id, label.name)
                                            )
                                            currentScreen = AppScreen.Study(returnTo = AppScreen.Home(HomeTab.HOME))
                                        },
                                        onOpenLabel = { labelId ->
                                            currentScreen = AppScreen.LabelDetail(
                                                labelId = labelId,
                                                returnTo = AppScreen.Home(HomeTab.HOME)
                                            )
                                        },
                                        onOpenAnalytics = {
                                            currentScreen = if (settings.showAnalyticsTab) {
                                                AppScreen.Home(HomeTab.ANALYTICS)
                                            } else {
                                                AppScreen.Awards(returnTo = AppScreen.Home(HomeTab.HOME))
                                            }
                                        },
                                        onOpenDecks = {
                                            currentScreen = AppScreen.Home(HomeTab.DECKS)
                                        },
                                        onOpenSearch = { filter ->
                                            currentScreen = AppScreen.Search(
                                                initialFilter = filter,
                                                returnTo = AppScreen.Home(HomeTab.HOME)
                                            )
                                        },
                                        onOpenGuide = { showGuideOverlay = true }
                                    )
                                }

                                HomeTab.DECKS -> {
                                    LabelsScreen(
                                        labels = labels,
                                        overall = overallProgress,
                                        deckPerformances = analytics.deckPerformances,
                                        onOpenLabel = { labelId ->
                                            currentScreen = AppScreen.LabelDetail(
                                                labelId = labelId,
                                                returnTo = AppScreen.Home(HomeTab.DECKS)
                                            )
                                        },
                                        onOpenLabelProgress = { labelId ->
                                            currentScreen = AppScreen.LabelProgress(
                                                labelId = labelId,
                                                returnTo = AppScreen.Home(HomeTab.DECKS)
                                            )
                                        },
                                        onStudyLabel = { label ->
                                            viewModel.startStudySession(
                                                StudySource.LabelCards(label.id, label.name)
                                            )
                                            currentScreen = AppScreen.Study(
                                                returnTo = AppScreen.Home(HomeTab.DECKS)
                                            )
                                        },
                                        onOpenSearch = { filter ->
                                            currentScreen = AppScreen.Search(
                                                initialFilter = filter,
                                                returnTo = AppScreen.Home(HomeTab.DECKS)
                                            )
                                        },
                                        onCreateLabel = { name -> viewModel.createLabel(name) },
                                        onRenameLabel = { label, newName ->
                                            viewModel.renameLabel(label, newName)
                                        },
                                        onDeleteLabel = { label -> viewModel.deleteLabel(label) },
                                        onImportClick = launchImport
                                    )
                                }

                                HomeTab.STUDY -> {
                                    StudyHubScreen(
                                        labels = labels,
                                        overall = overallProgress,
                                        cardsPerSession = settings.cardsPerSession,
                                        onCardsPerSessionChange = { viewModel.setCardsPerSession(it) },
                                        onStudyDueToday = {
                                            viewModel.startStudySession(StudySource.DueTodayCards)
                                            currentScreen = AppScreen.Study(returnTo = AppScreen.Home(HomeTab.STUDY))
                                        },
                                        onStudyDifficult = {
                                            viewModel.startStudySession(StudySource.DifficultCards)
                                            currentScreen = AppScreen.Study(returnTo = AppScreen.Home(HomeTab.STUDY))
                                        },
                                        onStudyFavorites = {
                                            viewModel.startStudySession(StudySource.FavoriteCards)
                                            currentScreen = AppScreen.Study(returnTo = AppScreen.Home(HomeTab.STUDY))
                                        },
                                        onStudyAll = {
                                            viewModel.startStudySession(StudySource.AllCards)
                                            currentScreen = AppScreen.Study(returnTo = AppScreen.Home(HomeTab.STUDY))
                                        },
                                        onStudyLabel = { label ->
                                            viewModel.startStudySession(
                                                StudySource.LabelCards(label.id, label.name)
                                            )
                                            currentScreen = AppScreen.Study(returnTo = AppScreen.Home(HomeTab.STUDY))
                                        },
                                        onOpenDecks = {
                                            currentScreen = AppScreen.Home(HomeTab.DECKS)
                                        }
                                    )
                                }

                                HomeTab.ANALYTICS -> {
                                    ProgressScreen(
                                        overall = overallProgress,
                                        streak = streakSummary,
                                        analytics = analytics,
                                        achievements = achievements,
                                        dailyGoal = settings.dailyGoal,
                                        graceDayEnabled = settings.graceDayEnabled,
                                        initialSection = screen.analyticsInitialSection,
                                        insightsEnabled = settings.insightsEnabled,
                                        streaksEnabled = settings.streaksEnabled,
                                        achievementsEnabled = settings.achievementsEnabled,
                                        onOpenLabelProgress = { labelId ->
                                            currentScreen = AppScreen.LabelProgress(
                                                labelId = labelId,
                                                returnTo = AppScreen.Home(HomeTab.ANALYTICS)
                                            )
                                        },
                                        onResetAllProgress = { viewModel.resetAllProgress() }
                                    )
                                }

                                HomeTab.MORE -> {
                                    MoreScreen(
                                        unlockedBadges = achievements.count { it.isUnlocked },
                                        totalBadges = achievements.size,
                                        achievementsEnabled = settings.achievementsEnabled,
                                        onOpenAwards = {
                                            currentScreen = if (settings.showAnalyticsTab) {
                                                AppScreen.Home(
                                                    tab = HomeTab.ANALYTICS,
                                                    analyticsInitialSection = AnalyticsSection.AWARDS
                                                )
                                            } else {
                                                AppScreen.Awards(
                                                    returnTo = AppScreen.Home(HomeTab.MORE)
                                                )
                                            }
                                        },
                                        onOpenAiGuide = {
                                            currentScreen = AppScreen.JsonGuide(
                                                initialTab = JsonGuideTab.AI_PROMPT,
                                                returnTo = AppScreen.Home(HomeTab.MORE)
                                            )
                                        },
                                        onOpenJsonGuide = {
                                            currentScreen = AppScreen.JsonGuide(
                                                initialTab = JsonGuideTab.SCHEMA,
                                                returnTo = AppScreen.Home(HomeTab.MORE)
                                            )
                                        },
                                        onImportClick = launchImport,
                                        onExportClick = launchExport,
                                        onOpenGuide = { showGuideOverlay = true },
                                        onOpenSettings = {
                                            currentScreen = AppScreen.Settings(
                                                returnTo = AppScreen.Home(HomeTab.MORE)
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }

                    if (useRail) {
                        Scaffold(
                            containerColor = MaterialTheme.colorScheme.background,
                            contentWindowInsets = WindowInsets.safeDrawing,
                            snackbarHost = { SnackbarHost(snackbarHostState) }
                        ) { innerPadding ->
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                FlipdeckNavigationRail(
                                    tabs = visibleTabs,
                                    selectedTab = screen.tab,
                                    onSelectTab = { tab -> currentScreen = AppScreen.Home(tab) }
                                )
                                contentBody(Modifier.weight(1f))
                            }
                        }
                    } else {
                        Scaffold(
                            containerColor = MaterialTheme.colorScheme.background,
                            contentWindowInsets = WindowInsets.safeDrawing,
                            snackbarHost = { SnackbarHost(snackbarHostState) },
                            bottomBar = {
                                FlipdeckBottomBar(
                                    tabs = visibleTabs,
                                    selectedTab = screen.tab,
                                    onSelectTab = { tab ->
                                        currentScreen = AppScreen.Home(tab)
                                    }
                                )
                            }
                        ) { innerPadding ->
                            contentBody(Modifier.padding(innerPadding))
                        }
                    }
                }
            }

            is AppScreen.LabelDetail -> {
                val labelFlow = remember(screen.labelId) { viewModel.labelById(screen.labelId) }
                val cardsFlow = remember(screen.labelId) { viewModel.cardsForLabel(screen.labelId) }
                val label by labelFlow.collectAsStateWithLifecycle(initialValue = null)
                val cards by cardsFlow.collectAsStateWithLifecycle(initialValue = emptyList())

                LabelDetailScreen(
                    label = label,
                    cards = cards,
                    hintsEnabled = settings.hintsEnabled,
                    onBack = { currentScreen = screen.returnTo },
                    onStudy = { targetLabel ->
                        viewModel.startStudySession(
                            StudySource.LabelCards(targetLabel.id, targetLabel.name)
                        )
                        currentScreen = AppScreen.Study(returnTo = screen)
                    },
                    onOpenProgress = { labelId ->
                        currentScreen = AppScreen.LabelProgress(
                            labelId = labelId,
                            returnTo = screen
                        )
                    },
                    onRenameLabel = { targetLabel, newName ->
                        viewModel.renameLabel(targetLabel, newName)
                    },
                    onDeleteLabel = { targetLabel ->
                        viewModel.deleteLabel(targetLabel)
                    },
                    onAddCard = { front, back, hint ->
                        viewModel.addCard(screen.labelId, front, back, hint)
                    },
                    onUpdateCard = { card, front, back, hint ->
                        viewModel.updateCard(card, front, back, hint)
                    },
                    onDeleteCard = { card ->
                        viewModel.deleteCard(card)
                    },
                    onToggleFavorite = { card ->
                        viewModel.toggleFavorite(card)
                    }
                )
            }

            is AppScreen.LabelProgress -> {
                val labelFlow = remember(screen.labelId) { viewModel.labelById(screen.labelId) }
                val cardsFlow = remember(screen.labelId) { viewModel.cardsForLabel(screen.labelId) }
                val analyticsFlow = remember(screen.labelId) { viewModel.deckAnalyticsFor(screen.labelId) }
                val label by labelFlow.collectAsStateWithLifecycle(initialValue = null)
                val cards by cardsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
                val deckAnalytics by analyticsFlow.collectAsStateWithLifecycle(initialValue = null)

                LabelProgressScreen(
                    label = label,
                    cards = cards,
                    deckAnalytics = deckAnalytics,
                    onBack = { currentScreen = screen.returnTo },
                    onStudy = { targetLabel ->
                        viewModel.startStudySession(
                            StudySource.LabelCards(targetLabel.id, targetLabel.name)
                        )
                        currentScreen = AppScreen.Study(
                            returnTo = AppScreen.LabelProgress(targetLabel.id, screen.returnTo)
                        )
                    },
                    onResetProgress = { labelId ->
                        viewModel.resetProgressForLabel(labelId)
                    }
                )
            }

            is AppScreen.Search -> {
                val allCards by viewModel.allCardsWithLabels.collectAsStateWithLifecycle()
                SearchScreen(
                    allCards = allCards,
                    initialFilter = screen.initialFilter,
                    hintsEnabled = settings.hintsEnabled,
                    onBack = { currentScreen = screen.returnTo },
                    onToggleFavorite = { card -> viewModel.toggleFavorite(card) },
                    onUpdateCard = { card, front, back, hint ->
                        viewModel.updateCard(card, front, back, hint)
                    },
                    onStudyFavorites = {
                        viewModel.startStudySession(StudySource.FavoriteCards)
                        currentScreen = AppScreen.Study(returnTo = screen)
                    },
                    onStudyDifficult = {
                        viewModel.startStudySession(StudySource.DifficultCards)
                        currentScreen = AppScreen.Study(returnTo = screen)
                    }
                )
            }

            is AppScreen.Study -> {
                StudyScreen(
                    state = studyState,
                    hintsEnabled = settings.hintsEnabled,
                    spacedRepetitionEnabled = settings.spacedRepetitionEnabled,
                    onFlipCard = { viewModel.flipCard() },
                    onRateCard = { rating -> viewModel.rateCurrentCard(rating) },
                    onToggleFavorite = { card -> viewModel.toggleFavorite(card) },
                    onStudyAgain = { viewModel.restartStudySession() },
                    onExit = {
                        viewModel.exitStudySession()
                        currentScreen = screen.returnTo
                    }
                )
            }

            is AppScreen.Settings -> {
                SettingsScreen(
                    settings = settings,
                    onThemeModeChange = { viewModel.setThemeMode(it) },
                    onShuffleChange = { viewModel.setShuffleEnabled(it) },
                    onCardsPerSessionChange = { viewModel.setCardsPerSession(it) },
                    onDailyGoalChange = { viewModel.setDailyGoal(it) },
                    onWeeklyGoalChange = { viewModel.setWeeklyGoal(it) },
                    onGraceDayToggle = { viewModel.setGraceDayEnabled(it) },
                    onRemindersToggle = { enabled ->
                        viewModel.setRemindersEnabled(enabled)
                        if (enabled) {
                            ReminderScheduler.scheduleDaily(
                                context = context,
                                hour = settings.reminderHour,
                                minute = settings.reminderMinute
                            )
                        } else {
                            ReminderScheduler.cancel(context)
                        }
                    },
                    onReminderTimeChange = { hour, minute ->
                        viewModel.setReminderTime(hour, minute)
                        if (settings.remindersEnabled) {
                            ReminderScheduler.scheduleDaily(
                                context = context,
                                hour = hour,
                                minute = minute
                            )
                        }
                    },
                    onHintsToggle = { viewModel.setHintsEnabled(it) },
                    onSpacedRepetitionToggle = { viewModel.setSpacedRepetitionEnabled(it) },
                    onStreaksToggle = { viewModel.setStreaksEnabled(it) },
                    onAchievementsToggle = { viewModel.setAchievementsEnabled(it) },
                    onInsightsToggle = { viewModel.setInsightsEnabled(it) },
                    onShowStudyTabToggle = { viewModel.setShowStudyTab(it) },
                    onShowAnalyticsTabToggle = { viewModel.setShowAnalyticsTab(it) },
                    onHomeShowStreakToggle = { viewModel.setHomeShowStreak(it) },
                    onHomeShowContinueCardToggle = { viewModel.setHomeShowContinueCard(it) },
                    onHomeShowTodayActivityToggle = { viewModel.setHomeShowTodayActivity(it) },
                    onHomeShowRecentDecksToggle = { viewModel.setHomeShowRecentDecks(it) },
                    onHomeShowSmartShortcutsToggle = { viewModel.setHomeShowSmartShortcuts(it) },
                    onHomeShowAttentionDecksToggle = { viewModel.setHomeShowAttentionDecks(it) },
                    onResetAllProgress = { viewModel.resetAllProgress() },
                    onDeleteAllData = { viewModel.deleteAllData() },
                    onBack = { currentScreen = screen.returnTo }
                )
            }

            is AppScreen.JsonGuide -> {
                JsonGuideScreen(
                    initialTab = screen.initialTab,
                    onBack = { currentScreen = screen.returnTo },
                    onImportJsonClick = launchImport,
                    onDownloadSampleJson = launchDownloadSample,
                    onCopiedMessage = { msg -> viewModel.showInfo(msg) }
                )
            }

            is AppScreen.Awards -> {
                ProgressScreen(
                    overall = overallProgress,
                    streak = streakSummary,
                    analytics = analytics,
                    achievements = achievements,
                    dailyGoal = settings.dailyGoal,
                    graceDayEnabled = settings.graceDayEnabled,
                    initialSection = AnalyticsSection.AWARDS,
                    insightsEnabled = settings.insightsEnabled,
                    streaksEnabled = settings.streaksEnabled,
                    achievementsEnabled = settings.achievementsEnabled,
                    onOpenLabelProgress = { labelId ->
                        currentScreen = AppScreen.LabelProgress(
                            labelId = labelId,
                            returnTo = screen
                        )
                    },
                    onResetAllProgress = { viewModel.resetAllProgress() },
                    onBack = { currentScreen = screen.returnTo }
                )
            }
        }
    }

    importPreview?.let { preview ->
        JsonImportPreviewDialog(
            preview = preview,
            onDismiss = { viewModel.dismissImportPreview() },
            onConfirmImport = { targetMode, duplicateMode ->
                viewModel.confirmImportPreview(targetMode, duplicateMode)
            }
        )
    }

    when (val event = celebration) {
        is CelebrationEvent.Milestone -> {
            if (settings.streaksEnabled) {
                MilestoneCelebrationDialog(
                    days = event.days,
                    onDismiss = { viewModel.clearCelebration() }
                )
            } else {
                LaunchedEffect(event) { viewModel.clearCelebration() }
            }
        }

        is CelebrationEvent.Achievements -> {
            if (settings.achievementsEnabled) {
                AchievementUnlockDialog(
                    achievements = event.items,
                    onDismiss = { viewModel.clearCelebration() }
                )
            } else {
                LaunchedEffect(event) { viewModel.clearCelebration() }
            }
        }

        null -> Unit
    }

    FeedbackDialogs(feedback = feedback, onDismiss = { viewModel.clearFeedback() })
}

@Composable
private fun FeedbackDialogs(
    feedback: BackupFeedback?,
    onDismiss: () -> Unit
) {
    when (feedback) {
        is BackupFeedback.ImportSucceeded -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text(stringResource(R.string.import_complete_title)) },
                text = {
                    Text(
                        text = buildString {
                            append(
                                stringResource(
                                    R.string.import_summary_cards,
                                    feedback.summary.cardsImported
                                )
                            )
                            append("\n")
                            append(
                                stringResource(
                                    R.string.import_summary_details,
                                    feedback.summary.labelsCreated,
                                    feedback.summary.duplicatesSkipped
                                )
                            )
                            if (feedback.summary.hintsImported > 0) {
                                append("\nSaved ${feedback.summary.hintsImported} card hint(s).")
                            }
                        }
                    )
                },
                confirmButton = {
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("feedback_ok_button")
                    ) {
                        Text(stringResource(R.string.ok))
                    }
                }
            )
        }

        is BackupFeedback.ExportSucceeded -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text(stringResource(R.string.export_complete_title)) },
                text = {
                    Text(
                        stringResource(
                            R.string.export_summary,
                            feedback.labelCount,
                            feedback.cardCount
                        )
                    )
                },
                confirmButton = {
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("feedback_ok_button")
                    ) {
                        Text(stringResource(R.string.ok))
                    }
                }
            )
        }

        is BackupFeedback.Error -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text(stringResource(R.string.import_error_title)) },
                text = { Text(feedback.message) },
                confirmButton = {
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("feedback_ok_button")
                    ) {
                        Text(stringResource(R.string.ok))
                    }
                }
            )
        }

        is BackupFeedback.Info, null -> Unit
    }
}

private fun resolveDisplayName(context: Context, uri: Uri): String? {
    return try {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else null
            }
    } catch (_: Exception) {
        null
    }
}

@Composable
private fun FlipdeckBottomBar(
    tabs: List<HomeTab>,
    selectedTab: HomeTab,
    onSelectTab: (HomeTab) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        tabs.forEach { tab ->
            val selected = selectedTab == tab
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label
                    )
                },
                label = { Text(text = tab.label, maxLines = 1) },
                modifier = Modifier.testTag(tab.testTag)
            )
        }
    }
}

@Composable
private fun FlipdeckNavigationRail(
    tabs: List<HomeTab>,
    selectedTab: HomeTab,
    onSelectTab: (HomeTab) -> Unit
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxHeight()
            .windowInsetsPadding(WindowInsets(0, 0, 0, 0))
    ) {
        tabs.forEach { tab ->
            val selected = selectedTab == tab
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label
                    )
                },
                label = { Text(tab.label, maxLines = 1) },
                modifier = Modifier.testTag(tab.testTag)
            )
        }
    }
}
