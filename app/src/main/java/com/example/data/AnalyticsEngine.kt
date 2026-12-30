package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

enum class AnalyticsTimeframe(val label: String) {
    WEEK("7D"),
    MONTH("30D"),
    YEAR("1Y")
}

data class ActivityBucket(
    val key: String,
    val label: String,
    val fullDateLabel: String,
    val reviews: Int,
    val studyTimeMs: Long,
    val accuracyPercent: Int?,
    val isCurrent: Boolean
)

data class HeatmapDay(
    val dayKey: String,
    val formattedDate: String,
    val reviews: Int,
    val studyTimeMs: Long,
    val accuracyPercent: Int?,
    val intensityLevel: Int, // 0..4
    val isToday: Boolean,
    val isFuture: Boolean,
    val isGraceDay: Boolean
)

data class WeekComparison(
    val currentWeekReviews: Int,
    val previousWeekReviews: Int,
    val currentWeekTimeMs: Long,
    val previousWeekTimeMs: Long,
    val dailyCurrent: List<Int>,
    val dailyPrevious: List<Int>,
    val dailyTimeCurrentMs: List<Long>,
    val dailyTimePreviousMs: List<Long>,
    val dayLabels: List<String>
)

data class ProgressionPoint(
    val label: String,
    val cumulativeLearned: Int,
    val cumulativeMastered: Int
)

data class AccuracyPoint(
    val label: String,
    val accuracyPercent: Int,
    val reviews: Int
)

data class RatingBreakdown(
    val again: Int = 0,
    val hard: Int = 0,
    val good: Int = 0,
    val easy: Int = 0
) {
    val total: Int get() = again + hard + good + easy
    val correct: Int get() = good + easy
    val incorrect: Int get() = again + hard
    val accuracyPercent: Int?
        get() = if (total > 0) ((correct * 100f) / total).roundToInt() else null
}

data class DeckPerformance(
    val labelId: Long,
    val labelName: String,
    val totalCards: Int,
    val newCards: Int,
    val learningCards: Int,
    val masteredCards: Int,
    val dueCards: Int,
    val totalReviews: Int,
    val accuracyPercent: Int?,
    val studyTimeMs: Long,
    val avgTimePerCardMs: Long,
    val completionPercent: Int,
    val lastReviewedAt: Long?,
    val colorKey: String = LabelStyleDefaults.DEFAULT_COLOR_KEY,
    val iconKey: String = LabelStyleDefaults.DEFAULT_ICON_KEY
)

data class LabelStudyShare(
    val labelId: Long,
    val labelName: String,
    val colorKey: String,
    val iconKey: String,
    val reviews: Int,
    val studyTimeMs: Long,
    val cardCount: Int,
    val shareFraction: Float,
    val sharePercent: Int
)

data class DeckAnalytics(
    val labelId: Long,
    val labelName: String,
    val totalCards: Int,
    val newCards: Int,
    val learningCards: Int,
    val masteredCards: Int,
    val reviewDueCards: Int,
    val completionPercent: Int,
    val accuracyPercent: Int?,
    val totalReviews: Int,
    val totalStudyTimeMs: Long,
    val avgTimePerCardMs: Long,
    val ratings: RatingBreakdown,
    val difficultCards: List<Flashcard>,
    val atRiskCount: Int,
    val colorKey: String = LabelStyleDefaults.DEFAULT_COLOR_KEY,
    val iconKey: String = LabelStyleDefaults.DEFAULT_ICON_KEY
)

data class ForecastDay(
    val dayLabel: String,
    val count: Int,
    val isToday: Boolean
)

enum class InsightTone { POSITIVE, INFO, ATTENTION }

data class StudyInsight(
    val id: String,
    val title: String,
    val message: String,
    val tone: InsightTone
)

data class AnalyticsSnapshot(
    // Dashboard overview
    val totalUniqueCardsStudied: Int = 0,
    val totalReviews: Int = 0,
    val totalSessions: Int = 0,
    val totalStudyTimeMs: Long = 0L,
    val totalCards: Int = 0,
    val masteredCards: Int = 0,
    val learningCards: Int = 0,
    val newCards: Int = 0,
    val dueTodayCount: Int = 0,
    val overallRetentionPercent: Int? = null,
    val avgDailyStudyTimeMs: Long = 0L,
    val weeklyReviews: Int = 0,
    val weeklyGoal: Int = 50,
    val weeklyGoalProgress: Float = 0f,
    val todayStudyTimeMs: Long = 0L,
    val todayAccuracyPercent: Int? = null,

    // Activity series
    val weeklyActivity: List<ActivityBucket> = emptyList(),
    val monthlyActivity: List<ActivityBucket> = emptyList(),
    val yearlyActivity: List<ActivityBucket> = emptyList(),
    val heatmapWeeks: List<List<HeatmapDay>> = emptyList(), // 16 weeks x 7 days (Mon..Sun)
    val weekComparison: WeekComparison = WeekComparison(
        0, 0, 0L, 0L,
        List(7) { 0 }, List(7) { 0 },
        List(7) { 0L }, List(7) { 0L },
        listOf("M", "T", "W", "T", "F", "S", "S")
    ),
    val progression30Days: List<ProgressionPoint> = emptyList(),

    // Memory & retention
    val ratings: RatingBreakdown = RatingBreakdown(),
    val recallRatePercent: Int? = null,
    val accuracyOverTime: List<AccuracyPoint> = emptyList(),
    val upcomingDue7Days: List<ForecastDay> = emptyList(),
    val strugglingCards: List<FlashcardWithLabel> = emptyList(),
    val neglectedCards: List<FlashcardWithLabel> = emptyList(),
    val atRiskCards: List<FlashcardWithLabel> = emptyList(),

    // Breakdowns
    val deckPerformances: List<DeckPerformance> = emptyList(),
    val labelStudyShares: List<LabelStudyShare> = emptyList(),
    val recentSessions: List<StudySession> = emptyList(),
    val insights: List<StudyInsight> = emptyList()
)

/**
 * Pure analytics calculator operating strictly on persisted Room records.
 * Never fabricates metrics: rates return `null` when denominator is 0, and
 * insights only appear once minimum real-data thresholds are met.
 */
object AnalyticsEngine {

    private const val NEGLECTED_THRESHOLD_DAYS = 14L
    private const val MAX_REASONABLE_REVIEW_MS = 5L * 60L * 1_000L

    fun compute(
        labels: List<LabelWithStats>,
        allCards: List<FlashcardWithLabel>,
        reviewLogs: List<ReviewLog>,
        sessions: List<StudySession>,
        streak: StreakSummary,
        weeklyGoal: Int,
        nowMillis: Long = System.currentTimeMillis()
    ): AnalyticsSnapshot {
        val dayFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val monthFmt = SimpleDateFormat("yyyy-MM", Locale.US)
        val shortDayFmt = SimpleDateFormat("MMM d", Locale.getDefault())
        val weekdayFmt = SimpleDateFormat("EEE", Locale.getDefault())
        val fullDateFmt = SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault())
        val monthLabelFmt = SimpleDateFormat("MMM", Locale.getDefault())
        val fullMonthFmt = SimpleDateFormat("MMMM yyyy", Locale.getDefault())

        val todayCal = localNoonCalendar(nowMillis)
        val todayKey = dayFmt.format(todayCal.time)

        val logsByDay = reviewLogs.groupBy { it.dayKey }
        val logsByMonth = reviewLogs.groupBy { log ->
            if (log.dayKey.length >= 7) log.dayKey.substring(0, 7) else monthFmt.format(log.reviewedAt)
        }
        val logsByLabel = reviewLogs.groupBy { it.labelId }

        val sessionsTotalTime = sessions.sumOf { it.durationMs.coerceAtLeast(0L) }
        val logsTotalTime = reviewLogs.sumOf { it.durationMs.coerceIn(0L, MAX_REASONABLE_REVIEW_MS) }
        val totalStudyTimeMs = if (sessionsTotalTime > 0L) sessionsTotalTime else logsTotalTime

        val uniqueCardsStudied = reviewLogs.map { it.cardId }.distinct().size
            .coerceAtLeast(allCards.count { it.card.reviewCount > 0 })

        val totalCards = allCards.size
        val masteredCards = allCards.count { it.card.cardStatus == CardStatus.KNOWN }
        val learningCards = allCards.count { it.card.cardStatus == CardStatus.LEARNING }
        val newCards = allCards.count { it.card.cardStatus == CardStatus.NEW }
        val dueTodayCount = allCards.count { it.card.isDue(nowMillis) }

        val ratings = breakdownOf(reviewLogs)
        val overallRetention = ratings.accuracyPercent

        val todayLogs = logsByDay[todayKey].orEmpty()
        val todayRatings = breakdownOf(todayLogs)
        val todayStudyTimeMs = todayLogs.sumOf { it.durationMs.coerceIn(0L, MAX_REASONABLE_REVIEW_MS) }

        // Average daily study time across active study days (falls back to 0 when none)
        val activeDayCount = logsByDay.keys.size.coerceAtLeast(0)
        val avgDailyStudyTimeMs = if (activeDayCount > 0) totalStudyTimeMs / activeDayCount else 0L

        // Recall rate on previously seen/scheduled reviews (excludes first review of a card)
        val seenCardIds = mutableSetOf<Long>()
        val scheduledLogs = mutableListOf<ReviewLog>()
        for (log in reviewLogs.sortedBy { it.reviewedAt }) {
            if (!seenCardIds.add(log.cardId)) {
                scheduledLogs.add(log)
            }
        }
        val recallRate = if (scheduledLogs.isNotEmpty()) {
            val passed = scheduledLogs.count { isCorrectRating(it.rating) }
            ((passed * 100f) / scheduledLogs.size).roundToInt()
        } else {
            null
        }

        // Weekly activity (last 7 days)
        val weeklyActivity = (6 downTo 0).map { offset ->
            val cal = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -offset) }
            val key = dayFmt.format(cal.time)
            val logs = logsByDay[key].orEmpty()
            val b = breakdownOf(logs)
            ActivityBucket(
                key = key,
                label = weekdayFmt.format(cal.time).take(3),
                fullDateLabel = fullDateFmt.format(cal.time),
                reviews = logs.size,
                studyTimeMs = logs.sumOf { it.durationMs.coerceIn(0L, MAX_REASONABLE_REVIEW_MS) },
                accuracyPercent = b.accuracyPercent,
                isCurrent = offset == 0
            )
        }

        // Monthly activity (last 30 days)
        val monthlyActivity = (29 downTo 0).map { offset ->
            val cal = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -offset) }
            val key = dayFmt.format(cal.time)
            val logs = logsByDay[key].orEmpty()
            val b = breakdownOf(logs)
            ActivityBucket(
                key = key,
                label = shortDayFmt.format(cal.time),
                fullDateLabel = fullDateFmt.format(cal.time),
                reviews = logs.size,
                studyTimeMs = logs.sumOf { it.durationMs.coerceIn(0L, MAX_REASONABLE_REVIEW_MS) },
                accuracyPercent = b.accuracyPercent,
                isCurrent = offset == 0
            )
        }

        // Yearly activity (last 12 months)
        val yearlyActivity = (11 downTo 0).map { offset ->
            val cal = (todayCal.clone() as Calendar).apply {
                set(Calendar.DAY_OF_MONTH, 1)
                add(Calendar.MONTH, -offset)
            }
            val key = monthFmt.format(cal.time)
            val logs = logsByMonth[key].orEmpty()
            val b = breakdownOf(logs)
            ActivityBucket(
                key = key,
                label = monthLabelFmt.format(cal.time).take(3),
                fullDateLabel = fullMonthFmt.format(cal.time),
                reviews = logs.size,
                studyTimeMs = logs.sumOf { it.durationMs.coerceIn(0L, MAX_REASONABLE_REVIEW_MS) },
                accuracyPercent = b.accuracyPercent,
                isCurrent = offset == 0
            )
        }

        // Current week vs previous week (rolling 7 days)
        val dailyCurrent = mutableListOf<Int>()
        val dailyPrevious = mutableListOf<Int>()
        val dailyTimeCurrentMs = mutableListOf<Long>()
        val dailyTimePreviousMs = mutableListOf<Long>()
        val dayLabels = mutableListOf<String>()

        for (offset in 6 downTo 0) {
            val curCal = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -offset) }
            val prevCal = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -(offset + 7)) }
            val curLogs = logsByDay[dayFmt.format(curCal.time)].orEmpty()
            val prevLogs = logsByDay[dayFmt.format(prevCal.time)].orEmpty()
            dailyCurrent.add(curLogs.size)
            dailyPrevious.add(prevLogs.size)
            dailyTimeCurrentMs.add(curLogs.sumOf { it.durationMs.coerceIn(0L, MAX_REASONABLE_REVIEW_MS) })
            dailyTimePreviousMs.add(prevLogs.sumOf { it.durationMs.coerceIn(0L, MAX_REASONABLE_REVIEW_MS) })
            dayLabels.add(weekdayFmt.format(curCal.time).take(1))
        }

        val currentWeekReviews = dailyCurrent.sum()
        val previousWeekReviews = dailyPrevious.sum()
        val currentWeekTimeMs = dailyTimeCurrentMs.sum()
        val previousWeekTimeMs = dailyTimePreviousMs.sum()

        // 16-week GitHub-style heatmap (columns = weeks oldest->newest, rows = Mon..Sun)
        val heatmapWeeks = buildHeatmap(
            todayCal = todayCal,
            logsByDay = logsByDay,
            graceProtectedDates = streak.graceProtectedDates,
            dayFmt = dayFmt,
            fullDateFmt = fullDateFmt
        )

        // Cumulative learned & mastered cards over the last 30 days (sampled across 30 days)
        val firstReviewedDayByCard = mutableMapOf<Long, String>()
        val lastMasteredDayByCard = mutableMapOf<Long, String>()
        val sortedLogs = reviewLogs.sortedBy { it.reviewedAt }
        for (log in sortedLogs) {
            if (!firstReviewedDayByCard.containsKey(log.cardId)) {
                firstReviewedDayByCard[log.cardId] = log.dayKey
            }
            if (isCorrectRating(log.rating)) {
                lastMasteredDayByCard[log.cardId] = log.dayKey
            } else {
                lastMasteredDayByCard.remove(log.cardId)
            }
        }
        val progression30Days = (29 downTo 0).map { offset ->
            val cal = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -offset) }
            val key = dayFmt.format(cal.time)
            val learnedSoFar = firstReviewedDayByCard.values.count { it <= key }
            val masteredSoFar = lastMasteredDayByCard.values.count { it <= key }
            ProgressionPoint(
                label = shortDayFmt.format(cal.time),
                cumulativeLearned = learnedSoFar,
                cumulativeMastered = masteredSoFar
            )
        }

        // Accuracy over time (last 14 active study days)
        val accuracyOverTime = logsByDay.entries
            .sortedBy { it.key }
            .takeLast(14)
            .mapNotNull { (dayKey, logs) ->
                val b = breakdownOf(logs)
                val acc = b.accuracyPercent ?: return@mapNotNull null
                val parsedDate = try {
                    dayFmt.parse(dayKey)
                } catch (_: Exception) {
                    null
                }
                val label = if (parsedDate != null) shortDayFmt.format(parsedDate) else dayKey.takeLast(5)
                AccuracyPoint(label = label, accuracyPercent = acc, reviews = logs.size)
            }

        // Spaced-repetition 7-day due forecast
        val upcomingDue7Days = (0..6).map { dayOffset ->
            val endCal = (todayCal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, dayOffset)
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
                set(Calendar.MILLISECOND, 999)
            }
            val startCal = (todayCal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, dayOffset)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val count = if (dayOffset == 0) {
                allCards.count { it.card.nextReviewAt <= endCal.timeInMillis }
            } else {
                allCards.count {
                    it.card.nextReviewAt in startCal.timeInMillis..endCal.timeInMillis
                }
            }
            ForecastDay(
                dayLabel = if (dayOffset == 0) "Today" else weekdayFmt.format(startCal.time).take(3),
                count = count,
                isToday = dayOffset == 0
            )
        }

        // Struggling, neglected, and at-risk cards
        val strugglingCards = allCards
            .filter { it.card.lapseCount >= 1 || (it.card.reviewCount >= 2 && it.card.easeFactor < 2.15f) }
            .sortedWith(
                compareByDescending<FlashcardWithLabel> { it.card.lapseCount }
                    .thenBy { it.card.easeFactor }
            )
            .take(15)

        val neglectedCutoff = nowMillis - NEGLECTED_THRESHOLD_DAYS * SpacedRepetition.DAY_MS
        val neglectedCards = allCards
            .filter { it.card.lastReviewedAt != null && it.card.lastReviewedAt < neglectedCutoff }
            .sortedBy { it.card.lastReviewedAt }
            .take(15)

        val oneDayMs = SpacedRepetition.DAY_MS
        val atRiskCards = allCards
            .filter {
                val overdue = it.card.reviewCount > 0 && (nowMillis - it.card.nextReviewAt) >= oneDayMs
                val fragile = it.card.reviewCount > 0 && it.card.easeFactor < 2.0f && it.card.nextReviewAt <= nowMillis + oneDayMs
                overdue || fragile
            }
            .sortedBy { it.card.nextReviewAt }
            .take(15)

        // Deck performances
        val deckPerformances = labels.map { stat ->
            val deckLogs = logsByLabel[stat.label.id].orEmpty()
            val deckRatings = breakdownOf(deckLogs)
            val deckTimeMs = deckLogs.sumOf { it.durationMs.coerceIn(0L, MAX_REASONABLE_REVIEW_MS) }
            val avgTime = if (deckLogs.isNotEmpty()) deckTimeMs / deckLogs.size else 0L
            val completion = if (stat.cardCount > 0) {
                ((stat.knownCount * 100f) / stat.cardCount).roundToInt()
            } else {
                0
            }
            DeckPerformance(
                labelId = stat.label.id,
                labelName = stat.label.name,
                totalCards = stat.cardCount,
                newCards = stat.newCount,
                learningCards = stat.learningCount,
                masteredCards = stat.knownCount,
                dueCards = stat.dueCount,
                totalReviews = stat.totalReviews.coerceAtLeast(deckLogs.size),
                accuracyPercent = deckRatings.accuracyPercent,
                studyTimeMs = deckTimeMs,
                avgTimePerCardMs = avgTime,
                completionPercent = completion,
                lastReviewedAt = stat.lastReviewedAt,
                colorKey = LabelStyleDefaults.normalizeColorKey(stat.label.colorKey),
                iconKey = LabelStyleDefaults.normalizeIconKey(stat.label.iconKey)
            )
        }.sortedByDescending { it.dueCards * 10 + it.learningCards }

        val totalLabelReviews = deckPerformances.sumOf { it.totalReviews }
        val labelStudyShares = if (totalLabelReviews > 0) {
            deckPerformances
                .filter { it.totalReviews > 0 }
                .sortedByDescending { it.totalReviews }
                .map { perf ->
                    val fraction = perf.totalReviews.toFloat() / totalLabelReviews.toFloat()
                    LabelStudyShare(
                        labelId = perf.labelId,
                        labelName = perf.labelName,
                        colorKey = perf.colorKey,
                        iconKey = perf.iconKey,
                        reviews = perf.totalReviews,
                        studyTimeMs = perf.studyTimeMs,
                        cardCount = perf.totalCards,
                        shareFraction = fraction,
                        sharePercent = (fraction * 100f).roundToInt()
                    )
                }
        } else {
            emptyList()
        }

        // Intelligent real-data insights
        val insights = generateInsights(
            reviewLogs = reviewLogs,
            deckPerformances = deckPerformances,
            currentWeekReviews = currentWeekReviews,
            previousWeekReviews = previousWeekReviews,
            strugglingCount = strugglingCards.size,
            dueTodayCount = dueTodayCount,
            atRiskCount = atRiskCards.size,
            todayCal = todayCal,
            dayFmt = dayFmt
        )

        val safeWeeklyGoal = weeklyGoal.coerceAtLeast(1)

        return AnalyticsSnapshot(
            totalUniqueCardsStudied = uniqueCardsStudied,
            totalReviews = reviewLogs.size.coerceAtLeast(labels.sumOf { it.totalReviews }),
            totalSessions = sessions.size,
            totalStudyTimeMs = totalStudyTimeMs,
            totalCards = totalCards,
            masteredCards = masteredCards,
            learningCards = learningCards,
            newCards = newCards,
            dueTodayCount = dueTodayCount,
            overallRetentionPercent = overallRetention,
            avgDailyStudyTimeMs = avgDailyStudyTimeMs,
            weeklyReviews = currentWeekReviews,
            weeklyGoal = safeWeeklyGoal,
            weeklyGoalProgress = (currentWeekReviews.toFloat() / safeWeeklyGoal).coerceIn(0f, 1f),
            todayStudyTimeMs = todayStudyTimeMs,
            todayAccuracyPercent = todayRatings.accuracyPercent,
            weeklyActivity = weeklyActivity,
            monthlyActivity = monthlyActivity,
            yearlyActivity = yearlyActivity,
            heatmapWeeks = heatmapWeeks,
            weekComparison = WeekComparison(
                currentWeekReviews = currentWeekReviews,
                previousWeekReviews = previousWeekReviews,
                currentWeekTimeMs = currentWeekTimeMs,
                previousWeekTimeMs = previousWeekTimeMs,
                dailyCurrent = dailyCurrent,
                dailyPrevious = dailyPrevious,
                dailyTimeCurrentMs = dailyTimeCurrentMs,
                dailyTimePreviousMs = dailyTimePreviousMs,
                dayLabels = dayLabels
            ),
            progression30Days = progression30Days,
            ratings = ratings,
            recallRatePercent = recallRate,
            accuracyOverTime = accuracyOverTime,
            upcomingDue7Days = upcomingDue7Days,
            strugglingCards = strugglingCards,
            neglectedCards = neglectedCards,
            atRiskCards = atRiskCards,
            deckPerformances = deckPerformances,
            labelStudyShares = labelStudyShares,
            recentSessions = sessions.take(12),
            insights = insights
        )
    }

    fun computeDeckAnalytics(
        label: Label,
        cards: List<Flashcard>,
        logs: List<ReviewLog>,
        nowMillis: Long = System.currentTimeMillis()
    ): DeckAnalytics {
        val deckLogs = logs.filter { it.labelId == label.id }
        val ratings = breakdownOf(deckLogs)
        val totalTimeMs = deckLogs.sumOf { it.durationMs.coerceIn(0L, MAX_REASONABLE_REVIEW_MS) }
        val avgTimeMs = if (deckLogs.isNotEmpty()) totalTimeMs / deckLogs.size else 0L
        val known = cards.count { it.cardStatus == CardStatus.KNOWN }
        val learning = cards.count { it.cardStatus == CardStatus.LEARNING }
        val new = cards.count { it.cardStatus == CardStatus.NEW }
        val due = cards.count { it.isDue(nowMillis) }
        val completion = if (cards.isNotEmpty()) ((known * 100f) / cards.size).roundToInt() else 0
        val difficult = cards
            .filter { it.lapseCount > 0 || it.cardStatus == CardStatus.LEARNING }
            .sortedWith(compareByDescending<Flashcard> { it.lapseCount }.thenBy { it.easeFactor })
            .take(10)
        val atRisk = cards.count {
            it.reviewCount > 0 && (nowMillis - it.nextReviewAt) >= SpacedRepetition.DAY_MS
        }

        return DeckAnalytics(
            labelId = label.id,
            labelName = label.name,
            totalCards = cards.size,
            newCards = new,
            learningCards = learning,
            masteredCards = known,
            reviewDueCards = due,
            completionPercent = completion,
            accuracyPercent = ratings.accuracyPercent,
            totalReviews = deckLogs.size.coerceAtLeast(cards.sumOf { it.reviewCount }),
            totalStudyTimeMs = totalTimeMs,
            avgTimePerCardMs = avgTimeMs,
            ratings = ratings,
            difficultCards = difficult,
            atRiskCount = atRisk,
            colorKey = LabelStyleDefaults.normalizeColorKey(label.colorKey),
            iconKey = LabelStyleDefaults.normalizeIconKey(label.iconKey)
        )
    }

    private fun buildHeatmap(
        todayCal: Calendar,
        logsByDay: Map<String, List<ReviewLog>>,
        graceProtectedDates: Set<String>,
        dayFmt: SimpleDateFormat,
        fullDateFmt: SimpleDateFormat
    ): List<List<HeatmapDay>> {
        val todayKey = dayFmt.format(todayCal.time)
        // Find max daily count for dynamic intensity buckets
        val maxCount = logsByDay.values.maxOfOrNull { it.size } ?: 0

        // Align end of grid to the Sunday of the current week (Mon = 0 .. Sun = 6)
        val endCal = (todayCal.clone() as Calendar)
        val dow = endCal.get(Calendar.DAY_OF_WEEK) // Sun=1, Mon=2 .. Sat=7
        val daysSinceMonday = if (dow == Calendar.SUNDAY) 6 else dow - Calendar.MONDAY
        val mondayOfThisWeek = (todayCal.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, -daysSinceMonday)
        }
        val startCal = (mondayOfThisWeek.clone() as Calendar).apply {
            add(Calendar.WEEK_OF_YEAR, -15) // 16 columns total
        }

        val weeks = mutableListOf<List<HeatmapDay>>()
        val cursor = startCal.clone() as Calendar
        repeat(16) {
            val column = mutableListOf<HeatmapDay>()
            repeat(7) {
                val key = dayFmt.format(cursor.time)
                val isFuture = cursor.timeInMillis > todayCal.timeInMillis && key != todayKey
                val logs = if (isFuture) emptyList() else logsByDay[key].orEmpty()
                val b = breakdownOf(logs)
                val intensity = if (isFuture || logs.isEmpty() || maxCount == 0) {
                    0
                } else {
                    val ratio = logs.size.toFloat() / maxCount.toFloat()
                    when {
                        ratio <= 0.25f -> 1
                        ratio <= 0.5f -> 2
                        ratio <= 0.75f -> 3
                        else -> 4
                    }
                }
                column.add(
                    HeatmapDay(
                        dayKey = key,
                        formattedDate = fullDateFmt.format(cursor.time),
                        reviews = logs.size,
                        studyTimeMs = logs.sumOf { it.durationMs.coerceIn(0L, MAX_REASONABLE_REVIEW_MS) },
                        accuracyPercent = b.accuracyPercent,
                        intensityLevel = intensity,
                        isToday = key == todayKey,
                        isFuture = isFuture,
                        isGraceDay = key in graceProtectedDates
                    )
                )
                cursor.add(Calendar.DAY_OF_YEAR, 1)
            }
            weeks.add(column)
        }
        return weeks
    }

    private fun generateInsights(
        reviewLogs: List<ReviewLog>,
        deckPerformances: List<DeckPerformance>,
        currentWeekReviews: Int,
        previousWeekReviews: Int,
        strugglingCount: Int,
        dueTodayCount: Int,
        atRiskCount: Int,
        todayCal: Calendar,
        dayFmt: SimpleDateFormat
    ): List<StudyInsight> {
        val insights = mutableListOf<StudyInsight>()

        // 1. Week-over-week comparison (requires meaningful prior activity)
        if (previousWeekReviews >= 5 && currentWeekReviews > 0) {
            val deltaPct = (((currentWeekReviews - previousWeekReviews) * 100f) / previousWeekReviews).roundToInt()
            if (abs(deltaPct) >= 10) {
                insights.add(
                    if (deltaPct > 0) {
                        StudyInsight(
                            id = "wow_up",
                            title = "Strong weekly momentum",
                            message = "You reviewed $deltaPct% more cards this week than last week ($currentWeekReviews vs $previousWeekReviews).",
                            tone = InsightTone.POSITIVE
                        )
                    } else {
                        StudyInsight(
                            id = "wow_down",
                            title = "Lighter week so far",
                            message = "You've reviewed ${abs(deltaPct)}% fewer cards than last week ($currentWeekReviews vs $previousWeekReviews). A short session closes the gap.",
                            tone = InsightTone.INFO
                        )
                    }
                )
            }
        }

        // 2. Strongest & weakest deck (requires >= 5 reviews per deck)
        val ratedDecks = deckPerformances.filter { it.accuracyPercent != null && it.totalReviews >= 5 }
        if (ratedDecks.isNotEmpty()) {
            val strongest = ratedDecks.maxByOrNull { it.accuracyPercent ?: 0 }
            if (strongest != null && (strongest.accuracyPercent ?: 0) >= 75) {
                insights.add(
                    StudyInsight(
                        id = "strongest_deck",
                        title = "Strongest deck: ${strongest.labelName}",
                        message = "You're recalling ${strongest.accuracyPercent}% of reviews accurately across ${strongest.totalReviews} reviews.",
                        tone = InsightTone.POSITIVE
                    )
                )
            }
            val weakest = ratedDecks.minByOrNull { it.accuracyPercent ?: 100 }
            if (weakest != null && weakest.labelId != strongest?.labelId && (weakest.accuracyPercent ?: 100) < 75) {
                insights.add(
                    StudyInsight(
                        id = "weakest_deck",
                        title = "Extra focus: ${weakest.labelName}",
                        message = "Accuracy is ${weakest.accuracyPercent}% right now. Practicing this deck in small bursts can lift retention quickly.",
                        tone = InsightTone.ATTENTION
                    )
                )
            }
        }

        // 3. Most productive day of the week (requires >= 3 distinct active days & >= 15 logs)
        val activeDays = reviewLogs.map { it.dayKey }.distinct()
        if (activeDays.size >= 3 && reviewLogs.size >= 15) {
            val weekdayNameFmt = SimpleDateFormat("EEEE", Locale.getDefault())
            val byWeekday = mutableMapOf<String, Int>()
            for (log in reviewLogs) {
                val parsed = try {
                    dayFmt.parse(log.dayKey)
                } catch (_: Exception) {
                    null
                } ?: continue
                val dayName = weekdayNameFmt.format(parsed)
                byWeekday[dayName] = (byWeekday[dayName] ?: 0) + 1
            }
            val bestDay = byWeekday.maxByOrNull { it.value }
            if (bestDay != null && bestDay.value >= 5) {
                insights.add(
                    StudyInsight(
                        id = "best_weekday",
                        title = "Peak day: ${bestDay.key}",
                        message = "You've completed ${bestDay.value} total reviews on ${bestDay.key}s — your most productive study day.",
                        tone = InsightTone.INFO
                    )
                )
            }
        }

        // 4. Accuracy trend: last 15 days vs previous 15 days (requires >= 10 logs in each half)
        val cutRecent = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -14) }.timeInMillis
        val cutOld = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -29) }.timeInMillis
        val recentHalf = reviewLogs.filter { it.reviewedAt >= cutRecent }
        val prevHalf = reviewLogs.filter { it.reviewedAt in cutOld until cutRecent }
        if (recentHalf.size >= 10 && prevHalf.size >= 10) {
            val rAcc = breakdownOf(recentHalf).accuracyPercent
            val pAcc = breakdownOf(prevHalf).accuracyPercent
            if (rAcc != null && pAcc != null) {
                val diff = rAcc - pAcc
                if (diff >= 5) {
                    insights.add(
                        StudyInsight(
                            id = "acc_up",
                            title = "Accuracy climbing",
                            message = "Your recall accuracy improved by $diff% compared with the prior two weeks ($pAcc% → $rAcc%).",
                            tone = InsightTone.POSITIVE
                        )
                    )
                } else if (diff <= -8) {
                    insights.add(
                        StudyInsight(
                            id = "acc_down",
                            title = "Recall dipped recently",
                            message = "Accuracy moved from $pAcc% to $rAcc%. Consider trimming session size to reinforce tricky cards.",
                            tone = InsightTone.ATTENTION
                        )
                    )
                }
            }
        }

        // 5. Cards needing extra attention
        if (strugglingCount >= 3) {
            insights.add(
                StudyInsight(
                    id = "struggling_cards",
                    title = "$strugglingCount cards need attention",
                    message = "These cards have been missed before or have lower ease scores. Try the Difficult drill to strengthen them.",
                    tone = InsightTone.ATTENTION
                )
            )
        } else if (atRiskCount >= 3) {
            insights.add(
                StudyInsight(
                    id = "at_risk_cards",
                    title = "$atRiskCount overdue cards",
                    message = "Reviewing overdue cards soon helps lock them back into long-term memory before they fade.",
                    tone = InsightTone.ATTENTION
                )
            )
        } else if (dueTodayCount > 0 && insights.isEmpty()) {
            insights.add(
                StudyInsight(
                    id = "due_today",
                    title = "$dueTodayCount card${if (dueTodayCount == 1) "" else "s"} ready today",
                    message = "Complete today's due queue to keep your spaced repetition schedule right on track.",
                    tone = InsightTone.INFO
                )
            )
        }

        return insights.take(4)
    }

    fun breakdownOf(logs: List<ReviewLog>): RatingBreakdown {
        var again = 0
        var hard = 0
        var good = 0
        var easy = 0
        for (log in logs) {
            when (log.rating) {
                ReviewRating.AGAIN.value -> again++
                ReviewRating.HARD.value -> hard++
                ReviewRating.GOOD.value -> good++
                ReviewRating.EASY.value -> easy++
            }
        }
        return RatingBreakdown(again = again, hard = hard, good = good, easy = easy)
    }

    fun isCorrectRating(rating: String): Boolean {
        return rating == ReviewRating.GOOD.value || rating == ReviewRating.EASY.value
    }

    fun formatDuration(durationMs: Long): String {
        val totalSeconds = (durationMs / 1_000L).coerceAtLeast(0L)
        val hours = totalSeconds / 3_600L
        val minutes = (totalSeconds % 3_600L) / 60L
        val seconds = totalSeconds % 60L
        return when {
            hours > 0 -> "${hours}h ${minutes}m"
            minutes > 0 -> "${minutes}m ${seconds}s"
            else -> "${seconds}s"
        }
    }

    fun formatDurationCompact(durationMs: Long): String {
        val totalSeconds = (durationMs / 1_000L).coerceAtLeast(0L)
        val hours = totalSeconds / 3_600L
        val minutes = (totalSeconds % 3_600L) / 60L
        return when {
            hours > 0 -> "${hours}h ${minutes}m"
            minutes > 0 -> "${minutes}m"
            totalSeconds > 0 -> "${totalSeconds}s"
            else -> "0m"
        }
    }

    private fun localNoonCalendar(timestampMillis: Long): Calendar {
        return Calendar.getInstance().apply {
            timeInMillis = timestampMillis
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }
}
