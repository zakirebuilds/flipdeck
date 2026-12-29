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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.ui.components.GoalRing
import com.example.ui.components.MasteryProgressBar
import com.example.ui.components.MiniActivitySparkline
import com.example.ui.components.SectionHeading
import com.example.ui.theme.LocalStudyColors
import java.util.Calendar

/**
 * Redesigned Home dashboard focused on momentum, daily streak, quick continue-studying,
 * today's activity, recently studied decks, and decks needing attention.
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
    onStudyLabel: (Label) -> Unit,
    onOpenLabel: (Long) -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenDecks: () -> Unit,
    onOpenSearch: (SearchFilter) -> Unit,
    onOpenGuide: () -> Unit,
    settings: AppSettings = AppSettings(),
    modifier: Modifier = Modifier
) {
    val studyColors = LocalStudyColors.current
    val greeting = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Good morning"
            in 12..17 -> "Good afternoon"
            else -> "Good evening"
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
                    top = 14.dp,
                    bottom = 32.dp
                ),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
            ) {
                // Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = greeting,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "FlipDeck",
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        IconButton(
                            onClick = { onOpenSearch(SearchFilter.ALL) },
                            modifier = Modifier.testTag("home_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = "Search cards",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        IconButton(
                            onClick = onOpenGuide,
                            modifier = Modifier.testTag("home_guide_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.HelpOutline,
                                contentDescription = "Getting started guide",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }

                // Hero Streak + Daily Goal Card (toggleable)
                if (settings.homeShowStreak && settings.streaksEnabled) {
                    item {
                        HeroStreakGoalCard(
                            streak = streak,
                            dailyGoal = dailyGoal,
                            weeklyReviews = analytics.weeklyReviews,
                            weeklyGoal = weeklyGoal,
                            onClick = onOpenAnalytics
                        )
                    }
                }

                // Primary Study CTA / Continue Card (or clean empty-state prompt)
                if (overall.totalCards == 0) {
                    item {
                        EmptyHomeGuideCard(
                            onCreateDeck = onOpenDecks,
                            onOpenGuide = onOpenGuide
                        )
                    }
                } else if (settings.homeShowContinueCard) {
                    item {
                        ContinueStudyingCard(
                            dueTodayCount = overall.dueTodayCount,
                            continueLabel = continueLabel,
                            onStudyDue = onStudyDueToday,
                            onStudyDeck = { label -> onStudyLabel(label) },
                            onOpenDecks = onOpenDecks
                        )
                    }
                }

                // Smart study shortcuts (optional widget — off by default to keep Home calm)
                if (overall.totalCards > 0 && settings.homeShowSmartShortcuts) {
                    item {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            SmartModePill(
                                icon = Icons.Rounded.Schedule,
                                label = "Due",
                                count = overall.dueTodayCount,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                testTag = "home_mode_due",
                                onClick = {
                                    if (overall.dueTodayCount > 0) onStudyDueToday()
                                    else onOpenSearch(SearchFilter.ALL)
                                },
                                modifier = Modifier.weight(1f)
                            )
                            SmartModePill(
                                icon = Icons.Rounded.WarningAmber,
                                label = "Difficult",
                                count = overall.difficultCount,
                                containerColor = studyColors.againContainer,
                                contentColor = studyColors.onAgainContainer,
                                testTag = "home_mode_difficult",
                                onClick = {
                                    if (overall.difficultCount > 0) onStudyDifficult()
                                    else onOpenSearch(SearchFilter.DIFFICULT)
                                },
                                modifier = Modifier.weight(1f)
                            )
                            SmartModePill(
                                icon = Icons.Rounded.Star,
                                label = "Favorites",
                                count = overall.favoriteCount,
                                containerColor = studyColors.bookmarkContainer,
                                contentColor = studyColors.onBookmarkContainer,
                                testTag = "home_mode_favorites",
                                onClick = {
                                    if (overall.favoriteCount > 0) onStudyFavorites()
                                    else onOpenSearch(SearchFilter.FAVORITES)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Today's Activity + 7-day Mini Visualization (toggleable)
                if (settings.homeShowTodayActivity) {
                    item {
                        EditorialCard(onClick = onOpenAnalytics) {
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
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = "Analytics",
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
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    InlineMetric(
                                        value = streak.reviewedToday.toString(),
                                        label = "Reviewed",
                                        modifier = Modifier.weight(1f)
                                    )
                                    InlineMetric(
                                        value = AnalyticsEngine.formatDurationCompact(analytics.todayStudyTimeMs),
                                        label = "Focus time",
                                        modifier = Modifier.weight(1f)
                                    )
                                    InlineMetric(
                                        value = analytics.todayAccuracyPercent?.let { "$it%" } ?: "—",
                                        label = "Accuracy",
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                MiniActivitySparkline(buckets = analytics.weeklyActivity)
                            }
                        }
                    }
                }

                // Recently studied decks (horizontal carousel, toggleable)
                if (settings.homeShowRecentDecks && recentlyStudied.isNotEmpty()) {
                    item {
                        SectionHeading(
                            title = "Recently studied",
                            modifier = Modifier.padding(top = 2.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(end = 4.dp)
                        ) {
                            items(recentlyStudied, key = { it.label.id }) { stats ->
                                RecentDeckChipCard(
                                    stats = stats,
                                    onStudy = { onStudyLabel(stats.label) },
                                    onOpen = { onOpenLabel(stats.label.id) }
                                )
                            }
                        }
                    }
                }

                // Decks requiring attention (optional widget — off by default to avoid overcrowding)
                if (settings.homeShowAttentionDecks && attentionDecks.isNotEmpty()) {
                    item {
                        SectionHeading(
                            title = "Needs attention",
                            subtitle = "Due cards or lower recent recall"
                        )
                    }
                    items(attentionDecks, key = { "attn_${it.labelId}" }) { deck ->
                        val matching = labels.firstOrNull { it.label.id == deck.labelId }
                        EditorialCard(
                            onClick = {
                                if (matching != null) onStudyLabel(matching.label)
                                else onOpenLabel(deck.labelId)
                            }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (deck.dueCards > 0) MaterialTheme.colorScheme.primaryContainer
                                            else studyColors.againContainer
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (deck.dueCards > 0) Icons.Rounded.Schedule
                                        else Icons.Rounded.WarningAmber,
                                        contentDescription = null,
                                        tint = if (deck.dueCards > 0) MaterialTheme.colorScheme.primary
                                        else studyColors.again,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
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
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = "Study ${deck.labelName}",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier
                                            .padding(8.dp)
                                            .size(18.dp)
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
private fun HeroStreakGoalCard(
    streak: StreakSummary,
    dailyGoal: Int,
    weeklyReviews: Int,
    weeklyGoal: Int,
    onClick: () -> Unit
) {
    val studyColors = LocalStudyColors.current
    val goalReached = streak.reviewedToday >= dailyGoal
    val dailyProgress = (streak.reviewedToday.toFloat() / dailyGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
    val weeklyProgress = (weeklyReviews.toFloat() / weeklyGoal.coerceAtLeast(1)).coerceIn(0f, 1f)

    EditorialCard(
        containerColor = MaterialTheme.colorScheme.primary,
        cornerRadius = 26.dp,
        shadowElevation = 2.dp,
        onClick = onClick,
        modifier = Modifier.testTag("home_streak_hero")
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = studyColors.bookmarkContainer,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "DAILY STREAK",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "${streak.currentStreak}",
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (streak.currentStreak == 1) "day" else "days",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                            modifier = Modifier.padding(bottom = 7.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (streak.currentStreak >= streak.nextMilestone) {
                            "Best streak: ${streak.bestStreak} days"
                        } else {
                            "Next milestone: ${streak.nextMilestone} days (${(streak.nextMilestone - streak.currentStreak)} to go)"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.82f)
                    )
                }

                GoalRing(
                    progress = dailyProgress,
                    size = 82.dp,
                    strokeWidth = 8.dp,
                    activeColor = if (goalReached) studyColors.knewContainer else studyColors.bookmarkContainer,
                    trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (goalReached) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Goal reached",
                                tint = studyColors.knewContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = "${streak.reviewedToday}/$dailyGoal",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = "today",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Weekly goal progress line + grace status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Weekly goal: $weeklyReviews / $weeklyGoal cards",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.86f)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = if (streak.graceDayAvailable) "Grace day ready"
                        else if (streak.graceDaysUsed > 0) "Grace used"
                        else "No grace day",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { weeklyProgress },
                color = studyColors.bookmarkContainer,
                trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f),
                strokeCap = StrokeCap.Round,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
            )
        }
    }
}

@Composable
private fun ContinueStudyingCard(
    dueTodayCount: Int,
    continueLabel: LabelWithStats?,
    onStudyDue: () -> Unit,
    onStudyDeck: (Label) -> Unit,
    onOpenDecks: () -> Unit
) {
    EditorialCard(cornerRadius = 24.dp) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (dueTodayCount > 0) "$dueTodayCount cards due today"
                        else "All caught up for now",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = if (continueLabel != null) {
                            "Pick up where you left off in ${continueLabel.label.name}."
                        } else {
                            "Start a short review session to keep concepts sharp."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = {
                        when {
                            dueTodayCount > 0 -> onStudyDue()
                            continueLabel != null -> onStudyDeck(continueLabel.label)
                            else -> onOpenDecks()
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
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
                        text = if (dueTodayCount > 0) "Study due" else "Practice deck",
                        maxLines = 1
                    )
                }
                if (continueLabel != null && dueTodayCount > 0) {
                    OutlinedButton(
                        onClick = { onStudyDeck(continueLabel.label) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(
                            text = continueLabel.label.name,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 120.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyHomeGuideCard(
    onCreateDeck: () -> Unit,
    onOpenGuide: () -> Unit
) {
    EditorialCard(cornerRadius = 24.dp) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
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
                        text = "Start clean in three quick steps:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FirstCardStepLine(
                    step = "1",
                    text = "Tap Library below and create a deck for your topic."
                )
                FirstCardStepLine(
                    step = "2",
                    text = "Open your new deck and tap Add card."
                )
                FirstCardStepLine(
                    step = "3",
                    text = "Write a question on the front and the answer on the back, then save."
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onCreateDeck,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("home_create_first_deck_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Go to Library to start")
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onOpenGuide,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.outlinedButtonColors()
            ) {
                Text("Open beginner walkthrough", maxLines = 1)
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
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = step,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.primary
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .weight(1f)
                .padding(top = 2.dp)
        )
    }
}

@Composable
private fun SmartModePill(
    icon: ImageVector,
    label: String,
    count: Int,
    containerColor: Color,
    contentColor: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        color = containerColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                color = contentColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = contentColor.copy(alpha = 0.85f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun InlineMetric(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum"
            ),
            color = MaterialTheme.colorScheme.onSurface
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
private fun RecentDeckChipCard(
    stats: LabelWithStats,
    onStudy: () -> Unit,
    onOpen: () -> Unit
) {
    val pct = if (stats.cardCount > 0) (stats.knownCount * 100) / stats.cardCount else 0
    EditorialCard(
        modifier = Modifier.width(184.dp),
        cornerRadius = 20.dp,
        onClick = onOpen
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = stats.label.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${stats.cardCount} cards · $pct% known",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            MasteryProgressBar(
                knownCount = stats.knownCount,
                learningCount = stats.learningCount,
                newCount = stats.newCount,
                height = 5.dp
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
                    color = if (stats.dueCount > 0) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onStudy)
                ) {
                    Text(
                        text = "Study",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}
