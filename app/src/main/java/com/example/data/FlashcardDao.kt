package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) for labels, flashcards, spaced repetition, review logs,
 * study sessions, and achievements.
 */
@Dao
interface FlashcardDao {

    @Query(
        """
        SELECT
            labels.id,
            labels.name,
            labels.createdAt,
            labels.colorKey,
            labels.iconKey,
            COUNT(flashcards.id) AS cardCount,
            COALESCE(SUM(CASE WHEN flashcards.status = 'new' THEN 1 ELSE 0 END), 0) AS newCount,
            COALESCE(SUM(CASE WHEN flashcards.status = 'learning' THEN 1 ELSE 0 END), 0) AS learningCount,
            COALESCE(SUM(CASE WHEN flashcards.status = 'known' THEN 1 ELSE 0 END), 0) AS knownCount,
            COALESCE(SUM(flashcards.reviewCount), 0) AS totalReviews,
            MAX(flashcards.lastReviewedAt) AS lastReviewedAt,
            COALESCE(SUM(CASE WHEN flashcards.nextReviewAt <= :nowMillis THEN 1 ELSE 0 END), 0) AS dueCount,
            (SELECT COUNT(*) FROM folders WHERE folders.labelId = labels.id) AS folderCount
        FROM labels
        LEFT JOIN flashcards ON labels.id = flashcards.labelId
        GROUP BY labels.id
        ORDER BY labels.createdAt DESC
        """
    )
    fun getLabelsWithStats(nowMillis: Long): Flow<List<LabelWithStats>>

    @Query("SELECT * FROM labels WHERE id = :labelId LIMIT 1")
    fun getLabelById(labelId: Long): Flow<Label?>

    @Query("SELECT * FROM labels ORDER BY createdAt ASC")
    suspend fun getAllLabelsOnce(): List<Label>

    @Query("SELECT * FROM labels WHERE LOWER(TRIM(name)) = LOWER(TRIM(:name)) LIMIT 1")
    suspend fun findLabelByName(name: String): Label?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertLabel(label: Label): Long

    @Update
    suspend fun updateLabel(label: Label)

    @Delete
    suspend fun deleteLabel(label: Label)

    @Query("DELETE FROM labels")
    suspend fun deleteAllLabels()

    @Query("SELECT * FROM flashcards WHERE labelId = :labelId ORDER BY createdAt ASC")
    fun getCardsForLabel(labelId: Long): Flow<List<Flashcard>>

    @Query("SELECT * FROM flashcards WHERE labelId = :labelId ORDER BY createdAt ASC")
    suspend fun getCardsForLabelOnce(labelId: Long): List<Flashcard>

    @Query("SELECT * FROM flashcards ORDER BY createdAt ASC")
    suspend fun getAllCardsOnce(): List<Flashcard>

    @Query(
        """
        SELECT flashcards.*, labels.name AS labelName, labels.colorKey AS labelColorKey, labels.iconKey AS labelIconKey
        FROM flashcards
        INNER JOIN labels ON flashcards.labelId = labels.id
        ORDER BY flashcards.createdAt DESC
        """
    )
    fun getAllCardsWithLabels(): Flow<List<FlashcardWithLabel>>

    @Query(
        """
        SELECT flashcards.*, labels.name AS labelName, labels.colorKey AS labelColorKey, labels.iconKey AS labelIconKey
        FROM flashcards
        INNER JOIN labels ON flashcards.labelId = labels.id
        WHERE flashcards.isFavorite = 1
        ORDER BY flashcards.createdAt DESC
        """
    )
    fun getFavoriteCardsWithLabels(): Flow<List<FlashcardWithLabel>>

    @Query(
        """
        SELECT flashcards.*, labels.name AS labelName, labels.colorKey AS labelColorKey, labels.iconKey AS labelIconKey
        FROM flashcards
        INNER JOIN labels ON flashcards.labelId = labels.id
        WHERE flashcards.lapseCount > 0 OR flashcards.status = 'learning'
        ORDER BY flashcards.lapseCount DESC, flashcards.easeFactor ASC, flashcards.lastReviewedAt ASC
        """
    )
    fun getDifficultCardsWithLabels(): Flow<List<FlashcardWithLabel>>

    @Query(
        """
        SELECT * FROM flashcards
        WHERE lapseCount > 0 OR status = 'learning'
        ORDER BY lapseCount DESC, easeFactor ASC, lastReviewedAt ASC
        """
    )
    suspend fun getDifficultCardsOnce(): List<Flashcard>

    @Query("SELECT * FROM flashcards WHERE isFavorite = 1 ORDER BY createdAt DESC")
    suspend fun getFavoriteCardsOnce(): List<Flashcard>

    @Query("SELECT COUNT(*) FROM flashcards WHERE nextReviewAt <= :nowMillis")
    suspend fun countDueCardsOnce(nowMillis: Long): Int

    @Query("SELECT * FROM flashcards WHERE id = :cardId LIMIT 1")
    suspend fun getCardByIdOnce(cardId: Long): Flashcard?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCard(card: Flashcard): Long

    @Update
    suspend fun updateCard(card: Flashcard)

    @Delete
    suspend fun deleteCard(card: Flashcard)

    @Query("DELETE FROM flashcards")
    suspend fun deleteAllCards()

    @Query("UPDATE flashcards SET isFavorite = :isFavorite WHERE id = :cardId")
    suspend fun setCardFavorite(cardId: Long, isFavorite: Boolean)

    @Query(
        """
        UPDATE flashcards
        SET status = :status,
            reviewCount = reviewCount + 1,
            lastReviewedAt = :reviewedAt,
            easeFactor = :easeFactor,
            intervalDays = :intervalDays,
            repetitions = :repetitions,
            nextReviewAt = :nextReviewAt,
            lapseCount = :lapseCount
        WHERE id = :cardId
        """
    )
    suspend fun updateCardSchedule(
        cardId: Long,
        status: String,
        reviewedAt: Long,
        easeFactor: Float,
        intervalDays: Int,
        repetitions: Int,
        nextReviewAt: Long,
        lapseCount: Int
    )

    @Query(
        """
        UPDATE flashcards
        SET status = 'new',
            reviewCount = 0,
            lastReviewedAt = NULL,
            easeFactor = 2.5,
            intervalDays = 0,
            repetitions = 0,
            nextReviewAt = 0,
            lapseCount = 0
        WHERE labelId = :labelId
        """
    )
    suspend fun resetProgressForLabel(labelId: Long)

    @Query(
        """
        UPDATE flashcards
        SET status = 'new',
            reviewCount = 0,
            lastReviewedAt = NULL,
            easeFactor = 2.5,
            intervalDays = 0,
            repetitions = 0,
            nextReviewAt = 0,
            lapseCount = 0
        """
    )
    suspend fun resetAllProgress()

    // Review log queries for streaks, heatmaps, retention & study time analytics
    @Insert
    suspend fun insertReviewLog(log: ReviewLog)

    @Query("SELECT * FROM review_logs ORDER BY reviewedAt ASC")
    fun getAllReviewLogs(): Flow<List<ReviewLog>>

    @Query("SELECT * FROM review_logs WHERE labelId = :labelId ORDER BY reviewedAt ASC")
    fun getReviewLogsForLabel(labelId: Long): Flow<List<ReviewLog>>

    @Query(
        """
        SELECT dayKey, COUNT(*) AS count
        FROM review_logs
        GROUP BY dayKey
        ORDER BY dayKey DESC
        """
    )
    fun getDailyReviewCounts(): Flow<List<DailyReviewCount>>

    @Query(
        """
        SELECT dayKey, COUNT(*) AS count
        FROM review_logs
        GROUP BY dayKey
        ORDER BY dayKey DESC
        """
    )
    suspend fun getDailyReviewCountsOnce(): List<DailyReviewCount>

    @Query("SELECT COUNT(*) FROM review_logs WHERE dayKey = :dayKey")
    fun getReviewCountForDay(dayKey: String): Flow<Int>

    @Query("DELETE FROM review_logs WHERE labelId = :labelId")
    suspend fun deleteReviewLogsForLabel(labelId: Long)

    @Query("DELETE FROM review_logs")
    suspend fun deleteAllReviewLogs()

    // Study session queries
    @Insert
    suspend fun insertStudySession(session: StudySession): Long

    @Update
    suspend fun updateStudySession(session: StudySession)

    @Query("SELECT * FROM study_sessions ORDER BY startedAt DESC")
    fun getAllStudySessions(): Flow<List<StudySession>>

    @Query("DELETE FROM study_sessions WHERE labelId = :labelId")
    suspend fun deleteStudySessionsForLabel(labelId: Long)

    @Query("DELETE FROM study_sessions")
    suspend fun deleteAllStudySessions()

    // Folder queries for unlimited nested folders inside labels
    @Query("SELECT * FROM folders WHERE labelId = :labelId ORDER BY name COLLATE NOCASE ASC, createdAt ASC")
    fun getFoldersForLabel(labelId: Long): Flow<List<Folder>>

    @Query("SELECT * FROM folders WHERE labelId = :labelId ORDER BY name COLLATE NOCASE ASC, createdAt ASC")
    suspend fun getFoldersForLabelOnce(labelId: Long): List<Folder>

    @Query("SELECT * FROM folders ORDER BY labelId ASC, parentFolderId ASC, createdAt ASC")
    suspend fun getAllFoldersOnce(): List<Folder>

    @Query("SELECT * FROM folders WHERE id = :folderId LIMIT 1")
    suspend fun getFolderByIdOnce(folderId: Long): Folder?

    @Query(
        """
        SELECT * FROM folders
        WHERE labelId = :labelId
          AND ((:parentFolderId IS NULL AND parentFolderId IS NULL) OR parentFolderId = :parentFolderId)
          AND LOWER(TRIM(name)) = LOWER(TRIM(:name))
        LIMIT 1
        """
    )
    suspend fun findFolderByName(labelId: Long, parentFolderId: Long?, name: String): Folder?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertFolder(folder: Folder): Long

    @Update
    suspend fun updateFolder(folder: Folder)

    @Delete
    suspend fun deleteFolder(folder: Folder)

    @Query("DELETE FROM folders")
    suspend fun deleteAllFolders()

    @Query("SELECT id FROM flashcards WHERE folderId IN (:folderIds)")
    suspend fun getCardIdsByFolderIds(folderIds: List<Long>): List<Long>

    @Query("DELETE FROM flashcards WHERE folderId IN (:folderIds)")
    suspend fun deleteCardsByFolderIds(folderIds: List<Long>)

    @Query("DELETE FROM review_logs WHERE cardId IN (:cardIds)")
    suspend fun deleteReviewLogsByCardIds(cardIds: List<Long>)

    @Query("SELECT * FROM flashcards WHERE folderId IN (:folderIds) ORDER BY createdAt ASC")
    suspend fun getCardsByFolderIdsOnce(folderIds: List<Long>): List<Flashcard>

    // Achievement unlock queries
    @Query("SELECT * FROM achievement_unlocks")
    fun getAllAchievementUnlocks(): Flow<List<AchievementUnlock>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAchievementUnlock(unlock: AchievementUnlock)

    @Query("UPDATE achievement_unlocks SET celebrated = 1 WHERE achievementId IN (:ids)")
    suspend fun markAchievementsCelebrated(ids: List<String>)

    @Query("DELETE FROM achievement_unlocks")
    suspend fun deleteAllAchievementUnlocks()
}
