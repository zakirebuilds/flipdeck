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
    fun `12 unified themes split into 3 standard and 9 advanced with simple names and valid palettes`() {
        assertEquals(12, CuratedTheme.entries.size)
        assertEquals(12, CuratedTheme.entries.map { it.key }.toSet().size)
        assertEquals(
            listOf(CuratedTheme.VIOLET, CuratedTheme.NEON, CuratedTheme.LAVENDER),
            CuratedTheme.STANDARD_THEMES
        )
        assertEquals(9, CuratedTheme.ADVANCED_THEMES.size)

        // Default Violet has no custom spec (uses base Purple Edition palette)
        assertEquals("", CuratedTheme.VIOLET.key)
        assertNull(CuratedTheme.VIOLET.spec)

        // Gating: standard themes work without Advanced, advanced themes fall back to Violet
        assertEquals(CuratedTheme.NEON, CuratedTheme.resolveForSettings("neon", advancedUnlocked = false))
        assertEquals(CuratedTheme.LAVENDER, CuratedTheme.resolveForSettings("lavender", advancedUnlocked = false))
        assertEquals(CuratedTheme.VIOLET, CuratedTheme.resolveForSettings("sakura", advancedUnlocked = false))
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
        }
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
        assertEquals(Color(0xFF050507), amoledStudy.heroContainer)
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
