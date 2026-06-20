package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val name: String = "Quest Cadet",
    val level: Int = 1,
    val xp: Int = 0,
    val selectedTheme: String = "Sleek Interface",
    val notifyClass: Boolean = true,
    val notifyWorkout: Boolean = true,
    val notifyAssignment: Boolean = true,
    val notifyTask: Boolean = true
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
    val xpReward: Int = 150
)

@Entity(tableName = "missions")
data class Mission(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val isCompleted: Boolean = false,
    val xpReward: Int = 50,
    val missionType: String = "DAILY" // "DAILY" or "EPIC"
)
