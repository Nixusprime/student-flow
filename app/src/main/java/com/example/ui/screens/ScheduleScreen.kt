package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CollegeClass
import com.example.ui.components.bounceClick
import com.example.ui.viewmodel.MainViewModel
import java.util.*

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun ScheduleScreen(viewModel: MainViewModel) {
    val classes by viewModel.allClasses.collectAsState()
    val selectedDay by viewModel.selectedDayOfWeek.collectAsState()
    val weekOffset by viewModel.selectedWeekOffset.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }

    // Filter classes of the currently shown week and day of week
    val dailyClasses = classes
        .filter { it.dayOfWeek == selectedDay && (it.isRecurring || it.weekOffset == weekOffset) }
        .sortedBy { it.startTime }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("schedule_screen"),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_class_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Class")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // 1. SUB HEADER WITH WEEK OFFSET SELECTOR (SCROLL TO OTHER WEEKS)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { viewModel.setWeekOffset(weekOffset - 1) },
                        modifier = Modifier.testTag("prev_week")
                    ) {
                        Icon(Icons.Default.ArrowBackIos, contentDescription = "Previous Week", modifier = Modifier.size(16.dp))
                    }

                    Text(
                        text = when (weekOffset) {
                            0 -> "CURRENT WEEK"
                            1 -> "NEXT WEEK"
                            -1 -> "PREV WEEK"
                            else -> if (weekOffset > 0) "WEEK +$weekOffset" else "WEEK $weekOffset"
                        },
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )

                    IconButton(
                        onClick = { viewModel.setWeekOffset(weekOffset + 1) },
                        modifier = Modifier.testTag("next_week")
                    ) {
                        Icon(Icons.Default.ArrowForwardIos, contentDescription = "Next Week", modifier = Modifier.size(16.dp))
                    }
                }
            }

            // 2. HORIZONTAL DAY SELECTOR (MON - FRI ONLY)
            val weekDays = listOf(
                DayInfo(1, "MON", "Mon"),
                DayInfo(2, "TUE", "Tue"),
                DayInfo(3, "WED", "Wed"),
                DayInfo(4, "THU", "Thu"),
                DayInfo(5, "FRI", "Fri")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                weekDays.forEach { item ->
                    val isSelected = selectedDay == item.id
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                            )
                            .bounceClick {
                                viewModel.setDayOfWeek(item.id)
                            }
                            .padding(vertical = 12.dp)
                    ) {
                        Text(
                            text = item.shortName,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3. VERTICAL TIMELINE WITH NODES AND SEEK BARS
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                if (dailyClasses.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.EventBusy,
                            contentDescription = "No classes",
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(54.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No Classes Logged Today",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Tap the '+' floating button below to place a custom class node into this day.",
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                    }
                } else {
                    Row(modifier = Modifier.fillMaxSize()) {
                        // Vertical Timeline Axis Container on the left
                        Column(
                            modifier = Modifier
                                .width(60.dp)
                                .fillMaxHeight()
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .width(2.dp)
                                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                // We will draw the timeline nodes statically aligned next to items.
                                // For simplicity and perfect sync, we can render the timeline dynamically inside each row of a LazyColumn!
                            }
                        }

                        // We can actually represent the nodes directly inside each list item. Let's do that for flawless visual coordination!
                    }

                    // FLAWLESS SYSTEM: LAZYCOLUMN THAT EMBEDS NODE TIMELINE & CARD SIDE-BY-SIDE
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        items(dailyClasses, key = { it.id }) { item ->
                            val progressFactor = calculateClassProgress(item.startTime, item.endTime)
                            val isActive = progressFactor > 0f && progressFactor < 1f

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .animateContentSize(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // 1. Left Node Column
                                Column(
                                    modifier = Modifier.width(68.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = item.startTime,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    // Timeline Node circle
                                    Box(
                                        modifier = Modifier
                                            .padding(vertical = 4.dp)
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .border(
                                                width = 2.dp,
                                                color = if (isActive) MaterialTheme.colorScheme.primary else Color(android.graphics.Color.parseColor(item.hexColor)),
                                                shape = CircleShape
                                            )
                                            .background(
                                                if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                                            )
                                    )

                                    Text(
                                        text = item.endTime,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }

                                // 2. Right Class details Card
                                val cardColor = Color(android.graphics.Color.parseColor(item.hexColor))
                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("class_card_${item.id}"),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    elevation = CardDefaults.cardElevation(defaultElevation = if (isActive) 5.dp else 1.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                SolidColor(if (isActive) cardColor.copy(alpha = 0.15f) else Color.Transparent)
                                            )
                                            .padding(14.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = item.className,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 14.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            IconButton(
                                                onClick = { viewModel.deleteClass(item.id) },
                                                modifier = Modifier.size(24.dp).testTag("delete_class_${item.id}")
                                            ) {
                                                Icon(
                                                    Icons.Default.Delete,
                                                    contentDescription = "Delete",
                                                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Place,
                                                contentDescription = "location",
                                                tint = cardColor,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = item.room,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))

                                        // SUBTLE SEEKBAR (Class progress indicator)
                                        val displayProgress = progressFactor.coerceIn(0f, 1f)
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            LinearProgressIndicator(
                                                progress = { displayProgress },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(6.dp)
                                                    .clip(RoundedCornerShape(3.dp)),
                                                color = cardColor,
                                                trackColor = cardColor.copy(alpha = 0.2f)
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = if (progressFactor >= 1.0f) "Concluded" else if (progressFactor <= 0.0f) "Upcoming" else "In Session",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = cardColor
                                                )
                                                if (progressFactor > 0f && progressFactor < 1f) {
                                                    Text(
                                                        text = "${(displayProgress * 100).toInt()}% completed",
                                                        fontSize = 10.sp,
                                                        color = MaterialTheme.colorScheme.outline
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
            }
        }

        // Add class popup dialog
        if (showAddDialog) {
            AddClassDialog(
                onDismiss = { showAddDialog = false },
                onAdd = { name, room, selectedDay, start, end, classColor, isRecur ->
                    viewModel.addClass(name, room, selectedDay, start, end, classColor, isRecur)
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun AddClassDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, Int, String, String, String, Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var room by remember { mutableStateOf("") }
    var dayOfWeek by remember { mutableStateOf(1) } // Mon = 1
    var startTime by remember { mutableStateOf("09:00") }
    var endTime by remember { mutableStateOf("10:30") }
    var isRecurring by remember { mutableStateOf(true) }

    val colorsList = listOf(
        "#FFBA8DF3", // Violet Cosmic
        "#FF00E5FF", // Cyan Neon
        "#FF66BB6A", // Mint Green
        "#FFFF8F00", // Soft Amber
        "#FFEC407A", // Rose Cherry
        "#FFE040FB"  // Grape Purple
    )
    var selectedColor by remember { mutableStateOf(colorsList[0]) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Add Class Node",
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
                    label = { Text("Class Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("add_class_name")
                )

                OutlinedTextField(
                    value = room,
                    onValueChange = { room = it },
                    label = { Text("Room / Location") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("add_class_room")
                )

                // Day of Week spinner / rows
                Text("Day of the week", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val labelAndValues = listOf(
                        Pair("M", 1), Pair("T", 2), Pair("W", 3), Pair("T", 4), Pair("F", 5)
                    )
                    labelAndValues.forEach { (lbl, value) ->
                        val active = dayOfWeek == value
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .bounceClick { dayOfWeek = value }
                        ) {
                            Text(
                                text = lbl,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Start/End Timestamps
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = startTime,
                        onValueChange = { startTime = it },
                        label = { Text("Start (HH:MM)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = endTime,
                        onValueChange = { endTime = it },
                        label = { Text("End (HH:MM)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Swatch Color selector
                Text("Select custom accent color", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    colorsList.forEach { colStr ->
                        val colHex = Color(android.graphics.Color.parseColor(colStr))
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(colHex)
                                .border(
                                    width = if (selectedColor == colStr) 3.dp else 0.dp,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    shape = CircleShape
                                )
                                .bounceClick { selectedColor = colStr }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Weekly Recurrence Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Weekly Recurrence", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("Reoccur every week on this day", fontSize = 10.sp, color = MaterialTheme.colorScheme.outline)
                    }
                    Switch(
                        checked = isRecurring,
                        onCheckedChange = { isRecurring = it },
                        modifier = Modifier.testTag("class_recurrence_switch")
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onAdd(name, room, dayOfWeek, startTime, endTime, selectedColor, isRecurring)
                    }
                }
            ) {
                Text("Create Node")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

/**
 * Calculates current class session progress factor from 0.0f to 1.0f
 */
private fun calculateClassProgress(start: String, end: String): Float {
    try {
        val cal = Calendar.getInstance()
        val cMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)

        val sParts = start.split(":")
        val eParts = end.split(":")
        if (sParts.size < 2 || eParts.size < 2) return 0f

        val sMin = sParts[0].toInt() * 60 + sParts[1].toInt()
        val eMin = eParts[0].toInt() * 60 + eParts[1].toInt()

        if (cMin < sMin) return 0.0f
        if (cMin > eMin) return 1.0f

        val diffTotal = eMin - sMin
        if (diffTotal <= 0) return 0f

        return (cMin - sMin).toFloat() / diffTotal
    } catch (e: Exception) {
        return 0f
    }
}

data class DayInfo(val id: Int, val shortName: String, val fullName: String)
