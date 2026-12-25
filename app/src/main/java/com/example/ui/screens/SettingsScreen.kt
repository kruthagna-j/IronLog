package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.DistanceUnit
import com.example.domain.ThemeMode
import com.example.domain.WeightUnit
import com.example.ui.IronLogViewModel
import com.example.ui.auth.signOutUser

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(vm: IronLogViewModel) {
    BackHandler { vm.popModal() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val prefs by vm.prefs.collectAsStateWithLifecycle()
    val backupJson by vm.backupExportJson.collectAsStateWithLifecycle()

    var showImportDialog by remember { mutableStateOf(false) }
    var importText by remember { mutableStateOf("") }
    var showResetDialog by remember { mutableStateOf(false) }
    var showSignOutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(backupJson) {
        backupJson?.let { json ->
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_SUBJECT, "IronLog Backup")
                putExtra(Intent.EXTRA_TEXT, json)
            }
            context.startActivity(Intent.createChooser(sendIntent, "Export IronLog Backup"))
            vm.clearBackupExport()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = { vm.popModal() }, modifier = Modifier.testTag("settings_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SettingsSection("Units & Equipment") {
                    Text("Weight Unit", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        WeightUnit.entries.forEach { u ->
                            FilterChip(
                                selected = prefs.weightUnit == u,
                                onClick = { vm.setWeightUnit(u) },
                                label = { Text(u.label.uppercase()) }
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Distance Unit", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DistanceUnit.entries.forEach { d ->
                            FilterChip(
                                selected = prefs.distanceUnit == d,
                                onClick = { vm.setDistanceUnit(d) },
                                label = { Text(d.label.uppercase()) }
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Default Barbell Weight (kg)", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(10.0, 15.0, 20.0, 25.0).forEach { w ->
                            FilterChip(
                                selected = prefs.barbellWeightKg == w,
                                onClick = { vm.setBarbellWeight(w) },
                                label = { Text("${w.toInt()} kg") }
                            )
                        }
                    }
                }
            }

            item {
                SettingsSection("Training & Timer") {
                    Text("Default Rest Duration", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(60, 90, 120, 150, 180).forEach { sec ->
                            FilterChip(
                                selected = prefs.defaultRestSeconds == sec,
                                onClick = { vm.setDefaultRest(sec) },
                                label = { Text("${sec}s") }
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    ToggleRow(
                        title = "Auto-start rest timer",
                        subtitle = "Start countdown when completing a set",
                        checked = prefs.autoStartRestTimer,
                        onCheckedChange = { vm.setAutoStartRest(it) }
                    )
                    ToggleRow(
                        title = "Rest complete alerts",
                        subtitle = "Show notification and vibration at 0:00",
                        checked = prefs.restTimerAlerts,
                        onCheckedChange = { vm.setRestAlerts(it) }
                    )
                    ToggleRow(
                        title = "Daily workout reminder",
                        subtitle = "Reminder scheduled at %02d:%02d".format(prefs.reminderHour, prefs.reminderMinute),
                        checked = prefs.workoutRemindersEnabled,
                        onCheckedChange = { vm.setReminders(it, prefs.reminderHour, prefs.reminderMinute) }
                    )
                }
            }

            item {
                SettingsSection("Appearance") {
                    Text("Theme Mode", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = prefs.themeMode == mode,
                                onClick = { vm.setThemeMode(mode) },
                                label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) },
                                modifier = Modifier.testTag("theme_chip_${mode.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            item {
                SettingsSection("Home Dashboard Widgets") {
                    ToggleRow(
                        title = "Quick actions card",
                        subtitle = "Show start workout, calculators & programs shortcuts",
                        checked = prefs.showQuickActionsOnHome,
                        onCheckedChange = { vm.setHomeWidgets(it, prefs.showCalendarOnHome, prefs.showStreakOnHome) }
                    )
                    ToggleRow(
                        title = "Weekly calendar strip",
                        subtitle = "Show 7-day completed training indicator",
                        checked = prefs.showCalendarOnHome,
                        onCheckedChange = { vm.setHomeWidgets(prefs.showQuickActionsOnHome, it, prefs.showStreakOnHome) }
                    )
                    ToggleRow(
                        title = "Streak & volume summary",
                        subtitle = "Show active streak and weekly metrics",
                        checked = prefs.showStreakOnHome,
                        onCheckedChange = { vm.setHomeWidgets(prefs.showQuickActionsOnHome, prefs.showCalendarOnHome, it) }
                    )
                }
            }

            item {
                SettingsSection("Privacy & Community") {
                    Text("Profile Visibility", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("PUBLIC", "PRIVATE").forEach { vis ->
                            FilterChip(
                                selected = prefs.profileVisibility == vis,
                                onClick = { vm.setPrivacy(vis, prefs.defaultWorkoutVisibility) },
                                label = { Text(vis) }
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Default Post Visibility", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("PUBLIC", "PRIVATE").forEach { vis ->
                            FilterChip(
                                selected = prefs.defaultWorkoutVisibility == vis,
                                onClick = { vm.setPrivacy(prefs.profileVisibility, vis) },
                                label = { Text(vis) }
                            )
                        }
                    }
                }
            }

            item {
                SettingsSection("Data & Backup") {
                    Text(
                        "Export your routines, workout history, and measurements as JSON, or restore from a previous backup.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilledTonalButton(
                            onClick = { vm.exportBackup() },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("export_backup_button")
                        ) {
                            Icon(Icons.Rounded.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Export JSON")
                        }
                        OutlinedButton(
                            onClick = { showImportDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("import_backup_button")
                        ) {
                            Icon(Icons.Rounded.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Import JSON")
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { showResetDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("reset_local_data_button")
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Clear Local Workout Data")
                    }
                }
            }

            item {
                Button(
                    onClick = { showSignOutDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Sign Out")
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("Import Backup JSON") },
            text = {
                OutlinedTextField(
                    value = importText,
                    onValueChange = { importText = it },
                    label = { Text("Paste IronLog backup JSON") },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        vm.importBackup(importText)
                        importText = ""
                        showImportDialog = false
                    },
                    enabled = importText.isNotBlank()
                ) { Text("Import") }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Clear local workout data?") },
            text = { Text("This deletes local workouts, routines, measurements, and photos on this device. Cloud backups remain untouched.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        vm.clearAllLocalData()
                        showResetDialog = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Clear Data") }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            title = { Text("Sign out of IronLog?") },
            text = { Text("Your data stays safely synced to your Google account.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSignOutDialog = false
                        signOutUser(credentialManager, scope)
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Sign Out") }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
