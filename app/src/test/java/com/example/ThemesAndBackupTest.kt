package com.example

import androidx.compose.ui.graphics.Color
import com.example.data.AppSettings
import com.example.data.BackupJsonCodec
import com.example.data.BackupParseResult
import com.example.data.BackupSettings
import com.example.data.CardStatus
import com.example.data.ExportScope
import com.example.data.Flashcard
import com.example.data.Label
import com.example.data.LabelStyleDefaults
import com.example.data.ThemeMode
import com.example.ui.theme.CuratedTheme
import com.example.ui.theme.applyAmoledOverride
import com.example.ui.theme.applyAmoledStudyOverride
import com.example.ui.theme.buildCuratedColorScheme
import com.example.ui.theme.buildCuratedStudyColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ThemesAndBackupTest {

    @Test
    fun `13 unified themes put github in standard and all 12 existing themes in advanced with valid palettes`() {
        assertEquals(13, CuratedTheme.entries.size)
        assertEquals(13, CuratedTheme.entries.map { it.key }.toSet().size)
        assertEquals(listOf(CuratedTheme.GITHUB), CuratedTheme.STANDARD_THEMES)
        assertEquals(12, CuratedTheme.ADVANCED_THEMES.size)

        // Default GitHub has no custom spec (uses base Primer Light / Dark Dimmed palette)
        assertEquals("", CuratedTheme.GITHUB.key)
        assertNull(CuratedTheme.GITHUB.spec)
        assertEquals("violet", CuratedTheme.VIOLET.key)
        assertTrue(CuratedTheme.VIOLET.isAdvanced)

        // Gating: GitHub works without Advanced, every other theme falls back to GitHub
        assertEquals(CuratedTheme.GITHUB, CuratedTheme.resolveForSettings("", advancedUnlocked = false))
        assertEquals(CuratedTheme.GITHUB, CuratedTheme.resolveForSettings("violet", advancedUnlocked = false))
        assertEquals(CuratedTheme.GITHUB, CuratedTheme.resolveForSettings("neon", advancedUnlocked = false))
        assertEquals(CuratedTheme.GITHUB, CuratedTheme.resolveForSettings("lavender", advancedUnlocked = false))
        assertEquals(CuratedTheme.GITHUB, CuratedTheme.resolveForSettings("sakura", advancedUnlocked = false))
        assertEquals(CuratedTheme.VIOLET, CuratedTheme.resolveForSettings("violet", advancedUnlocked = true))
        assertEquals(CuratedTheme.NEON, CuratedTheme.resolveForSettings("neon", advancedUnlocked = true))
        assertEquals(CuratedTheme.LAVENDER, CuratedTheme.resolveForSettings("lavender", advancedUnlocked = true))
        assertEquals(CuratedTheme.SAKURA, CuratedTheme.resolveForSettings("sakura", advancedUnlocked = true))

        // Legacy key aliases map cleanly
        assertEquals(CuratedTheme.NEON, CuratedTheme.fromKeyOrNull("cyberpunk_neon"))
        assertEquals(CuratedTheme.LAVENDER, CuratedTheme.fromKeyOrNull("lavender_cloud"))
        assertEquals(CuratedTheme.SKY, CuratedTheme.fromKeyOrNull("nordic_sky"))
        assertNull(CuratedTheme.fromKeyOrNull("missing"))

        for (theme in CuratedTheme.entries.filter { it.spec != null }) {
            assertEquals(theme, CuratedTheme.fromKeyOrNull(theme.key))
            val spec = theme.spec!!
            val light = buildCuratedColorScheme(theme, darkTheme = false)
            val dark = buildCuratedColorScheme(theme, darkTheme = true)
            assertEquals(spec.lightPrimary, light.primary)
            assertEquals(spec.darkPrimary, dark.primary)

            val lightStudy = buildCuratedStudyColors(theme, darkTheme = false)
            val darkStudy = buildCuratedStudyColors(theme, darkTheme = true)
            assertEquals(5, lightStudy.heatmapLevels.size)
            assertEquals(5, darkStudy.heatmapLevels.size)
            assertFalse(lightStudy.isDark)
            assertTrue(darkStudy.isDark)

            // Distinct surface roles: canvas, card, and navigation chrome must not collapse into identical dark slabs
            assertTrue(light.background != light.surfaceContainerLowest)
            assertTrue(dark.background != dark.surfaceContainerLowest)
            assertTrue(light.background != light.surfaceContainer)
            assertTrue(dark.background != dark.surfaceContainer)
            assertTrue(light.surfaceContainerLowest != light.surfaceContainerLow)
            assertTrue(dark.surfaceContainerLowest != dark.surfaceContainerLow)
            // Primary hero text must maintain comfortable readability (>= 4.5:1) against heroContainer
            assertTrue("Light hero contrast low for ${theme.displayName}", contrastRatio(lightStudy.onHero, lightStudy.heroContainer) >= 4.5)
            assertTrue("Dark hero contrast low for ${theme.displayName}", contrastRatio(darkStudy.onHero, darkStudy.heroContainer) >= 4.5)
            assertTrue("Light body contrast low for ${theme.displayName}", contrastRatio(light.onBackground, light.background) >= 7.0)
            assertTrue("Dark body contrast low for ${theme.displayName}", contrastRatio(dark.onBackground, dark.background) >= 7.0)
            assertTrue("Light button contrast low for ${theme.displayName}", contrastRatio(lightStudy.onHeroButton, lightStudy.heroButton) >= 4.5)
            assertTrue("Dark button contrast low for ${theme.displayName}", contrastRatio(darkStudy.onHeroButton, darkStudy.heroButton) >= 4.5)
        }

        // Balanced mix of light-signature and dark-signature themes (not all dark!)
        val lightSignatures = CuratedTheme.entries.count { it.signatureMode == ThemeMode.LIGHT }
        val darkSignatures = CuratedTheme.entries.count { it.signatureMode == ThemeMode.DARK }
        assertTrue(lightSignatures >= 5)
        assertTrue(darkSignatures >= 4)
    }

    private fun contrastRatio(a: Color, b: Color): Double {
        val la = 0.2126 * linearize(a.red) + 0.7152 * linearize(a.green) + 0.0722 * linearize(a.blue)
        val lb = 0.2126 * linearize(b.red) + 0.7152 * linearize(b.green) + 0.0722 * linearize(b.blue)
        val hi = maxOf(la, lb)
        val lo = minOf(la, lb)
        return (hi + 0.05) / (lo + 0.05)
    }

    private fun linearize(c: Float): Double {
        val d = c.toDouble()
        return if (d <= 0.03928) d / 12.92 else Math.pow((d + 0.055) / 1.055, 2.4)
    }

    @Test
    fun `pure black amoled override sets true black background and preserves accent`() {
        val base = buildCuratedColorScheme(CuratedTheme.NEON, darkTheme = true)
        val amoled = applyAmoledOverride(base)
        assertEquals(Color.Black, amoled.background)
        assertEquals(Color.Black, amoled.surface)
        assertEquals(base.primary, amoled.primary)

        val baseStudy = buildCuratedStudyColors(CuratedTheme.NEON, darkTheme = true)
        val amoledStudy = applyAmoledStudyOverride(baseStudy)
        assertEquals(Color(0xFF050508), amoledStudy.heroContainer)
        assertEquals(5, amoledStudy.heatmapLevels.size)
    }

    @Test
    fun `selective export scopes encode and parse amoled and settings cleanly`() {
        val label = Label(id = 1L, name = "Geography", createdAt = 100L, colorKey = "indigo", iconKey = "public")
        val card = Flashcard(
            id = 1L,
            labelId = 1L,
            front = "Capital of Japan?",
            back = "Tokyo",
            status = CardStatus.KNOWN.value,
            reviewCount = 5,
            easeFactor = 2.7f,
            intervalDays = 14,
            repetitions = 4,
            nextReviewAt = 99999L,
            lapseCount = 1,
            isFavorite = true
        )
        val appSettings = AppSettings(
            themeMode = ThemeMode.DARK,
            amoledBlackEnabled = true,
            curatedThemeKey = "neon",
            cardsPerSession = 15,
            dailyGoal = 12,
            weeklyGoal = 60,
            profileName = "Alex"
        )
        val backupSettings = BackupSettings.fromAppSettings(appSettings)

        val allJson = BackupJsonCodec.encode(
            labelsWithCards = listOf(label to listOf(card)),
            includeLabels = true,
            includeProgress = true,
            settings = backupSettings
        )
        val allParsed = (BackupJsonCodec.parse(allJson) as BackupParseResult.Success).payload
        assertEquals(1, allParsed.labels.size)
        assertEquals(5, allParsed.labels.single().cards.single().reviewCount)
        assertNotNull(allParsed.settings)
        assertEquals(true, allParsed.settings?.amoledBlackEnabled)
        assertEquals("neon", allParsed.settings?.curatedThemeKey)
        assertEquals("Alex", allParsed.settings?.profileName)

        val progressJson = BackupJsonCodec.encode(
            labelsWithCards = listOf(label to listOf(card)),
            includeLabels = true,
            includeProgress = true,
            settings = null
        )
        val progressParsed = (BackupJsonCodec.parse(progressJson) as BackupParseResult.Success).payload
        assertEquals(1, progressParsed.labels.size)
        assertEquals(CardStatus.KNOWN, progressParsed.labels.single().cards.single().status)
        assertNull(progressParsed.settings)

        val decksJson = BackupJsonCodec.encode(
            labelsWithCards = listOf(label to listOf(card)),
            includeLabels = true,
            includeProgress = false,
            settings = null
        )
        val decksParsed = (BackupJsonCodec.parse(decksJson) as BackupParseResult.Success).payload
        val cleanCard = decksParsed.labels.single().cards.single()
        assertEquals(CardStatus.NEW, cleanCard.status)
        assertEquals(0, cleanCard.reviewCount)
        assertNull(decksParsed.settings)

        val settingsJson = BackupJsonCodec.encode(
            labelsWithCards = emptyList(),
            includeLabels = false,
            includeProgress = false,
            settings = backupSettings
        )
        val settingsParsed = (BackupJsonCodec.parse(settingsJson) as BackupParseResult.Success).payload
        assertTrue(settingsParsed.labels.isEmpty())
        assertNotNull(settingsParsed.settings)
        assertEquals(15, settingsParsed.settings?.cardsPerSession)
        assertEquals(12, settingsParsed.settings?.dailyGoal)
        assertEquals(60, settingsParsed.settings?.weeklyGoal)

        val legacySettingsJson = """
            {
              "version": 1,
              "settings": {
                "themeMode": "dark",
                "accentColorKey": "teal",
                "surfaceStyleKey": "glass",
                "dailyGoal": 18
              }
            }
        """.trimIndent()
        val legacyParsed = BackupJsonCodec.parse(legacySettingsJson)
        assertTrue(legacyParsed is BackupParseResult.Success)
        val legacyPayload = (legacyParsed as BackupParseResult.Success).payload
        assertTrue(legacyPayload.warnings.isEmpty())
        assertEquals(18, legacyPayload.settings?.dailyGoal)
        assertFalse(legacyPayload.settings?.amoledBlackEnabled ?: true)

        assertEquals(4, ExportScope.entries.size)
        assertEquals(4, ExportScope.entries.map { it.key }.toSet().size)
    }

    @Test
    fun `label style keeps all 14 preset colors and expands unique icons across 6 categories`() {
        assertEquals(14, LabelStyleDefaults.COLORS.size)
        assertEquals(6, LabelStyleDefaults.ICON_CATEGORIES.size)
        assertEquals(108, LabelStyleDefaults.ICONS.size)
        assertEquals(108, LabelStyleDefaults.ICON_KEYS.toSet().size)
        assertTrue(LabelStyleDefaults.ICONS.all { it.category in LabelStyleDefaults.ICON_CATEGORIES })
    }

    @Test
    fun `custom hex label colors normalize validate and round trip through json`() {
        assertTrue(LabelStyleDefaults.isKnownColorKey("#8b5cf6"))
        assertTrue(LabelStyleDefaults.isCustomColorKey("#8B5CF6"))
        assertEquals("#8B5CF6", LabelStyleDefaults.normalizeColorKey(" #8b5cf6 "))
        assertEquals("#FFAA00", LabelStyleDefaults.normalizeHexColorOrNull("ffaa00"))
        assertNull(LabelStyleDefaults.normalizeHexColorOrNull("#12345"))
        assertFalse(LabelStyleDefaults.isKnownColorKey("not_a_color"))

        val brightOption = LabelStyleDefaults.colorOption("#F472B6")
        assertEquals(0xFFF472B6L, brightOption.hex)
        assertEquals(0xFFF472B6L, brightOption.darkHex)

        val darkOption = LabelStyleDefaults.colorOption("#0A0D18")
        assertEquals(0xFF0A0D18L, darkOption.hex)
        assertTrue(darkOption.darkHex != darkOption.hex)

        val label = Label(id = 1L, name = "Custom Deck", colorKey = "#3AB795", iconKey = "satellite_alt")
        val encoded = BackupJsonCodec.encode(listOf(label to emptyList()))
        val parsed = (BackupJsonCodec.parse(encoded) as BackupParseResult.Success).payload
        assertTrue(parsed.warnings.isEmpty())
        assertEquals("#3AB795", parsed.labels.single().color)
        assertEquals("satellite_alt", parsed.labels.single().icon)
    }
}
