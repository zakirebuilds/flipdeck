package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/**
 * Palette definition supporting both light and dark modes.
 */
data class CuratedThemeSpec(
    val lightCanvas: Color,
    val lightCard: Color,
    val lightInk: Color,
    val lightMuted: Color,
    val lightPrimary: Color,
    val lightSecondary: Color,
    val darkCanvas: Color,
    val darkCard: Color,
    val darkInk: Color,
    val darkMuted: Color,
    val darkPrimary: Color,
    val darkSecondary: Color
)

/**
 * Single flat list of 12 curated app themes:
 * - 3 standard themes visible to everyone: Violet (default), Neon, and Lavender.
 * - 9 extra themes unlocked through hidden Advanced settings.
 */
enum class CuratedTheme(
    val key: String,
    val displayName: String,
    val subtitle: String,
    val isAdvanced: Boolean,
    val spec: CuratedThemeSpec?
) {
    // ── Standard themes (always available) ───────────────────────────────────
    VIOLET(
        key = "",
        displayName = "Violet",
        subtitle = "Default deep purple",
        isAdvanced = false,
        spec = null
    ),
    NEON(
        key = "neon",
        displayName = "Neon",
        subtitle = "Magenta & cyan glow",
        isAdvanced = false,
        spec = CuratedThemeSpec(
            lightCanvas = Color(0xFFF4EFFA),
            lightCard = Color(0xFFFFFFFF),
            lightInk = Color(0xFF170E24),
            lightMuted = Color(0xFF5D4C73),
            lightPrimary = Color(0xFFD61F7A),
            lightSecondary = Color(0xFF0099A8),
            darkCanvas = Color(0xFF0A0B14),
            darkCard = Color(0xFF141524),
            darkInk = Color(0xFFF6F2FF),
            darkMuted = Color(0xFF9F9BBC),
            darkPrimary = Color(0xFFFF4DA6),
            darkSecondary = Color(0xFF2DE2E6)
        )
    ),
    LAVENDER(
        key = "lavender",
        displayName = "Lavender",
        subtitle = "Airy periwinkle & pearl",
        isAdvanced = false,
        spec = CuratedThemeSpec(
            lightCanvas = Color(0xFFF2F2FA),
            lightCard = Color(0xFFFFFFFF),
            lightInk = Color(0xFF18182E),
            lightMuted = Color(0xFF5B5B78),
            lightPrimary = Color(0xFF5D57B8),
            lightSecondary = Color(0xFF8372CC),
            darkCanvas = Color(0xFF10101C),
            darkCard = Color(0xFF1A1A2B),
            darkInk = Color(0xFFF0F0FA),
            darkMuted = Color(0xFFA7A7C7),
            darkPrimary = Color(0xFFB8B2F7),
            darkSecondary = Color(0xFFCBB2F5)
        )
    ),

    // ── Advanced themes (unlocked via hidden Advanced settings) ──────────────
    SAKURA(
        key = "sakura",
        displayName = "Sakura",
        subtitle = "Blossom pink & rose",
        isAdvanced = true,
        spec = CuratedThemeSpec(
            lightCanvas = Color(0xFFFAF2F4),
            lightCard = Color(0xFFFFFFFF),
            lightInk = Color(0xFF2A161C),
            lightMuted = Color(0xFF73565F),
            lightPrimary = Color(0xFFC24D74),
            lightSecondary = Color(0xFF9F5F80),
            darkCanvas = Color(0xFF191014),
            darkCard = Color(0xFF26191F),
            darkInk = Color(0xFFFBF0F3),
            darkMuted = Color(0xFFC2A7B0),
            darkPrimary = Color(0xFFF4A3BD),
            darkSecondary = Color(0xFFDAA4BE)
        )
    ),
    SKY(
        key = "sky",
        displayName = "Sky",
        subtitle = "Glacial blue & frost",
        isAdvanced = true,
        spec = CuratedThemeSpec(
            lightCanvas = Color(0xFFF0F4F8),
            lightCard = Color(0xFFFFFFFF),
            lightInk = Color(0xFF121C26),
            lightMuted = Color(0xFF526273),
            lightPrimary = Color(0xFF2B6BA6),
            lightSecondary = Color(0xFF4B89A8),
            darkCanvas = Color(0xFF0E141C),
            darkCard = Color(0xFF17212C),
            darkInk = Color(0xFFEDF4FA),
            darkMuted = Color(0xFF9EB0C2),
            darkPrimary = Color(0xFF8CC4F4),
            darkSecondary = Color(0xFF8DD0E0)
        )
    ),
    FOREST(
        key = "forest",
        displayName = "Forest",
        subtitle = "Sage green & pine",
        isAdvanced = true,
        spec = CuratedThemeSpec(
            lightCanvas = Color(0xFFF2F6F2),
            lightCard = Color(0xFFFFFFFF),
            lightInk = Color(0xFF142117),
            lightMuted = Color(0xFF506354),
            lightPrimary = Color(0xFF2F6F4E),
            lightSecondary = Color(0xFF5B8A5E),
            darkCanvas = Color(0xFF0E1510),
            darkCard = Color(0xFF17221A),
            darkInk = Color(0xFFECF4ED),
            darkMuted = Color(0xFF9FB3A3),
            darkPrimary = Color(0xFF8CCF9F),
            darkSecondary = Color(0xFFA8C98F)
        )
    ),
    SUNSET(
        key = "sunset",
        displayName = "Sunset",
        subtitle = "Warm coral & peach",
        isAdvanced = true,
        spec = CuratedThemeSpec(
            lightCanvas = Color(0xFFFAF3EE),
            lightCard = Color(0xFFFFFFFF),
            lightInk = Color(0xFF2B1810),
            lightMuted = Color(0xFF73594C),
            lightPrimary = Color(0xFFC45B3B),
            lightSecondary = Color(0xFFD18647),
            darkCanvas = Color(0xFF1A110E),
            darkCard = Color(0xFF261A16),
            darkInk = Color(0xFFFAF0EB),
            darkMuted = Color(0xFFC2A89C),
            darkPrimary = Color(0xFFF4A485),
            darkSecondary = Color(0xFFF2C28B)
        )
    ),
    ESPRESSO(
        key = "espresso",
        displayName = "Espresso",
        subtitle = "Cocoa & warm linen",
        isAdvanced = true,
        spec = CuratedThemeSpec(
            lightCanvas = Color(0xFFF6F1EA),
            lightCard = Color(0xFFFFFDF9),
            lightInk = Color(0xFF241B14),
            lightMuted = Color(0xFF6B5B4E),
            lightPrimary = Color(0xFF7A5236),
            lightSecondary = Color(0xFFA37B54),
            darkCanvas = Color(0xFF15110E),
            darkCard = Color(0xFF221C17),
            darkInk = Color(0xFFF5EFE8),
            darkMuted = Color(0xFFB8A99A),
            darkPrimary = Color(0xFFD9B28C),
            darkSecondary = Color(0xFFC9A67E)
        )
    ),
    OCEAN(
        key = "ocean",
        displayName = "Ocean",
        subtitle = "Sea teal & aqua",
        isAdvanced = true,
        spec = CuratedThemeSpec(
            lightCanvas = Color(0xFFEEF6F6),
            lightCard = Color(0xFFFFFFFF),
            lightInk = Color(0xFF0E2122),
            lightMuted = Color(0xFF4B6668),
            lightPrimary = Color(0xFF0F767B),
            lightSecondary = Color(0xFF3E919C),
            darkCanvas = Color(0xFF0C1517),
            darkCard = Color(0xFF142225),
            darkInk = Color(0xFFEAF5F5),
            darkMuted = Color(0xFF98B5B8),
            darkPrimary = Color(0xFF76D3D8),
            darkSecondary = Color(0xFF8ECAE6)
        )
    ),
    GOLD(
        key = "gold",
        displayName = "Gold",
        subtitle = "Warm honey & slate",
        isAdvanced = true,
        spec = CuratedThemeSpec(
            lightCanvas = Color(0xFFFAF5EA),
            lightCard = Color(0xFFFFFDF7),
            lightInk = Color(0xFF241D10),
            lightMuted = Color(0xFF6B6049),
            lightPrimary = Color(0xFFA67617),
            lightSecondary = Color(0xFF5F6C9E),
            darkCanvas = Color(0xFF14120C),
            darkCard = Color(0xFF211D14),
            darkInk = Color(0xFFF9F3E6),
            darkMuted = Color(0xFFBDB39B),
            darkPrimary = Color(0xFFECC570),
            darkSecondary = Color(0xFFA5B2E6)
        )
    ),
    EMERALD(
        key = "emerald",
        displayName = "Emerald",
        subtitle = "Deep green & amber",
        isAdvanced = true,
        spec = CuratedThemeSpec(
            lightCanvas = Color(0xFFEFF5F1),
            lightCard = Color(0xFFFFFFFF),
            lightInk = Color(0xFF121F17),
            lightMuted = Color(0xFF4D6355),
            lightPrimary = Color(0xFF15803D),
            lightSecondary = Color(0xFFB45309),
            darkCanvas = Color(0xFF0B120E),
            darkCard = Color(0xFF142019),
            darkInk = Color(0xFFECF7EF),
            darkMuted = Color(0xFF99B8A3),
            darkPrimary = Color(0xFF4ADE80),
            darkSecondary = Color(0xFFF59E0B)
        )
    ),
    SILVER(
        key = "silver",
        displayName = "Silver",
        subtitle = "Calm monochrome",
        isAdvanced = true,
        spec = CuratedThemeSpec(
            lightCanvas = Color(0xFFF3F4F6),
            lightCard = Color(0xFFFFFFFF),
            lightInk = Color(0xFF16181D),
            lightMuted = Color(0xFF5C626E),
            lightPrimary = Color(0xFF3E4656),
            lightSecondary = Color(0xFF677185),
            darkCanvas = Color(0xFF101216),
            darkCard = Color(0xFF1A1D24),
            darkInk = Color(0xFFF1F3F7),
            darkMuted = Color(0xFFA4ACB8),
            darkPrimary = Color(0xFFC7CFDE),
            darkSecondary = Color(0xFFA1ADC2)
        )
    );

    companion object {
        val STANDARD_THEMES: List<CuratedTheme> = entries.filter { !it.isAdvanced }
        val ADVANCED_THEMES: List<CuratedTheme> = entries.filter { it.isAdvanced }

        private val LEGACY_ALIASES = mapOf(
            "cyberpunk_neon" to NEON,
            "lavender_cloud" to LAVENDER,
            "sakura_mist" to SAKURA,
            "nordic_sky" to SKY,
            "forest_moss" to FOREST,
            "sunset_apricot" to SUNSET,
            "espresso_cream" to ESPRESSO,
            "ocean_tide" to OCEAN,
            "golden_hour" to GOLD,
            "emerald_dungeon" to EMERALD,
            "moonlit_silver" to SILVER
        )

        fun fromKeyOrNull(value: String?): CuratedTheme? {
            if (value.isNullOrBlank()) return null
            val normalized = value.trim().lowercase()
            return entries.firstOrNull { it.key == normalized } ?: LEGACY_ALIASES[normalized]
        }

        fun resolveForSettings(value: String?, advancedUnlocked: Boolean): CuratedTheme {
            val matched = fromKeyOrNull(value) ?: return VIOLET
            return if (matched.isAdvanced && !advancedUnlocked) VIOLET else matched
        }
    }
}

internal fun buildCuratedColorScheme(theme: CuratedTheme, darkTheme: Boolean): ColorScheme {
    val s = theme.spec ?: error("Use default LightColorScheme/DarkColorScheme for Violet")
    return if (darkTheme) {
        val primaryContainer = lerp(s.darkCanvas, s.darkPrimary, 0.24f)
        val secondaryContainer = lerp(s.darkCanvas, s.darkSecondary, 0.22f)
        darkColorScheme(
            primary = s.darkPrimary,
            onPrimary = lerp(s.darkCanvas, Color.Black, 0.25f),
            primaryContainer = primaryContainer,
            onPrimaryContainer = lerp(s.darkPrimary, Color.White, 0.72f),
            secondary = s.darkSecondary,
            onSecondary = lerp(s.darkCanvas, Color.Black, 0.25f),
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = lerp(s.darkSecondary, Color.White, 0.72f),
            tertiary = s.darkSecondary,
            onTertiary = lerp(s.darkCanvas, Color.Black, 0.25f),
            tertiaryContainer = secondaryContainer,
            onTertiaryContainer = lerp(s.darkSecondary, Color.White, 0.72f),
            error = BerryRoseDark,
            onError = Color(0xFF430C20),
            errorContainer = BerryRoseContainerDark,
            onErrorContainer = OnBerryRoseContainerDark,
            background = s.darkCanvas,
            onBackground = s.darkInk,
            surface = s.darkCanvas,
            onSurface = s.darkInk,
            surfaceVariant = lerp(s.darkCard, s.darkInk, 0.08f),
            onSurfaceVariant = s.darkMuted,
            surfaceContainerLowest = s.darkCard,
            surfaceContainerLow = lerp(s.darkCanvas, s.darkCard, 0.55f),
            surfaceContainer = s.darkCard,
            surfaceContainerHigh = lerp(s.darkCard, s.darkInk, 0.07f),
            surfaceContainerHighest = lerp(s.darkCard, s.darkInk, 0.13f),
            outline = lerp(s.darkCard, s.darkMuted, 0.42f),
            outlineVariant = lerp(s.darkCard, s.darkInk, 0.12f)
        )
    } else {
        val primaryContainer = lerp(Color.White, s.lightPrimary, 0.15f)
        val secondaryContainer = lerp(Color.White, s.lightSecondary, 0.15f)
        lightColorScheme(
            primary = s.lightPrimary,
            onPrimary = Color(0xFFFAF9FC),
            primaryContainer = primaryContainer,
            onPrimaryContainer = lerp(s.lightPrimary, Color.Black, 0.48f),
            secondary = s.lightSecondary,
            onSecondary = Color(0xFFFAF9FC),
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = lerp(s.lightSecondary, Color.Black, 0.45f),
            tertiary = s.lightSecondary,
            onTertiary = Color(0xFFFAF9FC),
            tertiaryContainer = secondaryContainer,
            onTertiaryContainer = lerp(s.lightSecondary, Color.Black, 0.45f),
            error = BerryRose,
            onError = Color(0xFFFAF7FF),
            errorContainer = BerryRoseContainer,
            onErrorContainer = OnBerryRoseContainer,
            background = s.lightCanvas,
            onBackground = s.lightInk,
            surface = s.lightCanvas,
            onSurface = s.lightInk,
            surfaceVariant = lerp(s.lightCanvas, s.lightPrimary, 0.09f),
            onSurfaceVariant = s.lightMuted,
            surfaceContainerLowest = s.lightCard,
            surfaceContainerLow = lerp(s.lightCanvas, s.lightPrimary, 0.04f),
            surfaceContainer = s.lightCard,
            surfaceContainerHigh = lerp(s.lightCanvas, s.lightPrimary, 0.09f),
            surfaceContainerHighest = lerp(s.lightCanvas, s.lightPrimary, 0.14f),
            outline = lerp(s.lightCanvas, s.lightMuted, 0.35f),
            outlineVariant = lerp(s.lightCanvas, s.lightMuted, 0.18f)
        )
    }
}

internal fun buildCuratedStudyColors(theme: CuratedTheme, darkTheme: Boolean): StudyColors {
    val s = theme.spec ?: error("Use default LightStudyColors/DarkStudyColors for Violet")
    val heroBase = if (darkTheme) lerp(s.darkCanvas, s.darkPrimary, 0.18f) else lerp(s.lightInk, s.lightPrimary, 0.32f)
    val heroTop = lerp(heroBase, if (darkTheme) s.darkPrimary else s.lightPrimary, 0.24f)
    val heroAccent = if (darkTheme) s.darkPrimary else lerp(s.lightPrimary, Color.White, 0.68f)
    val heatBase = if (darkTheme) s.darkCard else s.lightCanvas
    val heatPeak = if (darkTheme) s.darkPrimary else s.lightPrimary

    return StudyColors(
        again = if (darkTheme) BerryRoseDark else BerryRose,
        againContainer = if (darkTheme) BerryRoseContainerDark else BerryRoseContainer,
        onAgainContainer = if (darkTheme) OnBerryRoseContainerDark else OnBerryRoseContainer,
        knew = if (darkTheme) s.darkPrimary else s.lightPrimary,
        knewContainer = if (darkTheme) lerp(s.darkCanvas, s.darkPrimary, 0.24f) else lerp(Color.White, s.lightPrimary, 0.14f),
        onKnewContainer = if (darkTheme) lerp(s.darkPrimary, Color.White, 0.72f) else lerp(s.lightPrimary, Color.Black, 0.45f),
        bookmark = if (darkTheme) s.darkSecondary else s.lightSecondary,
        bookmarkContainer = if (darkTheme) lerp(s.darkCanvas, s.darkSecondary, 0.22f) else lerp(Color.White, s.lightSecondary, 0.14f),
        onBookmarkContainer = if (darkTheme) lerp(s.darkSecondary, Color.White, 0.72f) else lerp(s.lightSecondary, Color.Black, 0.45f),
        info = if (darkTheme) s.darkSecondary else s.lightSecondary,
        infoContainer = if (darkTheme) lerp(s.darkCanvas, s.darkSecondary, 0.20f) else lerp(Color.White, s.lightSecondary, 0.12f),
        onInfoContainer = if (darkTheme) lerp(s.darkSecondary, Color.White, 0.72f) else lerp(s.lightSecondary, Color.Black, 0.45f),
        heroContainer = heroBase,
        heroContainerTop = heroTop,
        onHero = Color(0xFFF8F7FC),
        heroMuted = Color(0xFFD5CFE0),
        heroAccent = heroAccent,
        heroTrack = lerp(heroBase, Color.White, 0.18f),
        heroComplete = heroAccent,
        heroButton = if (darkTheme) lerp(s.darkPrimary, Color.Black, 0.30f) else s.lightPrimary,
        onHeroButton = Color(0xFFFAF9FC),
        heatmapLevels = listOf(
            lerp(heatBase, heatPeak, 0.08f),
            lerp(heatBase, heatPeak, 0.26f),
            lerp(heatBase, heatPeak, 0.48f),
            lerp(heatBase, heatPeak, 0.74f),
            heatPeak
        ),
        isDark = darkTheme
    )
}

internal fun applyAmoledOverride(base: ColorScheme): ColorScheme {
    return base.copy(
        background = Color.Black,
        surface = Color.Black,
        surfaceContainerLowest = Color(0xFF060608),
        surfaceContainerLow = Color(0xFF030305),
        surfaceContainer = Color(0xFF08080B),
        surfaceContainerHigh = Color(0xFF101015),
        surfaceContainerHighest = Color(0xFF18181F),
        outline = Color(0xFF343440),
        outlineVariant = Color(0xFF202029)
    )
}

internal fun applyAmoledStudyOverride(base: StudyColors): StudyColors {
    return base.copy(
        heroContainer = Color(0xFF050507),
        heroContainerTop = lerp(Color.Black, base.heroAccent, 0.16f),
        heatmapLevels = base.heatmapLevels.mapIndexed { index, color ->
            if (index == 0) Color(0xFF0D0D12) else color
        }
    )
}
