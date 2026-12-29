package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Records one review action for streak calculation, retention analytics,
 * study time distribution, and heatmaps.
 * Intentionally has no CASCADE foreign key so history stays intact if a card is deleted.
 */
@Entity(
    tableName = "review_logs",
    indices = [
        Index("dayKey"),
        Index("reviewedAt"),
        Index("labelId"),
        Index("sessionId")
    ]
)
data class ReviewLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cardId: Long,
    val labelId: Long = 0L,
    val rating: String,
    val reviewedAt: Long,
    val dayKey: String,
    val durationMs: Long = 0L,
    val sessionId: Long? = null,
    val wasCorrect: Boolean = false
)

/**
 * Aggregated count of reviews completed on a single calendar day (`YYYY-MM-DD`).
 */
data class DailyReviewCount(
    val dayKey: String,
    val count: Int
)
