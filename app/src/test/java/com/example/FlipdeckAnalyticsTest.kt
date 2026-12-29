package com.example

import com.example.data.AchievementEngine
import com.example.data.AnalyticsEngine
import com.example.data.DailyReviewCount
import com.example.data.Flashcard
import com.example.data.FlashcardWithLabel
import com.example.data.Label
import com.example.data.LabelWithStats
import com.example.data.OverallProgressStats
import com.example.data.ReviewLog
import com.example.data.ReviewRating
import com.example.data.SpacedRepetition
import com.example.data.StreakCalculator
import com.example.data.StreakSummary
import com.example.data.StudySession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class FlipdeckAnalyticsTest {

    private val dayFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    private fun noonMillis(year: Int, monthZeroBased: Int, day: Int): Long {
        return Calendar.getInstance().apply {
            set(year, monthZeroBased, day, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private fun dayOffsetKey(baseMillis: Long, offsetDays: Int): String {
        val cal = Calendar.getInstance().apply {
            timeInMillis = baseMillis
            add(Calendar.DAY_OF_YEAR, offsetDays)
        }
        return dayFmt.format(cal.time)
    }

    private fun dayOffsetMillis(baseMillis: Long, offsetDays: Int): Long {
        return Calendar.getInstance().apply {
            timeInMillis = baseMillis
            add(Calendar.DAY_OF_YEAR, offsetDays)
        }.timeInMillis
    }

    @Test
    fun `streak calculator handles empty state safely`() {
        val summary = StreakCalculator.compute(emptyList(), nowMillis = noonMillis(2026, 11, 29))
        assertEquals(0, summary.currentStreak)
        assertEquals(0, summary.bestStreak)
        assertEquals(0, summary.reviewedToday)
        assertEquals(30, summary.last30Days.size)
        assertTrue(summary.reachedMilestones.isEmpty())
        assertEquals(3, summary.nextMilestone)
    }

    @Test
    fun `streak calculator applies grace day transparently within 7 day window`() {
        val now = noonMillis(2026, 11, 29)
        // Active on today (0), yesterday (-1), missed -2, active on -3 and -4
        val counts = listOf(
            DailyReviewCount(dayOffsetKey(now, 0), 5),
            DailyReviewCount(dayOffsetKey(now, -1), 4),
            DailyReviewCount(dayOffsetKey(now, -3), 6),
            DailyReviewCount(dayOffsetKey(now, -4), 3)
        )

        val withGrace = StreakCalculator.compute(counts, nowMillis = now, graceDayEnabled = true)
        assertEquals(4, withGrace.currentStreak)
        assertEquals(1, withGrace.graceDaysUsed)
        assertFalse(withGrace.graceDayAvailable)
        assertTrue(withGrace.graceProtectedDates.contains(dayOffsetKey(now, -2)))

        val withoutGrace = StreakCalculator.compute(counts, nowMillis = now, graceDayEnabled = false)
        assertEquals(2, withoutGrace.currentStreak)
        assertEquals(0, withoutGrace.graceDaysUsed)
        assertTrue(withoutGrace.graceProtectedDates.isEmpty())
    }

    @Test
    fun `streak calculator computes milestones accurately`() {
        val now = noonMillis(2026, 11, 29)
        val counts = (0 downTo -6).map { offset ->
            DailyReviewCount(dayOffsetKey(now, offset), 10)
        }
        val summary = StreakCalculator.compute(counts, nowMillis = now, graceDayEnabled = false)
        assertEquals(7, summary.currentStreak)
        assertEquals(listOf(3, 7), summary.reachedMilestones)
        assertEquals(14, summary.nextMilestone)
        assertEquals(7, StreakCalculator.highestMilestoneReached(summary.currentStreak))
    }

    @Test
    fun `analytics engine handles empty data with no fabricated rates or insights`() {
        val now = noonMillis(2026, 11, 29)
        val snapshot = AnalyticsEngine.compute(
            labels = emptyList(),
            allCards = emptyList(),
            reviewLogs = emptyList(),
            sessions = emptyList(),
            streak = StreakSummary(),
            weeklyGoal = 50,
            nowMillis = now
        )
        assertEquals(0, snapshot.totalUniqueCardsStudied)
        assertEquals(0, snapshot.totalReviews)
        assertEquals(0L, snapshot.totalStudyTimeMs)
        assertNull(snapshot.overallRetentionPercent)
        assertNull(snapshot.recallRatePercent)
        assertEquals(16, snapshot.heatmapWeeks.size)
        assertTrue(snapshot.heatmapWeeks.all { it.size == 7 })
        assertTrue(snapshot.insights.isEmpty())
    }

    @Test
    fun `analytics engine distinguishes unique cards vs total reviews and gates insights`() {
        val now = noonMillis(2026, 11, 29)
        val label = Label(id = 1L, name = "Biology", createdAt = dayOffsetMillis(now, -20))
        val card1 = Flashcard(
            id = 10L, labelId = 1L, front = "ATP", back = "Energy currency",
            reviewCount = 4, easeFactor = 2.5f, intervalDays = 6,
            lastReviewedAt = now, nextReviewAt = now + SpacedRepetition.DAY_MS * 6
        )
        val card2 = Flashcard(
            id = 11L, labelId = 1L, front = "DNA", back = "Genetic blueprint",
            reviewCount = 2, easeFactor = 2.0f, intervalDays = 1, lapseCount = 2,
            lastReviewedAt = dayOffsetMillis(now, -16), nextReviewAt = dayOffsetMillis(now, -2)
        )
        val stats = listOf(
            LabelWithStats(
                label = label, cardCount = 2, newCount = 0, learningCount = 1, knownCount = 1,
                totalReviews = 6, lastReviewedAt = now, dueCount = 1
            )
        )
        val allCards = listOf(
            FlashcardWithLabel(card1, "Biology"),
            FlashcardWithLabel(card2, "Biology")
        )

        // 8 reviews this week, 5 reviews last week (60% increase -> triggers wow_up)
        val logs = buildList {
            repeat(6) { i ->
                add(
                    ReviewLog(
                        cardId = card1.id, labelId = 1L,
                        rating = if (i == 0) ReviewRating.AGAIN.value else ReviewRating.GOOD.value,
                        reviewedAt = dayOffsetMillis(now, -1),
                        dayKey = dayOffsetKey(now, -1),
                        durationMs = 5_000L, wasCorrect = i != 0
                    )
                )
            }
            repeat(2) {
                add(
                    ReviewLog(
                        cardId = card2.id, labelId = 1L,
                        rating = ReviewRating.EASY.value,
                        reviewedAt = now,
                        dayKey = dayOffsetKey(now, 0),
                        durationMs = 4_000L, wasCorrect = true
                    )
                )
            }
            repeat(5) {
                add(
                    ReviewLog(
                        cardId = card1.id, labelId = 1L,
                        rating = ReviewRating.GOOD.value,
                        reviewedAt = dayOffsetMillis(now, -9),
                        dayKey = dayOffsetKey(now, -9),
                        durationMs = 6_000L, wasCorrect = true
                    )
                )
            }
        }

        val snapshot = AnalyticsEngine.compute(
            labels = stats,
            allCards = allCards,
            reviewLogs = logs,
            sessions = emptyList(),
            streak = StreakCalculator.compute(
                counts = listOf(
                    DailyReviewCount(dayOffsetKey(now, 0), 2),
                    DailyReviewCount(dayOffsetKey(now, -1), 6),
                    DailyReviewCount(dayOffsetKey(now, -9), 5)
                ),
                nowMillis = now
            ),
            weeklyGoal = 50,
            nowMillis = now
        )

        assertEquals(2, snapshot.totalUniqueCardsStudied)
        assertEquals(13, snapshot.totalReviews)
        // 12 correct out of 13 = 92%
        assertEquals(92, snapshot.overallRetentionPercent)
        assertEquals(8, snapshot.weekComparison.currentWeekReviews)
        assertEquals(5, snapshot.weekComparison.previousWeekReviews)
        assertEquals(1, snapshot.strugglingCards.size)
        assertEquals(1, snapshot.neglectedCards.size)
        assertEquals(1, snapshot.atRiskCards.size)
        assertTrue(snapshot.insights.any { it.id == "wow_up" })
        assertTrue(snapshot.insights.any { it.id == "strongest_deck" })
    }

    @Test
    fun `achievement engine unlocks first steps marathon and perfect recall from real sessions`() {
        val now = noonMillis(2026, 11, 29)
        val label = Label(id = 1L, name = "Spanish", createdAt = now)
        val labels = listOf(LabelWithStats(label, 10, 5, 2, 3, 25, now, 2))
        val overall = OverallProgressStats(1, 10, 5, 2, 3, 25, now, 2, 0, 0)
        val session = StudySession(
            id = 1L, sourceType = "label", labelId = 1L, title = "Spanish",
            startedAt = now - 11 * 60_000L, endedAt = now, durationMs = 11 * 60_000L,
            totalCards = 6, cardsCompleted = 6, totalReviews = 6, uniqueCardsReviewed = 6,
            correctCount = 6, incorrectCount = 0, againCount = 0, hardCount = 0,
            goodCount = 4, easyCount = 2, isCompleted = true
        )
        val streak = StreakSummary(currentStreak = 3, bestStreak = 3)

        val evaluated = AchievementEngine.evaluate(
            labels = labels,
            overall = overall,
            streak = streak,
            reviewLogsCount = 25,
            sessions = listOf(session),
            existingUnlocks = emptyList()
        ).associateBy { it.definition.id }

        assertTrue(evaluated.getValue("first_steps").isUnlocked)
        assertTrue(evaluated.getValue("streak_3").isUnlocked)
        assertTrue(evaluated.getValue("marathon").isUnlocked)
        assertTrue(evaluated.getValue("perfect_recall").isUnlocked)
        assertFalse(evaluated.getValue("streak_7").isUnlocked)
        assertFalse(evaluated.getValue("curator").isUnlocked)
        assertFalse(evaluated.getValue("time_30m").isUnlocked)
        assertFalse(evaluated.getValue("time_2h").isUnlocked)
    }

    @Test
    fun `achievement engine unlocks study time badges from persisted session durations`() {
        assertEquals(15, AchievementEngine.CATALOG.size)

        val now = noonMillis(2026, 11, 29)
        val overall = OverallProgressStats(0, 0, 0, 0, 0, 0, now, 0, 0, 0)
        val streak = StreakSummary()

        fun sessionWithMinutes(id: Long, minutes: Long) = StudySession(
            id = id, sourceType = "label", labelId = 1L, title = "Session $id",
            startedAt = now - minutes * 60_000L, endedAt = now, durationMs = minutes * 60_000L,
            totalCards = 5, cardsCompleted = 5, totalReviews = 5, uniqueCardsReviewed = 5,
            correctCount = 5, incorrectCount = 0, againCount = 0, hardCount = 0,
            goodCount = 5, easyCount = 0, isCompleted = true
        )

        val thirtyMin = AchievementEngine.evaluate(
            labels = emptyList(),
            overall = overall,
            streak = streak,
            reviewLogsCount = 0,
            sessions = listOf(sessionWithMinutes(1L, 18L), sessionWithMinutes(2L, 15L)),
            existingUnlocks = emptyList()
        ).associateBy { it.definition.id }

        assertTrue(thirtyMin.getValue("time_30m").isUnlocked)
        assertEquals(30, thirtyMin.getValue("time_30m").current)
        assertFalse(thirtyMin.getValue("time_2h").isUnlocked)
        assertEquals(33, thirtyMin.getValue("time_2h").current)

        val twoHours = AchievementEngine.evaluate(
            labels = emptyList(),
            overall = overall,
            streak = streak,
            reviewLogsCount = 0,
            sessions = listOf(sessionWithMinutes(1L, 65L), sessionWithMinutes(2L, 60L)),
            existingUnlocks = emptyList()
        ).associateBy { it.definition.id }

        assertTrue(twoHours.getValue("time_30m").isUnlocked)
        assertTrue(twoHours.getValue("time_2h").isUnlocked)
        assertEquals(120, twoHours.getValue("time_2h").current)
    }
}

