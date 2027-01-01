package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AchievementCategory
import com.example.data.AchievementStatus
import com.example.data.AnalyticsSnapshot
import com.example.data.HeatmapDay
import com.example.data.OverallProgressStats
import com.example.data.StreakSummary
import com.example.ui.components.EditorialCard
import com.example.ui.theme.LabelStyleUi
import com.example.ui.theme.LocalStudyColors

/**
 * Theme-responsive Profile screen featuring a tinted identity hero with streak tiles,
 * a clear Summary card with visible goal bar, semantic stat tiles, and a real activity
 * heatmap strip, plus categorized achievements with live progress bars.
 */
@Composable
fun ProfileScreen(
    profileName: String,
    overall: OverallProgressStats,
    streak: StreakSummary,
    analytics: AnalyticsSnapshot,
    dailyGoal: Int,
    achievements: List<AchievementStatus>,
    advancedAnalyticsEnabled: Boolean,
    onUpdateProfileName: (String) -> Unit,
    onOpenAdvancedAnalytics: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditNameDialog by remember { mutableStateOf(false) }
    var showAllAchievements by remember { mutableStateOf(false) }

    val displayName = profileName.trim().ifEmpty { "Learner" }
    val unlockedCount = remember(achievements) { achievements.count { it.isUnlocked } }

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
                    bottom = 36.dp
                ),
                verticalArrangement = Arrangement.spacedBy(22.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Profile",
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("profile_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = "Open settings",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                item {
                    ProfileIdentityCard(
                        displayName = displayName,
                        hasCustomName = profileName.isNotBlank(),
                        currentStreak = streak.currentStreak,
                        bestStreak = streak.bestStreak,
                        activeDays = streak.totalActiveDays,
                        unlockedCount = unlockedCount,
                        totalBadges = achievements.size,
                        onEditName = { showEditNameDialog = true }
                    )
                }

                item {
                    ProfileSummarySection(
                        overall = overall,
                        streak = streak,
                        analytics = analytics,
                        dailyGoal = dailyGoal,
                        advancedAnalyticsEnabled = advancedAnalyticsEnabled,
                        onOpenAdvancedAnalytics = onOpenAdvancedAnalytics
                    )
                }

                item {
                    ProfileAchievementsSection(
                        achievements = achievements,
                        unlockedCount = unlockedCount,
                        expanded = showAllAchievements,
                        onToggleExpand = { showAllAchievements = !showAllAchievements }
                    )
                }
            }
        }
    }

    if (showEditNameDialog) {
        EditProfileNameDialog(
            initialName = profileName,
            onDismiss = { showEditNameDialog = false },
            onSave = { newName ->
                onUpdateProfileName(newName)
                showEditNameDialog = false
            }
        )
    }
}

@Composable
private fun ProfileIdentityCard(
    displayName: String,
    hasCustomName: Boolean,
    currentStreak: Int,
    bestStreak: Int,
    activeDays: Int,
    unlockedCount: Int,
    totalBadges: Int,
    onEditName: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val study = LocalStudyColors.current
    val initials = remember(displayName, hasCustomName) {
        if (!hasCustomName) "" else displayName
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .take(2)
            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
            .joinToString("")
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = study.heroContainer,
        border = BorderStroke(
            width = if (study.isDark) 0.9.dp else 0.8.dp,
            color = study.heroTrack.copy(alpha = 0.85f)
        ),
        shadowElevation = if (study.isDark) 0.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_hero_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = CircleShape,
                    color = scheme.primaryContainer,
                    border = BorderStroke(1.dp, scheme.primary.copy(alpha = 0.28f)),
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (initials.isNotEmpty()) {
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = scheme.onPrimaryContainer
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = null,
                                tint = scheme.primary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = study.onHero,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("profile_display_name")
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$unlockedCount of $totalBadges achievements · $activeDays active day${if (activeDays == 1) "" else "s"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = study.heroMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                Surface(
                    shape = CircleShape,
                    color = scheme.surfaceContainerLowest.copy(alpha = if (study.isDark) 0.55f else 0.85f),
                    border = BorderStroke(0.6.dp, study.heroTrack.copy(alpha = 0.8f)),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onEditName)
                        .testTag("profile_edit_name_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Edit profile name",
                            tint = study.heroAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HeroStreakTile(
                    icon = Icons.Outlined.LocalFireDepartment,
                    iconTint = study.bookmark,
                    iconBg = study.bookmarkContainer,
                    label = "Current streak",
                    value = if (currentStreak == 1) "1 day" else "$currentStreak days",
                    modifier = Modifier.weight(1f)
                )
                HeroStreakTile(
                    icon = Icons.Outlined.WorkspacePremium,
                    iconTint = study.info,
                    iconBg = study.infoContainer,
                    label = "Best streak",
                    value = if (bestStreak == 1) "1 day" else "$bestStreak days",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun HeroStreakTile(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val study = LocalStudyColors.current

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = scheme.surfaceContainerLowest.copy(alpha = if (study.isDark) 0.68f else 0.90f),
        border = BorderStroke(0.6.dp, study.heroTrack.copy(alpha = 0.65f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = scheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun ProfileSummarySection(
    overall: OverallProgressStats,
    streak: StreakSummary,
    analytics: AnalyticsSnapshot,
    dailyGoal: Int,
    advancedAnalyticsEnabled: Boolean,
    onOpenAdvancedAnalytics: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val study = LocalStudyColors.current
    val safeGoal = dailyGoal.coerceAtLeast(1)
    val goalProgress = (streak.reviewedToday.toFloat() / safeGoal.toFloat()).coerceIn(0f, 1f)
    val goalComplete = streak.reviewedToday >= safeGoal

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Summary",
            style = MaterialTheme.typography.titleSmall,
            color = scheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 2.dp)
        )

        EditorialCard(cornerRadius = 16.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Daily goal with crisp visible track and no floating M3 stop dot
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Daily goal",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                            color = scheme.onSurface
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (goalComplete) study.knewContainer else scheme.primaryContainer
                        ) {
                            Text(
                                text = "${streak.reviewedToday} / $safeGoal",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = if (goalComplete) study.onKnewContainer else scheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(scheme.surfaceContainerHighest)
                    ) {
                        if (goalProgress > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(goalProgress)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(if (goalComplete) study.knew else scheme.primary)
                            )
                        }
                    }
                }

                // Semantic stat tiles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SummaryStatTile(
                        icon = Icons.Outlined.CheckCircle,
                        accent = study.knew,
                        accentBg = study.knewContainer,
                        value = overall.knownCount.toString(),
                        label = "Mastered",
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStatTile(
                        icon = Icons.Outlined.TrackChanges,
                        accent = scheme.primary,
                        accentBg = scheme.primaryContainer,
                        value = analytics.overallRetentionPercent?.let { "$it%" } ?: "—",
                        label = "Accuracy",
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStatTile(
                        icon = Icons.Outlined.Style,
                        accent = study.info,
                        accentBg = study.infoContainer,
                        value = overall.totalCards.toString(),
                        label = "Total cards",
                        modifier = Modifier.weight(1f)
                    )
                }

                // Authentic contribution activity strip using the active theme's heatmap ramp
                if (analytics.heatmapWeeks.isNotEmpty()) {
                    HorizontalDivider(
                        color = scheme.outlineVariant.copy(alpha = 0.65f),
                        thickness = 0.7.dp
                    )
                    MiniContributionHeatmap(
                        weeks = analytics.heatmapWeeks.takeLast(14),
                        totalReviews = analytics.totalReviews,
                        heatmapLevels = study.heatmapLevels
                    )
                }

                if (analytics.labelStudyShares.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(CircleShape)
                                .background(scheme.surfaceContainerHighest),
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            analytics.labelStudyShares.forEach { share ->
                                Box(
                                    modifier = Modifier
                                        .weight(share.shareFraction.coerceAtLeast(0.04f))
                                        .fillMaxHeight()
                                        .background(
                                            LabelStyleUi.resolveColor(share.colorKey).copy(alpha = 0.85f)
                                        )
                                )
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            analytics.labelStudyShares.take(3).forEach { share ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f, fill = false)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(
                                                LabelStyleUi.resolveColor(share.colorKey).copy(alpha = 0.90f)
                                            )
                                    )
                                    Text(
                                        text = "${share.labelName} ${share.sharePercent}%",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = scheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                if (advancedAnalyticsEnabled) {
                    HorizontalDivider(
                        color = scheme.outlineVariant.copy(alpha = 0.65f),
                        thickness = 0.7.dp
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onOpenAdvancedAnalytics)
                            .defaultMinSize(minHeight = 48.dp)
                            .padding(horizontal = 4.dp)
                            .testTag("profile_open_advanced_analytics_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(scheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.BarChart,
                                    contentDescription = null,
                                    tint = scheme.primary,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            Text(
                                text = "Advanced analytics",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = scheme.onSurface
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = scheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryStatTile(
    icon: ImageVector,
    accent: Color,
    accentBg: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = scheme.surfaceContainerHigh.copy(alpha = 0.55f),
        border = BorderStroke(0.6.dp, scheme.outlineVariant.copy(alpha = 0.55f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 11.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(accentBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(15.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = scheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MiniContributionHeatmap(
    weeks: List<List<HeatmapDay>>,
    totalReviews: Int,
    heatmapLevels: List<Color>
) {
    val scheme = MaterialTheme.colorScheme
    val fallback = scheme.surfaceContainerHighest
    val palette = if (heatmapLevels.size >= 5) heatmapLevels else List(5) { fallback }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Study activity",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                color = scheme.onSurface
            )
            Text(
                text = if (totalReviews == 1) "1 review" else "$totalReviews reviews",
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = scheme.onSurfaceVariant
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            weeks.forEach { week ->
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    week.forEach { day ->
                        val color = when {
                            day.isFuture -> palette[0].copy(alpha = 0.35f)
                            else -> palette[day.intensityLevel.coerceIn(0, 4)]
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(3.dp))
                                .background(color)
                                .then(
                                    if (day.isToday) {
                                        Modifier.border(1.dp, scheme.primary, RoundedCornerShape(3.dp))
                                    } else {
                                        Modifier
                                    }
                                )
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Less",
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(6.dp))
            palette.forEach { color ->
                Box(
                    modifier = Modifier
                        .padding(horizontal = 2.dp)
                        .size(10.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(color)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "More",
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ProfileAchievementsSection(
    achievements: List<AchievementStatus>,
    unlockedCount: Int,
    expanded: Boolean,
    onToggleExpand: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val study = LocalStudyColors.current
    val ordered = remember(achievements) {
        achievements.sortedWith(
            compareByDescending<AchievementStatus> { it.isUnlocked }
                .thenByDescending { it.progress }
        )
    }
    val visibleItems = if (expanded) ordered else ordered.take(4)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Achievements",
                style = MaterialTheme.typography.titleSmall,
                color = scheme.onSurfaceVariant
            )
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (unlockedCount > 0) scheme.primaryContainer else scheme.surfaceContainerHigh
            ) {
                Text(
                    text = "$unlockedCount / ${achievements.size}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Medium,
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (unlockedCount > 0) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }

        EditorialCard(
            cornerRadius = 16.dp,
            modifier = Modifier.testTag("profile_achievements_card")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                visibleItems.forEachIndexed { idx, status ->
                    if (idx > 0) {
                        HorizontalDivider(
                            color = scheme.outlineVariant.copy(alpha = 0.6f),
                            thickness = 0.6.dp,
                            modifier = Modifier.padding(horizontal = 18.dp)
                        )
                    }
                    val (icon, tint, container) = when (status.definition.category) {
                        AchievementCategory.CONSISTENCY -> Triple(
                            Icons.Outlined.LocalFireDepartment,
                            study.bookmark,
                            study.bookmarkContainer
                        )
                        AchievementCategory.VOLUME -> Triple(
                            Icons.Outlined.AutoAwesome,
                            scheme.primary,
                            scheme.primaryContainer
                        )
                        AchievementCategory.MASTERY -> Triple(
                            Icons.Outlined.WorkspacePremium,
                            study.knew,
                            study.knewContainer
                        )
                        AchievementCategory.FOCUS -> Triple(
                            Icons.Outlined.EmojiEvents,
                            study.info,
                            study.infoContainer
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(
                                    if (status.isUnlocked) container else container.copy(alpha = 0.55f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (status.isUnlocked) tint else tint.copy(alpha = 0.72f),
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = status.definition.title,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (status.isUnlocked) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                color = scheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = status.definition.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!status.isUnlocked) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(CircleShape)
                                        .background(scheme.surfaceContainerHighest)
                                ) {
                                    val fraction = status.progress.coerceIn(0f, 1f)
                                    if (fraction > 0f) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(fraction)
                                                .fillMaxHeight()
                                                .clip(CircleShape)
                                                .background(tint)
                                        )
                                    }
                                }
                            }
                        }

                        if (status.isUnlocked) {
                            Surface(
                                shape = CircleShape,
                                color = study.knewContainer,
                                modifier = Modifier.size(26.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Unlocked",
                                        tint = study.knew,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = "${status.current}/${status.definition.target}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Medium,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = scheme.onSurfaceVariant
                            )
                        }
                    }
                }
                if (ordered.size > 4) {
                    HorizontalDivider(
                        color = scheme.outlineVariant.copy(alpha = 0.6f),
                        thickness = 0.6.dp,
                        modifier = Modifier.padding(horizontal = 18.dp)
                    )
                    TextButton(
                        onClick = onToggleExpand,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("profile_toggle_achievements_button")
                    ) {
                        Text(
                            text = if (expanded) "Show fewer" else "Show all ${ordered.size} achievements",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = scheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EditProfileNameDialog(
    initialName: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var text by remember(initialName) { mutableStateOf(initialName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Your name") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it.take(40) },
                label = { Text("Display name") },
                placeholder = { Text("e.g. Zaki") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_name_input")
            )
        },
        confirmButton = {
            Button(
                onClick = { onSave(text) },
                modifier = Modifier.testTag("profile_name_save_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
