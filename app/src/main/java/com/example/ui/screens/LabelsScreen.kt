package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DeckPerformance
import com.example.data.Label
import com.example.data.LabelWithStats
import com.example.data.OverallProgressStats
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.LabelEditorDialog
import com.example.ui.components.MasteryProgressBar
import com.example.ui.components.SpineDeckCard
import com.example.ui.theme.LabelStyleUi
import com.example.ui.theme.LocalSurfaceStyle
import com.example.ui.theme.SurfaceStyle

private enum class DeckSort(val label: String) {
    RECENT("Recent"),
    DUE("Most due"),
    NAME("A–Z"),
    MASTERY("Mastery")
}

/**
 * Decks (Labels) library presented as tactile spine-bound subject cards with
 * search, sort pills, import, and per-label folder/card navigation.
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
    onCreateLabel: (name: String, colorKey: String, iconKey: String) -> Unit,
    onUpdateLabel: (label: Label, name: String, colorKey: String, iconKey: String) -> Unit,
    onDeleteLabel: (Label) -> Unit,
    onImportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var labelToEdit by remember { mutableStateOf<Label?>(null) }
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
        containerColor = if (LocalSurfaceStyle.current == SurfaceStyle.GLASS) Color.Transparent else MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            if (labels.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = { showCreateDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(14.dp),
                    icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                    text = { Text("New label") },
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
                        .padding(start = 24.dp, end = 8.dp, top = 16.dp, bottom = 10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "LIBRARY",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = stringResource(R.string.nav_labels),
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (labels.isEmpty()) {
                                    "Create your first label with a color and icon"
                                } else {
                                    "${labels.size} label${if (labels.size == 1) "" else "s"} · ${overall.totalCards} cards · ${overall.dueTodayCount} due"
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
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }

                    if (labels.size > 1) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .horizontalScroll(rememberScrollState())
                                .padding(end = 16.dp)
                        ) {
                            DeckSort.entries.forEach { option ->
                                val selected = sortMode == option
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (selected) MaterialTheme.colorScheme.onBackground
                                    else MaterialTheme.colorScheme.surfaceContainerLow,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { sortMode = option }
                                ) {
                                    Text(
                                        text = option.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) MaterialTheme.colorScheme.background
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
                                    )
                                }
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
                            top = 4.dp,
                            bottom = 104.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(sortedLabels, key = { it.label.id }) { item ->
                            DeckSpineListItem(
                                stats = item,
                                accuracyPercent = perfByDeck[item.label.id]?.accuracyPercent,
                                onClick = { onOpenLabel(item.label.id) },
                                onViewProgress = { onOpenLabelProgress(item.label.id) },
                                onStudy = { onStudyLabel(item.label) },
                                onEdit = { labelToEdit = item.label },
                                onDelete = { labelToDelete = item.label }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        LabelEditorDialog(
            title = if (labels.isEmpty()) "Create your first label" else "Create label",
            confirmLabel = stringResource(R.string.create),
            onDismiss = { showCreateDialog = false },
            onConfirm = { name, colorKey, iconKey ->
                onCreateLabel(name, colorKey, iconKey)
                showCreateDialog = false
            }
        )
    }

    labelToEdit?.let { label ->
        LabelEditorDialog(
            title = "Edit label",
            confirmLabel = stringResource(R.string.save),
            initialName = label.name,
            initialColorKey = label.colorKey,
            initialIconKey = label.iconKey,
            onDismiss = { labelToEdit = null },
            onConfirm = { name, colorKey, iconKey ->
                onUpdateLabel(label, name, colorKey, iconKey)
                labelToEdit = null
            }
        )
    }

    labelToDelete?.let { label ->
        ConfirmActionDialog(
            title = stringResource(R.string.delete_label_title, label.name),
            message = "This will delete this label, all of its folders, and all flashcards inside it.",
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
private fun DeckSpineListItem(
    stats: LabelWithStats,
    accuracyPercent: Int?,
    onClick: () -> Unit,
    onViewProgress: () -> Unit,
    onStudy: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val labelColor = LabelStyleUi.resolveColor(stats.label.colorKey)
    val labelIcon = LabelStyleUi.resolveIcon(stats.label.iconKey)

    val cardCountText = when (stats.cardCount) {
        0 -> stringResource(R.string.card_count_zero)
        1 -> stringResource(R.string.card_count_one)
        else -> stringResource(R.string.card_count_many, stats.cardCount)
    }

    SpineDeckCard(
        spineColor = labelColor,
        spineWidth = 6.dp,
        cornerRadius = 16.dp,
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("label_card_${stats.label.id}")
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 14.dp, end = 4.dp, top = 14.dp, bottom = 14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(labelColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = labelIcon,
                        contentDescription = null,
                        tint = labelColor,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stats.label.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    val meta = buildString {
                        if (stats.folderCount > 0) {
                            append("${stats.folderCount} folder${if (stats.folderCount == 1) "" else "s"} · ")
                        }
                        append(cardCountText)
                        if (stats.cardCount > 0) {
                            val percent = (stats.knownCount * 100) / stats.cardCount
                            append(" · $percent% mastered")
                        }
                        accuracyPercent?.let { append(" · $it% recall") }
                    }
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (stats.cardCount > 0) {
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = labelColor.copy(alpha = 0.14f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(9.dp))
                            .clickable(onClick = onStudy)
                            .testTag("study_label_button_${stats.label.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = stringResource(R.string.study),
                                tint = labelColor,
                                modifier = Modifier.size(16.dp)
                            )
                            if (stats.dueCount > 0) {
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = "${stats.dueCount}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = labelColor
                                )
                            }
                        }
                    }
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
                            text = { Text(stringResource(R.string.view_progress)) },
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
                            text = { Text("Edit name, color & icon") },
                            leadingIcon = {
                                Icon(Icons.Outlined.Edit, contentDescription = null)
                            },
                            onClick = {
                                menuExpanded = false
                                onEdit()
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
                    height = 4.dp,
                    modifier = Modifier.padding(end = 14.dp)
                )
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
    Column(
        modifier = modifier.padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(R.drawable.img_empty_decks_1798553345551),
            contentDescription = "Stack of index cards",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth(0.72f)
                .aspectRatio(4f / 3f)
                .clip(RoundedCornerShape(16.dp))
        )
        Spacer(modifier = Modifier.height(22.dp))
        Text(
            text = "Create your first label",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Pick a color and study icon for each subject, then organize cards inside nested folders.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(22.dp))
        Button(
            onClick = onCreateFirstLabel,
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("create_first_label_button")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Create label")
        }
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(
            onClick = onImportClick,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("empty_import_json_button")
        ) {
            Icon(Icons.Outlined.FileUpload, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.import_json), maxLines = 1)
        }
    }
}
