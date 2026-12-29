package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LibraryAdd
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.example.data.Flashcard
import com.example.data.Label
import com.example.ui.components.CardEditorDialog
import com.example.ui.components.CardStatusBadge
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.EditorialCard
import com.example.ui.components.LabelNameDialog
import com.example.ui.components.formatLastReviewed

/**
 * Detail screen for a single label showing its flashcards, progress badges, and CRUD actions.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LabelDetailScreen(
    label: Label?,
    cards: List<Flashcard>,
    onBack: () -> Unit,
    onStudy: (Label) -> Unit,
    onOpenProgress: (Long) -> Unit,
    onRenameLabel: (Label, String) -> Unit,
    onDeleteLabel: (Label) -> Unit,
    onAddCard: (front: String, back: String, hint: String?) -> Unit,
    onUpdateCard: (card: Flashcard, front: String, back: String, hint: String?) -> Unit,
    onDeleteCard: (Flashcard) -> Unit,
    onToggleFavorite: (Flashcard) -> Unit,
    hintsEnabled: Boolean = true
) {
    BackHandler(onBack = onBack)

    var showAddCardDialog by remember { mutableStateOf(false) }
    var cardToEdit by remember { mutableStateOf<Flashcard?>(null) }
    var cardToDelete by remember { mutableStateOf<Flashcard?>(null) }
    var showRenameLabelDialog by remember { mutableStateOf(false) }
    var showDeleteLabelDialog by remember { mutableStateOf(false) }
    var menuExpanded by remember { mutableStateOf(false) }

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
                        modifier = Modifier.testTag("label_detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                title = {
                    Column {
                        Text(
                            text = label?.name ?: "",
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (label != null) {
                            Text(
                                text = when (cards.size) {
                                    0 -> stringResource(R.string.card_count_zero)
                                    1 -> stringResource(R.string.card_count_one)
                                    else -> stringResource(R.string.card_count_many, cards.size)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    if (label != null) {
                        IconButton(
                            onClick = { onOpenProgress(label.id) },
                            modifier = Modifier.testTag("label_detail_progress_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.BarChart,
                                contentDescription = stringResource(R.string.view_progress)
                            )
                        }
                        Box {
                            IconButton(
                                onClick = { menuExpanded = true },
                                modifier = Modifier.testTag("label_detail_menu_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MoreVert,
                                    contentDescription = stringResource(
                                        R.string.more_options,
                                        label.name
                                    )
                                )
                            }
                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.rename_label)) },
                                    leadingIcon = {
                                        Icon(Icons.Outlined.Edit, contentDescription = null)
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        showRenameLabelDialog = true
                                    },
                                    modifier = Modifier.testTag("detail_rename_label_item")
                                )
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = stringResource(R.string.delete_label),
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Outlined.Delete,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        showDeleteLabelDialog = true
                                    },
                                    modifier = Modifier.testTag("detail_delete_label_item")
                                )
                            }
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (label != null && cards.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = { showAddCardDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(18.dp),
                    icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                    text = { Text(stringResource(R.string.add_card)) },
                    modifier = Modifier.testTag("add_card_fab")
                )
            }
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
                if (label == null) {
                    MissingLabelView(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                } else if (cards.isEmpty()) {
                    EmptyCardsView(
                        onAddFirstCard = { showAddCardDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                } else {
                    Button(
                        onClick = { onStudy(label) },
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(vertical = 15.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                            .testTag("study_label_primary_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.study_label),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = 20.dp,
                            end = 20.dp,
                            top = 4.dp,
                            bottom = 104.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(
                            items = cards,
                            key = { it.id }
                        ) { card ->
                            FlashcardListItem(
                                card = card,
                                onToggleFavorite = { onToggleFavorite(card) },
                                onEdit = { cardToEdit = card },
                                onDelete = { cardToDelete = card }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddCardDialog) {
        CardEditorDialog(
            title = stringResource(R.string.add_card),
            confirmLabel = stringResource(R.string.save),
            showHintField = hintsEnabled,
            onDismiss = { showAddCardDialog = false },
            onConfirm = { front, back, hint ->
                onAddCard(front, back, hint)
                showAddCardDialog = false
            }
        )
    }

    cardToEdit?.let { card ->
        CardEditorDialog(
            title = stringResource(R.string.edit_card),
            confirmLabel = stringResource(R.string.save),
            initialFront = card.front,
            initialBack = card.back,
            initialHint = card.hint.orEmpty(),
            showHintField = hintsEnabled,
            onDismiss = { cardToEdit = null },
            onConfirm = { front, back, hint ->
                onUpdateCard(card, front, back, hint)
                cardToEdit = null
            }
        )
    }

    cardToDelete?.let { card ->
        ConfirmActionDialog(
            title = stringResource(R.string.delete_card_title),
            message = stringResource(R.string.delete_card_message),
            confirmText = stringResource(R.string.delete),
            onDismiss = { cardToDelete = null },
            onConfirm = {
                onDeleteCard(card)
                cardToDelete = null
            }
        )
    }

    if (showRenameLabelDialog && label != null) {
        LabelNameDialog(
            title = stringResource(R.string.rename_label),
            confirmLabel = stringResource(R.string.save),
            initialName = label.name,
            onDismiss = { showRenameLabelDialog = false },
            onConfirm = { newName ->
                onRenameLabel(label, newName)
                showRenameLabelDialog = false
            }
        )
    }

    if (showDeleteLabelDialog && label != null) {
        ConfirmActionDialog(
            title = stringResource(R.string.delete_label_title, label.name),
            message = stringResource(R.string.delete_label_message),
            confirmText = stringResource(R.string.delete),
            onDismiss = { showDeleteLabelDialog = false },
            onConfirm = {
                showDeleteLabelDialog = false
                onDeleteLabel(label)
                onBack()
            }
        )
    }
}

@Composable
private fun FlashcardListItem(
    card: Flashcard,
    onToggleFavorite: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val studyColors = com.example.ui.theme.LocalStudyColors.current
    val reviewText = if (card.reviewCount == 1) {
        stringResource(R.string.card_reviews_one)
    } else {
        stringResource(R.string.card_reviews_many, card.reviewCount)
    }
    val dueText = if (card.isDue()) {
        stringResource(R.string.next_review_due)
    } else {
        val remainingDays = ((card.nextReviewAt - System.currentTimeMillis()) /
            com.example.data.SpacedRepetition.DAY_MS).toInt().coerceAtLeast(1)
        stringResource(
            R.string.next_review_in,
            com.example.data.SpacedRepetition.formatShortInterval(remainingDays)
        )
    }

    EditorialCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_item_${card.id}"),
        cornerRadius = 20.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 4.dp, top = 14.dp, bottom = 12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.card_front_tag),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = card.front,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("favorite_card_${card.id}")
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
                    modifier = Modifier.testTag("edit_card_${card.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = stringResource(R.string.edit_card_cd),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_card_${card.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = stringResource(R.string.delete_card_cd),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier.padding(horizontal = 18.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp)
            ) {
                Text(
                    text = stringResource(R.string.card_back_tag),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = card.back,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!card.hint.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lightbulb,
                            contentDescription = "Has hint",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Hint: ${card.hint}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CardStatusBadge(status = card.cardStatus)
                    Text(
                        text = dueText,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (card.isDue()) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                    Text(
                        text = reviewText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (card.lastReviewedAt != null) {
                        Text(
                            text = formatLastReviewed(card.lastReviewedAt),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyCardsView(
    onAddFirstCard: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .background(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(22.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.LibraryAdd,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(38.dp)
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.empty_cards_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.empty_cards_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onAddFirstCard,
            shape = RoundedCornerShape(16.dp),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
            modifier = Modifier.testTag("add_first_card_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.add_first_card))
        }
    }
}

@Composable
private fun MissingLabelView(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.label_missing_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.label_missing_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
