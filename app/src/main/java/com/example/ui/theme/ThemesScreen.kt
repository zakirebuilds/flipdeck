package com.example.ui.theme

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppSettings
import com.example.data.ThemeMode
import kotlinx.coroutines.delay

/**
 * Themes screen in ui/theme/:
 * - Live architectural miniature preview of the real app (header, hero, spine decks, nav bar)
 * - Mode override segmented control (System / Light / Dark) + Pure black (AMOLED) switch
 * - Standard theme: GitHub (default)
 * - 12 additional themes unlocked only when hidden Advanced settings are enabled
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemesScreen(
    settings: AppSettings,
    onThemeModeChange: (ThemeMode) -> Unit,
    onAmoledToggle: (Boolean) -> Unit,
    onCuratedThemeChange: (CuratedTheme?) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val isDark = LocalStudyColors.current.isDark
    val haptics = LocalHapticFeedback.current
    val activeTheme = CuratedTheme.resolveForSettings(
        value = settings.curatedThemeKey,
        advancedUnlocked = settings.advancedSettingsUnlocked
    )
    val amoledPreview = settings.amoledBlackEnabled && isDark

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("themes_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                title = {
                    Text(
                        text = "Themes",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 6.dp,
                    bottom = 36.dp
                ),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
            ) {
                item {
                    LiveThemePreviewCard(
                        activeTheme = activeTheme,
                        isDark = isDark,
                        amoledBlack = amoledPreview
                    )
                }

                item {
                    ThemeSectionCard {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Palette,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = stringResource(R.string.theme_label),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            val modes = listOf(
                                ThemeMode.SYSTEM to stringResource(R.string.theme_system),
                                ThemeMode.LIGHT to stringResource(R.string.theme_light),
                                ThemeMode.DARK to stringResource(R.string.theme_dark)
                            )
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                modes.forEachIndexed { index, (mode, label) ->
                                    SegmentedButton(
                                        selected = settings.themeMode == mode,
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onThemeModeChange(mode)
                                        },
                                        shape = SegmentedButtonDefaults.itemShape(
                                            index = index,
                                            count = modes.size
                                        ),
                                        modifier = Modifier.testTag("themes_mode_${mode.key}")
                                    ) {
                                        Text(label)
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    ThemeSectionCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onAmoledToggle(!settings.amoledBlackEnabled)
                                }
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                .testTag("themes_amoled_row")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DarkMode,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Pure black (AMOLED)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (settings.themeMode == ThemeMode.LIGHT) {
                                        "Switches to Dark mode with true #000000 black backgrounds"
                                    } else {
                                        "True #000000 black background in Dark mode"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Switch(
                                checked = settings.amoledBlackEnabled,
                                onCheckedChange = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onAmoledToggle(it)
                                },
                                modifier = Modifier.testTag("themes_amoled_switch")
                            )
                        }
                    }
                }

                item {
                    ThemeGridBlock(
                        title = "Theme",
                        subtitle = "Default appearance; override Light or Dark above",
                        themes = CuratedTheme.STANDARD_THEMES,
                        activeTheme = activeTheme,
                        activeIsDark = isDark,
                        activeAmoled = amoledPreview,
                        onSelect = { theme ->
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onCuratedThemeChange(theme)
                        }
                    )
                }

                if (settings.advancedSettingsUnlocked) {
                    item {
                        ThemeGridBlock(
                            title = "More themes",
                            subtitle = "${CuratedTheme.ADVANCED_THEMES.size} palettes unlocked in Advanced settings",
                            themes = CuratedTheme.ADVANCED_THEMES,
                            activeTheme = activeTheme,
                            activeIsDark = isDark,
                            activeAmoled = amoledPreview,
                            onSelect = { theme ->
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onCuratedThemeChange(theme)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Immutable
private data class PreviewPalette(
    val canvas: Color,
    val card: Color,
    val chrome: Color,
    val border: Color,
    val ink: Color,
    val muted: Color,
    val primary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val hero: Color,
    val heroInk: Color,
    val heroMuted: Color,
    val heroAccent: Color,
    val heroTrack: Color,
    val heroButton: Color,
    val onHeroButton: Color,
    val isDark: Boolean
)

private fun previewPaletteFor(
    theme: CuratedTheme,
    darkTheme: Boolean,
    amoledBlack: Boolean
): PreviewPalette {
    val s = theme.spec
    if (s == null) {
        val base = if (darkTheme) {
            PreviewPalette(
                canvas = PrimerCanvasDark,
                card = PrimerCardDark,
                chrome = PrimerChromeDark,
                border = PrimerBorderDark,
                ink = PrimerInkDark,
                muted = PrimerMutedDark,
                primary = PrimerBlueDark,
                primaryContainer = PrimerBlueContainerDark,
                onPrimaryContainer = OnPrimerBlueContainerDark,
                secondary = PrimerSecondaryDark,
                hero = PrimerHeroDark,
                heroInk = OnPrimerHeroDark,
                heroMuted = PrimerHeroMutedDark,
                heroAccent = PrimerHeroAccentDark,
                heroTrack = PrimerHeroTrackDark,
                heroButton = PrimerHeroButtonDark,
                onHeroButton = OnPrimerHeroButtonDark,
                isDark = true
            )
        } else {
            PreviewPalette(
                canvas = PrimerCanvasLight,
                card = PrimerCardLight,
                chrome = PrimerChromeLight,
                border = PrimerBorderLight,
                ink = PrimerInkLight,
                muted = PrimerMutedLight,
                primary = PrimerBlueLight,
                primaryContainer = PrimerBlueContainerLight,
                onPrimaryContainer = OnPrimerBlueContainerLight,
                secondary = PrimerSecondaryLight,
                hero = PrimerHeroLight,
                heroInk = OnPrimerHeroLight,
                heroMuted = PrimerHeroMutedLight,
                heroAccent = PrimerHeroAccentLight,
                heroTrack = PrimerHeroTrackLight,
                heroButton = PrimerHeroButtonLight,
                onHeroButton = OnPrimerHeroButtonLight,
                isDark = false
            )
        }
        return if (darkTheme && amoledBlack) {
            base.copy(
                canvas = Color.Black,
                card = Color(0xFF0C0C10),
                chrome = Color(0xFF09090D),
                border = Color(0xFF262632),
                hero = Color(0xFF050508),
                heroTrack = Color(0xFF2A2936)
            )
        } else base
    }

    val baseScheme = buildCuratedColorScheme(theme, darkTheme)
    val baseStudy = buildCuratedStudyColors(theme, darkTheme)
    val scheme = if (darkTheme && amoledBlack) applyAmoledOverride(baseScheme) else baseScheme
    val study = if (darkTheme && amoledBlack) applyAmoledStudyOverride(baseStudy) else baseStudy
    return PreviewPalette(
        canvas = scheme.background,
        card = scheme.surfaceContainerLowest,
        chrome = scheme.surfaceContainer,
        border = scheme.outlineVariant,
        ink = scheme.onBackground,
        muted = scheme.onSurfaceVariant,
        primary = scheme.primary,
        primaryContainer = scheme.primaryContainer,
        onPrimaryContainer = scheme.onPrimaryContainer,
        secondary = scheme.secondary,
        hero = study.heroContainer,
        heroInk = study.onHero,
        heroMuted = study.heroMuted,
        heroAccent = study.heroAccent,
        heroTrack = study.heroTrack,
        heroButton = study.heroButton,
        onHeroButton = study.onHeroButton,
        isDark = darkTheme
    )
}

/**
 * Architectural miniature preview of the real application showing canvas, cards,
 * hero cover, spine decks, typography, borders, and navigation bar together.
 */
@Composable
private fun LiveThemePreviewCard(
    activeTheme: CuratedTheme,
    isDark: Boolean,
    amoledBlack: Boolean
) {
    val scheme = MaterialTheme.colorScheme
    val study = LocalStudyColors.current

    var pop by remember { mutableStateOf(false) }
    LaunchedEffect(activeTheme, isDark, amoledBlack) {
        pop = true
        delay(160)
        pop = false
    }
    val scale by animateFloatAsState(
        targetValue = if (pop) 1.012f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "preview_scale"
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = scheme.surfaceContainerLowest,
        shadowElevation = if (isDark) 0.dp else 3.dp,
        border = BorderStroke(1.dp, scheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .testTag("themes_live_preview")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Miniature app viewport
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(scheme.background)
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Good evening",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = scheme.onBackground
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = scheme.primaryContainer
                    ) {
                        Text(
                            text = "7d streak",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = scheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                // Miniature focal Study cover
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = study.heroContainer,
                    border = BorderStroke(0.9.dp, study.heroTrack.copy(alpha = 0.85f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Due today",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp
                                ),
                                color = study.heroMuted
                            )
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "12",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = study.onHero
                                )
                                Text(
                                    text = "cards ready",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = study.heroMuted,
                                    modifier = Modifier.padding(bottom = 2.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.75f)
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(study.heroTrack)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.68f)
                                        .fillMaxHeight()
                                        .clip(CircleShape)
                                        .background(study.heroAccent)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = study.heroButton
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = study.onHeroButton,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Study",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = study.onHeroButton
                                )
                            }
                        }
                    }
                }

                // Miniature spine deck cards matching real Home/Decks UI
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MiniSpineDeck(
                        title = "Languages",
                        meta = "8 due",
                        spineColor = scheme.primary,
                        cardColor = scheme.surfaceContainerLowest,
                        borderColor = scheme.outlineVariant,
                        ink = scheme.onSurface,
                        muted = scheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    MiniSpineDeck(
                        title = "History",
                        meta = "4 due",
                        spineColor = scheme.secondary,
                        cardColor = scheme.surfaceContainerLowest,
                        borderColor = scheme.outlineVariant,
                        ink = scheme.onSurface,
                        muted = scheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Miniature navigation bar chrome
            HorizontalDivider(color = scheme.outlineVariant, thickness = 0.8.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(scheme.surfaceContainer)
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MiniNavItem("Home", selected = true, scheme.primary, scheme.primaryContainer, scheme.onSurfaceVariant)
                MiniNavItem("Decks", selected = false, scheme.primary, scheme.primaryContainer, scheme.onSurfaceVariant)
                MiniNavItem("Profile", selected = false, scheme.primary, scheme.primaryContainer, scheme.onSurfaceVariant)
            }

            // Active theme metadata bar
            HorizontalDivider(color = scheme.outlineVariant, thickness = 0.8.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(scheme.surfaceContainerLowest)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                AnimatedContent(
                    targetState = activeTheme,
                    transitionSpec = {
                        (fadeIn(tween(200)) + scaleIn(tween(200), initialScale = 0.97f)) togetherWith
                            fadeOut(tween(140))
                    },
                    label = "preview_theme_title",
                    modifier = Modifier.weight(1f)
                ) { theme ->
                    Column {
                        Text(
                            text = theme.displayName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = scheme.onSurface
                        )
                        if (theme.subtitle.isNotBlank()) {
                            Text(
                                text = theme.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = scheme.surfaceContainerLow,
                    border = BorderStroke(0.6.dp, scheme.outlineVariant)
                ) {
                    Text(
                        text = when {
                            amoledBlack -> "Pure black"
                            isDark -> "Dark"
                            else -> "Light"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniSpineDeck(
    title: String,
    meta: String,
    spineColor: Color,
    cardColor: Color,
    borderColor: Color,
    ink: Color,
    muted: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = cardColor,
        border = BorderStroke(0.7.dp, borderColor),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(spineColor)
            )
            Column(
                modifier = Modifier
                    .padding(horizontal = 9.dp)
                    .weight(1f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = meta,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    color = muted,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun MiniNavItem(
    label: String,
    selected: Boolean,
    primary: Color,
    pillColor: Color,
    muted: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .width(if (selected) 26.dp else 12.dp)
                .height(10.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(if (selected) pillColor else muted.copy(alpha = 0.28f)),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(primary)
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
            ),
            color = if (selected) primary else muted
        )
    }
}

@Composable
private fun ThemeSectionCard(content: @Composable ColumnScope.() -> Unit) {
    val isDark = LocalStudyColors.current.isDark
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = if (isDark) 0.dp else 1.dp,
        border = BorderStroke(
            width = if (isDark) 0.8.dp else 0.6.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.78f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth(), content = content)
    }
}

@Composable
private fun ThemeGridBlock(
    title: String,
    subtitle: String,
    themes: List<CuratedTheme>,
    activeTheme: CuratedTheme,
    activeIsDark: Boolean,
    activeAmoled: Boolean,
    onSelect: (CuratedTheme) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(modifier = Modifier.padding(horizontal = 4.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (themes.size == 1) {
                val theme = themes.single()
                val selected = activeTheme == theme
                ThemeTile(
                    theme = theme,
                    palette = previewPaletteFor(theme, activeIsDark, activeAmoled),
                    selected = selected,
                    onClick = { onSelect(theme) },
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                themes.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { theme ->
                            val selected = activeTheme == theme
                            ThemeTile(
                                theme = theme,
                                palette = previewPaletteFor(theme, activeIsDark, activeAmoled),
                                selected = selected,
                                onClick = { onSelect(theme) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeTile(
    theme: CuratedTheme,
    palette: PreviewPalette,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tagKey = theme.key.ifEmpty { "github" }
    val scale by animateFloatAsState(
        targetValue = if (selected) 1f else 0.988f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "tile_scale_$tagKey"
    )
    val borderWidth by animateDpAsState(
        targetValue = if (selected) 1.6.dp else 0.6.dp,
        animationSpec = tween(200),
        label = "tile_bw_$tagKey"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) palette.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f),
        animationSpec = tween(220),
        label = "tile_bc_$tagKey"
    )

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.card,
        shadowElevation = if (!palette.isDark && selected) 3.dp else if (!palette.isDark) 1.dp else 0.dp,
        border = BorderStroke(width = borderWidth, color = borderColor),
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("curated_theme_$tagKey")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Miniature application mockup showing canvas, hero, spine decks & nav bar
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.canvas)
                        .padding(start = 9.dp, end = 9.dp, top = 9.dp, bottom = 7.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        // Top app bar stub
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(34.dp)
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(palette.ink.copy(alpha = 0.72f))
                            )
                            Box(
                                modifier = Modifier
                                    .width(14.dp)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(palette.primaryContainer)
                            )
                        }

                        // Mini Hero Study card
                        Surface(
                            shape = RoundedCornerShape(7.dp),
                            color = palette.hero,
                            border = BorderStroke(0.6.dp, palette.heroTrack.copy(alpha = 0.85f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(30.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .width(20.dp)
                                            .height(2.5.dp)
                                            .clip(CircleShape)
                                            .background(palette.heroAccent)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .width(36.dp)
                                            .height(3.5.dp)
                                            .clip(CircleShape)
                                            .background(palette.heroInk.copy(alpha = 0.82f))
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .width(22.dp)
                                        .height(13.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(palette.heroButton),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(9.dp)
                                            .height(2.dp)
                                            .clip(CircleShape)
                                            .background(palette.onHeroButton.copy(alpha = 0.9f))
                                    )
                                }
                            }
                        }

                        // Two mini spine decks
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            MiniTileDeck(palette.primary, palette.card, palette.border, palette.muted, Modifier.weight(1f))
                            MiniTileDeck(palette.secondary, palette.card, palette.border, palette.muted, Modifier.weight(1f))
                        }
                    }

                    androidx.compose.animation.AnimatedVisibility(
                        visible = selected,
                        enter = fadeIn(tween(150)) + scaleIn(
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                            initialScale = 0.5f
                        ),
                        exit = fadeOut(tween(110)) + scaleOut(targetScale = 0.6f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(19.dp)
                                .clip(CircleShape)
                                .background(palette.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Selected",
                                tint = bestOnColor(palette.primary),
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }

                // Miniature bottom navigation chrome bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(0.6.dp)
                        .background(palette.border)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .background(palette.chrome)
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(18.dp)
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(palette.primaryContainer)
                    )
                    Box(
                        modifier = Modifier
                            .width(10.dp)
                            .height(3.dp)
                            .clip(CircleShape)
                            .background(palette.muted.copy(alpha = 0.42f))
                    )
                    Box(
                        modifier = Modifier
                            .width(10.dp)
                            .height(3.dp)
                            .clip(CircleShape)
                            .background(palette.muted.copy(alpha = 0.42f))
                    )
                }
            }

            // Card footer with theme name, subtitle, mode label & dual palette swatches
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.6.dp)
                    .background(palette.border)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 11.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = theme.displayName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = palette.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(palette.primary)
                        )
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(palette.secondary)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (theme.subtitle.isNotBlank()) {
                        Text(
                            text = theme.subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                    Text(
                        text = if (palette.isDark) "Dark" else "Light",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = palette.muted.copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniTileDeck(
    spineColor: Color,
    cardColor: Color,
    borderColor: Color,
    muted: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(5.dp),
        color = cardColor,
        border = BorderStroke(0.5.dp, borderColor),
        modifier = modifier.height(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight()
                    .background(spineColor)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.65f)
                    .height(2.5.dp)
                    .clip(CircleShape)
                    .background(muted.copy(alpha = 0.50f))
            )
        }
    }
}
