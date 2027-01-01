package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Colorize
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.LabelStyleDefaults
import com.example.ui.theme.LabelStyleUi

/**
 * Dialog for creating or editing a Label (deck) with name, preset color swatches,
 * a custom color picker, and a searchable categorized picker of icons.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LabelEditorDialog(
    title: String,
    confirmLabel: String,
    initialName: String = "",
    initialColorKey: String = LabelStyleDefaults.DEFAULT_COLOR_KEY,
    initialIconKey: String = LabelStyleDefaults.DEFAULT_ICON_KEY,
    onDismiss: () -> Unit,
    onConfirm: (name: String, colorKey: String, iconKey: String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var selectedColorKey by remember { mutableStateOf(LabelStyleDefaults.normalizeColorKey(initialColorKey)) }
    var selectedIconKey by remember { mutableStateOf(LabelStyleDefaults.normalizeIconKey(initialIconKey)) }
    var selectedCategory by remember { mutableStateOf("All") }
    var iconQuery by remember { mutableStateOf("") }
    var showColorPicker by remember { mutableStateOf(false) }

    val previewColor = LabelStyleUi.resolveColor(selectedColorKey)
    val previewIconTint = LabelStyleUi.contrastIconTint(previewColor)
    val previewIcon = LabelStyleUi.resolveIcon(selectedIconKey)
    val isCustomColor = LabelStyleDefaults.isCustomColorKey(selectedColorKey)

    val categories = remember { listOf("All") + LabelStyleDefaults.ICON_CATEGORIES }
    val visibleIcons = remember(selectedCategory, iconQuery) {
        val trimmedQuery = iconQuery.trim().lowercase()
        LabelStyleDefaults.ICONS.filter { option ->
            val matchesCategory = selectedCategory == "All" || option.category == selectedCategory
            val matchesQuery = trimmedQuery.isEmpty() ||
                option.displayName.lowercase().contains(trimmedQuery) ||
                option.category.lowercase().contains(trimmedQuery) ||
                option.key.lowercase().contains(trimmedQuery)
            matchesCategory && matchesQuery
        }
    }

    val colorPickerRing = remember {
        Brush.sweepGradient(
            listOf(
                Color(0xFFFF5F6D),
                Color(0xFFFFC371),
                Color(0xFF34D399),
                Color(0xFF38BDF8),
                Color(0xFF818CF8),
                Color(0xFFF472B6),
                Color(0xFFFF5F6D)
            )
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 500.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Live preview header
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = previewColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, previewColor.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(previewColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = previewIcon,
                                contentDescription = null,
                                tint = previewIconTint,
                                modifier = Modifier.size(23.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = name.trim().ifEmpty { "Label preview" },
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${LabelStyleDefaults.colorOption(selectedColorKey).displayName} · ${LabelStyleDefaults.iconOption(selectedIconKey).displayName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Label name") },
                    placeholder = { Text("e.g. History, Biology, Japanese") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("label_name_input")
                )

                // Color presets + custom color picker
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Color",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (isCustomColor) {
                            Surface(
                                shape = CircleShape,
                                color = previewColor.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = selectedColorKey,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        LabelStyleDefaults.COLORS.forEach { option ->
                            val swatchColor = LabelStyleUi.resolveColor(option.key)
                            val isSelected = selectedColorKey == option.key
                            val checkTint = LabelStyleUi.contrastIconTint(swatchColor)
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable(
                                        role = Role.RadioButton,
                                        onClick = { selectedColorKey = option.key }
                                    )
                                    .semantics { contentDescription = "${option.displayName} color" }
                                    .testTag("label_color_${option.key}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(swatchColor)
                                        .then(
                                            if (isSelected) {
                                                Modifier.border(
                                                    width = 2.5.dp,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    shape = CircleShape
                                                )
                                            } else {
                                                Modifier
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = checkTint,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Custom color picker trigger
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(
                                    role = Role.Button,
                                    onClick = { showColorPicker = true }
                                )
                                .semantics {
                                    contentDescription = if (isCustomColor) {
                                        "Edit custom color $selectedColorKey"
                                    } else {
                                        "Open custom color picker"
                                    }
                                }
                                .testTag("label_color_custom_picker"),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (isCustomColor) previewColor else MaterialTheme.colorScheme.surfaceContainerHighest)
                                    .border(
                                        width = if (isCustomColor) 2.5.dp else 2.dp,
                                        brush = if (isCustomColor) {
                                            Brush.linearGradient(
                                                listOf(
                                                    MaterialTheme.colorScheme.onSurface,
                                                    MaterialTheme.colorScheme.onSurface
                                                )
                                            )
                                        } else {
                                            colorPickerRing
                                        },
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isCustomColor) Icons.Rounded.Check else Icons.Rounded.Colorize,
                                    contentDescription = null,
                                    tint = if (isCustomColor) previewIconTint else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                }

                // Required Icon Picker with Search & Categories
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Icon (required)",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${visibleIcons.size} icons",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    OutlinedTextField(
                        value = iconQuery,
                        onValueChange = { iconQuery = it },
                        placeholder = { Text("Search icons...") },
                        singleLine = true,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        trailingIcon = if (iconQuery.isNotEmpty()) {
                            {
                                IconButton(onClick = { iconQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear icon search",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        } else {
                            null
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("label_icon_search_input")
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.forEach { category ->
                            FilterChip(
                                selected = selectedCategory == category,
                                onClick = { selectedCategory = category },
                                label = { Text(category) },
                                modifier = Modifier.testTag(
                                    "label_icon_category_${category.lowercase().replace(" ", "_").replace("&", "and")}"
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    if (visibleIcons.isEmpty()) {
                        Text(
                            text = "No icons match \"$iconQuery\".",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            visibleIcons.forEach { option ->
                                val isSelected = selectedIconKey == option.key
                                val vector = LabelStyleUi.resolveIcon(option.key)
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) previewColor.copy(alpha = 0.2f)
                                    else MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.6f),
                                    border = if (isSelected) BorderStroke(1.5.dp, previewColor) else null,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable(
                                            role = Role.RadioButton,
                                            onClick = { selectedIconKey = option.key }
                                        )
                                        .semantics { contentDescription = "${option.displayName} icon" }
                                        .testTag("label_icon_${option.key}")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = vector,
                                            contentDescription = null,
                                            tint = if (isSelected) previewColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val safeIcon = LabelStyleDefaults.normalizeIconKey(selectedIconKey)
                    val safeColor = LabelStyleDefaults.normalizeColorKey(selectedColorKey)
                    onConfirm(name.trim(), safeColor, safeIcon)
                },
                enabled = name.trim().isNotEmpty() && selectedIconKey.isNotBlank(),
                modifier = Modifier.testTag("label_editor_confirm_button")
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("label_editor_cancel_button")
            ) {
                Text("Cancel")
            }
        }
    )

    if (showColorPicker) {
        CustomColorPickerDialog(
            initialColor = previewColor,
            previewIconKey = selectedIconKey,
            previewName = name,
            onDismiss = { showColorPicker = false },
            onConfirm = { hex ->
                selectedColorKey = hex
                showColorPicker = false
            }
        )
    }
}

/**
 * Dialog for creating or renaming a folder inside a label (or inside another folder).
 */
@Composable
fun FolderNameDialog(
    title: String,
    confirmLabel: String,
    initialName: String = "",
    parentFolderName: String? = null,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.CreateNewFolder,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!parentFolderName.isNullOrBlank()) {
                    Text(
                        text = "Inside: $parentFolderName",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Folder name") },
                    placeholder = { Text("e.g. Chapter 1, World War II") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("folder_name_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name.trim()) },
                enabled = name.trim().isNotEmpty(),
                modifier = Modifier.testTag("folder_dialog_confirm_button")
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("folder_dialog_cancel_button")
            ) {
                Text("Cancel")
            }
        }
    )
}
