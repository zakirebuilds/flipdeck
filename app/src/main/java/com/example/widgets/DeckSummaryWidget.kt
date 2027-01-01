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
import com.example.data.CardStatus
import com.example.data.FlashcardRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Glance widget summarizing the user's flashcard library: decks, cards, due today, and mastered %.
 */
class DeckSummaryWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val summary = withContext(Dispatchers.IO) {
            val repo = FlashcardRepository(AppDatabase.getInstance(context))
            val labels = repo.getAllLabelsOnce()
            val cards = repo.getAllCardsOnce()
            val due = repo.countDueCardsOnce()
            val mastered = cards.count { it.cardStatus == CardStatus.KNOWN }
            val masteryPercent = if (cards.isNotEmpty()) ((mastered * 100f) / cards.size).toInt() else 0
            LibrarySummary(
                deckCount = labels.size,
                totalCards = cards.size,
                dueCount = due,
                masteredCount = mastered,
                masteryPercent = masteryPercent
            )
        }

        provideContent {
            GlanceTheme {
                SummaryContent(
                    summary = summary,
                    title = context.getString(R.string.widget_summary_title)
                )
            }
        }
    }

    @Composable
    private fun SummaryContent(
        summary: LibrarySummary,
        title: String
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
                    text = "${summary.masteryPercent}% mastered",
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                )
            }

            Spacer(modifier = GlanceModifier.height(10.dp))

            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatCell(
                    value = summary.deckCount.toString(),
                    label = "Decks",
                    modifier = GlanceModifier.defaultWeight()
                )
                Spacer(modifier = GlanceModifier.width(8.dp))
                StatCell(
                    value = summary.dueCount.toString(),
                    label = "Due",
                    accent = true,
                    modifier = GlanceModifier.defaultWeight()
                )
                Spacer(modifier = GlanceModifier.width(8.dp))
                StatCell(
                    value = summary.masteredCount.toString(),
                    label = "Mastered",
                    modifier = GlanceModifier.defaultWeight()
                )
                Spacer(modifier = GlanceModifier.width(8.dp))
                StatCell(
                    value = summary.totalCards.toString(),
                    label = "Cards",
                    modifier = GlanceModifier.defaultWeight()
                )
            }
        }
    }

    @Composable
    private fun StatCell(
        value: String,
        label: String,
        accent: Boolean = false,
        modifier: GlanceModifier = GlanceModifier
    ) {
        Column(
            modifier = modifier
                .background(
                    if (accent) GlanceTheme.colors.primaryContainer
                    else GlanceTheme.colors.surfaceVariant
                )
                .cornerRadius(12.dp)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = TextStyle(
                    color = if (accent) GlanceTheme.colors.onPrimaryContainer
                    else GlanceTheme.colors.onSurface,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = label,
                style = TextStyle(
                    color = if (accent) GlanceTheme.colors.onPrimaryContainer
                    else GlanceTheme.colors.onSurfaceVariant,
                    fontSize = 10.sp
                )
            )
        }
    }

    private data class LibrarySummary(
        val deckCount: Int,
        val totalCards: Int,
        val dueCount: Int,
        val masteredCount: Int,
        val masteryPercent: Int
    )
}

class DeckSummaryWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DeckSummaryWidget()
}
