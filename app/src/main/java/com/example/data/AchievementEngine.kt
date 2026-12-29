package com.example.data

enum class AchievementCategory {
    CONSISTENCY,
    VOLUME,
    MASTERY,
    FOCUS
}

data class AchievementDefinition(
    val id: String,
    val title: String,
    val description: String,
    val target: Int,
    val category: AchievementCategory
)

data class AchievementStatus(
    val definition: AchievementDefinition,
    val current: Int,
    val isUnlocked: Boolean,
    val unlockedAt: Long? = null,
    val celebrated: Boolean = false
) {
    val progress: Float
        get() = (current.toFloat() / definition.target.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
}

/**
 * Real-data achievement catalog. Unlock status is computed strictly from persisted
 * Room sessions, review logs, cards, and streak history.
 */
object AchievementEngine {

    val CATALOG: List<AchievementDefinition> = listOf(
        AchievementDefinition(
            id = "first_steps",
            title = "First Steps",
            description = "Complete your first study session.",
            target = 1,
            category = AchievementCategory.FOCUS
        ),
        AchievementDefinition(
            id = "streak_3",
            title = "Momentum",
            description = "Build a 3-day study streak.",
            target = 3,
            category = AchievementCategory.CONSISTENCY
        ),
        AchievementDefinition(
            id = "streak_7",
            title = "Consistent Learner",
            description = "Study for 7 consecutive days.",
            target = 7,
            category = AchievementCategory.CONSISTENCY
        ),
        AchievementDefinition(
            id = "streak_14",
            title = "Two-Week Rhythm",
            description = "Maintain a 14-day study streak.",
            target = 14,
            category = AchievementCategory.CONSISTENCY
        ),
        AchievementDefinition(
            id = "streak_30",
            title = "Dedicated",
            description = "Study for 30 days in a row.",
            target = 30,
            category = AchievementCategory.CONSISTENCY
        ),
        AchievementDefinition(
            id = "streak_100",
            title = "Centurion",
            description = "Reach a 100-day study streak.",
            target = 100,
            category = AchievementCategory.CONSISTENCY
        ),
        AchievementDefinition(
            id = "reviewer_50",
            title = "Getting Warm",
            description = "Review 50 flashcards.",
            target = 50,
            category = AchievementCategory.VOLUME
        ),
        AchievementDefinition(
            id = "reviewer_500",
            title = "Knowledge Seeker",
            description = "Review 500 flashcards.",
            target = 500,
            category = AchievementCategory.VOLUME
        ),
        AchievementDefinition(
            id = "master_10",
            title = "Sharpening Up",
            description = "Master 10 flashcards.",
            target = 10,
            category = AchievementCategory.MASTERY
        ),
        AchievementDefinition(
            id = "master_100",
            title = "Master",
            description = "Master 100 flashcards.",
            target = 100,
            category = AchievementCategory.MASTERY
        ),
        AchievementDefinition(
            id = "marathon",
            title = "Marathon",
            description = "Complete a session of 20+ cards or 10+ minutes.",
            target = 1,
            category = AchievementCategory.FOCUS
        ),
        AchievementDefinition(
            id = "perfect_recall",
            title = "Perfect Recall",
            description = "Score 100% accuracy on a 5+ card session.",
            target = 1,
            category = AchievementCategory.MASTERY
        ),
        AchievementDefinition(
            id = "curator",
            title = "Curator",
            description = "Organize 3 decks that each contain cards.",
            target = 3,
            category = AchievementCategory.VOLUME
        ),
        AchievementDefinition(
            id = "time_30m",
            title = "Focused Half-Hour",
            description = "Spend 30 minutes studying.",
            target = 30,
            category = AchievementCategory.FOCUS
        ),
        AchievementDefinition(
            id = "time_2h",
            title = "Deep Scholar",
            description = "Spend 2 hours studying.",
            target = 120,
            category = AchievementCategory.FOCUS
        )
    )

    fun evaluate(
        labels: List<LabelWithStats>,
        overall: OverallProgressStats,
        streak: StreakSummary,
        reviewLogsCount: Int,
        sessions: List<StudySession>,
        existingUnlocks: List<AchievementUnlock>
    ): List<AchievementStatus> {
        val unlockMap = existingUnlocks.associateBy { it.achievementId }
        val completedSessions = sessions.filter { it.isCompleted }
        val totalReviews = reviewLogsCount.coerceAtLeast(overall.totalReviews)
        val bestStreak = streak.bestStreak.coerceAtLeast(streak.currentStreak)
        val nonEmptyDecks = labels.count { it.cardCount > 0 }
        val hasMarathon = completedSessions.any {
            it.cardsCompleted >= 20 || it.durationMs >= 10L * 60L * 1_000L
        }
        val hasPerfectRecall = completedSessions.any {
            it.totalReviews >= 5 && it.incorrectCount == 0 && it.correctCount == it.totalReviews
        }
        val totalStudyMinutes = (sessions.sumOf { it.durationMs.coerceAtLeast(0L) } / 60_000L).toInt()

        return CATALOG.map { def ->
            val current = when (def.id) {
                "first_steps" -> completedSessions.size
                "streak_3" -> bestStreak
                "streak_7" -> bestStreak
                "streak_14" -> bestStreak
                "streak_30" -> bestStreak
                "streak_100" -> bestStreak
                "reviewer_50" -> totalReviews
                "reviewer_500" -> totalReviews
                "master_10" -> overall.knownCount
                "master_100" -> overall.knownCount
                "marathon" -> if (hasMarathon) 1 else 0
                "perfect_recall" -> if (hasPerfectRecall) 1 else 0
                "curator" -> nonEmptyDecks
                "time_30m" -> totalStudyMinutes
                "time_2h" -> totalStudyMinutes
                else -> 0
            }
            val saved = unlockMap[def.id]
            val unlocked = saved != null || current >= def.target
            AchievementStatus(
                definition = def,
                current = current.coerceAtMost(def.target),
                isUnlocked = unlocked,
                unlockedAt = saved?.unlockedAt,
                celebrated = saved?.celebrated ?: false
            )
        }
    }
}
