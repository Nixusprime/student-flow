package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserProfile
import com.example.ui.components.bounceClick
import com.example.ui.viewmodel.MainViewModel

@Composable
fun SettingsScreen(viewModel: MainViewModel, profile: UserProfile) {

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // TOP HEADER - Remade to avoid redundant page titles
        item {
            Column(modifier = Modifier.padding(bottom = 8.dp)) {
                Text(
                    text = "Personalize colors, direct alert notification configurations, and database options",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }

        // 1. TOTAL COLOR THEME CUSTOMIZER
        item {
            Text(
                text = "THEME MODE SELECTION",
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.sp,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth().testTag("theme_mode_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Choose whether the app should render in a crisp Light mode, an ambient Dark mode, or align with your Android system's theme settings.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.outline
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val modesList = listOf(
                            "LIGHT" to "Light",
                            "DARK" to "Dark",
                            "SYSTEM" to "System"
                        )
                        modesList.forEach { (modeVal, label) ->
                            val isSelected = profile.themeMode == modeVal
                            Button(
                                onClick = { viewModel.updateThemeMode(modeVal) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .testTag("theme_mode_btn_$modeVal"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.08f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = "Pure Black (OLED Display)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Forces the background canvas to pitch black during dark mode to improve contrast and conserve battery life.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                        androidx.compose.material3.Switch(
                            checked = profile.pureBlack,
                            onCheckedChange = { viewModel.updatePureBlack(it) },
                            modifier = Modifier.testTag("pure_black_switch")
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "ACCENT COLOR THEME CALIBRATION",
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.sp,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 4.dp, top = 8.dp, bottom = 4.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth().testTag("custom_colors_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Configure custom brand colors for both Light Mode and Dark Mode. The interface will swap dynamically depending on your active theme mode.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // 1. Light Color Accent
                    ColorCustomizerRow(
                        label = "Light Mode Accent Color",
                        currentHex = profile.lightThemeColorHex,
                        onColorSelected = { newColor ->
                            viewModel.updateLightThemeColor(newColor)
                        }
                    )

                    Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.08f))

                    // 2. Dark Color Accent
                    ColorCustomizerRow(
                        label = "Dark Mode Accent Color",
                        currentHex = profile.darkThemeColorHex,
                        onColorSelected = { newColor ->
                            viewModel.updateDarkThemeColor(newColor)
                        }
                    )
                }
            }
        }

        // 2. STICT REMINDERS CHANNELS (Toggles what to receive)
        item {
            Text(
                text = "UTILITY ALERTS CONFIGURATION",
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.sp,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 4.dp, bottom = 4.dp, top = 8.dp)
            )
        }

        // Section A: CLASSES NOTIFICATION SETTINGS
        item {
            Text(
                text = "CLASSES NOTIFICATION SETTINGS",
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 0.8.sp,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(start = 6.dp, bottom = 4.dp)
            )
            Card(
                modifier = Modifier.fillMaxWidth().testTag("notifications_classes_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    NotificationToggleItem(
                        title = "College Lecture Alarms",
                        description = "Triggers class notification signals across your calendar nodes.",
                        checked = profile.notifyClass,
                        onCheckedChange = {
                            viewModel.updateNotificationToggles(
                                cls = it,
                                wrk = profile.notifyWorkout,
                                ass = profile.notifyAssignment,
                                tsk = profile.notifyTask
                            )
                        }
                    )

                    if (profile.notifyClass) {
                        Divider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.08f))

                        NotificationToggleItem(
                            title = "Strict First Class Alert (15m, Loud)",
                            description = "Fires 15 minutes before your first class starts with a ringing system alarm.",
                            checked = profile.notifyClassFirstLoud,
                            onCheckedChange = { viewModel.updateClassFirstLoud(it) }
                        )

                        Divider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.08f))

                        NotificationToggleItem(
                            title = "Silent Subsequent Classes (5m, Silent)",
                            description = "Subsequent classes fire 5 minutes before they start silently, keeping focus undisturbed.",
                            checked = profile.notifyClassOthersSilent,
                            onCheckedChange = { viewModel.updateClassOthersSilent(it) }
                        )
                    }
                }
            }
        }

        // Section B: ASSIGNMENT NOTIFICATION SETTINGS
        item {
            Text(
                text = "ASSIGNMENTS NOTIFICATION SETTINGS",
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 0.8.sp,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(start = 6.dp, bottom = 4.dp, top = 8.dp)
            )
            Card(
                modifier = Modifier.fillMaxWidth().testTag("notifications_assignments_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    NotificationToggleItem(
                        title = "Assignment Deadline Warnings",
                        description = "Enables deadline hazard warning signals when tasks come near priority ranges.",
                        checked = profile.notifyAssignment,
                        onCheckedChange = {
                            viewModel.updateNotificationToggles(
                                cls = profile.notifyClass,
                                wrk = profile.notifyWorkout,
                                ass = it,
                                tsk = profile.notifyTask
                            )
                        }
                    )

                    if (profile.notifyAssignment) {
                        Divider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.08f))

                        NotificationToggleItem(
                            title = "Persistent Due Alerts (Non-Dismissible)",
                            description = "Locks due notifications in your system drawer. Swipe dismissal is barred until progress climbs.",
                            checked = profile.notifyAssignmentPersistent,
                            onCheckedChange = { viewModel.updateAssignmentNotificationPersistent(it) }
                        )
                    }
                }
            }
        }

        // Section C: HABIT & QUEST SETTINGS
        item {
            Text(
                text = "HABITS & QUEST REMINDER SETTINGS",
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 0.8.sp,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(start = 6.dp, bottom = 4.dp, top = 8.dp)
            )
            Card(
                modifier = Modifier.fillMaxWidth().testTag("notifications_habits_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    NotificationToggleItem(
                        title = "Workout Habit Reminders",
                        description = "System notification prompts to track stopwatch sets and hold athletic streaks.",
                        checked = profile.notifyWorkout,
                        onCheckedChange = {
                            viewModel.updateNotificationToggles(
                                cls = profile.notifyClass,
                                wrk = it,
                                ass = profile.notifyAssignment,
                                tsk = profile.notifyTask
                            )
                        }
                    )

                    Divider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.08f))

                    NotificationToggleItem(
                        title = "Daily Quest Alerts",
                        description = "Prompts you to finish daily tasks and claims level XP achievements.",
                        checked = profile.notifyTask,
                        onCheckedChange = {
                            viewModel.updateNotificationToggles(
                                cls = profile.notifyClass,
                                wrk = profile.notifyWorkout,
                                ass = profile.notifyAssignment,
                                tsk = it
                            )
                        }
                    )
                }
            }
        }

        // 3. SECURE LOCAL ACCOUNT RESET BOX
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Warning, contentDescription = "warning", tint = MaterialTheme.colorScheme.error)
                    Column {
                        Text(
                            text = "OFFLINE SECURE STATUS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = "All schedule entries, workout stopwatch records, and levels are stored securely in local SQLite Room. Uninstalling or purging app data wipes them permanently.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationToggleItem(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.outline
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag("toggle_${title.replace(" ", "_")}")
        )
    }
}

@Composable
fun ColorCustomizerRow(
    label: String,
    currentHex: String,
    onColorSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var tempHexInput by remember(currentHex) { mutableStateOf(currentHex) }

    val presetColors = listOf(
        "#005FB8", "#4F46E5", "#00796B", "#009688", "#FFB300", 
        "#FF6D00", "#D81B60", "#E91E63", "#39FF14", "#0F1015", 
        "#1E1A17", "#050505", "#FFFFFF", "#F7F9FC", "#1B1B1F"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = label,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = currentHex,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.outline
                )
            }
            
            // Color circle preview
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(
                        try { Color(android.graphics.Color.parseColor(currentHex)) } catch (e: Exception) { MaterialTheme.colorScheme.primary }
                    )
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), CircleShape)
            )
        }

        if (expanded) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "PRESET PALETTES",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.outline
                    )

                    // Presets Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        content = {
                            presetColors.take(8).forEach { colorHex ->
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(Color(android.graphics.Color.parseColor(colorHex)))
                                        .border(
                                            width = if (currentHex.equals(colorHex, ignoreCase = true)) 2.dp else 1.dp,
                                            color = if (currentHex.equals(colorHex, ignoreCase = true)) MaterialTheme.colorScheme.primary else Color.Transparent,
                                            shape = CircleShape
                                        )
                                        .clickable { 
                                            onColorSelected(colorHex)
                                        }
                                )
                            }
                        }
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        content = {
                            presetColors.drop(8).forEach { colorHex ->
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(Color(android.graphics.Color.parseColor(colorHex)))
                                        .border(
                                            width = if (currentHex.equals(colorHex, ignoreCase = true)) 2.dp else 1.dp,
                                            color = if (currentHex.equals(colorHex, ignoreCase = true)) MaterialTheme.colorScheme.primary else Color.Transparent,
                                            shape = CircleShape
                                        )
                                        .clickable { 
                                            onColorSelected(colorHex)
                                        }
                                )
                            }
                        }
                    )

                    // Custom Hex Picker
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = tempHexInput,
                            onValueChange = { input ->
                                tempHexInput = input
                                if (input.matches(Regex("^#[0-9a-fA-F]{6}$"))) {
                                    onColorSelected(input)
                                }
                            },
                            label = { Text("Custom Hex Color", fontSize = 10.sp) },
                            placeholder = { Text("#FFFFFF", fontSize = 10.sp) },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                        )
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    try { Color(android.graphics.Color.parseColor(tempHexInput)) } catch (e: Exception) { Color.Transparent }
                                )
                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                        )
                    }
                }
            }
        }
    }
}
