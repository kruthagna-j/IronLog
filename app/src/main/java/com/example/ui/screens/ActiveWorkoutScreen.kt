package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.ActiveExerciseEntity
import com.example.data.local.ExerciseEntity
import com.example.data.local.ActiveSetEntity
import com.example.domain.FitnessCalculators
import com.example.domain.CircuitMemberRoundState
import com.example.domain.CircuitProgressCalculator
import com.example.domain.SetType
import com.example.domain.TrackingType
import com.example.ui.IronLogViewModel
import com.example.ui.MainTab
import com.example.ui.ModalRoute
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.supersetColor
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.EmeraldPr
import com.example.ui.theme.MetricStyle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class CircuitRoundProgress(
    val groupId: String,
    val roundsCompleted: Int,
    val roundsTotal: Int,
    val exercisesCompletedThisRound: Int,
    val exerciseCount: Int,
    val nextExerciseId: String?,
    val nextExerciseName: String?
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveWorkoutScreen(vm: IronLogViewModel) {
    BackHandler { vm.popModal() }
    val active by vm.activeWorkout.collectAsState()
    val exercises by vm.activeExercises.collectAsState()
    val allSets by vm.activeSets.collectAsState()
    val prefs by vm.prefs.collectAsState()
    val livePr by vm.livePrAlert.collectAsState()
    val exerciseLibrary by vm.exercises.collectAsState()

    var nowMs by remember { mutableStateOf(System.currentTimeMillis()) }
    var showDiscardDialog by remember { mutableStateOf(false) }
    var showFinishDialog by remember { mutableStateOf(false) }
    var showTitleEdit by remember { mutableStateOf(false) }
    var titleInput by remember { mutableStateOf("") }
    var replaceTarget by remember { mutableStateOf<ActiveExerciseEntity?>(null) }
    var replaceSearch by remember { mutableStateOf("") }
    val workoutListState = rememberLazyListState()
    val workoutScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val w = active
    if (w == null) {
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background), contentAlignment = Alignment.Center) {
            EmptyStatePanel(
                icon = Icons.Rounded.FitnessCenter,
                title = "No Active Workout",
                description = "Start an empty workout or pick a routine to begin logging.",
                actionLabel = "Go Back",
                onAction = { vm.popModal() }
            )
        }
        return
    }

    // Rest timer alert check
    val restRemainingSec = if (w.restTimerEndMs > 0L) ((w.restTimerEndMs - nowMs) / 1000L).coerceAtLeast(0L) else 0L
    val pausedLive = w.pausedAccumulatedMs + if (w.isPaused && w.lastPausedAtMs > 0L) (nowMs - w.lastPausedAtMs) else 0L
    val elapsedSec = ((nowMs - w.startedAtMs - pausedLive) / 1000L).coerceAtLeast(0L)
    val completedSets = remember(allSets) { allSets.filter { it.isCompleted } }
    val weightedExerciseIds = remember(exercises) {
        exercises.filter { TrackingType.fromNameSafe(it.trackingType) == TrackingType.WEIGHT_AND_REPS }
            .map { it.id }.toSet()
    }
    val circuitRoundProgress = remember(exercises, allSets) {
        exercises.mapNotNull { it.supersetGroupId?.takeIf { groupId -> groupId.startsWith("CIR") } }
            .distinct()
            .mapNotNull { groupId ->
                val members = exercises.filter { it.supersetGroupId == groupId }
                if (members.size < 2) return@mapNotNull null
                val memberStates = members.map { member ->
                    val workingSets = allSets.filter {
                        it.activeExerciseId == member.id && it.setType != "WARMUP"
                    }
                    CircuitMemberRoundState(
                        exerciseId = member.id,
                        exerciseName = member.exerciseName,
                        workingSetCount = workingSets.size,
                        completedWorkingSetCount = workingSets.count { it.isCompleted }
                    )
                }
                val progress = CircuitProgressCalculator.calculate(memberStates)
                    ?: return@mapNotNull null
                CircuitRoundProgress(
                    groupId = groupId,
                    roundsCompleted = progress.roundsCompleted,
                    roundsTotal = progress.roundsTotal,
                    exercisesCompletedThisRound = progress.exercisesCompletedThisRound,
                    exerciseCount = progress.exerciseCount,
                    nextExerciseId = progress.nextExerciseId,
                    nextExerciseName = progress.nextExerciseName
                )
            }
    }
    val supersetGroups = remember(exercises) { exercises.mapNotNull { it.supersetGroupId }.distinct().sorted() }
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
    val totalVolumeKg = remember(completedSets, weightedExerciseIds) {
        completedSets.filter {
            it.activeExerciseId in weightedExerciseIds && it.setType != "WARMUP"
        }.sumOf { it.weightKg * it.reps }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column(modifier = Modifier.clickable { titleInput = w.title; showTitleEdit = true }) {
                        Text(w.title, style = MaterialTheme.typography.titleLarge, maxLines = 1)
                        Text(
                            if (w.isPaused) "PAUSED • ${FitnessCalculators.formatDuration(elapsedSec)}"
                            else FitnessCalculators.formatDuration(elapsedSec),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (w.isPaused) AmberWarm else MaterialTheme.colorScheme.primary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { vm.popModal() }) {
                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Minimize workout")
                    }
                },
                actions = {
                    IconButton(onClick = { vm.updateActiveMeta(isPaused = !w.isPaused) }) {
                        Icon(if (w.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause, contentDescription = "Pause/Resume")
                    }
                    IconButton(onClick = { vm.pushModal(ModalRoute.Calculators) }) {
                        Icon(Icons.Rounded.Calculate, contentDescription = "Plate Calculator")
                    }
                    Button(
                        onClick = { showFinishDialog = true },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPr),
                        modifier = Modifier.padding(end = 8.dp).testTag("finish_workout_button")
                    ) {
                        Text("Finish", fontWeight = FontWeight.Bold)
                    }
                }
            )
        },
        bottomBar = {
            Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
                // Live Rest Timer Floating Bar
                AnimatedVisibility(visible = w.restTimerEndMs > 0L && restRemainingSec > 0L) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        tonalElevation = 6.dp,
                        modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.primary)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text(FitnessCalculators.formatDuration(restRemainingSec), style = MetricStyle, color = MaterialTheme.colorScheme.primary)
                                    Text(w.restTimerExerciseName, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                TextButton(onClick = { vm.adjustRestTimer(-15) }) { Text("-15s") }
                                TextButton(onClick = { vm.adjustRestTimer(15) }) { Text("+15s") }
                                FilledTonalButton(onClick = { vm.clearRestTimer() }) { Text("Skip") }
                            }
                        }
                    }
                }

                // Bottom Stats Strip
                Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 4.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Volume", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(FitnessCalculators.formatVolume(totalVolumeKg, prefs.weightUnit), style = MaterialTheme.typography.titleMedium)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Sets", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${completedSets.size}/${allSets.size}", style = MaterialTheme.typography.titleMedium)
                        }
                        TextButton(onClick = { showDiscardDialog = true }) {
                            Text("Discard", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding).background(MaterialTheme.colorScheme.background)) {
            LazyColumn(
                state = workoutListState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Live PR Toast
                livePr?.let { (exName, detail) ->
                    item {
                        Surface(
                            color = EmeraldPr,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondary)
                                Spacer(Modifier.width(10.dp))
                                Text("NEW PR! $exName — $detail", color = MaterialTheme.colorScheme.onSecondary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Circuit round tracker: one completed working set per member advances the round.
                items(circuitRoundProgress, key = { it.groupId }) { circuit ->
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Circuit ${circuit.groupId.removePrefix("CIR")}", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    if (circuit.roundsTotal == 0) "Add working sets" else if (circuit.roundsCompleted >= circuit.roundsTotal) "Complete" else "Round ${circuit.roundsCompleted + 1} / ${circuit.roundsTotal}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                "${circuit.exercisesCompletedThisRound} of ${circuit.exerciseCount} exercises completed in this round • ${circuit.roundsCompleted} full rounds completed",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                "Complete one working set for every exercise in the circuit to advance the round.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (circuit.nextExerciseId != null && circuit.nextExerciseName != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Next: ${circuit.nextExerciseName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    TextButton(onClick = {
                                        val exerciseIndex = exercises.indexOfFirst { it.id == circuit.nextExerciseId }
                                        if (exerciseIndex >= 0) {
                                            workoutScope.launch {
                                                workoutListState.animateScrollToItem(circuitRoundProgress.size + 1 + exerciseIndex)
                                            }
                                        }
                                    }) {
                                        Icon(Icons.Rounded.SkipNext, contentDescription = null)
                                        Spacer(Modifier.width(4.dp))
                                        Text("Go to exercise")
                                    }
                                }
                            } else if (circuit.roundsTotal > 0) {
                                Text(
                                    "All circuit rounds are complete.",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                // Workout notes
                item {
                    OutlinedTextField(
                        value = w.notes,
                        onValueChange = { vm.updateActiveMeta(notes = it) },
                        placeholder = { Text("Workout notes (mood, energy, cues)...") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (exercises.isEmpty()) {
                    item {
                        EmptyStatePanel(
                            icon = Icons.Rounded.AddCircleOutline,
                            title = "Add your first exercise",
                            description = "Pick one or multiple exercises from the library using the interactive anatomy selector.",
                            actionLabel = "Add Exercises",
                            onAction = {
                                vm.startSelectionMode("ACTIVE_WORKOUT")
                                vm.popModal()
                                vm.selectTab(MainTab.EXERCISES)
                            }
                        )
                    }
                } else {
                    itemsIndexed(exercises, key = { _, ex -> ex.id }) { idx, ex ->
                        val exSets = allSets.filter { it.activeExerciseId == ex.id }.sortedBy { it.setOrder }
                        ActiveExerciseCard(
                            exercise = ex,
                            sets = exSets,
                            availableSupersetGroups = supersetGroups,
                            newSupersetGroupId = nextSupersetGroupId,
                            newCircuitGroupId = nextCircuitGroupId,
                            unitLabel = prefs.weightUnit.label,
                            toDisplayWeight = { prefs.weightUnit.fromKg(it) },
                            fromDisplayWeight = { prefs.weightUnit.toKg(it) },
                            canMoveUp = idx > 0,
                            canMoveDown = idx < exercises.lastIndex,
                            onAddSet = { vm.addSet(ex) },
                            onUpdateSet = { vm.updateSet(it) },
                            onToggleComplete = { s -> vm.toggleSetComplete(ex, s) },
                            onDuplicateSet = { vm.duplicateSet(it) },
                            onDeleteSet = { vm.deleteSet(it.id) },
                            onMoveUp = { vm.moveActiveExercise(ex.id, -1) },
                            onMoveDown = { vm.moveActiveExercise(ex.id, 1) },
                            onUpdateSuperset = { gid -> vm.updateActiveExercise(ex.copy(supersetGroupId = gid)) },
                            onUpdateRest = { sec -> vm.updateActiveExercise(ex.copy(restSeconds = sec)) },
                            onStartRest = { vm.startManualRestTimer(ex.restSeconds, ex.exerciseName) },
                            onDeleteExercise = { vm.deleteActiveExercise(ex.id) },
                            onReplaceExercise = { replaceTarget = ex; replaceSearch = "" },
                            onOpenDetail = { vm.pushModal(ModalRoute.ExerciseDetail(ex.exerciseId)) }
                        )
                    }
                }

                // Add Exercise Button
                item {
                    FilledTonalButton(
                        onClick = {
                            vm.startSelectionMode("ACTIVE_WORKOUT")
                            vm.popModal()
                            vm.selectTab(MainTab.EXERCISES)
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("active_add_exercise_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Add Exercises (Multi-Select)")
                    }
                }

                // Manual Rest Timer Presets
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Rest:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        listOf(60, 90, 120, 180).forEach { sec ->
                            AssistChip(
                                onClick = { vm.startManualRestTimer(sec, "Manual Timer") },
                                label = { Text("${sec}s") }
                            )
                        }
                    }
                }
            }
        }
    }

    if (replaceTarget != null) {
        val target = replaceTarget!!
        val candidates = remember(exerciseLibrary, replaceSearch, target.exerciseId) {
            exerciseLibrary.filter { it.id != target.exerciseId }
                .filter { replaceSearch.isBlank() || it.name.contains(replaceSearch, ignoreCase = true) || it.primaryMusclesCsv.contains(replaceSearch, ignoreCase = true) }
                .sortedBy { it.name }
        }
        AlertDialog(
            onDismissRequest = { replaceTarget = null },
            title = { Text("Replace ${target.exerciseName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Choose a replacement. Existing set values and completion flags will be reset to prevent carrying numbers across different exercises.", style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = replaceSearch,
                        onValueChange = { replaceSearch = it },
                        placeholder = { Text("Search exercises or muscles") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                        itemsIndexed(candidates, key = { _, item -> item.id }) { _, item ->
                            TextButton(
                                onClick = {
                                    vm.substituteActiveExercise(target.id, item)
                                    replaceTarget = null
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.fillMaxWidth()) {
                                    Text(item.name, color = MaterialTheme.colorScheme.onSurface)
                                    Text("${item.equipment} • ${item.primaryMusclesCsv}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        if (candidates.isEmpty()) {
                            item { Text("No matching exercises.", modifier = Modifier.padding(12.dp), color = MaterialTheme.colorScheme.onSurfaceVariant) }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { replaceTarget = null }) { Text("Cancel") } }
        )
    }

    if (showTitleEdit) {
        AlertDialog(
            onDismissRequest = { showTitleEdit = false },
            title = { Text("Workout Title") },
            text = { OutlinedTextField(value = titleInput, onValueChange = { titleInput = it }, singleLine = true, modifier = Modifier.fillMaxWidth()) },
            confirmButton = { Button(onClick = { vm.updateActiveMeta(title = titleInput.ifBlank { w.title }); showTitleEdit = false }) { Text("Save") } },
            dismissButton = { TextButton(onClick = { showTitleEdit = false }) { Text("Cancel") } }
        )
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text("Discard Workout?") },
            text = { Text("All sets logged in this active session will be permanently deleted.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = { showDiscardDialog = false; vm.discardWorkout() }
                ) { Text("Discard") }
            },
            dismissButton = { TextButton(onClick = { showDiscardDialog = false }) { Text("Keep Training") } }
        )
    }

    if (showFinishDialog) {
        AlertDialog(
            onDismissRequest = { showFinishDialog = false },
            title = { Text("Finish Workout?") },
            text = {
                Text("Save ${completedSets.size} completed set(s) and ${FitnessCalculators.formatVolume(totalVolumeKg, prefs.weightUnit)} to your history and check for Personal Records.")
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPr),
                    onClick = { showFinishDialog = false; vm.finishWorkout() }
                ) { Text("Finish & Save") }
            },
            dismissButton = { TextButton(onClick = { showFinishDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun ActiveExerciseCard(
    exercise: ActiveExerciseEntity,
    sets: List<ActiveSetEntity>,
    availableSupersetGroups: List<String>,
    newSupersetGroupId: String,
    newCircuitGroupId: String,
    unitLabel: String,
    toDisplayWeight: (Double) -> Double,
    fromDisplayWeight: (Double) -> Double,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onAddSet: () -> Unit,
    onUpdateSet: (ActiveSetEntity) -> Unit,
    onToggleComplete: (ActiveSetEntity) -> Unit,
    onDuplicateSet: (ActiveSetEntity) -> Unit,
    onDeleteSet: (ActiveSetEntity) -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onUpdateSuperset: (String?) -> Unit,
    onUpdateRest: (Int) -> Unit,
    onStartRest: () -> Unit,
    onDeleteExercise: () -> Unit,
    onReplaceExercise: () -> Unit,
    onOpenDetail: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
    val sColor = supersetColor(exercise.supersetGroupId)

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(if (sColor != null) 2.dp else 1.dp, sColor ?: MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f).clickable(onClick = onOpenDetail)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(exercise.exerciseName, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        if (exercise.supersetGroupId != null) {
                            Surface(color = (sColor ?: MaterialTheme.colorScheme.tertiary).copy(alpha = 0.2f), shape = RoundedCornerShape(6.dp)) {
                                Text(if (exercise.supersetGroupId.startsWith("CIR")) "Circuit ${exercise.supersetGroupId.removePrefix("CIR")}" else "Superset ${exercise.supersetGroupId}", style = MaterialTheme.typography.labelSmall, color = sColor ?: MaterialTheme.colorScheme.tertiary, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                            }
                        }
                    }
                    Text("Rest ${exercise.restSeconds}s • Tap for instructions", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row {
                    IconButton(onClick = onStartRest) {
                        Icon(Icons.Rounded.Timer, contentDescription = "Start rest timer", modifier = Modifier.size(20.dp))
                    }
                    Box {
                        IconButton(onClick = { menuOpen = true }) {
                            Icon(Icons.Rounded.MoreVert, contentDescription = "Exercise options")
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            if (canMoveUp) DropdownMenuItem(text = { Text("Move Up") }, onClick = { menuOpen = false; onMoveUp() })
                            if (canMoveDown) DropdownMenuItem(text = { Text("Move Down") }, onClick = { menuOpen = false; onMoveDown() })
                            DropdownMenuItem(
                                text = { Text("Start new superset ($newSupersetGroupId)") },
                                onClick = { menuOpen = false; onUpdateSuperset(newSupersetGroupId) }
                            )
                            DropdownMenuItem(
                                text = { Text("Start new circuit ($newCircuitGroupId)") },
                                onClick = { menuOpen = false; onUpdateSuperset(newCircuitGroupId) }
                            )
                            availableSupersetGroups.filter { it != exercise.supersetGroupId }.forEach { groupId ->
                                DropdownMenuItem(
                                    text = { Text(if (groupId.startsWith("CIR")) "Join circuit ${groupId.removePrefix("CIR")}" else "Join superset $groupId") },
                                    onClick = { menuOpen = false; onUpdateSuperset(groupId) }
                                )
                            }
                            if (exercise.supersetGroupId != null) {
                                DropdownMenuItem(text = { Text("Remove from group") }, onClick = { menuOpen = false; onUpdateSuperset(null) })
                            }
                            DropdownMenuItem(text = { Text("Rest: 60s") }, onClick = { menuOpen = false; onUpdateRest(60) })
                            DropdownMenuItem(text = { Text("Rest: 120s") }, onClick = { menuOpen = false; onUpdateRest(120) })
                            DropdownMenuItem(text = { Text("Replace Exercise") }, onClick = { menuOpen = false; onReplaceExercise() })
                            DropdownMenuItem(text = { Text("Remove Exercise", color = MaterialTheme.colorScheme.error) }, onClick = { menuOpen = false; onDeleteExercise() })
                        }
                    }
                }
            }

            if (exercise.notes.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(exercise.notes, style = MaterialTheme.typography.bodySmall, color = AmberWarm)
            }
            sets.firstOrNull()?.previousSummary?.takeIf { it.isNotBlank() }?.let { previous ->
                Spacer(Modifier.height(6.dp))
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(Modifier.padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(6.dp))
                        Column {
                            Text("LAST TIME", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Text(previous, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Tracking-mode-aware column headers.
            val tracking = TrackingType.fromNameSafe(exercise.trackingType)
            val showWeight = tracking == TrackingType.WEIGHT_AND_REPS ||
                tracking == TrackingType.ASSISTED_BODYWEIGHT ||
                tracking == TrackingType.WEIGHT_AND_DURATION
            val showReps = tracking == TrackingType.WEIGHT_AND_REPS ||
                tracking == TrackingType.REPS_ONLY ||
                tracking == TrackingType.BODYWEIGHT ||
                tracking == TrackingType.ASSISTED_BODYWEIGHT
            val showDuration = tracking == TrackingType.DURATION ||
                tracking == TrackingType.WEIGHT_AND_DURATION ||
                tracking == TrackingType.CARDIO
            val showDistance = tracking == TrackingType.DISTANCE || tracking == TrackingType.CARDIO

            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("SET", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(40.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (showWeight) Text(
                    if (tracking == TrackingType.ASSISTED_BODYWEIGHT) "ASSIST" else unitLabel.uppercase(),
                    style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (showReps) Text("REPS", style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(0.85f), color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (showDuration) Text("SEC", style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(0.85f), color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (showDistance) Text("METERS", style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(0.9f), color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("RPE", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(46.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.width(48.dp))
            }
            Spacer(Modifier.height(4.dp))

            sets.forEachIndexed { idx, set ->
                ActiveSetRow(
                    index = idx + 1,
                    set = set,
                    trackingType = exercise.trackingType,
                    toDisplayWeight = toDisplayWeight,
                    fromDisplayWeight = fromDisplayWeight,
                    onUpdate = onUpdateSet,
                    onToggleComplete = { onToggleComplete(set) },
                    onDuplicate = { onDuplicateSet(set) },
                    onDelete = { onDeleteSet(set) }
                )
            }

            Spacer(Modifier.height(8.dp))
            FilledTonalButton(
                onClick = onAddSet,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Add Set")
            }
        }
    }
}

@Composable
private fun ActiveSetRow(
    index: Int,
    set: ActiveSetEntity,
    trackingType: String,
    toDisplayWeight: (Double) -> Double,
    fromDisplayWeight: (Double) -> Double,
    onUpdate: (ActiveSetEntity) -> Unit,
    onToggleComplete: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit
) {
    val displayW = toDisplayWeight(set.weightKg)
    var weightText by remember(set.id, set.weightKg) {
        mutableStateOf(if (displayW <= 0.0) "" else if (displayW % 1.0 == 0.0) displayW.toInt().toString() else String.format(java.util.Locale.US, "%.1f", displayW))
    }
    var repsText by remember(set.id, set.reps) {
        mutableStateOf(if (set.reps <= 0) "" else set.reps.toString())
    }
    var durationText by remember(set.id, set.durationSeconds) {
        mutableStateOf(if (set.durationSeconds <= 0) "" else set.durationSeconds.toString())
    }
    var distanceText by remember(set.id, set.distanceMeters) {
        mutableStateOf(if (set.distanceMeters <= 0.0) "" else String.format(java.util.Locale.US, "%.2f", set.distanceMeters))
    }
    val tracking = TrackingType.fromNameSafe(trackingType)
    val showWeight = tracking == TrackingType.WEIGHT_AND_REPS ||
        tracking == TrackingType.ASSISTED_BODYWEIGHT ||
        tracking == TrackingType.WEIGHT_AND_DURATION
    val showReps = tracking == TrackingType.WEIGHT_AND_REPS ||
        tracking == TrackingType.REPS_ONLY ||
        tracking == TrackingType.BODYWEIGHT ||
        tracking == TrackingType.ASSISTED_BODYWEIGHT
    val showDuration = tracking == TrackingType.DURATION ||
        tracking == TrackingType.WEIGHT_AND_DURATION ||
        tracking == TrackingType.CARDIO
    val showDistance = tracking == TrackingType.DISTANCE || tracking == TrackingType.CARDIO
    var rpeText by remember(set.id, set.rpe) {
        mutableStateOf(set.rpe?.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() } ?: "")
    }
    var setTypeMenu by remember { mutableStateOf(false) }
    val sType = SetType.fromNameSafe(set.setType)

    val rowBg = if (set.isCompleted) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
    else MaterialTheme.colorScheme.background.copy(alpha = 0.4f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .background(rowBg, RoundedCornerShape(10.dp))
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Set Number / Type badge picker
        Box {
            Surface(
                color = when (sType) {
                    SetType.WARMUP -> AmberWarm.copy(alpha = 0.25f)
                    SetType.DROP -> MaterialTheme.colorScheme.tertiaryContainer
                    SetType.FAILURE -> MaterialTheme.colorScheme.errorContainer
                    else -> MaterialTheme.colorScheme.surfaceVariant
                },
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .width(40.dp)
                    .height(38.dp)
                    .clickable { setTypeMenu = true }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = if (sType == SetType.NORMAL) "$index" else sType.code,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
            DropdownMenu(expanded = setTypeMenu, onDismissRequest = { setTypeMenu = false }) {
                SetType.entries.forEach { t ->
                    DropdownMenuItem(text = { Text("${t.code} — ${t.displayName}") }, onClick = { setTypeMenu = false; onUpdate(set.copy(setType = t.name)) })
                }
                HorizontalDivider()
                DropdownMenuItem(text = { Text("Duplicate Set") }, onClick = { setTypeMenu = false; onDuplicate() })
                DropdownMenuItem(text = { Text("Delete Set", color = MaterialTheme.colorScheme.error) }, onClick = { setTypeMenu = false; onDelete() })
            }
        }

        if (showWeight) {
            OutlinedTextField(
                value = weightText,
                onValueChange = { v ->
                    weightText = v
                    val d = v.toDoubleOrNull() ?: 0.0
                    onUpdate(set.copy(weightKg = fromDisplayWeight(d.coerceAtLeast(0.0))))
                },
                placeholder = { Text("0") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )
        }

        if (showReps) {
            OutlinedTextField(
                value = repsText,
                onValueChange = { v ->
                    repsText = v
                    onUpdate(set.copy(reps = v.toIntOrNull()?.coerceIn(0, 999) ?: 0))
                },
                placeholder = { Text("0") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(0.85f)
            )
        }

        if (showDuration) {
            OutlinedTextField(
                value = durationText,
                onValueChange = { v ->
                    durationText = v
                    onUpdate(set.copy(durationSeconds = v.toIntOrNull()?.coerceIn(0, 86400) ?: 0))
                },
                placeholder = { Text("sec") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(0.85f)
            )
        }

        if (showDistance) {
            OutlinedTextField(
                value = distanceText,
                onValueChange = { v ->
                    distanceText = v
                    onUpdate(set.copy(distanceMeters = (v.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 1_000_000.0)))
                },
                placeholder = { Text("m") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(0.9f)
            )
        }

        // RPE input
        OutlinedTextField(
            value = rpeText,
            onValueChange = { v ->
                rpeText = v
                val parsed = v.toDoubleOrNull()?.takeIf { it in 1.0..10.0 }
                onUpdate(set.copy(rpe = parsed))
            },
            placeholder = { Text("-") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.width(50.dp)
        )

        // Complete toggle
        IconButton(
            onClick = onToggleComplete,
            modifier = Modifier.testTag("complete_set_${set.id}")
        ) {
            Icon(
                imageVector = if (set.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = "Complete set",
                tint = if (set.isCompleted) EmeraldPr else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}
