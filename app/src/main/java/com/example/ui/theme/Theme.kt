package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ThemeTransitionSpec = tween<Color>(
    durationMillis = 360,
    easing = FastOutSlowInEasing
)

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
    again = PrimerDangerLight,
    againContainer = PrimerDangerContainerLight,
    onAgainContainer = OnPrimerDangerContainerLight,
    knew = PrimerSuccessLight,
    knewContainer = PrimerSuccessContainerLight,
    onKnewContainer = OnPrimerSuccessContainerLight,
    bookmark = PrimerWarningLight,
    bookmarkContainer = PrimerWarningContainerLight,
    onBookmarkContainer = OnPrimerWarningContainerLight,
    info = PrimerBlueLight,
    infoContainer = PrimerBlueContainerLight,
    onInfoContainer = OnPrimerBlueContainerLight,
    heroContainer = PrimerHeroLight,
    heroContainerTop = PrimerHeroLight,
    onHero = OnPrimerHeroLight,
    heroMuted = PrimerHeroMutedLight,
    heroAccent = PrimerHeroAccentLight,
    heroTrack = PrimerHeroTrackLight,
    heroComplete = PrimerHeroCompleteLight,
    heroButton = PrimerHeroButtonLight,
    onHeroButton = OnPrimerHeroButtonLight,
    heatmapLevels = listOf(
        PrimerHeatLight0,
        PrimerHeatLight1,
        PrimerHeatLight2,
        PrimerHeatLight3,
        PrimerHeatLight4
    ),
    isDark = false
)

private val DarkStudyColors = StudyColors(
    again = PrimerDangerDark,
    againContainer = PrimerDangerContainerDark,
    onAgainContainer = OnPrimerDangerContainerDark,
    knew = PrimerSuccessDark,
    knewContainer = PrimerSuccessContainerDark,
    onKnewContainer = OnPrimerSuccessContainerDark,
    bookmark = PrimerWarningDark,
    bookmarkContainer = PrimerWarningContainerDark,
    onBookmarkContainer = OnPrimerWarningContainerDark,
    info = PrimerBlueDark,
    infoContainer = PrimerBlueContainerDark,
    onInfoContainer = OnPrimerBlueContainerDark,
    heroContainer = PrimerHeroDark,
    heroContainerTop = PrimerHeroDark,
    onHero = OnPrimerHeroDark,
    heroMuted = PrimerHeroMutedDark,
    heroAccent = PrimerHeroAccentDark,
    heroTrack = PrimerHeroTrackDark,
    heroComplete = PrimerHeroCompleteDark,
    heroButton = PrimerHeroButtonDark,
    onHeroButton = OnPrimerHeroButtonDark,
    heatmapLevels = listOf(
        PrimerHeatDark0,
        PrimerHeatDark1,
        PrimerHeatDark2,
        PrimerHeatDark3,
        PrimerHeatDark4
    ),
    isDark = true
)

val LocalStudyColors = staticCompositionLocalOf { LightStudyColors }

private val LightColorScheme = lightColorScheme(
    primary = PrimerBlueLight,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = PrimerBlueContainerLight,
    onPrimaryContainer = OnPrimerBlueContainerLight,
    secondary = PrimerSecondaryLight,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = PrimerSecondaryContainerLight,
    onSecondaryContainer = OnPrimerSecondaryContainerLight,
    tertiary = PrimerSuccessLight,
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = PrimerSuccessContainerLight,
    onTertiaryContainer = OnPrimerSuccessContainerLight,
    error = PrimerDangerLight,
    onError = Color(0xFFFFFFFF),
    errorContainer = PrimerDangerContainerLight,
    onErrorContainer = OnPrimerDangerContainerLight,
    background = PrimerCanvasLight,
    onBackground = PrimerInkLight,
    surface = PrimerCanvasLight,
    onSurface = PrimerInkLight,
    surfaceVariant = PrimerInsetLight,
    onSurfaceVariant = PrimerMutedLight,
    surfaceContainerLowest = PrimerCardLight,
    surfaceContainerLow = PrimerInsetLight,
    surfaceContainer = PrimerChromeLight,
    surfaceContainerHigh = PrimerHighLight,
    surfaceContainerHighest = PrimerHighestLight,
    outline = PrimerOutlineLight,
    outlineVariant = PrimerBorderLight
)

private val DarkColorScheme = darkColorScheme(
    primary = PrimerBlueDark,
    onPrimary = Color(0xFF14181F),
    primaryContainer = PrimerBlueContainerDark,
    onPrimaryContainer = OnPrimerBlueContainerDark,
    secondary = PrimerSecondaryDark,
    onSecondary = Color(0xFF1C2128),
    secondaryContainer = PrimerSecondaryContainerDark,
    onSecondaryContainer = OnPrimerSecondaryContainerDark,
    tertiary = PrimerSuccessDark,
    onTertiary = Color(0xFF102414),
    tertiaryContainer = PrimerSuccessContainerDark,
    onTertiaryContainer = OnPrimerSuccessContainerDark,
    error = PrimerDangerDark,
    onError = Color(0xFF3E1014),
    errorContainer = PrimerDangerContainerDark,
    onErrorContainer = OnPrimerDangerContainerDark,
    background = PrimerCanvasDark,
    onBackground = PrimerInkDark,
    surface = PrimerCanvasDark,
    onSurface = PrimerInkDark,
    surfaceVariant = PrimerHighDark,
    onSurfaceVariant = PrimerMutedDark,
    surfaceContainerLowest = PrimerCardDark,
    surfaceContainerLow = PrimerInsetDark,
    surfaceContainer = PrimerChromeDark,
    surfaceContainerHigh = PrimerHighDark,
    surfaceContainerHighest = PrimerHighestDark,
    outline = PrimerOutlineDark,
    outlineVariant = PrimerBorderDark
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp)
)

@Composable
private fun animateThemeColor(target: Color, label: String): Color {
    val value by animateColorAsState(
        targetValue = target,
        animationSpec = ThemeTransitionSpec,
        label = label
    )
    return value
}

@Composable
private fun animatedColorScheme(target: ColorScheme): ColorScheme {
    return target.copy(
        primary = animateThemeColor(target.primary, "primary"),
        onPrimary = animateThemeColor(target.onPrimary, "onPrimary"),
        primaryContainer = animateThemeColor(target.primaryContainer, "primaryContainer"),
        onPrimaryContainer = animateThemeColor(target.onPrimaryContainer, "onPrimaryContainer"),
        secondary = animateThemeColor(target.secondary, "secondary"),
        onSecondary = animateThemeColor(target.onSecondary, "onSecondary"),
        secondaryContainer = animateThemeColor(target.secondaryContainer, "secondaryContainer"),
        onSecondaryContainer = animateThemeColor(target.onSecondaryContainer, "onSecondaryContainer"),
        tertiary = animateThemeColor(target.tertiary, "tertiary"),
        onTertiary = animateThemeColor(target.onTertiary, "onTertiary"),
        tertiaryContainer = animateThemeColor(target.tertiaryContainer, "tertiaryContainer"),
        onTertiaryContainer = animateThemeColor(target.onTertiaryContainer, "onTertiaryContainer"),
        error = animateThemeColor(target.error, "error"),
        onError = animateThemeColor(target.onError, "onError"),
        errorContainer = animateThemeColor(target.errorContainer, "errorContainer"),
        onErrorContainer = animateThemeColor(target.onErrorContainer, "onErrorContainer"),
        background = animateThemeColor(target.background, "background"),
        onBackground = animateThemeColor(target.onBackground, "onBackground"),
        surface = animateThemeColor(target.surface, "surface"),
        onSurface = animateThemeColor(target.onSurface, "onSurface"),
        surfaceVariant = animateThemeColor(target.surfaceVariant, "surfaceVariant"),
        onSurfaceVariant = animateThemeColor(target.onSurfaceVariant, "onSurfaceVariant"),
        surfaceContainerLowest = animateThemeColor(target.surfaceContainerLowest, "scLowest"),
        surfaceContainerLow = animateThemeColor(target.surfaceContainerLow, "scLow"),
        surfaceContainer = animateThemeColor(target.surfaceContainer, "sc"),
        surfaceContainerHigh = animateThemeColor(target.surfaceContainerHigh, "scHigh"),
        surfaceContainerHighest = animateThemeColor(target.surfaceContainerHighest, "scHighest"),
        outline = animateThemeColor(target.outline, "outline"),
        outlineVariant = animateThemeColor(target.outlineVariant, "outlineVariant")
    )
}

@Composable
private fun animatedStudyColors(target: StudyColors): StudyColors {
    val animatedHeatmap = target.heatmapLevels.mapIndexed { idx, color ->
        animateThemeColor(color, "heat_$idx")
    }
    return target.copy(
        again = animateThemeColor(target.again, "again"),
        againContainer = animateThemeColor(target.againContainer, "againContainer"),
        onAgainContainer = animateThemeColor(target.onAgainContainer, "onAgainContainer"),
        knew = animateThemeColor(target.knew, "knew"),
        knewContainer = animateThemeColor(target.knewContainer, "knewContainer"),
        onKnewContainer = animateThemeColor(target.onKnewContainer, "onKnewContainer"),
        bookmark = animateThemeColor(target.bookmark, "bookmark"),
        bookmarkContainer = animateThemeColor(target.bookmarkContainer, "bookmarkContainer"),
        onBookmarkContainer = animateThemeColor(target.onBookmarkContainer, "onBookmarkContainer"),
        info = animateThemeColor(target.info, "info"),
        infoContainer = animateThemeColor(target.infoContainer, "infoContainer"),
        onInfoContainer = animateThemeColor(target.onInfoContainer, "onInfoContainer"),
        heroContainer = animateThemeColor(target.heroContainer, "heroContainer"),
        heroContainerTop = animateThemeColor(target.heroContainerTop, "heroContainerTop"),
        onHero = animateThemeColor(target.onHero, "onHero"),
        heroMuted = animateThemeColor(target.heroMuted, "heroMuted"),
        heroAccent = animateThemeColor(target.heroAccent, "heroAccent"),
        heroTrack = animateThemeColor(target.heroTrack, "heroTrack"),
        heroComplete = animateThemeColor(target.heroComplete, "heroComplete"),
        heroButton = animateThemeColor(target.heroButton, "heroButton"),
        onHeroButton = animateThemeColor(target.onHeroButton, "onHeroButton"),
        heatmapLevels = animatedHeatmap
    )
}

@Composable
fun FlipdeckTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
<<<<<<< Updated upstream
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val studyColors = if (darkTheme) DarkStudyColors else LightStudyColors
=======
    val baseScheme = when {
        curatedTheme?.spec != null -> buildCuratedColorScheme(curatedTheme, darkTheme)
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    val targetScheme = if (darkTheme && amoledBlack) {
        applyAmoledOverride(baseScheme)
    } else {
        baseScheme
    }

    val baseStudyColors = when {
        curatedTheme?.spec != null -> buildCuratedStudyColors(curatedTheme, darkTheme)
        darkTheme -> DarkStudyColors
        else -> LightStudyColors
    }
    val targetStudyColors = if (darkTheme && amoledBlack) {
        applyAmoledStudyOverride(baseStudyColors)
    } else {
        baseStudyColors
    }
>>>>>>> Stashed changes

    val smoothScheme = animatedColorScheme(targetScheme)
    val smoothStudyColors = animatedStudyColors(targetStudyColors)

    CompositionLocalProvider(LocalStudyColors provides smoothStudyColors) {
        MaterialTheme(
            colorScheme = smoothScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
