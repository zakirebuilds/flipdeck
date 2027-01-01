package com.example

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
import com.example.ui.theme.AccentColorOption
import com.example.ui.theme.CuratedTheme
import com.example.ui.theme.SurfaceStyle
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
    fun `default accent is purple and default surface style is standard`() {
        assertEquals(AccentColorOption.PURPLE, AccentColorOption.fromKey(null))
        assertEquals(AccentColorOption.PURPLE, AccentColorOption.fromKey("unknown"))
        assertEquals(SurfaceStyle.STANDARD, SurfaceStyle.fromKey(null))
        assertEquals(SurfaceStyle.STANDARD, SurfaceStyle.fromKey("unknown"))
        assertEquals(SurfaceStyle.GLASS, SurfaceStyle.fromKey("glass"))
    }

    @Test
    fun `twelve curated themes have unique keys and valid light and dark palettes`() {
        assertEquals(12, CuratedTheme.entries.size)
        val keys = CuratedTheme.entries.map { it.key }.toSet()
        assertEquals(12, keys.size)
        assertNull(CuratedTheme.fromKeyOrNull(null))
        assertNull(CuratedTheme.fromKeyOrNull(""))
        assertNull(CuratedTheme.fromKeyOrNull("missing"))

        for (theme in CuratedTheme.entries) {
            assertEquals(theme, CuratedTheme.fromKeyOrNull(theme.key))
            val light = buildCuratedColorScheme(theme, darkTheme = false)
            val dark = buildCuratedColorScheme(theme, darkTheme = true)
            assertEquals(theme.spec.lightPrimary, light.primary)
            assertEquals(theme.spec.darkPrimary, dark.primary)

            val lightStudy = buildCuratedStudyColors(theme, darkTheme = false)
            val darkStudy = buildCuratedStudyColors(theme, darkTheme = true)
            assertEquals(5, lightStudy.heatmapLevels.size)
            assertEquals(5, darkStudy.heatmapLevels.size)
            assertFalse(lightStudy.isDark)
            assertTrue(darkStudy.isDark)
        }
    }

    @Test
    fun `selective export scopes encode and parse cleanly`() {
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
            accentColorKey = "teal",
            surfaceStyleKey = "glass",
            curatedThemeKey = "nordic_sky",
            cardsPerSession = 15,
            dailyGoal = 12,
            weeklyGoal = 60,
            profileName = "Alex"
        )
        val backupSettings = BackupSettings.fromAppSettings(appSettings)

        // ALL: includes labels, progress, and settings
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
        assertEquals("glass", allParsed.settings?.surfaceStyleKey)
        assertEquals("nordic_sky", allParsed.settings?.curatedThemeKey)
        assertEquals("Alex", allParsed.settings?.profileName)

        // DECKS_WITH_PROGRESS: includes labels + progress, omits settings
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

        // DECKS_ONLY: includes labels, strips progress, omits settings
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

        // SETTINGS_ONLY: omits labels, keeps settings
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

        // Verify all 4 scopes exist with unique keys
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
