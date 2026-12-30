package com.example.data

/**
 * Pure-Kotlin catalog of label colors and study/general icon keys.
 * Shared across Room entities, JSON import/export, offline AI prompts, and Compose UI.
 */
data class LabelColorOption(
    val key: String,
    val displayName: String,
    val hex: Long,
    val darkHex: Long = hex
)

data class LabelIconOption(
    val key: String,
    val displayName: String,
    val category: String
)

object LabelStyleDefaults {
    const val DEFAULT_COLOR_KEY = "teal"
    const val DEFAULT_ICON_KEY = "menu_book"

    val COLORS: List<LabelColorOption> = listOf(
        LabelColorOption("teal", "Teal", 0xFF0E7C76, 0xFF56CFC6),
        LabelColorOption("indigo", "Indigo", 0xFF4F46E5, 0xFF818CF8),
        LabelColorOption("coral", "Coral", 0xFFE05A47, 0xFFFF8A7A),
        LabelColorOption("amber", "Amber", 0xFFD97706, 0xFFFBBF24),
        LabelColorOption("emerald", "Emerald", 0xFF059669, 0xFF34D399),
        LabelColorOption("rose", "Rose", 0xFFE11D48, 0xFFFB7185),
        LabelColorOption("violet", "Violet", 0xFF7C3AED, 0xFFA78BFA),
        LabelColorOption("sky", "Sky", 0xFF0284C7, 0xFF38BDF8),
        LabelColorOption("orange", "Orange", 0xFFEA580C, 0xFFFB923C),
        LabelColorOption("lime", "Lime", 0xFF65A30D, 0xFFA3E635),
        LabelColorOption("pink", "Pink", 0xFFDB2777, 0xFFF472B6),
        LabelColorOption("cyan", "Cyan", 0xFF0891B2, 0xFF22D3EE),
        LabelColorOption("brown", "Terracotta", 0xFF9A5B3A, 0xFFD29572),
        LabelColorOption("slate", "Slate", 0xFF475569, 0xFF94A3B8)
    )

    val ICONS: List<LabelIconOption> = listOf(
        // Study & Academics
        LabelIconOption("menu_book", "Reading", "Study"),
        LabelIconOption("school", "School", "Study"),
        LabelIconOption("account_balance", "History", "Study"),
        LabelIconOption("calculate", "Math", "Study"),
        LabelIconOption("translate", "Languages", "Study"),
        LabelIconOption("edit_note", "Notes", "Study"),
        LabelIconOption("quiz", "Quiz", "Study"),
        LabelIconOption("style", "Flashcards", "Study"),
        LabelIconOption("auto_stories", "Literature", "Study"),
        LabelIconOption("history_edu", "Essays", "Study"),
        LabelIconOption("library_books", "Library", "Study"),
        LabelIconOption("assignment", "Exams", "Study"),
        // Science & Tech
        LabelIconOption("science", "Science", "STEM"),
        LabelIconOption("biotech", "Biology", "STEM"),
        LabelIconOption("code", "Coding", "STEM"),
        LabelIconOption("terminal", "Systems", "STEM"),
        LabelIconOption("memory", "Hardware", "STEM"),
        LabelIconOption("engineering", "Engineering", "STEM"),
        LabelIconOption("architecture", "Architecture", "STEM"),
        LabelIconOption("medical_services", "Medicine", "STEM"),
        LabelIconOption("psychology", "Psychology", "STEM"),
        LabelIconOption("public", "Geography", "STEM"),
        LabelIconOption("eco", "Ecology", "STEM"),
        LabelIconOption("bolt", "Physics", "STEM"),
        // Arts, Society & Business
        LabelIconOption("palette", "Art", "Arts & Society"),
        LabelIconOption("music_note", "Music", "Arts & Society"),
        LabelIconOption("gavel", "Law", "Arts & Society"),
        LabelIconOption("business_center", "Business", "Arts & Society"),
        LabelIconOption("trending_up", "Economics", "Arts & Society"),
        LabelIconOption("savings", "Finance", "Arts & Society"),
        LabelIconOption("theater_comedy", "Drama", "Arts & Society"),
        LabelIconOption("camera_alt", "Photography", "Arts & Society"),
        LabelIconOption("movie", "Film", "Arts & Society"),
        LabelIconOption("forum", "Debate", "Arts & Society"),
        // General & Lifestyle
        LabelIconOption("lightbulb", "Ideas", "General"),
        LabelIconOption("auto_awesome", "Favorites", "General"),
        LabelIconOption("star", "Star", "General"),
        LabelIconOption("emoji_events", "Goals", "General"),
        LabelIconOption("flag", "Milestones", "General"),
        LabelIconOption("explore", "Travel", "General"),
        LabelIconOption("fitness_center", "Fitness", "General"),
        LabelIconOption("restaurant", "Cooking", "General"),
        LabelIconOption("extension", "Puzzles", "General"),
        LabelIconOption("timer", "Speed", "General"),
        LabelIconOption("rocket_launch", "Projects", "General"),
        LabelIconOption("workspace_premium", "Mastery", "General")
    )

    val ICON_CATEGORIES: List<String> = listOf("Study", "STEM", "Arts & Society", "General")

    private val colorMap = COLORS.associateBy { it.key }
    private val iconMap = ICONS.associateBy { it.key }

    val COLOR_KEYS: List<String> = COLORS.map { it.key }
    val ICON_KEYS: List<String> = ICONS.map { it.key }

    fun normalizeColorKey(raw: String?): String {
        val cleaned = raw?.trim()?.lowercase()?.replace(' ', '_') ?: return DEFAULT_COLOR_KEY
        return if (colorMap.containsKey(cleaned)) cleaned else DEFAULT_COLOR_KEY
    }

    fun normalizeIconKey(raw: String?): String {
        val cleaned = raw?.trim()?.lowercase()?.replace(' ', '_') ?: return DEFAULT_ICON_KEY
        return if (iconMap.containsKey(cleaned)) cleaned else DEFAULT_ICON_KEY
    }

    fun isKnownColorKey(raw: String?): Boolean {
        val cleaned = raw?.trim()?.lowercase()?.replace(' ', '_') ?: return false
        return colorMap.containsKey(cleaned)
    }

    fun isKnownIconKey(raw: String?): Boolean {
        val cleaned = raw?.trim()?.lowercase()?.replace(' ', '_') ?: return false
        return iconMap.containsKey(cleaned)
    }

    fun colorOption(key: String?): LabelColorOption {
        return colorMap[normalizeColorKey(key)] ?: COLORS.first()
    }

    fun iconOption(key: String?): LabelIconOption {
        return iconMap[normalizeIconKey(key)] ?: ICONS.first()
    }
}
