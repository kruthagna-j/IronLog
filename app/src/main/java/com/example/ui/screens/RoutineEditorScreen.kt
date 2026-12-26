package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.RoutineExerciseEntity
import com.example.ui.IronLogViewModel
import com.example.ui.components.supersetColor
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineEditorScreen(
    routineId: String?,
    initialExerciseIds: List<String>,
    vm: IronLogViewModel
) {
    BackHandler { vm.popModal() }
    val routines by vm.routines.collectAsState()
    val allRoutineExs by vm.routineExercises.collectAsState()
    val allExercises by vm.exercises.collectAsState()
    val folders by vm.folders.collectAsState()
    val prefs by vm.prefs.collectAsState()

    val existing = remember(routines, routineId) { routineId?.let { id -> routines.firstOrNull { it.id == id } } }
    val exMap = remember(allExercises) { allExercises.associateBy { it.id } }

    var name by remember(existing) { mutableStateOf(existing?.name ?: "") }
    var notes by remember(existing) { mutableStateOf(existing?.notes ?: "") }
    var folderId by remember(existing) { mutableStateOf(existing?.folderId) }
    var scheduledDays by remember(existing) {
        mutableStateOf(
            existing?.scheduledDaysCsv?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }?.toSet() ?: emptySet()
        )
    }
    var items by remember(existing, initialExerciseIds) {
        val loaded = if (existing != null) {
            allRoutineExs.filter { it.routineId == existing.id }.sortedBy { it.orderIndex }
        } else {
            initialExerciseIds.mapIndexed { idx, exId ->
                RoutineExerciseEntity(
                    id = "re_${UUID.randomUUID().toString().take(10)}",
                    routineId = "",
                    exerciseId = exId,
                    orderIndex = idx,
                    targetSets = 3,
                    targetReps = "8-12",
                    restSeconds = prefs.defaultRestSeconds
                )
            }
        }
        mutableStateOf(loaded)
    }
    var showPicker by remember { mutableStateOf(false) }
    var pickerSearch by remember { mutableStateOf("") }
    var pickerSelected by remember { mutableStateOf<List<String>>(emptyList()) }
    var replaceRoutineItem by remember { mutableStateOf<RoutineExerciseEntity?>(null) }
    var replaceSearch by remember { mutableStateOf("") }

    val supersetGroups = remember(items) { items.mapNotNull { it.supersetGroupId }.distinct().sorted() }
    val nextSupersetGroupId = remember(supersetGroups) {
        var index = 1
        while ("SS$index" in supersetGroups) index++
        "SS$index"
    }
    val nextCircuitGroupId = remember(supersetGroups) {
        var index = 1
        while ("CIR$index" in supersetGroups) index++
        "CIR$index"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (existing == null) "New Routine" else "Edit Routine") },
                navigationIcon = {
                    IconButton(onClick = { vm.popModal() }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    Button(
                        onClick = {
                            vm.saveRoutine(
                                existingId = existing?.id,
                                name = name.ifBlank { "Untitled Routine" },
                                folderId = folderId,
                                notes = notes,
                                scheduledDaysCsv = scheduledDays.joinToString(","),
                                exercises = items
                            )
                        },
                        modifier = Modifier.padding(end = 8.dp)
                    ) { Text("Save") }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Routine Title") },
                    placeholder = { Text("e.g., Push Day A") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (optional)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (folders.isNotEmpty()) {
                item {
                    Text("Folder", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = folderId == null, onClick = { folderId = null }, label = { Text("None") })
                        folders.forEach { f ->
                            FilterChip(selected = folderId == f.id, onClick = { folderId = f.id }, label = { Text(f.name) })
                        }
                    }
                }
            }
            item {
                Text("Schedule Days", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN").forEach { d ->
                        val sel = d in scheduledDays
                        FilterChip(
                            selected = sel,
                            onClick = { scheduledDays = if (sel) scheduledDays - d else scheduledDays + d },
                            label = { Text(d) }
                        )
                    }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Exercises (${items.size})", style = MaterialTheme.typography.titleLarge)
                    FilledTonalButton(onClick = { pickerSelected = emptyList(); pickerSearch = ""; showPicker = true }) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add")
                    }
                }
            }

            itemsIndexed(items, key = { _, it -> it.id }) { idx, item ->
                val ex = exMap[item.exerciseId]
                val sColor = supersetColor(item.supersetGroupId)
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, sColor ?: MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${idx + 1}. ${ex?.name ?: item.exerciseId}", style = MaterialTheme.typography.titleMedium)
                                if (item.supersetGroupId != null) {
                                    Text(if (item.supersetGroupId.startsWith("CIR")) "Circuit ${item.supersetGroupId.removePrefix("CIR")}" else "Superset ${item.supersetGroupId}", style = MaterialTheme.typography.labelSmall, color = sColor ?: MaterialTheme.colorScheme.primary)
                                }
                            }
                            Row {
                                IconButton(enabled = idx > 0, onClick = {
                                    val m = items.toMutableList()
                                    val moved = m.removeAt(idx)
                                    m.add(idx - 1, moved)
                                    items = m
                                }) { Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Move up") }
                                IconButton(enabled = idx < items.lastIndex, onClick = {
                                    val m = items.toMutableList()
                                    val moved = m.removeAt(idx)
                                    m.add(idx + 1, moved)
                                    items = m
                                }) { Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Move down") }
                                IconButton(onClick = { replaceRoutineItem = item; replaceSearch = "" }) {
                                    Icon(Icons.Rounded.SwapHoriz, contentDescription = "Replace exercise")
                                }
                                IconButton(onClick = { items = items.filterNot { it.id == item.id } }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = item.targetSets.toString(),
                                onValueChange = { v ->
                                    val num = v.toIntOrNull()?.coerceIn(1, 20) ?: 1
                                    items = items.map { if (it.id == item.id) it.copy(targetSets = num) else it }
                                },
                                label = { Text("Sets") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = item.targetReps,
                                onValueChange = { v ->
                                    items = items.map { if (it.id == item.id) it.copy(targetReps = v) else it }
                                },
                                label = { Text("Reps") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = item.restSeconds.toString(),
                                onValueChange = { v ->
                                    val num = v.toIntOrNull()?.coerceIn(10, 600) ?: 90
                                    items = items.map { if (it.id == item.id) it.copy(restSeconds = num) else it }
                                },
                                label = { Text("Rest (s)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        // Flexible superset assignment: create any number of groups and reuse them.
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            FilterChip(
                                selected = item.supersetGroupId == null,
                                onClick = {
                                    items = items.map { if (it.id == item.id) it.copy(supersetGroupId = null) else it }
                                },
                                label = { Text("None") }
                            )
                            FilterChip(
                                selected = item.supersetGroupId == nextSupersetGroupId,
                                onClick = {
                                    items = items.map { if (it.id == item.id) it.copy(supersetGroupId = nextSupersetGroupId) else it }
                                },
                                label = { Text("New $nextSupersetGroupId") }
                            )
                            FilterChip(
                                selected = item.supersetGroupId == nextCircuitGroupId,
                                onClick = {
                                    items = items.map { if (it.id == item.id) it.copy(supersetGroupId = nextCircuitGroupId) else it }
                                },
                                label = { Text("New Circuit") }
                            )
                            supersetGroups.filter { it != nextSupersetGroupId }.forEach { groupId ->
                                FilterChip(
                                    selected = item.supersetGroupId == groupId,
                                    onClick = {
                                        items = items.map { if (it.id == item.id) it.copy(supersetGroupId = groupId) else it }
                                    },
                                    label = { Text(if (groupId.startsWith("CIR")) "Circuit ${groupId.removePrefix("CIR")}" else groupId) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (replaceRoutineItem != null) {
        val target = replaceRoutineItem!!
        val candidates = remember(allExercises, replaceSearch, target.exerciseId) {
            allExercises.filter { it.id != target.exerciseId }
                .filter {
                    replaceSearch.isBlank() ||
                        it.name.contains(replaceSearch, ignoreCase = true) ||
                        it.primaryMusclesCsv.contains(replaceSearch, ignoreCase = true) ||
                        it.secondaryMusclesCsv.contains(replaceSearch, ignoreCase = true)
                }
                .sortedBy { it.name }
        }
        AlertDialog(
            onDismissRequest = { replaceRoutineItem = null },
            title = { Text("Replace ${exMap[target.exerciseId]?.name ?: "exercise"}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = replaceSearch,
                        onValueChange = { replaceSearch = it },
                        placeholder = { Text("Search exercises or muscles") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyColumn(modifier = Modifier.heightIn(max = 340.dp)) {
                        itemsIndexed(candidates, key = { _, e -> e.id }) { _, candidate ->
                            TextButton(
                                onClick = {
                                    items = items.map { row ->
                                        if (row.id == target.id) row.copy(exerciseId = candidate.id) else row
                                    }
                                    replaceRoutineItem = null
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.fillMaxWidth()) {
                                    Text(candidate.name, color = MaterialTheme.colorScheme.onSurface)
                                    Text("${candidate.equipment} • ${candidate.primaryMusclesCsv}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        if (candidates.isEmpty()) {
                            item { Text("No matching exercises.", modifier = Modifier.padding(12.dp)) }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { replaceRoutineItem = null }) { Text("Cancel") } }
        )
    }

    if (showPicker) {
        val filtered = remember(allExercises, pickerSearch) {
            if (pickerSearch.isBlank()) allExercises else allExercises.filter { it.name.contains(pickerSearch, ignoreCase = true) }
        }
        AlertDialog(
            onDismissRequest = { showPicker = false },
            title = { Text("Select Exercises (${pickerSelected.size})") },
            text = {
                Column(modifier = Modifier.heightIn(max = 420.dp)) {
                    OutlinedTextField(
                        value = pickerSearch,
                        onValueChange = { pickerSearch = it },
                        placeholder = { Text("Search...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        itemsIndexed(filtered, key = { _, e -> e.id }) { _, e ->
                            val sel = e.id in pickerSelected
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        pickerSelected = if (sel) pickerSelected - e.id else pickerSelected + e.id
                                    }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(checked = sel, onCheckedChange = {
                                    pickerSelected = if (sel) pickerSelected - e.id else pickerSelected + e.id
                                })
                                Spacer(Modifier.width(6.dp))
                                Column {
                                    Text(e.name, style = MaterialTheme.typography.titleSmall)
                                    Text(e.equipment, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val additions = pickerSelected.mapIndexed { i, id ->
                        RoutineExerciseEntity(
                            id = "re_${UUID.randomUUID().toString().take(10)}",
                            routineId = "",
                            exerciseId = id,
                            orderIndex = items.size + i,
                            targetSets = 3,
                            targetReps = "8-12",
                            restSeconds = prefs.defaultRestSeconds
                        )
                    }
                    items = items + additions
                    showPicker = false
                }) { Text("Add (${pickerSelected.size})") }
            },
            dismissButton = { TextButton(onClick = { showPicker = false }) { Text("Cancel") } }
        )
    }
}
