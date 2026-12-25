package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.RoutineEntity
import com.example.data.local.RoutineFolderEntity
import com.example.ui.IronLogViewModel
import com.example.ui.ModalRoute
import com.example.ui.components.EmptyStatePanel

@Composable
fun WorkoutTabScreen(vm: IronLogViewModel) {
    val active by vm.activeWorkout.collectAsState()
    val folders by vm.folders.collectAsState()
    val routines by vm.routines.collectAsState()
    val routineExercises by vm.routineExercises.collectAsState()
    val allExercises by vm.exercises.collectAsState()

    val exMap = remember(allExercises) { allExercises.associateBy { it.id } }

    var showFolderDialog by remember { mutableStateOf(false) }
    var renameFolderTarget by remember { mutableStateOf<RoutineFolderEntity?>(null) }
    var moveRoutineTarget by remember { mutableStateOf<RoutineEntity?>(null) }
    var folderNameInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Workout", style = MaterialTheme.typography.headlineLarge)
                Row {
                    IconButton(onClick = { vm.pushModal(ModalRoute.Calculators) }) {
                        Icon(Icons.Rounded.Calculate, contentDescription = "Calculators")
                    }
                    IconButton(onClick = { vm.pushModal(ModalRoute.Programs) }) {
                        Icon(Icons.Rounded.AutoStories, contentDescription = "Training Programs")
                    }
                }
            }
        }

        // Start / Resume Action
        item {
            if (active != null) {
                Button(
                    onClick = { vm.resumeActiveWorkout() },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("workout_resume_button")
                ) {
                    Icon(Icons.Rounded.PlayCircle, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Resume: ${active!!.title}", fontWeight = FontWeight.Bold)
                }
            } else {
                Button(
                    onClick = { vm.startEmptyWorkout() },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("start_empty_workout_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Start Empty Workout", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Routine Action Buttons
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilledTonalButton(
                    onClick = { vm.pushModal(ModalRoute.RoutineEditor()) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("new_routine_button")
                ) {
                    Icon(Icons.Rounded.AddBox, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("New Routine")
                }
                OutlinedButton(
                    onClick = { folderNameInput = ""; showFolderDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("new_folder_button")
                ) {
                    Icon(Icons.Rounded.CreateNewFolder, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("New Folder")
                }
            }
        }

        // Browse Programs banner
        item {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                    .clickable { vm.pushModal(ModalRoute.Programs) }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Explore, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Explore Training Programs", style = MaterialTheme.typography.titleMedium)
                            Text("Push/Pull/Legs, Upper/Lower, Full Body & more", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                }
            }
        }

        // Folders + Grouped Routines
        if (routines.isEmpty() && folders.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Rounded.ListAlt,
                    title = "No routines yet",
                    description = "Build unlimited custom routines or install a proven split from Training Programs.",
                    actionLabel = "Create First Routine",
                    onAction = { vm.pushModal(ModalRoute.RoutineEditor()) }
                )
            }
        } else {
            folders.forEach { folder ->
                val folderRoutines = routines.filter { it.folderId == folder.id }
                item(key = "hdr_${folder.id}") {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("${folder.name} (${folderRoutines.size})", style = MaterialTheme.typography.titleMedium)
                        }
                        Row {
                            IconButton(onClick = { folderNameInput = folder.name; renameFolderTarget = folder }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Rename folder", modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { vm.deleteFolder(folder.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete folder", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
                items(folderRoutines, key = { it.id }) { routine ->
                    val exNames = routineExercises.filter { it.routineId == routine.id }
                        .sortedBy { it.orderIndex }
                        .mapNotNull { exMap[it.exerciseId]?.name }
                    RoutineCard(
                        routine = routine,
                        exerciseNames = exNames,
                        onStart = { vm.startRoutineWorkout(routine) },
                        onEdit = { vm.pushModal(ModalRoute.RoutineEditor(routine.id)) },
                        onDuplicate = { vm.duplicateRoutine(routine) },
                        onMove = { moveRoutineTarget = routine },
                        onDelete = { vm.deleteRoutine(routine.id) }
                    )
                }
            }

            val unfiled = routines.filter { r -> r.folderId == null || folders.none { it.id == r.folderId } }
            if (unfiled.isNotEmpty()) {
                item {
                    Text(
                        if (folders.isNotEmpty()) "My Routines (${unfiled.size})" else "Routines (${unfiled.size})",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                items(unfiled, key = { it.id }) { routine ->
                    val exNames = routineExercises.filter { it.routineId == routine.id }
                        .sortedBy { it.orderIndex }
                        .mapNotNull { exMap[it.exerciseId]?.name }
                    RoutineCard(
                        routine = routine,
                        exerciseNames = exNames,
                        onStart = { vm.startRoutineWorkout(routine) },
                        onEdit = { vm.pushModal(ModalRoute.RoutineEditor(routine.id)) },
                        onDuplicate = { vm.duplicateRoutine(routine) },
                        onMove = { moveRoutineTarget = routine },
                        onDelete = { vm.deleteRoutine(routine.id) }
                    )
                }
            }
        }
    }

    // Create Folder Dialog
    if (showFolderDialog) {
        AlertDialog(
            onDismissRequest = { showFolderDialog = false },
            title = { Text("New Routine Folder") },
            text = {
                OutlinedTextField(
                    value = folderNameInput,
                    onValueChange = { folderNameInput = it },
                    label = { Text("Folder Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (folderNameInput.isNotBlank()) vm.createFolder(folderNameInput)
                    showFolderDialog = false
                }) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showFolderDialog = false }) { Text("Cancel") } }
        )
    }

    // Rename Folder Dialog
    renameFolderTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { renameFolderTarget = null },
            title = { Text("Rename Folder") },
            text = {
                OutlinedTextField(
                    value = folderNameInput,
                    onValueChange = { folderNameInput = it },
                    label = { Text("Folder Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    vm.renameFolder(target, folderNameInput)
                    renameFolderTarget = null
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { renameFolderTarget = null }) { Text("Cancel") } }
        )
    }

    // Move Routine Between Folders Dialog
    moveRoutineTarget?.let { routine ->
        AlertDialog(
            onDismissRequest = { moveRoutineTarget = null },
            title = { Text("Move '${routine.name}'") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(onClick = {
                        vm.moveRoutineToFolder(routine.id, null)
                        moveRoutineTarget = null
                    }) { Text("No Folder (Root)") }
                    folders.forEach { f ->
                        TextButton(onClick = {
                            vm.moveRoutineToFolder(routine.id, f.id)
                            moveRoutineTarget = null
                        }) { Text(f.name) }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { moveRoutineTarget = null }) { Text("Close") } }
        )
    }
}

@Composable
private fun RoutineCard(
    routine: RoutineEntity,
    exerciseNames: List<String>,
    onStart: () -> Unit,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onMove: () -> Unit,
    onDelete: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(routine.name, style = MaterialTheme.typography.titleLarge)
                    if (routine.scheduledDaysCsv.isNotBlank()) {
                        Text(
                            "Days: ${routine.scheduledDaysCsv}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Box {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Rounded.MoreVert, contentDescription = "Routine options")
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(text = { Text("Edit Routine") }, onClick = { menuOpen = false; onEdit() })
                        DropdownMenuItem(text = { Text("Duplicate") }, onClick = { menuOpen = false; onDuplicate() })
                        DropdownMenuItem(text = { Text("Move to Folder") }, onClick = { menuOpen = false; onMove() })
                        DropdownMenuItem(text = { Text("Delete", color = MaterialTheme.colorScheme.error) }, onClick = { menuOpen = false; onDelete() })
                    }
                }
            }
            if (exerciseNames.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = exerciseNames.joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onStart,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("start_routine_${routine.id}")
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Start Routine (${exerciseNames.size} exercises)")
            }
        }
    }
}
