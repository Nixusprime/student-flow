package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import coil.compose.AsyncImage
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import com.example.data.model.*
import com.example.ui.components.bounceClick
import com.example.ui.components.ProgressCurve
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.SimulatedNotification
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    profile: UserProfile,
    onNavigateToRoute: (String) -> Unit
) {
    val classes by viewModel.allClasses.collectAsState()
    val workouts by viewModel.allWorkouts.collectAsState()
    val assignments by viewModel.allAssignments.collectAsState()
    val missions by viewModel.allMissions.collectAsState()
    val records by viewModel.allRecords.collectAsState()
    val simulatedNotifications by viewModel.simulatedNotifications.collectAsState()

    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    var prevNotifCount by remember { mutableStateOf(simulatedNotifications.size) }
    var showProfileEditDialog by remember { mutableStateOf(false) }

    var isReorderMode by remember { mutableStateOf(false) }

    val defaultOrder = listOf("SCHEDULE", "WORKOUT", "ASSIGNMENTS", "MISSIONS")
    val orderList = remember(profile.dashboardOrder) {
        val parsed = profile.dashboardOrder.split(",").map { it.trim().uppercase() }.filter { it.isNotEmpty() }
        val merged = parsed.toMutableList()
        defaultOrder.forEach { item ->
            if (!merged.contains(item)) {
                merged.add(item)
            }
        }
        merged.toList()
    }

    fun moveItem(item: String, up: Boolean) {
        val index = orderList.indexOf(item)
        if (index == -1) return
        val newIndex = if (up) index - 1 else index + 1
        if (newIndex in orderList.indices) {
            val newList = orderList.toMutableList()
            newList.removeAt(index)
            newList.add(newIndex, item)
            viewModel.updateDashboardOrder(newList.joinToString(","))
            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
        }
    }

    LaunchedEffect(simulatedNotifications.size) {
        if (simulatedNotifications.size > prevNotifCount) {
            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
        }
        prevNotifCount = simulatedNotifications.size
    }

    // Filter today's classes
    val cal = Calendar.getInstance()
    val currentDayOfWeek = when (cal.get(Calendar.DAY_OF_WEEK)) {
        Calendar.MONDAY -> 1
        Calendar.TUESDAY -> 2
        Calendar.WEDNESDAY -> 3
        Calendar.THURSDAY -> 4
        Calendar.FRIDAY -> 5
        else -> 1 // Default
    }
    val todayClasses = classes.filter { it.dayOfWeek == currentDayOfWeek && (it.isRecurring || it.weekOffset == 0) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("dashboard_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. MAIN HERO HEADER: AVATAR & LEVEL SYSTEM
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    // Quick Edit pen in top right!
                    IconButton(
                        onClick = { showProfileEditDialog = true },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(32.dp)
                            .testTag("edit_profile_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Profile",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth().padding(end = 24.dp)
                        ) {
                            // Avatar Badge with Level Text
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .clickable { showProfileEditDialog = true }
                            ) {
                                val pic = profile.profilePicUrl
                                val isUriPrImage = pic.startsWith("http://", ignoreCase = true) || 
                                              pic.startsWith("https://", ignoreCase = true) || 
                                              pic.startsWith("content://", ignoreCase = true) || 
                                              pic.startsWith("file://", ignoreCase = true)
                                if (isUriPrImage) {
                                    AsyncImage(
                                        model = pic,
                                        contentDescription = "Profile Picture",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                    )
                                } else {
                                    Text(
                                        text = pic.ifEmpty { "👑" },
                                        fontSize = 32.sp
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { showProfileEditDialog = true }
                            ) {
                                Text(
                                    text = profile.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = profile.motto.ifEmpty { "Click here to add motto!" },
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.outline,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Box(
                                    modifier = Modifier
                                        .padding(top = 4.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "LVL ${profile.level}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }

                        // Strict XP Progress Indicator
                        val neededXp = profile.xpNeededForNextLevel()
                        val progressFraction = (profile.xp.toFloat() / neededXp).coerceIn(0f, 1f)

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "XP Progress",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${profile.xp} / ${neededXp} XP",
                                    fontSize = 12.sp,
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
        }

        // 2. MAIN NAVIGATIONAL TILES
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isReorderMode) "🔧 REORDER DASHBOARD" else "YOUR ACTIVE DASHBOARDS",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    letterSpacing = 1.sp,
                    color = if (isReorderMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                )
                if (isReorderMode) {
                    TextButton(
                        onClick = { isReorderMode = false },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.height(28.dp).testTag("exit_reorder_mode")
                    ) {
                        Text("Done", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Text(
                        text = "(Press & hold to reorder)",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            }
        }

        orderList.forEach { key ->
            when (key) {
                "SCHEDULE" -> {
                    // MODULE A: CLASSES SCHEDULE PREVIEW CARD
                    item {
                        DashboardOverviewTile(
                            title = "COLLEGE SCHEDULE",
                            tagline = "Today: ${todayClasses.size} lectures",
                            icon = Icons.Default.CalendarMonth,
                            colorAccent = MaterialTheme.colorScheme.primary,
                            testTag = "tile_schedule",
                            onClick = { onNavigateToRoute("schedule") },
                            isReorderMode = isReorderMode,
                            onMoveUp = { moveItem("SCHEDULE", up = true) },
                            onMoveDown = { moveItem("SCHEDULE", up = false) },
                            onLongClick = { isReorderMode = true }
                        ) {
                            if (todayClasses.isEmpty()) {
                                Text(
                                    text = "No classes scheduled for today. Relax, or prepare for tomorrow!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            } else {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(top = 8.dp)
                                ) {
                                    todayClasses.take(2).forEach { cl ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color(android.graphics.Color.parseColor(cl.hexColor)).copy(alpha = 0.15f))
                                                .padding(8.dp)
                                        ) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .clip(CircleShape)
                                                        .background(Color(android.graphics.Color.parseColor(cl.hexColor)))
                                                )
                                                Column {
                                                    Text(
                                                        text = cl.className,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.sp,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = cl.room,
                                                        fontSize = 11.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                            Text(
                                                text = "${cl.startTime} - ${cl.endTime}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                "WORKOUT" -> {
                    // MODULE B: WORKOUTS ROUTINES CARD
                    item {
                        val totalLogged = records.size
                        DashboardOverviewTile(
                            title = "WORKOUT ROUTINES",
                            tagline = "$totalLogged total habits recorded",
                            icon = Icons.Default.FitnessCenter,
                            colorAccent = MaterialTheme.colorScheme.secondary,
                            testTag = "tile_workouts",
                            onClick = { onNavigateToRoute("workouts") },
                            isReorderMode = isReorderMode,
                            onMoveUp = { moveItem("WORKOUT", up = true) },
                            onMoveDown = { moveItem("WORKOUT", up = false) },
                            onLongClick = { isReorderMode = true }
                        ) {
                            // Quick display of exercises available
                            if (workouts.isEmpty()) {
                                Text(
                                    text = "No workout habits added yet. Create stopwatch/reps sets!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            } else {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(top = 8.dp)
                                ) {
                                    workouts.take(2).forEach { wk ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = if (wk.mode == "STOPWATCH") Icons.Default.Timer else Icons.Default.Numbers,
                                                    contentDescription = "mode",
                                                    tint = Color(android.graphics.Color.parseColor(wk.hexColor)),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = wk.name,
                                                    fontWeight = FontWeight.Medium,
                                                    fontSize = 13.sp
                                                )
                                            }
                                            Text(
                                                text = if (wk.mode == "STOPWATCH") "Stopwatch (${if (wk.priority == "HIGHER_TIME") "Plank" else "Run"})" else "Reps Counter",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.outline
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                "ASSIGNMENTS" -> {
                    // MODULE C: ASSIGNMENTS CARD
                    item {
                        val pendingAssignments = assignments.filter { !it.isCompleted }
                        DashboardOverviewTile(
                            title = "ACADEMIC ASSIGNMENTS",
                            tagline = "${pendingAssignments.size} items pending",
                            icon = Icons.Default.Assignment,
                            colorAccent = MaterialTheme.colorScheme.tertiary,
                            testTag = "tile_assignments",
                            onClick = { onNavigateToRoute("assignments") },
                            isReorderMode = isReorderMode,
                            onMoveUp = { moveItem("ASSIGNMENTS", up = true) },
                            onMoveDown = { moveItem("ASSIGNMENTS", up = false) },
                            onLongClick = { isReorderMode = true }
                        ) {
                            if (pendingAssignments.isEmpty()) {
                                Text(
                                    text = "All caught up! Zero pending academic items.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            } else {
                                val nextAssignment = pendingAssignments.first()
                                val dateSdf = SimpleDateFormat("MMM dd", Locale.getDefault())
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(top = 8.dp)
                                ) {
                                    Text(
                                        text = "NEXT DUE:",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = nextAssignment.topic,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(MaterialTheme.colorScheme.tertiaryContainer)
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = dateSdf.format(Date(nextAssignment.dueDate)),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onTertiaryContainer
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                "MISSIONS" -> {
                    // MODULE D: DAILY MISSIONS & QUESTS
                    item {
                        val completedMissions = missions.count { it.isCompleted }
                        val completionRate = if (missions.isEmpty()) 0f else (completedMissions.toFloat() / missions.size)
                        DashboardOverviewTile(
                            title = "DAILY MISSIONS & QUESTS",
                            tagline = "$completedMissions / ${missions.size} completed",
                            icon = Icons.Default.EmojiEvents,
                            colorAccent = MaterialTheme.colorScheme.primary,
                            testTag = "tile_missions",
                            onClick = { onNavigateToRoute("missions") },
                            isReorderMode = isReorderMode,
                            onMoveUp = { moveItem("MISSIONS", up = true) },
                            onMoveDown = { moveItem("MISSIONS", up = false) },
                            onLongClick = { isReorderMode = true }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Small completion arc chart
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.size(54.dp)
                                ) {
                                    val strokeColor = MaterialTheme.colorScheme.primary
                                    val trackColor = MaterialTheme.colorScheme.surfaceVariant
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        drawArc(
                                            color = trackColor,
                                            startAngle = 0f,
                                            sweepAngle = 360f,
                                            useCenter = false,
                                            style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                        drawArc(
                                            color = strokeColor,
                                            startAngle = -90f,
                                            sweepAngle = completionRate * 360f,
                                            useCenter = false,
                                            style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                    }
                                    Text(
                                        text = "${(completionRate * 100).toInt()}%",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Daily Quest Achievement",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = if (completionRate >= 1.0f) "All daily objectives crushed!" else "Crush more objectives to earn extra levels!",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. RECENTS DYNAMIC REMAINDERS / SIMULATED ALARMS SECTION
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ACTIVE REMAINDERS LOG",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.padding(start = 4.dp)
                )
                if (simulatedNotifications.isNotEmpty()) {
                    TextButton(onClick = { viewModel.clearSimulatedNotifications() }) {
                        Text("Clear Logs", fontSize = 11.sp)
                    }
                }
            }
        }

        if (simulatedNotifications.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsNone,
                            contentDescription = "bell",
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No alarms triggered recently",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Only system remainder alerts configured in Settings will populate here.",
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }
        } else {
            items(simulatedNotifications.take(4), key = { it.id }) { notif ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (notif.category) {
                                    "Schedule Reminder" -> Icons.Default.CalendarMonth
                                    "Workout Reminder" -> Icons.Default.FitnessCenter
                                    "Assignment Reminder" -> Icons.Default.Assignment
                                    else -> Icons.Default.NotificationsActive
                                },
                                contentDescription = "icon",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = notif.category.uppercase(),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Just Now",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }
                            Text(
                                text = notif.message,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }

    if (showProfileEditDialog) {
        EditProfileDialog(
            profile = profile,
            onDismiss = { showProfileEditDialog = false },
            onSave = { name, motto, picUrl ->
                viewModel.updateUserProfile(name, motto, picUrl)
                showProfileEditDialog = false
            }
        )
    }
}

@Composable
fun DashboardOverviewTile(
    title: String,
    tagline: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    colorAccent: Color,
    testTag: String,
    onClick: () -> Unit,
    isReorderMode: Boolean = false,
    onMoveUp: (() -> Unit)? = null,
    onMoveDown: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(isReorderMode) {
                detectTapGestures(
                    onLongPress = {
                        haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                        onLongClick?.invoke()
                    },
                    onTap = { if (!isReorderMode) onClick() }
                )
            }
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = colorAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            letterSpacing = 0.5.sp,
                            color = colorAccent
                        )
                        Text(
                            text = tagline,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
                if (isReorderMode) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { onMoveUp?.invoke() },
                            modifier = Modifier.size(32.dp).testTag("${testTag}_move_up")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowUpward,
                                contentDescription = "Move Up",
                                tint = colorAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = { onMoveDown?.invoke() },
                            modifier = Modifier.size(32.dp).testTag("${testTag}_move_down")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowDownward,
                                contentDescription = "Move Down",
                                tint = colorAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                } else {
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Navigate",
                        tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
fun EditProfileDialog(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (name: String, motto: String, picUrl: String) -> Unit
) {
    var name by remember { mutableStateOf(profile.name) }
    var motto by remember { mutableStateOf(profile.motto) }
    var picUrl by remember { mutableStateOf(profile.profilePicUrl) }

    val context = androidx.compose.ui.platform.LocalContext.current
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        uri?.let {
            try {
                val contentResolver = context.contentResolver
                val takeFlags: Int = android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                contentResolver.takePersistableUriPermission(it, takeFlags)
            } catch (e: Exception) {
                // Ignore if not supported by provider
            }
            picUrl = it.toString()
        }
    }

    val presetEmojis = listOf("👑", "🔥", "🦄", "🎯", "🤖", "🏋️", "⚡", "🎓", "🎮", "🌟", "🐱", "🐲")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Customize Profile",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.primary
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Live visual circular avatar preview
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .align(Alignment.CenterHorizontally),
                    contentAlignment = Alignment.Center
                ) {
                    val isUriPrImage = picUrl.startsWith("http://", ignoreCase = true) || 
                                  picUrl.startsWith("https://", ignoreCase = true) || 
                                  picUrl.startsWith("content://", ignoreCase = true) || 
                                  picUrl.startsWith("file://", ignoreCase = true)
                    if (isUriPrImage) {
                        AsyncImage(
                            model = picUrl,
                            contentDescription = "Preview",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop
                        )
                    } else {
                        Text(picUrl.ifEmpty { "👑" }, fontSize = 28.sp)
                    }
                }

                // Name Field
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Display Name") },
                    placeholder = { Text("Enter your hero name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("edit_profile_name_input")
                )

                // Motto Field
                OutlinedTextField(
                    value = motto,
                    onValueChange = { motto = it },
                    label = { Text("Motto") },
                    placeholder = { Text("Enter your daily motto") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("edit_profile_motto_input")
                )

                // Device Photo Picker Button
                Button(
                    onClick = { photoPickerLauncher.launch("image/*") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = "Gallery", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Choose from Phone Storage", fontSize = 13.sp)
                }

                // Profile Image Selection
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "OR CHOOSE AVATAR EMOJI / URL",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.outline
                    )

                    // Presets
                    androidx.compose.foundation.lazy.LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(presetEmojis) { emoji ->
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (picUrl == emoji) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .border(
                                        width = 1.5.dp,
                                        color = if (picUrl == emoji) MaterialTheme.colorScheme.primary else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { picUrl = emoji }
                            ) {
                                Text(emoji, fontSize = 20.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Custom URL Field
                    OutlinedTextField(
                        value = picUrl,
                        onValueChange = { picUrl = it },
                        label = { Text("Avatar URL or custom Emoji") },
                        placeholder = { Text("https://example.com/image.jpg") },
                        singleLine = true,
                        trailingIcon = {
                            if (picUrl.isNotEmpty()) {
                                IconButton(onClick = { picUrl = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("edit_profile_pic_input")
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(name.trim(), motto.trim(), picUrl.trim())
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

