package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.domain.FitnessCalculators
import com.example.ui.IronLogViewModel
import com.example.ui.MainTab
import com.example.ui.ModalRoute
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.MetricStatCard
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.EmeraldPr
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(vm: IronLogViewModel) {
    val profile by vm.userProfile.collectAsState()
    val prefs by vm.prefs.collectAsState()
    val active by vm.activeWorkout.collectAsState()
    val routines by vm.routines.collectAsState()
    val sessions by vm.sessions.collectAsState()
    val prs by vm.personalRecords.collectAsState()
    val notifications by vm.notifications.collectAsState()
    val unreadCount = remember(notifications) { notifications.count { !it.isRead } }

    var showCustomizeDialog by remember { mutableStateOf(false) }

    val nowMs = remember { System.currentTimeMillis() }
    val weekStartMs = remember(nowMs) { nowMs - 7L * 86_400_000L }
    val monthStartMs = remember(nowMs) { nowMs - 30L * 86_400_000L }

    val weeklySessions = remember(sessions, weekStartMs) { sessions.filter { it.finishedAtMs >= weekStartMs } }
    val monthlySessions = remember(sessions, monthStartMs) { sessions.filter { it.finishedAtMs >= monthStartMs } }
    val weeklyVolumeKg = remember(weeklySessions) { weeklySessions.sumOf { it.totalVolumeKg } }
    val weeklyDurationSec = remember(weeklySessions) { weeklySessions.sumOf { it.durationSeconds } }
    val dayStreak = remember(sessions) { FitnessCalculators.computeCurrentStreakDays(sessions.map { it.finishedAtMs }) }
    val weekStreak = remember(sessions) { FitnessCalculators.computeWeeklyStreak(sessions.map { it.finishedAtMs }) }

    val todayShort = remember {
        SimpleDateFormat("EEE", Locale.US).format(Date()).uppercase()
    }
    val scheduledToday = remember(routines, todayShort) {
        routines.firstOrNull { it.scheduledDaysCsv.uppercase().contains(todayShort) } ?: routines.firstOrNull()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        val initial = (profile?.displayName?.firstOrNull() ?: 'A').uppercase()
                        Text(
                            text = initial,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Welcome back",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = profile?.displayName ?: "Athlete",
                            style = MaterialTheme.typography.headlineMedium
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { showCustomizeDialog = true },
                        modifier = Modifier.testTag("customize_home_button")
                    ) {
                        Icon(Icons.Rounded.Tune, contentDescription = "Customize dashboard")
                    }
                    IconButton(
                        onClick = { vm.pushModal(ModalRoute.Notifications) },
                        modifier = Modifier.testTag("open_notifications_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (unreadCount > 0) {
                                    Badge { Text(unreadCount.coerceAtMost(99).toString()) }
                                }
                            }
                        ) {
                            Icon(Icons.Rounded.Notifications, contentDescription = "Notifications")
                        }
                    }
                }
            }
        }

        // Active workout recovery banner
        if (active != null) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                        .clickable { vm.resumeActiveWorkout() }
                        .testTag("resume_active_workout_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.PlayCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (active!!.isPaused) "Workout Paused" else "Workout In Progress",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = active!!.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        FilledTonalButton(onClick = { vm.resumeActiveWorkout() }) {
                            Text("Resume")
                        }
                    }
                }
            }
        }

        // Hero Banner + Today's Start Workout CTA
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
            ) {
                val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_hero_gym) else null
                AsyncImage(
                    model = R.drawable.img_hero_gym,
                    contentDescription = "Modern strength gym banner",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xE80B0F17),
                                    Color(0xAA0B0F17),
                                    Color(0x440B0F17)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Surface(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (scheduledToday != null) "UP NEXT • $todayShort" else "READY TO TRAIN",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF93C5FD),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = scheduledToday?.name ?: "Start an Empty Workout",
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White,
                            maxLines = 2
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                if (scheduledToday != null) vm.startRoutineWorkout(scheduledToday)
                                else vm.startEmptyWorkout()
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("home_start_workout_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (scheduledToday != null) "Start Routine" else "Start Workout")
                        }
                        if (scheduledToday != null) {
                            OutlinedButton(
                                onClick = { vm.startEmptyWorkout() },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                            ) {
                                Text("Empty")
                            }
                        }
                    }
                }
            }
        }

        // Streak & Weekly Summary Metrics
        if (prefs.showStreakOnHome) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricStatCard(
                        label = "Week Volume",
                        value = FitnessCalculators.formatVolume(weeklyVolumeKg, prefs.weightUnit),
                        accent = MaterialTheme.colorScheme.primary,
                        subtitle = "${weeklySessions.size} workouts",
                        modifier = Modifier.weight(1f)
                    )
                    MetricStatCard(
                        label = "Streak",
                        value = "${weekStreak}w",
                        accent = EmeraldPr,
                        subtitle = "${dayStreak}d active",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricStatCard(
                        label = "This Month",
                        value = "${monthlySessions.size}",
                        accent = AmberWarm,
                        subtitle = "${sessions.size} total",
                        modifier = Modifier.weight(1f)
                    )
                    MetricStatCard(
                        label = "Week Time",
                        value = FitnessCalculators.formatDurationShort(weeklyDurationSec),
                        accent = MaterialTheme.colorScheme.secondary,
                        subtitle = "${prs.size} PRs logged",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 7-Day Training Calendar Strip
        if (prefs.showCalendarOnHome) {
            item {
                TrainingWeekStrip(sessionTimesMs = sessions.map { it.finishedAtMs })
            }
        }

        // Quick Actions Grid
        if (prefs.showQuickActionsOnHome) {
            item {
                Text("Quick Actions", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickActionTile(Icons.Rounded.Calculate, "Calculators", "Plates & Warm-up", Modifier.weight(1f)) {
                        vm.pushModal(ModalRoute.Calculators)
                    }
                    QuickActionTile(Icons.Rounded.AutoStories, "Programs", "Splits & Templates", Modifier.weight(1f)) {
                        vm.pushModal(ModalRoute.Programs)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickActionTile(Icons.Rounded.AccessibilityNew, "Muscle Map", "Interactive Filter", Modifier.weight(1f)) {
                        vm.selectTab(MainTab.EXERCISES)
                    }
                    QuickActionTile(Icons.Rounded.MonitorWeight, "Progress", "Charts & Body", Modifier.weight(1f)) {
                        vm.selectTab(MainTab.PROGRESS)
                    }
                }
            }
        }

        // Routine Shortcuts
        if (routines.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Your Routines", style = MaterialTheme.typography.titleLarge)
                    TextButton(onClick = { vm.selectTab(MainTab.WORKOUT) }) {
                        Text("See all")
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
            items(routines.take(3), key = { it.id }) { routine ->
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                        .clickable { vm.startRoutineWorkout(routine) }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(routine.name, style = MaterialTheme.typography.titleMedium)
                            if (routine.notes.isNotBlank()) {
                                Text(routine.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                            }
                        }
                        FilledTonalButton(onClick = { vm.startRoutineWorkout(routine) }) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Start")
                        }
                    }
                }
            }
        }

        // Recent Workouts
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Recent Workouts", style = MaterialTheme.typography.titleLarge)
                if (sessions.isNotEmpty()) {
                    TextButton(onClick = { vm.selectTab(MainTab.PROGRESS) }) {
                        Text("History")
                    }
                }
            }
        }

        if (sessions.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Rounded.FitnessCenter,
                    title = "No workouts logged yet",
                    description = "Start your first workout or install a training program to track volume, streaks, and personal records.",
                    actionLabel = "Browse Programs",
                    onAction = { vm.pushModal(ModalRoute.Programs) }
                )
            }
        } else {
            items(sessions.take(5), key = { it.id }) { session ->
                val dateLabel = remember(session.finishedAtMs) {
                    SimpleDateFormat("EEE, MMM d", Locale.US).format(Date(session.finishedAtMs))
                }
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                        .clickable { vm.pushModal(ModalRoute.SessionDetail(session.id)) }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(session.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "$dateLabel • ${session.totalSets} sets • ${FitnessCalculators.formatDurationShort(session.durationSeconds)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                FitnessCalculators.formatVolume(session.totalVolumeKg, prefs.weightUnit),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (session.prCount > 0) {
                                Text(
                                    "${session.prCount} PR",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldPr
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCustomizeDialog) {
        var q by remember { mutableStateOf(prefs.showQuickActionsOnHome) }
        var c by remember { mutableStateOf(prefs.showCalendarOnHome) }
        var s by remember { mutableStateOf(prefs.showStreakOnHome) }
        AlertDialog(
            onDismissRequest = { showCustomizeDialog = false },
            title = { Text("Customize Dashboard") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                        Text("Streak & Summary Cards")
                        Switch(checked = s, onCheckedChange = { s = it })
                    }
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                        Text("7-Day Calendar Preview")
                        Switch(checked = c, onCheckedChange = { c = it })
                    }
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                        Text("Quick Actions Grid")
                        Switch(checked = q, onCheckedChange = { q = it })
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    vm.setHomeWidgets(q, c, s)
                    showCustomizeDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showCustomizeDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun TrainingWeekStrip(sessionTimesMs: List<Long>) {
    val dayKeys = remember(sessionTimesMs) {
        val cal = Calendar.getInstance()
        sessionTimesMs.map { ts ->
            cal.timeInMillis = ts
            "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.DAY_OF_YEAR)}"
        }.toSet()
    }
    val days = remember {
        val cal = Calendar.getInstance()
        (6 downTo 0).map { offset ->
            cal.timeInMillis = System.currentTimeMillis() - offset * 86_400_000L
            Triple(
                SimpleDateFormat("EEE", Locale.US).format(cal.time).take(2),
                cal.get(Calendar.DAY_OF_MONTH).toString(),
                "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.DAY_OF_YEAR)}"
            )
        }
    }
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text("Last 7 Days", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                days.forEachIndexed { idx, (label, num, key) ->
                    val trained = key in dayKeys
                    val isToday = idx == 6
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        trained -> MaterialTheme.colorScheme.secondary
                                        isToday -> MaterialTheme.colorScheme.primaryContainer
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = num,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = when {
                                    trained -> MaterialTheme.colorScheme.onSecondary
                                    isToday -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
        }
    }
}
