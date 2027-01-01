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
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AchievementCategory
import com.example.data.AchievementStatus
import com.example.data.AnalyticsSnapshot
import com.example.data.OverallProgressStats
import com.example.data.StreakSummary
import com.example.ui.components.EditorialCard
import com.example.ui.components.TonalPanel
import com.example.ui.theme.LabelStyleUi
import com.example.ui.theme.LocalStudyColors
import com.example.ui.theme.LocalSurfaceStyle
import com.example.ui.theme.SurfaceStyle

/**
 * Profile hub showing local profile identity (tap the name or pen icon to edit),
 * a concise analytics summary (with optional entry into Advanced analytics when enabled),
 * and simplified achievements. Utility actions live in Settings via the top-right gear button.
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
        containerColor = if (LocalSurfaceStyle.current == SurfaceStyle.GLASS) Color.Transparent else MaterialTheme.colorScheme.background,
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, end = 12.dp, top = 16.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "YOUR SPACE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Profile",
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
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

                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = 20.dp,
                        top = 2.dp,
                        bottom = 36.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Profile Identity Hero Card
                    item {
                        ProfileHeroCard(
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

                    // Simple Analytics Resume
                    item {
                        SimpleAnalyticsSummaryCard(
                            overall = overall,
                            streak = streak,
                            analytics = analytics,
                            dailyGoal = dailyGoal,
                            advancedAnalyticsEnabled = advancedAnalyticsEnabled,
                            onOpenAdvancedAnalytics = onOpenAdvancedAnalytics
                        )
                    }

                    // Simple Achievements list
                    item {
                        SimpleAchievementsSection(
                            achievements = achievements,
                            unlockedCount = unlockedCount,
                            expanded = showAllAchievements,
                            onToggleExpand = { showAllAchievements = !showAllAchievements }
                        )
                    }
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
private fun ProfileHeroCard(
    displayName: String,
    hasCustomName: Boolean,
    currentStreak: Int,
    bestStreak: Int,
    activeDays: Int,
    unlockedCount: Int,
    totalBadges: Int,
    onEditName: () -> Unit
) {
    val studyColors = LocalStudyColors.current
    val initials = remember(displayName, hasCustomName) {
        if (!hasCustomName) "" else displayName
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .take(2)
            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
            .joinToString("")
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = studyColors.heroContainer,
        shadowElevation = if (studyColors.isDark) 0.dp else 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_hero_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(studyColors.heroContainerTop, studyColors.heroContainer)
                    )
                )
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(studyColors.heroAccent.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    if (initials.isNotEmpty()) {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = studyColors.heroAccent
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = studyColors.heroAccent,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onEditName)
                            .defaultMinSize(minHeight = 48.dp)
                            .padding(vertical = 4.dp, horizontal = 2.dp)
                            .testTag("profile_edit_name_button")
                    ) {
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.headlineSmall,
                            color = studyColors.onHero,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .testTag("profile_display_name")
                        )
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Edit profile name",
                            tint = studyColors.heroAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = "$unlockedCount of $totalBadges achievements · $activeDays active day${if (activeDays == 1) "" else "s"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = studyColors.heroMuted
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = studyColors.heroAccent.copy(alpha = 0.18f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(text = "\uD83D\uDD25", fontSize = 12.sp)
                        Text(
                            text = "${currentStreak}d streak",
                            style = MaterialTheme.typography.labelSmall,
                            color = studyColors.heroAccent
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.White.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = "Best ${bestStreak}d",
                        style = MaterialTheme.typography.labelSmall,
                        color = studyColors.onHero.copy(alpha = 0.9f),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SimpleAnalyticsSummaryCard(
    overall: OverallProgressStats,
    streak: StreakSummary,
    analytics: AnalyticsSnapshot,
    dailyGoal: Int,
    advancedAnalyticsEnabled: Boolean,
    onOpenAdvancedAnalytics: () -> Unit
) {
    val safeGoal = dailyGoal.coerceAtLeast(1)
    val goalProgress = (streak.reviewedToday.toFloat() / safeGoal.toFloat()).coerceIn(0f, 1f)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "ANALYTICS SUMMARY",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 6.dp)
        )
        TonalPanel(cornerRadius = 18.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Daily goal progress row
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Daily goal",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${streak.reviewedToday} / $safeGoal today",
                            style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { goalProgress },
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(CircleShape)
                    )
                }

                // 3 key stats
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SummaryStatColumn(
                        value = overall.knownCount.toString(),
                        label = "MASTERED",
                        modifier = Modifier.weight(1f)
                    )
                    VerticalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                    SummaryStatColumn(
                        value = analytics.overallRetentionPercent?.let { "$it%" } ?: "—",
                        label = "ACCURACY",
                        modifier = Modifier.weight(1f)
                    )
                    VerticalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                    SummaryStatColumn(
                        value = overall.totalCards.toString(),
                        label = "CARDS",
                        modifier = Modifier.weight(1f)
                    )
                }

                // Compact color-coded subject share bar
                if (analytics.labelStudyShares.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            analytics.labelStudyShares.forEach { share ->
                                Box(
                                    modifier = Modifier
                                        .weight(share.shareFraction.coerceAtLeast(0.04f))
                                        .height(8.dp)
                                        .background(LabelStyleUi.resolveColor(share.colorKey))
                                )
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            analytics.labelStudyShares.take(3).forEach { share ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier.weight(1f, fill = false)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(LabelStyleUi.resolveColor(share.colorKey))
                                    )
                                    Text(
                                        text = "${share.labelName} ${share.sharePercent}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                if (advancedAnalyticsEnabled) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onOpenAdvancedAnalytics)
                            .padding(vertical = 8.dp, horizontal = 4.dp)
                            .testTag("profile_open_advanced_analytics_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.BarChart,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Open advanced analytics",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                } else {
                    Text(
                        text = "Summary view. Full charts and retention trends live in Advanced analytics.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryStatColumn(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall.copy(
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
private fun SimpleAchievementsSection(
    achievements: List<AchievementStatus>,
    unlockedCount: Int,
    expanded: Boolean,
    onToggleExpand: () -> Unit
) {
    val studyColors = LocalStudyColors.current
    val ordered = remember(achievements) {
        achievements.sortedWith(
            compareByDescending<AchievementStatus> { it.isUnlocked }
                .thenByDescending { it.progress }
        )
    }
    val visibleItems = if (expanded) ordered else ordered.take(4)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ACHIEVEMENTS",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "$unlockedCount / ${achievements.size}",
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        EditorialCard(cornerRadius = 16.dp, modifier = Modifier.testTag("profile_achievements_card")) {
            Column(modifier = Modifier.fillMaxWidth()) {
                visibleItems.forEachIndexed { idx, status ->
                    if (idx > 0) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                    val icon: ImageVector = when (status.definition.category) {
                        AchievementCategory.CONSISTENCY -> Icons.Rounded.LocalFireDepartment
                        AchievementCategory.VOLUME -> Icons.Rounded.AutoAwesome
                        AchievementCategory.MASTERY -> Icons.Rounded.WorkspacePremium
                        AchievementCategory.FOCUS -> Icons.Rounded.EmojiEvents
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    if (status.isUnlocked) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceContainerHigh
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (status.isUnlocked) icon else Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = if (status.isUnlocked) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = status.definition.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (status.isUnlocked) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = status.definition.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (status.isUnlocked) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Unlocked",
                                tint = studyColors.knew,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Text(
                                text = "${status.current}/${status.definition.target}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                if (ordered.size > 4) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                        modifier = Modifier.padding(horizontal = 16.dp)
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
                            style = MaterialTheme.typography.labelLarge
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
