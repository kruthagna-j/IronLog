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
                    IconButton(onClick = { vm.deleteSession(session.id) }) {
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
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Set ${i + 1} (${s.setType})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                val trackingType = TrackingType.fromNameSafe(
                                    exerciseById[we.exerciseId]?.trackingType ?: "WEIGHT_AND_REPS"
                                )
                                val performance = formatHistorySet(s, trackingType, prefs.weightUnit)
                                Text(
                                    performance + if (s.isPr) " ★ PR" else "",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (s.isPr) EmeraldPr else MaterialTheme.colorScheme.onSurface
                                )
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
