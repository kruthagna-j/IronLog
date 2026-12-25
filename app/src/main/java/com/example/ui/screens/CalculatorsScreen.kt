package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.domain.FitnessCalculators
import com.example.domain.PlateBreakdown
import com.example.domain.WeightUnit
import com.example.ui.IronLogViewModel
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.EmeraldPr
import com.example.ui.theme.MetricLargeStyle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CalculatorsScreen(vm: IronLogViewModel) {
    BackHandler { vm.popModal() }
    val prefs by vm.prefs.collectAsState()
    var tab by remember { mutableIntStateOf(0) }
    var unit by remember { mutableStateOf(prefs.weightUnit) }

    // Plate Calculator state
    var targetText by remember(unit) { mutableStateOf(if (unit == WeightUnit.KG) "100" else "225") }
    var barText by remember(unit) { mutableStateOf(if (unit == WeightUnit.KG) "20" else "45") }
    var enabledKgPlates by remember { mutableStateOf(FitnessCalculators.defaultKgPlates.toSet()) }
    var enabledLbPlates by remember { mutableStateOf(FitnessCalculators.defaultLbPlates.toSet()) }

    val availablePlates = if (unit == WeightUnit.KG) enabledKgPlates.toList() else enabledLbPlates.toList()
    val breakdown = remember(targetText, barText, unit, availablePlates) {
        FitnessCalculators.calculatePlates(
            targetWeight = targetText.toDoubleOrNull() ?: 0.0,
            barbellWeight = barText.toDoubleOrNull() ?: 0.0,
            unit = unit,
            availablePlates = availablePlates
        )
    }

    // Warm-up Calculator state
    var workingText by remember(unit) { mutableStateOf(if (unit == WeightUnit.KG) "100" else "225") }
    var targetRepsText by remember { mutableStateOf("5") }
    var warmupCount by remember { mutableIntStateOf(3) }
    val warmupPlan = remember(workingText, targetRepsText, warmupCount, unit, barText) {
        FitnessCalculators.calculateWarmupSets(
            workingWeight = workingText.toDoubleOrNull() ?: 0.0,
            targetReps = targetRepsText.toIntOrNull() ?: 5,
            setCount = warmupCount,
            unit = unit,
            barbellWeight = barText.toDoubleOrNull() ?: if (unit == WeightUnit.KG) 20.0 else 45.0
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Calculators") },
                navigationIcon = {
                    IconButton(onClick = { vm.popModal() }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    Row(modifier = Modifier.padding(end = 8.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        WeightUnit.entries.forEach { u ->
                            FilterChip(selected = unit == u, onClick = { unit = u }, label = { Text(u.label.uppercase()) })
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding).background(MaterialTheme.colorScheme.background)) {
            PrimaryTabRow(selectedTabIndex = tab) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Plate Calculator") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Warm-up Sets") })
            }

            if (tab == 0) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = targetText,
                                onValueChange = { targetText = it },
                                label = { Text("Target (${unit.label})") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = barText,
                                onValueChange = { barText = it },
                                label = { Text("Bar (${unit.label})") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Visual Barbell
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    "${formatClean(breakdown.weightPerSide)} ${unit.label} per side",
                                    style = MetricLargeStyle,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    if (breakdown.isExact) "Achieved: ${formatClean(breakdown.achievedTotalWeight)} ${unit.label}"
                                    else "Closest achievable: ${formatClean(breakdown.achievedTotalWeight)} ${unit.label} (min bar: ${formatClean(breakdown.minimumAchievableWeight)})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (breakdown.isExact) EmeraldPr else AmberWarm
                                )
                                Spacer(Modifier.height(16.dp))
                                BarbellVisualizer(breakdown)
                            }
                        }
                    }

                    // Breakdown List
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("Plates Per Side", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(8.dp))
                                if (breakdown.platesPerSide.isEmpty()) {
                                    Text("Empty barbell only.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                } else {
                                    breakdown.platesPerSide.forEach { pc ->
                                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("${formatClean(pc.weight)} ${unit.label}", style = MaterialTheme.typography.titleSmall)
                                            Text("× ${pc.count}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Custom Plate Inventory
                    item {
                        Text("Available Plates Inventory", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(6.dp))
                        val defaults = if (unit == WeightUnit.KG) FitnessCalculators.defaultKgPlates else FitnessCalculators.defaultLbPlates
                        val enabled = if (unit == WeightUnit.KG) enabledKgPlates else enabledLbPlates
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            defaults.forEach { plate ->
                                val isOn = plate in enabled
                                FilterChip(
                                    selected = isOn,
                                    onClick = {
                                        if (unit == WeightUnit.KG) {
                                            enabledKgPlates = if (isOn) enabledKgPlates - plate else enabledKgPlates + plate
                                        } else {
                                            enabledLbPlates = if (isOn) enabledLbPlates - plate else enabledLbPlates + plate
                                        }
                                    },
                                    label = { Text("${formatClean(plate)} ${unit.label}") }
                                )
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = workingText,
                                onValueChange = { workingText = it },
                                label = { Text("Working Weight (${unit.label})") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1.3f)
                            )
                            OutlinedTextField(
                                value = targetRepsText,
                                onValueChange = { targetRepsText = it },
                                label = { Text("Reps") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(0.7f)
                            )
                        }
                    }
                    item {
                        Text("Number of Warm-up Sets: $warmupCount", style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            (1..5).forEach { cnt ->
                                FilterChip(selected = warmupCount == cnt, onClick = { warmupCount = cnt }, label = { Text("$cnt") })
                            }
                        }
                    }
                    warmupPlan.forEach { plan ->
                        item(key = "wu_${plan.setNumber}") {
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("Warm-up ${plan.setNumber} • ${plan.label}", style = MaterialTheme.typography.titleMedium)
                                        Text("${plan.percentage}% of working weight", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(
                                        "${formatClean(plan.weight)} ${unit.label} × ${plan.reps}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = AmberWarm,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                    item {
                        val wVal = workingText.toDoubleOrNull() ?: 0.0
                        val rVal = targetRepsText.toIntOrNull() ?: 5
                        val e1rm = FitnessCalculators.estimateOneRepMax(wVal, rVal)
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Est. 1RM (Epley)", style = MaterialTheme.typography.titleMedium)
                                Text("${formatClean(e1rm)} ${unit.label}", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BarbellVisualizer(breakdown: PlateBreakdown) {
    val barColor = MaterialTheme.colorScheme.outline
    val collarColor = MaterialTheme.colorScheme.onSurfaceVariant
    Canvas(modifier = Modifier.fillMaxWidth().height(110.dp)) {
        val cy = size.height / 2f
        val barH = 14f
        // Bar shaft
        drawRoundRect(barColor, Offset(12f, cy - barH / 2f), Size(size.width - 24f, barH), CornerRadius(6f, 6f))
        // Sleeve stop collar
        val centerL = size.width * 0.24f
        val centerR = size.width * 0.76f
        drawRect(collarColor, Offset(centerL - 8f, cy - 22f), Size(12f, 44f))
        drawRect(collarColor, Offset(centerR - 4f, cy - 22f), Size(12f, 44f))

        val flatPlates = breakdown.platesPerSide.flatMap { pc -> List(pc.count) { pc.weight } }.take(10)
        var xR = centerR + 12f
        var xL = centerL - 12f
        flatPlates.forEach { w ->
            val pColor = plateColor(w, breakdown.unit)
            val pHeight = plateHeight(w, breakdown.unit)
            val pWidth = 18f
            // Right side
            if (xR + pWidth < size.width - 8f) {
                drawRoundRect(pColor, Offset(xR, cy - pHeight / 2f), Size(pWidth, pHeight), CornerRadius(5f, 5f))
                xR += pWidth + 4f
            }
            // Left mirror
            if (xL - pWidth > 8f) {
                drawRoundRect(pColor, Offset(xL - pWidth, cy - pHeight / 2f), Size(pWidth, pHeight), CornerRadius(5f, 5f))
                xL -= pWidth + 4f
            }
        }
    }
}

private fun plateColor(weight: Double, unit: WeightUnit): Color {
    val kg = if (unit == WeightUnit.KG) weight else weight * 0.453592
    return when {
        kg >= 24 -> CoralAlert
        kg >= 19 -> ElectricCobalt
        kg >= 14 -> AmberWarm
        kg >= 9 -> EmeraldPr
        kg >= 4 -> Color(0xFF94A3B8)
        else -> Color(0xFFCBD5E1)
    }
}

private fun plateHeight(weight: Double, unit: WeightUnit): Float {
    val kg = if (unit == WeightUnit.KG) weight else weight * 0.453592
    return when {
        kg >= 19 -> 96f
        kg >= 14 -> 84f
        kg >= 9 -> 72f
        kg >= 4 -> 56f
        else -> 42f
    }
}

private fun formatClean(v: Double): String =
    if (v % 1.0 == 0.0) v.toInt().toString() else String.format(java.util.Locale.US, "%.2f", v).trimEnd('0').trimEnd('.')
