package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.model.*
import com.example.data.repository.AppRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AppRepository
    
    // UI state flows
    val profile: StateFlow<UserProfile>
    val allClasses: StateFlow<List<CollegeClass>>
    val allWorkouts: StateFlow<List<Workout>>
    val allRecords: StateFlow<List<WorkoutRecord>>
    val allAssignments: StateFlow<List<Assignment>>
    val allMissions: StateFlow<List<Mission>>

    // Selected state for Schedule screen
    private val _selectedWeekOffset = MutableStateFlow(0)
    val selectedWeekOffset: StateFlow<Int> = _selectedWeekOffset.asStateFlow()

    private val _selectedDayOfWeek = MutableStateFlow(1) // 1 = Mon to 5 = Fri
    val selectedDayOfWeek: StateFlow<Int> = _selectedDayOfWeek.asStateFlow()

    // Temporary notification history that functions as simulator logs inside the app!
    private val _simulatedNotifications = MutableStateFlow<List<SimulatedNotification>>(emptyList())
    val simulatedNotifications: StateFlow<List<SimulatedNotification>> = _simulatedNotifications.asStateFlow()

    init {
        val db = AppDatabase.getDatabase(application)
        repository = AppRepository(db)

        // Setup state flows with defaults
        profile = repository.profileFlow
            .map { it ?: UserProfile() }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProfile())

        allClasses = repository.allClassFlow
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        allWorkouts = repository.allWorkoutsFlow
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        allRecords = repository.allRecordsFlow
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        allAssignments = repository.allAssignmentsFlow
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        allMissions = repository.allMissionsFlow
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        // Initial Seed if database is empty
        viewModelScope.launch {
            repository.seedDatabaseIfEmpty()
            // Set current day of week automatically (Mon=1, Tue=2, Wed=3, Thu=4, Fri=5, default to Mon if weekend)
            val cal = Calendar.getInstance()
            val day = cal.get(Calendar.DAY_OF_WEEK)
            val mappedDay = when (day) {
                Calendar.MONDAY -> 1
                Calendar.TUESDAY -> 2
                Calendar.WEDNESDAY -> 3
                Calendar.THURSDAY -> 4
                Calendar.FRIDAY -> 5
                else -> 1 // Default to monday
            }
            _selectedDayOfWeek.value = mappedDay
        }
    }

    // Schedule Controls
    fun setWeekOffset(offset: Int) {
        _selectedWeekOffset.value = offset
    }

    fun setDayOfWeek(day: Int) {
        _selectedDayOfWeek.value = day
    }

    fun addClass(name: String, room: String, day: Int, start: String, end: String, hexColor: String, isRecurring: Boolean = true) {
        viewModelScope.launch {
            val cls = CollegeClass(
                className = name,
                room = room,
                dayOfWeek = day,
                weekOffset = _selectedWeekOffset.value, // Added to current viewing week
                startTime = start,
                endTime = end,
                hexColor = hexColor,
                isRecurring = isRecurring
            )
            repository.insertClass(cls)
            sendNotificationSimulated("Schedule Reminder", "New Class '$name' added for ${getDayName(day)} at $start.")
        }
    }

    fun deleteClass(id: Int) {
        viewModelScope.launch {
            repository.deleteClassById(id)
        }
    }

    // Workout Controls
    fun addWorkout(name: String, mode: String, priority: String, hexColor: String) {
        viewModelScope.launch {
            val workout = Workout(
                name = name,
                mode = mode,
                priority = priority,
                hexColor = hexColor
            )
            repository.insertWorkout(workout)
            sendNotificationSimulated("Workout Plan", "Workout habit '$name' successfully created!")
        }
    }

    fun deleteWorkout(id: Int) {
        viewModelScope.launch {
            repository.deleteWorkoutById(id)
        }
    }

    fun logWorkoutSession(workoutId: Int, workoutName: String, reps: Int, seconds: Int) {
        viewModelScope.launch {
            val record = WorkoutRecord(
                workoutId = workoutId,
                timestamp = System.currentTimeMillis(),
                repsAchieved = reps,
                secondsAchieved = seconds
            )
            repository.insertWorkoutRecord(record)
            
            // Strictly earn XP based on workout completion!
            val xpGain = 100
            repository.rewardXp(xpGain)
            sendNotificationSimulated("Workout Reminder", "Log recorded for $workoutName! Gained +$xpGain XP.")
        }
    }

    // Assignment Controls
    fun addAssignment(topic: String, description: String, dueDate: Long) {
        viewModelScope.launch {
            val assignment = Assignment(
                topic = topic,
                description = description,
                dueDate = dueDate,
                isCompleted = false,
                xpReward = 150
            )
            repository.insertAssignment(assignment)
            sendNotificationSimulated("Assignment Reminder", "Task alert: '$topic' is due by ${formatDate(dueDate)}.")
        }
    }

    fun completeAssignment(assignment: Assignment) {
        viewModelScope.launch {
            val updated = assignment.copy(isCompleted = true)
            repository.updateAssignment(updated)
            // Earn XP
            val xpGain = assignment.xpReward
            repository.rewardXp(xpGain)
            sendNotificationSimulated("Assignment Reminder", "Smashed assignment '${assignment.topic}'! Gained +$xpGain XP.")
        }
    }

    fun deleteAssignment(id: Int) {
        viewModelScope.launch {
            repository.deleteAssignmentById(id)
        }
    }

    // Mission (Task Manager) Controls
    fun addMission(title: String, description: String, type: String) {
        viewModelScope.launch {
            val mission = Mission(
                title = title,
                description = description,
                isCompleted = false,
                xpReward = if (type == "EPIC") 100 else 50,
                missionType = type
            )
            repository.insertMission(mission)
            sendNotificationSimulated("Mission Alert", "New objective: '$title' initiated.")
        }
    }

    fun completeMission(mission: Mission) {
        viewModelScope.launch {
            val updated = mission.copy(isCompleted = true)
            repository.updateMission(updated)
            // Earn XP
            val xpRatio = mission.xpReward
            repository.rewardXp(xpRatio)
            sendNotificationSimulated("Mission Alert", "Objective complete: '${mission.title}'! +$xpRatio XP received.")
        }
    }

    fun deleteMission(id: Int) {
        viewModelScope.launch {
            repository.deleteMissionById(id)
        }
    }

    // Settings & Global Theme Selection
    fun updateTheme(themeName: String) {
        viewModelScope.launch {
            val current = profile.value
            val updated = current.copy(selectedTheme = themeName)
            repository.insertProfile(updated)
        }
    }

    fun updateNotificationToggles(cls: Boolean, wrk: Boolean, ass: Boolean, tsk: Boolean) {
        viewModelScope.launch {
            val current = profile.value
            val updated = current.copy(
                notifyClass = cls,
                notifyWorkout = wrk,
                notifyAssignment = ass,
                notifyTask = tsk
            )
            repository.insertProfile(updated)
        }
    }

    // Simulated Notification Engine with strict option checks!
    private fun sendNotificationSimulated(category: String, message: String) {
        val isEnabled = when (category) {
            "Schedule Reminder" -> profile.value.notifyClass
            "Workout Reminder" -> profile.value.notifyWorkout
            "Assignment Reminder" -> profile.value.notifyAssignment
            "Mission Alert" -> profile.value.notifyTask
            else -> true
        }
        
        if (!isEnabled) return // Blocked by user options!

        val newNotif = SimulatedNotification(
            id = UUID.randomUUID().toString(),
            category = category,
            message = message,
            timestamp = System.currentTimeMillis()
        )
        val list = _simulatedNotifications.value.toMutableList()
        list.add(0, newNotif) // Add to top
        _simulatedNotifications.value = list
    }

    fun clearSimulatedNotifications() {
        _simulatedNotifications.value = emptyList()
    }

    private fun getDayName(day: Int): String {
        return when (day) {
            1 -> "Monday"
            2 -> "Tuesday"
            3 -> "Wednesday"
            4 -> "Thursday"
            5 -> "Friday"
            else -> "Day"
        }
    }

    private fun formatDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
}

data class SimulatedNotification(
    val id: String,
    val category: String, // e.g., "Workout Reminder", "Schedule Reminder"
    val message: String,
    val timestamp: Long
)
