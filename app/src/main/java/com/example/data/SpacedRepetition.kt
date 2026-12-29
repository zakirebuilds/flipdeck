package com.example.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Spaced repetition review rating chosen after flipping a flashcard.
 */
enum class ReviewRating(val value: String) {
    AGAIN("again"),
    HARD("hard"),
    GOOD("good"),
    EASY("easy")
}

/**
 * Calculated next scheduling state produced by [SpacedRepetition.schedule].
 */
data class ScheduleResult(
    val status: CardStatus,
    val easeFactor: Float,
    val intervalDays: Int,
    val repetitions: Int,
    val nextReviewAt: Long,
    val lapseCount: Int,
    val requeueInSession: Boolean
)

/**
 * Clean SM-2 style spaced repetition scheduler.
 */
object SpacedRepetition {
    const val DAY_MS = 24L * 60L * 60L * 1_000L
    private const val MIN_EASE = 1.3f
    private const val MAX_EASE = 3.0f

    fun schedule(
        card: Flashcard,
        rating: ReviewRating,
        nowMillis: Long = System.currentTimeMillis()
    ): ScheduleResult {
        val currentEase = card.easeFactor.coerceIn(MIN_EASE, MAX_EASE)
        val currentInterval = card.intervalDays.coerceAtLeast(0)
        val currentReps = card.repetitions.coerceAtLeast(0)

        return when (rating) {
            ReviewRating.AGAIN -> ScheduleResult(
                status = CardStatus.LEARNING,
                easeFactor = max(MIN_EASE, currentEase - 0.2f),
                intervalDays = 0,
                repetitions = 0,
                nextReviewAt = nowMillis,
                lapseCount = card.lapseCount + 1,
                requeueInSession = true
            )

            ReviewRating.HARD -> {
                val nextInterval = if (currentReps == 0 || currentInterval == 0) {
                    1
                } else {
                    max(1, (currentInterval * 1.2f).roundToInt())
                }
                ScheduleResult(
                    status = CardStatus.LEARNING,
                    easeFactor = max(MIN_EASE, currentEase - 0.15f),
                    intervalDays = nextInterval,
                    repetitions = currentReps + 1,
                    nextReviewAt = nowMillis + nextInterval * DAY_MS,
                    lapseCount = card.lapseCount,
                    requeueInSession = false
                )
            }

            ReviewRating.GOOD -> {
                val nextInterval = when {
                    currentReps == 0 || currentInterval == 0 -> 1
                    currentReps == 1 -> 6
                    else -> max(currentInterval + 1, (currentInterval * currentEase).roundToInt())
                }
                ScheduleResult(
                    status = CardStatus.KNOWN,
                    easeFactor = currentEase,
                    intervalDays = nextInterval,
                    repetitions = currentReps + 1,
                    nextReviewAt = nowMillis + nextInterval * DAY_MS,
                    lapseCount = card.lapseCount,
                    requeueInSession = false
                )
            }

            ReviewRating.EASY -> {
                val nextInterval = when {
                    currentReps == 0 || currentInterval == 0 -> 4
                    currentReps == 1 -> 10
                    else -> max(
                        currentInterval + 2,
                        (currentInterval * currentEase * 1.3f).roundToInt()
                    )
                }
                ScheduleResult(
                    status = CardStatus.KNOWN,
                    easeFactor = min(MAX_EASE, currentEase + 0.15f),
                    intervalDays = nextInterval,
                    repetitions = currentReps + 1,
                    nextReviewAt = nowMillis + nextInterval * DAY_MS,
                    lapseCount = card.lapseCount,
                    requeueInSession = false
                )
            }
        }
    }

    /**
     * Human-friendly short interval preview shown under rating buttons (e.g., "Now", "1d", "6d", "2w").
     */
    fun formatShortInterval(days: Int): String {
        return when {
            days <= 0 -> "Now"
            days < 14 -> "${days}d"
            days < 60 -> "${(days / 7.0).roundToInt()}w"
            else -> "${(days / 30.0).roundToInt()}mo"
        }
    }

    /**
     * Local calendar date key (`YYYY-MM-DD`) used to group reviews into daily streaks.
     */
    fun dayKeyFor(timestampMillis: Long): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return formatter.format(Date(timestampMillis))
    }
}
