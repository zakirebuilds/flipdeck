package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CardStatus
import com.example.data.Flashcard
import com.example.data.FlashcardWithLabel
import com.example.ui.components.CardEditorDialog
import com.example.ui.components.CardStatusBadge
import com.example.ui.components.EditorialCard
import com.example.ui.theme.LabelStyleUi
import com.example.ui.theme.LocalStudyColors

enum class SearchFilter {
    ALL,
    FAVORITES,
    DIFFICULT
}

/**
 * Search screen filtering across all flashcards (front, back, and label name),
 * with quick chips for Favorites and Difficult cards.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    allCards: List<FlashcardWithLabel>,
    initialFilter: SearchFilter = SearchFilter.ALL,
    onBack: () -> Unit,
    onToggleFavorite: (Flashcard) -> Unit,
    onUpdateCard: (Flashcard, String, String, String?, List<String>?) -> Unit,
    onStudyFavorites: () -> Unit,
    onStudyDifficult: () -> Unit,
    hintsEnabled: Boolean = true,
    advancedFlashcardsEnabled: Boolean = false
) {
    BackHandler(onBack = onBack)

    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(initialFilter) }
    var cardToEdit by remember { mutableStateOf<Flashcard?>(null) }

    val filtered = remember(allCards, query, filter) {
        val base = when (filter) {
            SearchFilter.ALL -> allCards
            SearchFilter.FAVORITES -> allCards.filter { it.card.isFavorite }
            SearchFilter.DIFFICULT -> allCards
                .filter { it.card.lapseCount > 0 || it.card.cardStatus == CardStatus.LEARNING }
                .sortedWith(
                    compareByDescending<FlashcardWithLabel> { it.card.lapseCount }
                        .thenBy { it.card.easeFactor }
                )
        }
        val q = query.trim().lowercase()
        if (q.isEmpty()) base
        else base.filter {
            it.card.front.lowercase().contains(q) ||
                it.card.back.lowercase().contains(q) ||
                (it.card.hint?.lowercase()?.contains(q) == true) ||
                it.labelName.lowercase().contains(q)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("search_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                title = {
                    Text(
                        text = stringResource(R.string.search_cards),
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            )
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
                    .widthIn(max = 640.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(stringResource(R.string.search_placeholder)) },
                    leadingIcon = {
                        Icon(Icons.Outlined.Search, contentDescription = null)
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(
                                onClick = { query = "" },
                                modifier = Modifier.testTag("search_clear_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.clear_search_cd)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp)
                        .testTag("search_input")
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    FilterChip(
                        selected = filter == SearchFilter.ALL,
                        onClick = { filter = SearchFilter.ALL },
                        label = { Text(stringResource(R.string.filter_all)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.testTag("filter_all_chip")
                    )
                    FilterChip(
                        selected = filter == SearchFilter.FAVORITES,
                        onClick = { filter = SearchFilter.FAVORITES },
                        label = { Text(stringResource(R.string.filter_favorites)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.testTag("filter_favorites_chip")
                    )
                    FilterChip(
                        selected = filter == SearchFilter.DIFFICULT,
                        onClick = { filter = SearchFilter.DIFFICULT },
                        label = { Text(stringResource(R.string.filter_difficult)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.testTag("filter_difficult_chip")
                    )
                }

                // Quick study button when browsing Favorites or Difficult
                if (filter == SearchFilter.FAVORITES && filtered.isNotEmpty() && query.isBlank()) {
                    Button(
                        onClick = onStudyFavorites,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 4.dp)
                            .height(48.dp)
                            .testTag("study_favorites_button")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.study_favorites))
                    }
                } else if (filter == SearchFilter.DIFFICULT && filtered.isNotEmpty() && query.isBlank()) {
                    Button(
                        onClick = onStudyDifficult,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 4.dp)
                            .height(48.dp)
                            .testTag("study_difficult_button")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.study_difficult))
                    }
                }

                if (filtered.isEmpty()) {
                    val (emptyTitle, emptyBody) = when {
                        query.isNotBlank() -> stringResource(R.string.no_search_results_title) to
                            stringResource(R.string.no_search_results_body)
                        filter == SearchFilter.FAVORITES -> stringResource(R.string.no_favorites_title) to
                            stringResource(R.string.no_favorites_body)
                        filter == SearchFilter.DIFFICULT -> stringResource(R.string.no_difficult_title) to
                            stringResource(R.string.no_difficult_body)
                        else -> stringResource(R.string.no_search_results_title) to
                            stringResource(R.string.no_search_results_body)
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = emptyTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = emptyBody,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = 20.dp,
                            end = 20.dp,
                            top = 8.dp,
                            bottom = 32.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(
                            items = filtered,
                            key = { it.card.id }
                        ) { item ->
                            SearchResultCard(
                                item = item,
                                showMultiAnswers = advancedFlashcardsEnabled && item.card.isMultiAnswer,
                                onToggleFavorite = { onToggleFavorite(item.card) },
                                onEdit = { cardToEdit = item.card }
                            )
                        }
                    }
                }
            }
        }
    }

    cardToEdit?.let { card ->
        CardEditorDialog(
            title = stringResource(R.string.edit_card),
            confirmLabel = stringResource(R.string.save),
            initialFront = card.front,
            initialBack = card.back,
            initialAnswers = card.answerList,
            initialHint = card.hint.orEmpty(),
            showHintField = hintsEnabled,
            advancedModeEnabled = advancedFlashcardsEnabled,
            onDismiss = { cardToEdit = null },
            onConfirm = { front, back, hint, answers ->
                onUpdateCard(card, front, back, hint, answers)
                cardToEdit = null
            }
        )
    }
}

@Composable
private fun SearchResultCard(
    item: FlashcardWithLabel,
    showMultiAnswers: Boolean,
    onToggleFavorite: () -> Unit,
    onEdit: () -> Unit
) {
    val studyColors = LocalStudyColors.current
    val card = item.card

    EditorialCard(
        cornerRadius = 20.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("search_card_${card.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 4.dp, top = 12.dp, bottom = 14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    val labelColor = LabelStyleUi.resolveColor(item.labelColorKey)
                    val labelIcon = LabelStyleUi.resolveIcon(item.labelIconKey)
                    Surface(
                        shape = CircleShape,
                        color = labelColor.copy(alpha = 0.14f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Icon(
                                imageVector = labelIcon,
                                contentDescription = null,
                                tint = labelColor,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = item.labelName,
                                style = MaterialTheme.typography.labelSmall,
                                color = labelColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = card.front,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = if (showMultiAnswers) {
                            card.answerList.mapIndexed { idx, ans -> "${idx + 1}. $ans" }.joinToString("\n")
                        } else {
                            card.back
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (!card.hint.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lightbulb,
                                contentDescription = "Has hint",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = card.hint,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("search_favorite_${card.id}")
                ) {
                    Icon(
                        imageVector = if (card.isFavorite) {
                            Icons.Rounded.Star
                        } else {
                            Icons.Outlined.StarOutline
                        },
                        contentDescription = stringResource(R.string.toggle_favorite_cd),
                        tint = if (card.isFavorite) {
                            studyColors.bookmark
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.testTag("search_edit_${card.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = stringResource(R.string.edit_card_cd),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CardStatusBadge(status = card.cardStatus)
                if (card.lapseCount > 0) {
                    Text(
                        text = if (card.lapseCount == 1) {
                            stringResource(R.string.missed_count_one)
                        } else {
                            stringResource(R.string.missed_count_many, card.lapseCount)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = studyColors.again
                    )
                }
            }
        }
    }
}
