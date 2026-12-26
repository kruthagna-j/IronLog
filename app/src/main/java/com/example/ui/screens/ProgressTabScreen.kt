package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.domain.*
import com.example.ui.IronLogViewModel
import com.example.ui.ModalRoute
import com.example.ui.components.BarChartCard
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.LineProgressionChart
import com.example.ui.components.MetricStatCard
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.EmeraldPr
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressTabScreen(vm: IronLogViewModel) {
    val context = LocalContext.current
    val prefs by vm.prefs.collectAsState()
    val sessions by vm.sessions.collectAsState()
    val workoutExercises by vm.workoutExercises.collectAsState()
    val workoutSets by vm.workoutSets.collectAsState()
    val prs by vm.personalRecords.collectAsState()
    val measurements by vm.measurements.collectAsState()
    val photos by vm.photos.collectAsState()
    val exercises by vm.exercises.collectAsState()

    var activeSubTab by remember { mutableIntStateOf(0) }
    var historyQuery by remember { mutableStateOf("") }
    var showLogMeasurement by remember { mutableStateOf(false) }
    var selectedMetric by remember { mutableStateOf(BodyMetricType.BODY_WEIGHT) }
    var selectedPhotoCategory by remember { mutableStateOf(PhotoCategory.FRONT) }
    var prFilterMode by remember { mutableStateOf("ALL") } // ALL, ACTUAL, ESTIMATED
    var selectedStrengthExerciseId by remember { mutableStateOf<String?>(null) }
    var strengthExerciseMenuExpanded by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: Exception) {}
            vm.addProgressPhoto(selectedPhotoCategory, uri.toString())
        }
    }

    val nowMs = remember { System.currentTimeMillis() }
    val weeklySessions = remember(sessions, nowMs) { sessions.filter { it.finishedAtMs >= nowMs - 7L * 86_400_000L } }
    val monthlySessions = remember(sessions, nowMs) { sessions.filter { it.finishedAtMs >= nowMs - 30L * 86_400_000L } }
    val annualSessions = remember(sessions, nowMs) { sessions.filter { it.finishedAtMs >= nowMs - 365L * 86_400_000L } }
    val totalVolumeKg = remember(sessions) { sessions.sumOf { it.totalVolumeKg } }
    val totalDurationSec = remember(sessions) { sessions.sumOf { it.durationSeconds } }
    val weekStreak = remember(sessions) { FitnessCalculators.computeWeeklyStreak(sessions.map { it.finishedAtMs }) }

    // Real 6-week volume bars
    val weeklyVolumeBars = remember(sessions, prefs.weightUnit) {
        val cal = Calendar.getInstance()
        (5 downTo 0).map { weeksAgo ->
            cal.timeInMillis = System.currentTimeMillis() - weeksAgo * 7L * 86_400_000L
            val end = cal.timeInMillis
            val start = end - 7L * 86_400_000L
            val vol = sessions.filter { it.finishedAtMs in start..end }.sumOf { it.totalVolumeKg }
            val label = if (weeksAgo == 0) "Now" else "-${weeksAgo}w"
            label to prefs.weightUnit.fromKg(vol)
        }
    }

    // Real muscle group sets breakdown
    val muscleSetsBreakdown = remember(workoutExercises, workoutSets) {
        val counts = mutableMapOf<String, Int>()
        val setCountsByWe = workoutSets.filter { it.isCompleted && it.setType != "WARMUP" }
            .groupingBy { it.workoutExerciseId }.eachCount()
        workoutExercises.forEach { we ->
            val cnt = setCountsByWe[we.id] ?: 0
            if (cnt > 0) {
                val primary = we.primaryMusclesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.firstOrNull()
                val label = primary?.let { MuscleGroup.fromNameSafe(it)?.shortName } ?: return@forEach
                counts[label] = (counts[label] ?: 0) + cnt
            }
        }
        counts.entries.sortedByDescending { it.value }.take(6).map { it.key to it.value.toDouble() }
    }

    // Strength progression uses completed, non-warmup weighted sets only.
    val exerciseById = remember(exercises) { exercises.associateBy { it.id } }
    val completedSetsByWorkoutExercise = remember(workoutSets) { workoutSets.groupBy { it.workoutExerciseId } }
    val strengthExerciseOptions = remember(workoutExercises, completedSetsByWorkoutExercise, exerciseById) {
        workoutExercises.mapNotNull { workoutExercise ->
            val exercise = exerciseById[workoutExercise.exerciseId] ?: return@mapNotNull null
            if (TrackingType.fromNameSafe(exercise.trackingType) != TrackingType.WEIGHT_AND_REPS) return@mapNotNull null
            val hasEligibleSet = completedSetsByWorkoutExercise[workoutExercise.id].orEmpty().any {
                it.isCompleted && it.setType != "WARMUP" && it.weightKg > 0.0 && it.reps in 1..30
            }
            if (hasEligibleSet) exercise else null
        }.distinctBy { it.id }.sortedBy { it.name }
    }
    LaunchedEffect(strengthExerciseOptions) {
        if (selectedStrengthExerciseId == null || strengthExerciseOptions.none { it.id == selectedStrengthExerciseId }) {
            selectedStrengthExerciseId = strengthExerciseOptions.firstOrNull()?.id
        }
    }
    val selectedStrengthExercise = strengthExerciseOptions.firstOrNull { it.id == selectedStrengthExerciseId }
    val strengthProgressionPoints = remember(selectedStrengthExerciseId, workoutExercises, completedSetsByWorkoutExercise, sessions) {
        val rowsBySession = workoutExercises.filter { it.exerciseId == selectedStrengthExerciseId }.groupBy { it.sessionId }
        sessions.sortedBy { it.finishedAtMs }.mapNotNull { session ->
            val bestEstimate = rowsBySession[session.id].orEmpty()
                .flatMap { row ->
                    completedSetsByWorkoutExercise[row.id].orEmpty().filter {
                        it.isCompleted && it.setType != "WARMUP" && it.weightKg > 0.0 && it.reps in 1..30
                    }
                }
                .maxOfOrNull { FitnessCalculators.estimateOneRepMax(it.weightKg, it.reps) }
            bestEstimate?.let { SimpleDateFormat("M/d", Locale.US).format(Date(session.finishedAtMs)) to it }
        }
    }
    val strengthBestEstimate = strengthProgressionPoints.maxOfOrNull { it.second } ?: 0.0
    val strengthLatestEstimate = strengthProgressionPoints.lastOrNull()?.second ?: 0.0

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // Header + Sub-tabs
        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Progress", style = MaterialTheme.typography.headlineLarge)
                Row {
                    IconButton(onClick = { vm.pushModal(ModalRoute.Calculators) }) {
                        Icon(Icons.Rounded.Calculate, contentDescription = "Calculators")
                    }
                    IconButton(onClick = {
                        val report = "IronLog Training Report\n" +
                            "Total Workouts: ${sessions.size}\n" +
                            "This Week: ${weeklySessions.size} | Month: ${monthlySessions.size} | Year: ${annualSessions.size}\n" +
                            "Total Volume: ${FitnessCalculators.formatVolume(totalVolumeKg, prefs.weightUnit)}\n" +
                            "Weekly Streak: ${weekStreak} weeks\n" +
                            "Personal Records: ${prs.size}"
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, report)
                        }
                        context.startActivity(Intent.createChooser(intent, "Share Training Report"))
                    }) {
                        Icon(Icons.Rounded.Share, contentDescription = "Share Report")
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            PrimaryTabRow(selectedTabIndex = activeSubTab) {
                listOf("Overview", "History", "PRs", "Body").forEachIndexed { idx, title ->
                    Tab(selected = activeSubTab == idx, onClick = { activeSubTab = idx }, text = { Text(title) })
                }
            }
        }

        when (activeSubTab) {
            0 -> { // Overview & Analytics
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MetricStatCard("Total Workouts", sessions.size.toString(), MaterialTheme.colorScheme.primary, "${annualSessions.size} this year", Modifier.weight(1f))
                            MetricStatCard("Total Volume", FitnessCalculators.formatVolume(totalVolumeKg, prefs.weightUnit), EmeraldPr, "${monthlySessions.size} this mo.", Modifier.weight(1f))
                        }
                    }
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MetricStatCard("Time Trained", FitnessCalculators.formatDurationShort(totalDurationSec), AmberWarm, "${weekStreak}w streak", Modifier.weight(1f))
                            MetricStatCard("Personal Records", prs.size.toString(), MaterialTheme.colorScheme.secondary, "${prs.count { !it.isEstimated }} actual", Modifier.weight(1f))
                        }
                    }
                    item {
                        BarChartCard(
                            title = "Weekly Volume (${prefs.weightUnit.label})",
                            bars = weeklyVolumeBars,
                            barColor = MaterialTheme.colorScheme.primary,
                            valueFormatter = { if (it >= 1000) String.format(Locale.US, "%.1fk", it / 1000.0) else it.toInt().toString() }
                        )
                    }
                    if (muscleSetsBreakdown.isNotEmpty()) {
                        item {
                            BarChartCard(
                                title = "Working Sets by Muscle",
                                bars = muscleSetsBreakdown,
                                barColor = EmeraldPr,
                                valueFormatter = { it.toInt().toString() }
                            )
                        }
                    } else if (sessions.isEmpty()) {
                        item {
                            EmptyStatePanel(
                                icon = Icons.Rounded.BarChart,
                                title = "No analytics yet",
                                description = "All charts and muscle volume breakdowns are calculated strictly from your real completed workouts."
                            )
                        }
                    }

                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                        ) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Exercise Strength Progress", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Estimated 1RM from your best completed weighted set in each workout. Warm-ups and non-weighted tracking modes are excluded.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Box {
                                    OutlinedButton(
                                        onClick = { strengthExerciseMenuExpanded = true },
                                        enabled = strengthExerciseOptions.isNotEmpty(),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(selectedStrengthExercise?.name ?: "No weighted exercises logged", modifier = Modifier.weight(1f), maxLines = 1)
                                        Icon(Icons.Rounded.ArrowDropDown, contentDescription = "Choose exercise")
                                    }
                                    DropdownMenu(expanded = strengthExerciseMenuExpanded, onDismissRequest = { strengthExerciseMenuExpanded = false }) {
                                        strengthExerciseOptions.forEach { exercise ->
                                            DropdownMenuItem(
                                                text = { Text(exercise.name) },
                                                onClick = {
                                                    selectedStrengthExerciseId = exercise.id
                                                    strengthExerciseMenuExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                                if (selectedStrengthExercise != null && strengthProgressionPoints.isNotEmpty()) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        MetricStatCard(
                                            "Best estimated 1RM",
                                            FitnessCalculators.formatWeight(strengthBestEstimate, prefs.weightUnit),
                                            EmeraldPr,
                                            modifier = Modifier.weight(1f)
                                        )
                                        MetricStatCard(
                                            "Latest estimated 1RM",
                                            FitnessCalculators.formatWeight(strengthLatestEstimate, prefs.weightUnit),
                                            MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    LineProgressionChart(
                                        title = "Estimated 1RM Trend",
                                        points = strengthProgressionPoints.map { it.first to prefs.weightUnit.fromKg(it.second) },
                                        lineColor = EmeraldPr,
                                        unitLabel = prefs.weightUnit.label
                                    )
                                    Text(
                                        "${strengthProgressionPoints.size} workouts recorded",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    Text(
                                        if (strengthExerciseOptions.isEmpty())
                                            "Log completed weighted sets (for example, 40 kg × 8 reps) to unlock exercise strength trends."
                                        else
                                            "Complete another workout with this exercise to build its strength trend.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            1 -> { // History & Calendar
                val filtered = remember(sessions, historyQuery) {
                    if (historyQuery.isBlank()) sessions
                    else sessions.filter { it.title.contains(historyQuery, true) || it.notes.contains(historyQuery, true) }
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        MonthCalendarCard(sessionTimesMs = sessions.map { it.finishedAtMs })
                    }
                    item {
                        OutlinedTextField(
                            value = historyQuery,
                            onValueChange = { historyQuery = it },
                            placeholder = { Text("Search workout history...") },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (filtered.isEmpty()) {
                        item {
                            EmptyStatePanel(
                                icon = Icons.Rounded.History,
                                title = "No workouts recorded",
                                description = "Completed workouts will appear on your calendar and history timeline."
                            )
                        }
                    } else {
                        items(filtered, key = { it.id }) { s ->
                            val dateStr = SimpleDateFormat("EEE, MMM d • HH:mm", Locale.US).format(Date(s.finishedAtMs))
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                                    .clickable { vm.pushModal(ModalRoute.SessionDetail(s.id)) }
                            ) {
                                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(s.title, style = MaterialTheme.typography.titleMedium)
                                        Text(dateStr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("${s.totalSets} sets • ${s.totalReps} reps • ${FitnessCalculators.formatDurationShort(s.durationSeconds)}", style = MaterialTheme.typography.bodySmall)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(FitnessCalculators.formatVolume(s.totalVolumeKg, prefs.weightUnit), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                        if (s.prCount > 0) Text("${s.prCount} PR", style = MaterialTheme.typography.labelSmall, color = EmeraldPr)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            2 -> { // Personal Records
                val filteredPrs = remember(prs, prFilterMode) {
                    when (prFilterMode) {
                        "ACTUAL" -> prs.filter { !it.isEstimated }
                        "ESTIMATED" -> prs.filter { it.isEstimated }
                        else -> prs
                    }
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("ALL" to "All PRs", "ACTUAL" to "Actual", "ESTIMATED" to "Est. 1RM").forEach { (k, lbl) ->
                                FilterChip(selected = prFilterMode == k, onClick = { prFilterMode = k }, label = { Text(lbl) })
                            }
                        }
                    }
                    if (filteredPrs.isEmpty()) {
                        item {
                            EmptyStatePanel(
                                icon = Icons.Rounded.EmojiEvents,
                                title = "No personal records yet",
                                description = "Complete working sets to automatically track heaviest weight, max reps, best volume, and estimated 1RM."
                            )
                        }
                    } else {
                        items(filteredPrs, key = { it.id }) { pr ->
                            val type = RecordType.entries.firstOrNull { it.name == pr.recordType }
                            val dateStr = SimpleDateFormat("MMM d, yyyy", Locale.US).format(Date(pr.achievedAtMs))
                            val formatted = when (type) {
                                RecordType.MAX_REPS -> "${pr.value.toInt()} reps"
                                RecordType.BEST_SET_VOLUME, RecordType.BEST_SESSION_VOLUME ->
                                    FitnessCalculators.formatVolume(pr.value, prefs.weightUnit)
                                else -> FitnessCalculators.formatWeight(pr.value, prefs.weightUnit)
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                                    .clickable { vm.pushModal(ModalRoute.ExerciseDetail(pr.exerciseId)) }
                            ) {
                                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(pr.exerciseName, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            "${type?.label ?: pr.recordType} • $dateStr",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(formatted, style = MaterialTheme.typography.titleMedium, color = EmeraldPr, fontWeight = FontWeight.Bold)
                                        Surface(
                                            color = if (pr.isEstimated) AmberWarm.copy(alpha = 0.2f) else EmeraldPr.copy(alpha = 0.2f),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                if (pr.isEstimated) "ESTIMATED" else "ACTUAL",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (pr.isEstimated) AmberWarm else EmeraldPr,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            3 -> { // Body Measurements & Progress Photos
                val metricEntries = remember(measurements, selectedMetric) {
                    measurements.filter { it.metric == selectedMetric.displayName }.sortedBy { it.recordedAtMs }
                }
                val chartPoints = remember(metricEntries) {
                    metricEntries.map {
                        SimpleDateFormat("M/d", Locale.US).format(Date(it.recordedAtMs)) to it.value
                    }
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Button(
                            onClick = { showLogMeasurement = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Log Body Measurement")
                        }
                    }
                    item {
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            BodyMetricType.entries.forEach { m ->
                                FilterChip(
                                    selected = selectedMetric == m,
                                    onClick = { selectedMetric = m },
                                    label = { Text(m.displayName) }
                                )
                            }
                        }
                    }
                    item {
                        LineProgressionChart(
                            title = "${selectedMetric.displayName} Trend",
                            points = chartPoints,
                            lineColor = MaterialTheme.colorScheme.primary,
                            unitLabel = selectedMetric.defaultUnit
                        )
                    }

                    // Progress Photos Section (Zero-Permission Android Photo Picker!)
                    item {
                        Text("Progress Photos", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            PhotoCategory.entries.forEach { cat ->
                                FilterChip(selected = selectedPhotoCategory == cat, onClick = { selectedPhotoCategory = cat }, label = { Text(cat.label) })
                            }
                            Spacer(Modifier.weight(1f))
                            FilledTonalButton(onClick = {
                                photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }) {
                                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Add")
                            }
                        }
                    }
                    if (photos.isNotEmpty()) {
                        item {
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                photos.forEach { p ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.surface,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .width(136.dp)
                                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                                    ) {
                                        Column {
                                            AsyncImage(
                                                model = p.uriString,
                                                contentDescription = "${p.category} progress photo",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(150.dp)
                                                    .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    Text(p.category, style = MaterialTheme.typography.labelSmall)
                                                    Text(SimpleDateFormat("MMM d", Locale.US).format(Date(p.takenAtMs)), style = MaterialTheme.typography.bodySmall)
                                                }
                                                IconButton(onClick = { vm.deleteProgressPhoto(p.id) }) {
                                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete photo", modifier = Modifier.size(18.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Measurement Logs
                    items(measurements.take(20), key = { it.id }) { m ->
                        val dateStr = SimpleDateFormat("MMM d, yyyy", Locale.US).format(Date(m.recordedAtMs))
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                        ) {
                            Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column {
                                    Text(m.metric, style = MaterialTheme.typography.titleSmall)
                                    Text(dateStr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("${m.value} ${m.unit}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                    IconButton(onClick = { vm.deleteMeasurement(m.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLogMeasurement) {
        var metric by remember { mutableStateOf(selectedMetric) }
        var valInput by remember { mutableStateOf("") }
        var notesInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showLogMeasurement = false },
            title = { Text("Log Measurement") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        BodyMetricType.entries.forEach { m ->
                            FilterChip(selected = metric == m, onClick = { metric = m }, label = { Text(m.displayName) })
                        }
                    }
                    OutlinedTextField(
                        value = valInput,
                        onValueChange = { valInput = it },
                        label = { Text("Value (${metric.defaultUnit})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = notesInput,
                        onValueChange = { notesInput = it },
                        label = { Text("Notes (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val v = valInput.toDoubleOrNull()
                    if (v != null && v > 0.0) {
                        vm.logMeasurement(metric.displayName, v, metric.defaultUnit, notesInput)
                        selectedMetric = metric
                        showLogMeasurement = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showLogMeasurement = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun MonthCalendarCard(sessionTimesMs: List<Long>) {
    val cal = remember { Calendar.getInstance() }
    val year = cal.get(Calendar.YEAR)
    val month = cal.get(Calendar.MONTH)
    val monthTitle = remember { SimpleDateFormat("MMMM yyyy", Locale.US).format(cal.time) }
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val trainedDays = remember(sessionTimesMs, year, month) {
        val c = Calendar.getInstance()
        sessionTimesMs.mapNotNull { ts ->
            c.timeInMillis = ts
            if (c.get(Calendar.YEAR) == year && c.get(Calendar.MONTH) == month) c.get(Calendar.DAY_OF_MONTH) else null
        }.toSet()
    }
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(monthTitle, style = MaterialTheme.typography.titleMedium)
                Text("${trainedDays.size} active days", style = MaterialTheme.typography.labelMedium, color = EmeraldPr)
            }
            Spacer(Modifier.height(10.dp))
            val rows = (1..daysInMonth).chunked(7)
            rows.forEach { week ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    week.forEach { day ->
                        val active = day in trainedDays
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(if (active) EmeraldPr else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                day.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    repeat(7 - week.size) {
                        Spacer(Modifier.size(32.dp))
                    }
                }
            }
        }
    }
}
