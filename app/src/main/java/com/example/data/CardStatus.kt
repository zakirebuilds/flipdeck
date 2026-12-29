package com.example.data

/**
 * Learning status tracked for every flashcard.
 * Stored as lowercase strings in Room and JSON backups.
 */
enum class CardStatus(val value: String) {
    NEW("new"),
    LEARNING("learning"),
    KNOWN("known");

    companion object {
        fun fromValue(raw: String?): CardStatus {
            return entries.firstOrNull { it.value.equals(raw?.trim(), ignoreCase = true) } ?: NEW
        }
    }
}
