package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AccuracyPoint
import com.example.data.ActivityBucket
import com.example.data.AnalyticsEngine
import com.example.data.AnalyticsTimeframe
import com.example.data.ForecastDay
import com.example.data.HeatmapDay
import com.example.data.ProgressionPoint
import com.example.data.RatingBreakdown
import com.example.data.WeekComparison
import com.example.ui.theme.LocalStudyColors
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Compact 7-day sparkline bar visualization used on the Home screen.
 */
@Composable
fun MiniActivitySparkline(
    buckets: List<ActivityBucket>,
    modifier: Modifier = Modifier
) {
    val studyColors = LocalStudyColors.current
    val activeColor = MaterialTheme.colorScheme.primary
    val todayColor = studyColors.knew
    val emptyColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val maxReviews = (buckets.maxOfOrNull { it.reviews } ?: 0).coerceAtLeast(1)

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
        ) {
            if (buckets.isEmpty()) return@Canvas
            val gap = 6.dp.toPx()
            val barWidth = ((size.width - gap * (buckets.size - 1)) / buckets.size).coerceAtLeast(4f)
            buckets.forEachIndexed { idx, bucket ->
                val x = idx * (barWidth + gap)
                // Soft vertical capsule track so zero-activity days feel intentional rather than empty
                drawRoundRect(
                    color = emptyColor.copy(alpha = if (bucket.isCurrent) 0.75f else 0.42f),
                    topLeft = Offset(x, 0f),
                    size = Size(barWidth, size.height),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
                if (bucket.reviews > 0) {
                    val ratio = (bucket.reviews.toFloat() / maxReviews).coerceIn(0f, 1f)
                    val h = max(10.dp.toPx(), size.height * ratio)
                    drawRoundRect(
                        color = if (bucket.isCurrent) todayColor else activeColor.copy(alpha = 0.85f),
                        topLeft = Offset(x, size.height - h),
                        size = Size(barWidth, h),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            buckets.forEach { bucket ->
                Text(
                    text = bucket.label.take(1),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (bucket.isCurrent) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (bucket.isCurrent) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/**
 * Interactive Daily/Monthly/Yearly Study Activity chart supporting both
 * Card Reviews and Study Time modes with tap-to-inspect tooltips.
 */
@Composable
fun InteractiveActivityBarChart(
    timeframe: AnalyticsTimeframe,
    onTimeframeChange: (AnalyticsTimeframe) -> Unit,
    buckets: List<ActivityBucket>,
    showStudyTime: Boolean,
    onToggleMetric: (Boolean) -> Unit,
    dailyGoal: Int,
    modifier: Modifier = Modifier
) {
    val studyColors = LocalStudyColors.current
    var selectedIndex by remember(timeframe, showStudyTime) { mutableStateOf<Int?>(null) }

    val values = remember(buckets, showStudyTime) {
        buckets.map { if (showStudyTime) (it.studyTimeMs / 1000f) else it.reviews.toFloat() }
    }
    val hasData = values.any { it > 0f }
    val maxVal = remember(values, dailyGoal, timeframe, showStudyTime) {
        val rawMax = values.maxOrNull() ?: 0f
        val baseline = if (!showStudyTime && timeframe != AnalyticsTimeframe.YEAR) dailyGoal.toFloat() else 1f
        max(rawMax, baseline).coerceAtLeast(1f)
    }

    val barColor = if (showStudyTime) studyColors.info else MaterialTheme.colorScheme.primary
    val currentColor = studyColors.knew
    val emptyColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val goalLineColor = studyColors.bookmark.copy(alpha = 0.7f)

    EditorialCard(modifier = modifier) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (showStudyTime) "Study time" else "Review activity",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    val totalText = if (showStudyTime) {
                        AnalyticsEngine.formatDurationCompact(buckets.sumOf { it.studyTimeMs })
                    } else {
                        "${buckets.sumOf { it.reviews }} reviews"
                    }
                    Text(
                        text = "$totalText · Tap a bar for details",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AnalyticsTimeframe.entries.forEach { tf ->
                        FilterChip(
                            selected = timeframe == tf,
                            onClick = { onTimeframeChange(tf) },
                            label = { Text(tf.label, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = !showStudyTime,
                        onClick = { onToggleMetric(false) },
                        label = { Text("Cards", style = MaterialTheme.typography.labelSmall) }
                    )
                    FilterChip(
                        selected = showStudyTime,
                        onClick = { onToggleMetric(true) },
                        label = { Text("Time", style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            AnimatedVisibility(visible = selectedIndex != null && selectedIndex!! in buckets.indices) {
                selectedIndex?.let { idx ->
                    val b = buckets[idx]
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = b.fullDateLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = buildString {
                                    append("${b.reviews} cards")
                                    if (b.studyTimeMs > 0) append(" · ${AnalyticsEngine.formatDurationCompact(b.studyTimeMs)}")
                                    b.accuracyPercent?.let { append(" · $it%") }
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            if (!hasData) {
                EmptyChartPlaceholder(
                    message = "Complete a review session to see your ${timeframe.label.lowercase()} chart come alive."
                )
            } else {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                        .pointerInput(buckets) {
                            detectTapGestures { offset ->
                                if (buckets.isEmpty()) return@detectTapGestures
                                val idx = ((offset.x / size.width) * buckets.size)
                                    .toInt()
                                    .coerceIn(0, buckets.lastIndex)
                                selectedIndex = if (selectedIndex == idx) null else idx
                            }
                        }
                ) {
                    val count = buckets.size.coerceAtLeast(1)
                    val gap = if (count > 16) 2.5.dp.toPx() else 6.dp.toPx()
                    val barW = ((size.width - gap * (count - 1)) / count).coerceAtLeast(2f)

                    if (!showStudyTime && timeframe != AnalyticsTimeframe.YEAR) {
                        val goalY = size.height * (1f - (dailyGoal.toFloat() / maxVal).coerceIn(0f, 1f))
                        drawLine(
                            color = goalLineColor,
                            start = Offset(0f, goalY),
                            end = Offset(size.width, goalY),
                            strokeWidth = 1.4.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                        )
                    }

                    buckets.forEachIndexed { idx, bucket ->
                        val v = values[idx]
                        val x = idx * (barW + gap)
                        val ratio = (v / maxVal).coerceIn(0f, 1f)
                        val h = if (v > 0f) max(6.dp.toPx(), size.height * ratio) else 4.dp.toPx()
                        val isSel = selectedIndex == idx
                        val fill = when {
                            v <= 0f -> emptyColor
                            isSel -> studyColors.bookmark
                            bucket.isCurrent -> currentColor
                            else -> barColor.copy(alpha = if (selectedIndex == null) 0.9f else 0.45f)
                        }
                        drawRoundRect(
                            color = fill,
                            topLeft = Offset(x, size.height - h),
                            size = Size(barW, h),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (buckets.size <= 12) {
                        buckets.forEach { bucket ->
                            Text(
                                text = bucket.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (bucket.isCurrent) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        Text(
                            text = buckets.first().label,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = buckets[buckets.size / 2].label,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Today",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

/**
 * GitHub-style 16-week study consistency heatmap.
 * Tap any day square to inspect exact date, review count, study time, and accuracy.
 */
@Composable
fun ActivityHeatmapGrid(
    weeks: List<List<HeatmapDay>>,
    modifier: Modifier = Modifier
) {
    val studyColors = LocalStudyColors.current
    var selectedDay by remember { mutableStateOf<HeatmapDay?>(null) }
    val scrollState = rememberScrollState()

    EditorialCard(modifier = modifier) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Study consistency",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Last 16 weeks · Tap a square",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "Less",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    studyColors.heatmapLevels.forEach { color ->
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(color)
                        )
                    }
                    Text(
                        text = "More",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(end = 6.dp)
                ) {
                    listOf("M", "", "W", "", "F", "", "S").forEach { lbl ->
                        Box(
                            modifier = Modifier.height(15.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = lbl,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(scrollState),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    weeks.forEach { column ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            column.forEach { day ->
                                val isSel = selectedDay?.dayKey == day.dayKey
                                val fill = when {
                                    day.isFuture -> Color.Transparent
                                    day.isGraceDay -> studyColors.bookmarkContainer
                                    else -> studyColors.heatmapLevels[day.intensityLevel.coerceIn(0, 4)]
                                }
                                Box(
                                    modifier = Modifier
                                        .size(15.dp)
                                        .clip(RoundedCornerShape(3.5.dp))
                                        .background(fill)
                                        .then(
                                            when {
                                                isSel -> Modifier.border(
                                                    1.5.dp,
                                                    MaterialTheme.colorScheme.onSurface,
                                                    RoundedCornerShape(3.5.dp)
                                                )
                                                day.isToday -> Modifier.border(
                                                    1.dp,
                                                    MaterialTheme.colorScheme.primary,
                                                    RoundedCornerShape(3.5.dp)
                                                )
                                                day.isGraceDay -> Modifier.border(
                                                    1.dp,
                                                    studyColors.bookmark,
                                                    RoundedCornerShape(3.5.dp)
                                                )
                                                else -> Modifier
                                            }
                                        )
                                        .clickable(enabled = !day.isFuture) {
                                            selectedDay = if (isSel) null else day
                                        }
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(visible = selectedDay != null) {
                selectedDay?.let { day ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = day.formattedDate,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (day.isGraceDay) {
                                    Text(
                                        text = "Protected by streak grace day",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = studyColors.bookmark
                                    )
                                }
                            }
                            Text(
                                text = buildString {
                                    append("${day.reviews} card${if (day.reviews == 1) "" else "s"}")
                                    if (day.studyTimeMs > 0L) {
                                        append(" · ${AnalyticsEngine.formatDurationCompact(day.studyTimeMs)}")
                                    }
                                    day.accuracyPercent?.let { append(" · $it%") }
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Side-by-side comparison of current 7 days vs prior 7 days (reviews & study time).
 */
@Composable
fun WeekComparisonChart(
    comparison: WeekComparison,
    modifier: Modifier = Modifier
) {
    val studyColors = LocalStudyColors.current
    val currentColor = MaterialTheme.colorScheme.primary
    val prevColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
    val hasData = comparison.currentWeekReviews > 0 || comparison.previousWeekReviews > 0
    val maxVal = max(
        comparison.dailyCurrent.maxOrNull() ?: 0,
        comparison.dailyPrevious.maxOrNull() ?: 0
    ).coerceAtLeast(1)

    val deltaText = when {
        comparison.previousWeekReviews == 0 && comparison.currentWeekReviews == 0 -> "No activity yet"
        comparison.previousWeekReviews == 0 -> "+${comparison.currentWeekReviews} this week"
        else -> {
            val pct = (((comparison.currentWeekReviews - comparison.previousWeekReviews) * 100f) /
                comparison.previousWeekReviews).roundToInt()
            if (pct >= 0) "+$pct% vs last week" else "$pct% vs last week"
        }
    }

    EditorialCard(modifier = modifier) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "This week vs last week",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${AnalyticsEngine.formatDurationCompact(comparison.currentWeekTimeMs)} vs ${AnalyticsEngine.formatDurationCompact(comparison.previousWeekTimeMs)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = if (comparison.currentWeekReviews >= comparison.previousWeekReviews && hasData) {
                        studyColors.knewContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    }
                ) {
                    Text(
                        text = deltaText,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (comparison.currentWeekReviews >= comparison.previousWeekReviews && hasData) {
                            studyColors.onKnewContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (!hasData) {
                EmptyChartPlaceholder("Study on a few days to compare week-over-week momentum.")
            } else {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                ) {
                    val slotW = size.width / 7f
                    val innerGap = 3.dp.toPx()
                    val pairW = (slotW * 0.62f).coerceAtLeast(10f)
                    val barW = (pairW - innerGap) / 2f

                    for (i in 0 until 7) {
                        val startX = i * slotW + (slotW - pairW) / 2f
                        val prevH = if (comparison.dailyPrevious[i] > 0) {
                            max(5.dp.toPx(), size.height * comparison.dailyPrevious[i] / maxVal)
                        } else 3.dp.toPx()
                        val curH = if (comparison.dailyCurrent[i] > 0) {
                            max(5.dp.toPx(), size.height * comparison.dailyCurrent[i] / maxVal)
                        } else 3.dp.toPx()

                        drawRoundRect(
                            color = prevColor,
                            topLeft = Offset(startX, size.height - prevH),
                            size = Size(barW, prevH),
                            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                        )
                        drawRoundRect(
                            color = currentColor,
                            topLeft = Offset(startX + barW + innerGap, size.height - curH),
                            size = Size(barW, curH),
                            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    comparison.dayLabels.forEach { d ->
                        Text(
                            text = d,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    StatusLegendItem(color = currentColor, label = "This week", count = comparison.currentWeekReviews)
                    StatusLegendItem(color = prevColor, label = "Last week", count = comparison.previousWeekReviews)
                }
            }
        }
    }
}

/**
 * Cumulative cards learned and mastered over the last 30 days.
 */
@Composable
fun ProgressionLineChart(
    points: List<ProgressionPoint>,
    modifier: Modifier = Modifier
) {
    val studyColors = LocalStudyColors.current
    val learnedColor = studyColors.info
    val masteredColor = studyColors.knew
    val hasData = points.any { it.cumulativeLearned > 0 }
    val maxVal = (points.maxOfOrNull { max(it.cumulativeLearned, it.cumulativeMastered) } ?: 0)
        .coerceAtLeast(1)

    EditorialCard(modifier = modifier) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "Progress over time",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Cumulative cards learned & mastered (30 days)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))

            if (!hasData || points.size < 2) {
                EmptyChartPlaceholder("Review cards to track how your learned and mastered collection grows.")
            } else {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(126.dp)
                ) {
                    val stepX = size.width / (points.size - 1).coerceAtLeast(1)

                    fun pathFor(selector: (ProgressionPoint) -> Int): Path {
                        return Path().apply {
                            points.forEachIndexed { i, p ->
                                val x = i * stepX
                                val y = size.height - (selector(p).toFloat() / maxVal) * (size.height - 10.dp.toPx()) - 4.dp.toPx()
                                if (i == 0) moveTo(x, y) else lineTo(x, y)
                            }
                        }
                    }

                    val learnedPath = pathFor { it.cumulativeLearned }
                    val masteredPath = pathFor { it.cumulativeMastered }

                    val fillPath = Path().apply {
                        addPath(learnedPath)
                        lineTo(size.width, size.height)
                        lineTo(0f, size.height)
                        close()
                    }
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(learnedColor.copy(alpha = 0.2f), Color.Transparent)
                        )
                    )
                    drawPath(
                        path = learnedPath,
                        color = learnedColor,
                        style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawPath(
                        path = masteredPath,
                        color = masteredColor,
                        style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = points.first().label,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = points.last().label,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    StatusLegendItem(
                        color = learnedColor,
                        label = "Learned",
                        count = points.last().cumulativeLearned
                    )
                    StatusLegendItem(
                        color = masteredColor,
                        label = "Mastered",
                        count = points.last().cumulativeMastered
                    )
                }
            }
        }
    }
}

/**
 * Interactive Accuracy over time line chart (0-100%).
 */
@Composable
fun AccuracyTrendChart(
    points: List<AccuracyPoint>,
    modifier: Modifier = Modifier
) {
    val studyColors = LocalStudyColors.current
    val lineColor = studyColors.knew
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    var selected by remember { mutableStateOf<AccuracyPoint?>(null) }

    EditorialCard(modifier = modifier) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Accuracy trend",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Share of Good & Easy ratings by study day",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                selected?.let { p ->
                    Surface(
                        shape = CircleShape,
                        color = studyColors.knewContainer
                    ) {
                        Text(
                            text = "${p.label}: ${p.accuracyPercent}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = studyColors.onKnewContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (points.size < 2) {
                EmptyChartPlaceholder("Study on at least 2 days to plot your recall accuracy trend.")
            } else {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(126.dp)
                        .pointerInput(points) {
                            detectTapGestures { offset ->
                                val idx = ((offset.x / size.width) * points.lastIndex)
                                    .roundToInt()
                                    .coerceIn(0, points.lastIndex)
                                selected = if (selected == points[idx]) null else points[idx]
                            }
                        }
                ) {
                    // Subtle 50% and 100% guidelines
                    listOf(0.5f, 1f).forEach { frac ->
                        val y = size.height * (1f - frac)
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                        )
                    }

                    val stepX = size.width / (points.size - 1).coerceAtLeast(1)
                    val path = Path()
                    points.forEachIndexed { idx, p ->
                        val x = idx * stepX
                        val y = size.height - (p.accuracyPercent / 100f) * (size.height - 12.dp.toPx()) - 6.dp.toPx()
                        if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }

                    val fillPath = Path().apply {
                        addPath(path)
                        lineTo(size.width, size.height)
                        lineTo(0f, size.height)
                        close()
                    }
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(lineColor.copy(alpha = 0.22f), Color.Transparent)
                        )
                    )
                    drawPath(
                        path = path,
                        color = lineColor,
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                    )

                    points.forEachIndexed { idx, p ->
                        val x = idx * stepX
                        val y = size.height - (p.accuracyPercent / 100f) * (size.height - 12.dp.toPx()) - 6.dp.toPx()
                        val isSel = selected == p
                        drawCircle(
                            color = if (isSel) studyColors.bookmark else lineColor,
                            radius = if (isSel) 5.5.dp.toPx() else 3.5.dp.toPx(),
                            center = Offset(x, y)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = points.first().label,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = points.last().label,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

/**
 * Correct vs Incorrect summary + 4-rating breakdown bars (Again / Hard / Good / Easy).
 */
@Composable
fun RatingBreakdownCard(
    ratings: RatingBreakdown,
    modifier: Modifier = Modifier
) {
    val studyColors = LocalStudyColors.current
    val total = ratings.total.coerceAtLeast(1)

    EditorialCard(modifier = modifier) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recall ratings",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = ratings.accuracyPercent?.let { "$it% accuracy" } ?: "—",
                    style = MaterialTheme.typography.labelLarge,
                    color = studyColors.knew
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (ratings.total == 0) {
                EmptyChartPlaceholder("Rate cards during study sessions to see your recall breakdown.")
            } else {
                // Correct vs Incorrect bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (ratings.correct > 0) {
                        Box(
                            modifier = Modifier
                                .weight(ratings.correct.toFloat())
                                .height(12.dp)
                                .background(studyColors.knew)
                        )
                    }
                    if (ratings.incorrect > 0) {
                        Box(
                            modifier = Modifier
                                .weight(ratings.incorrect.toFloat())
                                .height(12.dp)
                                .background(studyColors.again)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatusLegendItem(studyColors.knew, "Correct", ratings.correct)
                    StatusLegendItem(studyColors.again, "Missed / Hard", ratings.incorrect)
                }

                Spacer(modifier = Modifier.height(14.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    RatingRowBar("Again", ratings.again, total, studyColors.again)
                    RatingRowBar("Hard", ratings.hard, total, studyColors.bookmark)
                    RatingRowBar("Good", ratings.good, total, MaterialTheme.colorScheme.primary)
                    RatingRowBar("Easy", ratings.easy, total, studyColors.knew)
                }
            }
        }
    }
}

@Composable
private fun RatingRowBar(
    label: String,
    count: Int,
    total: Int,
    color: Color
) {
    val pct = ((count * 100f) / total.coerceAtLeast(1)).roundToInt()
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.width(48.dp)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
        ) {
            if (count > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth((count.toFloat() / total).coerceIn(0.03f, 1f))
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(color)
                )
            }
        }
        Text(
            text = "$count ($pct%)",
            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
            modifier = Modifier.width(64.dp)
        )
    }
}

/**
 * 7-day spaced repetition review forecast showing upcoming due cards.
 */
@Composable
fun ForecastBarChart(
    days: List<ForecastDay>,
    modifier: Modifier = Modifier
) {
    val barColor = MaterialTheme.colorScheme.primary
    val todayColor = LocalStudyColors.current.bookmark
    val emptyColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val maxVal = (days.maxOfOrNull { it.count } ?: 0).coerceAtLeast(1)

    EditorialCard(modifier = modifier) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "Upcoming review forecast",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Cards scheduled by spaced repetition (next 7 days)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(106.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                days.forEach { day ->
                    val ratio = (day.count.toFloat() / maxVal).coerceIn(0f, 1f)
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Text(
                            text = if (day.count > 0) day.count.toString() else "0",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Medium,
                                fontFeatureSettings = "tnum"
                            ),
                            color = if (day.isToday) todayColor else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(if (day.count > 0) (ratio * 64f).dp.coerceAtLeast(8.dp) else 4.dp)
                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 2.dp, bottomEnd = 2.dp))
                                .background(
                                    when {
                                        day.count == 0 -> emptyColor
                                        day.isToday -> todayColor
                                        else -> barColor.copy(alpha = 0.8f)
                                    }
                                )
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = day.dayLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (day.isToday) MaterialTheme.colorScheme.onSurface
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Clip
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyChartPlaceholder(
    message: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(104.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
    }
}
