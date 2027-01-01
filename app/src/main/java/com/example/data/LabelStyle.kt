package com.example.data

import kotlin.math.roundToInt

/**
 * Pure-Kotlin catalog of label colors and study/general icon keys.
 * Supports curated preset colors and custom #RRGGBB hex colors.
 * Shared across Room entities, JSON import/export, and Compose UI.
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

    private val HEX_COLOR_REGEX = Regex("^#[0-9A-Fa-f]{6}$")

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
        // Study & Academics (20)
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
        LabelIconOption("bookmark", "Bookmarks", "Study"),
        LabelIconOption("fact_check", "Checklist", "Study"),
        LabelIconOption("spellcheck", "Grammar", "Study"),
        LabelIconOption("abc", "Vocabulary", "Study"),
        LabelIconOption("functions", "Calculus", "Study"),
        LabelIconOption("draw", "Writing", "Study"),
        LabelIconOption("co_present", "Lectures", "Study"),
        LabelIconOption("hourglass_top", "Deadlines", "Study"),
        // Science & Tech (24)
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
        LabelIconOption("vaccines", "Chemistry", "STEM"),
        LabelIconOption("data_object", "Data", "STEM"),
        LabelIconOption("hub", "Networks", "STEM"),
        LabelIconOption("satellite_alt", "Astronomy", "STEM"),
        LabelIconOption("insights", "Statistics", "STEM"),
        LabelIconOption("smart_toy", "Robotics", "STEM"),
        LabelIconOption("storage", "Databases", "STEM"),
        LabelIconOption("security", "Security", "STEM"),
        LabelIconOption("cloud", "Cloud", "STEM"),
        LabelIconOption("electric_bolt", "Circuits", "STEM"),
        LabelIconOption("bug_report", "Testing", "STEM"),
        LabelIconOption("sensors", "Signals", "STEM"),
        // Arts & Media (16)
        LabelIconOption("palette", "Art", "Arts & Media"),
        LabelIconOption("brush", "Painting", "Arts & Media"),
        LabelIconOption("color_lens", "Design", "Arts & Media"),
        LabelIconOption("music_note", "Music", "Arts & Media"),
        LabelIconOption("piano", "Piano", "Arts & Media"),
        LabelIconOption("headphones", "Audio", "Arts & Media"),
        LabelIconOption("graphic_eq", "Sound", "Arts & Media"),
        LabelIconOption("mic", "Speaking", "Arts & Media"),
        LabelIconOption("podcasts", "Podcasts", "Arts & Media"),
        LabelIconOption("theater_comedy", "Drama", "Arts & Media"),
        LabelIconOption("camera_alt", "Photography", "Arts & Media"),
        LabelIconOption("movie", "Film", "Arts & Media"),
        LabelIconOption("collections", "Gallery", "Arts & Media"),
        LabelIconOption("newspaper", "Journalism", "Arts & Media"),
        LabelIconOption("forum", "Debate", "Arts & Media"),
        LabelIconOption("sports_esports", "Games", "Arts & Media"),
        // Society & Work (14)
        LabelIconOption("gavel", "Law", "Society & Work"),
        LabelIconOption("balance", "Justice", "Society & Work"),
        LabelIconOption("business_center", "Business", "Society & Work"),
        LabelIconOption("work", "Career", "Society & Work"),
        LabelIconOption("trending_up", "Economics", "Society & Work"),
        LabelIconOption("savings", "Finance", "Society & Work"),
        LabelIconOption("account_balance_wallet", "Budget", "Society & Work"),
        LabelIconOption("storefront", "Commerce", "Society & Work"),
        LabelIconOption("groups", "People", "Society & Work"),
        LabelIconOption("handshake", "Diplomacy", "Society & Work"),
        LabelIconOption("badge", "Civics", "Society & Work"),
        LabelIconOption("policy", "Policy", "Society & Work"),
        LabelIconOption("apartment", "Urbanism", "Society & Work"),
        LabelIconOption("map", "Maps", "Society & Work"),
        // Health & Life (14)
        LabelIconOption("fitness_center", "Fitness", "Health & Life"),
        LabelIconOption("restaurant", "Cooking", "Health & Life"),
        LabelIconOption("local_cafe", "Coffee", "Health & Life"),
        LabelIconOption("healing", "Health", "Health & Life"),
        LabelIconOption("spa", "Wellness", "Health & Life"),
        LabelIconOption("self_improvement", "Mindfulness", "Health & Life"),
        LabelIconOption("bedtime", "Sleep", "Health & Life"),
        LabelIconOption("favorite", "Heart", "Health & Life"),
        LabelIconOption("pets", "Animals", "Health & Life"),
        LabelIconOption("yard", "Botany", "Health & Life"),
        LabelIconOption("water_drop", "Hydration", "Health & Life"),
        LabelIconOption("directions_car", "Driving", "Health & Life"),
        LabelIconOption("directions_bike", "Cycling", "Health & Life"),
        LabelIconOption("hiking", "Outdoors", "Health & Life"),
        // General (20)
        LabelIconOption("lightbulb", "Ideas", "General"),
        LabelIconOption("auto_awesome", "Spark", "General"),
        LabelIconOption("star", "Star", "General"),
        LabelIconOption("diamond", "Gem", "General"),
        LabelIconOption("emoji_events", "Goals", "General"),
        LabelIconOption("flag", "Milestones", "General"),
        LabelIconOption("explore", "Travel", "General"),
        LabelIconOption("flight", "Aviation", "General"),
        LabelIconOption("navigation", "Navigation", "General"),
        LabelIconOption("sports_soccer", "Sports", "General"),
        LabelIconOption("extension", "Puzzles", "General"),
        LabelIconOption("timer", "Speed", "General"),
        LabelIconOption("rocket_launch", "Projects", "General"),
        LabelIconOption("workspace_premium", "Mastery", "General"),
        LabelIconOption("whatshot", "Focus", "General"),
        LabelIconOption("key", "Keys", "General"),
        LabelIconOption("lock", "Private", "General"),
        LabelIconOption("wb_sunny", "Day", "General"),
        LabelIconOption("nights_stay", "Night", "General"),
        LabelIconOption("layers", "Stacks", "General")
    )

    val ICON_CATEGORIES: List<String> = listOf(
        "Study",
        "STEM",
        "Arts & Media",
        "Society & Work",
        "Health & Life",
        "General"
    )

    private val colorMap = COLORS.associateBy { it.key }
    private val iconMap = ICONS.associateBy { it.key }

    val COLOR_KEYS: List<String> = COLORS.map { it.key }
    val ICON_KEYS: List<String> = ICONS.map { it.key }

    fun normalizeHexColorOrNull(raw: String?): String? {
        val cleaned = raw?.trim()?.uppercase() ?: return null
        val withHash = if (cleaned.startsWith("#")) cleaned else "#$cleaned"
        return if (HEX_COLOR_REGEX.matches(withHash)) withHash else null
    }

    fun isCustomColorKey(raw: String?): Boolean {
        val cleaned = raw?.trim() ?: return false
        return HEX_COLOR_REGEX.matches(cleaned)
    }

    fun hexToArgbOrNull(raw: String?): Long? {
        val normalized = normalizeHexColorOrNull(raw) ?: return null
        val rgb = normalized.removePrefix("#").toLongOrNull(16) ?: return null
        return 0xFF000000L or rgb
    }

    fun argbToHex(argb: Long): String {
        val rgb = argb and 0xFFFFFFL
        return "#%06X".format(rgb)
    }

    fun normalizeColorKey(raw: String?): String {
        val trimmed = raw?.trim() ?: return DEFAULT_COLOR_KEY
        val lowered = trimmed.lowercase().replace(' ', '_')
        if (colorMap.containsKey(lowered)) return lowered
        val hex = normalizeHexColorOrNull(trimmed)
        if (hex != null) return hex
        return DEFAULT_COLOR_KEY
    }

    fun normalizeIconKey(raw: String?): String {
        val cleaned = raw?.trim()?.lowercase()?.replace(' ', '_') ?: return DEFAULT_ICON_KEY
        return if (iconMap.containsKey(cleaned)) cleaned else DEFAULT_ICON_KEY
    }

    fun isKnownColorKey(raw: String?): Boolean {
        val trimmed = raw?.trim() ?: return false
        val lowered = trimmed.lowercase().replace(' ', '_')
        if (colorMap.containsKey(lowered)) return true
        return HEX_COLOR_REGEX.matches(trimmed)
    }

    fun isKnownIconKey(raw: String?): Boolean {
        val cleaned = raw?.trim()?.lowercase()?.replace(' ', '_') ?: return false
        return iconMap.containsKey(cleaned)
    }

    fun colorOption(key: String?): LabelColorOption {
        val normalized = normalizeColorKey(key)
        colorMap[normalized]?.let { return it }
        val argb = hexToArgbOrNull(normalized) ?: return COLORS.first()
        val darkArgb = brightenForDarkSurfaceIfNeeded(argb)
        return LabelColorOption(
            key = normalized,
            displayName = normalized,
            hex = argb,
            darkHex = darkArgb
        )
    }

    fun iconOption(key: String?): LabelIconOption {
        return iconMap[normalizeIconKey(key)] ?: ICONS.first()
    }

    private fun brightenForDarkSurfaceIfNeeded(argb: Long): Long {
        val r = ((argb shr 16) and 0xFFL).toInt()
        val g = ((argb shr 8) and 0xFFL).toInt()
        val b = (argb and 0xFFL).toInt()
        val luma = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0
        if (luma >= 0.25) return argb
        val factor = 0.45
        val nr = (r + (255 - r) * factor).roundToInt().coerceIn(0, 255)
        val ng = (g + (255 - g) * factor).roundToInt().coerceIn(0, 255)
        val nb = (b + (255 - b) * factor).roundToInt().coerceIn(0, 255)
        return 0xFF000000L or (nr.toLong() shl 16) or (ng.toLong() shl 8) or nb.toLong()
    }
}
