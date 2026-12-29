package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CARDS_PER_SESSION_OPTIONS
import com.example.data.Label
import com.example.data.LabelWithStats
import com.example.data.OverallProgressStats
import com.example.ui.components.EditorialCard
import com.example.ui.components.MasteryProgressBar
import com.example.ui.components.SectionHeading
import com.example.ui.theme.LocalStudyColors

/**
 * Dedicated Study tab hub allowing one-tap launch into Due Today, Difficult,
 * Favorites, Practice All, or any individual deck with session length tuning.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudyHubScreen(
    labels: List<LabelWithStats>,
    overall: OverallProgressStats,
    cardsPerSession: Int,
    onCardsPerSessionChange: (Int) -> Unit,
    onStudyDueToday: () -> Unit,
    onStudyDifficult: () -> Unit,
    onStudyFavorites: () -> Unit,
    onStudyAll: () -> Unit,
    onStudyLabel: (Label) -> Unit,
    onOpenDecks: () -> Unit,
    modifier: Modifier = Modifier
) {
    val studyColors = LocalStudyColors.current
    val studyableDecks = labels.filter { it.cardCount > 0 }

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
            LazyColumn(
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 16.dp,
                    bottom = 32.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
            ) {
                item {
                    Column {
                        Text(
                            text = "Study",
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Choose a focus mode or pick a deck below",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (overall.totalCards == 0) {
                    item {
                        EditorialCard(cornerRadius = 24.dp) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Style,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "No cards ready yet",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Open Decks to create a deck, tap it, and add your first card with a question on the front and the answer on the back.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(18.dp))
                                Button(
                                    onClick = onOpenDecks,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                ) {
                                    Text("Go to Decks to create a card")
                                }
                            }
                        }
                    }
                } else {
                    // Priority Due Today Hero
                    item {
                        EditorialCard(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            cornerRadius = 24.dp,
                            onClick = if (overall.dueTodayCount > 0) onStudyDueToday else onStudyAll,
                            modifier = Modifier.testTag("study_hub_due_card")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Schedule,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "SPACED REPETITION",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = if (overall.dueTodayCount > 0) "${overall.dueTodayCount} cards due today"
                                        else "You're caught up!",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (overall.dueTodayCount > 0) {
                                            "Timed right before memory fades."
                                        } else {
                                            "Want extra practice? Review any deck below."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = "Start due session",
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier
                                            .padding(14.dp)
                                            .size(24.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Focus modes grid
                    item {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            StudyModeCard(
                                icon = Icons.Rounded.WarningAmber,
                                title = "Difficult",
                                subtitle = "${overall.difficultCount} cards",
                                iconTint = studyColors.again,
                                iconContainer = studyColors.againContainer,
                                enabled = overall.difficultCount > 0,
                                onClick = onStudyDifficult,
                                modifier = Modifier.weight(1f)
                            )
                            StudyModeCard(
                                icon = Icons.Rounded.Star,
                                title = "Favorites",
                                subtitle = "${overall.favoriteCount} starred",
                                iconTint = studyColors.bookmark,
                                iconContainer = studyColors.bookmarkContainer,
                                enabled = overall.favoriteCount > 0,
                                onClick = onStudyFavorites,
                                modifier = Modifier.weight(1f)
                            )
                            StudyModeCard(
                                icon = Icons.Rounded.AllInclusive,
                                title = "All decks",
                                subtitle = "${overall.totalCards} cards",
                                iconTint = studyColors.info,
                                iconContainer = studyColors.infoContainer,
                                enabled = overall.totalCards > 0,
                                onClick = onStudyAll,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Session length quick selector
                    item {
                        EditorialCard(cornerRadius = 20.dp) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Session size",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    CARDS_PER_SESSION_OPTIONS.forEach { count ->
                                        FilterChip(
                                            selected = cardsPerSession == count,
                                            onClick = { onCardsPerSessionChange(count) },
                                            label = { Text(if (count == 0) "All" else "$count") },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Individual decks
                    item {
                        SectionHeading(title = "Study by deck")
                    }

                    items(studyableDecks, key = { it.label.id }) { stats ->
                        val pct = (stats.knownCount * 100) / stats.cardCount.coerceAtLeast(1)
                        EditorialCard(
                            onClick = { onStudyLabel(stats.label) },
                            cornerRadius = 20.dp
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = stats.label.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${stats.dueCount} due · ${stats.cardCount} cards · $pct% mastered",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Button(
                                        onClick = { onStudyLabel(stats.label) },
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    ) {
                                        Text("Start")
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                MasteryProgressBar(
                                    knownCount = stats.knownCount,
                                    learningCount = stats.learningCount,
                                    newCount = stats.newCount,
                                    height = 5.dp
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
private fun StudyModeCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconTint: Color,
    iconContainer: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    EditorialCard(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier),
        cornerRadius = 18.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (enabled) iconContainer else MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) iconTint else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(19.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (enabled) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}
