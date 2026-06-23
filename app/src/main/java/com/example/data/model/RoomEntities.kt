package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val name: String = "Quest Cadet",
    val motto: String = "Strive for Excellence!",
    val profilePicUrl: String = "",
    val level: Int = 1,
    val xp: Int = 0,
    val selectedTheme: String = "Sleek Interface",
    val notifyClass: Boolean = true,
    val notifyWorkout: Boolean = true,
    val notifyAssignment: Boolean = true,
    val notifyTask: Boolean = true,
    val primaryColorHex: String = "#005FB8",
    val secondaryColorHex: String = "#4F46E5",
    val backgroundColorHex: String = "#F7F9FC",
    val surfaceColorHex: String = "#FFFFFF",
    val onSurfaceColorHex: String = "#1B1B1F",
    val themeMode: String = "SYSTEM", // "LIGHT", "DARK", "SYSTEM"
    val lightThemeColorHex: String = "#005FB8",
    val darkThemeColorHex: String = "#BA8DF3",
    val dashboardOrder: String = "SCHEDULE,WORKOUT,ASSIGNMENTS,MISSIONS",
    val pureBlack: Boolean = false,
    val notifyClassFirstLoud: Boolean = true,
    val notifyClassOthersSilent: Boolean = true,
    val notifyAssignmentPersistent: Boolean = true
) {
    fun xpNeededForNextLevel(): Int {
        return level * 500
    }
}

@Entity(tableName = "college_classes")
data class CollegeClass(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val className: String,
    val room: String,
    val dayOfWeek: Int, // 1 = Mon, 2 = Tue, 3 = Wed, 4 = Thu, 5 = Fri
    val weekOffset: Int, // 0 = current week, 1 = next week, etc.
    val startTime: String, // e.g. "09:00"
    val endTime: String, // e.g. "10:30"
    val hexColor: String, // e.g. "#FFB199FF" or "#FF7FFFD4"
    val isRecurring: Boolean = true
)

@Entity(tableName = "workouts")
data class Workout(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val mode: String, // "REPS" or "STOPWATCH"
    val priority: String, // "HIGHER_TIME" (planks), "LOWER_TIME" (running), "REPS" (pushups)
    val hexColor: String, // custom user color or default
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "workout_records")
data class WorkoutRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val workoutId: Int,
    val timestamp: Long, // timestamp when completed
    val repsAchieved: Int = 0,
    val secondsAchieved: Int = 0
)

@Entity(tableName = "assignments")
data class Assignment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val topic: String,
    val description: String,
    val dueDate: Long, // due date timestamp
    val isCompleted: Boolean = false,
    val xpReward: Int = 150,
    val notifyDaysAhead: Int = 3, // 1, 2, or 3 days ahead, user-selected
    val progressPercent: Int = 0 // 0 to 100 in 5% increments
)

@Entity(tableName = "missions")
data class Mission(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val isCompleted: Boolean = false,
    val xpReward: Int = 50,
    val missionType: String = "DAILY", // "DAILY" or "EPIC"
    val checklistText: String = "", // Serialized string representation of the checklist
    val resetFrequency: String = "ONCE" // "ONCE", "DAILY", "WEEKLY"
)
