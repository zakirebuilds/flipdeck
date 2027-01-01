package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.LabelStyleDefaults
import com.example.ui.theme.LabelStyleUi
import kotlin.math.abs

/**
 * Interactive HSV + Hex custom color picker dialog for deck labels.
 */
@Composable
fun CustomColorPickerDialog(
    initialColor: Color,
    previewIconKey: String,
    previewName: String,
    onDismiss: () -> Unit,
    onConfirm: (hexColor: String) -> Unit
) {
    val initialHsv = remember(initialColor) { rgbToHsv(initialColor) }
    var hue by remember { mutableFloatStateOf(initialHsv.first) }
    var saturation by remember { mutableFloatStateOf(initialHsv.second) }
    var value by remember { mutableFloatStateOf(initialHsv.third) }

    val selectedColor = remember(hue, saturation, value) {
        Color.hsv(
            hue = hue.coerceIn(0f, 360f),
            saturation = saturation.coerceIn(0f, 1f),
            value = value.coerceIn(0f, 1f)
        )
    }
    val selectedHex = remember(selectedColor) {
        LabelStyleDefaults.argbToHex(selectedColor.toArgb().toLong() and 0xFFFFFFFFL)
    }
    var hexInput by remember { mutableStateOf(selectedHex) }
    var hexError by remember { mutableStateOf(false) }

    fun syncHexFromHsv(h: Float, s: Float, v: Float) {
        val c = Color.hsv(h.coerceIn(0f, 360f), s.coerceIn(0f, 1f), v.coerceIn(0f, 1f))
        hexInput = LabelStyleDefaults.argbToHex(c.toArgb().toLong() and 0xFFFFFFFFL)
        hexError = false
    }

    val quickShades = remember(hue) {
        listOf(
            Color.hsv(hue, 0.28f, 0.96f),
            Color.hsv(hue, 0.50f, 0.92f),
            Color.hsv(hue, 0.72f, 0.86f),
            Color.hsv(hue, 0.82f, 0.72f),
            Color.hsv(hue, 0.86f, 0.54f),
            Color.hsv(hue, 0.75f, 0.36f)
        )
    }

    val previewIcon = LabelStyleUi.resolveIcon(previewIconKey)
    val iconTint = LabelStyleUi.contrastIconTint(selectedColor)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Custom color") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = selectedColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, selectedColor.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(selectedColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = previewIcon,
                                contentDescription = null,
                                tint = iconTint,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = previewName.trim().ifEmpty { "Deck preview" },
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                maxLines = 1
                            )
                            Text(
                                text = selectedHex,
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                SaturationValuePad(
                    hue = hue,
                    saturation = saturation,
                    value = value,
                    onChange = { s, v ->
                        saturation = s
                        value = v
                        syncHexFromHsv(hue, s, v)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .testTag("color_picker_sv_pad")
                )

                HueSliderBar(
                    hue = hue,
                    onChange = { newHue ->
                        hue = newHue
                        syncHexFromHsv(newHue, saturation, value)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("color_picker_hue_bar")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    quickShades.forEach { shade ->
                        val shadeHex = LabelStyleDefaults.argbToHex(shade.toArgb().toLong() and 0xFFFFFFFFL)
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(
                                    role = Role.Button,
                                    onClick = {
                                        val hsv = rgbToHsv(shade)
                                        hue = hsv.first
                                        saturation = hsv.second
                                        value = hsv.third
                                        hexInput = shadeHex
                                        hexError = false
                                    }
                                )
                                .semantics { contentDescription = "Shade $shadeHex" },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(shade)
                                    .border(
                                        width = if (shadeHex == selectedHex) 2.dp else 1.dp,
                                        color = if (shadeHex == selectedHex) {
                                            MaterialTheme.colorScheme.onSurface
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant
                                        },
                                        shape = CircleShape
                                    )
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = hexInput,
                    onValueChange = { raw ->
                        val cleaned = raw.filter { it == '#' || it.isDigit() || it.lowercaseChar() in 'a'..'f' }
                            .take(7)
                            .uppercase()
                        hexInput = cleaned
                        val normalized = LabelStyleDefaults.normalizeHexColorOrNull(cleaned)
                        if (normalized != null) {
                            val argb = LabelStyleDefaults.hexToArgbOrNull(normalized)
                            if (argb != null) {
                                val hsv = rgbToHsv(Color(argb))
                                hue = hsv.first
                                saturation = hsv.second
                                value = hsv.third
                                hexError = false
                            }
                        } else {
                            hexError = cleaned.length >= 6
                        }
                    },
                    label = { Text("Hex color") },
                    placeholder = { Text("#8B5CF6") },
                    singleLine = true,
                    isError = hexError,
                    supportingText = if (hexError) {
                        { Text("Enter a 6-digit hex code like #8B5CF6") }
                    } else {
                        null
                    },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("color_picker_hex_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedHex) },
                modifier = Modifier.testTag("color_picker_confirm_button")
            ) {
                Text("Use color")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("color_picker_cancel_button")
            ) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun SaturationValuePad(
    hue: Float,
    saturation: Float,
    value: Float,
    onChange: (saturation: Float, value: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val hueColor = remember(hue) { Color.hsv(hue.coerceIn(0f, 360f), 1f, 1f) }
    val ringColor = if (value < 0.5f || saturation > 0.6f) Color.White else Color(0xFF1A1424)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
            .pointerInput(hue) {
                detectTapGestures { offset ->
                    val s = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    val v = (1f - offset.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                    onChange(s, v)
                }
            }
            .pointerInput(hue) {
                detectDragGestures { change, _ ->
                    change.consume()
                    val s = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    val v = (1f - change.position.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                    onChange(s, v)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.horizontalGradient(listOf(Color.White, hueColor))
            )
            drawRect(
                brush = Brush.verticalGradient(listOf(Color.Transparent, Color.Black))
            )
            val cx = saturation.coerceIn(0f, 1f) * size.width
            val cy = (1f - value.coerceIn(0f, 1f)) * size.height
            drawCircle(
                color = ringColor,
                radius = 11.dp.toPx(),
                center = Offset(cx, cy),
                style = Stroke(width = 2.5.dp.toPx())
            )
            drawCircle(
                color = Color.Black.copy(alpha = 0.35f),
                radius = 13.dp.toPx(),
                center = Offset(cx, cy),
                style = Stroke(width = 1.dp.toPx())
            )
        }
    }
}

@Composable
private fun HueSliderBar(
    hue: Float,
    onChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val rainbow = remember {
        listOf(
            Color(0xFFFF0000),
            Color(0xFFFFFF00),
            Color(0xFF00FF00),
            Color(0xFF00FFFF),
            Color(0xFF0000FF),
            Color(0xFFFF00FF),
            Color(0xFFFF0000)
        )
    }

    Box(
        modifier = modifier
            .semantics { contentDescription = "Hue slider" }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val fraction = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    onChange(fraction * 360f)
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    val fraction = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    onChange(fraction * 360f)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
                .clip(CircleShape)
        ) {
            drawRoundRect(
                brush = Brush.horizontalGradient(rainbow)
            )
            val thumbX = (hue.coerceIn(0f, 360f) / 360f) * size.width
            val thumbCenter = Offset(
                x = thumbX.coerceIn(size.height / 2f, size.width - size.height / 2f),
                y = size.height / 2f
            )
            drawCircle(
                color = Color.hsv(hue.coerceIn(0f, 360f), 1f, 1f),
                radius = 9.dp.toPx(),
                center = thumbCenter
            )
            drawCircle(
                color = Color.White,
                radius = 9.dp.toPx(),
                center = thumbCenter,
                style = Stroke(width = 2.5.dp.toPx())
            )
        }
    }
}

private fun rgbToHsv(color: Color): Triple<Float, Float, Float> {
    val r = color.red.coerceIn(0f, 1f)
    val g = color.green.coerceIn(0f, 1f)
    val b = color.blue.coerceIn(0f, 1f)
    val max = maxOf(r, g, b)
    val min = minOf(r, g, b)
    val delta = max - min

    val hue = when {
        delta == 0f -> 0f
        max == r -> 60f * (((g - b) / delta) % 6f)
        max == g -> 60f * (((b - r) / delta) + 2f)
        else -> 60f * (((r - g) / delta) + 4f)
    }.let { if (it < 0f) it + 360f else it }

    val saturation = if (max == 0f) 0f else delta / max
    val value = max
    return Triple(
        if (abs(hue - 360f) < 0.01f) 0f else hue,
        saturation,
        value
    )
}
