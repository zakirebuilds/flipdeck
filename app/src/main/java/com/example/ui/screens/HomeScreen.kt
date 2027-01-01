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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AnalyticsEngine
import com.example.data.AnalyticsSnapshot
import com.example.data.AppSettings
import com.example.data.Label
import com.example.data.LabelWithStats
import com.example.data.OverallProgressStats
import com.example.data.StreakSummary
import com.example.ui.components.EditorialCard
import com.example.ui.components.HomeStudySection
import com.example.ui.components.MasteryProgressBar
import com.example.ui.components.MiniActivitySparkline
import com.example.ui.components.SectionHeading
import com.example.ui.components.SpineDeckCard
import com.example.ui.components.StreakFireBadge
import com.example.ui.components.TonalPanel
import com.example.ui.theme.LabelStyleUi
import com.example.ui.theme.LocalSurfaceStyle
import com.example.ui.theme.SurfaceStyle
import java.util.Calendar

/**
 * Editorial Home screen uniting the static streak fire badge, dismissible first-card guide,
 * deep folio Study hero with integrated daily goal, open tonal Today's activity band,
 * miniature bound Recently studied decks, and hairline Needs attention rows.
 */
@Composable
fun HomeScreen(
    labels: List<LabelWithStats>,
    overall: OverallProgressStats,
    streak: StreakSummary,
    analytics: AnalyticsSnapshot,
    dailyGoal: Int,
    weeklyGoal: Int,
    lastStudiedLabelId: Long,
    onStudyDueToday: () -> Unit,
    onStudyDifficult: () -> Unit,
    onStudyFavorites: () -> Unit,
    onStudyAll: () -> Unit,
    onStudyLabel: (Label) -> Unit,
    onCardsPerSessionChange: (Int) -> Unit,
    onOpenLabel: (Long) -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenDecks: () -> Unit,
    onOpenGuide: () -> Unit,
    onDismissFirstCardGuide: () -> Unit,
    settings: AppSettings = AppSettings(),
    modifier: Modifier = Modifier
) {
    val greeting = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "GOOD MORNING"
            in 12..17 -> "GOOD AFTERNOON"
            else -> "GOOD EVENING"
        }
    }

    val continueLabel = remember(labels, lastStudiedLabelId) {
        labels.firstOrNull { it.label.id == lastStudiedLabelId && it.cardCount > 0 }
            ?: labels.firstOrNull { it.dueCount > 0 }
            ?: labels.firstOrNull { it.cardCount > 0 }
    }

    val recentlyStudied = remember(labels) {
        labels.filter { it.lastReviewedAt != null }
            .sortedByDescending { it.lastReviewedAt }
            .take(5)
    }

    val attentionDecks = remember(labels, analytics.deckPerformances) {
        analytics.deckPerformances
            .filter { it.totalCards > 0 && (it.dueCards > 0 || (it.accuracyPercent ?: 100) < 75 || it.learningCards > 0) }
            .take(4)
    }

    Scaffold(
        modifier = modifier,
        containerColor = if (LocalSurfaceStyle.current == SurfaceStyle.GLASS) Color.Transparent else MaterialTheme.colorScheme.background,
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
                    top = 14.dp,
                    bottom = 36.dp
                ),
                verticalArrangement = Arrangement.spacedBy(22.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
            ) {
                // Masthead header with static fire emoji streak badge (search stays on Decks)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = greeting,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Flipdeck",
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        StreakFireBadge(
                            streakDays = streak.currentStreak,
                            onClick = onOpenAnalytics
                        )
                    }
                }

                // One-time dismissible first-card guide
                if (overall.totalCards == 0 && !settings.firstCardGuideDismissed) {
                    item {
                        EmptyHomeGuideCard(
                            onCreateDeck = onOpenDecks,
                            onOpenGuide = onOpenGuide,
                            onDismiss = onDismissFirstCardGuide
                        )
                    }
                }

                // Folio Study hero stage + open tonal queues right above Today's activity
                item {
                    HomeStudySection(
                        labels = labels,
                        overall = overall,
                        continueLabel = continueLabel,
                        reviewedToday = streak.reviewedToday,
                        dailyGoal = dailyGoal,
                        cardsPerSession = settings.cardsPerSession,
                        onCardsPerSessionChange = onCardsPerSessionChange,
                        onStudyDueToday = onStudyDueToday,
                        onStudyDifficult = onStudyDifficult,
                        onStudyFavorites = onStudyFavorites,
                        onStudyAll = onStudyAll,
                        onStudyLabel = onStudyLabel,
                        onOpenDecks = onOpenDecks
                    )
                }

                // Today's Activity band — quiet borderless tonal plane for visual contrast
                item {
                    TonalPanel(
                        cornerRadius = 18.dp,
                        onClick = onOpenAnalytics
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Today's activity",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = if (settings.advancedAnalyticsEnabled) "Analytics" else "Summary",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    EditorialStatColumn(
                                        value = streak.reviewedToday.toString(),
                                        label = "REVIEWED",
                                        modifier = Modifier.weight(1f)
                                    )
                                    VerticalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant,
                                        modifier = Modifier.padding(vertical = 6.dp)
                                    )
                                    EditorialStatColumn(
                                        value = AnalyticsEngine.formatDurationCompact(analytics.todayStudyTimeMs),
                                        label = "FOCUS TIME",
                                        modifier = Modifier.weight(1f)
                                    )
                                    VerticalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant,
                                        modifier = Modifier.padding(vertical = 6.dp)
                                    )
                                    EditorialStatColumn(
                                        value = analytics.todayAccuracyPercent?.let { "$it%" } ?: "—",
                                        label = "ACCURACY",
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                MiniActivitySparkline(buckets = analytics.weeklyActivity)
                            }
                        }
                    }

                // Recently studied miniature bound decks
                if (recentlyStudied.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            SectionHeading(title = "Recently studied")
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = PaddingValues(end = 4.dp)
                            ) {
                                items(recentlyStudied, key = { it.label.id }) { stats ->
                                    RecentDeckSpineCard(
                                        stats = stats,
                                        onStudy = { onStudyLabel(stats.label) },
                                        onOpen = { onOpenLabel(stats.label.id) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Needs attention — clean open-canvas hairline list (distinct from cards above)
                if (attentionDecks.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            SectionHeading(
                                title = "Needs attention",
                                subtitle = "Due cards or lower recent recall",
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            attentionDecks.forEachIndexed { index, deck ->
                                val matching = labels.firstOrNull { it.label.id == deck.labelId }
                                val deckColor = LabelStyleUi.resolveColor(deck.colorKey)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            if (matching != null) onStudyLabel(matching.label)
                                            else onOpenLabel(deck.labelId)
                                        }
                                        .padding(vertical = 12.dp, horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(4.dp)
                                            .height(34.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(deckColor)
                                    )
                                    Icon(
                                        imageVector = LabelStyleUi.resolveIcon(deck.iconKey),
                                        contentDescription = null,
                                        tint = deckColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = deck.labelName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = buildString {
                                                if (deck.dueCards > 0) append("${deck.dueCards} due")
                                                if (deck.accuracyPercent != null) {
                                                    if (isNotEmpty()) append(" · ")
                                                    append("${deck.accuracyPercent}% accuracy")
                                                }
                                                if (isEmpty()) append("${deck.learningCards} learning")
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = deckColor.copy(alpha = 0.14f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = "Study ${deck.labelName}",
                                            tint = deckColor,
                                            modifier = Modifier
                                                .padding(8.dp)
                                                .size(18.dp)
                                        )
                                    }
                                }
                                if (index < attentionDecks.lastIndex) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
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
private fun EmptyHomeGuideCard(
    onCreateDeck: () -> Unit,
    onOpenGuide: () -> Unit,
    onDismiss: () -> Unit
) {
    EditorialCard(
        cornerRadius = 20.dp,
        modifier = Modifier.testTag("empty_home_guide_card")
    ) {
        Column(modifier = Modifier.padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 20.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoStories,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Create your first flashcard",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Three quick steps to build your library",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("dismiss_first_card_guide_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Dismiss first flashcard guide",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Column(
                modifier = Modifier.padding(end = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Spacer(modifier = Modifier.height(6.dp))
                FirstCardStepLine(
                    step = "01",
                    text = "Open Decks and create a label with a color and icon."
                )
                FirstCardStepLine(
                    step = "02",
                    text = "Organize topics into folders and subfolders if you like."
                )
                FirstCardStepLine(
                    step = "03",
                    text = "Tap Add card, enter your question and answer, then save."
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onCreateDeck,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("home_create_first_deck_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Go to Decks", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onOpenGuide,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(48.dp),
                        colors = ButtonDefaults.outlinedButtonColors()
                    ) {
                        Text("Walkthrough", maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun FirstCardStepLine(
    step: String,
    text: String
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = step,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum"
            ),
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .weight(1f)
                .padding(top = 1.dp)
        )
    }
}

@Composable
private fun EditorialStatColumn(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.copy(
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
private fun RecentDeckSpineCard(
    stats: LabelWithStats,
    onStudy: () -> Unit,
    onOpen: () -> Unit
) {
    val pct = if (stats.cardCount > 0) (stats.knownCount * 100) / stats.cardCount else 0
    val labelColor = LabelStyleUi.resolveColor(stats.label.colorKey)
    val labelIcon = LabelStyleUi.resolveIcon(stats.label.iconKey)

    SpineDeckCard(
        spineColor = labelColor,
        spineWidth = 5.dp,
        cornerRadius = 14.dp,
        modifier = Modifier.width(196.dp),
        onClick = onOpen
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 14.dp, vertical = 14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = labelIcon,
                    contentDescription = null,
                    tint = labelColor,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = stats.label.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${stats.cardCount} cards · $pct% mastered",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            MasteryProgressBar(
                knownCount = stats.knownCount,
                learningCount = stats.learningCount,
                newCount = stats.newCount,
                height = 4.dp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (stats.dueCount > 0) "${stats.dueCount} due" else "Up to date",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (stats.dueCount > 0) labelColor
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = RoundedCornerShape(7.dp),
                    color = labelColor.copy(alpha = 0.14f),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(7.dp))
                        .clickable(onClick = onStudy)
                ) {
                    Text(
                        text = "Study",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = labelColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}
