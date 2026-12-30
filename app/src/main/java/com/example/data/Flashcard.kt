package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

import org.json.JSONArray
import org.json.JSONException

/**
 * Represents a single flashcard belonging to one [Label],
 * including its saved spaced repetition schedule, progress, and favorite flag.
 * Deleting a label automatically deletes all of its cards (CASCADE).
 * Multiple ordered answers for advanced flashcards are stored in [answersJson]
 * while keeping [back] populated as a readable summary for compatibility.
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
    indices = [Index("labelId"), Index("folderId")]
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
    val hint: String? = null,
    val answersJson: String? = null,
    val folderId: Long? = null
) {
    val cardStatus: CardStatus
        get() = CardStatus.fromValue(status)

    val answerList: List<String>
        get() = decodeAnswersJson(answersJson, back)

    val isMultiAnswer: Boolean
        get() = answerList.size > 1

    fun isDue(nowMillis: Long = System.currentTimeMillis()): Boolean {
        return nextReviewAt <= nowMillis
    }

    companion object {
        fun normalizeAnswers(answers: List<String>): List<String> {
            return answers.map { it.trim() }.filter { it.isNotEmpty() }
        }

        fun encodeAnswersJson(answers: List<String>): String? {
            val cleaned = normalizeAnswers(answers)
            if (cleaned.size <= 1) return null
            val array = JSONArray()
            for (answer in cleaned) {
                array.put(answer)
            }
            return array.toString()
        }

        fun decodeAnswersJson(answersJson: String?, fallbackBack: String): List<String> {
            if (answersJson.isNullOrBlank()) {
                return listOf(fallbackBack)
            }
            return try {
                val array = JSONArray(answersJson)
                val parsed = buildList {
                    for (i in 0 until array.length()) {
                        val value = array.optString(i).trim()
                        if (value.isNotEmpty()) {
                            add(value)
                        }
                    }
                }
                if (parsed.isEmpty()) listOf(fallbackBack) else parsed
            } catch (_: JSONException) {
                listOf(fallbackBack)
            }
        }
    }
}
