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
    val heatmapLevels: List<Color>,
    val isDark: Boolean
)

private val LightStudyColors = StudyColors(
    again = AgainTerracotta,
    againContainer = AgainTerracottaContainer,
    onAgainContainer = OnAgainTerracottaContainer,
    knew = KnewSage,
    knewContainer = KnewSageContainer,
    onKnewContainer = OnKnewSageContainer,
    bookmark = Marigold,
    bookmarkContainer = MarigoldContainer,
    onBookmarkContainer = OnMarigoldContainer,
    info = SlateBlue,
    infoContainer = SlateBlueContainer,
    onInfoContainer = OnSlateBlueContainer,
    heatmapLevels = listOf(HeatLight0, HeatLight1, HeatLight2, HeatLight3, HeatLight4),
    isDark = false
)

private val DarkStudyColors = StudyColors(
    again = AgainTerracottaDark,
    againContainer = AgainTerracottaContainerDark,
    onAgainContainer = OnAgainTerracottaContainerDark,
    knew = KnewSageDark,
    knewContainer = KnewSageContainerDark,
    onKnewContainer = OnKnewSageContainerDark,
    bookmark = MarigoldDark,
    bookmarkContainer = MarigoldContainerDark,
    onBookmarkContainer = OnMarigoldContainerDark,
    info = SlateBlueDark,
    infoContainer = SlateBlueContainerDark,
    onInfoContainer = OnSlateBlueContainerDark,
    heatmapLevels = listOf(HeatDark0, HeatDark1, HeatDark2, HeatDark3, HeatDark4),
    isDark = true
)

val LocalStudyColors = staticCompositionLocalOf { LightStudyColors }

private val LightColorScheme = lightColorScheme(
    primary = InkTeal,
    onPrimary = Color.White,
    primaryContainer = InkTealContainer,
    onPrimaryContainer = OnInkTealContainer,
    secondary = KnewSage,
    onSecondary = Color.White,
    secondaryContainer = KnewSageContainer,
    onSecondaryContainer = OnKnewSageContainer,
    tertiary = Marigold,
    onTertiary = Color.White,
    tertiaryContainer = MarigoldContainer,
    onTertiaryContainer = OnMarigoldContainer,
    error = AgainTerracotta,
    onError = Color.White,
    errorContainer = AgainTerracottaContainer,
    onErrorContainer = OnAgainTerracottaContainer,
    background = PaperCream,
    onBackground = InkCharcoal,
    surface = PaperCream,
    onSurface = InkCharcoal,
    surfaceVariant = PaperWarmHigh,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = PaperIvory,
    surfaceContainerLow = PaperWarmLow,
    surfaceContainer = PaperIvory,
    surfaceContainerHigh = PaperWarmHigh,
    surfaceContainerHighest = PaperWarmHighest,
    outline = PaperOutline,
    outlineVariant = PaperOutlineVariant
)

private val DarkColorScheme = darkColorScheme(
    primary = InkTealLight,
    onPrimary = OnInkTealContainer,
    primaryContainer = InkTealContainerDark,
    onPrimaryContainer = OnInkTealContainerDark,
    secondary = KnewSageDark,
    onSecondary = OnKnewSageContainer,
    secondaryContainer = KnewSageContainerDark,
    onSecondaryContainer = OnKnewSageContainerDark,
    tertiary = MarigoldDark,
    onTertiary = OnMarigoldContainer,
    tertiaryContainer = MarigoldContainerDark,
    onTertiaryContainer = OnMarigoldContainerDark,
    error = AgainTerracottaDark,
    onError = OnAgainTerracottaContainer,
    errorContainer = AgainTerracottaContainerDark,
    onErrorContainer = OnAgainTerracottaContainerDark,
    background = NightCanvas,
    onBackground = NightText,
    surface = NightCanvas,
    onSurface = NightText,
    surfaceVariant = NightWarmHigh,
    onSurfaceVariant = NightTextMuted,
    surfaceContainerLowest = NightCard,
    surfaceContainerLow = NightWarmLow,
    surfaceContainer = NightCard,
    surfaceContainerHigh = NightWarmHigh,
    surfaceContainerHighest = NightWarmHighest,
    outline = NightOutline,
    outlineVariant = NightOutlineVariant
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun FlipdeckTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val studyColors = if (darkTheme) DarkStudyColors else LightStudyColors

    CompositionLocalProvider(LocalStudyColors provides studyColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
