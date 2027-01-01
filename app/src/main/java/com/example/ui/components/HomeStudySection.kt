package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CARDS_PER_SESSION_OPTIONS
import com.example.data.Label
import com.example.data.LabelWithStats
import com.example.data.OverallProgressStats
import com.example.ui.theme.LabelStyleUi
import com.example.ui.theme.LocalStudyColors

/**
 * Editorial folio-cover Study stage merged directly into the Home screen.
 * Combines daily review progress, due card hero count, primary Study trigger,
 * tonal quick-queue strip, session limit selector, and deck shortcuts.
 */
@Composable
fun HomeStudySection(
    labels: List<LabelWithStats>,
    overall: OverallProgressStats,
    continueLabel: LabelWithStats?,
    reviewedToday: Int,
    dailyGoal: Int,
    cardsPerSession: Int,
    onCardsPerSessionChange: (Int) -> Unit,
    onStudyDueToday: () -> Unit,
    onStudyDifficult: () -> Unit,
    onStudyFavorites: () -> Unit,
    onStudyAll: () -> Unit,
    onStudyLabel: (Label) -> Unit,
    onOpenDecks: () -> Unit,
    modifier: Modifier = Modifier,
    showPrimaryEmptyCta: Boolean = true
) {
    val studyColors = LocalStudyColors.current
    val safeGoal = dailyGoal.coerceAtLeast(1)
    val dailyProgress = (reviewedToday.toFloat() / safeGoal.toFloat()).coerceIn(0f, 1f)

    if (overall.totalCards == 0) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            shadowElevation = if (studyColors.isDark) 0.dp else 1.dp,
            border = BorderStroke(
                width = if (studyColors.isDark) 0.8.dp else 0.6.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f)
            ),
            modifier = modifier
                .fillMaxWidth()
                .testTag("home_study_section")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(studyColors.knewContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Layers,
                        contentDescription = null,
                        tint = studyColors.knew,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Ready when you are",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Study desk",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Cards you add will appear here for daily review.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (showPrimaryEmptyCta) {
                    Button(
                        onClick = onOpenDecks,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = studyColors.heroButton,
                            contentColor = studyColors.onHeroButton
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("home_study_open_decks_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Decks")
                    }
                } else {
                    OutlinedButton(
                        onClick = onOpenDecks,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("home_study_open_decks_button")
                    ) {
                        Text("Open")
                    }
                }
            }
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_study_section"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Primary folio-cover focal stage: big due count + daily goal ring + Study action
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = studyColors.heroContainer,
            shadowElevation = if (studyColors.isDark) 0.dp else 1.dp,
            border = BorderStroke(
                width = 0.6.dp,
                color = studyColors.heroTrack.copy(alpha = 0.85f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (overall.dueTodayCount > 0) "Due for review" else "All caught up",
                            style = MaterialTheme.typography.labelSmall,
                            color = studyColors.heroMuted
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = overall.dueTodayCount.toString(),
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = 46.sp,
                                    lineHeight = 46.sp,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = studyColors.onHero
                            )
                            Text(
                                text = if (overall.dueTodayCount == 1) "card today" else "cards today",
                                style = MaterialTheme.typography.bodyMedium,
                                color = studyColors.heroMuted,
                                modifier = Modifier.padding(bottom = 7.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (overall.dueTodayCount > 0) {
                                "$reviewedToday of $dailyGoal daily goal done"
                            } else {
                                "Goal $reviewedToday/$dailyGoal · practice any queue below"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = studyColors.heroMuted
                        )
                    }

                    GoalRing(
                        progress = dailyProgress,
                        size = 76.dp,
                        strokeWidth = 7.dp,
                        activeColor = if (dailyProgress >= 1f) studyColors.heroComplete else studyColors.heroAccent,
                        trackColor = studyColors.heroTrack
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$reviewedToday",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = studyColors.onHero
                            )
                            Text(
                                text = "/ $dailyGoal",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.5.sp,
                                    letterSpacing = 0.sp,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = studyColors.heroMuted
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = {
                            when {
                                overall.dueTodayCount > 0 -> onStudyDueToday()
                                continueLabel != null -> onStudyLabel(continueLabel.label)
                                else -> onStudyAll()
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = studyColors.heroButton,
                            contentColor = studyColors.onHeroButton
                        ),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("home_primary_study_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (overall.dueTodayCount > 0) "Start session" else "Practice now",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1
                        )
                    }

                    if (continueLabel != null && overall.dueTodayCount > 0) {
                        val accent = LabelStyleUi.resolveColor(continueLabel.label.colorKey)
                        OutlinedButton(
                            onClick = { onStudyLabel(continueLabel.label) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, studyColors.heroTrack),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = studyColors.onHero,
                                containerColor = studyColors.onHero.copy(alpha = 0.06f)
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(accent)
                            )
                            Spacer(modifier = Modifier.width(7.dp))
                            Text(
                                text = continueLabel.label.name,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.widthIn(max = 98.dp)
                            )
                        }
                    }
                }
            }
        }

        // Open-canvas quick queues (no nested white box clutter)
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            StudyQueueTile(
                icon = Icons.Rounded.Schedule,
                label = "Due",
                count = overall.dueTodayCount,
                accentColor = MaterialTheme.colorScheme.primary,
                enabled = overall.dueTodayCount > 0,
                testTag = "home_mode_due",
                onClick = onStudyDueToday,
                modifier = Modifier.weight(1f)
            )
            StudyQueueTile(
                icon = Icons.Rounded.WarningAmber,
                label = "Hard",
                count = overall.difficultCount,
                accentColor = studyColors.again,
                enabled = overall.difficultCount > 0,
                testTag = "home_mode_difficult",
                onClick = onStudyDifficult,
                modifier = Modifier.weight(1f)
            )
            StudyQueueTile(
                icon = Icons.Rounded.Star,
                label = "Saved",
                count = overall.favoriteCount,
                accentColor = studyColors.bookmark,
                enabled = overall.favoriteCount > 0,
                testTag = "home_mode_favorites",
                onClick = onStudyFavorites,
                modifier = Modifier.weight(1f)
            )
            StudyQueueTile(
                icon = Icons.Rounded.Layers,
                label = "All",
                count = overall.totalCards,
                accentColor = studyColors.info,
                enabled = overall.totalCards > 0,
                testTag = "home_mode_all",
                onClick = onStudyAll,
                modifier = Modifier.weight(1f)
            )
        }

        // Restrained session length row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Session",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(end = 4.dp)
            )
            CARDS_PER_SESSION_OPTIONS.forEach { option ->
                val selected = cardsPerSession == option
                val labelText = if (option == 0) "All" else "$option cards"
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (selected) MaterialTheme.colorScheme.onBackground
                    else MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onCardsPerSessionChange(option) }
                        .testTag("home_session_size_$option")
                ) {
                    Text(
                        text = labelText,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        color = if (selected) MaterialTheme.colorScheme.background
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }

        // Color-coded quick deck-spine shortcuts
        val playableLabels = labels.filter { it.cardCount > 0 }.take(6)
        if (playableLabels.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                playableLabels.forEach { stats ->
                    val color = LabelStyleUi.resolveColor(stats.label.colorKey)
                    val icon = LabelStyleUi.resolveIcon(stats.label.iconKey)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        shadowElevation = if (studyColors.isDark) 0.dp else 1.dp,
                        border = BorderStroke(
                            width = if (studyColors.isDark) 1.dp else 0.5.dp,
                            color = color.copy(alpha = if (studyColors.isDark) 0.42f else 0.28f)
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onStudyLabel(stats.label) }
                            .testTag("home_quick_label_${stats.label.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(color),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            Text(
                                text = stats.label.name,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (stats.dueCount > 0) {
                                Text(
                                    text = "${stats.dueCount}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = color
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
private fun StudyQueueTile(
    icon: ImageVector,
    label: String,
    count: Int,
    accentColor: Color,
    enabled: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalStudyColors.current.isDark
    val alpha = if (enabled) 1f else 0.45f
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 0.dp,
        border = BorderStroke(
            width = 0.6.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = (if (isDark) 0.72f else 0.80f) * alpha)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(accentColor.copy(alpha = if (enabled) 0.16f else 0.08f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor.copy(alpha = alpha),
                    modifier = Modifier.size(15.dp)
                )
            }
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum"
                ),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = alpha)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
