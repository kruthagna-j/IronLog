package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.MuscleFilterMode
import com.example.domain.MuscleGroup

private data class MuscleHitZone(
    val muscle: MuscleGroup,
    val label: String,
    val rects: List<Rect> // Normalized 0..1 coordinates
)

private val frontZones = listOf(
    MuscleHitZone(MuscleGroup.NECK, "Neck", listOf(Rect(0.45f, 0.14f, 0.55f, 0.18f))),
    MuscleHitZone(MuscleGroup.TRAPS, "Traps", listOf(Rect(0.37f, 0.16f, 0.45f, 0.20f), Rect(0.55f, 0.16f, 0.63f, 0.20f))),
    MuscleHitZone(MuscleGroup.FRONT_DELTS, "Front Delts", listOf(Rect(0.28f, 0.20f, 0.37f, 0.28f), Rect(0.63f, 0.20f, 0.72f, 0.28f))),
    MuscleHitZone(MuscleGroup.UPPER_CHEST, "Upper Chest", listOf(Rect(0.37f, 0.20f, 0.63f, 0.255f))),
    MuscleHitZone(MuscleGroup.MIDDLE_CHEST, "Mid Chest", listOf(Rect(0.365f, 0.255f, 0.635f, 0.31f))),
    MuscleHitZone(MuscleGroup.LOWER_CHEST, "Lower Chest", listOf(Rect(0.38f, 0.31f, 0.62f, 0.345f))),
    MuscleHitZone(MuscleGroup.BICEPS, "Biceps", listOf(Rect(0.22f, 0.285f, 0.31f, 0.405f), Rect(0.69f, 0.285f, 0.78f, 0.405f))),
    MuscleHitZone(MuscleGroup.FOREARMS, "Forearms", listOf(Rect(0.17f, 0.41f, 0.265f, 0.54f), Rect(0.735f, 0.41f, 0.83f, 0.54f))),
    MuscleHitZone(MuscleGroup.ABS, "Abs", listOf(Rect(0.43f, 0.35f, 0.57f, 0.515f))),
    MuscleHitZone(MuscleGroup.OBLIQUES, "Obliques", listOf(Rect(0.36f, 0.35f, 0.43f, 0.50f), Rect(0.57f, 0.35f, 0.64f, 0.50f))),
    MuscleHitZone(MuscleGroup.ADDUCTORS, "Adductors", listOf(Rect(0.44f, 0.54f, 0.495f, 0.68f), Rect(0.505f, 0.54f, 0.56f, 0.68f))),
    MuscleHitZone(MuscleGroup.QUADRICEPS, "Quads", listOf(Rect(0.34f, 0.53f, 0.44f, 0.73f), Rect(0.56f, 0.53f, 0.66f, 0.73f))),
    MuscleHitZone(MuscleGroup.CALVES, "Calves", listOf(Rect(0.35f, 0.76f, 0.44f, 0.92f), Rect(0.56f, 0.76f, 0.65f, 0.92f)))
)

private val backZones = listOf(
    MuscleHitZone(MuscleGroup.NECK, "Neck", listOf(Rect(0.45f, 0.14f, 0.55f, 0.18f))),
    MuscleHitZone(MuscleGroup.TRAPS, "Traps", listOf(Rect(0.37f, 0.165f, 0.63f, 0.23f))),
    MuscleHitZone(MuscleGroup.REAR_DELTS, "Rear Delts", listOf(Rect(0.28f, 0.20f, 0.37f, 0.275f), Rect(0.63f, 0.20f, 0.72f, 0.275f))),
    MuscleHitZone(MuscleGroup.UPPER_BACK, "Upper Back", listOf(Rect(0.375f, 0.23f, 0.625f, 0.315f))),
    MuscleHitZone(MuscleGroup.LATS, "Lats", listOf(Rect(0.34f, 0.315f, 0.445f, 0.435f), Rect(0.555f, 0.315f, 0.66f, 0.435f))),
    MuscleHitZone(MuscleGroup.TRICEPS, "Triceps", listOf(Rect(0.22f, 0.285f, 0.31f, 0.405f), Rect(0.69f, 0.285f, 0.78f, 0.405f))),
    MuscleHitZone(MuscleGroup.FOREARMS, "Forearms", listOf(Rect(0.17f, 0.41f, 0.265f, 0.54f), Rect(0.735f, 0.41f, 0.83f, 0.54f))),
    MuscleHitZone(MuscleGroup.LOWER_BACK, "Lower Back", listOf(Rect(0.445f, 0.34f, 0.555f, 0.465f))),
    MuscleHitZone(MuscleGroup.ABDUCTORS, "Abductors", listOf(Rect(0.335f, 0.475f, 0.395f, 0.56f), Rect(0.605f, 0.475f, 0.665f, 0.56f))),
    MuscleHitZone(MuscleGroup.GLUTES, "Glutes", listOf(Rect(0.395f, 0.47f, 0.605f, 0.575f))),
    MuscleHitZone(MuscleGroup.HAMSTRINGS, "Hamstrings", listOf(Rect(0.355f, 0.58f, 0.47f, 0.74f), Rect(0.53f, 0.58f, 0.645f, 0.74f))),
    MuscleHitZone(MuscleGroup.CALVES, "Calves", listOf(Rect(0.35f, 0.76f, 0.44f, 0.92f), Rect(0.56f, 0.76f, 0.65f, 0.92f)))
)

@Composable
fun InteractiveAnatomySelector(
    selectedMuscles: Set<MuscleGroup>,
    filterMode: MuscleFilterMode,
    roleFilter: String,
    matchingCount: Int,
    onToggleMuscle: (MuscleGroup) -> Unit,
    onChangeMode: (MuscleFilterMode) -> Unit,
    onChangeRole: (String) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showBack by remember { mutableStateOf(false) }
    val zones = if (showBack) backZones else frontZones
    val baseBodyColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val muscleIdleColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
    val selectedColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val outlineColor = MaterialTheme.colorScheme.background

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Top bar: Front/Back + Match Count
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(3.dp)
                ) {
                    FilterChip(
                        selected = !showBack,
                        onClick = { showBack = false },
                        label = { Text("Front", fontWeight = FontWeight.SemiBold) },
                        modifier = Modifier.testTag("anatomy_front_tab")
                    )
                    Spacer(Modifier.width(4.dp))
                    FilterChip(
                        selected = showBack,
                        onClick = { showBack = true },
                        label = { Text("Back", fontWeight = FontWeight.SemiBold) },
                        modifier = Modifier.testTag("anatomy_back_tab")
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "$matchingCount matches",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (selectedMuscles.isNotEmpty()) {
                        TextButton(onClick = onClearAll, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                            Text("Clear (${selectedMuscles.size})", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Interactive Body Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(310.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .width(240.dp)
                        .fillMaxHeight()
                        .padding(vertical = 8.dp)
                        .testTag("anatomy_canvas")
                        .pointerInput(zones) {
                            detectTapGestures { offset ->
                                val nx = offset.x / size.width.toFloat()
                                val ny = offset.y / size.height.toFloat()
                                val hit = zones.firstOrNull { zone ->
                                    zone.rects.any { r -> nx in r.left..r.right && ny in r.top..r.bottom }
                                }
                                if (hit != null) {
                                    onToggleMuscle(hit.muscle)
                                }
                            }
                        }
                ) {
                    val w = size.width
                    val h = size.height

                    // Head silhouette
                    drawOval(
                        color = baseBodyColor,
                        topLeft = Offset(w * 0.425f, h * 0.03f),
                        size = Size(w * 0.15f, h * 0.11f)
                    )
                    // Core torso backdrop
                    drawRoundRect(
                        color = baseBodyColor,
                        topLeft = Offset(w * 0.32f, h * 0.18f),
                        size = Size(w * 0.36f, h * 0.37f),
                        cornerRadius = CornerRadius(24f, 24f)
                    )
                    // Knees & ankles connectors
                    drawRoundRect(baseBodyColor, Offset(w * 0.36f, h * 0.71f), Size(w * 0.08f, h * 0.06f), CornerRadius(10f, 10f))
                    drawRoundRect(baseBodyColor, Offset(w * 0.56f, h * 0.71f), Size(w * 0.08f, h * 0.06f), CornerRadius(10f, 10f))
                    // Feet
                    drawRoundRect(baseBodyColor, Offset(w * 0.33f, h * 0.925f), Size(w * 0.11f, h * 0.045f), CornerRadius(12f, 12f))
                    drawRoundRect(baseBodyColor, Offset(w * 0.56f, h * 0.925f), Size(w * 0.11f, h * 0.045f), CornerRadius(12f, 12f))
                    // Hands
                    drawOval(baseBodyColor, Offset(w * 0.15f, h * 0.535f), Size(w * 0.07f, h * 0.055f))
                    drawOval(baseBodyColor, Offset(w * 0.78f, h * 0.535f), Size(w * 0.07f, h * 0.055f))

                    // Draw interactive muscle regions
                    zones.forEach { zone ->
                        val isSelected = zone.muscle in selectedMuscles
                        val fill = when {
                            isSelected && roleFilter == "SECONDARY" -> secondaryColor
                            isSelected -> selectedColor
                            else -> muscleIdleColor
                        }
                        zone.rects.forEach { r ->
                            drawRoundRect(
                                color = fill,
                                topLeft = Offset(r.left * w + 2f, r.top * h + 2f),
                                size = Size((r.right - r.left) * w - 4f, (r.bottom - r.top) * h - 4f),
                                cornerRadius = CornerRadius(16f, 16f)
                            )
                            drawRoundRect(
                                color = outlineColor.copy(alpha = if (isSelected) 0.85f else 0.45f),
                                topLeft = Offset(r.left * w + 2f, r.top * h + 2f),
                                size = Size((r.right - r.left) * w - 4f, (r.bottom - r.top) * h - 4f),
                                cornerRadius = CornerRadius(16f, 16f),
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = if (isSelected) 3f else 1.5f)
                            )
                        }
                    }
                }

                Text(
                    text = if (showBack) "Tap back muscles" else "Tap front muscles",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                )
            }

            Spacer(Modifier.height(10.dp))

            // OR / AND mode + Role filter
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = filterMode == MuscleFilterMode.OR,
                        onClick = { onChangeMode(MuscleFilterMode.OR) },
                        label = { Text("Any (OR)") },
                        modifier = Modifier.testTag("filter_mode_or")
                    )
                    FilterChip(
                        selected = filterMode == MuscleFilterMode.AND,
                        onClick = { onChangeMode(MuscleFilterMode.AND) },
                        label = { Text("All (AND)") },
                        modifier = Modifier.testTag("filter_mode_and")
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("BOTH" to "All", "PRIMARY" to "Pri", "SECONDARY" to "Sec").forEach { (key, label) ->
                        FilterChip(
                            selected = roleFilter == key,
                            onClick = { onChangeRole(key) },
                            label = { Text(label) }
                        )
                    }
                }
            }

            if (selectedMuscles.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Selected: " + selectedMuscles.joinToString(", ") { it.shortName },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
