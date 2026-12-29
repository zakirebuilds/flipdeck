package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
    initialHint: String = "",
    showHintField: Boolean = true,
    onDismiss: () -> Unit,
    onConfirm: (front: String, back: String, hint: String?) -> Unit
) {
    var front by remember { mutableStateOf(initialFront) }
    var back by remember { mutableStateOf(initialBack) }
    var hint by remember { mutableStateOf(initialHint) }
    var showError by remember { mutableStateOf(false) }

    val submit = {
        val trimmedFront = front.trim()
        val trimmedBack = back.trim()
        val trimmedHint = hint.trim().takeIf { it.isNotEmpty() }
        if (trimmedFront.isEmpty() || trimmedBack.isEmpty()) {
            showError = true
        } else {
            onConfirm(trimmedFront, trimmedBack, trimmedHint)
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
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = front,
                    onValueChange = {
                        front = it
                        if (showError && it.isNotBlank() && back.isNotBlank()) showError = false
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
