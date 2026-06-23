package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Mission
import com.example.ui.components.bounceClick
import com.example.ui.components.springSpec
import com.example.ui.viewmodel.MainViewModel

// State Representation & Serialization Helpers
data class QuestTask(
    val text: String,
    val state: Int // 0 = dormant, 1 = active, 2 = completed
)

fun serializeTasks(tasks: List<QuestTask>): String {
    return tasks.joinToString("###") { "${it.text}@@@${it.state}" }
}

fun deserializeTasks(str: String): List<QuestTask> {
    if (str.isBlank()) return emptyList()
    return str.split("###").mapNotNull {
        val parts = it.split("@@@")
        if (parts.isNotEmpty()) {
            val text = parts[0]
            val state = if (parts.size > 1) parts[1].toIntOrNull() ?: 0 else 0
            QuestTask(text, state)
        } else {
            null
        }
    }
}

fun parseChecklistText(input: String): List<QuestTask> {
    return input.split("\n")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .map { line ->
            val clean = line.replaceFirst(Regex("^[-*•●○·\\s]+"), "") // list bullets
                .replaceFirst(Regex("^\\d+[.)]\\s*"), "") // numbered lists
                .trim()
            QuestTask(clean, 0)
        }
        .filter { it.text.isNotEmpty() }
}

@Composable
fun MissionScreen(viewModel: MainViewModel) {
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current

    val missions by viewModel.allMissions.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var editingMission by remember { mutableStateOf<Mission?>(null) }

    val completedCount = missions.count { it.isCompleted }
    val totalCount = missions.size
    val completionRate = if (totalCount == 0) 0f else (completedCount.toFloat() / totalCount)

    // Separate scoring system: Objective Points (earned from completed tasks)
    val missionScore = missions.filter { it.isCompleted }.sumOf { it.xpReward }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("mission_screen"),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                    showAddDialog = true
                },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            com.example.ui.components.EpicBannerCard(
                title = "EPIC CONQUESTS",
                tagline = "Fulfill deep project objectives. Complete multiple checklist nodes to unlock direct course victory!",
                decorationEmoji = "👑🔮",
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp)
            )
            // PIINED DYNAMIC MISSION PROGRESS BAR
            val overallPercentage = remember(missions) {
                var totalWeight = 0
                var totalAchieved = 0
                missions.forEach { m ->
                    val tasks = deserializeTasks(m.checklistText)
                    if (tasks.isEmpty()) {
                        totalWeight += 2
                        totalAchieved += if (m.isCompleted) 2 else 0
                    } else {
                        tasks.forEach { t ->
                            totalWeight += 2
                            totalAchieved += t.state // dormant = 0, active = 1, completed = 2
                        }
                    }
                }
                if (totalWeight == 0) 0f else totalAchieved.toFloat() / totalWeight.toFloat()
            }

            val animatedProgress by animateFloatAsState(
                targetValue = overallPercentage,
                animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
                label = "overall_progress"
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag("overall_project_progress_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = androidx.compose.foundation.BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.TrendingUp,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "PROJECT PROGRESS MAP",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 1.sp
                            )
                        }
                        Text(
                            text = "${(overallPercentage * 100).toInt()}% READY",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(animatedProgress.coerceIn(0.001f, 1f))
                                .background(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.primary,
                                            MaterialTheme.colorScheme.secondary
                                        )
                                    )
                                )
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // TOP INTRO
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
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
                            viewModel = viewModel,
                            onEditClick = { editingMission = item },
                            onDelete = { viewModel.deleteMission(item.id) }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddMissionDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { title, desc, type, checklist ->
                viewModel.addMission(title, desc, type, checklist)
                showAddDialog = false
            }
        )
    }

    if (editingMission != null) {
        val currentEd = editingMission!!
        EditMissionDialog(
            mission = currentEd,
            onDismiss = { editingMission = null },
            onSave = { title, desc, type, checklist ->
                viewModel.updateMissionDetails(
                    currentEd.copy(
                        title = title,
                        description = desc,
                        missionType = type,
                        checklistText = checklist
                    )
                )
                editingMission = null
            }
        )
    }
}

@Composable
fun TaskStateCycleButton(
    state: Int,
    onClick: () -> Unit
) {
    // states: 0 = dormant, 1 = active, 2 = completed
    val (color, text, icon) = when (state) {
        0 -> Triple(
            MaterialTheme.colorScheme.outline,
            "DORMANT",
            Icons.Default.HourglassEmpty
        )
        1 -> Triple(
            MaterialTheme.colorScheme.primary,
            "ACTIVE",
            Icons.Default.PlayArrow
        )
        else -> Triple(
            Color(0xFF2E7D32), // Standard clear success green
            "DONE",
            Icons.Default.Check
        )
    }

    val containerColor = when (state) {
        0 -> MaterialTheme.colorScheme.outline.copy(alpha = 0.08f)
        1 -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
        else -> Color(0xFFE8F5E9) // Very soft safe success green background
    }

    Card(
        modifier = Modifier
            .bounceClick { onClick() }
            .height(28.dp)
            .testTag("task_cycle_btn_${text.lowercase()}"),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = color.copy(alpha = 0.4f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = text,
                tint = color,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = text,
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                color = color
            )
        }
    }
}

@Composable
fun MissionItemRow(
    mission: Mission,
    viewModel: MainViewModel,
    onEditClick: () -> Unit,
    onDelete: () -> Unit
) {
    val completed = mission.isCompleted
    val isEpic = mission.missionType == "EPIC"
    val tasks = remember(mission.checklistText) { deserializeTasks(mission.checklistText) }
    val hasTasks = tasks.isNotEmpty()
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mission_item_${mission.id}")
            .bounceClick {
                if (hasTasks) isExpanded = !isExpanded
            }
            .animateContentSize(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (completed) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (completed) 0.dp else 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Checkbox Completer
                IconButton(
                    onClick = { if (!hasTasks && !completed) viewModel.completeMission(mission) },
                    enabled = !hasTasks && !completed,
                    modifier = Modifier
                        .then(if (!hasTasks) Modifier.bounceClick { if (!completed) viewModel.completeMission(mission) } else Modifier)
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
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

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onEditClick) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit",
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                            modifier = Modifier.size(16.dp)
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
                    if (hasTasks) {
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "Expand Tasks",
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // CHECKLIST PORTION BELOW
            if (hasTasks && isExpanded) {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "INDIVIDUAL SUB-TASKS",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 0.5.sp
                    )
                    val tasksDone = tasks.count { it.state == 2 }
                    Text(
                        text = "$tasksDone/${tasks.size} DONE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    tasks.forEachIndexed { index, task ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 1.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TaskStateCycleButton(
                                state = task.state,
                                onClick = {
                                    val nextState = (task.state + 1) % 3
                                    val updatedTasks = tasks.mapIndexed { idx, t ->
                                        if (idx == index) t.copy(state = nextState) else t
                                    }
                                    val newSerialized = serializeTasks(updatedTasks)
                                    val allCompleted = updatedTasks.all { it.state == 2 }
                                    viewModel.updateMissionChecklist(mission, newSerialized, allCompleted)
                                }
                            )

                            val textStyle = if (task.state == 2) {
                                androidx.compose.ui.text.TextStyle(
                                    textDecoration = TextDecoration.LineThrough,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f),
                                    fontSize = 13.sp
                                )
                            } else if (task.state == 1) {
                                androidx.compose.ui.text.TextStyle(
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 13.sp
                                )
                            } else {
                                androidx.compose.ui.text.TextStyle(
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 13.sp
                                )
                            }

                            Text(
                                text = task.text,
                                style = textStyle,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddMissionDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var checklistInput by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("DAILY") } // "DAILY" or "EPIC"
    var sliderValue by remember { mutableStateOf(1f) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Establish Custom Quest",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Quest Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("add_mission_title")
                )

                OutlinedTextField(
                    value = checklistInput,
                    onValueChange = { checklistInput = it },
                    label = { Text("Bulleted or Numbered Checklist Tasks") },
                    placeholder = { Text("e.g.\n- Walk the dog\n- Water the plants\n1. Complete homework") },
                    singleLine = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(115.dp)
                        .testTag("add_mission_checklist_input")
                )

                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Quest Details") },
                    singleLine = false,
                    modifier = Modifier.fillMaxWidth().testTag("add_mission_desc")
                )

                Text(
                    text = "Quest Difficulty: ${if (sliderValue == 2f) "Epic Quest (+100 XP)" else "Standard Daily (+50 XP)"}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Slider(
                    value = sliderValue,
                    onValueChange = { newValue ->
                        sliderValue = newValue
                        selectedType = if (newValue == 2f) "EPIC" else "DAILY"
                    },
                    valueRange = 1f..2f,
                    steps = 0,
                    modifier = Modifier.fillMaxWidth().testTag("quest_difficulty_slider")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val parsed = parseChecklistText(checklistInput)
                        val serialized = serializeTasks(parsed)
                        onAdd(title, desc, selectedType, serialized)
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

@Composable
fun EditMissionDialog(
    mission: Mission,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf(mission.title) }
    var desc by remember { mutableStateOf(mission.description) }
    
    // De-serialize tasks to lines for user-editable checklistInput
    val initialChecklistContent = remember(mission.checklistText) {
        val tasks = deserializeTasks(mission.checklistText)
        tasks.joinToString("\n") { "- ${it.text}" }
    }
    var checklistInput by remember { mutableStateOf(initialChecklistContent) }
    var selectedType by remember { mutableStateOf(mission.missionType) }
    var sliderValue by remember { mutableStateOf(if (mission.missionType == "EPIC") 2f else 1f) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Modify Quest details",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Quest Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("edit_mission_title")
                )

                // Checklist Input Box above Details
                OutlinedTextField(
                    value = checklistInput,
                    onValueChange = { checklistInput = it },
                    label = { Text("Bulleted or Numbered Checklist Tasks") },
                    placeholder = { Text("e.g.\n- Walk the dog\n- Water the plants") },
                    singleLine = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(115.dp)
                        .testTag("edit_mission_checklist_input")
                )

                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Quest Details") },
                    singleLine = false,
                    modifier = Modifier.fillMaxWidth().testTag("edit_mission_desc")
                )

                Text(
                    text = "Quest Difficulty: ${if (sliderValue == 2f) "Epic Quest (+100 XP)" else "Standard Daily (+50 XP)"}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Slider(
                    value = sliderValue,
                    onValueChange = { newValue ->
                        sliderValue = newValue
                        selectedType = if (newValue == 2f) "EPIC" else "DAILY"
                    },
                    valueRange = 1f..2f,
                    steps = 0,
                    modifier = Modifier.fillMaxWidth().testTag("quest_difficulty_slider")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val parsed = parseChecklistText(checklistInput)
                        val serialized = serializeTasks(parsed)
                        onSave(title, desc, selectedType, serialized)
                    }
                }
            ) {
                Text("Save Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
