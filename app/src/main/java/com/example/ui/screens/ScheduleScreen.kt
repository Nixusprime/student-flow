package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.ui.draw.drawBehind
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
import java.text.SimpleDateFormat

@OptIn(ExperimentalAnimationApi::class, ExperimentalFoundationApi::class)
@Composable
fun ScheduleScreen(viewModel: MainViewModel) {
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current

    val classes by viewModel.allClasses.collectAsState()
    val selectedDay by viewModel.selectedDayOfWeek.collectAsState()
    val weekOffset by viewModel.selectedWeekOffset.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var editingClass by remember { mutableStateOf<CollegeClass?>(null) }

    // Filter classes of the currently shown week and day of week
    val dailyClasses = classes
        .filter { it.dayOfWeek == selectedDay && (it.isRecurring || it.weekOffset == weekOffset) }
        .sortedBy { it.startTime }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("schedule_screen"),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                    showAddDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_class_fab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Class")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add Class", fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { innerPadding ->
        val todayCalendarDay = remember {
            val cal = Calendar.getInstance()
            when (cal.get(Calendar.DAY_OF_WEEK)) {
                Calendar.MONDAY -> 1
                Calendar.TUESDAY -> 2
                Calendar.WEDNESDAY -> 3
                Calendar.THURSDAY -> 4
                Calendar.FRIDAY -> 5
                else -> -1
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("schedule_lazy_column"),
            contentPadding = PaddingValues(top = 16.dp, bottom = 88.dp)
        ) {
            // 1. First Item: Epic Banner Card (decreasing empty spaces!)
            item {
                com.example.ui.components.EpicBannerCard(
                    title = "ACADEMIC CRUSADE",
                    tagline = "Fulfill daily deeds. Attend classes to log knowledge points!",
                    decorationEmoji = "🗓️✨",
                    modifier = Modifier
                        .padding(start = 16.dp, end = 16.dp, top = 0.dp, bottom = 24.dp)
                )
            }

            // 2. STICKY HEADER containing Week Selector card and Day Selector buttons
            @OptIn(ExperimentalFoundationApi::class)
            stickyHeader {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(bottom = 4.dp)
                ) {
                    // Week offset Selector
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 2.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                    viewModel.setWeekOffset(weekOffset - 1)
                                },
                                modifier = Modifier.size(32.dp).testTag("prev_week")
                            ) {
                                Icon(Icons.Default.ArrowBackIos, contentDescription = "Previous Week", modifier = Modifier.size(14.dp))
                            }

                            Text(
                                text = when (weekOffset) {
                                    0 -> "CURRENT WEEK"
                                    1 -> "NEXT WEEK"
                                    -1 -> "PREV WEEK"
                                    else -> if (weekOffset > 0) "WEEK +$weekOffset" else "WEEK $weekOffset"
                                },
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )

                            IconButton(
                                onClick = {
                                    haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                    viewModel.setWeekOffset(weekOffset + 1)
                                },
                                modifier = Modifier.size(32.dp).testTag("next_week")
                            ) {
                                Icon(Icons.Default.ArrowForwardIos, contentDescription = "Next Week", modifier = Modifier.size(14.dp))
                            }
                        }
                    }

                    // Calendar Day selector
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
                            val isToday = weekOffset == 0 && item.id == todayCalendarDay
                            val formattedDate = remember(item.id, weekOffset) {
                                try {
                                    val cal = Calendar.getInstance()
                                    val currentDay = cal.get(Calendar.DAY_OF_WEEK)
                                    val daysToSubtract = when (currentDay) {
                                        Calendar.MONDAY -> 0
                                        Calendar.TUESDAY -> 1
                                        Calendar.WEDNESDAY -> 2
                                        Calendar.THURSDAY -> 3
                                        Calendar.FRIDAY -> 4
                                        Calendar.SATURDAY -> 5
                                        Calendar.SUNDAY -> 6
                                        else -> 0
                                    }
                                    cal.add(Calendar.DAY_OF_YEAR, -daysToSubtract)
                                    cal.add(Calendar.WEEK_OF_YEAR, weekOffset)
                                    cal.add(Calendar.DAY_OF_YEAR, item.id - 1)
                                    val sdf = SimpleDateFormat("MM/dd", Locale.getDefault())
                                    sdf.format(cal.time)
                                } catch (e: Exception) {
                                    ""
                                }
                            }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 3.dp)
                                    .then(
                                        if (isToday) {
                                            Modifier.border(
                                                width = 1.5.dp,
                                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                        } else Modifier
                                    )
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                    )
                                    .bounceClick {
                                        haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                        viewModel.setDayOfWeek(item.id)
                                    }
                                    .padding(vertical = 4.dp)
                            ) {
                                Text(
                                    text = item.shortName,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.outline
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = formattedDate,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f) else MaterialTheme.colorScheme.outline
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), thickness = 1.dp)
                }
            }

            // classes empty state item
            if (dailyClasses.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 40.dp, bottom = 40.dp),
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
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tap the '+' floating button below to place a custom class node into this day.",
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                    }
                }
            } else {
                itemsIndexed(dailyClasses, key = { _, c -> c.id }) { index, item ->
                    val progressFactor = calculateClassProgress(item.startTime, item.endTime)
                    val isActive = progressFactor > 0f && progressFactor < 1f
                    val cardColor = Color(android.graphics.Color.parseColor(item.hexColor))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .animateItemPlacement()
                            .animateContentSize(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 1. Left Node Column
                        Column(
                            modifier = Modifier
                                .width(32.dp)
                                .fillMaxHeight()
                                .drawBehind {
                                    val isFirst = (index == 0)
                                    val isLast = (index == dailyClasses.lastIndex)
                                    val startY = if (isFirst) size.height / 2 else 0f
                                    val endY = if (isLast) size.height / 2 else size.height
                                    drawLine(
                                        color = cardColor.copy(alpha = 0.35f),
                                        start = androidx.compose.ui.geometry.Offset(x = size.width / 2, y = startY),
                                        end = androidx.compose.ui.geometry.Offset(x = size.width / 2, y = endY),
                                        strokeWidth = 2.dp.toPx()
                                    )
                                },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            // Timeline Node circle
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .border(
                                        width = 2.dp,
                                        color = if (isActive) MaterialTheme.colorScheme.primary else cardColor,
                                        shape = CircleShape
                                    )
                                    .background(
                                        if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                                    )
                            )
                        }

                        // 2. Right Class details Card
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
                                        fontSize = 15.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IconButton(
                                            onClick = { editingClass = item },
                                            modifier = Modifier.size(24.dp).testTag("edit_class_${item.id}")
                                        ) {
                                            Icon(
                                                Icons.Default.Edit,
                                                contentDescription = "Edit",
                                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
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
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                // Elegant timing pill badge to prevent overlapping
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(cardColor.copy(alpha = 0.12f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AccessTime,
                                        contentDescription = "Time",
                                        tint = cardColor,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "${item.startTime} - ${item.endTime}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = cardColor
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))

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

        if (editingClass != null) {
            EditClassDialog(
                collegeClass = editingClass!!,
                onDismiss = { editingClass = null },
                onSave = { updated ->
                    viewModel.updateClass(updated)
                    editingClass = null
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
                var isCustomColorMode by remember { mutableStateOf(!colorsList.contains(selectedColor)) }
                var customColorInput by remember { mutableStateOf(if (isCustomColorMode) selectedColor else "#005FB8") }

                Text("Select custom accent color", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    colorsList.forEach { colStr ->
                        val colHex = Color(android.graphics.Color.parseColor(colStr))
                        val isPicked = !isCustomColorMode && selectedColor == colStr
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(colHex)
                                .border(
                                    width = if (isPicked) 2.5.dp else 1.dp,
                                    color = if (isPicked) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable {
                                    isCustomColorMode = false
                                    selectedColor = colStr
                                }
                        )
                    }

                    // Palette Custom Option
                    val customColPreview = try { Color(android.graphics.Color.parseColor(customColorInput)) } catch (e: Exception) { MaterialTheme.colorScheme.outline }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(if (isCustomColorMode) customColPreview else MaterialTheme.colorScheme.surfaceVariant)
                            .border(
                                width = if (isCustomColorMode) 2.5.dp else 1.dp,
                                color = if (isCustomColorMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                shape = CircleShape
                            )
                            .clickable {
                                isCustomColorMode = true
                                selectedColor = customColorInput
                            }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = "Custom",
                            tint = if (isCustomColorMode) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                if (isCustomColorMode) {
                    OutlinedTextField(
                        value = customColorInput,
                        onValueChange = { input ->
                            customColorInput = input
                            if (input.matches(Regex("^#[0-9a-fA-F]{6}$"))) {
                                selectedColor = input
                            }
                        },
                        label = { Text("Custom Hex Accent", fontSize = 10.sp) },
                        placeholder = { Text("#005FB8", fontSize = 10.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().height(56.dp)
                    )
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

@Composable
fun EditClassDialog(
    collegeClass: CollegeClass,
    onDismiss: () -> Unit,
    onSave: (CollegeClass) -> Unit
) {
    var name by remember { mutableStateOf(collegeClass.className) }
    var room by remember { mutableStateOf(collegeClass.room) }
    var dayOfWeek by remember { mutableStateOf(collegeClass.dayOfWeek) } // Mon = 1
    var startTime by remember { mutableStateOf(collegeClass.startTime) }
    var endTime by remember { mutableStateOf(collegeClass.endTime) }
    var isRecurring by remember { mutableStateOf(collegeClass.isRecurring) }

    val colorsList = listOf(
        "#FFBA8DF3", // Violet Cosmic
        "#FF00E5FF", // Cyan Neon
        "#FF66BB6A", // Mint Green
        "#FFFF8F00", // Soft Amber
        "#FFEC407A", // Rose Cherry
        "#FFE040FB"  // Grape Purple
    )
    var selectedColor by remember { mutableStateOf(collegeClass.hexColor) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Modify Class Node",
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
                    modifier = Modifier.fillMaxWidth().testTag("edit_class_name")
                )

                OutlinedTextField(
                    value = room,
                    onValueChange = { room = it },
                    label = { Text("Room / Location") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("edit_class_room")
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
                var isCustomColorMode by remember { mutableStateOf(!colorsList.contains(selectedColor)) }
                var customColorInput by remember { mutableStateOf(if (isCustomColorMode) selectedColor else "#005FB8") }

                Text("Select custom accent color", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    colorsList.forEach { colStr ->
                        val colHex = Color(android.graphics.Color.parseColor(colStr))
                        val isPicked = !isCustomColorMode && selectedColor.equals(colStr, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(colHex)
                                .border(
                                    width = if (isPicked) 2.5.dp else 1.dp,
                                    color = if (isPicked) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable {
                                    isCustomColorMode = false
                                    selectedColor = colStr
                                }
                        )
                    }

                    // Palette Custom Option
                    val customColPreview = try { Color(android.graphics.Color.parseColor(customColorInput)) } catch (e: Exception) { MaterialTheme.colorScheme.outline }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(if (isCustomColorMode) customColPreview else MaterialTheme.colorScheme.surfaceVariant)
                            .border(
                                width = if (isCustomColorMode) 2.5.dp else 1.dp,
                                color = if (isCustomColorMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                shape = CircleShape
                            )
                            .clickable {
                                isCustomColorMode = true
                                selectedColor = customColorInput
                            }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = "Custom",
                            tint = if (isCustomColorMode) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                if (isCustomColorMode) {
                    OutlinedTextField(
                        value = customColorInput,
                        onValueChange = { input ->
                            customColorInput = input
                            if (input.matches(Regex("^#[0-9a-fA-F]{6}$"))) {
                                selectedColor = input
                            }
                        },
                        label = { Text("Custom Hex Accent", fontSize = 10.sp) },
                        placeholder = { Text("#005FB8", fontSize = 10.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().height(56.dp)
                    )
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
                        modifier = Modifier.testTag("edit_class_recurrence_switch")
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(collegeClass.copy(
                            className = name,
                            room = room,
                            dayOfWeek = dayOfWeek,
                            startTime = startTime,
                            endTime = endTime,
                            hexColor = selectedColor,
                            isRecurring = isRecurring
                        ))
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
