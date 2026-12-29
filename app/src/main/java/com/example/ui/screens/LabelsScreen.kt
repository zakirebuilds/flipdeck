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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.DeckPerformance
import com.example.data.Label
import com.example.data.LabelWithStats
import com.example.data.OverallProgressStats
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.EditorialCard
import com.example.ui.components.LabelNameDialog
import com.example.ui.components.MasteryProgressBar
import com.example.ui.theme.LocalStudyColors

private enum class DeckSort(val label: String) {
    RECENT("Recent"),
    DUE("Most due"),
    NAME("A–Z"),
    MASTERY("Mastery")
}

/**
 * Upgraded Decks management screen (preserving all existing Label CRUD, search,
 * import, and analytics navigation callbacks).
 */
@Composable
fun LabelsScreen(
    labels: List<LabelWithStats>,
    overall: OverallProgressStats,
    deckPerformances: List<DeckPerformance>,
    onOpenLabel: (Long) -> Unit,
    onOpenLabelProgress: (Long) -> Unit,
    onStudyLabel: (Label) -> Unit,
    onOpenSearch: (SearchFilter) -> Unit,
    onCreateLabel: (String) -> Unit,
    onRenameLabel: (Label, String) -> Unit,
    onDeleteLabel: (Label) -> Unit,
    onImportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var labelToRename by remember { mutableStateOf<Label?>(null) }
    var labelToDelete by remember { mutableStateOf<Label?>(null) }
    var sortMode by remember { mutableStateOf(DeckSort.RECENT) }

    val perfByDeck = remember(deckPerformances) { deckPerformances.associateBy { it.labelId } }
    val sortedLabels = remember(labels, sortMode) {
        when (sortMode) {
            DeckSort.RECENT -> labels.sortedByDescending { it.lastReviewedAt ?: it.label.createdAt }
            DeckSort.DUE -> labels.sortedByDescending { it.dueCount }
            DeckSort.NAME -> labels.sortedBy { it.label.name.lowercase() }
            DeckSort.MASTERY -> labels.sortedByDescending {
                if (it.cardCount > 0) (it.knownCount * 100) / it.cardCount else -1
            }
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            if (labels.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = { showCreateDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(18.dp),
                    icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                    text = { Text("New deck") },
                    modifier = Modifier.testTag("create_label_fab")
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
                    .widthIn(max = 720.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, end = 8.dp, top = 16.dp, bottom = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Library",
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = if (labels.isEmpty()) {
                                    "Organize flashcards into focused decks"
                                } else {
                                    "${labels.size} deck${if (labels.size == 1) "" else "s"} · ${overall.totalCards} cards · ${overall.dueTodayCount} due"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { onOpenSearch(SearchFilter.ALL) },
                            modifier = Modifier.testTag("header_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = stringResource(R.string.search_cards),
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        IconButton(
                            onClick = onImportClick,
                            modifier = Modifier.testTag("header_import_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FileUpload,
                                contentDescription = stringResource(R.string.import_json),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    if (labels.size > 1) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(end = 16.dp)
                        ) {
                            DeckSort.entries.forEach { option ->
                                FilterChip(
                                    selected = sortMode == option,
                                    onClick = { sortMode = option },
                                    label = { Text(option.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                )
                            }
                        }
                    }
                }

                if (labels.isEmpty()) {
                    EmptyLabelsView(
                        onCreateFirstLabel = { showCreateDialog = true },
                        onImportClick = onImportClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = 20.dp,
                            end = 20.dp,
                            top = 8.dp,
                            bottom = 104.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(
                            items = sortedLabels,
                            key = { it.label.id }
                        ) { item ->
                            DeckCard(
                                stats = item,
                                accuracyPercent = perfByDeck[item.label.id]?.accuracyPercent,
                                onClick = { onOpenLabel(item.label.id) },
                                onViewProgress = { onOpenLabelProgress(item.label.id) },
                                onStudy = { onStudyLabel(item.label) },
                                onRename = { labelToRename = item.label },
                                onDelete = { labelToDelete = item.label }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        LabelNameDialog(
            title = "New deck",
            confirmLabel = stringResource(R.string.create),
            onDismiss = { showCreateDialog = false },
            onConfirm = { name ->
                onCreateLabel(name)
                showCreateDialog = false
            }
        )
    }

    labelToRename?.let { label ->
        LabelNameDialog(
            title = "Rename deck",
            confirmLabel = stringResource(R.string.save),
            initialName = label.name,
            onDismiss = { labelToRename = null },
            onConfirm = { newName ->
                onRenameLabel(label, newName)
                labelToRename = null
            }
        )
    }

    labelToDelete?.let { label ->
        ConfirmActionDialog(
            title = stringResource(R.string.delete_label_title, label.name),
            message = stringResource(R.string.delete_label_message),
            confirmText = stringResource(R.string.delete),
            onDismiss = { labelToDelete = null },
            onConfirm = {
                onDeleteLabel(label)
                labelToDelete = null
            }
        )
    }
}

@Composable
private fun DeckCard(
    stats: LabelWithStats,
    accuracyPercent: Int?,
    onClick: () -> Unit,
    onViewProgress: () -> Unit,
    onStudy: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit
) {
    val studyColors = LocalStudyColors.current
    var menuExpanded by remember { mutableStateOf(false) }

    val cardCountText = when (stats.cardCount) {
        0 -> stringResource(R.string.card_count_zero)
        1 -> stringResource(R.string.card_count_one)
        else -> stringResource(R.string.card_count_many, stats.cardCount)
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        if (stats.cardCount > 0) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .matchParentSize()
                    .padding(horizontal = 10.dp)
                    .offset(y = 6.dp),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {}
        }

        EditorialCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("label_card_${stats.label.id}"),
            cornerRadius = 22.dp,
            shadowElevation = 1.dp,
            onClick = onClick
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 6.dp, top = 16.dp, bottom = 16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    stats.cardCount == 0 -> MaterialTheme.colorScheme.outline
                                    stats.knownCount == stats.cardCount -> studyColors.knew
                                    stats.dueCount > 0 -> MaterialTheme.colorScheme.primary
                                    else -> studyColors.bookmark
                                }
                            )
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stats.label.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Box {
                        IconButton(
                            onClick = { menuExpanded = true },
                            modifier = Modifier.testTag("label_menu_${stats.label.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = stringResource(
                                    R.string.more_options,
                                    stats.label.name
                                ),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Deck analytics") },
                                leadingIcon = {
                                    Icon(Icons.Outlined.BarChart, contentDescription = null)
                                },
                                onClick = {
                                    menuExpanded = false
                                    onViewProgress()
                                },
                                modifier = Modifier.testTag("label_progress_item_${stats.label.id}")
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.rename)) },
                                leadingIcon = {
                                    Icon(Icons.Outlined.Edit, contentDescription = null)
                                },
                                onClick = {
                                    menuExpanded = false
                                    onRename()
                                },
                                modifier = Modifier.testTag("label_rename_item_${stats.label.id}")
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = stringResource(R.string.delete),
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
                                    onDelete()
                                },
                                modifier = Modifier.testTag("label_delete_item_${stats.label.id}")
                            )
                        }
                    }
                }

                if (stats.cardCount > 0) {
                    Spacer(modifier = Modifier.height(10.dp))
                    MasteryProgressBar(
                        knownCount = stats.knownCount,
                        learningCount = stats.learningCount,
                        newCount = stats.newCount,
                        height = 6.dp,
                        modifier = Modifier.padding(end = 14.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (stats.dueCount > 0) "$cardCountText · ${stats.dueCount} due" else cardCountText,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (stats.cardCount > 0) {
                            val percent = (stats.knownCount * 100) / stats.cardCount
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "$percent% mastered",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = studyColors.knew
                                )
                                accuracyPercent?.let { acc ->
                                    Text(
                                        text = "· $acc% recall",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                    if (stats.cardCount > 0) {
                        Button(
                            onClick = onStudy,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.testTag("study_label_button_${stats.label.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.study))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyLabelsView(
    onCreateFirstLabel: () -> Unit,
    onImportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_empty_decks_1798553345551)
    } else {
        null
    }

    Column(
        modifier = modifier.padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AsyncImage(
            model = R.drawable.img_empty_decks_1798553345551,
            contentDescription = "Minimal stack of index cards",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth(0.76f)
                .aspectRatio(4f / 3f)
                .clip(RoundedCornerShape(24.dp))
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Create your first deck",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Tap Create first deck below to name your topic, then open it to add your first flashcard with a front question and back answer. You can also import a JSON backup.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(22.dp))
        Button(
            onClick = onCreateFirstLabel,
            shape = RoundedCornerShape(16.dp),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("create_first_label_button")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Create first deck")
        }
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(
            onClick = onImportClick,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("empty_import_json_button")
        ) {
            Icon(Icons.Outlined.FileUpload, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Import JSON backup", maxLines = 1)
        }
    }
}
