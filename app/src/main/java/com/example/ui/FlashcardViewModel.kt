package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AchievementEngine
import com.example.data.AchievementStatus
import com.example.data.AnalyticsEngine
import com.example.data.AnalyticsSnapshot
import com.example.data.AppSettings
import com.example.data.BackupJsonCodec
import com.example.data.BackupParseResult
import com.example.data.BackupPayload
import com.example.data.DeckAnalytics
import com.example.data.DuplicateImportMode
import com.example.data.Flashcard
import com.example.data.FlashcardRepository
import com.example.data.FlashcardWithLabel
import com.example.data.ImportSummary
import com.example.data.Label
import com.example.data.LabelWithStats
import com.example.data.OverallProgressStats
import com.example.data.ReviewRating
import com.example.data.SettingsRepository
import com.example.data.StreakCalculator
import com.example.data.StreakSummary
import com.example.data.StudySession
import com.example.data.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Defines which set of cards is being studied in the active session.
 */
sealed interface StudySource {
    data class LabelCards(val labelId: Long, val labelName: String) : StudySource
    data object DifficultCards : StudySource
    data object FavoriteCards : StudySource
    data object DueTodayCards : StudySource
    data object AllCards : StudySource
}

/**
 * Snapshot of the current tap-to-flip SM-2 study session with real timing & accuracy metrics.
 */
data class StudyUiState(
    val sessionId: Long? = null,
    val source: StudySource? = null,
    val title: String = "",
    val queue: List<Flashcard> = emptyList(),
    val totalCards: Int = 0,
    val completedCount: Int = 0,
    val totalReviews: Int = 0,
    val againCount: Int = 0,
    val hardCount: Int = 0,
    val goodCount: Int = 0,
    val easyCount: Int = 0,
    val uniqueCardIds: Set<Long> = emptySet(),
    val sessionStartedAt: Long = 0L,
    val cardShownAt: Long = 0L,
    val elapsedMs: Long = 0L,
    val isFlipped: Boolean = false,
    val isFinished: Boolean = false,
    val requeuedTick: Int = 0,
    val newlyUnlockedBadges: List<AchievementStatus> = emptyList(),
    val reachedMilestone: Int? = null
) {
    val currentCard: Flashcard? get() = queue.firstOrNull()
    val remainingCount: Int get() = queue.size
    val correctCount: Int get() = goodCount + easyCount
    val incorrectCount: Int get() = againCount + hardCount
    val accuracyPercent: Int?
        get() = if (totalReviews > 0) ((correctCount * 100f) / totalReviews).toInt() else null
}

sealed interface BackupFeedback {
    data class ImportSucceeded(val summary: ImportSummary) : BackupFeedback
    data class ExportSucceeded(val labelCount: Int, val cardCount: Int) : BackupFeedback
    data class Error(val message: String) : BackupFeedback
    data class Info(val message: String) : BackupFeedback
}

sealed interface CelebrationEvent {
    data class Milestone(val days: Int) : CelebrationEvent
    data class Achievements(val items: List<AchievementStatus>) : CelebrationEvent
}

sealed interface ImportTargetMode {
    data object MatchFromFile : ImportTargetMode
    data class ExistingDeck(val labelId: Long) : ImportTargetMode
    data class SingleNewDeck(val name: String) : ImportTargetMode
}

data class ImportPreviewState(
    val fileName: String,
    val payload: BackupPayload,
    val existingLabels: List<Label>,
    val existingFrontsByLabelId: Map<Long, Set<String>>,
    val labelIdByLowerName: Map<String, Long>
) {
    val totalCards: Int get() = payload.labels.sumOf { it.cards.size }
    val cardsWithHints: Int
        get() = payload.labels.sumOf { lbl -> lbl.cards.count { !it.hint.isNullOrBlank() } }

    fun countDuplicates(targetMode: ImportTargetMode): Int {
        val seenByTarget = mutableMapOf<String, MutableSet<String>>()
        var duplicates = 0
        for (incomingLabel in payload.labels) {
            val targetKey = when (targetMode) {
                is ImportTargetMode.MatchFromFile -> {
                    val existingId = labelIdByLowerName[incomingLabel.name.trim().lowercase()]
                    if (existingId != null) "id:$existingId" else "new:${incomingLabel.name.trim().lowercase()}"
                }
                is ImportTargetMode.ExistingDeck -> "id:${targetMode.labelId}"
                is ImportTargetMode.SingleNewDeck -> "new:${targetMode.name.trim().lowercase()}"
            }
            val knownSet = seenByTarget.getOrPut(targetKey) {
                when (targetMode) {
                    is ImportTargetMode.MatchFromFile -> {
                        val existingId = labelIdByLowerName[incomingLabel.name.trim().lowercase()]
                        existingId?.let { existingFrontsByLabelId[it]?.toMutableSet() } ?: mutableSetOf()
                    }
                    is ImportTargetMode.ExistingDeck -> {
                        existingFrontsByLabelId[targetMode.labelId]?.toMutableSet() ?: mutableSetOf()
                    }
                    is ImportTargetMode.SingleNewDeck -> {
                        val existingId = labelIdByLowerName[targetMode.name.trim().lowercase()]
                        existingId?.let { existingFrontsByLabelId[it]?.toMutableSet() } ?: mutableSetOf()
                    }
                }
            }
            for (card in incomingLabel.cards) {
                val frontKey = card.front.trim().lowercase()
                if (!knownSet.add(frontKey)) {
                    duplicates++
                }
            }
        }
        return duplicates
    }
}

/**
 * Shared ViewModel connecting all screens to Room, DataStore, real analytics,
 * streaks, achievements, onboarding, and home-screen widget sync callbacks.
 */
class FlashcardViewModel(
    private val repository: FlashcardRepository,
    private val settingsRepository: SettingsRepository,
    private val onDataChanged: () -> Unit = {}
) : ViewModel() {

    val labels: StateFlow<List<LabelWithStats>> = repository.labelsWithStats()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val allCardsWithLabels: StateFlow<List<FlashcardWithLabel>> = repository.allCardsWithLabels
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val favoriteCards: StateFlow<List<FlashcardWithLabel>> = repository.favoriteCardsWithLabels
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val difficultCards: StateFlow<List<FlashcardWithLabel>> = repository.difficultCardsWithLabels
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val settings: StateFlow<AppSettings> = settingsRepository.settings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AppSettings()
        )

    private val allReviewLogs = repository.allReviewLogs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val allStudySessions = repository.allStudySessions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val allAchievementUnlocks = repository.allAchievementUnlocks
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val overallProgress: StateFlow<OverallProgressStats> = combine(
        labels,
        favoriteCards,
        difficultCards
    ) { labelList, favorites, difficult ->
        OverallProgressStats(
            totalLabels = labelList.size,
            totalCards = labelList.sumOf { it.cardCount },
            newCount = labelList.sumOf { it.newCount },
            learningCount = labelList.sumOf { it.learningCount },
            knownCount = labelList.sumOf { it.knownCount },
            totalReviews = labelList.sumOf { it.totalReviews },
            lastReviewedAt = labelList.mapNotNull { it.lastReviewedAt }.maxOrNull(),
            dueTodayCount = labelList.sumOf { it.dueCount },
            favoriteCount = favorites.size,
            difficultCount = difficult.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = OverallProgressStats()
    )

    val streakSummary: StateFlow<StreakSummary> = combine(
        repository.dailyReviewCounts,
        settings
    ) { counts, currentSettings ->
        StreakCalculator.compute(
            counts = counts,
            graceDayEnabled = currentSettings.graceDayEnabled
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StreakCalculator.compute(emptyList())
    )

    val analytics: StateFlow<AnalyticsSnapshot> = combine(
        labels,
        allCardsWithLabels,
        allReviewLogs,
        allStudySessions,
        combine(streakSummary, settings) { s, cfg -> s to cfg.weeklyGoal }
    ) { labelList, cards, logs, sessions, (streak, weeklyGoal) ->
        AnalyticsEngine.compute(
            labels = labelList,
            allCards = cards,
            reviewLogs = logs,
            sessions = sessions,
            streak = streak,
            weeklyGoal = weeklyGoal
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AnalyticsSnapshot()
    )

    val achievements: StateFlow<List<AchievementStatus>> = combine(
        labels,
        overallProgress,
        streakSummary,
        combine(allReviewLogs, allStudySessions) { l, s -> l.size to s },
        allAchievementUnlocks
    ) { labelList, overall, streak, (logCount, sessions), unlocks ->
        AchievementEngine.evaluate(
            labels = labelList,
            overall = overall,
            streak = streak,
            reviewLogsCount = logCount,
            sessions = sessions,
            existingUnlocks = unlocks
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AchievementEngine.evaluate(
            emptyList(),
            OverallProgressStats(),
            StreakSummary(),
            0,
            emptyList(),
            emptyList()
        )
    )

    private val _studyState = MutableStateFlow(StudyUiState())
    val studyState: StateFlow<StudyUiState> = _studyState.asStateFlow()

    private val _feedback = MutableStateFlow<BackupFeedback?>(null)
    val feedback: StateFlow<BackupFeedback?> = _feedback.asStateFlow()

    private val _celebration = MutableStateFlow<CelebrationEvent?>(null)
    val celebration: StateFlow<CelebrationEvent?> = _celebration.asStateFlow()

    private val _importPreview = MutableStateFlow<ImportPreviewState?>(null)
    val importPreview: StateFlow<ImportPreviewState?> = _importPreview.asStateFlow()

    init {
        // Persist newly unlocked achievements automatically whenever stats cross a threshold
        viewModelScope.launch {
            var seededExisting = false
            combine(achievements, repository.allAchievementUnlocks) { evaluated, saved ->
                val savedIds = saved.map { it.achievementId }.toSet()
                evaluated.filter { it.isUnlocked && it.definition.id !in savedIds }
            }.collect { newlyUnlocked ->
                if (newlyUnlocked.isNotEmpty()) {
                    repository.unlockAchievements(newlyUnlocked.map { it.definition.id })
                    if (!seededExisting && _studyState.value.source == null) {
                        // Silently persist pre-existing achievements unlocked on first cold-start sync
                        repository.markAchievementsCelebrated(newlyUnlocked.map { it.definition.id })
                    } else if (!_studyState.value.isFinished && _studyState.value.source == null) {
                        _celebration.value = CelebrationEvent.Achievements(newlyUnlocked)
                    } else {
                        _studyState.update { state ->
                            val existing = state.newlyUnlockedBadges.map { it.definition.id }.toSet()
                            state.copy(
                                newlyUnlockedBadges = state.newlyUnlockedBadges +
                                    newlyUnlocked.filter { it.definition.id !in existing }
                            )
                        }
                    }
                }
                seededExisting = true
            }
        }
    }

    fun labelById(labelId: Long): Flow<Label?> = repository.getLabelById(labelId)

    fun cardsForLabel(labelId: Long): Flow<List<Flashcard>> = repository.getCardsForLabel(labelId)

    fun deckAnalyticsFor(labelId: Long): Flow<DeckAnalytics?> = combine(
        repository.getLabelById(labelId),
        repository.getCardsForLabel(labelId),
        repository.reviewLogsForLabel(labelId)
    ) { label, cards, logs ->
        if (label == null) null else AnalyticsEngine.computeDeckAnalytics(label, cards, logs)
    }

    fun clearFeedback() {
        _feedback.value = null
    }

    fun clearCelebration() {
        val current = _celebration.value
        _celebration.value = null
        viewModelScope.launch {
            when (current) {
                is CelebrationEvent.Milestone -> {
                    settingsRepository.setLastCelebratedMilestone(current.days)
                }
                is CelebrationEvent.Achievements -> {
                    repository.markAchievementsCelebrated(current.items.map { it.definition.id })
                }
                null -> Unit
            }
        }
    }

    fun showError(message: String) {
        _feedback.value = BackupFeedback.Error(message)
    }

    fun showInfo(message: String) {
        _feedback.value = BackupFeedback.Info(message)
    }

    // Onboarding
    fun completeOnboarding() {
        viewModelScope.launch {
            settingsRepository.setOnboardingCompleted(true)
        }
    }

    // Label / Deck CRUD
    fun createLabel(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.createLabel(name)
            onDataChanged()
        }
    }

    fun renameLabel(label: Label, newName: String) {
        if (newName.isBlank()) return
        viewModelScope.launch {
            repository.renameLabel(label, newName)
            onDataChanged()
        }
    }

    fun deleteLabel(label: Label) {
        viewModelScope.launch {
            repository.deleteLabel(label)
            onDataChanged()
        }
    }

    // Card CRUD
    fun addCard(labelId: Long, front: String, back: String, hint: String? = null) {
        if (front.isBlank() || back.isBlank()) return
        viewModelScope.launch {
            repository.addCard(labelId, front, back, hint)
            onDataChanged()
        }
    }

    fun updateCard(card: Flashcard, front: String, back: String, hint: String? = card.hint) {
        if (front.isBlank() || back.isBlank()) return
        viewModelScope.launch {
            repository.updateCard(card, front, back, hint)
            onDataChanged()
        }
    }

    fun deleteCard(card: Flashcard) {
        viewModelScope.launch {
            repository.deleteCard(card)
            onDataChanged()
        }
    }

    fun toggleFavorite(card: Flashcard) {
        _studyState.update { state ->
            state.copy(
                queue = state.queue.map {
                    if (it.id == card.id) it.copy(isFavorite = !card.isFavorite) else it
                }
            )
        }
        viewModelScope.launch {
            repository.toggleFavorite(card)
        }
    }

    // Settings updates
    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    fun setShuffleEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setShuffleEnabled(enabled) }
    }

    fun setCardsPerSession(count: Int) {
        viewModelScope.launch { settingsRepository.setCardsPerSession(count) }
    }

    fun setDailyGoal(goal: Int) {
        viewModelScope.launch { settingsRepository.setDailyGoal(goal) }
    }

    fun setWeeklyGoal(goal: Int) {
        viewModelScope.launch { settingsRepository.setWeeklyGoal(goal) }
    }

    fun setGraceDayEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setGraceDayEnabled(enabled) }
    }

    fun setRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setRemindersEnabled(enabled) }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch { settingsRepository.setReminderTime(hour, minute) }
    }

    fun reopenOnboarding() {
        viewModelScope.launch { settingsRepository.setOnboardingCompleted(false) }
    }

    // Feature Management & Home Customization
    fun setHintsEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setHintsEnabled(enabled) }
    }

    fun setSpacedRepetitionEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setSpacedRepetitionEnabled(enabled) }
    }

    fun setStreaksEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setStreaksEnabled(enabled) }
    }

    fun setAchievementsEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setAchievementsEnabled(enabled) }
    }

    fun setInsightsEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setInsightsEnabled(enabled) }
    }

    fun setShowStudyTab(visible: Boolean) {
        viewModelScope.launch { settingsRepository.setShowStudyTab(visible) }
    }

    fun setShowAnalyticsTab(visible: Boolean) {
        viewModelScope.launch { settingsRepository.setShowAnalyticsTab(visible) }
    }

    fun setHomeShowStreak(visible: Boolean) {
        viewModelScope.launch { settingsRepository.setHomeShowStreak(visible) }
    }

    fun setHomeShowContinueCard(visible: Boolean) {
        viewModelScope.launch { settingsRepository.setHomeShowContinueCard(visible) }
    }

    fun setHomeShowTodayActivity(visible: Boolean) {
        viewModelScope.launch { settingsRepository.setHomeShowTodayActivity(visible) }
    }

    fun setHomeShowRecentDecks(visible: Boolean) {
        viewModelScope.launch { settingsRepository.setHomeShowRecentDecks(visible) }
    }

    fun setHomeShowSmartShortcuts(visible: Boolean) {
        viewModelScope.launch { settingsRepository.setHomeShowSmartShortcuts(visible) }
    }

    fun setHomeShowAttentionDecks(visible: Boolean) {
        viewModelScope.launch { settingsRepository.setHomeShowAttentionDecks(visible) }
    }

    // Progress resets
    fun resetProgressForLabel(labelId: Long) {
        viewModelScope.launch {
            repository.resetProgressForLabel(labelId)
            onDataChanged()
            _feedback.value = BackupFeedback.Info("Progress reset for this deck.")
        }
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
            settingsRepository.setLastCelebratedMilestone(0)
            onDataChanged()
            _feedback.value = BackupFeedback.Info("All study progress and analytics have been reset.")
        }
    }

    fun deleteAllData() {
        viewModelScope.launch {
            repository.deleteAllData()
            settingsRepository.setLastCelebratedMilestone(0)
            settingsRepository.setLastStudiedLabelId(-1L)
            _studyState.value = StudyUiState()
            onDataChanged()
            _feedback.value = BackupFeedback.Info("All decks, cards, and history have been deleted.")
        }
    }

    // Study session starters
    fun startStudySession(source: StudySource, customTitle: String? = null) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val currentSettings = settings.value
            val rawCards = when (source) {
                is StudySource.LabelCards -> {
                    val cards = repository.getCardsForLabelOnce(source.labelId)
                    val due = cards.filter { it.isDue(now) }
                    val upcoming = cards.filterNot { it.isDue(now) }
                    val orderedDue = if (currentSettings.shuffleEnabled) due.shuffled() else due
                    val orderedUpcoming = if (currentSettings.shuffleEnabled) {
                        upcoming.shuffled()
                    } else {
                        upcoming.sortedBy { it.nextReviewAt }
                    }
                    orderedDue + orderedUpcoming
                }

                is StudySource.DifficultCards -> repository.getDifficultCardsOnce()

                is StudySource.FavoriteCards -> {
                    val favs = repository.getFavoriteCardsOnce()
                    if (currentSettings.shuffleEnabled) favs.shuffled() else favs
                }

                is StudySource.DueTodayCards -> {
                    val due = repository.getAllCardsOnce().filter { it.isDue(now) }
                    if (currentSettings.shuffleEnabled) due.shuffled() else due.sortedBy { it.nextReviewAt }
                }

                is StudySource.AllCards -> {
                    val all = repository.getAllCardsOnce()
                    val due = all.filter { it.isDue(now) }
                    val upcoming = all.filterNot { it.isDue(now) }
                    if (currentSettings.shuffleEnabled) due.shuffled() + upcoming.shuffled()
                    else due.sortedBy { it.nextReviewAt } + upcoming.sortedBy { it.nextReviewAt }
                }
            }

            val limit = currentSettings.cardsPerSession
            val sessionCards = if (limit > 0) rawCards.take(limit) else rawCards

            val title = customTitle ?: when (source) {
                is StudySource.LabelCards -> source.labelName
                is StudySource.DifficultCards -> "Difficult cards"
                is StudySource.FavoriteCards -> "Favorites"
                is StudySource.DueTodayCards -> "Due today"
                is StudySource.AllCards -> "All decks"
            }

            val sourceType = when (source) {
                is StudySource.LabelCards -> "label"
                is StudySource.DifficultCards -> "difficult"
                is StudySource.FavoriteCards -> "favorites"
                is StudySource.DueTodayCards -> "due_today"
                is StudySource.AllCards -> "all"
            }
            val labelId = (source as? StudySource.LabelCards)?.labelId

            if (labelId != null) {
                settingsRepository.setLastStudiedLabelId(labelId)
            }

            val sessionId = if (sessionCards.isNotEmpty()) {
                repository.startSessionRecord(
                    sourceType = sourceType,
                    labelId = labelId,
                    title = title,
                    totalCards = sessionCards.size,
                    startedAt = now
                )
            } else {
                null
            }

            _studyState.value = StudyUiState(
                sessionId = sessionId,
                source = source,
                title = title,
                queue = sessionCards,
                totalCards = sessionCards.size,
                completedCount = 0,
                totalReviews = 0,
                againCount = 0,
                hardCount = 0,
                goodCount = 0,
                easyCount = 0,
                uniqueCardIds = emptySet(),
                sessionStartedAt = now,
                cardShownAt = now,
                elapsedMs = 0L,
                isFlipped = false,
                isFinished = sessionCards.isEmpty(),
                requeuedTick = 0,
                newlyUnlockedBadges = emptyList(),
                reachedMilestone = null
            )
        }
    }

    fun flipCard() {
        _studyState.update { state ->
            if (state.currentCard == null || state.isFinished) state
            else state.copy(isFlipped = !state.isFlipped)
        }
    }

    /**
     * Grades the current card using SM-2 spaced repetition (Again / Hard / Good / Easy),
     * records exact time spent on this card, updates the persistent [StudySession],
     * and checks for newly reached streak milestones.
     */
    fun rateCurrentCard(rating: ReviewRating) {
        val snapshot = _studyState.value
        val current = snapshot.currentCard ?: return
        val now = System.currentTimeMillis()
        val cardDurationMs = (now - snapshot.cardShownAt).coerceIn(500L, 5L * 60L * 1_000L)
        val requeue = rating == ReviewRating.AGAIN

        val nextQueue = if (requeue) snapshot.queue.drop(1) + current else snapshot.queue.drop(1)
        val nextCompleted = if (requeue) snapshot.completedCount else snapshot.completedCount + 1
        val nextReviews = snapshot.totalReviews + 1
        val nextAgain = snapshot.againCount + if (rating == ReviewRating.AGAIN) 1 else 0
        val nextHard = snapshot.hardCount + if (rating == ReviewRating.HARD) 1 else 0
        val nextGood = snapshot.goodCount + if (rating == ReviewRating.GOOD) 1 else 0
        val nextEasy = snapshot.easyCount + if (rating == ReviewRating.EASY) 1 else 0
        val nextUnique = snapshot.uniqueCardIds + current.id
        val nextElapsed = (now - snapshot.sessionStartedAt).coerceAtLeast(cardDurationMs)
        val finished = nextQueue.isEmpty()

        _studyState.value = snapshot.copy(
            queue = nextQueue,
            completedCount = nextCompleted,
            totalReviews = nextReviews,
            againCount = nextAgain,
            hardCount = nextHard,
            goodCount = nextGood,
            easyCount = nextEasy,
            uniqueCardIds = nextUnique,
            cardShownAt = now,
            elapsedMs = nextElapsed,
            isFlipped = false,
            isFinished = finished,
            requeuedTick = if (requeue) snapshot.requeuedTick + 1 else snapshot.requeuedTick
        )

        viewModelScope.launch {
            repository.recordSpacedReview(
                cardId = current.id,
                rating = rating,
                durationMs = cardDurationMs,
                sessionId = snapshot.sessionId,
                nowMillis = now
            )

            snapshot.sessionId?.let { sId ->
                val sourceType = when (snapshot.source) {
                    is StudySource.LabelCards -> "label"
                    is StudySource.DifficultCards -> "difficult"
                    is StudySource.FavoriteCards -> "favorites"
                    is StudySource.DueTodayCards -> "due_today"
                    is StudySource.AllCards -> "all"
                    null -> "label"
                }
                repository.updateSessionRecord(
                    StudySession(
                        id = sId,
                        sourceType = sourceType,
                        labelId = (snapshot.source as? StudySource.LabelCards)?.labelId,
                        title = snapshot.title,
                        startedAt = snapshot.sessionStartedAt,
                        endedAt = now,
                        durationMs = nextElapsed,
                        totalCards = snapshot.totalCards,
                        cardsCompleted = nextCompleted,
                        totalReviews = nextReviews,
                        uniqueCardsReviewed = nextUnique.size,
                        correctCount = nextGood + nextEasy,
                        incorrectCount = nextAgain + nextHard,
                        againCount = nextAgain,
                        hardCount = nextHard,
                        goodCount = nextGood,
                        easyCount = nextEasy,
                        isCompleted = finished
                    )
                )
            }

            if (finished) {
                val updatedCounts = repository.getDailyReviewCountsOnce()
                val updatedStreak = StreakCalculator.compute(
                    counts = updatedCounts,
                    nowMillis = now,
                    graceDayEnabled = settings.value.graceDayEnabled
                )
                val milestone = StreakCalculator.highestMilestoneReached(updatedStreak.currentStreak)
                if (milestone != null && milestone > settings.value.lastCelebratedMilestone) {
                    _studyState.update { it.copy(reachedMilestone = milestone) }
                    settingsRepository.setLastCelebratedMilestone(milestone)
                }
            }

            onDataChanged()
        }
    }

    fun exitStudySession() {
        val snapshot = _studyState.value
        val sId = snapshot.sessionId
        if (sId != null && !snapshot.isFinished && snapshot.totalReviews > 0) {
            val now = System.currentTimeMillis()
            val elapsed = (now - snapshot.sessionStartedAt).coerceAtLeast(snapshot.elapsedMs)
            viewModelScope.launch {
                val sourceType = when (snapshot.source) {
                    is StudySource.LabelCards -> "label"
                    is StudySource.DifficultCards -> "difficult"
                    is StudySource.FavoriteCards -> "favorites"
                    is StudySource.DueTodayCards -> "due_today"
                    is StudySource.AllCards -> "all"
                    null -> "label"
                }
                repository.updateSessionRecord(
                    StudySession(
                        id = sId,
                        sourceType = sourceType,
                        labelId = (snapshot.source as? StudySource.LabelCards)?.labelId,
                        title = snapshot.title,
                        startedAt = snapshot.sessionStartedAt,
                        endedAt = now,
                        durationMs = elapsed,
                        totalCards = snapshot.totalCards,
                        cardsCompleted = snapshot.completedCount,
                        totalReviews = snapshot.totalReviews,
                        uniqueCardsReviewed = snapshot.uniqueCardIds.size,
                        correctCount = snapshot.correctCount,
                        incorrectCount = snapshot.incorrectCount,
                        againCount = snapshot.againCount,
                        hardCount = snapshot.hardCount,
                        goodCount = snapshot.goodCount,
                        easyCount = snapshot.easyCount,
                        isCompleted = false
                    )
                )
            }
        }
    }

    fun restartStudySession() {
        val source = _studyState.value.source ?: return
        val title = _studyState.value.title
        startStudySession(source, title)
    }

    // Backup import / export
    suspend fun buildExportJson(): String = repository.exportBackupJson()

    fun onExportFinished(labelCount: Int, cardCount: Int) {
        _feedback.value = BackupFeedback.ExportSucceeded(
            labelCount = labelCount,
            cardCount = cardCount
        )
    }

    fun prepareImportPreview(rawJson: String, fileName: String) {
        when (val result = BackupJsonCodec.parse(rawJson)) {
            is BackupParseResult.Error -> {
                _feedback.value = BackupFeedback.Error(result.message)
            }

            is BackupParseResult.Success -> {
                viewModelScope.launch {
                    val existingLabels = repository.getAllLabelsOnce()
                    val allCards = repository.getAllCardsOnce()
                    val frontsByLabel = allCards
                        .groupBy { it.labelId }
                        .mapValues { (_, cards) -> cards.map { it.front.trim().lowercase() }.toSet() }
                    val idByLower = existingLabels.associate { it.name.trim().lowercase() to it.id }

                    _importPreview.value = ImportPreviewState(
                        fileName = fileName,
                        payload = result.payload,
                        existingLabels = existingLabels,
                        existingFrontsByLabelId = frontsByLabel,
                        labelIdByLowerName = idByLower
                    )
                }
            }
        }
    }

    fun dismissImportPreview() {
        _importPreview.value = null
    }

    fun confirmImportPreview(
        targetMode: ImportTargetMode,
        duplicateMode: DuplicateImportMode
    ) {
        val preview = _importPreview.value ?: return
        _importPreview.value = null
        viewModelScope.launch {
            try {
                val summary = when (targetMode) {
                    is ImportTargetMode.MatchFromFile -> repository.importBackup(
                        payload = preview.payload,
                        duplicateMode = duplicateMode
                    )
                    is ImportTargetMode.ExistingDeck -> repository.importBackup(
                        payload = preview.payload,
                        targetExistingLabelId = targetMode.labelId,
                        duplicateMode = duplicateMode
                    )
                    is ImportTargetMode.SingleNewDeck -> repository.importBackup(
                        payload = preview.payload,
                        targetNewDeckName = targetMode.name,
                        duplicateMode = duplicateMode
                    )
                }
                onDataChanged()
                _feedback.value = BackupFeedback.ImportSucceeded(summary)
            } catch (e: Exception) {
                _feedback.value = BackupFeedback.Error(
                    e.message ?: "Failed to save imported flashcards."
                )
            }
        }
    }

    fun importBackupJson(rawJson: String) {
        prepareImportPreview(rawJson, "Selected JSON file")
    }

    class Factory(
        private val repository: FlashcardRepository,
        private val settingsRepository: SettingsRepository,
        private val onDataChanged: () -> Unit = {}
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(FlashcardViewModel::class.java)) {
                return FlashcardViewModel(repository, settingsRepository, onDataChanged) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
