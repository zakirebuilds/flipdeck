package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents a label (formerly deck) saved on the device.
 * Each flashcard belongs to exactly one label.
 */
@Entity(tableName = "labels")
data class Label(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis(),
    val colorKey: String = LabelStyleDefaults.DEFAULT_COLOR_KEY,
    val iconKey: String = LabelStyleDefaults.DEFAULT_ICON_KEY
)
