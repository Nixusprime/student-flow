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
import com.example.ui.components.ProgressCurve
import com.example.ui.components.EpicBannerCard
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
    val profile by viewModel.profile.collectAsState()
    val haptic = LocalHapticFeedback.current

    var showAddDialog by remember { mutableStateOf(false) }
    var editingWorkout by remember { mutableStateOf<Workout?>(null) }
    var exerciseFocus by remember { mutableStateOf<Workout?>(null) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    showAddDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_workout_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Goal")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add Workout", fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("workout_screen"),
            contentPadding = PaddingValues(bottom = 80.dp, top = 16.dp, start = 16.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // TOP HEADER INTRO
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    com.example.ui.components.EpicBannerCard(
                        title = "THE IRON SANCTUARY",
                        tagline = "Harness physical excellence! Crush training sets to earn glorious combat attributes.",
                        decorationEmoji = "💪⚡",
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Text(
                        text = "Strict workout calibration & progress curves",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.outline
                    )
                    
                    // Workout Level & XP progress bar
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                        imageVector = Icons.Default.FitnessCenter,
                                        contentDescription = "Workout Level",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "ATHLETIC LEVEL",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 1.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.primary)
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "LVL ${profile.level}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                            
                            val neededXp = profile.xpNeededForNextLevel()
                            val progressFraction = (profile.xp.toFloat() / neededXp).coerceIn(0f, 1f)
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Workout XP Progress",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${profile.xp} / ${neededXp} XP",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            
                            LinearProgressIndicator(
                                progress = { progressFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp)),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                            )
                        }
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
                        .bounceClick {
                            exerciseFocus = if (exerciseFocus?.id == item.id) null else item
                        }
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

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { editingWorkout = item },
                                    modifier = Modifier.testTag("edit_workout_${item.id}")
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f))
                                }
                                IconButton(
                                    onClick = { viewModel.deleteWorkout(item.id) },
                                    modifier = Modifier.testTag("delete_workout_${item.id}")
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error.copy(alpha = 0.6f))
                                }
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

                        // Today's log display and UNDO/REDO support!
                        val todayMs = System.currentTimeMillis()
                        val isTodayLogged = mRecords.any { rec ->
                            val cal1 = java.util.Calendar.getInstance().apply { timeInMillis = rec.timestamp }
                            val cal2 = java.util.Calendar.getInstance().apply { timeInMillis = todayMs }
                            cal1.get(java.util.Calendar.YEAR) == cal2.get(java.util.Calendar.YEAR) &&
                            cal1.get(java.util.Calendar.DAY_OF_YEAR) == cal2.get(java.util.Calendar.DAY_OF_YEAR)
                        }

                        if (isTodayLogged) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val todayRec = mRecords.first { rec ->
                                    val cal1 = java.util.Calendar.getInstance().apply { timeInMillis = rec.timestamp }
                                    val cal2 = java.util.Calendar.getInstance().apply { timeInMillis = todayMs }
                                    cal1.get(java.util.Calendar.YEAR) == cal2.get(java.util.Calendar.YEAR) &&
                                    cal1.get(java.util.Calendar.DAY_OF_YEAR) == cal2.get(java.util.Calendar.DAY_OF_YEAR)
                                }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "logged",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (item.mode == "STOPWATCH") {
                                            "Today: ${todayRec.secondsAchieved / 60}m ${todayRec.secondsAchieved % 60}s"
                                        } else {
                                            "Today: ${todayRec.repsAchieved} reps"
                                        },
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                TextButton(
                                    onClick = { viewModel.undoLastWorkoutRecord(item.id, item.name) },
                                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.height(30.dp)
                                ) {
                                    Icon(Icons.Default.Undo, contentDescription = "Undo", modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Undo Today", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Inline dynamic performer panel!
                        AnimatedVisibility(
                            visible = exerciseFocus?.id == item.id,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column {
                                Spacer(modifier = Modifier.height(16.dp))
                                WorkoutPerformerConsole(
                                    workout = item,
                                    onDismiss = { exerciseFocus = null },
                                    onSaveRecord = { reps, secs ->
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        viewModel.logWorkoutSession(item.id, item.name, reps, secs)
                                        exerciseFocus = null
                                    }
                                )
                            }
                        }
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

    if (editingWorkout != null) {
        EditWorkoutDialog(
            workout = editingWorkout!!,
            onDismiss = { editingWorkout = null },
            onSave = { updated ->
                viewModel.updateWorkout(updated)
                editingWorkout = null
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

            val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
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
                                Calendar.SATURDAY -> 5
                                Calendar.SUNDAY -> 6
                                else -> -1
                            }
                            d == index
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(10.dp))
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
                                fontSize = 10.sp,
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
                        Calendar.SATURDAY -> 5
                        Calendar.SUNDAY -> 6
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
        val counts = IntArray(7)
        val cal = Calendar.getInstance()
        records.forEach { r ->
            cal.timeInMillis = r.timestamp
            val index = when (cal.get(Calendar.DAY_OF_WEEK)) {
                Calendar.MONDAY -> 0
                Calendar.TUESDAY -> 1
                Calendar.WEDNESDAY -> 2
                Calendar.THURSDAY -> 3
                Calendar.FRIDAY -> 4
                Calendar.SATURDAY -> 5
                Calendar.SUNDAY -> 6
                else -> -1
            }
            if (index in 0..6) {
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
            val x = padding + chartWidth * (idx / 6f)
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
        listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach { text ->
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

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { isRunning = !isRunning },
                        colors = ButtonDefaults.buttonColors(containerColor = if (isRunning) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary)
                    ) {
                        Icon(if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isRunning) "Pause" else "Start")
                    }

                    if (secondsTicker > 0) {
                        Button(
                            onClick = {
                                isRunning = false
                                secondsTicker = 0
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "reset")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reset")
                        }

                        Button(
                            onClick = {
                                isRunning = false
                                onSaveRecord(0, secondsTicker)
                            }
                        ) {
                            Icon(Icons.Default.Check, contentDescription = "save")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Store")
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
                var isCustomColorMode by remember { mutableStateOf(!colorSwatches.contains(chosenColor)) }
                var customColorInput by remember { mutableStateOf(if (isCustomColorMode) chosenColor else "#005FB8") }

                Text("Select custom color palette", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    colorSwatches.forEach { colStr ->
                        val colHex = Color(android.graphics.Color.parseColor(colStr))
                        val isPicked = !isCustomColorMode && chosenColor == colStr
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(colHex)
                                .border(
                                    width = if (isPicked) 2.5.dp else 1.dp,
                                    color = if (isPicked) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable {
                                    isCustomColorMode = false
                                    chosenColor = colStr
                                }
                        )
                    }

                    // Palette Custom Option
                    val customColPreview = try { Color(android.graphics.Color.parseColor(customColorInput)) } catch (e: Exception) { MaterialTheme.colorScheme.outline }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(if (isCustomColorMode) customColPreview else MaterialTheme.colorScheme.surfaceVariant)
                            .border(
                                width = if (isCustomColorMode) 2.5.dp else 1.dp,
                                color = if (isCustomColorMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                shape = CircleShape
                            )
                            .clickable {
                                isCustomColorMode = true
                                chosenColor = customColorInput
                            }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = "Custom",
                            tint = if (isCustomColorMode) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                if (isCustomColorMode) {
                    OutlinedTextField(
                        value = customColorInput,
                        onValueChange = { input ->
                            customColorInput = input
                            if (input.matches(Regex("^#[0-9a-fA-F]{6}$"))) {
                                chosenColor = input
                            }
                        },
                        label = { Text("Custom Hex Accent", fontSize = 10.sp) },
                        placeholder = { Text("#005FB8", fontSize = 10.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().height(56.dp)
                    )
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
fun EditWorkoutDialog(
    workout: Workout,
    onDismiss: () -> Unit,
    onSave: (Workout) -> Unit
) {
    var name by remember { mutableStateOf(workout.name) }
    var selectedMode by remember { mutableStateOf(workout.mode) } // "STOPWATCH" or "REPS"
    var selectedPriority by remember { mutableStateOf(workout.priority) } // "HIGHER_TIME" or "LOWER_TIME" or "REPS"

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
    var chosenColor by remember { mutableStateOf(workout.hexColor) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Modify Workout Quest",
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
                    modifier = Modifier.fillMaxWidth().testTag("edit_workout_name")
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
                var isCustomColorMode by remember { mutableStateOf(!colorSwatches.contains(chosenColor)) }
                var customColorInput by remember { mutableStateOf(if (isCustomColorMode) chosenColor else "#005FB8") }

                Text("Select custom color palette", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    colorSwatches.forEach { colStr ->
                        val colHex = Color(android.graphics.Color.parseColor(colStr))
                        val isPicked = !isCustomColorMode && chosenColor.equals(colStr, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(colHex)
                                .border(
                                    width = if (isPicked) 2.5.dp else 1.dp,
                                    color = if (isPicked) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable {
                                    isCustomColorMode = false
                                    chosenColor = colStr
                                }
                        )
                    }

                    // Palette Custom Option
                    val customColPreview = try { Color(android.graphics.Color.parseColor(customColorInput)) } catch (e: Exception) { MaterialTheme.colorScheme.outline }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(if (isCustomColorMode) customColPreview else MaterialTheme.colorScheme.surfaceVariant)
                            .border(
                                width = if (isCustomColorMode) 2.5.dp else 1.dp,
                                color = if (isCustomColorMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                shape = CircleShape
                            )
                            .clickable {
                                isCustomColorMode = true
                                chosenColor = customColorInput
                            }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = "Custom",
                            tint = if (isCustomColorMode) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                if (isCustomColorMode) {
                    OutlinedTextField(
                        value = customColorInput,
                        onValueChange = { input ->
                            customColorInput = input
                            if (input.matches(Regex("^#[0-9a-fA-F]{6}$"))) {
                                chosenColor = input
                            }
                        },
                        label = { Text("Custom Hex Accent", fontSize = 10.sp) },
                        placeholder = { Text("#005FB8", fontSize = 10.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().height(56.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(workout.copy(name = name, mode = selectedMode, priority = selectedPriority, hexColor = chosenColor))
                    }
                }
            ) {
                Text("Save changes")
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
    // Group records by calendar date, and aggregate reps/seconds to be day-based
    val recentRecords = remember(records) {
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
        val grouped = records.groupBy { sdf.format(java.util.Date(it.timestamp)) }
        grouped.map { (dateStr, list) ->
            WorkoutRecord(
                id = list.first().id,
                workoutId = list.first().workoutId,
                timestamp = list.maxOf { it.timestamp },
                repsAchieved = list.sumOf { it.repsAchieved },
                secondsAchieved = list.sumOf { it.secondsAchieved }
            )
        }.sortedBy { it.timestamp }.takeLast(7)
    }

    if (recentRecords.size < 2) {
        // If only 1 record, draw a clean horizontal progress bar metric.
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Day Progress Log:",
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.outline,
                fontWeight = FontWeight.Bold
            )
            val rec = recentRecords.firstOrNull()
            val scoreText = if (rec == null) "0" else (if (workout.mode == "REPS") "${rec.repsAchieved} reps" else "${rec.secondsAchieved}s")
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
                val factor = if (rec == null) 0.1f else (if (workout.mode == "REPS") {
                    (rec.repsAchieved.toFloat() / 50f).coerceIn(0.1f, 1f)
                } else {
                    (rec.secondsAchieved.toFloat() / 300f).coerceIn(0.1f, 1f)
                })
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
                    text = "VISUAL HABIT TREND (LAST 7 ACTIVE DAYS)",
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

