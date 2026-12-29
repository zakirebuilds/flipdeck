package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Represents a single flashcard belonging to one [Label],
 * including its saved spaced repetition schedule, progress, and favorite flag.
 * Deleting a label automatically deletes all of its cards (CASCADE).
 */
@Entity(
    tableName = "flashcards",
    foreignKeys = [
        ForeignKey(
            entity = Label::class,
            parentColumns = ["id"],
            childColumns = ["labelId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("labelId")]
)
data class Flashcard(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val labelId: Long,
    val front: String,
    val back: String,
    val createdAt: Long = System.currentTimeMillis(),
    val status: String = CardStatus.NEW.value,
    val reviewCount: Int = 0,
    val lastReviewedAt: Long? = null,
    val easeFactor: Float = 2.5f,
    val intervalDays: Int = 0,
    val repetitions: Int = 0,
    val nextReviewAt: Long = 0L,
    val lapseCount: Int = 0,
    val isFavorite: Boolean = false,
    val hint: String? = null
) {
    val cardStatus: CardStatus
        get() = CardStatus.fromValue(status)

    fun isDue(nowMillis: Long = System.currentTimeMillis()): Boolean {
        return nextReviewAt <= nowMillis
    }
}
