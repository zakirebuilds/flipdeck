package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Persistent record of a single study session used for session history,
 * study time analytics, accuracy tracking, and achievement unlocks.
 */
@Entity(
    tableName = "study_sessions",
    indices = [
        Index("startedAt"),
        Index("labelId")
    ]
)
data class StudySession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sourceType: String,
    val labelId: Long? = null,
    val title: String,
    val startedAt: Long,
    val endedAt: Long,
    val durationMs: Long,
    val totalCards: Int,
    val cardsCompleted: Int,
    val totalReviews: Int,
    val uniqueCardsReviewed: Int,
    val correctCount: Int,
    val incorrectCount: Int,
    val againCount: Int,
    val hardCount: Int,
    val goodCount: Int,
    val easyCount: Int,
    val isCompleted: Boolean
) {
    val accuracyPercent: Int?
        get() = if (totalReviews > 0) ((correctCount * 100f) / totalReviews).toInt() else null
}
