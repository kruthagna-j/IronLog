package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.domain.*
import com.example.ui.IronLogViewModel
import com.example.ui.ModalRoute
import com.example.ui.components.LineProgressionChart
import com.example.ui.theme.EmeraldPr
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExerciseDetailScreen(exerciseId: String, vm: IronLogViewModel) {
    BackHandler { vm.popModal() }
    val exercises by vm.exercises.collectAsState()
    val prefs by vm.prefs.collectAsState()
    val prs by vm.personalRecords.collectAsState()
    val workoutExercises by vm.workoutExercises.collectAsState()
    val workoutSets by vm.workoutSets.collectAsState()
    val sessions by vm.sessions.collectAsState()

    val exercise = remember(exercises, exerciseId) { exercises.firstOrNull { it.id == exerciseId } }
    if (exercise == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Exercise not found")
        }
        return
    }

    var noteText by remember(exercise.id, exercise.pinnedNote) { mutableStateOf(exercise.pinnedNote) }
    val exercisePrs = remember(prs, exerciseId) { prs.filter { it.exerciseId == exerciseId } }
    val sessionMap = remember(sessions) { sessions.associateBy { it.id } }

    val historyEntries = remember(workoutExercises, workoutSets, sessions, exerciseId) {
        workoutExercises.filter { it.exerciseId == exerciseId }
            .mapNotNull { we ->
                val sess = sessionMap[we.sessionId] ?: return@mapNotNull null
                val sets = workoutSets.filter { it.workoutExerciseId == we.id && it.isCompleted }
                Triple(sess, we, sets)
            }
            .sortedByDescending { it.first.finishedAtMs }
    }

    val e1rmChartPoints = remember(historyEntries, prefs.weightUnit) {
        historyEntries.reversed().mapNotNull { (sess, _, sets) ->
            val best = sets.maxOfOrNull { FitnessCalculators.estimateOneRepMax(it.weightKg, it.reps) } ?: 0.0
            if (best <= 0.0) null else {
                SimpleDateFormat("M/d", Locale.US).format(Date(sess.finishedAtMs)) to prefs.weightUnit.fromKg(best)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(exercise.name, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = { vm.popModal() }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { vm.toggleFavorite(exercise.id, exercise.isFavorite) }) {
                        Icon(
                            if (exercise.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                            contentDescription = "Favorite",
                            tint = if (exercise.isFavorite) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = { vm.duplicateExercise(exercise) }) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Duplicate exercise")
                    }
                    if (exercise.isCustom) {
                        IconButton(onClick = { vm.pushModal(ModalRoute.CreateCustomExercise(exercise.id)) }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit custom exercise")
                        }
                        IconButton(onClick = { vm.deleteCustomExercise(exercise.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete custom exercise", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            )
        },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 4.dp) {
                Button(
                    onClick = {
                        vm.startSelectionMode("ACTIVE_WORKOUT", exercise.id)
                        vm.addSelectedToActiveWorkout()
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(16.dp)
                        .height(50.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Add to Active Workout")
                }
            }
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
            // Badges: Equipment, Difficulty, Tracking
            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    AssistChip(onClick = {}, label = { Text(Equipment.fromNameSafe(exercise.equipment).displayName) })
                    AssistChip(onClick = {}, label = { Text(Difficulty.fromNameSafe(exercise.difficulty).displayName) })
                    AssistChip(onClick = {}, label = { Text(TrackingType.fromNameSafe(exercise.trackingType).displayName) })
                }
            }

            // Primary & Secondary Muscles
            item {
                DetailCard("Target Muscles") {
                    Text("Primary", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(4.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        exercise.primaryMuscles.forEach { m ->
                            SuggestionChip(onClick = {}, label = { Text(MuscleGroup.fromNameSafe(m)?.displayName ?: m) })
                        }
                    }
                    if (exercise.secondaryMuscles.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text("Secondary", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.height(4.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            exercise.secondaryMuscles.forEach { m ->
                                SuggestionChip(onClick = {}, label = { Text(MuscleGroup.fromNameSafe(m)?.displayName ?: m) })
                            }
                        }
                    }
                }
            }

            // Strength Progression Chart
            item {
                LineProgressionChart(
                    title = "Est. 1RM Progression",
                    points = e1rmChartPoints,
                    lineColor = EmeraldPr,
                    unitLabel = prefs.weightUnit.label
                )
            }

            // Personal Records
            if (exercisePrs.isNotEmpty()) {
                item {
                    DetailCard("Personal Records") {
                        RecordType.entries.forEach { type ->
                            val best = exercisePrs.filter { it.recordType == type.name }.maxByOrNull { it.value }
                            if (best != null) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        type.label + if (type.isEstimated) " (Est.)" else "",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    val formatted = when (type) {
                                        RecordType.MAX_REPS -> "${best.value.toInt()} reps"
                                        RecordType.BEST_SET_VOLUME, RecordType.BEST_SESSION_VOLUME ->
                                            FitnessCalculators.formatVolume(best.value, prefs.weightUnit)
                                        else -> FitnessCalculators.formatWeight(best.value, prefs.weightUnit)
                                    }
                                    Text(formatted, style = MaterialTheme.typography.labelLarge, color = EmeraldPr)
                                }
                            }
                        }
                    }
                }
            }

            // Form & Execution Instructions
            item {
                DetailCard("Starting Position") {
                    Text(exercise.startingPosition, style = MaterialTheme.typography.bodyMedium)
                }
            }
            item {
                DetailCard("Execution Steps") {
                    Text(exercise.instructions, style = MaterialTheme.typography.bodyMedium)
                }
            }
            item {
                DetailCard("Breathing & Common Mistakes") {
                    Text("Breathing: ${exercise.breathingCue}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.height(8.dp))
                    Text("Avoid: ${exercise.commonMistakes}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                }
            }

            // Pinned Exercise Note
            item {
                DetailCard("Pinned Exercise Note") {
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        placeholder = { Text("Bench angle, grip width, cues...") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )
                    Spacer(Modifier.height(8.dp))
                    FilledTonalButton(onClick = { vm.savePinnedNote(exercise.id, noteText) }) {
                        Text("Save Note")
                    }
                }
            }

            // Alternatives
            if (exercise.alternatives.isNotEmpty()) {
                item {
                    DetailCard("Alternatives") {
                        exercise.alternatives.forEach { altId ->
                            val alt = exercises.firstOrNull { it.id == altId }
                            if (alt != null) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { vm.pushModal(ModalRoute.ExerciseDetail(alt.id)) }
                                        .padding(vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(alt.name, style = MaterialTheme.typography.titleSmall)
                                    Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                                }
                            }
                        }
                    }
                }
            }

            // History
            if (historyEntries.isNotEmpty()) {
                item {
                    DetailCard("Recent History (${historyEntries.size})") {
                        historyEntries.take(8).forEach { (sess, _, sets) ->
                            val dateStr = SimpleDateFormat("MMM d, yyyy", Locale.US).format(Date(sess.finishedAtMs))
                            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                Text("${sess.title} • $dateStr", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                sets.forEachIndexed { idx, s ->
                                    Text(
                                        "Set ${idx + 1}: ${FitnessCalculators.formatWeight(s.weightKg, prefs.weightUnit)} × ${s.reps}" + if (s.isPr) "  ★ PR" else "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (s.isPr) EmeraldPr else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}
