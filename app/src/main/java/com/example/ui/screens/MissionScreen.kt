package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Mission
import com.example.ui.components.bounceClick
import com.example.ui.components.springSpec
import com.example.ui.viewmodel.MainViewModel

@Composable
fun MissionScreen(viewModel: MainViewModel) {
    val missions by viewModel.allMissions.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }

    val completedCount = missions.count { it.isCompleted }
    val totalCount = missions.size
    val completionRate = if (totalCount == 0) 0f else (completedCount.toFloat() / totalCount)

    // Separate scoring system: Objective Points (earned from completed tasks)
    val missionScore = missions.filter { it.isCompleted }.sumOf { it.xpReward }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("mission_screen"),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_mission_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Quest")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add Quest", fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // TOP INTRO
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Text(
                        text = "TASK MANAGER",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Real-time objectives, daily resets, & epic milestones",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }

        // SEPARATE GOALS VISUALIZER: DONUT CHAMBER CHART
        item {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("scoring_widget_missions"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                shape = RoundedCornerShape(20.dp)
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Custom Donut completion rate Ring
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(88.dp)
                    ) {
                        val strokePrimary = MaterialTheme.colorScheme.primary
                        val strokeSecondary = MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)

                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawArc(
                                color = strokeSecondary,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = strokePrimary,
                                startAngle = -90f,
                                sweepAngle = completionRate * 360f,
                                useCenter = false,
                                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${(completionRate * 100).toInt()}%",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Crushed",
                                fontSize = 9.sp,
                                color = MaterialTheme.colorScheme.outline,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Strict Scoring Readout
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "MISSION SCORING SYSTEM",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 0.5.sp
                        )

                        Text(
                            text = "$missionScore pts Achieved",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text = "Metrics: $completedCount of $totalCount missions cleared. Level multiplier boosts results.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }
        }

        // QUESTS HEADER
        item {
            Text(
                text = "ACTIVE MISSIONS & OBJECTIVES",
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.sp,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
            )
        }

        if (missions.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(40.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No active missions", fontWeight = FontWeight.Bold)
                        Text("Configure custom Daily or Epic quests to initiate your level ups.", fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
                    }
                }
            }
        } else {
            items(missions, key = { it.id }) { item ->
                MissionItemRow(
                    mission = item,
                    onComplete = { viewModel.completeMission(item) },
                    onDelete = { viewModel.deleteMission(item.id) }
                )
            }
        }
    }
}

    if (showAddDialog) {
        AddMissionDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { title, desc, type ->
                viewModel.addMission(title, desc, type)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun MissionItemRow(
    mission: Mission,
    onComplete: () -> Unit,
    onDelete: () -> Unit
) {
    val completed = mission.isCompleted
    val isEpic = mission.missionType == "EPIC"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mission_item_${mission.id}")
            .animateContentSize(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (completed) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (completed) 0.dp else 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Checkbox Completer
            IconButton(
                onClick = { },
                enabled = !completed,
                modifier = Modifier
                    .bounceClick { if (!completed) onComplete() }
                    .testTag("complete_mission_${mission.id}")
            ) {
                Icon(
                    imageVector = if (completed) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = "Complete",
                    tint = if (completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = mission.title,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = if (completed) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onSurface
                    )

                    // Type Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                if (isEpic) MaterialTheme.colorScheme.errorContainer
                                else MaterialTheme.colorScheme.primaryContainer
                            )
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = if (isEpic) "EPIC" else "DAILY",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            color = if (isEpic) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Text(
                    text = mission.description,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.outline
                )

                Text(
                    text = if (completed) "Objective Crushed!" else "Prizes: +${mission.xpReward} XP",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (completed) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f) else MaterialTheme.colorScheme.primary
                )
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.6f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun AddMissionDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("DAILY") } // "DAILY" or "EPIC"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Establish Daily Mission",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Mission Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("add_mission_title")
                )

                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Quest Details") },
                    singleLine = false,
                    modifier = Modifier.fillMaxWidth().testTag("add_mission_desc")
                )

                Text("Quest Difficulty Tier", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FilterChip(
                        selected = selectedType == "DAILY",
                        onClick = { selectedType = "DAILY" },
                        label = { Text("Standard Daily (+50 XP)") }
                    )
                    FilterChip(
                        selected = selectedType == "EPIC",
                        onClick = { selectedType = "EPIC" },
                        label = { Text("Epic Quest (+100 XP)") }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onAdd(title, desc, selectedType)
                    }
                }
            ) {
                Text("Confirm Mission")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
