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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AchievementCategory
import com.example.data.AchievementStatus
import com.example.data.AnalyticsEngine
import com.example.data.AnalyticsSnapshot
import com.example.data.AnalyticsTimeframe
import com.example.data.DeckPerformance
import com.example.data.FlashcardWithLabel
import com.example.data.InsightTone
import com.example.data.OverallProgressStats
import com.example.data.StreakCalculator
import com.example.data.StreakSummary
import com.example.data.StudyInsight
import com.example.data.StudySession
import com.example.ui.components.AccuracyTrendChart
import com.example.ui.components.ActivityHeatmapGrid
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.EditorialCard
import com.example.ui.components.ForecastBarChart
import com.example.ui.components.GoalRing
import com.example.ui.components.InteractiveActivityBarChart
import com.example.ui.components.KpiStatTile
import com.example.ui.components.MasteryProgressBar
import com.example.ui.components.ProgressionLineChart
import com.example.ui.components.RatingBreakdownCard
import com.example.ui.components.SectionHeading
import com.example.ui.components.StatusLegendItem
import com.example.ui.components.StreakCalendarCard
import com.example.ui.components.WeekComparisonChart
import com.example.ui.components.formatLastReviewed
import com.example.ui.theme.LocalStudyColors

enum class AnalyticsSection(val label: String) {
    OVERVIEW("Overview"),
    ACTIVITY("Activity"),
    MEMORY("Memory"),
    AWARDS("Awards")
}

/**
 * Comprehensive real-data Analytics workspace with 4 cohesive views:
 * Overview, Activity, Memory & Retention, and Streaks & Achievements.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressScreen(
    overall: OverallProgressStats,
    streak: StreakSummary,
    analytics: AnalyticsSnapshot,
    achievements: List<AchievementStatus>,
    dailyGoal: Int,
    graceDayEnabled: Boolean,
    onOpenLabelProgress: (Long) -> Unit,
    onResetAllProgress: () -> Unit,
    initialSection: AnalyticsSection = AnalyticsSection.OVERVIEW,
    insightsEnabled: Boolean = true,
    streaksEnabled: Boolean = true,
    achievementsEnabled: Boolean = true,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (onBack != null) {
        BackHandler(onBack = onBack)
    }

    val visibleSections = remember(streaksEnabled, achievementsEnabled) {
        AnalyticsSection.entries.filter {
            it != AnalyticsSection.AWARDS || streaksEnabled || achievementsEnabled
        }
    }
    var selectedSection by remember(initialSection, visibleSections) {
        mutableStateOf(
            if (initialSection in visibleSections) initialSection else AnalyticsSection.OVERVIEW
        )
    }
    var timeframe by remember { mutableStateOf(AnalyticsTimeframe.WEEK) }
    var showStudyTime by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }

    val hasAnyActivity = overall.totalCards > 0 || analytics.totalReviews > 0 || analytics.totalSessions > 0

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = if (onBack != null) WindowInsets.safeDrawing else WindowInsets(0, 0, 0, 0),
        topBar = {
            if (onBack != null) {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    ),
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("analytics_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.back)
                            )
                        }
                    },
                    title = {
                        Text(
                            text = if (selectedSection == AnalyticsSection.AWARDS) "Achievements" else "Analytics",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                )
            }
        }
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
                    .widthIn(max = 760.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 20.dp,
                            vertical = if (onBack != null) 6.dp else 14.dp
                        )
                ) {
                    if (onBack == null) {
                        Text(
                            text = "Analytics",
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.progress_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                    }
                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        visibleSections.forEachIndexed { idx, sec ->
                            SegmentedButton(
                                selected = selectedSection == sec,
                                onClick = { selectedSection = sec },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = idx,
                                    count = visibleSections.size
                                ),
                                icon = {},
                                modifier = Modifier.testTag("analytics_tab_${sec.name.lowercase()}")
                            ) {
                                Text(
                                    text = sec.label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Clip,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }

                if (!hasAnyActivity && selectedSection != AnalyticsSection.AWARDS) {
                    EmptyProgressView(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = 20.dp,
                            end = 20.dp,
                            top = 4.dp,
                            bottom = 36.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        when (selectedSection) {
                            AnalyticsSection.OVERVIEW -> {
                                // Weekly goal & retention hero
                                item {
                                    OverviewHeroCard(
                                        analytics = analytics,
                                        streak = streak
                                    )
                                }

                                // Full KPI grid (2x4)
                                item {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            KpiStatTile(
                                                label = "Cards studied",
                                                value = analytics.totalUniqueCardsStudied.toString(),
                                                subtext = "${analytics.totalReviews} total reviews",
                                                icon = Icons.Rounded.Style,
                                                modifier = Modifier.weight(1f)
                                            )
                                            KpiStatTile(
                                                label = "Sessions",
                                                value = analytics.totalSessions.toString(),
                                                subtext = "completed & saved",
                                                icon = Icons.Rounded.MenuBook,
                                                accentColor = LocalStudyColors.current.info,
                                                accentContainer = LocalStudyColors.current.infoContainer,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            KpiStatTile(
                                                label = "Total study time",
                                                value = AnalyticsEngine.formatDurationCompact(analytics.totalStudyTimeMs),
                                                subtext = "avg ${AnalyticsEngine.formatDurationCompact(analytics.avgDailyStudyTimeMs)}/day",
                                                icon = Icons.Rounded.Timer,
                                                accentColor = LocalStudyColors.current.info,
                                                accentContainer = LocalStudyColors.current.infoContainer,
                                                modifier = Modifier.weight(1f)
                                            )
                                            KpiStatTile(
                                                label = "Retention rate",
                                                value = analytics.overallRetentionPercent?.let { "$it%" } ?: "—",
                                                subtext = analytics.recallRatePercent?.let { "scheduled: $it%" } ?: "needs reviews",
                                                icon = Icons.Rounded.Psychology,
                                                accentColor = LocalStudyColors.current.knew,
                                                accentContainer = LocalStudyColors.current.knewContainer,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            KpiStatTile(
                                                label = "Mastered",
                                                value = analytics.masteredCards.toString(),
                                                subtext = "${analytics.learningCards} still learning",
                                                icon = Icons.Rounded.School,
                                                accentColor = LocalStudyColors.current.knew,
                                                accentContainer = LocalStudyColors.current.knewContainer,
                                                modifier = Modifier.weight(1f)
                                            )
                                            KpiStatTile(
                                                label = "Longest streak",
                                                value = "${streak.bestStreak}d",
                                                subtext = "current: ${streak.currentStreak}d",
                                                icon = Icons.Rounded.LocalFireDepartment,
                                                accentColor = LocalStudyColors.current.bookmark,
                                                accentContainer = LocalStudyColors.current.bookmarkContainer,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }

                                // Overall mastery breakdown bar
                                if (overall.totalCards > 0) {
                                    item {
                                        EditorialCard(modifier = Modifier.testTag("overall_progress_card")) {
                                            Column(modifier = Modifier.padding(18.dp)) {
                                                val pct = (overall.knownCount * 100) / overall.totalCards
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "Library mastery",
                                                        style = MaterialTheme.typography.titleLarge,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = "$pct% mastered",
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = LocalStudyColors.current.knew
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(12.dp))
                                                MasteryProgressBar(
                                                    knownCount = overall.knownCount,
                                                    learningCount = overall.learningCount,
                                                    newCount = overall.newCount,
                                                    height = 12.dp
                                                )
                                                Spacer(modifier = Modifier.height(10.dp))
                                                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                                    StatusLegendItem(LocalStudyColors.current.knew, "Known", overall.knownCount)
                                                    StatusLegendItem(LocalStudyColors.current.again, "Learning", overall.learningCount)
                                                    StatusLegendItem(MaterialTheme.colorScheme.outline, "New", overall.newCount)
                                                }
                                            }
                                        }
                                    }
                                }

                                // Intelligent real-data insights
                                if (insightsEnabled && analytics.insights.isNotEmpty()) {
                                    item {
                                        SectionHeading(
                                            title = "Study insights",
                                            subtitle = "Generated from your real study history"
                                        )
                                    }
                                    items(analytics.insights, key = { it.id }) { insight ->
                                        InsightCard(insight = insight)
                                    }
                                }

                                // By deck breakdown
                                if (analytics.deckPerformances.isNotEmpty()) {
                                    item {
                                        SectionHeading(
                                            title = "By deck",
                                            subtitle = "Tap any deck for detailed analytics"
                                        )
                                    }
                                    items(analytics.deckPerformances, key = { it.labelId }) { deck ->
                                        DeckAnalyticsSummaryRow(
                                            deck = deck,
                                            onClick = { onOpenLabelProgress(deck.labelId) }
                                        )
                                    }
                                }

                                if (overall.totalReviews > 0 || overall.knownCount > 0 || overall.learningCount > 0) {
                                    item {
                                        OutlinedButton(
                                            onClick = { showResetDialog = true },
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("reset_all_progress_button")
                                        ) {
                                            Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(stringResource(R.string.reset_all_progress))
                                        }
                                    }
                                }
                            }

                            AnalyticsSection.ACTIVITY -> {
                                item {
                                    val buckets = when (timeframe) {
                                        AnalyticsTimeframe.WEEK -> analytics.weeklyActivity
                                        AnalyticsTimeframe.MONTH -> analytics.monthlyActivity
                                        AnalyticsTimeframe.YEAR -> analytics.yearlyActivity
                                    }
                                    InteractiveActivityBarChart(
                                        timeframe = timeframe,
                                        onTimeframeChange = { timeframe = it },
                                        buckets = buckets,
                                        showStudyTime = showStudyTime,
                                        onToggleMetric = { showStudyTime = it },
                                        dailyGoal = dailyGoal
                                    )
                                }
                                item {
                                    ActivityHeatmapGrid(weeks = analytics.heatmapWeeks)
                                }
                                item {
                                    WeekComparisonChart(comparison = analytics.weekComparison)
                                }
                                item {
                                    ProgressionLineChart(points = analytics.progression30Days)
                                }
                            }

                            AnalyticsSection.MEMORY -> {
                                item {
                                    RatingBreakdownCard(ratings = analytics.ratings)
                                }
                                item {
                                    AccuracyTrendChart(points = analytics.accuracyOverTime)
                                }
                                item {
                                    ForecastBarChart(days = analytics.upcomingDue7Days)
                                }
                                if (analytics.deckPerformances.any { it.totalReviews > 0 }) {
                                    item {
                                        DeckPerformanceComparisonCard(decks = analytics.deckPerformances)
                                    }
                                }
                                if (analytics.strugglingCards.isNotEmpty()) {
                                    item {
                                        AttentionCardsSection(
                                            title = "Frequently missed",
                                            subtitle = "Cards with lapses or lower ease factor",
                                            cards = analytics.strugglingCards
                                        )
                                    }
                                }
                                if (analytics.atRiskCards.isNotEmpty()) {
                                    item {
                                        AttentionCardsSection(
                                            title = "At risk of fading",
                                            subtitle = "Overdue by 1+ day or fragile retention",
                                            cards = analytics.atRiskCards
                                        )
                                    }
                                }
                                if (analytics.neglectedCards.isNotEmpty()) {
                                    item {
                                        AttentionCardsSection(
                                            title = "Not reviewed recently",
                                            subtitle = "Last reviewed more than 14 days ago",
                                            cards = analytics.neglectedCards
                                        )
                                    }
                                }
                                if (analytics.recentSessions.isNotEmpty()) {
                                    item {
                                        SectionHeading(
                                            title = "Recent sessions",
                                            subtitle = "Accuracy and time per study session"
                                        )
                                    }
                                    items(analytics.recentSessions, key = { it.id }) { session ->
                                        SessionHistoryCard(session = session)
                                    }
                                }
                            }

                            AnalyticsSection.AWARDS -> {
                                if (streaksEnabled) {
                                    item {
                                        StreakMilestonesCard(
                                            streak = streak,
                                            graceDayEnabled = graceDayEnabled
                                        )
                                    }
                                    item {
                                        StreakCalendarCard(
                                            activeDayKeys = streak.activeDayKeys,
                                            graceProtectedDates = streak.graceProtectedDates
                                        )
                                    }
                                }
                                if (achievementsEnabled) {
                                    item {
                                        val unlockedCount = achievements.count { it.isUnlocked }
                                        SectionHeading(
                                            title = "Achievements",
                                            subtitle = "$unlockedCount of ${achievements.size} unlocked"
                                        )
                                    }
                                    items(achievements.chunked(2)) { pair ->
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            pair.forEach { item ->
                                                AchievementBadgeCard(
                                                    status = item,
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
                }
            }
        }
    }

    if (showResetDialog) {
        ConfirmActionDialog(
            title = stringResource(R.string.reset_all_progress_title),
            message = stringResource(R.string.reset_all_progress_message),
            confirmText = stringResource(R.string.reset),
            onDismiss = { showResetDialog = false },
            onConfirm = {
                showResetDialog = false
                onResetAllProgress()
            }
        )
    }
}

@Composable
private fun OverviewHeroCard(
    analytics: AnalyticsSnapshot,
    streak: StreakSummary
) {
    val studyColors = LocalStudyColors.current
    EditorialCard(cornerRadius = 24.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "WEEKLY STUDY GOAL",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${analytics.weeklyReviews} / ${analytics.weeklyGoal}",
                    style = MaterialTheme.typography.headlineLarge.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (analytics.weeklyReviews >= analytics.weeklyGoal) {
                        "Weekly target complete — great rhythm!"
                    } else {
                        "${analytics.weeklyGoal - analytics.weeklyReviews} reviews remaining this week"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = CircleShape,
                        color = studyColors.bookmarkContainer
                    ) {
                        Text(
                            text = "${streak.currentStreak}d streak",
                            style = MaterialTheme.typography.labelSmall,
                            color = studyColors.onBookmarkContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Text(
                            text = "${streak.totalActiveDays} active days",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            GoalRing(
                progress = analytics.weeklyGoalProgress,
                size = 86.dp,
                strokeWidth = 9.dp,
                activeColor = if (analytics.weeklyReviews >= analytics.weeklyGoal) {
                    studyColors.knew
                } else {
                    MaterialTheme.colorScheme.primary
                }
            ) {
                Text(
                    text = "${(analytics.weeklyGoalProgress * 100).toInt()}%",
                    style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun InsightCard(insight: StudyInsight) {
    val studyColors = LocalStudyColors.current
    val (bg, tint, icon) = when (insight.tone) {
        InsightTone.POSITIVE -> Triple(studyColors.knewContainer, studyColors.knew, Icons.Rounded.TrendingUp)
        InsightTone.INFO -> Triple(studyColors.infoContainer, studyColors.info, Icons.Outlined.Lightbulb)
        InsightTone.ATTENTION -> Triple(studyColors.againContainer, studyColors.again, Icons.Rounded.WarningAmber)
    }

    EditorialCard(cornerRadius = 18.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = insight.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = insight.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DeckAnalyticsSummaryRow(
    deck: DeckPerformance,
    onClick: () -> Unit
) {
    EditorialCard(
        cornerRadius = 18.dp,
        onClick = onClick,
        modifier = Modifier.testTag("progress_label_card_${deck.labelId}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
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
                            append("${deck.totalCards} cards · ${deck.completionPercent}% mastered")
                            deck.accuracyPercent?.let { append(" · $it% acc") }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (deck.totalCards > 0) {
                Spacer(modifier = Modifier.height(10.dp))
                MasteryProgressBar(
                    knownCount = deck.masteredCards,
                    learningCount = deck.learningCards,
                    newCount = deck.newCards,
                    height = 6.dp
                )
            }
        }
    }
}

@Composable
private fun DeckPerformanceComparisonCard(decks: List<DeckPerformance>) {
    val studyColors = LocalStudyColors.current
    val rated = decks.filter { it.totalReviews > 0 }.sortedByDescending { it.accuracyPercent ?: 0 }.take(6)

    EditorialCard {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "Performance by deck",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rated.forEach { d ->
                    val acc = d.accuracyPercent ?: 0
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = d.labelName,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "$acc% · ${d.totalReviews} rev",
                                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (acc / 100f).coerceIn(0f, 1f) },
                            color = if (acc >= 80) studyColors.knew else if (acc >= 60) studyColors.bookmark else studyColors.again,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(CircleShape)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AttentionCardsSection(
    title: String,
    subtitle: String,
    cards: List<FlashcardWithLabel>
) {
    EditorialCard {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                cards.take(5).forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.card.front,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = item.labelName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (item.card.lapseCount > 0) {
                            Surface(
                                shape = CircleShape,
                                color = LocalStudyColors.current.againContainer
                            ) {
                                Text(
                                    text = "Missed ${item.card.lapseCount}×",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LocalStudyColors.current.onAgainContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        } else {
                            Text(
                                text = formatLastReviewed(item.card.lastReviewedAt),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SessionHistoryCard(session: StudySession) {
    val studyColors = LocalStudyColors.current
    val acc = session.accuracyPercent
    EditorialCard(cornerRadius = 18.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = session.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${session.cardsCompleted}/${session.totalCards} cards · ${AnalyticsEngine.formatDurationCompact(session.durationMs)} · ${formatLastReviewed(session.endedAt)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (acc != null) {
                Surface(
                    shape = CircleShape,
                    color = if (acc >= 80) studyColors.knewContainer
                    else if (acc >= 60) studyColors.bookmarkContainer
                    else studyColors.againContainer
                ) {
                    Text(
                        text = "$acc%",
                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                        color = if (acc >= 80) studyColors.onKnewContainer
                        else if (acc >= 60) studyColors.onBookmarkContainer
                        else studyColors.onAgainContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StreakMilestonesCard(
    streak: StreakSummary,
    graceDayEnabled: Boolean
) {
    val studyColors = LocalStudyColors.current
    EditorialCard {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Streak milestones",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Best: ${streak.bestStreak} days · Current: ${streak.currentStreak} days",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.LocalFireDepartment,
                    contentDescription = null,
                    tint = studyColors.bookmark,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StreakCalculator.MILESTONES.forEach { target ->
                    val reached = streak.bestStreak >= target
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    if (reached) studyColors.bookmarkContainer
                                    else MaterialTheme.colorScheme.surfaceContainerHigh
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (reached) {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = "$target day milestone reached",
                                    tint = studyColors.bookmark,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Text(
                                    text = if (target >= 100) "${target}" else "${target}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = "${target}d",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (reached) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = if (reached) MaterialTheme.colorScheme.onSurface
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = if (graceDayEnabled && streak.graceDayAvailable) studyColors.knew
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = when {
                            !graceDayEnabled -> "Grace day protection is off. Missing a calendar day resets your streak."
                            streak.graceDayAvailable -> "Grace day ready: up to 1 missed day every 7 days won't break an active streak."
                            else -> "Grace day used this week. Study today to protect your streak."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun AchievementBadgeCard(
    status: AchievementStatus,
    modifier: Modifier = Modifier
) {
    val studyColors = LocalStudyColors.current
    val icon: ImageVector = when (status.definition.category) {
        AchievementCategory.CONSISTENCY -> Icons.Rounded.LocalFireDepartment
        AchievementCategory.VOLUME -> Icons.Rounded.AutoAwesome
        AchievementCategory.MASTERY -> Icons.Rounded.WorkspacePremium
        AchievementCategory.FOCUS -> Icons.Rounded.EmojiEvents
    }

    EditorialCard(
        modifier = modifier,
        cornerRadius = 18.dp,
        containerColor = if (status.isUnlocked) MaterialTheme.colorScheme.surfaceContainerLowest
        else MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            if (status.isUnlocked) studyColors.bookmarkContainer
                            else MaterialTheme.colorScheme.surfaceContainerHighest
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (status.isUnlocked) icon else Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = if (status.isUnlocked) studyColors.bookmark
                        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(20.dp)
                    )
                }
                if (status.isUnlocked) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Unlocked",
                        tint = studyColors.knew,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Column {
                Text(
                    text = status.definition.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = status.definition.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    minLines = 2,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            LinearProgressIndicator(
                progress = { status.progress },
                color = if (status.isUnlocked) studyColors.knew else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                strokeCap = StrokeCap.Round,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape)
            )
            Text(
                text = if (status.isUnlocked) "Unlocked"
                else "${status.current} / ${status.definition.target}",
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = if (status.isUnlocked) studyColors.knew
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EmptyProgressView(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .background(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(22.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.BarChart,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(38.dp)
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Your analytics will grow here",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Complete your first study session to unlock real accuracy trends, activity heatmaps, forecasts, and insights.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
