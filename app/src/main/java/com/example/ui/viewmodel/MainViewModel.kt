package com.example.ui.viewmodel

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.database.AppDatabase
import com.example.data.model.*
import com.example.data.repository.AppRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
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
            
            // Proactively trigger automated alerts based on loaded schedules and assignments
            triggerAutomatedClassNotifications()
            triggerAssignmentDueNotifications()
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

    fun updateClass(cls: CollegeClass) {
        viewModelScope.launch {
            repository.insertClass(cls)
            sendNotificationSimulated("Schedule Reminder", "Class '${cls.className}' details updated.")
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

    fun updateWorkout(workout: Workout) {
        viewModelScope.launch {
            repository.insertWorkout(workout)
            sendNotificationSimulated("Workout Plan", "Workout habit '${workout.name}' updated.")
        }
    }

    fun deleteWorkout(id: Int) {
        viewModelScope.launch {
            repository.deleteWorkoutById(id)
        }
    }

    private fun isSameDay(time1: Long, time2: Long): Boolean {
        val cal1 = Calendar.getInstance().apply { timeInMillis = time1 }
        val cal2 = Calendar.getInstance().apply { timeInMillis = time2 }
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
               cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }

    fun logWorkoutSession(workoutId: Int, workoutName: String, reps: Int, seconds: Int) {
        viewModelScope.launch {
            val allRecs = repository.allRecordsFlow.first()
            val todayMs = System.currentTimeMillis()
            val existingRecord = allRecs.firstOrNull { rec ->
                rec.workoutId == workoutId && isSameDay(rec.timestamp, todayMs)
            }

            if (existingRecord != null) {
                val updatedRecord = existingRecord.copy(
                    repsAchieved = existingRecord.repsAchieved + reps,
                    secondsAchieved = existingRecord.secondsAchieved + seconds,
                    timestamp = todayMs
                )
                repository.insertWorkoutRecord(updatedRecord)
            } else {
                val record = WorkoutRecord(
                    workoutId = workoutId,
                    timestamp = todayMs,
                    repsAchieved = reps,
                    secondsAchieved = seconds
                )
                repository.insertWorkoutRecord(record)
            }
            
            // Strictly earn XP based on workout completion!
            val xpGain = 100
            repository.rewardXp(xpGain)
            sendNotificationSimulated("Workout Reminder", "Log recorded for $workoutName! Gained +$xpGain XP.")
        }
    }

    fun undoLastWorkoutRecord(workoutId: Int, workoutName: String) {
        viewModelScope.launch {
            val allRecs = repository.allRecordsFlow.first()
            val todayMs = System.currentTimeMillis()
            val existingRecord = allRecs.firstOrNull { rec ->
                rec.workoutId == workoutId && isSameDay(rec.timestamp, todayMs)
            }
            if (existingRecord != null) {
                repository.deleteRecordById(existingRecord.id)
                // Deduct workout XP
                repository.rewardXp(-100)
                sendNotificationSimulated("Workout Reminder", "Removed today's log for $workoutName. -100 XP.")
            }
        }
    }

    // Assignment Controls
    fun addAssignment(topic: String, description: String, dueDate: Long, notifyDaysAhead: Int = 3) {
        viewModelScope.launch {
            val assignment = Assignment(
                topic = topic,
                description = description,
                dueDate = dueDate,
                isCompleted = false,
                xpReward = 150,
                notifyDaysAhead = notifyDaysAhead,
                progressPercent = 0
            )
            repository.insertAssignment(assignment)
            sendNotificationSimulated("Assignment Reminder", "Task alert: '$topic' is due by ${formatDate(dueDate)}.")
        }
    }

    fun completeAssignment(assignment: Assignment) {
        viewModelScope.launch {
            val updated = assignment.copy(isCompleted = true, progressPercent = 100)
            repository.updateAssignment(updated)
            // Earn XP
            val xpGain = assignment.xpReward
            repository.rewardXp(xpGain)
            sendNotificationSimulated("Assignment Reminder", "Smashed assignment '${assignment.topic}'! Gained +$xpGain XP.")
        }
    }

    fun revertAssignmentCompletion(assignment: Assignment) {
        viewModelScope.launch {
            val updated = assignment.copy(isCompleted = false, progressPercent = 90)
            repository.updateAssignment(updated)
            // Refund/deduct XP
            repository.rewardXp(-assignment.xpReward)
            sendNotificationSimulated("Assignment Reminder", "Reverted assignment '${assignment.topic}' to 90% progress. -${assignment.xpReward} XP.")
        }
    }

    fun deleteAssignment(id: Int) {
        viewModelScope.launch {
            repository.deleteAssignmentById(id)
        }
    }

    fun updateAssignmentProgress(assignment: Assignment, progress: Int) {
        viewModelScope.launch {
            val updated = assignment.copy(progressPercent = progress, isCompleted = progress >= 100)
            repository.updateAssignment(updated)
            if (progress >= 100) {
                // Earn XP
                val xpGain = assignment.xpReward
                repository.rewardXp(xpGain)
                sendNotificationSimulated("Assignment Reminder", "Smashed assignment '${assignment.topic}'! Gained +$xpGain XP.")
            } else {
                sendNotificationSimulated("Assignment Reminder", "Progress on '${assignment.topic}' is now $progress%. Keep pushing!")
            }
        }
    }

    fun updateAssignmentDetails(assignment: Assignment) {
        viewModelScope.launch {
            repository.updateAssignment(assignment)
            sendNotificationSimulated("Assignment Reminder", "Assignment '${assignment.topic}' updated.")
        }
    }

    // Mission (Task Manager) Controls
    fun addMission(title: String, description: String, type: String, checklistText: String = "", resetFrequency: String = "ONCE") {
        viewModelScope.launch {
            val mission = Mission(
                title = title,
                description = description,
                isCompleted = false,
                xpReward = if (type == "EPIC") 100 else 50,
                missionType = type,
                checklistText = checklistText,
                resetFrequency = resetFrequency
            )
            repository.insertMission(mission)
            sendNotificationSimulated("Mission Alert", "New objective: '$title' initiated.")
        }
    }

    fun updateMissionChecklist(mission: Mission, newChecklistText: String, setCompleted: Boolean) {
        viewModelScope.launch {
            var updated = mission.copy(checklistText = newChecklistText)
            if (setCompleted && !mission.isCompleted) {
                // Earn XP
                val xpRatio = mission.xpReward
                repository.rewardXp(xpRatio)
                sendNotificationSimulated("Mission Alert", "Objective complete: '${mission.title}'! +$xpRatio XP received.")

                if (mission.resetFrequency == "DAILY" || mission.resetFrequency == "WEEKLY") {
                    // Reset checklist checks to unmarked
                    val uncheckedChecklist = if (newChecklistText.isNotEmpty()) {
                        newChecklistText.split("###").map { task ->
                            val parts = task.split("@@@")
                            if (parts.size >= 2) "${parts[0]}@@@0" else task
                        }.joinToString("###")
                    } else ""
                    updated = updated.copy(isCompleted = false, checklistText = uncheckedChecklist)
                    repository.updateMission(updated)
                    sendNotificationSimulated("Mission Alert", "Recurring quest '${mission.title}' has auto-reset for your next session!")
                } else {
                    updated = updated.copy(isCompleted = true)
                    repository.updateMission(updated)
                }
            } else {
                if (!setCompleted && mission.isCompleted) {
                    updated = updated.copy(isCompleted = false)
                }
                repository.updateMission(updated)
            }
        }
    }

    fun completeMission(mission: Mission) {
        viewModelScope.launch {
            // Earn XP
            val xpRatio = mission.xpReward
            repository.rewardXp(xpRatio)
            sendNotificationSimulated("Mission Alert", "Objective complete: '${mission.title}'! +$xpRatio XP received.")

            if (mission.resetFrequency == "DAILY" || mission.resetFrequency == "WEEKLY") {
                // Reset checklist checks to unmarked
                val uncheckedChecklist = if (mission.checklistText.isNotEmpty()) {
                    mission.checklistText.split("###").map { task ->
                        val parts = task.split("@@@")
                        if (parts.size >= 2) "${parts[0]}@@@0" else task
                    }.joinToString("###")
                } else ""
                val updated = mission.copy(isCompleted = false, checklistText = uncheckedChecklist)
                repository.updateMission(updated)
                sendNotificationSimulated("Mission Alert", "Recurring quest '${mission.title}' has auto-reset for your next session!")
            } else {
                val updated = mission.copy(isCompleted = true)
                repository.updateMission(updated)
            }
        }
    }

    fun deleteMission(id: Int) {
        viewModelScope.launch {
            repository.deleteMissionById(id)
        }
    }

    fun updateMissionDetails(mission: Mission) {
        viewModelScope.launch {
            repository.updateMission(mission)
            sendNotificationSimulated("Mission Alert", "Quest '${mission.title}' updated.")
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

    fun updateAssignmentNotificationPersistent(isPersistent: Boolean) {
        viewModelScope.launch {
            val current = profile.value
            val updated = current.copy(notifyAssignmentPersistent = isPersistent)
            repository.insertProfile(updated)
        }
    }

    fun updateClassFirstLoud(isLoud: Boolean) {
        viewModelScope.launch {
            val current = profile.value
            val updated = current.copy(notifyClassFirstLoud = isLoud)
            repository.insertProfile(updated)
        }
    }

    fun updateClassOthersSilent(isSilent: Boolean) {
        viewModelScope.launch {
            val current = profile.value
            val updated = current.copy(notifyClassOthersSilent = isSilent)
            repository.insertProfile(updated)
        }
    }

    fun updateUserProfile(name: String, motto: String, profilePicUrl: String) {
        viewModelScope.launch {
            val current = profile.value
            val updated = current.copy(
                name = name,
                motto = motto,
                profilePicUrl = profilePicUrl
            )
            repository.insertProfile(updated)
            sendNotificationSimulated("System Notification", "Your heroic profile has been saved!")
        }
    }

    fun updateCustomColors(primary: String, secondary: String, background: String, surface: String, onSurface: String) {
        viewModelScope.launch {
            val current = profile.value
            val updated = current.copy(
                primaryColorHex = primary,
                secondaryColorHex = secondary,
                backgroundColorHex = background,
                surfaceColorHex = surface,
                onSurfaceColorHex = onSurface
            )
            repository.insertProfile(updated)
            sendNotificationSimulated("System Notification", "Custom color calibration applied successfully!")
        }
    }

    fun updateDashboardOrder(order: String) {
        viewModelScope.launch {
            val current = profile.value
            val updated = current.copy(dashboardOrder = order)
            repository.insertProfile(updated)
        }
    }

    fun updateThemeMode(mode: String) {
        viewModelScope.launch {
            val current = profile.value
            val updated = current.copy(themeMode = mode)
            repository.insertProfile(updated)
            sendNotificationSimulated("System Notification", "Theme mode calibrated to $mode!")
        }
    }

    fun updateLightThemeColor(colorHex: String) {
        viewModelScope.launch {
            val current = profile.value
            val updated = current.copy(lightThemeColorHex = colorHex)
            repository.insertProfile(updated)
            sendNotificationSimulated("System Notification", "Light mode color calibration updated!")
        }
    }

    fun updateDarkThemeColor(colorHex: String) {
        viewModelScope.launch {
            val current = profile.value
            val updated = current.copy(darkThemeColorHex = colorHex)
            repository.insertProfile(updated)
            sendNotificationSimulated("System Notification", "Dark mode color calibration updated!")
        }
    }

    fun updatePureBlack(enabled: Boolean) {
        viewModelScope.launch {
            val current = profile.value
            val updated = current.copy(pureBlack = enabled)
            repository.insertProfile(updated)
            sendNotificationSimulated("System Notification", if (enabled) "OLED Pure Black calibration enabled!" else "OLED Pure Black calibration disabled!")
        }
    }

    // Simulated Notification Engine with strict option checks!
    private fun sendNotificationSimulated(
        category: String,
        message: String,
        isSilent: Boolean = false,
        isPersistent: Boolean = false
    ) {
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

        val resolvedPersistent = if (category == "Assignment Reminder") {
            profile.value.notifyAssignmentPersistent
        } else {
            isPersistent
        }

        // Send a real-world Android System bar notification!
        sendSystemNotification(category, message, isSilent, resolvedPersistent)
    }

    private fun sendSystemNotification(
        category: String,
        message: String,
        isSilent: Boolean = false,
        isPersistent: Boolean = false
    ) {
        try {
            val context = getApplication<Application>()
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            
            val channelId = if (isSilent) "hero_quest_channel_silent" else "hero_quest_channel_loud"
            val channelName = if (isSilent) "Silent Hero Quest Reminders" else "Loud Hero Quest Alarms"
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val importance = if (isSilent) NotificationManager.IMPORTANCE_LOW else NotificationManager.IMPORTANCE_HIGH
                val channel = NotificationChannel(channelId, channelName, importance).apply {
                    description = if (isSilent) "Background silent alerts and streak completions" else "Interactive high prominence alarms"
                    if (isSilent) {
                        enableLights(false)
                        enableVibration(false)
                        setSound(null, null)
                    }
                }
                notificationManager.createNotificationChannel(channel)
            }
            
            val builder = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(category)
                .setContentText(message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(if (isSilent) NotificationCompat.PRIORITY_LOW else NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(!isPersistent)
                .setOngoing(isPersistent)
                
            if (isSilent) {
                builder.setSilent(true)
            }
                
            notificationManager.notify(System.currentTimeMillis().toInt(), builder.build())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun clearSimulatedNotifications() {
        _simulatedNotifications.value = emptyList()
    }

    private fun markClassNotifiedToday(classId: Int, offset: Int, type: String) {
        val prefs = getApplication<Application>().getSharedPreferences("hero_quest_prefs", Context.MODE_PRIVATE)
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val key = "class_notified_${classId}_${offset}_${type}_$todayStr"
        prefs.edit().putBoolean(key, true).apply()
    }

    private fun isClassAlreadyNotifiedToday(classId: Int, offset: Int, type: String): Boolean {
        val prefs = getApplication<Application>().getSharedPreferences("hero_quest_prefs", Context.MODE_PRIVATE)
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val key = "class_notified_${classId}_${offset}_${type}_$todayStr"
        return prefs.getBoolean(key, false)
    }

    private fun markAssignmentNotifiedToday(assignmentId: Int) {
        val prefs = getApplication<Application>().getSharedPreferences("hero_quest_prefs", Context.MODE_PRIVATE)
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val key = "assignment_notified_${assignmentId}_$todayStr"
        prefs.edit().putBoolean(key, true).apply()
    }

    private fun isAssignmentAlreadyNotifiedToday(assignmentId: Int): Boolean {
        val prefs = getApplication<Application>().getSharedPreferences("hero_quest_prefs", Context.MODE_PRIVATE)
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val key = "assignment_notified_${assignmentId}_$todayStr"
        return prefs.getBoolean(key, false)
    }

    fun triggerAutomatedClassNotifications() {
        viewModelScope.launch {
            // Wait for classes to be loaded from local database flow
            allClasses.filter { it.isNotEmpty() }.first()
            delay(1500)
            val currentDay = _selectedDayOfWeek.value
            val currentWeekOffset = _selectedWeekOffset.value
            val classesToday = allClasses.value
                .filter { it.dayOfWeek == currentDay && it.weekOffset == currentWeekOffset }
                .sortedBy { it.startTime }
            
            if (classesToday.isNotEmpty()) {
                val firstCls = classesToday.first()
                if (profile.value.notifyClassFirstLoud) {
                    if (!isClassAlreadyNotifiedToday(firstCls.id, currentWeekOffset, "loud")) {
                        sendNotificationSimulated(
                            category = "Schedule Reminder",
                            message = "First class of the day starts in 15 minutes! '${firstCls.className}' in Room ${firstCls.room} (LOUD ALERT 🔔)",
                            isSilent = false
                        )
                        markClassNotifiedToday(firstCls.id, currentWeekOffset, "loud")
                    }
                }

                if (classesToday.size > 1 && profile.value.notifyClassOthersSilent) {
                    for (i in 1 until classesToday.size) {
                        val trailingCls = classesToday[i]
                        if (!isClassAlreadyNotifiedToday(trailingCls.id, currentWeekOffset, "silent")) {
                            sendNotificationSimulated(
                                category = "Schedule Reminder",
                                message = "${trailingCls.className} in Room ${trailingCls.room} starts in 5 minutes. (Silent Alert 🤫)",
                                isSilent = true
                            )
                            markClassNotifiedToday(trailingCls.id, currentWeekOffset, "silent")
                        }
                    }
                }
            }
        }
    }

    fun triggerAssignmentDueNotifications() {
        viewModelScope.launch {
            // Wait for assignments to be loaded from local database flow
            allAssignments.filter { it.isNotEmpty() }.first()
            delay(2000)
            val pendingAssignments = allAssignments.value.filter { !it.isCompleted }
            val nowMs = System.currentTimeMillis()
            pendingAssignments.forEach { ass ->
                val daysLeft = ((ass.dueDate - nowMs) / (24 * 3600 * 1000L)).toInt()
                val isUrgentPastOffset = daysLeft < ass.notifyDaysAhead
                
                if (daysLeft == ass.notifyDaysAhead || (daysLeft in 0..ass.notifyDaysAhead)) {
                    if (!isAssignmentAlreadyNotifiedToday(ass.id)) {
                        sendNotificationSimulated(
                            category = "Assignment Reminder",
                            message = if (isUrgentPastOffset) {
                                "Urgent: Assignment '${ass.topic}' is due in $daysLeft day${if (daysLeft > 1) "s" else if (daysLeft == 1) "" else "s (TODAY)"}! Current completion: ${ass.progressPercent}%."
                            } else {
                                "Urgent: Assignment '${ass.topic}' is due in $daysLeft day${if (daysLeft > 1) "s" else ""}! Current completion: ${ass.progressPercent}%."
                            },
                            isSilent = false,
                            isPersistent = isUrgentPastOffset || profile.value.notifyAssignmentPersistent
                        )
                        markAssignmentNotifiedToday(ass.id)
                    }
                }
            }
        }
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
