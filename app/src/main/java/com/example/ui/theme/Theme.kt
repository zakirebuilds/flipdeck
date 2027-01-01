package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class StudyColors(
    val again: Color,
    val againContainer: Color,
    val onAgainContainer: Color,
    val knew: Color,
    val knewContainer: Color,
    val onKnewContainer: Color,
    val bookmark: Color,
    val bookmarkContainer: Color,
    val onBookmarkContainer: Color,
    val info: Color,
    val infoContainer: Color,
    val onInfoContainer: Color,
    val heroContainer: Color,
    val heroContainerTop: Color,
    val onHero: Color,
    val heroMuted: Color,
    val heroAccent: Color,
    val heroTrack: Color,
    val heroComplete: Color,
    val heroButton: Color,
    val onHeroButton: Color,
    val heatmapLevels: List<Color>,
    val isDark: Boolean
)

private val LightStudyColors = StudyColors(
    again = BerryRose,
    againContainer = BerryRoseContainer,
    onAgainContainer = OnBerryRoseContainer,
    knew = IrisLavender,
    knewContainer = IrisLavenderContainer,
    onKnewContainer = OnIrisLavenderContainer,
    bookmark = LilacMauve,
    bookmarkContainer = LilacMauveContainer,
    onBookmarkContainer = OnLilacMauveContainer,
    info = DuskIndigo,
    infoContainer = DuskIndigoContainer,
    onInfoContainer = OnDuskIndigoContainer,
    heroContainer = AubergineHeroLight,
    heroContainerTop = AubergineHeroTopLight,
    onHero = OnAubergineHero,
    heroMuted = AubergineHeroMuted,
    heroAccent = AubergineHeroAccent,
    heroTrack = AubergineHeroTrack,
    heroComplete = AubergineHeroComplete,
    heroButton = HeroButtonViolet,
    onHeroButton = OnHeroButtonViolet,
    heatmapLevels = listOf(HeatLight0, HeatLight1, HeatLight2, HeatLight3, HeatLight4),
    isDark = false
)

private val DarkStudyColors = StudyColors(
    again = BerryRoseDark,
    againContainer = BerryRoseContainerDark,
    onAgainContainer = OnBerryRoseContainerDark,
    knew = IrisLavenderDark,
    knewContainer = IrisLavenderContainerDark,
    onKnewContainer = OnIrisLavenderContainerDark,
    bookmark = LilacMauveDark,
    bookmarkContainer = LilacMauveContainerDark,
    onBookmarkContainer = OnLilacMauveContainerDark,
    info = DuskIndigoDark,
    infoContainer = DuskIndigoContainerDark,
    onInfoContainer = OnDuskIndigoContainerDark,
    heroContainer = AubergineHeroDark,
    heroContainerTop = AubergineHeroTopDark,
    onHero = OnAubergineHero,
    heroMuted = AubergineHeroMuted,
    heroAccent = AubergineHeroAccent,
    heroTrack = AubergineHeroTrack,
    heroComplete = AubergineHeroComplete,
    heroButton = HeroButtonViolet,
    onHeroButton = OnHeroButtonViolet,
    heatmapLevels = listOf(HeatDark0, HeatDark1, HeatDark2, HeatDark3, HeatDark4),
    isDark = true
)

val LocalStudyColors = staticCompositionLocalOf { LightStudyColors }

private val LightColorScheme = lightColorScheme(
    primary = RoyalViolet,
    onPrimary = Color(0xFFFAF7FF),
    primaryContainer = VioletContainer,
    onPrimaryContainer = OnVioletContainer,
    secondary = IrisLavender,
    onSecondary = Color(0xFFFAF7FF),
    secondaryContainer = IrisLavenderContainer,
    onSecondaryContainer = OnIrisLavenderContainer,
    tertiary = LilacMauve,
    onTertiary = Color(0xFFFAF7FF),
    tertiaryContainer = LilacMauveContainer,
    onTertiaryContainer = OnLilacMauveContainer,
    error = BerryRose,
    onError = Color(0xFFFAF7FF),
    errorContainer = BerryRoseContainer,
    onErrorContainer = OnBerryRoseContainer,
    background = LavenderMistCanvas,
    onBackground = AubergineInk,
    surface = LavenderMistCanvas,
    onSurface = AubergineInk,
    surfaceVariant = LavenderHigh,
    onSurfaceVariant = PlumNeutralMuted,
    surfaceContainerLowest = PurePearlCard,
    surfaceContainerLow = LavenderLow,
    surfaceContainer = PurePearlCard,
    surfaceContainerHigh = LavenderHigh,
    surfaceContainerHighest = LavenderHighest,
    outline = LavenderOutline,
    outlineVariant = LavenderOutlineVariant
)

private val DarkColorScheme = darkColorScheme(
    primary = SoftVioletDark,
    onPrimary = Color(0xFF230E47),
    primaryContainer = VioletContainerDark,
    onPrimaryContainer = OnVioletContainerDark,
    secondary = IrisLavenderDark,
    onSecondary = Color(0xFF1F1142),
    secondaryContainer = IrisLavenderContainerDark,
    onSecondaryContainer = OnIrisLavenderContainerDark,
    tertiary = LilacMauveDark,
    onTertiary = Color(0xFF331144),
    tertiaryContainer = LilacMauveContainerDark,
    onTertiaryContainer = OnLilacMauveContainerDark,
    error = BerryRoseDark,
    onError = Color(0xFF430C20),
    errorContainer = BerryRoseContainerDark,
    onErrorContainer = OnBerryRoseContainerDark,
    background = AubergineCanvas,
    onBackground = PearlText,
    surface = AubergineCanvas,
    onSurface = PearlText,
    surfaceVariant = AubergineHigh,
    onSurfaceVariant = LavenderNeutralMuted,
    surfaceContainerLowest = AubergineCard,
    surfaceContainerLow = AubergineLow,
    surfaceContainer = AubergineCard,
    surfaceContainerHigh = AubergineHigh,
    surfaceContainerHighest = AubergineHighest,
    outline = AubergineOutline,
    outlineVariant = AubergineOutlineVariant
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp)
)

@Composable
fun FlipdeckTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    amoledBlack: Boolean = false,
    curatedTheme: CuratedTheme? = null,
    content: @Composable () -> Unit
) {
    val baseScheme = when {
        curatedTheme?.spec != null -> buildCuratedColorScheme(curatedTheme, darkTheme)
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    val colorScheme = if (darkTheme && amoledBlack) {
        applyAmoledOverride(baseScheme)
    } else {
        baseScheme
    }

    val baseStudyColors = when {
        curatedTheme?.spec != null -> buildCuratedStudyColors(curatedTheme, darkTheme)
        darkTheme -> DarkStudyColors
        else -> LightStudyColors
    }
    val studyColors = if (darkTheme && amoledBlack) {
        applyAmoledStudyOverride(baseStudyColors)
    } else {
        baseStudyColors
    }

    CompositionLocalProvider(LocalStudyColors provides studyColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
