package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.local.ExerciseEntity
import com.example.domain.Difficulty
import com.example.domain.Equipment
import com.example.domain.MuscleGroup
import com.example.domain.TrackingType
import com.example.ui.IronLogViewModel
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CustomExerciseScreen(editingId: String?, vm: IronLogViewModel) {
    BackHandler { vm.popModal() }
    val all by vm.exercises.collectAsState()
    val editing = remember(all, editingId) { editingId?.let { id -> all.firstOrNull { it.id == id } } }

    var name by remember(editing) { mutableStateOf(editing?.name ?: "") }
    var equipment by remember(editing) { mutableStateOf(editing?.equipment?.let { Equipment.fromNameSafe(it) } ?: Equipment.DUMBBELL) }
    var tracking by remember(editing) { mutableStateOf(editing?.trackingType?.let { TrackingType.fromNameSafe(it) } ?: TrackingType.WEIGHT_AND_REPS) }
    var difficulty by remember(editing) { mutableStateOf(editing?.difficulty?.let { Difficulty.fromNameSafe(it) } ?: Difficulty.INTERMEDIATE) }
    var primaryMuscles by remember(editing) { mutableStateOf(editing?.primaryMuscles?.mapNotNull { MuscleGroup.fromNameSafe(it) }?.toSet() ?: setOf(MuscleGroup.CHEST)) }
    var secondaryMuscles by remember(editing) { mutableStateOf(editing?.secondaryMuscles?.mapNotNull { MuscleGroup.fromNameSafe(it) }?.toSet() ?: emptySet()) }
    var instructions by remember(editing) { mutableStateOf(editing?.instructions ?: "") }
    var startPos by remember(editing) { mutableStateOf(editing?.startingPosition ?: "") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (editing == null) "Create Custom Exercise" else "Edit Exercise") },
                navigationIcon = {
                    IconButton(onClick = { vm.popModal() }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    Button(
                        onClick = {
                            if (name.trim().length < 2) {
                                errorMsg = "Enter an exercise name"
                                return@Button
                            }
                            if (primaryMuscles.isEmpty()) {
                                errorMsg = "Select at least one primary muscle"
                                return@Button
                            }
                            vm.saveCustomExercise(
                                ExerciseEntity(
                                    id = editing?.id ?: "custom_${UUID.randomUUID().toString().take(12)}",
                                    name = name.trim(),
                                    primaryMusclesCsv = primaryMuscles.joinToString(",") { it.name },
                                    secondaryMusclesCsv = (secondaryMuscles - primaryMuscles).joinToString(",") { it.name },
                                    equipment = equipment.name,
                                    difficulty = difficulty.name,
                                    trackingType = tracking.name,
                                    startingPosition = startPos.ifBlank { "Set up with neutral spine and controlled grip." },
                                    instructions = instructions.ifBlank { "Perform smooth, controlled reps through full range of motion." },
                                    breathingCue = "Exhale on exertion, inhale on return.",
                                    commonMistakes = "Using momentum or rushing eccentric phase.",
                                    alternativesCsv = "",
                                    isCustom = true,
                                    isFavorite = editing?.isFavorite ?: false,
                                    pinnedNote = editing?.pinnedNote ?: ""
                                )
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            errorMsg?.let { msg ->
                item {
                    Text(msg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                }
            }
            item {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorMsg = null },
                    label = { Text("Exercise Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                Text("Equipment", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Equipment.entries.forEach { eq ->
                        FilterChip(selected = equipment == eq, onClick = { equipment = eq }, label = { Text(eq.displayName) })
                    }
                }
            }
            item {
                Text("Tracking Type", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    TrackingType.entries.forEach { t ->
                        FilterChip(selected = tracking == t, onClick = { tracking = t }, label = { Text(t.displayName) })
                    }
                }
            }
            item {
                Text("Difficulty", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Difficulty.entries.forEach { d ->
                        FilterChip(selected = difficulty == d, onClick = { difficulty = d }, label = { Text(d.displayName) })
                    }
                }
            }
            item {
                Text("Primary Muscles", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    MuscleGroup.entries.forEach { m ->
                        val sel = m in primaryMuscles
                        FilterChip(
                            selected = sel,
                            onClick = {
                                primaryMuscles = if (sel) primaryMuscles - m else primaryMuscles + m
                            },
                            label = { Text(m.shortName) }
                        )
                    }
                }
            }
            item {
                Text("Secondary Muscles (Optional)", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    MuscleGroup.entries.forEach { m ->
                        val sel = m in secondaryMuscles
                        FilterChip(
                            selected = sel,
                            onClick = {
                                secondaryMuscles = if (sel) secondaryMuscles - m else secondaryMuscles + m
                            },
                            label = { Text(m.shortName) }
                        )
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = startPos,
                    onValueChange = { startPos = it },
                    label = { Text("Starting Position") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = instructions,
                    onValueChange = { instructions = it },
                    label = { Text("Instructions") },
                    minLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
