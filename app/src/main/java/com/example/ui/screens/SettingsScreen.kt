package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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

    val rawThemeOptions = listOf(
        ThemeOption("Sleek Interface", "Clean minimalist workspace with professional blue details", "#FF005FB8", "#FFF7F9FC"),
        ThemeOption("Cosmic Dark", "Deep slate background with cyber violet neon highlights", "#FFBA8DF3", "#FF0F1015"),
        ThemeOption("Nordic Mint", "Scandinavian light grey workspace with fresh mint accents", "#FF00796B", "#FFF4F7F6"),
        ThemeOption("Sunset Gold", "Warm obsidian dark canvas styled with sunset amber details", "#FFFFB300", "#FF12100E"),
        ThemeOption("Retro Terminal", "Brutalist pitch black screen featuring neon matrix green lines", "#FF39FF14", "#050505"),
        ThemeOption("Rose Sakura", "Elegant delicate pink cherry blossom minimal background", "#FFD81B60", "#FFFFF6F8")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // TOP HEADER
        item {
            Column {
                Text(
                    text = "SETTINGS & SYSTEM",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Personalize colors, sound profiles, and physical alerts",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }

        // 1. GLOBAL PALETTE CHOOSER
        item {
            Text(
                text = "CUSTOM COLOR THEMES (MINIMALIST PALETTES)",
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.sp,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rawThemeOptions.forEach { option ->
                        val isSelected = profile.selectedTheme == option.name
                        val primaryAccentColor = Color(android.graphics.Color.parseColor(option.hexPrimary))
                        val themeBgColor = Color(android.graphics.Color.parseColor(option.hexBg))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                                    else Color.Transparent
                                )
                                .border(
                                    width = if (isSelected) 1.dp else 0.dp,
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .bounceClick {
                                    viewModel.updateTheme(option.name)
                                }
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Double preview badge representing palette accents
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(themeBgColor)
                                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                        .padding(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(primaryAccentColor)
                                    )
                                }

                                Column {
                                    Text(
                                        text = option.name,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = option.tagline,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }
                            }

                            RadioButton(
                                selected = isSelected,
                                onClick = { viewModel.updateTheme(option.name) },
                                modifier = Modifier.testTag("radio_theme_${option.name.replace(" ", "_")}")
                            )
                        }
                    }
                }
            }
        }

        // 2. STICT REMINDERS CHANNELS (Toggles what to receive)
        item {
            Text(
                text = "UTILITY REMAINDER ALERTS CONFIGURATION",
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.sp,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth().testTag("notifications_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "System alert reminders can be customized below. Annoying telemetry notifications are strictly disabled.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // Toggle A: Classes Node alarm
                    NotificationToggleItem(
                        title = "College Lecture Alarms",
                        description = "Simulate prompt alerts on top bar 15 minutes before daily schedule nodes start.",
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

                    Divider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

                    // Toggle B: Workouts Reminder
                    NotificationToggleItem(
                        title = "Workout Habit Reminders",
                        description = "System notifications reminding you to store stopwatch reps and track streaks.",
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

                    Divider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

                    // Toggle C: Assignments Deadline Warnings
                    NotificationToggleItem(
                        title = "Assignment Deadline Warnings",
                        description = "Aggressive warnings when an academic homework deadline offset slides below 3 days.",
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

                    Divider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

                    // Toggle D: Daily Quest Alarms
                    NotificationToggleItem(
                        title = "Daily Quest Alerts",
                        description = "Alarms confirming objectives completed and rewarding XP leveling marks.",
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

data class ThemeOption(
    val name: String,
    val tagline: String,
    val hexPrimary: String,
    val hexBg: String
)
