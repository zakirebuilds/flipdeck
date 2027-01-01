package com.example.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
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
val LocalSurfaceStyle = staticCompositionLocalOf { SurfaceStyle.STANDARD }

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
    accentColor: AccentColorOption = AccentColorOption.PURPLE,
    surfaceStyle: SurfaceStyle = SurfaceStyle.STANDARD,
    curatedTheme: CuratedTheme? = null,
    content: @Composable () -> Unit
) {
    val baseScheme = when {
        curatedTheme != null -> buildCuratedColorScheme(curatedTheme, darkTheme)
        accentColor == AccentColorOption.PURPLE -> if (darkTheme) DarkColorScheme else LightColorScheme
        darkTheme -> DarkColorScheme.copy(
            primary = accentColor.swatchDark,
            primaryContainer = accentColor.containerDark,
            onPrimaryContainer = accentColor.onContainerDark
        )
        else -> LightColorScheme.copy(
            primary = accentColor.swatchLight,
            primaryContainer = accentColor.containerLight,
            onPrimaryContainer = accentColor.onContainerLight
        )
    }

    val colorScheme = if (surfaceStyle == SurfaceStyle.GLASS) {
        if (darkTheme) {
            baseScheme.copy(
                surfaceContainerLowest = baseScheme.surfaceContainerLowest.copy(alpha = 0.68f),
                surfaceContainerLow = baseScheme.surfaceContainerLow.copy(alpha = 0.52f),
                surfaceContainer = baseScheme.surfaceContainer.copy(alpha = 0.64f),
                surfaceContainerHigh = baseScheme.surfaceContainerHigh.copy(alpha = 0.62f),
                outlineVariant = Color.White.copy(alpha = 0.14f)
            )
        } else {
            baseScheme.copy(
                surfaceContainerLowest = Color.White.copy(alpha = 0.72f),
                surfaceContainerLow = Color.White.copy(alpha = 0.54f),
                surfaceContainer = Color.White.copy(alpha = 0.68f),
                surfaceContainerHigh = Color.White.copy(alpha = 0.62f),
                outlineVariant = Color.White.copy(alpha = 0.65f)
            )
        }
    } else {
        baseScheme
    }

    val studyColors = when {
        curatedTheme != null -> buildCuratedStudyColors(curatedTheme, darkTheme)
        accentColor == AccentColorOption.PURPLE -> if (darkTheme) DarkStudyColors else LightStudyColors
        darkTheme -> DarkStudyColors.copy(
            heroButton = accentColor.heroButton,
            heroAccent = accentColor.swatchDark,
            heroComplete = accentColor.swatchDark
        )
        else -> LightStudyColors.copy(
            heroButton = accentColor.heroButton,
            heroAccent = lerp(accentColor.swatchLight, Color.White, 0.62f),
            heroComplete = lerp(accentColor.swatchLight, Color.White, 0.58f)
        )
    }

    CompositionLocalProvider(
        LocalStudyColors provides studyColors,
        LocalSurfaceStyle provides surfaceStyle
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes
        ) {
            if (surfaceStyle == SurfaceStyle.GLASS) {
                val topGlow = baseScheme.primary.copy(alpha = if (darkTheme) 0.22f else 0.16f)
                val bottomGlow = baseScheme.secondary.copy(alpha = if (darkTheme) 0.16f else 0.12f)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    lerp(baseScheme.background, topGlow, 0.65f),
                                    baseScheme.background,
                                    lerp(baseScheme.background, bottomGlow, 0.55f)
                                )
                            )
                        )
                ) {
                    content()
                }
            } else {
                content()
            }
        }
    }
}
