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
 * Glance widget showing cards due today, current study streak, and daily goal progress.
 */
class DueStreakWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val data = withContext(Dispatchers.IO) {
            val repo = FlashcardRepository(AppDatabase.getInstance(context))
            val settings = SettingsRepository(context).getSettingsOnce()
            val dueToday = repo.countDueCardsOnce()
            val streak = StreakCalculator.compute(
                counts = repo.getDailyReviewCountsOnce(),
                graceDayEnabled = settings.graceDayEnabled
            )
            WidgetSummary(
                dueToday = dueToday,
                streakDays = streak.currentStreak,
                reviewedToday = streak.reviewedToday,
                dailyGoal = settings.dailyGoal
            )
        }

        provideContent {
            GlanceTheme {
                DueStreakContent(
                    summary = data,
                    dueLabel = context.getString(R.string.widget_due_today_label),
                    streakLabel = context.getString(R.string.widget_streak_label),
                    goalText = context.getString(
                        R.string.daily_goal_progress,
                        data.reviewedToday,
                        data.dailyGoal
                    ),
                    appTitle = context.getString(R.string.app_name)
                )
            }
        }
    }

    @Composable
    private fun DueStreakContent(
        summary: WidgetSummary,
        dueLabel: String,
        streakLabel: String,
        goalText: String,
        appTitle: String
    ) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(GlanceTheme.colors.surface)
                .cornerRadius(20.dp)
                .clickable(actionStartActivity<MainActivity>())
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = appTitle,
                style = TextStyle(
                    color = GlanceTheme.colors.primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = GlanceModifier.height(8.dp))
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom
            ) {
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = summary.dueToday.toString(),
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurface,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = dueLabel,
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    )
                }
                Spacer(modifier = GlanceModifier.width(12.dp))
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = summary.streakDays.toString(),
                        style = TextStyle(
                            color = GlanceTheme.colors.secondary,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = streakLabel,
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    )
                }
            }
            Spacer(modifier = GlanceModifier.height(8.dp))
            Text(
                text = goalText,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurfaceVariant,
                    fontSize = 11.sp
                )
            )
        }
    }

    private data class WidgetSummary(
        val dueToday: Int,
        val streakDays: Int,
        val reviewedToday: Int,
        val dailyGoal: Int
    )
}

class DueStreakWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DueStreakWidget()
}
