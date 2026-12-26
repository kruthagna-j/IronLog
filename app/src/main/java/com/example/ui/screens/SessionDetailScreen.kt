package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.domain.FitnessCalculators
import com.example.domain.TrackingType
import com.example.data.local.WorkoutSetEntity
import com.example.ui.IronLogViewModel
import com.example.ui.components.MetricStatCard
import com.example.ui.theme.EmeraldPr
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionDetailScreen(sessionId: String, vm: IronLogViewModel) {
    BackHandler { vm.popModal() }
    val context = LocalContext.current
    val sessions by vm.sessions.collectAsState()
    val allExs by vm.workoutExercises.collectAsState()
    val allSets by vm.workoutSets.collectAsState()
    val prefs by vm.prefs.collectAsState()
    val exerciseCatalog by vm.exercises.collectAsState()
    val exerciseById = remember(exerciseCatalog) { exerciseCatalog.associateBy { it.id } }

    val session = remember(sessions, sessionId) { sessions.firstOrNull { it.id == sessionId } }
    if (session == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Workout not found") }
        return
    }

    val exercises = remember(allExs, sessionId) { allExs.filter { it.sessionId == sessionId }.sortedBy { it.orderIndex } }
    var editing by remember { mutableStateOf(false) }
    var editTitle by remember(session) { mutableStateOf(session.title) }
    var editNotes by remember(session) { mutableStateOf(session.notes) }
    var editingSet by remember { mutableStateOf<WorkoutSetEntity?>(null) }
    var deleteSetCandidate by remember { mutableStateOf<WorkoutSetEntity?>(null) }
    var confirmDeleteWorkout by remember { mutableStateOf(false) }
    var editSetWeight by remember { mutableStateOf("") }
    var editSetReps by remember { mutableStateOf("") }
    var editSetDuration by remember { mutableStateOf("") }
    var editSetDistance by remember { mutableStateOf("") }
    var editSetRpe by remember { mutableStateOf("") }
    var editSetRir by remember { mutableStateOf("") }
    var editSetNotes by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(session.title, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = { vm.popModal() }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { editing = true }) { Icon(Icons.Rounded.Edit, contentDescription = "Edit") }
                    IconButton(onClick = {
                        val txt = "${session.title}\nVolume: ${FitnessCalculators.formatVolume(session.totalVolumeKg, prefs.weightUnit)}\nSets: ${session.totalSets} • Duration: ${FitnessCalculators.formatDurationShort(session.durationSeconds)}\n\n" +
                            exercises.joinToString("\n") { it.exerciseName }
                        val intent = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, txt) }
                        context.startActivity(Intent.createChooser(intent, "Share Workout"))
                    }) { Icon(Icons.Rounded.Share, contentDescription = "Share") }
                    IconButton(onClick = { confirmDeleteWorkout = true }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding).background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    SimpleDateFormat("EEEE, MMMM d, yyyy • HH:mm", Locale.US).format(Date(session.finishedAtMs)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricStatCard("Volume", FitnessCalculators.formatVolume(session.totalVolumeKg, prefs.weightUnit), MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                    MetricStatCard("Duration", FitnessCalculators.formatDurationShort(session.durationSeconds), EmeraldPr, modifier = Modifier.weight(1f))
                }
            }
            if (session.notes.isNotBlank()) {
                item {
                    Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(session.notes, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(14.dp))
                    }
                }
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = { vm.duplicateSessionToWorkout(session) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Repeat Workout")
                    }
                    FilledTonalButton(onClick = { vm.createRoutineFromSession(session) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Rounded.AddBox, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save Routine")
                    }
                }
            }
            items(exercises, key = { it.id }) { we ->
                val sets = allSets.filter { it.workoutExerciseId == we.id }.sortedBy { it.setOrder }
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(we.exerciseName, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(6.dp))
                        sets.forEachIndexed { i, s ->
                            val trackingType = TrackingType.fromNameSafe(
                                exerciseById[we.exerciseId]?.trackingType ?: "WEIGHT_AND_REPS"
                            )
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Set ${i + 1} (${s.setType})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    val performance = formatHistorySet(s, trackingType, prefs.weightUnit)
                                    Text(
                                        performance + if (s.isPr) " ★ PR" else "",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (s.isPr) EmeraldPr else MaterialTheme.colorScheme.onSurface
                                    )
                                    IconButton(
                                        onClick = {
                                            editingSet = s
                                            editSetWeight = prefs.weightUnit.fromKg(s.weightKg).let { if (it == 0.0) "" else String.format(Locale.US, "%.2f", it) }
                                            editSetReps = s.reps.takeIf { it > 0 }?.toString() ?: ""
                                            editSetDuration = s.durationSeconds.takeIf { it > 0 }?.toString() ?: ""
                                            editSetDistance = s.distanceMeters.takeIf { it > 0.0 }?.toString() ?: ""
                                            editSetRpe = s.rpe?.toString() ?: ""
                                            editSetRir = s.rir?.toString() ?: ""
                                            editSetNotes = s.notes
                                        },
                                        modifier = Modifier.size(34.dp)
                                    ) { Icon(Icons.Rounded.Edit, contentDescription = "Edit set", modifier = Modifier.size(17.dp)) }
                                    IconButton(
                                        onClick = { deleteSetCandidate = s },
                                        modifier = Modifier.size(34.dp)
                                    ) { Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete set", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(17.dp)) }
                                }
                            }
                            val effortDetails = buildList {
                                s.rpe?.let { add("RPE ${String.format(Locale.US, "%.1f", it)}") }
                                s.rir?.let { add("$it RIR") }
                            }.joinToString(" • ")
                            if (effortDetails.isNotBlank()) {
                                Text(
                                    effortDetails,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(start = 8.dp, bottom = 2.dp)
                                )
                            }
                            if (s.notes.isNotBlank()) {
                                Text(
                                    s.notes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(start = 8.dp, bottom = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (confirmDeleteWorkout) {
        AlertDialog(
            onDismissRequest = { confirmDeleteWorkout = false },
            title = { Text("Delete workout permanently?") },
            text = { Text("This removes the workout, its exercises and sets. Personal records affected by this workout will be recalculated from your remaining history.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        vm.deleteSession(session.id)
                        confirmDeleteWorkout = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete workout") }
            },
            dismissButton = { TextButton(onClick = { confirmDeleteWorkout = false }) { Text("Cancel") } }
        )
    }

    val activeSetEditor = editingSet
    if (activeSetEditor != null) {
        val editorExercise = exercises.firstOrNull { it.id == activeSetEditor.workoutExerciseId }
        val editorTracking = TrackingType.fromNameSafe(
            editorExercise?.let { exerciseById[it.exerciseId]?.trackingType } ?: "WEIGHT_AND_REPS"
        )
        AlertDialog(
            onDismissRequest = { editingSet = null },
            title = { Text("Edit Set") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    when (editorTracking) {
                        TrackingType.WEIGHT_AND_REPS -> {
                            OutlinedTextField(editSetWeight, { editSetWeight = it }, label = { Text("Weight (${prefs.weightUnit.label})") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(editSetReps, { editSetReps = it }, label = { Text("Reps") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        }
                        TrackingType.REPS_ONLY, TrackingType.BODYWEIGHT -> OutlinedTextField(editSetReps, { editSetReps = it }, label = { Text("Reps") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        TrackingType.ASSISTED_BODYWEIGHT -> {
                            OutlinedTextField(editSetWeight, { editSetWeight = it }, label = { Text("Assistance (${prefs.weightUnit.label})") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(editSetReps, { editSetReps = it }, label = { Text("Reps") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        }
                        TrackingType.DURATION -> OutlinedTextField(editSetDuration, { editSetDuration = it }, label = { Text("Duration (seconds)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        TrackingType.DISTANCE -> OutlinedTextField(editSetDistance, { editSetDistance = it }, label = { Text("Distance (meters)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        TrackingType.WEIGHT_AND_DURATION -> {
                            OutlinedTextField(editSetWeight, { editSetWeight = it }, label = { Text("Weight (${prefs.weightUnit.label})") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(editSetDuration, { editSetDuration = it }, label = { Text("Duration (seconds)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        }
                        TrackingType.CARDIO -> {
                            OutlinedTextField(editSetDuration, { editSetDuration = it }, label = { Text("Duration (seconds)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(editSetDistance, { editSetDistance = it }, label = { Text("Distance (meters)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        }
                    }
                    OutlinedTextField(editSetRpe, { editSetRpe = it }, label = { Text("RPE (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(editSetRir, { editSetRir = it }, label = { Text("RIR (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(editSetNotes, { editSetNotes = it }, label = { Text("Set notes") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    vm.updateHistorySet(
                        activeSetEditor.copy(
                            weightKg = editSetWeight.toDoubleOrNull()?.let { prefs.weightUnit.toKg(it) } ?: activeSetEditor.weightKg,
                            reps = editSetReps.toIntOrNull() ?: activeSetEditor.reps,
                            durationSeconds = editSetDuration.toIntOrNull() ?: activeSetEditor.durationSeconds,
                            distanceMeters = editSetDistance.toDoubleOrNull() ?: activeSetEditor.distanceMeters,
                            rpe = editSetRpe.toDoubleOrNull(),
                            rir = editSetRir.toIntOrNull(),
                            notes = editSetNotes.trim()
                        )
                    )
                    editingSet = null
                }) { Text("Save Set") }
            },
            dismissButton = { TextButton(onClick = { editingSet = null }) { Text("Cancel") } }
        )
    }

    val setToDelete = deleteSetCandidate
    if (setToDelete != null) {
        AlertDialog(
            onDismissRequest = { deleteSetCandidate = null },
            title = { Text("Delete set?") },
            text = { Text("This permanently removes this set from the workout and recalculates workout totals and personal records.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        vm.deleteHistorySet(setToDelete)
                        deleteSetCandidate = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { deleteSetCandidate = null }) { Text("Cancel") } }
        )
    }

    if (editing) {
        AlertDialog(
            onDismissRequest = { editing = false },
            title = { Text("Edit Workout") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = editTitle, onValueChange = { editTitle = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = editNotes, onValueChange = { editNotes = it }, label = { Text("Notes") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = { vm.updateSession(session, editTitle, editNotes); editing = false }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editing = false }) { Text("Cancel") } }
        )
    }
}


private fun formatHistorySet(
    set: com.example.data.local.WorkoutSetEntity,
    trackingType: TrackingType,
    weightUnit: com.example.domain.WeightUnit
): String {
    val weight = FitnessCalculators.formatWeight(set.weightKg, weightUnit)
    val duration = FitnessCalculators.formatDurationShort(set.durationSeconds.toLong())
    val distanceKm = set.distanceMeters / 1000.0
    val distance = if (distanceKm >= 1.0) {
        String.format(Locale.US, "%.2f km", distanceKm)
    } else {
        String.format(Locale.US, "%.0f m", set.distanceMeters)
    }
    return when (trackingType) {
        TrackingType.WEIGHT_AND_REPS -> "$weight × ${set.reps}"
        TrackingType.REPS_ONLY -> "${set.reps} reps"
        TrackingType.BODYWEIGHT -> "Bodyweight × ${set.reps}"
        TrackingType.ASSISTED_BODYWEIGHT -> "Assisted ($weight) × ${set.reps}"
        TrackingType.DURATION -> duration
        TrackingType.DISTANCE -> distance
        TrackingType.WEIGHT_AND_DURATION -> "$weight × $duration"
        TrackingType.CARDIO -> listOf(duration, distance).filter { it.isNotBlank() }.joinToString(" • ")
    }
}
