package com.example.data.repository

import com.example.data.database.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class AppRepository(private val db: AppDatabase) {

    private val profileDao = db.userProfileDao()
    private val classDao = db.collegeClassDao()
    private val workoutDao = db.workoutDao()
    private val assignmentDao = db.assignmentDao()
    private val missionDao = db.missionDao()

    val profileFlow: Flow<UserProfile?> = profileDao.getProfileFlow()
    val allClassFlow: Flow<List<CollegeClass>> = classDao.getAllClassesFlow()
    val allWorkoutsFlow: Flow<List<Workout>> = workoutDao.getAllWorkoutsFlow()
    val allRecordsFlow: Flow<List<WorkoutRecord>> = workoutDao.getAllRecordsFlow()
    val allAssignmentsFlow: Flow<List<Assignment>> = assignmentDao.getAllAssignmentsFlow()
    val allMissionsFlow: Flow<List<Mission>> = missionDao.getAllMissionsFlow()

    suspend fun getProfile(): UserProfile? = profileDao.getProfile()
    suspend fun updateProfile(profile: UserProfile) = profileDao.updateProfile(profile)
    suspend fun insertProfile(profile: UserProfile) = profileDao.insertProfile(profile)

    // Schedule (CollegeClass)
    suspend fun insertClass(cls: CollegeClass) = classDao.insertClass(cls)
    suspend fun deleteClassById(id: Int) = classDao.deleteClassById(id)

    // Workouts
    suspend fun insertWorkout(workout: Workout) = workoutDao.insertWorkout(workout)
    suspend fun deleteWorkoutById(id: Int) = workoutDao.deleteWorkoutById(id)
    suspend fun insertWorkoutRecord(record: WorkoutRecord) = workoutDao.insertRecord(record)
    suspend fun deleteRecordById(id: Int) = workoutDao.deleteRecordById(id)

    // Assignments
    suspend fun insertAssignment(assignment: Assignment) = assignmentDao.insertAssignment(assignment)
    suspend fun updateAssignment(assignment: Assignment) = assignmentDao.updateAssignment(assignment)
    suspend fun deleteAssignmentById(id: Int) = assignmentDao.deleteAssignmentById(id)

    // Missions
    suspend fun insertMission(mission: Mission) = missionDao.insertMission(mission)
    suspend fun updateMission(mission: Mission) = missionDao.updateMission(mission)
    suspend fun deleteMissionById(id: Int) = missionDao.deleteMissionById(id)

    // Helper to reward XP and handle leveling logic!
    suspend fun rewardXp(xpEarned: Int): UserProfile {
        val currentProfile = getProfile() ?: UserProfile()
        var newXp = currentProfile.xp + xpEarned
        var newLevel = currentProfile.level
        var xpNeeded = currentProfile.xpNeededForNextLevel()

        while (newXp >= xpNeeded) {
            newXp -= xpNeeded
            newLevel++
            xpNeeded = newLevel * 500
        }

        val updatedProfile = currentProfile.copy(xp = newXp, level = newLevel)
        profileDao.insertProfile(updatedProfile)
        return updatedProfile
    }

    suspend fun seedDatabaseIfEmpty() {
        val count = profileDao.getProfile()
        if (count != null) return // Already seeded!

        // 1. Seed Profile
        profileDao.insertProfile(
            UserProfile(
                name = "Quest Cadet",
                motto = "Strive for Excellence!",
                profilePicUrl = "",
                level = 1,
                xp = 150,
                selectedTheme = "Sleek Interface",
                notifyClass = true,
                notifyWorkout = true,
                notifyAssignment = true,
                notifyTask = true
            )
        )

        // 2. Seed default courses (Mon - Fri)
        val colors = listOf(
            "#FFB28DFF", // Pastel Purple
            "#FF88D9E6", // Mint Soft Blue
            "#FFFFB2A7", // Pastel Red/Rose
            "#FFFFE3B3", // Soft Yellow
            "#FFCFF3A0"  // Pastel Green
        )

        val sampleClasses = listOf(
            CollegeClass(className = "Advanced Mathematics", room = "Hall A", dayOfWeek = 1, weekOffset = 0, startTime = "09:00", endTime = "10:30", hexColor = colors[0]),
            CollegeClass(className = "Computer Architecture", room = "Room 304", dayOfWeek = 1, weekOffset = 0, startTime = "11:00", endTime = "12:30", hexColor = colors[1]),
            CollegeClass(className = "Machine Learning", room = "Lab 2", dayOfWeek = 1, weekOffset = 0, startTime = "14:00", endTime = "15:30", hexColor = colors[2]),

            CollegeClass(className = "Software Engineering", room = "Room 201", dayOfWeek = 2, weekOffset = 0, startTime = "10:00", endTime = "11:30", hexColor = colors[3]),
            CollegeClass(className = "Physics II Mechanics", room = "Hall B", dayOfWeek = 2, weekOffset = 0, startTime = "13:00", endTime = "14:45", hexColor = colors[4]),

            CollegeClass(className = "Advanced Mathematics", room = "Hall A", dayOfWeek = 3, weekOffset = 0, startTime = "09:00", endTime = "10:30", hexColor = colors[0]),
            CollegeClass(className = "Computer Architecture", room = "Room 304", dayOfWeek = 3, weekOffset = 0, startTime = "11:00", endTime = "12:30", hexColor = colors[1]),
            CollegeClass(className = "Mobile App Design", room = "Lab 4", dayOfWeek = 3, weekOffset = 0, startTime = "16:00", endTime = "17:30", hexColor = colors[2]),

            CollegeClass(className = "Software Engineering", room = "Room 201", dayOfWeek = 4, weekOffset = 0, startTime = "10:00", endTime = "11:30", hexColor = colors[3]),
            CollegeClass(className = "Physics II Mechanics", room = "Hall B", dayOfWeek = 4, weekOffset = 0, startTime = "13:00", endTime = "14:45", hexColor = colors[4]),

            CollegeClass(className = "Advanced Mathematics", room = "Hall A", dayOfWeek = 5, weekOffset = 0, startTime = "09:00", endTime = "10:30", hexColor = colors[0]),
            CollegeClass(className = "Machine Learning", room = "Lab 2", dayOfWeek = 5, weekOffset = 0, startTime = "14:00", endTime = "15:30", hexColor = colors[2]),

            // Seed a class for next week (weekOffset = 1) to showcase the multi-week scroll!
            CollegeClass(className = "Introduction to Philosophy", room = "Hall C", dayOfWeek = 1, weekOffset = 1, startTime = "10:00", endTime = "12:00", hexColor = colors[3])
        )

        for (cls in sampleClasses) {
            classDao.insertClass(cls)
        }

        // 3. Seed Workouts
        val w1Id = workoutDao.insertWorkout(Workout(name = "Plank Hold", mode = "STOPWATCH", priority = "HIGHER_TIME", hexColor = "#FFFF8F00")) // Orange
        val w2Id = workoutDao.insertWorkout(Workout(name = "Sprint Cardio", mode = "STOPWATCH", priority = "LOWER_TIME", hexColor = "#FF00E5FF")) // Cyan
        val w3Id = workoutDao.insertWorkout(Workout(name = "Pushups Set", mode = "REPS", priority = "REPS", hexColor = "#FFEC407A")) // Pink
        val w4Id = workoutDao.insertWorkout(Workout(name = "Squats Count", mode = "REPS", priority = "REPS", hexColor = "#FF66BB6A")) // Green

        // 4. Seed Workout Records for past 5 days (so graph is populated!)
        // Days: Monday (1), Tuesday (2), Wednesday (3), Thursday (4), Friday (5) of current week
        val baseMs = System.currentTimeMillis() - 6 * 24 * 3600 * 1000L
        val sampleRecords = listOf(
            // Mon (w1: 45s, w2: 300s, w3: 20 reps, w4: 25 reps)
            WorkoutRecord(workoutId = w1Id.toInt(), timestamp = baseMs + 1 * 24 * 3600 * 1000L, repsAchieved = 0, secondsAchieved = 45),
            WorkoutRecord(workoutId = w2Id.toInt(), timestamp = baseMs + 1 * 24 * 3600 * 1000L, repsAchieved = 0, secondsAchieved = 320),
            WorkoutRecord(workoutId = w3Id.toInt(), timestamp = baseMs + 1 * 24 * 3600 * 1000L, repsAchieved = 20, secondsAchieved = 0),
            WorkoutRecord(workoutId = w4Id.toInt(), timestamp = baseMs + 1 * 24 * 3600 * 1000L, repsAchieved = 25, secondsAchieved = 0),

            // Tue (w1: 50s, w3: 25 reps)
            WorkoutRecord(workoutId = w1Id.toInt(), timestamp = baseMs + 2 * 24 * 3600 * 1000L, repsAchieved = 0, secondsAchieved = 50),
            WorkoutRecord(workoutId = w3Id.toInt(), timestamp = baseMs + 2 * 24 * 3600 * 1000L, repsAchieved = 25, secondsAchieved = 0),

            // Wed (w1: 60s, w2: 290s, w3: 30 reps, w4: 30 reps)
            WorkoutRecord(workoutId = w1Id.toInt(), timestamp = baseMs + 3 * 24 * 3600 * 1000L, repsAchieved = 0, secondsAchieved = 60),
            WorkoutRecord(workoutId = w2Id.toInt(), timestamp = baseMs + 3 * 24 * 3600 * 1000L, repsAchieved = 0, secondsAchieved = 290),
            WorkoutRecord(workoutId = w3Id.toInt(), timestamp = baseMs + 3 * 24 * 3600 * 1000L, repsAchieved = 30, secondsAchieved = 0),
            WorkoutRecord(workoutId = w4Id.toInt(), timestamp = baseMs + 3 * 24 * 3600 * 1000L, repsAchieved = 30, secondsAchieved = 0),

            // Thu (w1: 58s, w4: 35 reps)
            WorkoutRecord(workoutId = w1Id.toInt(), timestamp = baseMs + 4 * 24 * 3600 * 1000L, repsAchieved = 0, secondsAchieved = 58),
            WorkoutRecord(workoutId = w4Id.toInt(), timestamp = baseMs + 4 * 24 * 3600 * 1000L, repsAchieved = 35, secondsAchieved = 0),

            // Fri (w1: 75s, w2: 270s, w3: 35 reps, w4: 40 reps)
            WorkoutRecord(workoutId = w1Id.toInt(), timestamp = baseMs + 5 * 24 * 3600 * 1000L, repsAchieved = 0, secondsAchieved = 75),
            WorkoutRecord(workoutId = w2Id.toInt(), timestamp = baseMs + 5 * 24 * 3600 * 1000L, repsAchieved = 0, secondsAchieved = 270),
            WorkoutRecord(workoutId = w3Id.toInt(), timestamp = baseMs + 5 * 24 * 3600 * 1000L, repsAchieved = 35, secondsAchieved = 0),
            WorkoutRecord(workoutId = w4Id.toInt(), timestamp = baseMs + 5 * 24 * 3600 * 1000L, repsAchieved = 40, secondsAchieved = 0)
        )

        for (rec in sampleRecords) {
            workoutDao.insertRecord(rec)
        }

        // 5. Seed Assignments
        val futMs = System.currentTimeMillis()
        val sampleAssignments = listOf(
            Assignment(topic = "Algorithms Problem Set 3", description = "Implement dynamic programming algorithms and submit analysis", dueDate = futMs + 2 * 24 * 3600 * 1000L, isCompleted = false, xpReward = 150),
            Assignment(topic = "Physics Lab Report II", description = "Draft friction mechanics and error propagation variables", dueDate = futMs + 5 * 24 * 3600 * 1000L, isCompleted = false, xpReward = 150)
        )

        // Avoid adding class placeholder to assignments
        assignmentDao.insertAssignment(sampleAssignments[0])
        assignmentDao.insertAssignment(sampleAssignments[1])

        // 6. Seed Missions (Task Manager)
        val sampleMissions = listOf(
            Mission(
                title = "Morning Grind",
                description = "Mark your class attendance in today's daily selector page",
                isCompleted = false,
                xpReward = 50,
                missionType = "DAILY",
                checklistText = "Arrive at least 5 minutes early@@@0###Organize notebooks & laptop@@@0###Engage in class topic discussions@@@0"
            ),
            Mission(
                title = "Healthy Heart",
                description = "Complete a workout session of at least 1 minute (Stopwatch or Reps)",
                isCompleted = false,
                xpReward = 50,
                missionType = "DAILY",
                checklistText = "Warmup stretches for 5 minutes@@@0###Hydrate properly before training@@@0###Achieve target reps or duration milestone@@@0"
            ),
            Mission(
                title = "Assignment Conqueror",
                description = "Submit at least 1 high priority assignment this week",
                isCompleted = false,
                xpReward = 100,
                missionType = "EPIC",
                checklistText = "Outline target requirements@@@0###Write draft solutions@@@0###Verify results & double check references@@@0"
            ),
            Mission(
                title = "Absolute Focus",
                description = "No missed classes or workout notifications disabled for 2 days",
                isCompleted = false,
                xpReward = 100,
                missionType = "EPIC",
                checklistText = "Enable all push notifications@@@0###Put phone on Do Not Disturb@@@0###Dedicate 30m uninterrupted work sprint@@@0"
            )
        )

        for (m in sampleMissions) {
            missionDao.insertMission(m)
        }
    }
}
