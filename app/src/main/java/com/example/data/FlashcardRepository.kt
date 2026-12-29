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

    suspend fun createLabel(name: String): Long {
        return dao.insertLabel(Label(name = name.trim()))
    }

    suspend fun renameLabel(label: Label, newName: String) {
        dao.updateLabel(label.copy(name = newName.trim()))
    }

    suspend fun deleteLabel(label: Label) {
        dao.deleteLabel(label)
    }

    suspend fun addCard(
        labelId: Long,
        front: String,
        back: String,
        hint: String? = null
    ): Long {
        val cleanHint = hint?.trim()?.takeIf { it.isNotEmpty() }
        return dao.insertCard(
            Flashcard(
                labelId = labelId,
                front = front.trim(),
                back = back.trim(),
                hint = cleanHint
            )
        )
    }

    suspend fun updateCard(
        card: Flashcard,
        front: String,
        back: String,
        hint: String? = card.hint
    ) {
        val cleanHint = hint?.trim()?.takeIf { it.isNotEmpty() }
        dao.updateCard(
            card.copy(
                front = front.trim(),
                back = back.trim(),
                hint = cleanHint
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
            dao.deleteAllLabels()
            dao.deleteAllReviewLogs()
            dao.deleteAllStudySessions()
            dao.deleteAllAchievementUnlocks()
        }
    }

    suspend fun exportBackupJson(): String {
        val labels = dao.getAllLabelsOnce()
        val allCards = dao.getAllCardsOnce().groupBy { it.labelId }
        val payload = labels.map { label ->
            label to (allCards[label.id].orEmpty())
        }
        return BackupJsonCodec.encode(payload)
    }

    suspend fun importBackup(
        payload: BackupPayload,
        targetExistingLabelId: Long? = null,
        targetNewDeckName: String? = null,
        duplicateMode: DuplicateImportMode = DuplicateImportMode.SKIP
    ): ImportSummary {
        return database.withTransaction {
            var labelsCreated = 0
            var cardsImported = 0
            var duplicatesSkipped = 0
            var hintsImported = 0

            val labelCache = mutableMapOf<String, Long>()
            val existingFrontsCache = mutableMapOf<Long, MutableSet<String>>()

            for (existing in dao.getAllLabelsOnce()) {
                labelCache[existing.name.trim().lowercase()] = existing.id
            }

            suspend fun resolveOrCreateLabel(name: String): Long {
                val normalized = name.trim()
                val key = normalized.lowercase()
                return labelCache[key] ?: run {
                    val existing = dao.findLabelByName(normalized)
                    if (existing != null) {
                        labelCache[key] = existing.id
                        existing.id
                    } else {
                        val newId = dao.insertLabel(Label(name = normalized))
                        labelCache[key] = newId
                        labelsCreated++
                        newId
                    }
                }
            }

            val overrideLabelId: Long? = when {
                targetExistingLabelId != null && targetExistingLabelId > 0L -> targetExistingLabelId
                !targetNewDeckName.isNullOrBlank() -> resolveOrCreateLabel(targetNewDeckName)
                else -> null
            }

            for (incomingLabel in payload.labels) {
                val labelId = overrideLabelId ?: resolveOrCreateLabel(incomingLabel.name)

                val knownFronts = existingFrontsCache.getOrPut(labelId) {
                    dao.getCardsForLabelOnce(labelId)
                        .map { it.front.trim().lowercase() }
                        .toMutableSet()
                }

                for (incomingCard in incomingLabel.cards) {
                    val trimmedFront = incomingCard.front.trim()
                    val frontKey = trimmedFront.lowercase()
                    if (duplicateMode == DuplicateImportMode.SKIP && frontKey in knownFronts) {
                        duplicatesSkipped++
                        continue
                    }

                    val cleanHint = incomingCard.hint?.trim()?.takeIf { it.isNotEmpty() }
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
                            hint = cleanHint
                        )
                    )
                    knownFronts.add(frontKey)
                    cardsImported++
                    if (cleanHint != null) hintsImported++
                }
            }

            ImportSummary(
                labelsCreated = labelsCreated,
                cardsImported = cardsImported,
                duplicatesSkipped = duplicatesSkipped,
                hintsImported = hintsImported
            )
        }
    }
}
