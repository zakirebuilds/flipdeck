package com.example.widgets

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.glance.Button
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.example.R
import com.example.data.AppDatabase
import com.example.data.FlashcardRepository
import com.example.data.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object RandomCardWidgetKeys {
    val SELECTED_LABEL_ID = longPreferencesKey("selected_label_id") // -1L = all labels
    val CURRENT_CARD_ID = longPreferencesKey("current_card_id")
    val IS_REVEALED = booleanPreferencesKey("is_revealed")
}

/**
 * Glance widget displaying a random flashcard from a user-selected label.
 * Tap the card to toggle between front and answer, or press "Next card" to draw another.
 */
class RandomCardWidget : GlanceAppWidget() {

    override val stateDefinition = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val loaded = withContext(Dispatchers.IO) {
            val repo = FlashcardRepository(AppDatabase.getInstance(context))
            val labelsById = repo.getAllLabelsOnce().associateBy { it.id }
            val allCards = repo.getAllCardsOnce()
            val settings = SettingsRepository(context).getSettingsOnce()
            Triple(labelsById, allCards, settings)
        }

        provideContent {
            val prefs = currentState<Preferences>()
            val selectedLabelId = prefs[RandomCardWidgetKeys.SELECTED_LABEL_ID] ?: -1L
            val storedCardId = prefs[RandomCardWidgetKeys.CURRENT_CARD_ID] ?: -1L
            val isRevealed = prefs[RandomCardWidgetKeys.IS_REVEALED] ?: false

            val (labelsById, allCards, settings) = loaded
            val allLabelsText = context.getString(R.string.widget_all_labels)
            val pool = if (selectedLabelId > 0L) {
                allCards.filter { it.labelId == selectedLabelId }
            } else {
                allCards
            }
            val currentCard = pool.firstOrNull { it.id == storedCardId } ?: pool.firstOrNull()
            val labelHeader = if (selectedLabelId > 0L) {
                labelsById[selectedLabelId]?.name ?: allLabelsText
            } else {
                currentCard?.let { labelsById[it.labelId]?.name } ?: allLabelsText
            }
            val backText = currentCard?.let { card ->
                if (settings.advancedFlashcardsEnabled && card.isMultiAnswer) {
                    card.answerList.mapIndexed { idx, ans -> "${idx + 1}. $ans" }.joinToString("\n")
                } else {
                    card.back
                }
            }
            val questionText = if (settings.reverseFlashcardsEnabled) backText else currentCard?.front
            val answerText = if (settings.reverseFlashcardsEnabled) currentCard?.front else backText
            val questionTag = context.getString(
                if (settings.reverseFlashcardsEnabled) R.string.card_back_tag else R.string.card_front_tag
            )
            val answerTag = context.getString(
                if (settings.reverseFlashcardsEnabled) R.string.card_front_tag else R.string.card_back_tag
            )

            GlanceTheme {
                RandomCardContent(
                    labelName = labelHeader,
                    front = questionText,
                    back = answerText,
                    isRevealed = isRevealed,
                    emptyText = context.getString(R.string.widget_no_cards),
                    tapHint = context.getString(R.string.widget_tap_reveal),
                    nextLabel = context.getString(R.string.widget_next_card),
                    frontTag = questionTag,
                    backTag = answerTag
                )
            }
        }
    }

    @Composable
    private fun RandomCardContent(
        labelName: String,
        front: String?,
        back: String?,
        isRevealed: Boolean,
        emptyText: String,
        tapHint: String,
        nextLabel: String,
        frontTag: String,
        backTag: String
    ) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(
                    if (isRevealed) GlanceTheme.colors.primaryContainer
                    else GlanceTheme.colors.surface
                )
                .cornerRadius(20.dp)
                .padding(14.dp)
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = labelName,
                    style = TextStyle(
                        color = GlanceTheme.colors.primary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1,
                    modifier = GlanceModifier.defaultWeight()
                )
                if (front != null) {
                    Text(
                        text = if (isRevealed) backTag else frontTag,
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurfaceVariant,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            Spacer(modifier = GlanceModifier.height(6.dp))

            if (front == null || back == null) {
                Column(
                    modifier = GlanceModifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = emptyText,
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurfaceVariant,
                            fontSize = 13.sp
                        )
                    )
                }
            } else {
                Column(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .defaultWeight()
                        .clickable(actionRunCallback<ToggleRevealAction>()),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isRevealed) back else front,
                        style = TextStyle(
                            color = if (isRevealed) {
                                GlanceTheme.colors.onPrimaryContainer
                            } else {
                                GlanceTheme.colors.onSurface
                            },
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        maxLines = 3
                    )
                    if (!isRevealed) {
                        Spacer(modifier = GlanceModifier.height(4.dp))
                        Text(
                            text = tapHint,
                            style = TextStyle(
                                color = GlanceTheme.colors.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        )
                    }
                }

                Spacer(modifier = GlanceModifier.height(6.dp))

                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.End
                ) {
                    Button(
                        text = nextLabel,
                        onClick = actionRunCallback<NextRandomCardAction>()
                    )
                }
            }
        }
    }
}

class ToggleRevealAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        updateAppWidgetState(context, glanceId) { prefs ->
            val current = prefs[RandomCardWidgetKeys.IS_REVEALED] ?: false
            prefs[RandomCardWidgetKeys.IS_REVEALED] = !current
        }
        RandomCardWidget().update(context, glanceId)
    }
}

class NextRandomCardAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val repo = FlashcardRepository(AppDatabase.getInstance(context))
        updateAppWidgetState(context, glanceId) { prefs ->
            val labelId = prefs[RandomCardWidgetKeys.SELECTED_LABEL_ID] ?: -1L
            val currentCardId = prefs[RandomCardWidgetKeys.CURRENT_CARD_ID] ?: -1L
            val pool = withContext(Dispatchers.IO) {
                if (labelId > 0L) repo.getCardsForLabelOnce(labelId) else repo.getAllCardsOnce()
            }
            val candidates = pool.filter { it.id != currentCardId }.ifEmpty { pool }
            val next = candidates.randomOrNull()
            if (next != null) {
                prefs[RandomCardWidgetKeys.CURRENT_CARD_ID] = next.id
            }
            prefs[RandomCardWidgetKeys.IS_REVEALED] = false
        }
        RandomCardWidget().update(context, glanceId)
    }
}

class RandomCardWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = RandomCardWidget()
}
