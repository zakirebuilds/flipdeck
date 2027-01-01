package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import com.example.data.ThemeMode

/**
 * Calm, editorial palette specification for a theme.
 * Relies on balanced neutrals, restrained single-accent color restraint,
 * flat subtle surfaces (no muddy black wells or loud gradients), and crisp hairlines.
 */
data class CuratedThemeSpec(
    // Light mode surfaces
    val lightCanvas: Color,
    val lightCard: Color,
    val lightRecessed: Color,
    val lightChrome: Color,
    val lightBorder: Color,
    val lightInk: Color,
    val lightMuted: Color,
    val lightPrimary: Color,
    val lightSecondary: Color,
    val lightHero: Color,
    val lightHeroInk: Color,
    // Dark mode surfaces (warm/cool charcoal-slates, never harsh pitch black)
    val darkCanvas: Color,
    val darkCard: Color,
    val darkRecessed: Color,
    val darkChrome: Color,
    val darkBorder: Color,
    val darkInk: Color,
    val darkMuted: Color,
    val darkPrimary: Color,
    val darkSecondary: Color,
    val darkHero: Color,
    val darkHeroInk: Color
)

/**
 * 13 calm, carefully balanced themes:
 * - 1 standard theme visible to everyone: GitHub (default Primer Light / Dark Dimmed).
 * - 12 extra themes unlocked via hidden Advanced settings.
 */
enum class CuratedTheme(
    val key: String,
    val displayName: String,
    val subtitle: String,
    val isAdvanced: Boolean,
    val signatureMode: ThemeMode,
    val spec: CuratedThemeSpec?
) {
    // ── Standard theme (always available) ────────────────────────────────────
    GITHUB(
        key = "",
        displayName = "GitHub",
        subtitle = "",
        isAdvanced = false,
        signatureMode = ThemeMode.LIGHT,
        spec = null
    ),

    // ── Advanced themes (unlocked via hidden Advanced settings) ──────────────
    VIOLET(
        key = "violet",
        displayName = "Violet",
        subtitle = "Alabaster & muted plum",
        isAdvanced = true,
        signatureMode = ThemeMode.LIGHT,
        spec = CuratedThemeSpec(
            lightCanvas = Color(0xFFF5F4F7),
            lightCard = Color(0xFFFFFFFF),
            lightRecessed = Color(0xFFECEBF0),
            lightChrome = Color(0xFFFAF9FB),
            lightBorder = Color(0xFFE2DFE8),
            lightInk = Color(0xFF1C1B22),
            lightMuted = Color(0xFF615E6B),
            lightPrimary = Color(0xFF4F4378),
            lightSecondary = Color(0xFF6B6285),
            lightHero = Color(0xFFECE9F2),
            lightHeroInk = Color(0xFF1E1B29),
            darkCanvas = Color(0xFF1B1A20),
            darkCard = Color(0xFF24232B),
            darkRecessed = Color(0xFF201F27),
            darkChrome = Color(0xFF1F1E26),
            darkBorder = Color(0xFF32303B),
            darkInk = Color(0xFFF0EFF2),
            darkMuted = Color(0xFFA7A3B2),
            darkPrimary = Color(0xFFB5A9DE),
            darkSecondary = Color(0xFFA59DBF),
            darkHero = Color(0xFF2C2A36),
            darkHeroInk = Color(0xFFF1EFF5)
        )
    ),
    NEON(
        key = "neon",
        displayName = "Neon",
        subtitle = "Carbon slate & cobalt",
        isAdvanced = true,
        signatureMode = ThemeMode.DARK,
        spec = CuratedThemeSpec(
            lightCanvas = Color(0xFFF3F4F8),
            lightCard = Color(0xFFFFFFFF),
            lightRecessed = Color(0xFFE9EBF2),
            lightChrome = Color(0xFFF8F9FC),
            lightBorder = Color(0xFFDCE0EC),
            lightInk = Color(0xFF191C26),
            lightMuted = Color(0xFF5A6073),
            lightPrimary = Color(0xFF3E52B5),
            lightSecondary = Color(0xFF556A8A),
            lightHero = Color(0xFFE7EAF5),
            lightHeroInk = Color(0xFF191F38),
            darkCanvas = Color(0xFF17181E),
            darkCard = Color(0xFF21232C),
            darkRecessed = Color(0xFF1C1E26),
            darkChrome = Color(0xFF1B1C23),
            darkBorder = Color(0xFF303340),
            darkInk = Color(0xFFEEF0F6),
            darkMuted = Color(0xFFA0A5B8),
            darkPrimary = Color(0xFF8C9DF2),
            darkSecondary = Color(0xFF8FAAC0),
            darkHero = Color(0xFF282B36),
            darkHeroInk = Color(0xFFF2F4FA)
        )
    ),
    LAVENDER(
        key = "lavender",
        displayName = "Lavender",
        subtitle = "Iris paper & wisteria",
        isAdvanced = true,
        signatureMode = ThemeMode.LIGHT,
        spec = CuratedThemeSpec(
            lightCanvas = Color(0xFFF4F3F8),
            lightCard = Color(0xFFFFFFFF),
            lightRecessed = Color(0xFFEBE9F2),
            lightChrome = Color(0xFFFAF9FC),
            lightBorder = Color(0xFFDFDCE9),
            lightInk = Color(0xFF201F2E),
            lightMuted = Color(0xFF605D75),
            lightPrimary = Color(0xFF58508A),
            lightSecondary = Color(0xFF726B94),
            lightHero = Color(0xFFECEAF4),
            lightHeroInk = Color(0xFF221F3B),
            darkCanvas = Color(0xFF1B1B24),
            darkCard = Color(0xFF252531),
            darkRecessed = Color(0xFF20202A),
            darkChrome = Color(0xFF1F1F29),
            darkBorder = Color(0xFF343445),
            darkInk = Color(0xFFF0EFF5),
            darkMuted = Color(0xFFA8A6BA),
            darkPrimary = Color(0xFFB5B0DE),
            darkSecondary = Color(0xFFACA7CC),
            darkHero = Color(0xFF2C2C3B),
            darkHeroInk = Color(0xFFF3F2F8)
        )
    ),

    // ── Advanced themes (unlocked via hidden Advanced settings) ──────────────
    SAKURA(
        key = "sakura",
        displayName = "Sakura",
        subtitle = "Washi cream & rosewood",
        isAdvanced = true,
        signatureMode = ThemeMode.LIGHT,
        spec = CuratedThemeSpec(
            lightCanvas = Color(0xFFF8F4F3),
            lightCard = Color(0xFFFFFFFF),
            lightRecessed = Color(0xFFF0EAE8),
            lightChrome = Color(0xFFFCF9F8),
            lightBorder = Color(0xFFE4DAD7),
            lightInk = Color(0xFF2B2021),
            lightMuted = Color(0xFF6E5C5E),
            lightPrimary = Color(0xFF964A58),
            lightSecondary = Color(0xFF8C646A),
            lightHero = Color(0xFFF3E9E8),
            lightHeroInk = Color(0xFF331F22),
            darkCanvas = Color(0xFF1F1A1B),
            darkCard = Color(0xFF292224),
            darkRecessed = Color(0xFF241E20),
            darkChrome = Color(0xFF231E1F),
            darkBorder = Color(0xFF3B3134),
            darkInk = Color(0xFFF4EEEF),
            darkMuted = Color(0xFFB5A4A7),
            darkPrimary = Color(0xFFD99CA6),
            darkSecondary = Color(0xFFC4A2A8),
            darkHero = Color(0xFF32292C),
            darkHeroInk = Color(0xFFF7F2F3)
        )
    ),
    SKY(
        key = "sky",
        displayName = "Sky",
        subtitle = "Overcast linen & fjord",
        isAdvanced = true,
        signatureMode = ThemeMode.LIGHT,
        spec = CuratedThemeSpec(
            lightCanvas = Color(0xFFF2F5F7),
            lightCard = Color(0xFFFFFFFF),
            lightRecessed = Color(0xFFE7EDF1),
            lightChrome = Color(0xFFF8FAFB),
            lightBorder = Color(0xFFD8E0E6),
            lightInk = Color(0xFF19232B),
            lightMuted = Color(0xFF566570),
            lightPrimary = Color(0xFF2F5E7C),
            lightSecondary = Color(0xFF507285),
            lightHero = Color(0xFFE6EEF3),
            lightHeroInk = Color(0xFF162733),
            darkCanvas = Color(0xFF171D22),
            darkCard = Color(0xFF20282F),
            darkRecessed = Color(0xFF1B2228),
            darkChrome = Color(0xFF1B2127),
            darkBorder = Color(0xFF2F3A44),
            darkInk = Color(0xFFEDF2F5),
            darkMuted = Color(0xFF9EAAB5),
            darkPrimary = Color(0xFF8CB4CC),
            darkSecondary = Color(0xFF95AEBF),
            darkHero = Color(0xFF27313A),
            darkHeroInk = Color(0xFFF1F5F8)
        )
    ),
    FOREST(
        key = "forest",
        displayName = "Forest",
        subtitle = "Sage linen & cedar",
        isAdvanced = true,
        signatureMode = ThemeMode.DARK,
        spec = CuratedThemeSpec(
            lightCanvas = Color(0xFFF2F5F2),
            lightCard = Color(0xFFFFFFFF),
            lightRecessed = Color(0xFFE7ECE7),
            lightChrome = Color(0xFFF8FAF8),
            lightBorder = Color(0xFFD7E0D7),
            lightInk = Color(0xFF1B241E),
            lightMuted = Color(0xFF56665C),
            lightPrimary = Color(0xFF315E48),
            lightSecondary = Color(0xFF567360),
            lightHero = Color(0xFFE6EEE8),
            lightHeroInk = Color(0xFF1A2B22),
            darkCanvas = Color(0xFF171D19),
            darkCard = Color(0xFF202923),
            darkRecessed = Color(0xFF1B231E),
            darkChrome = Color(0xFF1A211D),
            darkBorder = Color(0xFF303D35),
            darkInk = Color(0xFFEDF2EE),
            darkMuted = Color(0xFF9FAEA4),
            darkPrimary = Color(0xFF86B89A),
            darkSecondary = Color(0xFF98B5A0),
            darkHero = Color(0xFF27332C),
            darkHeroInk = Color(0xFFF1F6F2)
        )
    ),
    SUNSET(
        key = "sunset",
        displayName = "Sunset",
        subtitle = "Sandstone & muted clay",
        isAdvanced = true,
        signatureMode = ThemeMode.LIGHT,
        spec = CuratedThemeSpec(
            lightCanvas = Color(0xFFF7F2ED),
            lightCard = Color(0xFFFFFDFA),
            lightRecessed = Color(0xFFEEE6DE),
            lightChrome = Color(0xFFFCF8F5),
            lightBorder = Color(0xFFE2D6CB),
            lightInk = Color(0xFF2B201A),
            lightMuted = Color(0xFF6E5D52),
            lightPrimary = Color(0xFFA0513A),
            lightSecondary = Color(0xFF91684E),
            lightHero = Color(0xFFF2E7DD),
            lightHeroInk = Color(0xFF331F16),
            darkCanvas = Color(0xFF1F1A17),
            darkCard = Color(0xFF2A231F),
            darkRecessed = Color(0xFF241E1B),
            darkChrome = Color(0xFF231E1B),
            darkBorder = Color(0xFF3D332D),
            darkInk = Color(0xFFF4EFEA),
            darkMuted = Color(0xFFB5A59B),
            darkPrimary = Color(0xFFD9957B),
            darkSecondary = Color(0xFFC9A68B),
            darkHero = Color(0xFF332B26),
            darkHeroInk = Color(0xFFF7F2EE)
        )
    ),
    ESPRESSO(
        key = "espresso",
        displayName = "Espresso",
        subtitle = "Unbleached oat & walnut",
        isAdvanced = true,
        signatureMode = ThemeMode.LIGHT,
        spec = CuratedThemeSpec(
            lightCanvas = Color(0xFFF3EEE7),
            lightCard = Color(0xFFFFFDF9),
            lightRecessed = Color(0xFFE8E1D6),
            lightChrome = Color(0xFFF9F6F1),
            lightBorder = Color(0xFFDCD3C5),
            lightInk = Color(0xFF261F18),
            lightMuted = Color(0xFF695D50),
            lightPrimary = Color(0xFF664730),
            lightSecondary = Color(0xFF82664E),
            lightHero = Color(0xFFEAE2D6),
            lightHeroInk = Color(0xFF2B2017),
            darkCanvas = Color(0xFF1D1A17),
            darkCard = Color(0xFF27231F),
            darkRecessed = Color(0xFF221E1B),
            darkChrome = Color(0xFF211E1A),
            darkBorder = Color(0xFF3A342E),
            darkInk = Color(0xFFF3EEE8),
            darkMuted = Color(0xFFB2A699),
            darkPrimary = Color(0xFFCBA989),
            darkSecondary = Color(0xFFBCA48E),
            darkHero = Color(0xFF302B26),
            darkHeroInk = Color(0xFFF6F2ED)
        )
    ),
    OCEAN(
        key = "ocean",
        displayName = "Ocean",
        subtitle = "Sea mist & mineral teal",
        isAdvanced = true,
        signatureMode = ThemeMode.DARK,
        spec = CuratedThemeSpec(
            lightCanvas = Color(0xFFF0F5F5),
            lightCard = Color(0xFFFFFFFF),
            lightRecessed = Color(0xFFE5EDED),
            lightChrome = Color(0xFFF7FAFA),
            lightBorder = Color(0xFFD4E0E0),
            lightInk = Color(0xFF162426),
            lightMuted = Color(0xFF526669),
            lightPrimary = Color(0xFF235F66),
            lightSecondary = Color(0xFF476D7A),
            lightHero = Color(0xFFE4EEEE),
            lightHeroInk = Color(0xFF142A2E),
            darkCanvas = Color(0xFF161E20),
            darkCard = Color(0xFF1F2A2D),
            darkRecessed = Color(0xFF1A2427),
            darkChrome = Color(0xFF1A2326),
            darkBorder = Color(0xFF2E3E42),
            darkInk = Color(0xFFECF2F3),
            darkMuted = Color(0xFF9BAEB0),
            darkPrimary = Color(0xFF7CB8BA),
            darkSecondary = Color(0xFF8EB0C2),
            darkHero = Color(0xFF263438),
            darkHeroInk = Color(0xFFF0F6F7)
        )
    ),
    GOLD(
        key = "gold",
        displayName = "Gold",
        subtitle = "Parchment & antique brass",
        isAdvanced = true,
        signatureMode = ThemeMode.LIGHT,
        spec = CuratedThemeSpec(
            lightCanvas = Color(0xFFF5F1E8),
            lightCard = Color(0xFFFFFEF9),
            lightRecessed = Color(0xFFEBE5D6),
            lightChrome = Color(0xFFFAF7F1),
            lightBorder = Color(0xFFDDD5C3),
            lightInk = Color(0xFF262115),
            lightMuted = Color(0xFF69604B),
            lightPrimary = Color(0xFF7E6126),
            lightSecondary = Color(0xFF8C7346),
            lightHero = Color(0xFFEDE6D5),
            lightHeroInk = Color(0xFF2E2613),
            darkCanvas = Color(0xFF1D1B16),
            darkCard = Color(0xFF28251E),
            darkRecessed = Color(0xFF22201A),
            darkChrome = Color(0xFF211F1A),
            darkBorder = Color(0xFF3C372D),
            darkInk = Color(0xFFF4F0E7),
            darkMuted = Color(0xFFB3AA95),
            darkPrimary = Color(0xFFD0B270),
            darkSecondary = Color(0xFFC2AE82),
            darkHero = Color(0xFF312D24),
            darkHeroInk = Color(0xFFF7F4EC)
        )
    ),
    EMERALD(
        key = "emerald",
        displayName = "Emerald",
        subtitle = "Eucalyptus & cypress",
        isAdvanced = true,
        signatureMode = ThemeMode.DARK,
        spec = CuratedThemeSpec(
            lightCanvas = Color(0xFFF0F5F2),
            lightCard = Color(0xFFFFFFFF),
            lightRecessed = Color(0xFFE4EDE8),
            lightChrome = Color(0xFFF7FAF8),
            lightBorder = Color(0xFFD4E1DA),
            lightInk = Color(0xFF16241D),
            lightMuted = Color(0xFF52665B),
            lightPrimary = Color(0xFF246146),
            lightSecondary = Color(0xFF457061),
            lightHero = Color(0xFFE4EEE8),
            lightHeroInk = Color(0xFF152B21),
            darkCanvas = Color(0xFF161F1B),
            darkCard = Color(0xFF1F2B26),
            darkRecessed = Color(0xFF1A2520),
            darkChrome = Color(0xFF19231F),
            darkBorder = Color(0xFF2E3F38),
            darkInk = Color(0xFFECF3EF),
            darkMuted = Color(0xFF9BAFA5),
            darkPrimary = Color(0xFF7CBA9B),
            darkSecondary = Color(0xFF8CB5A5),
            darkHero = Color(0xFF26352E),
            darkHeroInk = Color(0xFFF0F7F3)
        )
    ),
    SILVER(
        key = "silver",
        displayName = "Silver",
        subtitle = "Gallery stone & graphite",
        isAdvanced = true,
        signatureMode = ThemeMode.LIGHT,
        spec = CuratedThemeSpec(
            lightCanvas = Color(0xFFF2F2F4),
            lightCard = Color(0xFFFFFFFF),
            lightRecessed = Color(0xFFE7E7EB),
            lightChrome = Color(0xFFF8F8FA),
            lightBorder = Color(0xFFDADAE0),
            lightInk = Color(0xFF1A1C20),
            lightMuted = Color(0xFF5D6068),
            lightPrimary = Color(0xFF343942),
            lightSecondary = Color(0xFF5C626E),
            lightHero = Color(0xFFE8E9ED),
            lightHeroInk = Color(0xFF1B1E24),
            darkCanvas = Color(0xFF1A1B1E),
            darkCard = Color(0xFF24262B),
            darkRecessed = Color(0xFF1F2024),
            darkChrome = Color(0xFF1E1F23),
            darkBorder = Color(0xFF34373F),
            darkInk = Color(0xFFEEEFF2),
            darkMuted = Color(0xFFA4A8B2),
            darkPrimary = Color(0xFFC4C8D0),
            darkSecondary = Color(0xFFA2A8B4),
            darkHero = Color(0xFF2B2D33),
            darkHeroInk = Color(0xFFF2F3F6)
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
            val matched = fromKeyOrNull(value) ?: return GITHUB
            return if (matched.isAdvanced && !advancedUnlocked) GITHUB else matched
        }
    }
}

internal fun bestOnColor(bg: Color): Color {
    val lBg = bg.luminance().toDouble()
    val darkInk = Color(0xFF141218)
    val lightInk = Color(0xFFFCFBFA)
    val contrastDark = (lBg + 0.05) / (darkInk.luminance().toDouble() + 0.05)
    val contrastLight = (lightInk.luminance().toDouble() + 0.05) / (lBg + 0.05)
    return if (contrastDark >= contrastLight) darkInk else lightInk
}

internal fun buildCuratedColorScheme(theme: CuratedTheme, darkTheme: Boolean): ColorScheme {
    val s = theme.spec ?: error("Use default LightColorScheme/DarkColorScheme for Violet")
    val errorLight = Color(0xFFA13D4D)
    val errorDark = Color(0xFFDC949F)

    return if (darkTheme) {
        val primaryContainer = lerp(s.darkCard, s.darkPrimary, 0.20f)
        val secondaryContainer = lerp(s.darkCard, s.darkSecondary, 0.18f)
        darkColorScheme(
            primary = s.darkPrimary,
            onPrimary = bestOnColor(s.darkPrimary),
            primaryContainer = primaryContainer,
            onPrimaryContainer = lerp(s.darkPrimary, Color.White, 0.60f),
            secondary = s.darkSecondary,
            onSecondary = bestOnColor(s.darkSecondary),
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = lerp(s.darkSecondary, Color.White, 0.60f),
            tertiary = s.darkSecondary,
            onTertiary = bestOnColor(s.darkSecondary),
            tertiaryContainer = secondaryContainer,
            onTertiaryContainer = lerp(s.darkSecondary, Color.White, 0.60f),
            error = errorDark,
            onError = Color(0xFF3E1018),
            errorContainer = lerp(s.darkCard, errorDark, 0.20f),
            onErrorContainer = Color(0xFFF7DDE1),
            background = s.darkCanvas,
            onBackground = s.darkInk,
            surface = s.darkCanvas,
            onSurface = s.darkInk,
            surfaceVariant = lerp(s.darkCard, s.darkInk, 0.08f),
            onSurfaceVariant = s.darkMuted,
            surfaceContainerLowest = s.darkCard,
            surfaceContainerLow = s.darkRecessed,
            surfaceContainer = s.darkChrome,
            surfaceContainerHigh = lerp(s.darkCard, s.darkInk, 0.07f),
            surfaceContainerHighest = lerp(s.darkCard, s.darkInk, 0.13f),
            outline = lerp(s.darkBorder, s.darkMuted, 0.35f),
            outlineVariant = s.darkBorder
        )
    } else {
        val primaryContainer = lerp(Color.White, s.lightPrimary, 0.12f)
        val secondaryContainer = lerp(Color.White, s.lightSecondary, 0.12f)
        lightColorScheme(
            primary = s.lightPrimary,
            onPrimary = bestOnColor(s.lightPrimary),
            primaryContainer = primaryContainer,
            onPrimaryContainer = lerp(s.lightPrimary, Color.Black, 0.40f),
            secondary = s.lightSecondary,
            onSecondary = bestOnColor(s.lightSecondary),
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = lerp(s.lightSecondary, Color.Black, 0.38f),
            tertiary = s.lightSecondary,
            onTertiary = bestOnColor(s.lightSecondary),
            tertiaryContainer = secondaryContainer,
            onTertiaryContainer = lerp(s.lightSecondary, Color.Black, 0.38f),
            error = errorLight,
            onError = Color(0xFFFFF8F8),
            errorContainer = lerp(Color.White, errorLight, 0.12f),
            onErrorContainer = Color(0xFF4C1620),
            background = s.lightCanvas,
            onBackground = s.lightInk,
            surface = s.lightCanvas,
            onSurface = s.lightInk,
            surfaceVariant = s.lightRecessed,
            onSurfaceVariant = s.lightMuted,
            surfaceContainerLowest = s.lightCard,
            surfaceContainerLow = s.lightRecessed,
            surfaceContainer = s.lightChrome,
            surfaceContainerHigh = lerp(s.lightRecessed, s.lightBorder, 0.35f),
            surfaceContainerHighest = lerp(s.lightRecessed, s.lightBorder, 0.65f),
            outline = lerp(s.lightBorder, s.lightMuted, 0.28f),
            outlineVariant = s.lightBorder
        )
    }
}

internal fun buildCuratedStudyColors(theme: CuratedTheme, darkTheme: Boolean): StudyColors {
    val s = theme.spec ?: error("Use default LightStudyColors/DarkStudyColors for Violet")
    val errorLight = Color(0xFFA13D4D)
    val errorDark = Color(0xFFDC949F)
    val knewLight = Color(0xFF3E6B55)
    val knewDark = Color(0xFF8CBAA3)
    val bookmarkLight = Color(0xFF8A6238)
    val bookmarkDark = Color(0xFFD2AE84)

    val hero = if (darkTheme) s.darkHero else s.lightHero
    val heroInk = if (darkTheme) s.darkHeroInk else s.lightHeroInk
    val heroAccent = if (darkTheme) s.darkPrimary else s.lightPrimary
    val heroMuted = lerp(heroInk, hero, 0.34f)
    val heroTrack = lerp(hero, heroInk, 0.16f)
    val heroButton = heroAccent
    val heatBase = if (darkTheme) s.darkRecessed else s.lightRecessed
    val heatPeak = heroAccent

    return StudyColors(
        again = if (darkTheme) errorDark else errorLight,
        againContainer = if (darkTheme) lerp(s.darkCard, errorDark, 0.18f) else lerp(Color.White, errorLight, 0.11f),
        onAgainContainer = if (darkTheme) Color(0xFFF7DDE1) else Color(0xFF4C1620),
        knew = if (darkTheme) knewDark else knewLight,
        knewContainer = if (darkTheme) lerp(s.darkCard, knewDark, 0.18f) else lerp(Color.White, knewLight, 0.11f),
        onKnewContainer = if (darkTheme) Color(0xFFDCEEE5) else Color(0xFF193828),
        bookmark = if (darkTheme) bookmarkDark else bookmarkLight,
        bookmarkContainer = if (darkTheme) lerp(s.darkCard, bookmarkDark, 0.18f) else lerp(Color.White, bookmarkLight, 0.11f),
        onBookmarkContainer = if (darkTheme) Color(0xFFF2E5D7) else Color(0xFF422A12),
        info = if (darkTheme) s.darkSecondary else s.lightSecondary,
        infoContainer = if (darkTheme) lerp(s.darkCard, s.darkSecondary, 0.18f) else lerp(Color.White, s.lightSecondary, 0.11f),
        onInfoContainer = if (darkTheme) lerp(s.darkSecondary, Color.White, 0.60f) else lerp(s.lightSecondary, Color.Black, 0.38f),
        heroContainer = hero,
        heroContainerTop = hero,
        onHero = heroInk,
        heroMuted = heroMuted,
        heroAccent = heroAccent,
        heroTrack = heroTrack,
        heroComplete = if (darkTheme) knewDark else knewLight,
        heroButton = heroButton,
        onHeroButton = bestOnColor(heroButton),
        heatmapLevels = listOf(
            heatBase,
            lerp(heatBase, heatPeak, 0.25f),
            lerp(heatBase, heatPeak, 0.50f),
            lerp(heatBase, heatPeak, 0.75f),
            heatPeak
        ),
        isDark = darkTheme
    )
}

internal fun applyAmoledOverride(base: ColorScheme): ColorScheme {
    return base.copy(
        background = Color.Black,
        surface = Color.Black,
        surfaceContainerLowest = Color(0xFF0C0C10),
        surfaceContainerLow = Color(0xFF08080B),
        surfaceContainer = Color(0xFF0A0A0E),
        surfaceContainerHigh = Color(0xFF16161C),
        surfaceContainerHighest = Color(0xFF22222A),
        outline = Color(0xFF42424E),
        outlineVariant = Color(0xFF25252E)
    )
}

internal fun applyAmoledStudyOverride(base: StudyColors): StudyColors {
    return base.copy(
        heroContainer = Color(0xFF050508),
        heroContainerTop = Color(0xFF050508),
        onHero = Color(0xFFF4F3F6),
        heroMuted = Color(0xFFADAAB8),
        heroTrack = Color(0xFF2B2A34),
        heatmapLevels = base.heatmapLevels.mapIndexed { index, color ->
            if (index == 0) Color(0xFF121216) else color
        }
    )
}
