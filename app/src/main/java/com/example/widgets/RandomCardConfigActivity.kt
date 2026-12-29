package com.example.widgets

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import com.example.R
import com.example.data.AppDatabase
import com.example.data.FlashcardRepository
import com.example.data.Label
import com.example.ui.theme.FlipdeckTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Configuration activity launched when placing or reconfiguring the Random Flashcard widget.
 * Lets the user choose which label the widget draws cards from (or All labels).
 */
class RandomCardConfigActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        setResult(RESULT_CANCELED)
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        val repo = FlashcardRepository(AppDatabase.getInstance(applicationContext))

        setContent {
            FlipdeckTheme {
                val scope = rememberCoroutineScope()
                var labels by remember { mutableStateOf<List<Label>>(emptyList()) }
                var selectedLabelId by remember { mutableLongStateOf(-1L) }

                LaunchedEffect(Unit) {
                    labels = withContext(Dispatchers.IO) { repo.getAllLabelsOnce() }
                }

                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.safeDrawing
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
                                .widthIn(max = 520.dp)
                                .padding(horizontal = 24.dp, vertical = 20.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.widget_config_title),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.widget_config_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                contentPadding = PaddingValues(bottom = 16.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                item {
                                    LabelOptionRow(
                                        title = stringResource(R.string.widget_all_labels),
                                        selected = selectedLabelId == -1L,
                                        onClick = { selectedLabelId = -1L }
                                    )
                                }
                                items(labels, key = { it.id }) { label ->
                                    LabelOptionRow(
                                        title = label.name,
                                        selected = selectedLabelId == label.id,
                                        onClick = { selectedLabelId = label.id }
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    scope.launch {
                                        val manager = GlanceAppWidgetManager(this@RandomCardConfigActivity)
                                        val glanceId = manager.getGlanceIdBy(appWidgetId)
                                        val firstCardId = withContext(Dispatchers.IO) {
                                            val pool = if (selectedLabelId > 0L) {
                                                repo.getCardsForLabelOnce(selectedLabelId)
                                            } else {
                                                repo.getAllCardsOnce()
                                            }
                                            pool.randomOrNull()?.id ?: -1L
                                        }
                                        updateAppWidgetState(this@RandomCardConfigActivity, glanceId) { prefs ->
                                            prefs[RandomCardWidgetKeys.SELECTED_LABEL_ID] = selectedLabelId
                                            prefs[RandomCardWidgetKeys.CURRENT_CARD_ID] = firstCardId
                                            prefs[RandomCardWidgetKeys.IS_REVEALED] = false
                                        }
                                        RandomCardWidget().update(this@RandomCardConfigActivity, glanceId)

                                        val result = Intent().apply {
                                            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                                        }
                                        setResult(RESULT_OK, result)
                                        finish()
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                            ) {
                                Text(stringResource(R.string.widget_save))
                            }
                        }
                    }
                }
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun LabelOptionRow(
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest
        },
        border = BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            RadioButton(selected = selected, onClick = onClick)
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
