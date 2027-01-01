package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppSettings
import com.example.data.ThemeMode
import com.example.ui.theme.AccentColorOption
import com.example.ui.theme.CuratedTheme
import com.example.ui.theme.LocalStudyColors
import com.example.ui.theme.SurfaceStyle

/**
 * Dedicated Themes page opened from Settings -> Appearance -> Themes.
 * Lets users adjust Light/Dark/System mode, primary accent color (Purple default),
 * and Standard vs. Glass surface style. The 12 curated themes appear only once
 * Advanced settings are unlocked.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemesScreen(
    settings: AppSettings,
    onThemeModeChange: (ThemeMode) -> Unit,
    onAccentColorChange: (AccentColorOption) -> Unit,
    onSurfaceStyleChange: (SurfaceStyle) -> Unit,
    onCuratedThemeChange: (CuratedTheme?) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val isDark = LocalStudyColors.current.isDark
    val selectedAccent = AccentColorOption.fromKey(settings.accentColorKey)
    val selectedSurface = SurfaceStyle.fromKey(settings.surfaceStyleKey)
    val selectedCurated = if (settings.advancedSettingsUnlocked) {
        CuratedTheme.fromKeyOrNull(settings.curatedThemeKey)
    } else {
        null
    }

    Scaffold(
        modifier = modifier,
        containerColor = if (selectedSurface == SurfaceStyle.GLASS) Color.Transparent else MaterialTheme.colorScheme.background,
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
                // Mode
                item {
                    SettingsSection(title = "Mode") {
                        Column(modifier = Modifier.padding(16.dp)) {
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

                // Surface style: Standard vs Glass
                item {
                    SettingsSection(title = "Surface style") {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SurfaceStyle.entries.forEach { style ->
                                SurfaceStyleCard(
                                    style = style,
                                    selected = selectedSurface == style,
                                    isDark = isDark,
                                    onClick = { onSurfaceStyleChange(style) }
                                )
                            }
                        }
                    }
                }

                // Primary color (Purple default)
                item {
                    SettingsSection(
                        title = "Primary color",
                        subtitle = if (selectedCurated != null) {
                            "Picking a color switches back from ${selectedCurated.displayName}."
                        } else {
                            "Purple is the default accent color."
                        }
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val rows = AccentColorOption.entries.chunked(4)
                            rows.forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rowItems.forEach { option ->
                                        AccentSwatchItem(
                                            option = option,
                                            isDark = isDark,
                                            selected = selectedCurated == null && selectedAccent == option,
                                            onClick = { onAccentColorChange(option) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 12 Curated Themes (only visible when Advanced settings are unlocked)
                if (settings.advancedSettingsUnlocked) {
                    item {
                        SettingsSection(
                            title = "Advanced themes",
                            subtitle = "12 handcrafted palettes unlocked from Advanced settings"
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (selectedCurated != null) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Active: ${selectedCurated.displayName}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        TextButton(
                                            onClick = { onCuratedThemeChange(null) },
                                            modifier = Modifier.testTag("themes_reset_default_button")
                                        ) {
                                            Text("Reset")
                                        }
                                    }
                                }
                                CuratedThemesGrid(
                                    selectedTheme = selectedCurated,
                                    isDark = isDark,
                                    onSelect = onCuratedThemeChange
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SurfaceStyleCard(
    style: SurfaceStyle,
    selected: Boolean,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val borderColor = if (selected) primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
    val bgColor = if (selected) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDark) 0.35f else 0.45f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(if (selected) 1.5.dp else 0.8.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("surface_style_${style.key}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Mini visual preview badge
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (style == SurfaceStyle.GLASS) {
                            Brush.linearGradient(
                                listOf(
                                    primary.copy(alpha = if (isDark) 0.55f else 0.38f),
                                    Color.White.copy(alpha = if (isDark) 0.16f else 0.72f)
                                )
                            )
                        } else {
                            Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.surfaceContainerHigh,
                                    MaterialTheme.colorScheme.surfaceContainerLowest
                                )
                            )
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (style == SurfaceStyle.GLASS) {
                                Color.White.copy(alpha = if (isDark) 0.28f else 0.78f)
                            } else {
                                primary.copy(alpha = 0.85f)
                            }
                        )
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = style.displayName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = style.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (selected) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Selected",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AccentSwatchItem(
    option: AccentColorOption,
    isDark: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val swatch = if (isDark) option.swatchDark else option.swatchLight
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 2.dp)
            .testTag("accent_color_${option.key}")
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(swatch),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "${option.displayName} selected",
                    tint = if (isDark) Color(0xFF16111F) else Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Text(
            text = option.displayName,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun CuratedThemesGrid(
    selectedTheme: CuratedTheme?,
    isDark: Boolean,
    onSelect: (CuratedTheme) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        CuratedTheme.entries.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { theme ->
                    CuratedThemeTile(
                        theme = theme,
                        isDark = isDark,
                        selected = selectedTheme == theme,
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

@Composable
private fun CuratedThemeTile(
    theme: CuratedTheme,
    isDark: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = theme.spec
    val canvas = if (isDark) s.darkCanvas else s.lightCanvas
    val card = if (isDark) s.darkCard else s.lightCard
    val primary = if (isDark) s.darkPrimary else s.lightPrimary
    val secondary = if (isDark) s.darkSecondary else s.lightSecondary

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = card,
        border = BorderStroke(
            width = if (selected) 2.dp else 0.8.dp,
            color = if (selected) primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
        ),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("curated_theme_${theme.key}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Color palette preview bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(canvas)
                    .padding(horizontal = 6.dp),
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
                    color = if (isDark) s.darkInk else s.lightInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = theme.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isDark) s.darkMuted else s.lightMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
