package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.bounceClick
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.MainViewModel

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Fully edge-to-edge content support under Android 12+ / 14 (full screen status/nav bars)
        enableEdgeToEdge()

        setContent {
            val profile by viewModel.profile.collectAsState()
            val haptic = LocalHapticFeedback.current

            // Root Application layout with Dynamic Palette selected from profile
            MyApplicationTheme(selectedThemeName = profile.selectedTheme) {
                
                // Track currently active navigation destination
                // Options: "home", "classes", "workouts", "studies", "quests", "settings"
                var activeTab by remember { mutableStateOf("home") }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        AppHeaderBar(
                            activeTab = activeTab,
                            level = profile.level,
                            onSettingsClick = { 
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                activeTab = "settings" 
                            },
                            onBackClick = { 
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                activeTab = "home" 
                            }
                        )
                    },
                    bottomBar = {
                        // Standard Bottom M3 Navigation Bar with fluid active pill indications
                        NavigationBar(
                            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                            tonalElevation = 8.dp
                        ) {
                            val items = listOf(
                                NavigationTabItem("home", "Home", Icons.Default.Dashboard, Icons.Outlined.Dashboard, "tab_home"),
                                NavigationTabItem("classes", "Classes", Icons.Default.CalendarMonth, Icons.Outlined.CalendarMonth, "tab_classes"),
                                NavigationTabItem("workouts", "Workouts", Icons.Default.FitnessCenter, Icons.Outlined.FitnessCenter, "tab_workouts"),
                                NavigationTabItem("studies", "Studies", Icons.Default.Assignment, Icons.Outlined.Assignment, "tab_studies"),
                                NavigationTabItem("quests", "Quests", Icons.Default.EmojiEvents, Icons.Outlined.EmojiEvents, "tab_quests")
                            )

                            items.forEach { tab ->
                                val isSelected = activeTab == tab.route
                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = { 
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        activeTab = tab.route 
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    // AnimatedContent gives beautiful, smooth screen transition, obeying Material You physics spec
                    AnimatedContent(
                        targetState = activeTab,
                        transitionSpec = {
                            fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) +
                                    scaleIn(initialScale = 0.96f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) togetherWith
                                    fadeOut(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) +
                                    scaleOut(targetScale = 0.96f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        label = "screen_holder"
                    ) { screen ->
                        when (screen) {
                            "home" -> DashboardScreen(
                                viewModel = viewModel,
                                profile = profile,
                                onNavigateToRoute = { route ->
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    activeTab = when (route) {
                                        "schedule" -> "classes"
                                        "assignments" -> "studies"
                                        "missions" -> "quests"
                                        else -> route
                                    }
                                }
                            )
                            "classes" -> ScheduleScreen(viewModel = viewModel)
                            "workouts" -> WorkoutScreen(viewModel = viewModel)
                            "studies" -> AssignmentScreen(viewModel = viewModel)
                            "quests" -> MissionScreen(viewModel = viewModel)
                            "settings" -> SettingsScreen(viewModel = viewModel, profile = profile)
                        }
                    }
                }
            }
        }
    }
}

data class NavigationTabItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppHeaderBar(
    activeTab: String,
    level: Int,
    onSettingsClick: () -> Unit,
    onBackClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = Modifier.statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (activeTab == "settings") {
                    IconButton(onClick = onBackClick, modifier = Modifier.testTag("header_back_btn")) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "back")
                    }
                }

                Text(
                    text = when (activeTab) {
                        "home" -> "DASHBOARD"
                        "classes" -> "COLLEGE SCHEDULE"
                        "workouts" -> "WORKOUT ROUTINES"
                        "studies" -> "STUDENT TASKS"
                        "quests" -> "CAMPAIGN QUESTS"
                        "settings" -> "SYSTEM PREFERENCES"
                        else -> "STUDENT QUEST"
                    },
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("header_title")
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Show Level Badge on Top Header Bar
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "LVL $level",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                if (activeTab != "settings") {
                    IconButton(
                        onClick = onSettingsClick,
                        modifier = Modifier
                            .bounceClick(onSettingsClick)
                            .testTag("header_settings_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "settings",
                            tint = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }
        }
    }
}
