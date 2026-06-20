@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.example.ui.screens

import android.os.SystemClock
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Workout
import com.example.data.model.WorkoutRecord
import com.example.ui.components.bounceClick
import com.example.ui.components.springSpec
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

@Composable
fun WorkoutScreen(viewModel: MainViewModel) {
    val workouts by viewModel.allWorkouts.collectAsState()
    val records by viewModel.allRecords.collectAsState()
    val haptic = LocalHapticFeedback.current

    var showAddDialog by remember { mutableStateOf(false) }
    var exerciseFocus by remember { mutableStateOf<Workout?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("workout_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // TOP HEADER INTRO
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ATHLETIC HABITS",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Strict workout calibration & progress curves",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
                Button(
                    onClick = { 
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        showAddDialog = true 
                    },
                    modifier = Modifier.testTag("add_workout_btn")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New Goal")
                }
            }
        }

        // REDESIGNED COMBINED INTERACTIVE PERFORMANCE TRACKER
        item {
            Text(
                text = "WORKOUT PERFORMANCE METRICS",
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.sp,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
            )
            RedesignedWorkoutProgressTracker(workouts = workouts, records = records)
        }

        // ACTIVE CONSOLE OR WORKOUT PERFORMER
        item {
            AnimatedVisibility(
                visible = exerciseFocus != null,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                exerciseFocus?.let { wk ->
                    WorkoutPerformerConsole(
                        workout = wk,
                        onDismiss = { exerciseFocus = null },
                        onSaveRecord = { reps, secs ->
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.logWorkoutSession(wk.id, wk.name, reps, secs)
                            exerciseFocus = null
                        }
                    )
                }
            }
        }

        // 3. TARGET WORKOUTS LIST
        item {
            Text(
                text = "YOUR ACTIVE ATHLETIC ROUTINES",
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.sp,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
            )
        }

        if (workouts.isEmpty()) {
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
                        Icon(Icons.Default.FitnessCenter, contentDescription = null, modifier = Modifier.size(44.dp), tint = MaterialTheme.colorScheme.outline)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No active workouts", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text("Establish a habit with Reps or a Stopwatch countdown above.", fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
                    }
                }
            }
        } else {
            items(workouts, key = { it.id }) { item ->
                val wColor = Color(android.graphics.Color.parseColor(item.hexColor))
                // Find records for this specific workout to display the historic personal record (PR)
                val mRecords = records.filter { it.workoutId == item.id }
                val prText = if (mRecords.isEmpty()) {
                    "No sessions logged"
                } else if (item.mode == "STOPWATCH") {
                    val maxSec = if (item.priority == "HIGHER_TIME") {
                        mRecords.maxOf { it.secondsAchieved }
                    } else {
                        mRecords.minOf { it.secondsAchieved }
                    }
                    "Personal Best: ${maxSec / 60}m ${maxSec % 60}s (${if (item.priority == "HIGHER_TIME") "longer time prioritized" else "speed prioritized"})"
                } else {
                    "Personal Best: ${mRecords.maxOf { it.repsAchieved }} reps"
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .bounceClick { exerciseFocus = item }
                        .animateItem(fadeInSpec = springSpec(), placementSpec = springSpec(), fadeOutSpec = springSpec()),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(wColor.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (item.mode == "STOPWATCH") Icons.Default.Timer else Icons.Default.Repeat,
                                        contentDescription = "mode",
                                        tint = wColor,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                Column {
                                    Text(
                                        text = item.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = prText,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }
                            }

                            IconButton(
                                onClick = { viewModel.deleteWorkout(item.id) },
                                modifier = Modifier.testTag("delete_workout_${item.id}")
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error.copy(alpha = 0.6f))
                            }
                        }

                        if (mRecords.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            WorkoutMiniHistoryGraph(records = mRecords, workout = item, color = wColor)
                        } else {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Start a session to visualize progress trends",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                            )
                        }
                    }
                }
            }
        }
    }

    // New Workout modal
    if (showAddDialog) {
        AddWorkoutDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { name, mode, priority, customColor ->
                viewModel.addWorkout(name, mode, priority, customColor)
                showAddDialog = false
            }
        )
    }
}

/**
 * Redesigned Progress Tracker:
 * - A summary graph at the top to visualize overall weekly progress.
 * - An interactive horizontal selection bar of weekdays.
 * - Underneath, custom horizontal indicator bars showing actual workouts,
 *   including completed reps or duration logged on that selected day.
 */
@Composable
fun RedesignedWorkoutProgressTracker(workouts: List<Workout>, records: List<WorkoutRecord>) {
    val currentDay = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
    var selectedDayOffset by remember { mutableStateOf(
        when (currentDay) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            else -> 2 // Default to Wednesday during weekends
        }
    ) }

    val haptic = LocalHapticFeedback.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // INTERACTIVE DAY SELECTION ROW
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SPECIFIC EXERCISE LOGS",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Select day to view logs",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.outline,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                days.forEachIndexed { index, dayName ->
                    val isSelected = selectedDayOffset == index
                    val hasRecords = remember(records, index) {
                        val cal = Calendar.getInstance()
                        records.any { r ->
                            cal.timeInMillis = r.timestamp
                            val d = when (cal.get(Calendar.DAY_OF_WEEK)) {
                                Calendar.MONDAY -> 0
                                Calendar.TUESDAY -> 1
                                Calendar.WEDNESDAY -> 2
                                Calendar.THURSDAY -> 3
                                Calendar.FRIDAY -> 4
                                else -> -1
                            }
                            d == index
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            )
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                selectedDayOffset = index
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Text(
                                text = dayName,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                            if (hasRecords) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(4.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // C. RENDER ACTIVE EXERCISES FOR THE SELECTED DAY
            val dayRecords = remember(records, selectedDayOffset) {
                val cal = Calendar.getInstance()
                records.filter { r ->
                    cal.timeInMillis = r.timestamp
                    val d = when (cal.get(Calendar.DAY_OF_WEEK)) {
                        Calendar.MONDAY -> 0
                        Calendar.TUESDAY -> 1
                        Calendar.WEDNESDAY -> 2
                        Calendar.THURSDAY -> 3
                        Calendar.FRIDAY -> 4
                        else -> -1
                    }
                    d == selectedDayOffset
                }
            }

            if (dayRecords.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No workouts logged for this day yet.",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val recordsByWorkout = dayRecords.groupBy { it.workoutId }
                    
                    workouts.forEach { workout ->
                        val workoutRecs = recordsByWorkout[workout.id] ?: emptyList()
                        if (workoutRecs.isNotEmpty()) {
                            val isReps = workout.mode == "REPS"
                            val totalValue = if (isReps) workoutRecs.sumOf { it.repsAchieved } else workoutRecs.sumOf { it.secondsAchieved }
                            
                            val maxScalar = if (isReps) 50f else 300f
                            val progressFactor = (totalValue.toFloat() / maxScalar).coerceIn(0.08f, 1f)

                            val workoutColor = remember(workout.hexColor) {
                                try {
                                    Color(android.graphics.Color.parseColor(workout.hexColor))
                                } catch (e: Exception) {
                                    Color(0xFF005FB8)
                                }
                            }

                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(workoutColor)
                                        )
                                        Text(
                                            text = workout.name,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    
                                    val logLabel = if (isReps) {
                                        "$totalValue reps"
                                    } else {
                                        val mins = totalValue / 60
                                        val secs = totalValue % 60
                                        if (mins > 0) "${mins}m ${secs}s" else "${secs}s"
                                    }

                                    Text(
                                        text = logLabel,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = workoutColor
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))

                                // Visual feedback bar
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .fillMaxWidth(progressFactor)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                Brush.horizontalGradient(
                                                    colors = listOf(
                                                        workoutColor,
                                                        workoutColor.copy(alpha = 0.75f)
                                                    )
                                                )
                                            )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WeeklySummaryCompactGraph(records: List<WorkoutRecord>) {
    val daySessions = remember(records) {
        val counts = IntArray(5)
        val cal = Calendar.getInstance()
        records.forEach { r ->
            cal.timeInMillis = r.timestamp
            val index = when (cal.get(Calendar.DAY_OF_WEEK)) {
                Calendar.MONDAY -> 0
                Calendar.TUESDAY -> 1
                Calendar.WEDNESDAY -> 2
                Calendar.THURSDAY -> 3
                Calendar.FRIDAY -> 4
                else -> -1
            }
            if (index in 0..4) {
                counts[index]++
            }
        }
        counts
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val labelColor = MaterialTheme.colorScheme.outline
    
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
    ) {
        val padding = 15f
        val chartWidth = size.width - 2 * padding
        val chartHeight = size.height - 2 * padding

        val maxVal = (daySessions.maxOrNull() ?: 1).coerceAtLeast(1)

        for (i in 0..2) {
            val y = padding + chartHeight * (i / 2f)
            drawLine(
                color = labelColor.copy(alpha = 0.12f),
                start = Offset(padding, y),
                end = Offset(size.width - padding, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        val points = daySessions.mapIndexed { idx, value ->
            val x = padding + chartWidth * (idx / 4f)
            val propY = value.toFloat() / maxVal
            val y = size.height - padding - (propY * chartHeight)
            Offset(x, y)
        }

        val fillPath = Path().apply {
            moveTo(padding, size.height - padding)
            points.forEach { lineTo(it.x, it.y) }
            lineTo(size.width - padding, size.height - padding)
            close()
        }
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(primaryColor.copy(alpha = 0.22f), Color.Transparent),
                startY = padding,
                endY = size.height - padding
            )
        )

        val linePath = Path().apply {
            points.forEachIndexed { i, pt ->
                if (i == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
            }
        }
        drawPath(
            path = linePath,
            color = primaryColor,
            style = Stroke(width = 3.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
        )

        points.forEach { pt ->
            drawCircle(
                color = Color.White,
                radius = 5.dp.toPx(),
                center = pt
            )
            drawCircle(
                color = primaryColor,
                radius = 3.dp.toPx(),
                center = pt
            )
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        listOf("Mon", "Tue", "Wed", "Thu", "Fri").forEach { text ->
            Text(
                text = text,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = labelColor,
                modifier = Modifier.width(36.dp),
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Beautiful floating interactive console which counts reps or manages a running stopwatch!
 */
@Composable
fun WorkoutPerformerConsole(
    workout: Workout,
    onDismiss: () -> Unit,
    onSaveRecord: (Int, Int) -> Unit
) {
    var repsEnter by remember { mutableStateOf("20") }
    var secondsTicker by remember { mutableStateOf(0) }
    var isRunning by remember { mutableStateOf(false) }

    LaunchedEffect(isRunning) {
        if (isRunning) {
            while (isRunning) {
                delay(1000L)
                secondsTicker++
            }
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("workout_console"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ACTIVE SESSION: ${workout.name.uppercase()}",
                    fontWeight = FontWeight.Black,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "dismiss", tint = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }

            if (workout.mode == "STOPWATCH") {
                // STOPWATCH MODE
                Text(
                    text = String.format("%02d:%02d", secondsTicker / 60, secondsTicker % 60),
                    fontSize = 44.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    textAlign = TextAlign.Center
                )

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = { isRunning = !isRunning },
                        colors = ButtonDefaults.buttonColors(containerColor = if (isRunning) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isRunning) "Pause" else "Start stopwatch")
                    }

                    if (secondsTicker > 0) {
                        Button(
                            onClick = {
                                isRunning = false
                                onSaveRecord(0, secondsTicker)
                            }
                        ) {
                            Icon(Icons.Default.Check, contentDescription = "save")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Store Session")
                        }
                    }
                }

                // Show dynamic user-custom prioritized details
                Text(
                    text = if (workout.priority == "HIGHER_TIME") {
                        "🔒 Plan hold constraint: Higher time scores better XP!"
                    } else {
                        "⚡ Sprints objective: Lower elapsed speed gets higher XP rewards!"
                    },
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            } else {
                // REPS CALCULATOR MODE
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(horizontal = 24.dp)
                ) {
                    IconButton(
                        onClick = {
                            val cr = repsEnter.toIntOrNull() ?: 0
                            if (cr > 1) repsEnter = (cr - 1).toString()
                        },
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                            .size(36.dp)
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "dec", tint = MaterialTheme.colorScheme.onPrimary)
                    }

                    OutlinedTextField(
                        value = repsEnter,
                        onValueChange = { repsEnter = it },
                        modifier = Modifier
                            .width(80.dp)
                            .testTag("reps_input"),
                        singleLine = true,
                        textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center, fontWeight = FontWeight.Bold),
                        label = { Text("Reps") }
                    )

                    IconButton(
                        onClick = {
                            val cr = repsEnter.toIntOrNull() ?: 0
                            repsEnter = (cr + 1).toString()
                        },
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                            .size(36.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "inc", tint = MaterialTheme.colorScheme.onPrimary)
                    }
                }

                Button(
                    onClick = {
                        val repsVal = repsEnter.toIntOrNull() ?: 15
                        onSaveRecord(repsVal, 0)
                    }
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = "done")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Complete set")
                }
            }
        }
    }
}

@Composable
fun AddWorkoutDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedMode by remember { mutableStateOf("STOPWATCH") } // "STOPWATCH" or "REPS"
    var selectedPriority by remember { mutableStateOf("HIGHER_TIME") } // "HIGHER_TIME" or "LOWER_TIME" or "REPS"

    val colorSwatches = listOf(
        "#FFFF8F00", // Orange
        "#FF00E5FF", // Cyan
        "#FFEC407A", // Pink
        "#FF66BB6A", // Green
        "#FF7C4DFF", // Lavender Purple
        "#FF29B6F6", // Deep sky blue
        "#FFFFEB3B", // Vibrant Lemon
        "#FFFF8A80"  // Soft Coral Red
    )
    var chosenColor by remember { mutableStateOf(colorSwatches[0]) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Create Workout Quest",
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
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Workout / Habit Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("add_workout_name")
                )

                Text("Calibration Mode", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FilterChip(
                        selected = selectedMode == "STOPWATCH",
                        onClick = {
                            selectedMode = "STOPWATCH"
                            selectedPriority = "HIGHER_TIME"
                        },
                        label = { Text("Stopwatch / Timer") }
                    )
                    FilterChip(
                        selected = selectedMode == "REPS",
                        onClick = {
                            selectedMode = "REPS"
                            selectedPriority = "REPS"
                        },
                        label = { Text("Reps Counter") }
                    )
                }

                if (selectedMode == "STOPWATCH") {
                    Text("Scoring Priority Protocol", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FilterChip(
                            selected = selectedPriority == "HIGHER_TIME",
                            onClick = { selectedPriority = "HIGHER_TIME" },
                            label = { Text("PLANK (High Time)") }
                        )
                        FilterChip(
                            selected = selectedPriority == "LOWER_TIME",
                            onClick = { selectedPriority = "LOWER_TIME" },
                            label = { Text("SPRINT (Low Time)") }
                        )
                    }
                }

                // CUSTOM CHOOSE PROPER COLOR PALETTE GRID:
                Text("Select custom color palette", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    colorSwatches.forEach { colStr ->
                        val colHex = Color(android.graphics.Color.parseColor(colStr))
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(colHex)
                                .border(
                                    width = if (chosenColor == colStr) 3.dp else 0.dp,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    shape = CircleShape
                                )
                                .bounceClick { chosenColor = colStr }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onAdd(name, selectedMode, selectedPriority, chosenColor)
                    }
                }
            ) {
                Text("Initiate habit")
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
fun WorkoutMiniHistoryGraph(records: List<WorkoutRecord>, workout: Workout, color: Color) {
    // Sort records by timestamp, take up to the last 7 logs
    val recentRecords = remember(records) {
        records.sortedBy { it.timestamp }.takeLast(7)
    }

    if (recentRecords.size < 2) {
        // If only 1 record, draw a clean horizontal progress bar metric.
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Session Log #1:",
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.outline,
                fontWeight = FontWeight.Bold
            )
            val rec = recentRecords.first()
            val scoreText = if (workout.mode == "REPS") "${rec.repsAchieved} reps" else "${rec.secondsAchieved}s"
            Text(
                text = scoreText,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                val factor = if (workout.mode == "REPS") {
                    (rec.repsAchieved.toFloat() / 50f).coerceIn(0.1f, 1f)
                } else {
                    (rec.secondsAchieved.toFloat() / 300f).coerceIn(0.1f, 1f)
                }
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(factor)
                        .background(color, RoundedCornerShape(3.dp))
                )
            }
        }
    } else {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "VISUAL HABIT TREND (LAST 7 SESSIONS)",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.outline
                )
                val lastVal = recentRecords.last()
                val trendLabel = if (workout.mode == "REPS") "${lastVal.repsAchieved} reps" else "${lastVal.secondsAchieved}s loaded"
                Text(
                    text = trendLabel,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = color
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .background(color.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                val chartWidth = size.width
                val chartHeight = size.height

                val values = recentRecords.map {
                    if (workout.mode == "REPS") it.repsAchieved.toFloat() else it.secondsAchieved.toFloat()
                }
                val minVal = values.minOrNull() ?: 0f
                val maxVal = (values.maxOrNull() ?: 1f).coerceAtLeast(minVal + 1f)
                val spread = maxVal - minVal

                val points = recentRecords.mapIndexed { index, record ->
                    val x = if (recentRecords.size > 1) {
                        index.toFloat() / (recentRecords.size - 1) * chartWidth
                    } else {
                        chartWidth / 2
                    }
                    val currentVal = if (workout.mode == "REPS") record.repsAchieved.toFloat() else record.secondsAchieved.toFloat()
                    val normalizedY = if (spread > 0) (currentVal - minVal) / spread else 0.5f
                    // Draw y inverted
                    val y = chartHeight - (normalizedY * (chartHeight - 8f)) - 4f
                    Offset(x, y)
                }

                // Draw gradient fill under curve
                val fillPath = Path().apply {
                    moveTo(0f, chartHeight)
                    points.forEach { lineTo(it.x, it.y) }
                    lineTo(chartWidth, chartHeight)
                    close()
                }
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(color.copy(alpha = 0.25f), Color.Transparent),
                        startY = 0f,
                        endY = chartHeight
                    )
                )

                // Draw line sparkline
                val linePath = Path().apply {
                    points.forEachIndexed { i, offset ->
                        if (i == 0) moveTo(offset.x, offset.y) else lineTo(offset.x, offset.y)
                    }
                }
                drawPath(
                    path = linePath,
                    color = color,
                    style = Stroke(width = 2.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
                )

                // Draw nodes
                points.forEach { pt ->
                    drawCircle(
                        color = Color.White,
                        radius = 3.dp.toPx(),
                        center = pt
                    )
                    drawCircle(
                        color = color,
                        radius = 2.dp.toPx(),
                        center = pt
                    )
                }
            }
        }
    }
}
