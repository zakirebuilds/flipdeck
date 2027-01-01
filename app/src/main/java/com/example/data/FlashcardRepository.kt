package com.example.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow

/**
 * Repository sitting between [FlashcardDao] and the ViewModel/Widgets.
 */
class FlashcardRepository(
    private val database: AppDatabase,
    private val dao: FlashcardDao = database.flashcardDao()
) {

    fun labelsWithStats(nowMillis: Long = System.currentTimeMillis()): Flow<List<LabelWithStats>> {
        return dao.getLabelsWithStats(nowMillis)
    }

    val allCardsWithLabels: Flow<List<FlashcardWithLabel>> = dao.getAllCardsWithLabels()

    val favoriteCardsWithLabels: Flow<List<FlashcardWithLabel>> = dao.getFavoriteCardsWithLabels()

    val difficultCardsWithLabels: Flow<List<FlashcardWithLabel>> = dao.getDifficultCardsWithLabels()

    val dailyReviewCounts: Flow<List<DailyReviewCount>> = dao.getDailyReviewCounts()

    val allReviewLogs: Flow<List<ReviewLog>> = dao.getAllReviewLogs()

    val allStudySessions: Flow<List<StudySession>> = dao.getAllStudySessions()

    val allAchievementUnlocks: Flow<List<AchievementUnlock>> = dao.getAllAchievementUnlocks()

    fun reviewLogsForLabel(labelId: Long): Flow<List<ReviewLog>> = dao.getReviewLogsForLabel(labelId)

    fun reviewCountForDay(dayKey: String): Flow<Int> = dao.getReviewCountForDay(dayKey)

    fun getLabelById(labelId: Long): Flow<Label?> = dao.getLabelById(labelId)

    fun getCardsForLabel(labelId: Long): Flow<List<Flashcard>> = dao.getCardsForLabel(labelId)

    suspend fun getCardsForLabelOnce(labelId: Long): List<Flashcard> = dao.getCardsForLabelOnce(labelId)

    suspend fun getAllLabelsOnce(): List<Label> = dao.getAllLabelsOnce()

    suspend fun getAllCardsOnce(): List<Flashcard> = dao.getAllCardsOnce()

    suspend fun getDifficultCardsOnce(): List<Flashcard> = dao.getDifficultCardsOnce()

    suspend fun getFavoriteCardsOnce(): List<Flashcard> = dao.getFavoriteCardsOnce()

    suspend fun countDueCardsOnce(nowMillis: Long = System.currentTimeMillis()): Int {
        return dao.countDueCardsOnce(nowMillis)
    }

    suspend fun getDailyReviewCountsOnce(): List<DailyReviewCount> = dao.getDailyReviewCountsOnce()

    fun getFoldersForLabel(labelId: Long): Flow<List<Folder>> = dao.getFoldersForLabel(labelId)

    suspend fun getFoldersForLabelOnce(labelId: Long): List<Folder> = dao.getFoldersForLabelOnce(labelId)

    suspend fun getCardsForFolderRecursiveOnce(labelId: Long, folderId: Long): List<Flashcard> {
        val allFolders = dao.getFoldersForLabelOnce(labelId)
        val folderIds = collectDescendantFolderIds(folderId, allFolders)
        return dao.getCardsByFolderIdsOnce(folderIds)
    }

    suspend fun createLabel(
        name: String,
        colorKey: String = LabelStyleDefaults.DEFAULT_COLOR_KEY,
        iconKey: String = LabelStyleDefaults.DEFAULT_ICON_KEY
    ): Long {
        return dao.insertLabel(
            Label(
                name = name.trim(),
                colorKey = LabelStyleDefaults.normalizeColorKey(colorKey),
                iconKey = LabelStyleDefaults.normalizeIconKey(iconKey)
            )
        )
    }

    suspend fun updateLabel(
        label: Label,
        name: String,
        colorKey: String = label.colorKey,
        iconKey: String = label.iconKey
    ) {
        dao.updateLabel(
            label.copy(
                name = name.trim(),
                colorKey = LabelStyleDefaults.normalizeColorKey(colorKey),
                iconKey = LabelStyleDefaults.normalizeIconKey(iconKey)
            )
        )
    }

    suspend fun renameLabel(label: Label, newName: String) {
        dao.updateLabel(label.copy(name = newName.trim()))
    }

    suspend fun deleteLabel(label: Label) {
        dao.deleteLabel(label)
    }

    suspend fun createFolder(
        labelId: Long,
        parentFolderId: Long?,
        name: String
    ): Long {
        return dao.insertFolder(
            Folder(
                labelId = labelId,
                parentFolderId = parentFolderId,
                name = name.trim()
            )
        )
    }

    suspend fun renameFolder(folder: Folder, newName: String) {
        dao.updateFolder(folder.copy(name = newName.trim()))
    }

    suspend fun deleteFolder(folder: Folder) {
        database.withTransaction {
            val allFolders = dao.getFoldersForLabelOnce(folder.labelId)
            val idsToDelete = collectDescendantFolderIds(folder.id, allFolders)
            val cardIds = dao.getCardIdsByFolderIds(idsToDelete)
            if (cardIds.isNotEmpty()) {
                dao.deleteReviewLogsByCardIds(cardIds)
            }
            dao.deleteCardsByFolderIds(idsToDelete)
            dao.deleteFolder(folder)
        }
    }

    private fun collectDescendantFolderIds(rootFolderId: Long, allFolders: List<Folder>): List<Long> {
        val childrenMap = allFolders.groupBy { it.parentFolderId }
        val result = mutableListOf<Long>()
        val queue = ArrayDeque<Long>()
        val visited = mutableSetOf<Long>()
        queue.add(rootFolderId)
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            if (!visited.add(current)) continue
            result.add(current)
            for (child in childrenMap[current].orEmpty()) {
                queue.add(child.id)
            }
        }
        return result
    }

    suspend fun addCard(
        labelId: Long,
        front: String,
        back: String,
        hint: String? = null,
        answers: List<String> = emptyList(),
        folderId: Long? = null
    ): Long {
        val cleanHint = hint?.trim()?.takeIf { it.isNotEmpty() }
        val normalizedAnswers = Flashcard.normalizeAnswers(answers)
        val answersJson = Flashcard.encodeAnswersJson(normalizedAnswers)
        val storedBack = if (normalizedAnswers.size > 1) {
            normalizedAnswers.joinToString("\n")
        } else {
            normalizedAnswers.firstOrNull() ?: back.trim()
        }
        return dao.insertCard(
            Flashcard(
                labelId = labelId,
                front = front.trim(),
                back = storedBack,
                hint = cleanHint,
                answersJson = answersJson,
                folderId = folderId
            )
        )
    }

    suspend fun updateCard(
        card: Flashcard,
        front: String,
        back: String,
        hint: String? = card.hint,
        answers: List<String>? = null
    ) {
        val cleanHint = hint?.trim()?.takeIf { it.isNotEmpty() }
        val updatedBack: String
        val updatedAnswersJson: String?
        if (answers != null) {
            val normalizedAnswers = Flashcard.normalizeAnswers(answers)
            updatedAnswersJson = Flashcard.encodeAnswersJson(normalizedAnswers)
            updatedBack = if (normalizedAnswers.size > 1) {
                normalizedAnswers.joinToString("\n")
            } else {
                normalizedAnswers.firstOrNull() ?: back.trim()
            }
        } else {
            updatedBack = back.trim()
            updatedAnswersJson = card.answersJson
        }
        dao.updateCard(
            card.copy(
                front = front.trim(),
                back = updatedBack,
                hint = cleanHint,
                answersJson = updatedAnswersJson
            )
        )
    }

    suspend fun deleteCard(card: Flashcard) {
        dao.deleteCard(card)
    }

    suspend fun toggleFavorite(card: Flashcard) {
        dao.setCardFavorite(card.id, !card.isFavorite)
    }

    /**
     * Applies SM-2 spaced repetition scheduling and records a detailed [ReviewLog] atomically.
     */
    suspend fun recordSpacedReview(
        cardId: Long,
        rating: ReviewRating,
        durationMs: Long = 0L,
        sessionId: Long? = null,
        nowMillis: Long = System.currentTimeMillis()
    ): ScheduleResult? {
        return database.withTransaction {
            val latest = dao.getCardByIdOnce(cardId) ?: return@withTransaction null
            val result = SpacedRepetition.schedule(latest, rating, nowMillis)
            dao.updateCardSchedule(
                cardId = latest.id,
                status = result.status.value,
                reviewedAt = nowMillis,
                easeFactor = result.easeFactor,
                intervalDays = result.intervalDays,
                repetitions = result.repetitions,
                nextReviewAt = result.nextReviewAt,
                lapseCount = result.lapseCount
            )
            dao.insertReviewLog(
                ReviewLog(
                    cardId = latest.id,
                    labelId = latest.labelId,
                    rating = rating.value,
                    reviewedAt = nowMillis,
                    dayKey = SpacedRepetition.dayKeyFor(nowMillis),
                    durationMs = durationMs.coerceIn(0L, 5L * 60L * 1_000L),
                    sessionId = sessionId,
                    wasCorrect = rating == ReviewRating.GOOD || rating == ReviewRating.EASY
                )
            )
            result
        }
    }

    // Study session persistence
    suspend fun startSessionRecord(
        sourceType: String,
        labelId: Long?,
        title: String,
        totalCards: Int,
        startedAt: Long = System.currentTimeMillis()
    ): Long {
        return dao.insertStudySession(
            StudySession(
                sourceType = sourceType,
                labelId = labelId,
                title = title,
                startedAt = startedAt,
                endedAt = startedAt,
                durationMs = 0L,
                totalCards = totalCards,
                cardsCompleted = 0,
                totalReviews = 0,
                uniqueCardsReviewed = 0,
                correctCount = 0,
                incorrectCount = 0,
                againCount = 0,
                hardCount = 0,
                goodCount = 0,
                easyCount = 0,
                isCompleted = false
            )
        )
    }

    suspend fun updateSessionRecord(session: StudySession) {
        dao.updateStudySession(session)
    }

    // Achievement persistence
    suspend fun unlockAchievements(ids: List<String>, nowMillis: Long = System.currentTimeMillis()) {
        database.withTransaction {
            for (id in ids) {
                dao.insertAchievementUnlock(
                    AchievementUnlock(
                        achievementId = id,
                        unlockedAt = nowMillis,
                        celebrated = false
                    )
                )
            }
        }
    }

    suspend fun markAchievementsCelebrated(ids: List<String>) {
        if (ids.isEmpty()) return
        dao.markAchievementsCelebrated(ids)
    }

    suspend fun resetProgressForLabel(labelId: Long) {
        database.withTransaction {
            dao.resetProgressForLabel(labelId)
            dao.deleteReviewLogsForLabel(labelId)
            dao.deleteStudySessionsForLabel(labelId)
        }
    }

    suspend fun resetAllProgress() {
        database.withTransaction {
            dao.resetAllProgress()
            dao.deleteAllReviewLogs()
            dao.deleteAllStudySessions()
            dao.deleteAllAchievementUnlocks()
        }
    }

    suspend fun deleteAllData() {
        database.withTransaction {
            dao.deleteAllCards()
            dao.deleteAllFolders()
            dao.deleteAllLabels()
            dao.deleteAllReviewLogs()
            dao.deleteAllStudySessions()
            dao.deleteAllAchievementUnlocks()
        }
    }

    suspend fun exportBackupJson(
        scope: ExportScope = ExportScope.ALL,
        currentSettings: AppSettings? = null
    ): String {
        val includeLabels = scope != ExportScope.SETTINGS_ONLY
        val includeProgress = scope == ExportScope.ALL || scope == ExportScope.DECKS_WITH_PROGRESS
        val backupSettings = if (scope == ExportScope.ALL || scope == ExportScope.SETTINGS_ONLY) {
            currentSettings?.let { BackupSettings.fromAppSettings(it) }
        } else {
            null
        }
        val labels = if (includeLabels) dao.getAllLabelsOnce() else emptyList()
        val allCards = if (includeLabels) dao.getAllCardsOnce().groupBy { it.labelId } else emptyMap()
        val allFolders = if (includeLabels) dao.getAllFoldersOnce() else emptyList()
        val payload = labels.map { label ->
            label to (allCards[label.id].orEmpty())
        }
        return BackupJsonCodec.encode(
            labelsWithCards = payload,
            allFolders = allFolders,
            includeLabels = includeLabels,
            includeProgress = includeProgress,
            settings = backupSettings
        )
    }

    suspend fun importBackup(
        payload: BackupPayload,
        targetExistingLabelId: Long? = null,
        targetNewDeckName: String? = null,
        duplicateMode: DuplicateImportMode = DuplicateImportMode.SKIP
    ): ImportSummary {
        return database.withTransaction {
            var labelsCreated = 0
            var foldersCreated = 0
            var cardsImported = 0
            var duplicatesSkipped = 0
            var hintsImported = 0
            var multiAnswerCardsImported = 0

            val labelCache = mutableMapOf<String, Long>()
            val existingFrontsCache = mutableMapOf<Long, MutableSet<Pair<Long?, String>>>()

            for (existing in dao.getAllLabelsOnce()) {
                labelCache[existing.name.trim().lowercase()] = existing.id
            }

            suspend fun resolveOrCreateLabel(
                name: String,
                colorKey: String? = null,
                iconKey: String? = null
            ): Long {
                val normalized = name.trim()
                val key = normalized.lowercase()
                return labelCache[key] ?: run {
                    val existing = dao.findLabelByName(normalized)
                    if (existing != null) {
                        labelCache[key] = existing.id
                        existing.id
                    } else {
                        val newId = dao.insertLabel(
                            Label(
                                name = normalized,
                                colorKey = LabelStyleDefaults.normalizeColorKey(colorKey),
                                iconKey = LabelStyleDefaults.normalizeIconKey(iconKey)
                            )
                        )
                        labelCache[key] = newId
                        labelsCreated++
                        newId
                    }
                }
            }

            suspend fun resolveOrCreateFolder(
                labelId: Long,
                parentFolderId: Long?,
                name: String
            ): Long {
                val normalized = name.trim()
                val existing = dao.findFolderByName(labelId, parentFolderId, normalized)
                if (existing != null) return existing.id
                val created = dao.insertFolder(
                    Folder(
                        labelId = labelId,
                        parentFolderId = parentFolderId,
                        name = normalized
                    )
                )
                foldersCreated++
                return created
            }

            suspend fun importCards(
                labelId: Long,
                folderId: Long?,
                cards: List<BackupCard>,
                knownFronts: MutableSet<Pair<Long?, String>>
            ) {
                for (incomingCard in cards) {
                    val trimmedFront = incomingCard.front.trim()
                    val frontKey = folderId to trimmedFront.lowercase()
                    if (duplicateMode == DuplicateImportMode.SKIP && frontKey in knownFronts) {
                        duplicatesSkipped++
                        continue
                    }

                    val cleanHint = incomingCard.hint?.trim()?.takeIf { it.isNotEmpty() }
                    val answersJson = Flashcard.encodeAnswersJson(incomingCard.answers)
                    dao.insertCard(
                        Flashcard(
                            labelId = labelId,
                            front = trimmedFront,
                            back = incomingCard.back.trim(),
                            status = incomingCard.status.value,
                            reviewCount = incomingCard.reviewCount,
                            lastReviewedAt = incomingCard.lastReviewedAt,
                            easeFactor = incomingCard.easeFactor,
                            intervalDays = incomingCard.intervalDays,
                            repetitions = incomingCard.repetitions,
                            nextReviewAt = incomingCard.nextReviewAt,
                            lapseCount = incomingCard.lapseCount,
                            isFavorite = incomingCard.isFavorite,
                            hint = cleanHint,
                            answersJson = answersJson,
                            folderId = folderId
                        )
                    )
                    knownFronts.add(frontKey)
                    cardsImported++
                    if (cleanHint != null) hintsImported++
                    if (answersJson != null) multiAnswerCardsImported++
                }
            }

            suspend fun importFoldersRecursive(
                labelId: Long,
                parentFolderId: Long?,
                folders: List<BackupFolder>,
                knownFronts: MutableSet<Pair<Long?, String>>
            ) {
                for (incomingFolder in folders) {
                    val folderId = resolveOrCreateFolder(labelId, parentFolderId, incomingFolder.name)
                    importCards(labelId, folderId, incomingFolder.cards, knownFronts)
                    if (incomingFolder.folders.isNotEmpty()) {
                        importFoldersRecursive(labelId, folderId, incomingFolder.folders, knownFronts)
                    }
                }
            }

            val overrideLabelId: Long? = when {
                targetExistingLabelId != null && targetExistingLabelId > 0L -> targetExistingLabelId
                !targetNewDeckName.isNullOrBlank() -> resolveOrCreateLabel(targetNewDeckName)
                else -> null
            }

            for (incomingLabel in payload.labels) {
                val labelId = overrideLabelId ?: resolveOrCreateLabel(
                    name = incomingLabel.name,
                    colorKey = incomingLabel.color,
                    iconKey = incomingLabel.icon
                )

                val knownFronts = existingFrontsCache.getOrPut(labelId) {
                    dao.getCardsForLabelOnce(labelId)
                        .map { it.folderId to it.front.trim().lowercase() }
                        .toMutableSet()
                }

                importCards(labelId, folderId = null, cards = incomingLabel.cards, knownFronts = knownFronts)
                if (incomingLabel.folders.isNotEmpty()) {
                    importFoldersRecursive(
                        labelId = labelId,
                        parentFolderId = null,
                        folders = incomingLabel.folders,
                        knownFronts = knownFronts
                    )
                }
            }

            ImportSummary(
                labelsCreated = labelsCreated,
                cardsImported = cardsImported,
                duplicatesSkipped = duplicatesSkipped,
                hintsImported = hintsImported,
                multiAnswerCardsImported = multiAnswerCardsImported,
                foldersCreated = foldersCreated
            )
        }
    }
}
