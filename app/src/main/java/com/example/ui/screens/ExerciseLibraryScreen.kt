package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ExerciseEntity
import com.example.domain.Equipment
import com.example.domain.ExerciseCategoryTab
import com.example.domain.MuscleGroup
import com.example.ui.IronLogViewModel
import com.example.ui.ModalRoute
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.InteractiveAnatomySelector

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseLibraryScreen(vm: IronLogViewModel) {
    val exercises by vm.filteredExercises.collectAsState()
    val allExercises by vm.exercises.collectAsState()
    val filter by vm.filterState.collectAsState()
    val searchHistory by vm.searchHistory.collectAsState()
    val routines by vm.routines.collectAsState()
    val activeWorkout by vm.activeWorkout.collectAsState()

    var showAnatomy by remember { mutableStateOf(false) }
    var showAddTargetSheet by remember { mutableStateOf(false) }
    var showReorderSheet by remember { mutableStateOf(false) }

    val selectedCount = filter.selectedExerciseOrder.size
    val exerciseLookup = remember(allExercises) { allExercises.associateBy { it.id } }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = if (selectedCount > 0 || filter.selectionMode) 150.dp else 100.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Exercise Library", style = MaterialTheme.typography.headlineLarge)
                        Text(
                            "${exercises.size} of ${allExercises.size} exercises",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = {
                                if (filter.selectionMode) vm.clearSelection()
                                else vm.startSelectionMode()
                            },
                            modifier = Modifier.testTag("toggle_multi_select_button")
                        ) {
                            Icon(
                                if (filter.selectionMode) Icons.Rounded.Close else Icons.Rounded.Checklist,
                                contentDescription = if (filter.selectionMode) "Cancel selection" else "Multi-select exercises",
                                tint = if (filter.selectionMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(
                            onClick = { vm.pushModal(ModalRoute.CreateCustomExercise()) },
                            modifier = Modifier.testTag("create_custom_exercise_button")
                        ) {
                            Icon(Icons.Rounded.AddCircleOutline, contentDescription = "Create custom exercise")
                        }
                    }
                }
            }

            // Search bar
            item {
                OutlinedTextField(
                    value = filter.query,
                    onValueChange = { vm.updateSearchQuery(it) },
                    placeholder = { Text("Search exercises, muscles, equipment...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (filter.query.isNotEmpty()) {
                            IconButton(onClick = {
                                vm.commitSearchHistory(filter.query)
                                vm.updateSearchQuery("")
                            }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("exercise_search_input")
                )
            }

            // Search history chips
            if (filter.query.isEmpty() && searchHistory.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        searchHistory.forEach { h ->
                            AssistChip(
                                onClick = { vm.updateSearchQuery(h.query) },
                                label = { Text(h.query) }
                            )
                        }
                        TextButton(onClick = { vm.clearSearchHistory() }) {
                            Text("Clear", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            // Category Tabs
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ExerciseCategoryTab.entries.forEach { tab ->
                        FilterChip(
                            selected = filter.categoryTab == tab,
                            onClick = { vm.setExerciseTab(tab) },
                            label = { Text(tab.label) },
                            modifier = Modifier.testTag("exercise_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }

            // Interactive Anatomy Toggle + Equipment Filter Chips
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalButton(
                        onClick = { showAnatomy = !showAnatomy },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("toggle_anatomy_button")
                    ) {
                        Icon(Icons.Rounded.AccessibilityNew, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (showAnatomy) "Hide Muscle Map"
                            else if (filter.selectedMuscles.isNotEmpty()) "Muscle Map (${filter.selectedMuscles.size})"
                            else "Interactive Muscle Map"
                        )
                    }
                    if (filter.selectedMuscles.isNotEmpty() || filter.selectedEquipment.isNotEmpty() || filter.query.isNotEmpty()) {
                        TextButton(onClick = { vm.clearAllFilters() }) {
                            Text("Clear Filters")
                        }
                    }
                }
            }

            item {
                AnimatedVisibility(visible = showAnatomy) {
                    InteractiveAnatomySelector(
                        selectedMuscles = filter.selectedMuscles,
                        filterMode = filter.filterMode,
                        roleFilter = filter.muscleRoleFilter,
                        matchingCount = exercises.size,
                        onToggleMuscle = { vm.toggleMuscleFilter(it) },
                        onChangeMode = { vm.setMuscleFilterMode(it) },
                        onChangeRole = { vm.setMuscleRoleFilter(it) },
                        onClearAll = { vm.clearAllFilters() }
                    )
                }
            }

            // Equipment filter row
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Equipment.entries.forEach { eq ->
                        val selected = eq in filter.selectedEquipment
                        FilterChip(
                            selected = selected,
                            onClick = { vm.toggleEquipmentFilter(eq) },
                            label = { Text(eq.displayName) },
                            modifier = Modifier.testTag("equip_chip_${eq.name.lowercase()}")
                        )
                    }
                }
            }

            // Empty State or List
            if (exercises.isEmpty()) {
                item {
                    EmptyStatePanel(
                        icon = Icons.Rounded.SearchOff,
                        title = "No matching exercises",
                        description = if (filter.selectedMuscles.size > 1 && filter.filterMode.name == "AND") {
                            "No exercises target ALL selected muscles together. Try switching to Any (OR) mode or clearing a filter."
                        } else {
                            "Try a different search term or clear active muscle/equipment filters."
                        },
                        actionLabel = "Clear All Filters",
                        onAction = { vm.clearAllFilters() }
                    )
                }
            } else {
                items(exercises, key = { it.id }) { ex ->
                    val selectionIndex = filter.selectedExerciseOrder.indexOf(ex.id)
                    ExerciseListRow(
                        exercise = ex,
                        isSelected = selectionIndex >= 0,
                        selectionOrder = if (selectionIndex >= 0) selectionIndex + 1 else null,
                        selectionMode = filter.selectionMode,
                        onRowClick = {
                            if (filter.selectionMode) {
                                vm.toggleExerciseSelection(ex.id)
                            } else {
                                if (filter.query.length >= 2) vm.commitSearchHistory(filter.query)
                                vm.pushModal(ModalRoute.ExerciseDetail(ex.id))
                            }
                        },
                        onToggleSelect = { vm.toggleExerciseSelection(ex.id) },
                        onToggleFavorite = { vm.toggleFavorite(ex.id, ex.isFavorite) }
                    )
                }
            }
        }

        // Sticky Multi-Select Action Bar
        AnimatedVisibility(
            visible = selectedCount > 0,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(18.dp),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(18.dp))
                    .testTag("multi_select_bottom_bar")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { vm.clearSelection() }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear selection")
                        }
                        Column {
                            Text(
                                text = "$selectedCount Selected",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "Tap to reorder",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.clickable { showReorderSheet = true }
                            )
                        }
                    }
                    Button(
                        onClick = { showAddTargetSheet = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("add_selected_exercises_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add Selected")
                    }
                }
            }
        }
    }

    // Reorder Selected Exercises Sheet
    if (showReorderSheet) {
        ModalBottomSheet(onDismissRequest = { showReorderSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Selected Order ($selectedCount)", style = MaterialTheme.typography.titleLarge)
                    TextButton(onClick = { vm.clearSelection(); showReorderSheet = false }) { Text("Clear All") }
                }
                filter.selectedExerciseOrder.forEachIndexed { idx, id ->
                    val ex = exerciseLookup[id]
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${idx + 1}. ${ex?.name ?: id}", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            Row {
                                IconButton(enabled = idx > 0, onClick = { vm.reorderSelectedExercise(id, -1) }) {
                                    Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Move up")
                                }
                                IconButton(enabled = idx < selectedCount - 1, onClick = { vm.reorderSelectedExercise(id, 1) }) {
                                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Move down")
                                }
                                IconButton(onClick = { vm.toggleExerciseSelection(id) }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Remove")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Selected Target Picker Sheet
    if (showAddTargetSheet) {
        ModalBottomSheet(onDismissRequest = { showAddTargetSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Add $selectedCount Exercise(s) To", style = MaterialTheme.typography.titleLarge)
                Button(
                    onClick = {
                        showAddTargetSheet = false
                        vm.addSelectedToActiveWorkout()
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (activeWorkout != null) "Active Workout (${activeWorkout!!.title})" else "Start New Workout With Selected")
                }
                FilledTonalButton(
                    onClick = {
                        showAddTargetSheet = false
                        vm.addSelectedToNewRoutine()
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.AddBox, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Create New Routine")
                }
                if (routines.isNotEmpty()) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text("Existing Routines", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    routines.forEach { r ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showAddTargetSheet = false
                                    vm.addSelectedToExistingRoutine(r.id)
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(r.name, style = MaterialTheme.typography.titleSmall)
                                Icon(Icons.Rounded.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExerciseListRow(
    exercise: ExerciseEntity,
    isSelected: Boolean,
    selectionOrder: Int?,
    selectionMode: Boolean,
    onRowClick: () -> Unit,
    onToggleSelect: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val primaryLabels = remember(exercise.primaryMusclesCsv) {
        exercise.primaryMuscles.mapNotNull { MuscleGroup.fromNameSafe(it)?.shortName }.joinToString(", ")
    }
    val equipmentLabel = remember(exercise.equipment) {
        Equipment.fromNameSafe(exercise.equipment).displayName
    }
    Surface(
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onRowClick)
            .testTag("exercise_row_${exercise.id}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Selection indicator or muscle badge
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant
                    )
                    .clickable(onClick = onToggleSelect),
                contentAlignment = Alignment.Center
            ) {
                if (selectionOrder != null) {
                    Text(
                        text = selectionOrder.toString(),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else if (selectionMode) {
                    Icon(Icons.Rounded.Add, contentDescription = "Select", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                } else {
                    Text(
                        text = exercise.name.firstOrNull()?.uppercase() ?: "E",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(exercise.name, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                    if (exercise.isCustom) {
                        Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = RoundedCornerShape(6.dp)) {
                            Text("Custom", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onTertiaryContainer, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                        }
                    }
                }
                Text(
                    "$primaryLabels • $equipmentLabel",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    if (exercise.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                    contentDescription = "Favorite",
                    tint = if (exercise.isFavorite) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
