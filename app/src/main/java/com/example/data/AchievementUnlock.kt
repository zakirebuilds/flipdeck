package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tracks when a user unlocked a specific achievement badge so unlock dates
 * and celebration flags survive app restarts.
 */
@Entity(tableName = "achievement_unlocks")
data class AchievementUnlock(
    @PrimaryKey val achievementId: String,
    val unlockedAt: Long,
    val celebrated: Boolean = false
)
