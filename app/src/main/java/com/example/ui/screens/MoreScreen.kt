package com.example.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.OfflinePin
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.EditorialCard
import com.example.ui.theme.LocalStudyColors

/**
 * Organized "More" hub housing secondary tools and preferences so Home stays calm
 * and uncluttered: Achievements, External AI Guide, JSON Format Guide, Local Import/Export,
 * Feature Management, Settings, Beginner Walkthrough, and Offline Privacy summary.
 */
@Composable
fun MoreScreen(
    totalDecks: Int,
    totalCards: Int,
    currentStreak: Int,
    unlockedBadges: Int,
    totalBadges: Int,
    achievementsEnabled: Boolean,
    onOpenAwards: () -> Unit,
    onOpenAiGuide: () -> Unit,
    onOpenJsonGuide: () -> Unit,
    onImportClick: () -> Unit,
    onExportClick: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val studyColors = LocalStudyColors.current

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                ) {
                    Text(
                        text = "More",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tools, guides, customization, and local backups",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = 20.dp,
                        top = 4.dp,
                        bottom = 36.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Compact library snapshot
                    item {
                        EditorialCard(cornerRadius = 22.dp) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MoreStatCell(totalDecks.toString(), "Decks", Modifier.weight(1f))
                                MoreStatCell(totalCards.toString(), "Cards", Modifier.weight(1f))
                                MoreStatCell("${currentStreak}d", "Streak", Modifier.weight(1f))
                                MoreStatCell("$unlockedBadges/$totalBadges", "Badges", Modifier.weight(1f))
                            }
                        }
                    }

                    // Progress & Rewards
                    if (achievementsEnabled) {
                        item {
                            MoreGroup(title = "Progress & motivation") {
                                MoreRow(
                                    icon = Icons.Outlined.WorkspacePremium,
                                    iconTint = studyColors.bookmark,
                                    iconBg = studyColors.bookmarkContainer,
                                    title = "Achievements & streak calendar",
                                    subtitle = "$unlockedBadges of $totalBadges badges unlocked from real study data",
                                    testTag = "more_achievements_row",
                                    onClick = onOpenAwards
                                )
                            }
                        }
                    }

                    // Flashcard creation & JSON import (100% offline workflow)
                    item {
                        MoreGroup(title = "Create & import cards") {
                            MoreRow(
                                icon = Icons.Outlined.AutoAwesome,
                                iconTint = MaterialTheme.colorScheme.primary,
                                iconBg = MaterialTheme.colorScheme.primaryContainer,
                                title = "AI Flashcard Creation Guide",
                                subtitle = "Copy a prompt for ChatGPT, Claude, or Gemini, then import the JSON",
                                testTag = "more_ai_guide_row",
                                onClick = onOpenAiGuide
                            )
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant,
                                modifier = Modifier.padding(horizontal = 18.dp)
                            )
                            MoreRow(
                                icon = Icons.Outlined.Code,
                                iconTint = studyColors.info,
                                iconBg = studyColors.infoContainer,
                                title = "JSON Format & Import Guide",
                                subtitle = "Exact schema, valid/invalid examples, and sample file download",
                                testTag = "more_json_guide_row",
                                onClick = onOpenJsonGuide
                            )
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant,
                                modifier = Modifier.padding(horizontal = 18.dp)
                            )
                            MoreRow(
                                icon = Icons.Outlined.FileUpload,
                                iconTint = MaterialTheme.colorScheme.primary,
                                iconBg = MaterialTheme.colorScheme.surfaceContainerHigh,
                                title = "Import JSON file",
                                subtitle = "Pick a local .json file to validate and preview before importing",
                                testTag = "more_import_json_row",
                                onClick = onImportClick
                            )
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant,
                                modifier = Modifier.padding(horizontal = 18.dp)
                            )
                            MoreRow(
                                icon = Icons.Outlined.FileDownload,
                                iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                                iconBg = MaterialTheme.colorScheme.surfaceContainerHigh,
                                title = "Export JSON backup",
                                subtitle = "Save all decks, cards, hints, and progress locally on this device",
                                testTag = "more_export_json_row",
                                onClick = onExportClick
                            )
                        }
                    }

                    // App & preferences
                    item {
                        MoreGroup(title = "Preferences & help") {
                            MoreRow(
                                icon = Icons.Outlined.Tune,
                                iconTint = MaterialTheme.colorScheme.primary,
                                iconBg = MaterialTheme.colorScheme.primaryContainer,
                                title = "Settings & feature management",
                                subtitle = "Customize themes, goals, Home widgets, tabs, and optional features",
                                testTag = "more_settings_row",
                                onClick = onOpenSettings
                            )
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant,
                                modifier = Modifier.padding(horizontal = 18.dp)
                            )
                            MoreRow(
                                icon = Icons.Outlined.HelpOutline,
                                iconTint = studyColors.info,
                                iconBg = studyColors.infoContainer,
                                title = "Beginner walkthrough",
                                subtitle = "Learn decks, hints, JSON import, AI prompts, and spaced repetition",
                                testTag = "more_guide_row",
                                onClick = onOpenGuide
                            )
                        }
                    }

                    // Honest offline privacy card
                    item {
                        EditorialCard(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            cornerRadius = 20.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(studyColors.knewContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.OfflinePin,
                                        contentDescription = null,
                                        tint = studyColors.knew,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "100% offline & private",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "FlipDeck requires no internet connection, account, or API key. All decks, hints, analytics, and settings stay strictly on your device.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MoreStatCell(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum"
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun MoreGroup(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 6.dp)
        )
        EditorialCard(cornerRadius = 22.dp) {
            Column(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    }
}

@Composable
private fun MoreRow(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
