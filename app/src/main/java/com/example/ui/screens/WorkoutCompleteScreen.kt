package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.CompletedWorkoutSummary
import com.example.domain.FitnessCalculators
import com.example.domain.RecordType
import com.example.ui.IronLogViewModel
import com.example.ui.components.MetricStatCard
import com.example.ui.theme.EmeraldPr

@Composable
fun WorkoutCompleteScreen(summary: CompletedWorkoutSummary, vm: IronLogViewModel) {
    BackHandler { vm.popModal() }
    val context = LocalContext.current
    val prefs by vm.prefs.collectAsState()
    var caption by remember { mutableStateOf("Finished ${summary.title}!") }
    var posted by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(EmeraldPr.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = EmeraldPr, modifier = Modifier.size(40.dp))
                }
                Spacer(Modifier.height(12.dp))
                Text("Workout Complete!", style = MaterialTheme.typography.displayMedium, textAlign = TextAlign.Center)
                Text(summary.title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricStatCard("Duration", FitnessCalculators.formatDurationShort(summary.durationSeconds), MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                    MetricStatCard("Volume", FitnessCalculators.formatVolume(summary.totalVolumeKg, prefs.weightUnit), EmeraldPr, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricStatCard("Sets", summary.totalSets.toString(), MaterialTheme.colorScheme.tertiary, modifier = Modifier.weight(1f))
                    MetricStatCard("New PRs", summary.newPrs.size.toString(), EmeraldPr, modifier = Modifier.weight(1f))
                }
            }

            if (summary.newPrs.isNotEmpty()) {
                item {
                    Text("Personal Records Achieved", style = MaterialTheme.typography.titleLarge, modifier = Modifier.fillMaxWidth())
                }
                items(summary.newPrs, key = { it.id }) { pr ->
                    val type = RecordType.entries.firstOrNull { it.name == pr.recordType }
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, EmeraldPr.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    ) {
                        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text(pr.exerciseName, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    (type?.label ?: pr.recordType) + if (pr.isEstimated) " (Est.)" else "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldPr
                                )
                            }
                            val valText = if (pr.recordType == RecordType.MAX_REPS.name) "${pr.value.toInt()} reps"
                            else FitnessCalculators.formatWeight(pr.value, prefs.weightUnit)
                            Text(valText, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = caption,
                    onValueChange = { caption = it },
                    label = { Text("Share caption") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        enabled = !posted,
                        onClick = {
                            vm.shareWorkoutPost(summary, caption, prefs.defaultWorkoutVisibility)
                            posted = true
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (posted) "Shared" else "Post to Feed")
                    }
                    OutlinedButton(
                        onClick = {
                            val shareText = "${summary.title}\nDuration: ${FitnessCalculators.formatDurationShort(summary.durationSeconds)}\nVolume: ${FitnessCalculators.formatVolume(summary.totalVolumeKg, prefs.weightUnit)}\nSets: ${summary.totalSets} • PRs: ${summary.newPrs.size}\n\nLogged with IronLog"
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Workout"))
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Share")
                    }
                }
            }
        }

        Button(
            onClick = { vm.popModal() },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .height(52.dp)
        ) {
            Text("Done", fontWeight = FontWeight.Bold)
        }
    }
}
