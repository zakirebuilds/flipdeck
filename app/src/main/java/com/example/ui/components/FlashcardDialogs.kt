package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.R

/**
 * Dialog used for both creating a new label and renaming an existing label.
 */
@Composable
fun LabelNameDialog(
    title: String,
    confirmLabel: String,
    initialName: String = "",
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var showError by remember { mutableStateOf(false) }

    val submit = {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            showError = true
        } else {
            onConfirm(trimmed)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    if (showError && it.isNotBlank()) showError = false
                },
                label = { Text(stringResource(R.string.label_name_label)) },
                placeholder = { Text(stringResource(R.string.label_name_placeholder)) },
                singleLine = true,
                isError = showError,
                supportingText = if (showError) {
                    { Text(stringResource(R.string.label_name_error)) }
                } else {
                    null
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { submit() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("label_name_input")
            )
        },
        confirmButton = {
            Button(
                onClick = submit,
                modifier = Modifier.testTag("label_dialog_confirm_button")
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("label_dialog_cancel_button")
            ) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

/**
 * Dialog used for both adding a new flashcard and editing an existing card,
 * including an optional hint hidden behind "Show Hint" during study.
 */
@Composable
fun CardEditorDialog(
    title: String,
    confirmLabel: String,
    initialFront: String = "",
    initialBack: String = "",
    initialAnswers: List<String> = emptyList(),
    initialHint: String = "",
    showHintField: Boolean = true,
    advancedModeEnabled: Boolean = false,
    onDismiss: () -> Unit,
    onConfirm: (front: String, back: String, hint: String?, answers: List<String>?) -> Unit
) {
    val preserveMultiAnswerReadOnly = !advancedModeEnabled && initialAnswers.size > 1
    var front by remember { mutableStateOf(initialFront) }
    var back by remember { mutableStateOf(initialBack) }
    val answers = remember {
        mutableStateListOf<String>().apply {
            val seed = when {
                initialAnswers.isNotEmpty() -> initialAnswers
                initialBack.isNotEmpty() -> listOf(initialBack)
                else -> listOf("")
            }
            addAll(seed)
        }
    }
    var hint by remember { mutableStateOf(initialHint) }
    var showError by remember { mutableStateOf(false) }

    val submit = {
        val trimmedFront = front.trim()
        val trimmedHint = hint.trim().takeIf { it.isNotEmpty() }
        when {
            preserveMultiAnswerReadOnly -> {
                if (trimmedFront.isEmpty()) {
                    showError = true
                } else {
                    onConfirm(trimmedFront, initialBack, trimmedHint, null)
                }
            }
            advancedModeEnabled -> {
                val cleanedAnswers = answers.map { it.trim() }.filter { it.isNotEmpty() }
                if (trimmedFront.isEmpty() || cleanedAnswers.isEmpty()) {
                    showError = true
                } else {
                    val joinedBack = if (cleanedAnswers.size > 1) {
                        cleanedAnswers.joinToString("\n")
                    } else {
                        cleanedAnswers.first()
                    }
                    onConfirm(trimmedFront, joinedBack, trimmedHint, cleanedAnswers)
                }
            }
            else -> {
                val trimmedBack = back.trim()
                if (trimmedFront.isEmpty() || trimmedBack.isEmpty()) {
                    showError = true
                } else {
                    onConfirm(trimmedFront, trimmedBack, trimmedHint, listOf(trimmedBack))
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = front,
                    onValueChange = {
                        front = it
                        if (showError && it.isNotBlank()) {
                            val hasValidBack = when {
                                preserveMultiAnswerReadOnly -> true
                                advancedModeEnabled -> answers.any { a -> a.isNotBlank() }
                                else -> back.isNotBlank()
                            }
                            if (hasValidBack) showError = false
                        }
                    },
                    label = { Text(stringResource(R.string.front_label)) },
                    placeholder = { Text(stringResource(R.string.front_placeholder)) },
                    minLines = 2,
                    maxLines = 4,
                    isError = showError && front.isBlank(),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_front_input")
                )

                if (preserveMultiAnswerReadOnly) {
                    OutlinedTextField(
                        value = initialAnswers.mapIndexed { idx, ans -> "${idx + 1}. $ans" }.joinToString("\n"),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.answers_section_label)) },
                        supportingText = { Text(stringResource(R.string.answers_preserved_note)) },
                        minLines = 2,
                        maxLines = 6,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("card_answers_preserved_field")
                    )
                } else if (advancedModeEnabled) {
                    val hasAnyAnswer = answers.any { it.isNotBlank() }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.answers_section_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        answers.forEachIndexed { index, value ->
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                OutlinedTextField(
                                    value = value,
                                    onValueChange = { updated ->
                                        answers[index] = updated
                                        if (showError && front.isNotBlank() && updated.isNotBlank()) {
                                            showError = false
                                        }
                                    },
                                    label = {
                                        Text(stringResource(R.string.answer_field_label, index + 1))
                                    },
                                    placeholder = { Text(stringResource(R.string.back_placeholder)) },
                                    minLines = 1,
                                    maxLines = 4,
                                    isError = showError && !hasAnyAnswer && index == 0,
                                    keyboardOptions = KeyboardOptions(
                                        capitalization = KeyboardCapitalization.Sentences,
                                        imeAction = if (index == answers.lastIndex && !showHintField) {
                                            ImeAction.Done
                                        } else {
                                            ImeAction.Next
                                        }
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag(
                                            if (index == 0) "card_back_input"
                                            else "card_answer_input_$index"
                                        )
                                )
                                if (answers.size > 1) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.End,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        IconButton(
                                            onClick = {
                                                if (index > 0) {
                                                    val current = answers[index]
                                                    answers[index] = answers[index - 1]
                                                    answers[index - 1] = current
                                                }
                                            },
                                            enabled = index > 0,
                                            modifier = Modifier.testTag("move_answer_up_$index")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.ArrowUpward,
                                                contentDescription = stringResource(
                                                    R.string.move_answer_up_cd,
                                                    index + 1
                                                ),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                if (index < answers.lastIndex) {
                                                    val current = answers[index]
                                                    answers[index] = answers[index + 1]
                                                    answers[index + 1] = current
                                                }
                                            },
                                            enabled = index < answers.lastIndex,
                                            modifier = Modifier.testTag("move_answer_down_$index")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.ArrowDownward,
                                                contentDescription = stringResource(
                                                    R.string.move_answer_down_cd,
                                                    index + 1
                                                ),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { answers.removeAt(index) },
                                            modifier = Modifier.testTag("remove_answer_$index")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Delete,
                                                contentDescription = stringResource(
                                                    R.string.remove_answer_cd,
                                                    index + 1
                                                ),
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        if (showError && (front.isBlank() || !hasAnyAnswer)) {
                            Text(
                                text = stringResource(R.string.answers_required_error),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        TextButton(
                            onClick = { answers.add("") },
                            modifier = Modifier.testTag("add_answer_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.add_answer))
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = back,
                        onValueChange = {
                            back = it
                            if (showError && it.isNotBlank() && front.isNotBlank()) showError = false
                        },
                        label = { Text(stringResource(R.string.back_label)) },
                        placeholder = { Text(stringResource(R.string.back_placeholder)) },
                        minLines = 2,
                        maxLines = 4,
                        isError = showError && back.isBlank(),
                        supportingText = if (showError) {
                            { Text(stringResource(R.string.card_fields_error)) }
                        } else {
                            null
                        },
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = if (showHintField) ImeAction.Next else ImeAction.Done
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("card_back_input")
                    )
                }

                if (showHintField || initialHint.isNotBlank()) {
                    OutlinedTextField(
                        value = hint,
                        onValueChange = { hint = it },
                        label = { Text("Hint (optional)") },
                        placeholder = { Text("Subtle clue shown only if you tap Show Hint") },
                        minLines = 1,
                        maxLines = 3,
                        trailingIcon = {
                            if (hint.isNotEmpty()) {
                                TextButton(
                                    onClick = { hint = "" },
                                    modifier = Modifier.testTag("card_hint_clear_button")
                                ) {
                                    Text("Clear")
                                }
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Done
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("card_hint_input")
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = submit,
                modifier = Modifier.testTag("card_dialog_confirm_button")
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("card_dialog_cancel_button")
            ) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

/**
 * Confirmation dialog for destructive actions (delete label, card, reset progress, wipe data).
 */
@Composable
fun ConfirmActionDialog(
    title: String,
    message: String,
    confirmText: String,
    isDestructive: Boolean = true,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = if (isDestructive) {
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                } else {
                    ButtonDefaults.buttonColors()
                },
                modifier = Modifier.testTag("confirm_action_button")
            ) {
                Text(confirmText)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_action_button")
            ) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
