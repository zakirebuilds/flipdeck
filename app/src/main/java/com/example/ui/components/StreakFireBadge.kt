package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalStudyColors

/**
 * Returns the accent color for a streak length, shifting gently from warm orange
 * to crimson red as the streak grows.
 */
fun streakAccentColorFor(streakDays: Int): Color {
    val heat = when {
        streakDays <= 0 -> 0f
        streakDays <= 30 -> (streakDays.toFloat() / 30f).coerceIn(0f, 1f)
        else -> 1f
    }
    return lerp(Color(0xFFE86A17), Color(0xFFC91F37), heat)
}

/**
 * Simple static streak badge displayed in the Home header using a non-moving
 * fire emoji and day count.
 */
@Composable
fun StreakFireBadge(
    streakDays: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val studyColors = LocalStudyColors.current
    val accent = remember(streakDays) { streakAccentColorFor(streakDays) }
    val pillBg = if (streakDays > 0) {
        if (studyColors.isDark) accent.copy(alpha = 0.22f) else accent.copy(alpha = 0.12f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val borderColor = if (streakDays > 0) {
        accent.copy(alpha = if (studyColors.isDark) 0.45f else 0.28f)
    } else {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
    }
    val description = if (streakDays == 1) "1 day streak" else "$streakDays day streak"
    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = pillBg,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                role = Role.Button,
                onClick = onClick
            )
            .semantics { contentDescription = description }
            .testTag("home_streak_fire_badge")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = "🔥",
                fontSize = 17.sp,
                modifier = Modifier.alpha(if (streakDays > 0) 1f else 0.55f)
            )
            Text(
                text = "$streakDays",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = if (streakDays > 0) {
                    if (studyColors.isDark) lerp(accent, Color.White, 0.3f) else accent
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}
