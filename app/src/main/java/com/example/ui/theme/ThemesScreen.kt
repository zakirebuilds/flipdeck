package com.example.ui.theme

import androidx.activity.compose.BackHandler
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
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppSettings
import com.example.data.ThemeMode

/**
 * Unified Themes screen in ui/theme/:
 * - Theme mode segmented row (System / Light / Dark)
 * - Pure black (AMOLED) toggle
 * - Standard themes: Violet (default), Neon, and Lavender
 * - 9 additional themes shown only once hidden Advanced settings are unlocked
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
                // Theme mode selector (System / Light / Dark)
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
                                        onClick = { onThemeModeChange(mode) },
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

                // Pure Black (AMOLED) option
                item {
                    ThemeSectionCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onAmoledToggle(!settings.amoledBlackEnabled) }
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
                                onCheckedChange = onAmoledToggle,
                                modifier = Modifier.testTag("themes_amoled_switch")
                            )
                        }
                    }
                }

                // Standard themes: Violet (default), Neon, Lavender
                item {
                    ThemeGridBlock(
                        title = "COLOR PALETTES",
                        subtitle = "Active: ${activeTheme.displayName}",
                        themes = CuratedTheme.STANDARD_THEMES,
                        activeTheme = activeTheme,
                        isDark = isDark,
                        amoledBlack = amoledPreview,
                        onSelect = onCuratedThemeChange
                    )
                }

                // Extra 9 themes unlocked in hidden Advanced settings
                if (settings.advancedSettingsUnlocked) {
                    item {
                        ThemeGridBlock(
                            title = "MORE THEMES",
                            subtitle = "${CuratedTheme.ADVANCED_THEMES.size} extra themes unlocked in Advanced settings",
                            themes = CuratedTheme.ADVANCED_THEMES,
                            activeTheme = activeTheme,
                            isDark = isDark,
                            amoledBlack = amoledPreview,
                            onSelect = onCuratedThemeChange
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeSectionCard(content: @Composable ColumnScope.() -> Unit) {
    val isDark = LocalStudyColors.current.isDark
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            width = if (isDark) 1.dp else 0.6.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark) 0.72f else 0.5f)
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
    isDark: Boolean,
    amoledBlack: Boolean,
    onSelect: (CuratedTheme) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(modifier = Modifier.padding(horizontal = 4.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            themes.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { theme ->
                        ThemeTile(
                            theme = theme,
                            isDark = isDark,
                            amoledBlack = amoledBlack,
                            selected = activeTheme == theme,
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

@Composable
private fun ThemeTile(
    theme: CuratedTheme,
    isDark: Boolean,
    amoledBlack: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = theme.spec
    val canvas = when {
        amoledBlack && isDark -> Color.Black
        s != null -> if (isDark) s.darkCanvas else s.lightCanvas
        isDark -> AubergineCanvas
        else -> LavenderMistCanvas
    }
    val card = when {
        amoledBlack && isDark -> Color(0xFF0A0A0E)
        s != null -> if (isDark) s.darkCard else s.lightCard
        isDark -> AubergineCard
        else -> PurePearlCard
    }
    val primary = when {
        s != null -> if (isDark) s.darkPrimary else s.lightPrimary
        isDark -> SoftVioletDark
        else -> RoyalViolet
    }
    val secondary = when {
        s != null -> if (isDark) s.darkSecondary else s.lightSecondary
        isDark -> IrisLavenderDark
        else -> IrisLavender
    }
    val ink = when {
        s != null -> if (isDark) s.darkInk else s.lightInk
        isDark -> PearlText
        else -> AubergineInk
    }
    val muted = when {
        s != null -> if (isDark) s.darkMuted else s.lightMuted
        isDark -> LavenderNeutralMuted
        else -> PlumNeutralMuted
    }
    val tagKey = theme.key.ifEmpty { "violet" }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = card,
        border = BorderStroke(
            width = if (selected) 2.dp else 0.9.dp,
            color = if (selected) primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.72f)
        ),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("curated_theme_$tagKey")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(canvas)
                    .padding(horizontal = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(primary)
                )
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(secondary)
                )
                Spacer(modifier = Modifier.weight(1f))
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Selected",
                        tint = primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Column {
                Text(
                    text = theme.displayName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = theme.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
