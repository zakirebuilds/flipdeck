package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.OfflinePin
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BackupJsonCodec
import com.example.data.JsonSchemaFieldDoc
import com.example.data.LabelStyleDefaults
import com.example.ui.components.EditorialCard
import com.example.ui.theme.LabelStyleUi
import com.example.ui.theme.LocalStudyColors

/**
 * Unified offline-first screen combining:
 * 1. External AI-Assisted Flashcard Creation (ready-to-copy prompt for ChatGPT, Claude, Gemini, etc.)
 * 2. Complete JSON Format & Import reference derived directly from [BackupJsonCodec].
 * Zero network calls, zero API keys.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun JsonGuideScreen(
    onBack: () -> Unit,
    onImportJsonClick: () -> Unit,
    onDownloadSampleJson: () -> Unit,
    onCopiedMessage: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current

    // Local prompt customization (pure string formatting, 100% offline)
    var topicHint by remember { mutableStateOf("") }
    var cardCountOption by remember { mutableStateOf("10–15") }
    var includeHintsInPrompt by remember { mutableStateOf(true) }
    var includeFoldersInPrompt by remember { mutableStateOf(true) }
    var includeAdvancedInPrompt by remember { mutableStateOf(true) }

    val generatedPrompt = remember(
        topicHint,
        cardCountOption,
        includeHintsInPrompt,
        includeFoldersInPrompt,
        includeAdvancedInPrompt
    ) {
        BackupJsonCodec.buildExternalAiPrompt(
            topicHint = topicHint,
            cardCountHint = cardCountOption,
            includeHints = includeHintsInPrompt,
            includeFolders = includeFoldersInPrompt,
            includeAdvancedAnswers = includeAdvancedInPrompt
        )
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
                        modifier = Modifier.testTag("json_guide_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                title = {
                    Text(
                        text = "External AI prompt",
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1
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
            LazyColumn(
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 8.dp,
                    bottom = 36.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 740.dp)
            ) {
                item {
                    OfflineWorkflowBanner()
                }

                item {
                    WorkflowStepsCard()
                }

                item {
                    EditorialCard(cornerRadius = 22.dp) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Customize prompt (optional)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            OutlinedTextField(
                                value = topicHint,
                                onValueChange = { topicHint = it },
                                label = { Text("Topic or subject (optional)") },
                                placeholder = { Text("e.g. Organic chemistry reactions") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("prompt_topic_input")
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Target card count",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf("5–8", "10–15", "20–30", "30–50").forEach { option ->
                                        FilterChip(
                                            selected = cardCountOption == option,
                                            onClick = { cardCountOption = option },
                                            label = { Text("$option cards") },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        )
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Ask AI to include hints",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Subtle clues hidden behind \"Show Hint\"",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = includeHintsInPrompt,
                                    onCheckedChange = { includeHintsInPrompt = it }
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Ask AI to organize into folders",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Supports nested folders inside folders",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = includeFoldersInPrompt,
                                    onCheckedChange = { includeFoldersInPrompt = it },
                                    modifier = Modifier.testTag("prompt_include_folders_switch")
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Ask AI to use multi-answer cards",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Uses \"answers\": [...] for multi-part questions",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = includeAdvancedInPrompt,
                                    onCheckedChange = { includeAdvancedInPrompt = it },
                                    modifier = Modifier.testTag("prompt_include_advanced_switch")
                                )
                            }
                        }
                    }
                }

                item {
                    CodeBlockCard(
                        title = "Ready-to-copy AI prompt",
                        subtitle = "Paste into ChatGPT, Claude, Gemini, or any external AI, then replace the placeholder with your notes.",
                        code = generatedPrompt,
                        primaryActionLabel = "Copy prompt",
                        primaryActionTag = "copy_ai_prompt_button",
                        onPrimaryAction = {
                            copyToClipboard(context, "FlipDeck AI Prompt", generatedPrompt)
                            onCopiedMessage("AI prompt copied. Paste it into your preferred AI tool.")
                        }
                    )
                }

                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 6.dp, end = 6.dp, top = 8.dp)
                    ) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        Text(
                            text = "JSON FORMAT REFERENCE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Schema fields, examples, and rules",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                item {
                    EditorialCard(cornerRadius = 22.dp) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "How FlipDeck JSON works",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "FlipDeck uses a simple UTF-8 JSON file (format version 1) to store one or more subject labels inside a top-level \"labels\" array. Each label can specify a \"color\" and study \"icon\", hold top-level \"cards\", and contain arbitrarily nested \"folders\" (folders inside folders). Every card requires \"front\" and either a \"back\" string or a non-empty \"answers\" array for advanced multi-answer cards.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                item {
                    CodeBlockCard(
                        title = "Complete valid example (multi-deck + hints)",
                        subtitle = "Format version 1 — save this directly as a .json file and import it into FlipDeck.",
                        code = BackupJsonCodec.SAMPLE_VALID_JSON,
                        primaryActionLabel = "Copy JSON example",
                        primaryActionTag = "copy_json_example_button",
                        onPrimaryAction = {
                            copyToClipboard(
                                context,
                                "FlipDeck JSON Example",
                                BackupJsonCodec.SAMPLE_VALID_JSON
                            )
                            onCopiedMessage("Sample JSON copied to clipboard.")
                        },
                        secondaryActionLabel = "Download sample .json",
                        secondaryActionTag = "download_sample_json_button",
                        onSecondaryAction = onDownloadSampleJson
                    )
                }

                item {
                    CodeBlockCard(
                        title = "Nested folders + label style example",
                        subtitle = "Put folders inside a label's \"folders\" array, and nest subfolders inside each folder's own \"folders\" array to any depth.",
                        code = BackupJsonCodec.SAMPLE_NESTED_FOLDERS_JSON,
                        primaryActionLabel = "Copy example",
                        primaryActionTag = "copy_nested_folders_json_button",
                        onPrimaryAction = {
                            copyToClipboard(
                                context,
                                "FlipDeck Nested Folders Example",
                                BackupJsonCodec.SAMPLE_NESTED_FOLDERS_JSON
                            )
                            onCopiedMessage("Nested folders JSON example copied.")
                        }
                    )
                }

                item {
                    LabelStyleReferenceCard()
                }

                item {
                    CodeBlockCard(
                        title = "Advanced multi-answer example",
                        subtitle = "Use \"answers\" instead of (or alongside) \"back\" to store ordered answers that reveal one by one when Advanced Flashcards is enabled.",
                        code = BackupJsonCodec.SAMPLE_ADVANCED_JSON,
                        primaryActionLabel = "Copy example",
                        primaryActionTag = "copy_advanced_json_example_button",
                        onPrimaryAction = {
                            copyToClipboard(
                                context,
                                "FlipDeck Advanced JSON Example",
                                BackupJsonCodec.SAMPLE_ADVANCED_JSON
                            )
                            onCopiedMessage("Multi-answer JSON example copied to clipboard.")
                        }
                    )
                }

                item {
                    Text(
                        text = "Field reference (exact schema)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(start = 6.dp, top = 4.dp)
                    )
                }

                item {
                    EditorialCard(cornerRadius = 22.dp) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            BackupJsonCodec.SCHEMA_FIELDS.forEachIndexed { idx, doc ->
                                if (idx > 0) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant,
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                }
                                SchemaFieldRow(doc)
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Formatting rules & optional hints",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(start = 6.dp, top = 4.dp)
                    )
                }

                item {
                    EditorialCard(cornerRadius = 22.dp) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RuleLine("Save as plain UTF-8 .json (no markdown ```json fences).")
                            RuleLine("Use straight double quotes (\") around keys and strings, with no trailing commas.")
                            RuleLine("Multiple labels go inside the \"labels\" array, each with \"name\", optional \"color\" and \"icon\", plus \"cards\" and/or \"folders\".")
                            RuleLine("Create folders inside folders by adding a child \"folders\" array inside any folder object (supports unlimited nesting).")
                            RuleLine("To add a hint, include \"hint\": \"Short clue\" on any card. Omit it or set null for no hint.")
                            RuleLine("For advanced multi-answer cards, provide \"answers\": [\"Answer 1\", \"Answer 2\"] with at least one non-empty string. All answers belong to one flashcard.")
                            RuleLine("Optional spaced-repetition fields default cleanly to a brand-new card when omitted.")
                            RuleLine("Unknown extra fields are never silently hidden — FlipDeck warns you during preview.")
                        }
                    }
                }

                item {
                    InvalidVsFixedCard()
                }

                item {
                    Text(
                        text = "Common mistakes to avoid",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(start = 6.dp, top = 4.dp)
                    )
                }

                items(BackupJsonCodec.COMMON_MISTAKES) { (mistake, fix) ->
                    EditorialCard(cornerRadius = 18.dp) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = mistake,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = fix,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                item {
                    ImportReadyCard(onImportJsonClick = onImportJsonClick)
                }
            }
        }
    }
}

@Composable
private fun OfflineWorkflowBanner() {
    val studyColors = LocalStudyColors.current
    EditorialCard(
        containerColor = studyColors.knewContainer.copy(alpha = 0.65f),
        cornerRadius = 20.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.OfflinePin,
                contentDescription = null,
                tint = studyColors.knew,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "FlipDeck stays 100% offline",
                    style = MaterialTheme.typography.titleSmall,
                    color = studyColors.onKnewContainer
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "FlipDeck never connects to ChatGPT, Claude, Gemini, or any cloud service. You use your chosen AI outside the app to generate a JSON file, then import it locally here.",
                    style = MaterialTheme.typography.bodySmall,
                    color = studyColors.onKnewContainer.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@Composable
private fun WorkflowStepsCard() {
    EditorialCard(cornerRadius = 22.dp) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "How it works (4 easy steps)",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            WorkflowStep("1", "Copy the ready-to-use prompt below.")
            WorkflowStep("2", "Paste it into ChatGPT, Claude, Gemini, or another AI along with your notes.")
            WorkflowStep("3", "Save the AI's raw JSON response as a .json file on your phone.")
            WorkflowStep("4", "Tap Import JSON file below to validate, preview, check duplicates, and save locally.")
        }
    }
}

@Composable
private fun WorkflowStep(number: String, text: String) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .weight(1f)
                .padding(top = 2.dp)
        )
    }
}

@Composable
private fun CodeBlockCard(
    title: String,
    subtitle: String,
    code: String,
    primaryActionLabel: String,
    primaryActionTag: String,
    onPrimaryAction: () -> Unit,
    secondaryActionLabel: String? = null,
    secondaryActionTag: String? = null,
    onSecondaryAction: (() -> Unit)? = null
) {
    EditorialCard(cornerRadius = 22.dp) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = code,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(14.dp)
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onPrimaryAction,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag(primaryActionTag)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(primaryActionLabel, maxLines = 1)
                }
                if (secondaryActionLabel != null && onSecondaryAction != null && secondaryActionTag != null) {
                    OutlinedButton(
                        onClick = onSecondaryAction,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag(secondaryActionTag)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FileDownload,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(secondaryActionLabel, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun SchemaFieldRow(doc: JsonSchemaFieldDoc) {
    val studyColors = LocalStudyColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = doc.path,
                style = MaterialTheme.typography.labelLarge.copy(fontFamily = FontFamily.Monospace),
                color = MaterialTheme.colorScheme.onSurface
            )
            Surface(
                shape = CircleShape,
                color = if (doc.required) studyColors.againContainer
                else MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Text(
                    text = if (doc.required) "Required" else "Optional",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (doc.required) studyColors.onAgainContainer
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
        Text(
            text = "Type: ${doc.type} · Default: ${doc.defaultValue}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = doc.description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun RuleLine(text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(16.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun InvalidVsFixedCard() {
    val studyColors = LocalStudyColors.current
    EditorialCard(cornerRadius = 22.dp) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Invalid example vs. fixed version",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    tint = studyColors.again,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Invalid: wrong version, \"decks\"/\"title\", missing \"back\", non-string \"hint\"",
                    style = MaterialTheme.typography.labelSmall,
                    color = studyColors.again
                )
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = studyColors.againContainer.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = BackupJsonCodec.SAMPLE_INVALID_JSON,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    ),
                    color = studyColors.onAgainContainer,
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(12.dp)
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = studyColors.knew,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Fixed: version 1, \"labels\"/\"name\", valid \"front\", \"back\", and string \"hint\"",
                    style = MaterialTheme.typography.labelSmall,
                    color = studyColors.knew
                )
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = studyColors.knewContainer.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = BackupJsonCodec.SAMPLE_FIXED_JSON,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    ),
                    color = studyColors.onKnewContainer,
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(12.dp)
                )
            }
        }
    }
}

@Composable
private fun ImportReadyCard(onImportJsonClick: () -> Unit) {
    EditorialCard(cornerRadius = 22.dp) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Ready to import your JSON file?",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "FlipDeck validates every field, flags any warnings or duplicates, and shows a full preview before anything is saved.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = onImportJsonClick,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("guide_import_json_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.FileUpload,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Select JSON file to import")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LabelStyleReferenceCard() {
    EditorialCard(cornerRadius = 22.dp) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Label color & study icon keys",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Use these exact keys in \"labels[].color\" and \"labels[].icon\" when prompting an offline AI. Unknown keys safely fall back to Teal and Reading with a preview warning.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Colors",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LabelStyleDefaults.COLORS.forEach { option ->
                    val swatch = LabelStyleUi.resolveColor(option.key)
                    Surface(
                        shape = CircleShape,
                        color = swatch.copy(alpha = 0.14f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(swatch)
                            )
                            Text(
                                text = option.key,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
            Text(
                text = "Popular study icons",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            val featuredIcons = remember {
                LabelStyleDefaults.ICONS.filter { it.category == "Study" || it.category == "STEM" }.take(20)
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                featuredIcons.forEach { option ->
                    val vector = LabelStyleUi.resolveIcon(option.key)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = vector,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = option.key,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
}
