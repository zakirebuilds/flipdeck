package com.example.data

import kotlin.math.pow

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
        // Study (18)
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
        LabelIconOption("bookmark", "Bookmark", "Study"),
        LabelIconOption("description", "Documents", "Study"),
        LabelIconOption("spellcheck", "Grammar", "Study"),
        LabelIconOption("functions", "Algebra", "Study"),
        LabelIconOption("abc", "Vocabulary", "Study"),
        LabelIconOption("draw", "Sketch", "Study"),
        // STEM (18)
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
        LabelIconOption("satellite_alt", "Astronomy", "STEM"),
        LabelIconOption("data_object", "Data", "STEM"),
        LabelIconOption("hub", "Networks", "STEM"),
        LabelIconOption("developer_board", "Circuits", "STEM"),
        LabelIconOption("vaccines", "Immunology", "STEM"),
        LabelIconOption("medication", "Pharmacy", "STEM"),
        // Arts & Society (18)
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
        LabelIconOption("brush", "Painting", "Arts & Society"),
        LabelIconOption("headphones", "Audio", "Arts & Society"),
        LabelIconOption("piano", "Piano", "Arts & Society"),
        LabelIconOption("newspaper", "Journalism", "Arts & Society"),
        LabelIconOption("groups", "Sociology", "Arts & Society"),
        LabelIconOption("account_balance_wallet", "Accounting", "Arts & Society"),
        LabelIconOption("balance", "Ethics", "Arts & Society"),
        LabelIconOption("mic", "Speaking", "Arts & Society"),
        // Nature (18)
        LabelIconOption("forest", "Forest", "Nature"),
        LabelIconOption("park", "Parks", "Nature"),
        LabelIconOption("pets", "Animals", "Nature"),
        LabelIconOption("water_drop", "Water", "Nature"),
        LabelIconOption("wb_sunny", "Solar", "Nature"),
        LabelIconOption("nights_stay", "Night", "Nature"),
        LabelIconOption("terrain", "Geology", "Nature"),
        LabelIconOption("air", "Atmosphere", "Nature"),
        LabelIconOption("local_florist", "Botany", "Nature"),
        LabelIconOption("compost", "Soil", "Nature"),
        LabelIconOption("agriculture", "Farming", "Nature"),
        LabelIconOption("thunderstorm", "Weather", "Nature"),
        LabelIconOption("ac_unit", "Climate", "Nature"),
        LabelIconOption("landscape", "Mountains", "Nature"),
        LabelIconOption("volcano", "Volcanoes", "Nature"),
        LabelIconOption("waves", "Oceans", "Nature"),
        LabelIconOption("grass", "Meadow", "Nature"),
        LabelIconOption("spa", "Wellness", "Nature"),
        // Tech & Travel (18)
        LabelIconOption("computer", "Desktop", "Tech & Travel"),
        LabelIconOption("smartphone", "Mobile", "Tech & Travel"),
        LabelIconOption("cloud", "Cloud", "Tech & Travel"),
        LabelIconOption("security", "Security", "Tech & Travel"),
        LabelIconOption("wifi", "Wireless", "Tech & Travel"),
        LabelIconOption("router", "Routing", "Tech & Travel"),
        LabelIconOption("flight", "Aviation", "Tech & Travel"),
        LabelIconOption("directions_car", "Driving", "Tech & Travel"),
        LabelIconOption("train", "Rail", "Tech & Travel"),
        LabelIconOption("directions_boat", "Maritime", "Tech & Travel"),
        LabelIconOption("map", "Maps", "Tech & Travel"),
        LabelIconOption("place", "Places", "Tech & Travel"),
        LabelIconOption("luggage", "Luggage", "Tech & Travel"),
        LabelIconOption("hotel", "Hospitality", "Tech & Travel"),
        LabelIconOption("language", "World", "Tech & Travel"),
        LabelIconOption("key", "Access", "Tech & Travel"),
        LabelIconOption("lock", "Privacy", "Tech & Travel"),
        LabelIconOption("storage", "Storage", "Tech & Travel"),
        // General (18)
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
        LabelIconOption("workspace_premium", "Mastery", "General"),
        LabelIconOption("favorite", "Health", "General"),
        LabelIconOption("schedule", "Time", "General"),
        LabelIconOption("local_cafe", "Coffee", "General"),
        LabelIconOption("sports_soccer", "Sports", "General"),
        LabelIconOption("sports_esports", "Gaming", "General"),
        LabelIconOption("self_improvement", "Mindfulness", "General")
    )

    val ICON_CATEGORIES: List<String> = listOf(
        "Study",
        "STEM",
        "Arts & Society",
        "Nature",
        "Tech & Travel",
        "General"
    )

    private val colorMap = COLORS.associateBy { it.key }
    private val iconMap = ICONS.associateBy { it.key }
    private val hexColorRegex = Regex("^[0-9A-Fa-f]{6}$")

    val COLOR_KEYS: List<String> = COLORS.map { it.key }
    val ICON_KEYS: List<String> = ICONS.map { it.key }

    fun normalizeHexColorOrNull(raw: String?): String? {
        val trimmed = raw?.trim()?.removePrefix("#") ?: return null
        if (!hexColorRegex.matches(trimmed)) return null
        return "#${trimmed.uppercase()}"
    }

    fun isCustomColorKey(raw: String?): Boolean {
        return normalizeHexColorOrNull(raw) != null
    }

    fun normalizeColorKey(raw: String?): String {
        val trimmed = raw?.trim() ?: return DEFAULT_COLOR_KEY
        normalizeHexColorOrNull(trimmed)?.let { return it }
        val cleaned = trimmed.lowercase().replace(' ', '_')
        return if (colorMap.containsKey(cleaned)) cleaned else DEFAULT_COLOR_KEY
    }

    fun normalizeIconKey(raw: String?): String {
        val cleaned = raw?.trim()?.lowercase()?.replace(' ', '_') ?: return DEFAULT_ICON_KEY
        return if (iconMap.containsKey(cleaned)) cleaned else DEFAULT_ICON_KEY
    }

    fun isKnownColorKey(raw: String?): Boolean {
        val trimmed = raw?.trim() ?: return false
        if (isCustomColorKey(trimmed)) return true
        val cleaned = trimmed.lowercase().replace(' ', '_')
        return colorMap.containsKey(cleaned)
    }

    fun isKnownIconKey(raw: String?): Boolean {
        val cleaned = raw?.trim()?.lowercase()?.replace(' ', '_') ?: return false
        return iconMap.containsKey(cleaned)
    }

    fun colorOption(key: String?): LabelColorOption {
        val normalized = normalizeColorKey(key)
        colorMap[normalized]?.let { return it }
        val customHex = normalizeHexColorOrNull(normalized)
        if (customHex != null) {
            val rgb = customHex.substring(1).toLong(16)
            val argb = 0xFF000000L or rgb
            val darkArgb = ensureReadableDarkHex(argb)
            return LabelColorOption(
                key = customHex,
                displayName = customHex,
                hex = argb,
                darkHex = darkArgb
            )
        }
        return COLORS.first()
    }

    fun iconOption(key: String?): LabelIconOption {
        return iconMap[normalizeIconKey(key)] ?: ICONS.first()
    }

    private fun ensureReadableDarkHex(argb: Long): Long {
        val r = ((argb shr 16) and 0xFF).toInt()
        val g = ((argb shr 8) and 0xFF).toInt()
        val b = (argb and 0xFF).toInt()
        val lum = 0.2126 * linearize(r) + 0.7152 * linearize(g) + 0.0722 * linearize(b)
        if (lum >= 0.18) return argb
        // Blend dark custom colors with soft white so spines and badges remain legible on dark surfaces
        val factor = 0.58
        val nr = (r + (255 - r) * factor).toInt().coerceIn(0, 255)
        val ng = (g + (255 - g) * factor).toInt().coerceIn(0, 255)
        val nb = (b + (255 - b) * factor).toInt().coerceIn(0, 255)
        return (0xFFL shl 24) or (nr.toLong() shl 16) or (ng.toLong() shl 8) or nb.toLong()
    }

    private fun linearize(channel: Int): Double {
        val c = channel / 255.0
        return if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
    }
}
