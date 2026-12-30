package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AnalyticsEngine
import com.example.data.DeckAnalytics
import com.example.data.Flashcard
import com.example.data.Label
import com.example.ui.components.CardStatusBadge
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.EditorialCard
import com.example.ui.components.GoalRing
import com.example.ui.components.KpiStatTile
import com.example.ui.components.MasteryProgressBar
import com.example.ui.components.RatingBreakdownCard
import com.example.ui.components.SectionHeading
import com.example.ui.components.StatusLegendItem
import com.example.ui.components.formatLastReviewed
import com.example.ui.theme.LabelStyleUi
import com.example.ui.theme.LocalStudyColors

/**
 * Upgraded Deck Analytics screen displaying completion ring, new/learning/mastered/due counts,
 * accuracy %, study time, avg time per card, rating breakdown, most difficult cards, and card list.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LabelProgressScreen(
    label: Label?,
    cards: List<Flashcard>,
    deckAnalytics: DeckAnalytics?,
    onBack: () -> Unit,
    onStudy: (Label) -> Unit,
    onResetProgress: (Long) -> Unit
) {
    BackHandler(onBack = onBack)

    val studyColors = LocalStudyColors.current
    var showResetDialog by remember { mutableStateOf(false) }

    val stats = deckAnalytics ?: label?.let {
        AnalyticsEngine.computeDeckAnalytics(it, cards, emptyList())
    }
    val labelColor = LabelStyleUi.resolveColor(label?.colorKey ?: stats?.colorKey)
    val labelIcon = LabelStyleUi.resolveIcon(label?.iconKey ?: stats?.iconKey)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("label_progress_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (label != null) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(labelColor.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = labelIcon,
                                    contentDescription = null,
                                    tint = labelColor,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = label?.name ?: "",
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Deck analytics",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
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
                    top = 8.dp,
                    bottom = 32.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
            ) {
                if (stats != null) {
                    item {
                        EditorialCard(cornerRadius = 24.dp) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Completion",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "${stats.totalCards} cards",
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "${stats.reviewDueCards} due · ${stats.totalReviews} reviews",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    GoalRing(
                                        progress = stats.completionPercent / 100f,
                                        size = 80.dp,
                                        strokeWidth = 8.dp,
                                        activeColor = labelColor
                                    ) {
                                        Text(
                                            text = "${stats.completionPercent}%",
                                            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))
                                MasteryProgressBar(
                                    knownCount = stats.masteredCards,
                                    learningCount = stats.learningCards,
                                    newCount = stats.newCards,
                                    height = 10.dp
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                    StatusLegendItem(studyColors.knew, "Mastered", stats.masteredCards)
                                    StatusLegendItem(studyColors.again, "Learning", stats.learningCards)
                                    StatusLegendItem(MaterialTheme.colorScheme.outline, "New", stats.newCards)
                                }

                                if (label != null && cards.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(18.dp))
                                    Button(
                                        onClick = { onStudy(label) },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("label_progress_study_button")
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(stringResource(R.string.study_label))
                                    }
                                    if (stats.totalReviews > 0 || stats.masteredCards > 0 || stats.learningCards > 0) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        OutlinedButton(
                                            onClick = { showResetDialog = true },
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("reset_label_progress_button")
                                        ) {
                                            Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(stringResource(R.string.reset_progress))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 2x2 KPI metrics
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                KpiStatTile(
                                    label = "Accuracy",
                                    value = stats.accuracyPercent?.let { "$it%" } ?: "—",
                                    subtext = "Good & Easy share",
                                    icon = Icons.Rounded.Psychology,
                                    accentColor = studyColors.knew,
                                    accentContainer = studyColors.knewContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                KpiStatTile(
                                    label = "Study time",
                                    value = AnalyticsEngine.formatDurationCompact(stats.totalStudyTimeMs),
                                    subtext = if (stats.avgTimePerCardMs > 0) {
                                        "avg ${AnalyticsEngine.formatDuration(stats.avgTimePerCardMs)}/card"
                                    } else {
                                        "tracked during study"
                                    },
                                    icon = Icons.Rounded.Timer,
                                    accentColor = studyColors.info,
                                    accentContainer = studyColors.infoContainer,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                KpiStatTile(
                                    label = "Due for review",
                                    value = stats.reviewDueCards.toString(),
                                    subtext = "scheduled now",
                                    icon = Icons.Rounded.Schedule,
                                    modifier = Modifier.weight(1f)
                                )
                                KpiStatTile(
                                    label = "At risk",
                                    value = stats.atRiskCount.toString(),
                                    subtext = "overdue 1+ day",
                                    icon = Icons.Rounded.WarningAmber,
                                    accentColor = studyColors.again,
                                    accentContainer = studyColors.againContainer,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    item {
                        RatingBreakdownCard(ratings = stats.ratings)
                    }

                    if (stats.difficultCards.isNotEmpty()) {
                        item {
                            SectionHeading(
                                title = "Most difficult cards",
                                subtitle = "Ranked by lapses and ease factor"
                            )
                        }
                        items(stats.difficultCards, key = { "diff_${it.id}" }) { card ->
                            EditorialCard(cornerRadius = 16.dp) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = card.front,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "Ease ${String.format(java.util.Locale.US, "%.2f", card.easeFactor)} · ${card.reviewCount} reviews",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (card.lapseCount > 0) {
                                        Surface(
                                            shape = CircleShape,
                                            color = studyColors.againContainer
                                        ) {
                                            Text(
                                                text = "Missed ${card.lapseCount}×",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = studyColors.onAgainContainer,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (cards.isNotEmpty()) {
                    item {
                        SectionHeading(title = stringResource(R.string.cards_breakdown))
                    }
                    items(items = cards, key = { it.id }) { card ->
                        CardProgressRow(card = card)
                    }
                }
            }
        }
    }

    if (showResetDialog && label != null) {
        ConfirmActionDialog(
            title = stringResource(R.string.reset_label_progress_title, label.name),
            message = stringResource(R.string.reset_label_progress_message),
            confirmText = stringResource(R.string.reset),
            onDismiss = { showResetDialog = false },
            onConfirm = {
                showResetDialog = false
                onResetProgress(label.id)
            }
        )
    }
}

@Composable
private fun CardProgressRow(card: Flashcard) {
    val reviewText = if (card.reviewCount == 1) {
        stringResource(R.string.card_reviews_one)
    } else {
        stringResource(R.string.card_reviews_many, card.reviewCount)
    }

    EditorialCard(cornerRadius = 16.dp) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = card.front,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 10.dp)
                )
                CardStatusBadge(status = card.cardStatus)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = reviewText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = formatLastReviewed(card.lastReviewedAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
