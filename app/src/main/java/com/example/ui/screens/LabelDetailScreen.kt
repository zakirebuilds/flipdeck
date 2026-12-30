package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LibraryAdd
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Flashcard
import com.example.data.Folder
import com.example.data.Label
import com.example.ui.components.CardEditorDialog
import com.example.ui.components.CardStatusBadge
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.EditorialCard
import com.example.ui.components.FolderNameDialog
import com.example.ui.components.LabelEditorDialog
import com.example.ui.components.formatLastReviewed
import com.example.ui.theme.LabelStyleUi
import com.example.ui.theme.LocalStudyColors

/**
 * Detail screen for a single styled label supporting arbitrarily nested folders,
 * breadcrumb navigation, recursive folder study, and flashcard CRUD.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LabelDetailScreen(
    label: Label?,
    folders: List<Folder>,
    cards: List<Flashcard>,
    onBack: () -> Unit,
    onStudy: (Label) -> Unit,
    onStudyFolder: (Folder) -> Unit,
    onOpenProgress: (Long) -> Unit,
    onUpdateLabel: (Label, String, String, String) -> Unit,
    onDeleteLabel: (Label) -> Unit,
    onCreateFolder: (parentFolderId: Long?, name: String) -> Unit,
    onRenameFolder: (Folder, String) -> Unit,
    onDeleteFolder: (Folder) -> Unit,
    onAddCard: (front: String, back: String, hint: String?, answers: List<String>, folderId: Long?) -> Unit,
    onUpdateCard: (card: Flashcard, front: String, back: String, hint: String?, answers: List<String>?) -> Unit,
    onDeleteCard: (Flashcard) -> Unit,
    onToggleFavorite: (Flashcard) -> Unit,
    hintsEnabled: Boolean = true,
    advancedFlashcardsEnabled: Boolean = false
) {
    var currentFolderId by remember(label?.id) { mutableStateOf<Long?>(null) }
    val folderById = remember(folders) { folders.associateBy { it.id } }

    // If the currently viewed folder was deleted, return to root safely.
    LaunchedEffect(currentFolderId, folderById) {
        if (currentFolderId != null && !folderById.containsKey(currentFolderId)) {
            currentFolderId = null
        }
    }

    val currentFolder = currentFolderId?.let { folderById[it] }

    val navigateUp: () -> Unit = {
        if (currentFolder != null) {
            currentFolderId = currentFolder.parentFolderId
        } else {
            onBack()
        }
    }

    BackHandler(onBack = navigateUp)

    val breadcrumbs = remember(currentFolderId, folderById) {
        val trail = mutableListOf<Folder>()
        val visited = mutableSetOf<Long>()
        var cursor = currentFolderId?.let { folderById[it] }
        while (cursor != null && visited.add(cursor.id)) {
            trail.add(cursor)
            cursor = cursor.parentFolderId?.let { folderById[it] }
        }
        trail.reversed()
    }

    val childFolders = remember(folders, currentFolderId) {
        folders
            .filter { it.parentFolderId == currentFolderId }
            .sortedBy { it.name.lowercase() }
    }

    val directCards = remember(cards, currentFolderId) {
        cards.filter { it.folderId == currentFolderId }
    }

    val childrenByParent = remember(folders) {
        folders.groupBy { it.parentFolderId }
    }

    val directCardCountByFolder = remember(cards) {
        cards.mapNotNull { it.folderId }.groupingBy { it }.eachCount()
    }

    val recursiveFolderStats = remember(folders, cards, childrenByParent, directCardCountByFolder) {
        val statsMap = mutableMapOf<Long, Pair<Int, Int>>() // folderId -> (descendantFolders, totalCards)
        fun compute(folderId: Long): Pair<Int, Int> {
            statsMap[folderId]?.let { return it }
            val kids = childrenByParent[folderId].orEmpty()
            var subfolderCount = kids.size
            var totalCards = directCardCountByFolder[folderId] ?: 0
            kids.forEach { kid ->
                val (sub, subCards) = compute(kid.id)
                subfolderCount += sub
                totalCards += subCards
            }
            val result = subfolderCount to totalCards
            statsMap[folderId] = result
            return result
        }
        folders.forEach { compute(it.id) }
        statsMap
    }

    val currentScopeCardCount = remember(currentFolderId, cards.size, recursiveFolderStats) {
        if (currentFolderId == null) cards.size
        else recursiveFolderStats[currentFolderId]?.second ?: 0
    }

    val labelColor = LabelStyleUi.resolveColor(label?.colorKey)
    val labelIcon = LabelStyleUi.resolveIcon(label?.iconKey)

    var showAddCardDialog by remember { mutableStateOf(false) }
    var cardToEdit by remember { mutableStateOf<Flashcard?>(null) }
    var cardToDelete by remember { mutableStateOf<Flashcard?>(null) }
    var showEditLabelDialog by remember { mutableStateOf(false) }
    var showDeleteLabelDialog by remember { mutableStateOf(false) }
    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var folderToRename by remember { mutableStateOf<Folder?>(null) }
    var folderToDelete by remember { mutableStateOf<Folder?>(null) }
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
                        onClick = navigateUp,
                        modifier = Modifier.testTag("label_detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (label != null) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(labelColor.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = labelIcon,
                                    contentDescription = null,
                                    tint = labelColor,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = currentFolder?.name ?: label?.name ?: "",
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (label != null) {
                                val cardSummary = when (currentScopeCardCount) {
                                    0 -> stringResource(R.string.card_count_zero)
                                    1 -> stringResource(R.string.card_count_one)
                                    else -> stringResource(R.string.card_count_many, currentScopeCardCount)
                                }
                                val folderSuffix = when (childFolders.size) {
                                    0 -> ""
                                    1 -> " · 1 folder"
                                    else -> " · ${childFolders.size} folders"
                                }
                                Text(
                                    text = "$cardSummary$folderSuffix",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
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
                                    text = { Text("New folder") },
                                    leadingIcon = {
                                        Icon(Icons.Outlined.CreateNewFolder, contentDescription = null)
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        showCreateFolderDialog = true
                                    },
                                    modifier = Modifier.testTag("detail_new_folder_item")
                                )
                                DropdownMenuItem(
                                    text = { Text("Edit name, color & icon") },
                                    leadingIcon = {
                                        Icon(Icons.Outlined.Edit, contentDescription = null)
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        showEditLabelDialog = true
                                    },
                                    modifier = Modifier.testTag("detail_edit_label_item")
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
            if (label != null && (childFolders.isNotEmpty() || directCards.isNotEmpty())) {
                ExtendedFloatingActionButton(
                    onClick = { showAddCardDialog = true },
                    containerColor = labelColor,
                    contentColor = Color.White,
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
                    .widthIn(max = 680.dp)
            ) {
                if (label == null) {
                    MissingLabelView(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                } else {
                    // Breadcrumb navigation when inside nested folders
                    if (breadcrumbs.isNotEmpty()) {
                        BreadcrumbBar(
                            rootLabelName = label.name,
                            accentColor = labelColor,
                            breadcrumbs = breadcrumbs,
                            onSelectRoot = { currentFolderId = null },
                            onSelectFolder = { currentFolderId = it.id }
                        )
                    }

                    // Primary actions: Study current scope + New folder
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                if (currentFolder != null) {
                                    onStudyFolder(currentFolder)
                                } else {
                                    onStudy(label)
                                }
                            },
                            enabled = currentScopeCardCount > 0,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = labelColor,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(vertical = 13.dp, horizontal = 16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("study_label_primary_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (currentFolder != null) "Study folder" else stringResource(R.string.study_label),
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        OutlinedButton(
                            onClick = { showCreateFolderDialog = true },
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, labelColor.copy(alpha = 0.45f)),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("create_folder_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CreateNewFolder,
                                contentDescription = null,
                                tint = labelColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "New folder",
                                color = labelColor,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1
                            )
                        }
                    }

                    if (childFolders.isEmpty() && directCards.isEmpty()) {
                        EmptyFolderOrLabelView(
                            isInsideFolder = currentFolder != null,
                            folderName = currentFolder?.name,
                            accentColor = labelColor,
                            onAddFirstCard = { showAddCardDialog = true },
                            onCreateFolder = { showCreateFolderDialog = true },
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
                            if (childFolders.isNotEmpty()) {
                                item(key = "folders_header") {
                                    Text(
                                        text = if (currentFolder == null) "Folders" else "Subfolders",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                                    )
                                }
                                items(
                                    items = childFolders,
                                    key = { "folder_${it.id}" }
                                ) { folder ->
                                    val (subCount, cardCount) = recursiveFolderStats[folder.id] ?: (0 to 0)
                                    FolderListItem(
                                        folder = folder,
                                        accentColor = labelColor,
                                        subfolderCount = subCount,
                                        totalCardCount = cardCount,
                                        onOpen = { currentFolderId = folder.id },
                                        onStudy = { onStudyFolder(folder) },
                                        onRename = { folderToRename = folder },
                                        onDelete = { folderToDelete = folder }
                                    )
                                }
                            }

                            if (directCards.isNotEmpty()) {
                                item(key = "cards_header") {
                                    Text(
                                        text = if (childFolders.isNotEmpty()) "Flashcards here" else "Flashcards",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(
                                            start = 4.dp,
                                            top = if (childFolders.isNotEmpty()) 8.dp else 4.dp
                                        )
                                    )
                                }
                                items(
                                    items = directCards,
                                    key = { "card_${it.id}" }
                                ) { card ->
                                    FlashcardListItem(
                                        card = card,
                                        accentColor = labelColor,
                                        showMultiAnswers = advancedFlashcardsEnabled && card.isMultiAnswer,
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
        }
    }

    if (showAddCardDialog) {
        CardEditorDialog(
            title = if (currentFolder != null) {
                "Add card in ${currentFolder.name}"
            } else {
                stringResource(R.string.add_card)
            },
            confirmLabel = stringResource(R.string.save),
            showHintField = hintsEnabled,
            advancedModeEnabled = advancedFlashcardsEnabled,
            onDismiss = { showAddCardDialog = false },
            onConfirm = { front, back, hint, answers ->
                onAddCard(front, back, hint, answers.orEmpty(), currentFolderId)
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

    if (showCreateFolderDialog && label != null) {
        FolderNameDialog(
            title = if (currentFolder != null) "New subfolder" else "New folder",
            confirmLabel = "Create",
            parentFolderName = currentFolder?.name ?: label.name,
            onDismiss = { showCreateFolderDialog = false },
            onConfirm = { folderName ->
                onCreateFolder(currentFolderId, folderName)
                showCreateFolderDialog = false
            }
        )
    }

    folderToRename?.let { folder ->
        FolderNameDialog(
            title = "Rename folder",
            confirmLabel = stringResource(R.string.save),
            initialName = folder.name,
            onDismiss = { folderToRename = null },
            onConfirm = { newName ->
                onRenameFolder(folder, newName)
                folderToRename = null
            }
        )
    }

    folderToDelete?.let { folder ->
        val (subCount, cardCount) = recursiveFolderStats[folder.id] ?: (0 to 0)
        val details = buildString {
            append("This removes \"${folder.name}\"")
            if (subCount > 0) append(", $subCount nested subfolder${if (subCount == 1) "" else "s"}")
            if (cardCount > 0) append(", and $cardCount flashcard${if (cardCount == 1) "" else "s"}")
            append(".")
        }
        ConfirmActionDialog(
            title = "Delete folder?",
            message = details,
            confirmText = stringResource(R.string.delete),
            onDismiss = { folderToDelete = null },
            onConfirm = {
                if (currentFolderId == folder.id) {
                    currentFolderId = folder.parentFolderId
                }
                onDeleteFolder(folder)
                folderToDelete = null
            }
        )
    }

    if (showEditLabelDialog && label != null) {
        LabelEditorDialog(
            title = "Edit label",
            confirmLabel = stringResource(R.string.save),
            initialName = label.name,
            initialColorKey = label.colorKey,
            initialIconKey = label.iconKey,
            onDismiss = { showEditLabelDialog = false },
            onConfirm = { newName, colorKey, iconKey ->
                onUpdateLabel(label, newName, colorKey, iconKey)
                showEditLabelDialog = false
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
private fun BreadcrumbBar(
    rootLabelName: String,
    accentColor: Color,
    breadcrumbs: List<Folder>,
    onSelectRoot: () -> Unit,
    onSelectFolder: (Folder) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            onClick = onSelectRoot,
            shape = RoundedCornerShape(10.dp),
            color = accentColor.copy(alpha = 0.12f),
            modifier = Modifier.testTag("breadcrumb_root")
        ) {
            Text(
                text = rootLabelName,
                style = MaterialTheme.typography.labelMedium,
                color = accentColor,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
        breadcrumbs.forEachIndexed { index, folder ->
            val isLast = index == breadcrumbs.lastIndex
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Surface(
                onClick = { if (!isLast) onSelectFolder(folder) },
                enabled = !isLast,
                shape = RoundedCornerShape(10.dp),
                color = if (isLast) MaterialTheme.colorScheme.surfaceContainerHigh
                else Color.Transparent,
                modifier = Modifier.testTag("breadcrumb_folder_${folder.id}")
            ) {
                Text(
                    text = folder.name,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (isLast) FontWeight.SemiBold else FontWeight.Normal
                    ),
                    color = if (isLast) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun FolderListItem(
    folder: Folder,
    accentColor: Color,
    subfolderCount: Int,
    totalCardCount: Int,
    onOpen: () -> Unit,
    onStudy: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    val meta = buildString {
        if (subfolderCount > 0) {
            append("$subfolderCount subfolder${if (subfolderCount == 1) "" else "s"} · ")
        }
        append("$totalCardCount card${if (totalCardCount == 1) "" else "s"}")
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.18f)),
        onClick = onOpen,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("folder_item_${folder.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Folder,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = folder.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = meta,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.testTag("folder_menu_${folder.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = "Folder options for ${folder.name}"
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    if (totalCardCount > 0) {
                        DropdownMenuItem(
                            text = { Text("Study folder") },
                            leadingIcon = {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            },
                            onClick = {
                                menuExpanded = false
                                onStudy()
                            },
                            modifier = Modifier.testTag("study_folder_item_${folder.id}")
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("Rename folder") },
                        leadingIcon = {
                            Icon(Icons.Outlined.Edit, contentDescription = null)
                        },
                        onClick = {
                            menuExpanded = false
                            onRename()
                        },
                        modifier = Modifier.testTag("rename_folder_item_${folder.id}")
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Delete folder",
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
                        modifier = Modifier.testTag("delete_folder_item_${folder.id}")
                    )
                }
            }
        }
    }
}

@Composable
private fun FlashcardListItem(
    card: Flashcard,
    accentColor: Color,
    showMultiAnswers: Boolean,
    onToggleFavorite: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val studyColors = LocalStudyColors.current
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
        cornerRadius = 16.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(accentColor.copy(alpha = 0.72f))
            )
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 4.dp, top = 12.dp, bottom = 12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.card_front_tag),
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.card_back_tag),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (showMultiAnswers) {
                        Text(
                            text = stringResource(R.string.answer_count_many, card.answerList.size),
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                if (showMultiAnswers) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        card.answerList.forEachIndexed { idx, answer ->
                            Text(
                                text = "${idx + 1}. $answer",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    Text(
                        text = card.back,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (!card.hint.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lightbulb,
                            contentDescription = "Has hint",
                            tint = accentColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Hint: ${card.hint}",
                            style = MaterialTheme.typography.bodySmall,
                            color = accentColor,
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
                        color = if (card.isDue()) accentColor
                        else MaterialTheme.colorScheme.onSurfaceVariant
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
private fun EmptyFolderOrLabelView(
    isInsideFolder: Boolean,
    folderName: String?,
    accentColor: Color,
    onAddFirstCard: () -> Unit,
    onCreateFolder: () -> Unit,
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
                    color = accentColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(22.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isInsideFolder) Icons.Rounded.Folder else Icons.Outlined.LibraryAdd,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(38.dp)
            )
        }
        Spacer(modifier = Modifier.height(22.dp))
        Text(
            text = if (isInsideFolder) "${folderName ?: "This folder"} is empty"
            else stringResource(R.string.empty_cards_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (isInsideFolder) "Add flashcards here or create nested subfolders to organize further."
            else "Add flashcards directly or organize topics into folders and nested subfolders.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onAddFirstCard,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("add_first_card_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.add_first_card))
            }
            OutlinedButton(
                onClick = onCreateFolder,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("empty_create_folder_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.CreateNewFolder,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Folder", color = accentColor)
            }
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
