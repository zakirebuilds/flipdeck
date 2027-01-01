package com.example.widgets

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.example.MainActivity
import com.example.R
import com.example.data.AppDatabase
import com.example.data.FlashcardRepository
import com.example.data.SettingsRepository
import com.example.data.StreakCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Glance widget tracking today's review goal with a compact segmented progress bar and streak badge.
 */
class DailyGoalWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val data = withContext(Dispatchers.IO) {
            val repo = FlashcardRepository(AppDatabase.getInstance(context))
            val settings = SettingsRepository(context).getSettingsOnce()
            val streak = StreakCalculator.compute(repo.getDailyReviewCountsOnce())
            GoalWidgetState(
                reviewedToday = streak.reviewedToday,
                dailyGoal = settings.dailyGoal.coerceAtLeast(1),
                streakDays = streak.currentStreak
            )
        }

        provideContent {
            GlanceTheme {
                DailyGoalContent(
                    state = data,
                    title = context.getString(R.string.widget_goal_title),
                    goalReachedText = context.getString(R.string.daily_goal_met)
                )
            }
        }
    }

    @Composable
    private fun DailyGoalContent(
        state: GoalWidgetState,
        title: String,
        goalReachedText: String
    ) {
        val progressSegments = 10
        val filled = ((state.reviewedToday.toFloat() / state.dailyGoal.toFloat()) * progressSegments)
            .toInt()
            .coerceIn(0, progressSegments)
        val percent = ((state.reviewedToday.toFloat() / state.dailyGoal.toFloat()) * 100f)
            .toInt()
            .coerceIn(0, 100)
        val remaining = (state.dailyGoal - state.reviewedToday).coerceAtLeast(0)

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(GlanceTheme.colors.surface)
                .cornerRadius(20.dp)
                .clickable(actionStartActivity<MainActivity>())
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = TextStyle(
                        color = GlanceTheme.colors.primary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = GlanceModifier.defaultWeight()
                )
                Text(
                    text = "${state.streakDays}d",
                    style = TextStyle(
                        color = GlanceTheme.colors.secondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Spacer(modifier = GlanceModifier.height(8.dp))

            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "${state.reviewedToday} / ${state.dailyGoal}",
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurface,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = GlanceModifier.defaultWeight()
                )
                Text(
                    text = "$percent%",
                    style = TextStyle(
                        color = GlanceTheme.colors.primary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Spacer(modifier = GlanceModifier.height(10.dp))

            // Clean segmented progress bar compatible across all launcher versions
            Row(modifier = GlanceModifier.fillMaxWidth()) {
                for (i in 0 until progressSegments) {
                    if (i > 0) Spacer(modifier = GlanceModifier.width(3.dp))
                    Box(
                        modifier = GlanceModifier
                            .defaultWeight()
                            .height(8.dp)
                            .cornerRadius(4.dp)
                            .background(
                                if (i < filled) GlanceTheme.colors.primary
                                else GlanceTheme.colors.surfaceVariant
                            )
                    ) {}
                }
            }

            Spacer(modifier = GlanceModifier.height(8.dp))

            Text(
                text = if (remaining == 0) goalReachedText else "$remaining left today",
                style = TextStyle(
                    color = GlanceTheme.colors.onSurfaceVariant,
                    fontSize = 11.sp
                )
            )
        }
    }

    private data class GoalWidgetState(
        val reviewedToday: Int,
        val dailyGoal: Int,
        val streakDays: Int
    )
}

class DailyGoalWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DailyGoalWidget()
}
