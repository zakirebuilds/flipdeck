package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class DailyChartPoint(
    val dayKey: String,
    val shortLabel: String,
    val count: Int,
    val isToday: Boolean
)

data class StreakSummary(
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val reviewedToday: Int = 0,
    val last30Days: List<DailyChartPoint> = emptyList(),
    val graceDaysUsed: Int = 0,
    val graceDayAvailable: Boolean = true,
    val graceProtectedDates: Set<String> = emptySet(),
    val activeDayKeys: Set<String> = emptySet(),
    val totalActiveDays: Int = 0,
    val reachedMilestones: List<Int> = emptyList(),
    val nextMilestone: Int = 3
)

/**
 * Pure helper computing current/best study streaks, transparent grace-day protection,
 * streak milestones, and the 30-day review series from [DailyReviewCount] rows stored in Room.
 *
 * Grace-day rule (transparent & deterministic):
 * When [graceDayEnabled] is true, at most 1 missed single calendar day within any
 * rolling 7-day window keeps the active streak alive if the day immediately before
 * the gap had at least 1 review.
 */
object StreakCalculator {

    val MILESTONES = listOf(3, 7, 14, 30, 60, 100, 365)

    fun compute(
        counts: List<DailyReviewCount>,
        nowMillis: Long = System.currentTimeMillis(),
        graceDayEnabled: Boolean = true
    ): StreakSummary {
        val countMap = counts.associate { it.dayKey to it.count }
        val dayFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val shortFormatter = SimpleDateFormat("MMM d", Locale.getDefault())

        val todayCal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val todayKey = dayFormatter.format(todayCal.time)
        val reviewedToday = countMap[todayKey] ?: 0
        val activeKeys = counts.filter { it.count > 0 }.map { it.dayKey }.toSet()

        // Current streak walking backwards from today (or yesterday if today hasn't started yet)
        val streakCal = (todayCal.clone() as Calendar)
        val startGapAllowed = reviewedToday == 0
        if (startGapAllowed) {
            streakCal.add(Calendar.DAY_OF_YEAR, -1)
        }

        var currentStreak = 0
        var graceDaysUsedInStreak = 0
        val graceProtectedDates = mutableSetOf<String>()
        val recentGraceUsedDates = mutableListOf<Int>() // day index offsets used for grace

        var dayOffset = 0
        while (true) {
            val key = dayFormatter.format(streakCal.time)
            val count = countMap[key] ?: 0
            if (count > 0) {
                currentStreak++
                streakCal.add(Calendar.DAY_OF_YEAR, -1)
                dayOffset++
            } else if (graceDayEnabled) {
                // Check if the day immediately before this gap was active AND no grace day was used within 7 days
                val prevCal = (streakCal.clone() as Calendar).apply {
                    add(Calendar.DAY_OF_YEAR, -1)
                }
                val prevKey = dayFormatter.format(prevCal.time)
                val prevCount = countMap[prevKey] ?: 0
                val graceUsedRecently = recentGraceUsedDates.any { used -> (dayOffset - used) < 7 }

                if (prevCount > 0 && !graceUsedRecently && currentStreak > 0) {
                    graceDaysUsedInStreak++
                    recentGraceUsedDates.add(dayOffset)
                    graceProtectedDates.add(key)
                    // Advance past the protected gap day without inflating the active-day count
                    streakCal.add(Calendar.DAY_OF_YEAR, -1)
                    dayOffset++
                } else if (currentStreak == 0 && startGapAllowed) {
                    // Yesterday was missed too: only allow if 2 days ago was active (1 missed day = yesterday)
                    // Do not count a grace day unless there's at least 1 active day right before yesterday.
                    if (prevCount > 0 && !graceUsedRecently) {
                        graceDaysUsedInStreak++
                        recentGraceUsedDates.add(dayOffset)
                        graceProtectedDates.add(key)
                        streakCal.add(Calendar.DAY_OF_YEAR, -1)
                        dayOffset++
                    } else {
                        break
                    }
                } else {
                    break
                }
            } else {
                break
            }

            // Safety cap (10 years)
            if (dayOffset > 3650) break
        }

        // Determine if grace day is currently available for the last 7 calendar days
        val graceUsedLast7 = graceProtectedDates.any { protectedKey ->
            val pDate = try {
                dayFormatter.parse(protectedKey)
            } catch (_: Exception) {
                null
            } ?: return@any false
            val pCal = Calendar.getInstance().apply {
                time = pDate
                set(Calendar.HOUR_OF_DAY, 12)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val diffDays = ((todayCal.timeInMillis - pCal.timeInMillis) / SpacedRepetition.DAY_MS).toInt()
            diffDays in 0..6
        }

        // Best streak across all recorded active days (strict consecutive active days)
        val sortedActiveDays = activeKeys.sorted()
        var bestStreak = 0
        var run = 0
        var previousDate: Date? = null
        for (dayKey in sortedActiveDays) {
            val parsed = try {
                dayFormatter.parse(dayKey)
            } catch (_: Exception) {
                null
            } ?: continue
            if (previousDate == null) {
                run = 1
            } else {
                val cal = Calendar.getInstance().apply {
                    time = previousDate
                    add(Calendar.DAY_OF_YEAR, 1)
                }
                run = if (dayFormatter.format(cal.time) == dayKey) run + 1 else 1
            }
            if (run > bestStreak) bestStreak = run
            previousDate = parsed
        }
        if (currentStreak > bestStreak) {
            bestStreak = currentStreak
        }

        // Last 30 days ordered oldest -> newest (today at index 29)
        val last30 = mutableListOf<DailyChartPoint>()
        val pointCal = (todayCal.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, -29)
        }
        repeat(30) { idx ->
            val key = dayFormatter.format(pointCal.time)
            last30.add(
                DailyChartPoint(
                    dayKey = key,
                    shortLabel = shortFormatter.format(pointCal.time),
                    count = countMap[key] ?: 0,
                    isToday = idx == 29
                )
            )
            pointCal.add(Calendar.DAY_OF_YEAR, 1)
        }

        val reachedMilestones = MILESTONES.filter { bestStreak >= it }
        val nextMilestone = MILESTONES.firstOrNull { currentStreak < it } ?: MILESTONES.last()

        return StreakSummary(
            currentStreak = currentStreak,
            bestStreak = bestStreak,
            reviewedToday = reviewedToday,
            last30Days = last30,
            graceDaysUsed = graceDaysUsedInStreak,
            graceDayAvailable = graceDayEnabled && !graceUsedLast7,
            graceProtectedDates = graceProtectedDates,
            activeDayKeys = activeKeys,
            totalActiveDays = activeKeys.size,
            reachedMilestones = reachedMilestones,
            nextMilestone = nextMilestone
        )
    }

    /**
     * Returns the highest milestone strictly reached by [currentStreak], or null if < 3.
     */
    fun highestMilestoneReached(streakDays: Int): Int? {
        return MILESTONES.lastOrNull { streakDays >= it }
    }
}
