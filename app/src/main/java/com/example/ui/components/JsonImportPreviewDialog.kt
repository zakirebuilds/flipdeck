package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.BackupCard
import com.example.data.BackupFolder
import com.example.data.DuplicateImportMode
import com.example.ui.ImportPreviewState
import com.example.ui.ImportTargetMode
import com.example.ui.theme.LabelStyleUi
import com.example.ui.theme.LocalStudyColors

private enum class TargetChoice {
    MATCH_FILE,
    EXISTING_DECK,
    NEW_DECK
}

/**
 * Local JSON import preview dialog. Displays parsed deck/card/hint counts,
 * warnings for unknown/unsupported keys (never silently discarded), target deck choice,
 * duplicate detection counts, and a scrollable preview of cards before saving.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JsonImportPreviewDialog(
    preview: ImportPreviewState,
    onDismiss: () -> Unit,
    onConfirmImport: (ImportTargetMode, DuplicateImportMode) -> Unit
) {
    val studyColors = LocalStudyColors.current
    var targetChoice by remember { mutableStateOf(TargetChoice.MATCH_FILE) }
    var selectedExistingId by remember {
        mutableStateOf(preview.existingLabels.firstOrNull()?.id ?: -1L)
    }
    var newDeckName by remember {
        mutableStateOf(preview.payload.labels.firstOrNull()?.name ?: "Imported deck")
    }
    var duplicateMode by remember { mutableStateOf(DuplicateImportMode.SKIP) }

    val effectiveTarget: ImportTargetMode = when (targetChoice) {
        TargetChoice.MATCH_FILE -> ImportTargetMode.MatchFromFile
        TargetChoice.EXISTING_DECK -> {
            if (selectedExistingId > 0L) ImportTargetMode.ExistingDeck(selectedExistingId)
            else ImportTargetMode.MatchFromFile
        }
        TargetChoice.NEW_DECK -> ImportTargetMode.SingleNewDeck(
            newDeckName.trim().ifEmpty { "Imported deck" }
        )
    }

    val duplicateCount = remember(preview, effectiveTarget) {
        preview.countDuplicates(effectiveTarget)
    }
    val cardsToImport = if (duplicateMode == DuplicateImportMode.SKIP) {
        (preview.totalCards - duplicateCount).coerceAtLeast(0)
    } else {
        preview.totalCards
    }
    val canConfirm = cardsToImport > 0 &&
        (targetChoice != TargetChoice.NEW_DECK || newDeckName.isNotBlank()) &&
        (targetChoice != TargetChoice.EXISTING_DECK || selectedExistingId > 0L)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            tonalElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .heightIn(max = 720.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 8.dp, top = 14.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Preview import",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = preview.fileName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("import_preview_close_button")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close preview")
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Scrollable body
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Summary metrics strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PreviewStatPill(
                            value = preview.payload.labels.size.toString(),
                            label = if (preview.payload.labels.size == 1) "Deck" else "Decks",
                            modifier = Modifier.weight(1f)
                        )
                        PreviewStatPill(
                            value = preview.totalFolders.toString(),
                            label = if (preview.totalFolders == 1) "Folder" else "Folders",
                            modifier = Modifier.weight(1f)
                        )
                        PreviewStatPill(
                            value = preview.totalCards.toString(),
                            label = if (preview.totalCards == 1) "Card" else "Cards",
                            modifier = Modifier.weight(1f)
                        )
                        PreviewStatPill(
                            value = duplicateCount.toString(),
                            label = "Dupes",
                            highlight = duplicateCount > 0,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (preview.cardsWithHints > 0 || preview.multiAnswerCardsCount > 0 || preview.payload.settings != null) {
                        val extras = buildList {
                            if (preview.cardsWithHints > 0) add("${preview.cardsWithHints} with hints")
                            if (preview.multiAnswerCardsCount > 0) add("${preview.multiAnswerCardsCount} multi-answer")
                            if (preview.payload.settings != null) add("Includes app settings")
                        }.joinToString(" · ")
                        Text(
                            text = extras,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }

                    // Warnings for unknown / unsupported keys (never silently discarded)
                    if (preview.payload.warnings.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = studyColors.bookmarkContainer.copy(alpha = 0.7f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.WarningAmber,
                                        contentDescription = null,
                                        tint = studyColors.bookmark,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "${preview.payload.warnings.size} unsupported field warning(s)",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = studyColors.onBookmarkContainer
                                    )
                                }
                                preview.payload.warnings.take(5).forEach { w ->
                                    Text(
                                        text = "• $w",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = studyColors.onBookmarkContainer.copy(alpha = 0.9f)
                                    )
                                }
                                if (preview.payload.warnings.size > 5) {
                                    Text(
                                        text = "• And ${preview.payload.warnings.size - 5} more warning(s).",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = studyColors.onBookmarkContainer.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        }
                    }

                    // Destination choice
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Where should cards be saved?",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        TargetOptionRow(
                            selected = targetChoice == TargetChoice.MATCH_FILE,
                            title = "Use deck names from JSON file",
                            subtitle = "Matches existing decks by name or creates new ones",
                            onClick = { targetChoice = TargetChoice.MATCH_FILE }
                        )
                        if (preview.existingLabels.isNotEmpty()) {
                            TargetOptionRow(
                                selected = targetChoice == TargetChoice.EXISTING_DECK,
                                title = "Add all into an existing deck",
                                subtitle = "Combine every card from this file into one deck",
                                onClick = { targetChoice = TargetChoice.EXISTING_DECK }
                            )
                            if (targetChoice == TargetChoice.EXISTING_DECK) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(start = 12.dp)
                                ) {
                                    preview.existingLabels.forEach { label ->
                                        FilterChip(
                                            selected = selectedExistingId == label.id,
                                            onClick = { selectedExistingId = label.id },
                                            label = { Text(label.name, maxLines = 1) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        )
                                    }
                                }
                            }
                        }
                        TargetOptionRow(
                            selected = targetChoice == TargetChoice.NEW_DECK,
                            title = "Create one new deck",
                            subtitle = "Put every card in this file into a brand-new deck",
                            onClick = { targetChoice = TargetChoice.NEW_DECK }
                        )
                        if (targetChoice == TargetChoice.NEW_DECK) {
                            OutlinedTextField(
                                value = newDeckName,
                                onValueChange = { newDeckName = it },
                                label = { Text("New deck name") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp)
                                    .testTag("import_new_deck_name_input")
                            )
                        }
                    }

                    // Duplicate handling
                    if (duplicateCount > 0) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "$duplicateCount duplicate card(s) detected",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            TargetOptionRow(
                                selected = duplicateMode == DuplicateImportMode.SKIP,
                                title = "Skip duplicates (recommended)",
                                subtitle = "Imports only the $cardsToImport unique card(s)",
                                onClick = { duplicateMode = DuplicateImportMode.SKIP }
                            )
                            TargetOptionRow(
                                selected = duplicateMode == DuplicateImportMode.IMPORT_ANYWAY,
                                title = "Import duplicates anyway",
                                subtitle = "Saves all ${preview.totalCards} cards including matching fronts",
                                onClick = { duplicateMode = DuplicateImportMode.IMPORT_ANYWAY }
                            )
                        }
                    }

                    // Card preview list
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Cards preview",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        val flatCards = remember(preview) {
                            fun collectFromFolder(
                                path: String,
                                colorKey: String?,
                                iconKey: String?,
                                folder: BackupFolder
                            ): List<PreviewCardRow> {
                                val here = "$path / ${folder.name}"
                                val direct = folder.cards.map { PreviewCardRow(here, colorKey, iconKey, it) }
                                val nested = folder.folders.flatMap {
                                    collectFromFolder(here, colorKey, iconKey, it)
                                }
                                return direct + nested
                            }
                            preview.payload.labels.flatMap { lbl ->
                                val direct = lbl.cards.map { PreviewCardRow(lbl.name, lbl.color, lbl.icon, it) }
                                val nested = lbl.folders.flatMap {
                                    collectFromFolder(lbl.name, lbl.color, lbl.icon, it)
                                }
                                direct + nested
                            }
                        }
                        flatCards.take(12).forEach { entry ->
                            val card = entry.card
                            val badgeColor = LabelStyleUi.resolveColor(entry.colorKey)
                            val badgeIcon = LabelStyleUi.resolveIcon(entry.iconKey)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = badgeColor.copy(alpha = 0.14f)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        ) {
                                            Icon(
                                                imageVector = badgeIcon,
                                                contentDescription = null,
                                                tint = badgeColor,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = entry.pathLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = badgeColor,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Text(
                                        text = card.front,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (card.answers.size > 1) {
                                            card.answers.mapIndexed { idx, ans -> "${idx + 1}. $ans" }.joinToString("\n")
                                        } else {
                                            card.back
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = if (card.answers.size > 1) 4 else 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (card.answers.size > 1) {
                                        Text(
                                            text = "${card.answers.size} answers",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    if (!card.hint.isNullOrBlank()) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Lightbulb,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = "Hint: ${card.hint}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        if (flatCards.size > 12) {
                            Text(
                                text = "Showing first 12 of ${flatCards.size} cards.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Footer buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("import_preview_cancel_button")
                    ) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Button(
                        onClick = { onConfirmImport(effectiveTarget, duplicateMode) },
                        enabled = canConfirm,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("import_preview_confirm_button")
                    ) {
                        Text(
                            if (cardsToImport == 1) "Import 1 card"
                            else "Import $cardsToImport cards"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewStatPill(
    value: String,
    label: String,
    highlight: Boolean = false,
    modifier: Modifier = Modifier
) {
    val studyColors = LocalStudyColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (highlight) studyColors.bookmarkContainer
                else MaterialTheme.colorScheme.surfaceContainerLow
            )
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum"
            ),
            color = if (highlight) studyColors.onBookmarkContainer
            else MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (highlight) studyColors.onBookmarkContainer.copy(alpha = 0.85f)
            else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TargetOptionRow(
    selected: Boolean,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 4.dp)
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Spacer(modifier = Modifier.width(6.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private data class PreviewCardRow(
    val pathLabel: String,
    val colorKey: String?,
    val iconKey: String?,
    val card: BackupCard
)
