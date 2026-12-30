package com.example.data

import androidx.room.Embedded

/**
 * Query projection combining a [Label] with its card and progress counts.
 */
data class LabelWithStats(
    @Embedded val label: Label,
    val cardCount: Int,
    val newCount: Int,
    val learningCount: Int,
    val knownCount: Int,
    val totalReviews: Int,
    val lastReviewedAt: Long?,
    val dueCount: Int = 0,
    val folderCount: Int = 0
)

/**
 * Projection pairing a card with its parent label metadata for search, favorites, and difficult mode.
 */
data class FlashcardWithLabel(
    @Embedded val card: Flashcard,
    val labelName: String,
    val labelColorKey: String = LabelStyleDefaults.DEFAULT_COLOR_KEY,
    val labelIconKey: String = LabelStyleDefaults.DEFAULT_ICON_KEY
)

/**
 * Aggregated progress statistics across all labels.
 */
data class OverallProgressStats(
    val totalLabels: Int = 0,
    val totalCards: Int = 0,
    val newCount: Int = 0,
    val learningCount: Int = 0,
    val knownCount: Int = 0,
    val totalReviews: Int = 0,
    val lastReviewedAt: Long? = null,
    val dueTodayCount: Int = 0,
    val favoriteCount: Int = 0,
    val difficultCount: Int = 0
)
