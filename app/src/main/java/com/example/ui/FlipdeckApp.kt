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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.BackupJsonCodec
import com.example.data.ExportScope
import com.example.reminders.ReminderScheduler
import com.example.ui.components.AchievementNotificationBanner
import com.example.ui.components.JsonImportPreviewDialog
import com.example.ui.screens.AnalyticsSection
import com.example.ui.screens.BackupSettingsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JsonGuideScreen
import com.example.ui.screens.LabelDetailScreen
import com.example.ui.screens.LabelProgressScreen
import com.example.ui.screens.LabelsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SearchFilter
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StudyScreen
import com.example.ui.screens.ThemesScreen
import com.example.ui.theme.LocalSurfaceStyle
import com.example.ui.theme.SurfaceStyle
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Top-level destinations rendered across NavigationBar (< 600.dp) and NavigationRail (>= 600.dp).
 * Streamlined to 3 tabs: Home (with Study merged in), Decks, and Profile (with simple analytics & achievements).
 */
enum class HomeTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME("Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home_tab"),
    DECKS("Decks", Icons.Rounded.Style, Icons.Outlined.Style, "nav_labels_tab"),
    PROFILE("Profile", Icons.Rounded.Person, Icons.Outlined.Person, "nav_profile_tab")
}

private sealed interface AppScreen {
    data class Home(val tab: HomeTab) : AppScreen
    data class LabelDetail(val labelId: Long, val returnTo: AppScreen) : AppScreen
    data class LabelProgress(val labelId: Long, val returnTo: AppScreen) : AppScreen
    data class Search(val initialFilter: SearchFilter, val returnTo: AppScreen) : AppScreen
    data class Study(val returnTo: AppScreen) : AppScreen
    data class Settings(val returnTo: AppScreen) : AppScreen
    data class Themes(val returnTo: AppScreen) : AppScreen
    data class Backup(val returnTo: AppScreen) : AppScreen
    data class JsonGuide(val returnTo: AppScreen) : AppScreen
    data class Analytics(val returnTo: AppScreen) : AppScreen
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
    var pendingExportScope by remember { mutableStateOf(ExportScope.ALL) }

    val visibleTabs = HomeTab.entries
    val isGlass = LocalSurfaceStyle.current == SurfaceStyle.GLASS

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
        val chosenScope = pendingExportScope
        scope.launch {
            try {
                val json = viewModel.buildExportJson(chosenScope)
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use {
                        it.write(json)
                    } ?: error("Output stream unavailable")
                }
                viewModel.onExportFinished(
                    labelCount = if (chosenScope == ExportScope.SETTINGS_ONLY) 0 else labels.size,
                    cardCount = if (chosenScope == ExportScope.SETTINGS_ONLY) 0 else overallProgress.totalCards,
                    scope = chosenScope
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
    val launchExportWithScope: (ExportScope) -> Unit = { chosen ->
        pendingExportScope = chosen
        exportLauncher.launch(chosen.suggestedFileName)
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
            initialProfileName = settings.profileName,
            onFinish = { name ->
                if (isReplay) showGuideOverlay = false else viewModel.completeOnboarding(name)
            },
            onDismissReplay = { showGuideOverlay = false }
        )
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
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
                                        onStudyAll = {
                                            viewModel.startStudySession(StudySource.AllCards)
                                            currentScreen = AppScreen.Study(returnTo = AppScreen.Home(HomeTab.HOME))
                                        },
                                        onStudyLabel = { label ->
                                            viewModel.startStudySession(
                                                StudySource.LabelCards(label.id, label.name)
                                            )
                                            currentScreen = AppScreen.Study(returnTo = AppScreen.Home(HomeTab.HOME))
                                        },
                                        onCardsPerSessionChange = { viewModel.setCardsPerSession(it) },
                                        onOpenLabel = { labelId ->
                                            currentScreen = AppScreen.LabelDetail(
                                                labelId = labelId,
                                                returnTo = AppScreen.Home(HomeTab.HOME)
                                            )
                                        },
                                        onOpenAnalytics = {
                                            currentScreen = if (settings.advancedAnalyticsEnabled) {
                                                AppScreen.Analytics(returnTo = AppScreen.Home(HomeTab.HOME))
                                            } else {
                                                AppScreen.Home(HomeTab.PROFILE)
                                            }
                                        },
                                        onOpenDecks = {
                                            currentScreen = AppScreen.Home(HomeTab.DECKS)
                                        },
                                        onOpenGuide = { showGuideOverlay = true },
                                        onDismissFirstCardGuide = { viewModel.dismissFirstCardGuide() }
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
                                        onCreateLabel = { name, colorKey, iconKey ->
                                            viewModel.createLabel(name, colorKey, iconKey)
                                        },
                                        onUpdateLabel = { label, name, colorKey, iconKey ->
                                            viewModel.updateLabel(label, name, colorKey, iconKey)
                                        },
                                        onDeleteLabel = { label -> viewModel.deleteLabel(label) },
                                        onImportClick = launchImport
                                    )
                                }

                                HomeTab.PROFILE -> {
                                    ProfileScreen(
                                        profileName = settings.profileName,
                                        overall = overallProgress,
                                        streak = streakSummary,
                                        analytics = analytics,
                                        dailyGoal = settings.dailyGoal,
                                        achievements = achievements,
                                        advancedAnalyticsEnabled = settings.advancedAnalyticsEnabled,
                                        onUpdateProfileName = { viewModel.setProfileName(it) },
                                        onOpenAdvancedAnalytics = {
                                            currentScreen = AppScreen.Analytics(
                                                returnTo = AppScreen.Home(HomeTab.PROFILE)
                                            )
                                        },
                                        onOpenSettings = {
                                            currentScreen = AppScreen.Settings(
                                                returnTo = AppScreen.Home(HomeTab.PROFILE)
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }

                    if (useRail) {
                        Scaffold(
                            containerColor = if (isGlass) Color.Transparent else MaterialTheme.colorScheme.background,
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
                            containerColor = if (isGlass) Color.Transparent else MaterialTheme.colorScheme.background,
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
                val foldersFlow = remember(screen.labelId) { viewModel.foldersForLabel(screen.labelId) }
                val label by labelFlow.collectAsStateWithLifecycle(initialValue = null)
                val cards by cardsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
                val folders by foldersFlow.collectAsStateWithLifecycle(initialValue = emptyList())

                LabelDetailScreen(
                    label = label,
                    folders = folders,
                    cards = cards,
                    hintsEnabled = true,
                    advancedFlashcardsEnabled = true,
                    onBack = { currentScreen = screen.returnTo },
                    onStudy = { targetLabel ->
                        viewModel.startStudySession(
                            StudySource.LabelCards(targetLabel.id, targetLabel.name)
                        )
                        currentScreen = AppScreen.Study(returnTo = screen)
                    },
                    onStudyFolder = { targetFolder ->
                        viewModel.startStudySession(
                            StudySource.FolderCards(
                                labelId = screen.labelId,
                                folderId = targetFolder.id,
                                folderName = targetFolder.name
                            )
                        )
                        currentScreen = AppScreen.Study(returnTo = screen)
                    },
                    onOpenProgress = { labelId ->
                        currentScreen = AppScreen.LabelProgress(
                            labelId = labelId,
                            returnTo = screen
                        )
                    },
                    onUpdateLabel = { targetLabel, name, colorKey, iconKey ->
                        viewModel.updateLabel(targetLabel, name, colorKey, iconKey)
                    },
                    onDeleteLabel = { targetLabel ->
                        viewModel.deleteLabel(targetLabel)
                    },
                    onCreateFolder = { parentFolderId, folderName ->
                        viewModel.createFolder(screen.labelId, parentFolderId, folderName)
                    },
                    onRenameFolder = { folder, newName ->
                        viewModel.renameFolder(folder, newName)
                    },
                    onDeleteFolder = { folder ->
                        viewModel.deleteFolder(folder)
                    },
                    onAddCard = { front, back, hint, answers, folderId ->
                        viewModel.addCard(screen.labelId, front, back, hint, answers, folderId)
                    },
                    onUpdateCard = { card, front, back, hint, answers ->
                        viewModel.updateCard(card, front, back, hint, answers)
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
                    hintsEnabled = true,
                    advancedFlashcardsEnabled = true,
                    onBack = { currentScreen = screen.returnTo },
                    onToggleFavorite = { card -> viewModel.toggleFavorite(card) },
                    onUpdateCard = { card, front, back, hint, answers ->
                        viewModel.updateCard(card, front, back, hint, answers)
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
                    hintsEnabled = true,
                    spacedRepetitionEnabled = true,
                    advancedFlashcardsEnabled = true,
                    reverseFlashcardsEnabled = settings.reverseFlashcardsEnabled,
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
                    onAdvancedAnalyticsToggle = { viewModel.setAdvancedAnalyticsEnabled(it) },
                    onUnlockAdvancedSettings = { viewModel.setAdvancedSettingsUnlocked(true) },
                    onThemeModeChange = { viewModel.setThemeMode(it) },
                    onCuratedThemeChange = { theme -> viewModel.setCuratedThemeKey(theme?.key.orEmpty()) },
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
                    onReverseFlashcardsToggle = { viewModel.setReverseFlashcardsEnabled(it) },
                    onOpenThemes = {
                        currentScreen = AppScreen.Themes(returnTo = screen)
                    },
                    onOpenBackup = {
                        currentScreen = AppScreen.Backup(returnTo = screen)
                    },
                    onOpenAiGuide = {
                        currentScreen = AppScreen.JsonGuide(returnTo = screen)
                    },
                    onOpenGuide = { showGuideOverlay = true },
                    onResetAllProgress = { viewModel.resetAllProgress() },
                    onDeleteAllData = { viewModel.deleteAllData() },
                    onBack = { currentScreen = screen.returnTo }
                )
            }

            is AppScreen.Themes -> {
                ThemesScreen(
                    settings = settings,
                    onThemeModeChange = { viewModel.setThemeMode(it) },
                    onAccentColorChange = { option -> viewModel.setAccentColorKey(option.key) },
                    onSurfaceStyleChange = { style -> viewModel.setSurfaceStyleKey(style.key) },
                    onCuratedThemeChange = { theme -> viewModel.setCuratedThemeKey(theme?.key.orEmpty()) },
                    onBack = { currentScreen = screen.returnTo }
                )
            }

            is AppScreen.Backup -> {
                BackupSettingsScreen(
                    deckCount = labels.size,
                    cardCount = overallProgress.totalCards,
                    onImportClick = launchImport,
                    onExportScopeSelected = launchExportWithScope,
                    onBack = { currentScreen = screen.returnTo }
                )
            }

            is AppScreen.JsonGuide -> {
                JsonGuideScreen(
                    onBack = { currentScreen = screen.returnTo },
                    onImportJsonClick = launchImport,
                    onDownloadSampleJson = launchDownloadSample,
                    onCopiedMessage = { msg -> viewModel.showInfo(msg) }
                )
            }

            is AppScreen.Analytics -> {
                ProgressScreen(
                    overall = overallProgress,
                    streak = streakSummary,
                    analytics = analytics,
                    dailyGoal = settings.dailyGoal,
                    initialSection = AnalyticsSection.OVERVIEW,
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

    // Quick floating notification banner for streak milestones and unlocked achievements
    val bannerTitle = when (val event = celebration) {
        is CelebrationEvent.Milestone -> "${event.days}-day streak milestone!"
        is CelebrationEvent.Achievements -> if (event.items.size == 1) {
            "Achievement unlocked"
        } else {
            "${event.items.size} achievements unlocked"
        }
        null -> ""
    }
    val bannerSubtitle = when (val event = celebration) {
        is CelebrationEvent.Milestone -> "Keep up the steady study rhythm."
        is CelebrationEvent.Achievements -> event.items.joinToString(" · ") { it.definition.title }
        null -> ""
    }
    AchievementNotificationBanner(
        visible = celebration != null,
        title = bannerTitle,
        subtitle = bannerSubtitle,
        isMilestone = celebration is CelebrationEvent.Milestone,
        onDismiss = { viewModel.clearCelebration() },
        modifier = Modifier
            .align(Alignment.TopCenter)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    )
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
                            if (feedback.summary.foldersCreated > 0) {
                                append("\nCreated ${feedback.summary.foldersCreated} folder(s).")
                            }
                            if (feedback.summary.hintsImported > 0) {
                                append("\nSaved ${feedback.summary.hintsImported} card hint(s).")
                            }
                            if (feedback.summary.multiAnswerCardsImported > 0) {
                                append("\nSaved ${feedback.summary.multiAnswerCardsImported} multi-answer card(s).")
                            }
                            if (feedback.settingsApplied) {
                                append("\nApplied imported app settings.")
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
                    val message = when (feedback.scope) {
                        ExportScope.SETTINGS_ONLY -> "Saved your theme, goals, reminders, and study preferences."
                        ExportScope.DECKS_ONLY -> "Saved ${feedback.labelCount} deck(s) and ${feedback.cardCount} card(s) without study history."
                        ExportScope.DECKS_WITH_PROGRESS -> "Saved ${feedback.labelCount} deck(s) and ${feedback.cardCount} card(s) with progress."
                        ExportScope.ALL -> stringResource(
                            R.string.export_summary,
                            feedback.labelCount,
                            feedback.cardCount
                        ) + "\nIncludes app settings."
                    }
                    Text(message)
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
    androidx.compose.foundation.layout.Column {
        androidx.compose.material3.HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
            thickness = 0.8.dp
        )
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            tonalElevation = 0.dp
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
                    label = {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 0.25.sp,
                                fontWeight = if (selected) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Medium
                            ),
                            maxLines = 1
                        )
                    },
                    colors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.testTag(tab.testTag)
                )
            }
        }
    }
}

@Composable
private fun FlipdeckNavigationRail(
    tabs: List<HomeTab>,
    selectedTab: HomeTab,
    onSelectTab: (HomeTab) -> Unit
) {
    androidx.compose.foundation.layout.Row(modifier = Modifier.fillMaxHeight()) {
        NavigationRail(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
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
                    label = {
                        Text(
                            tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.25.sp),
                            maxLines = 1
                        )
                    },
                    colors = androidx.compose.material3.NavigationRailItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.testTag(tab.testTag)
                )
            }
        }
        androidx.compose.material3.VerticalDivider(
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
            thickness = 0.8.dp
        )
    }
}
