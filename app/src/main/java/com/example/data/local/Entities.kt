package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey val id: String,
    val name: String,
    val primaryMusclesCsv: String,
    val secondaryMusclesCsv: String,
    val equipment: String,
    val difficulty: String,
    val trackingType: String,
    val startingPosition: String,
    val instructions: String,
    val breathingCue: String,
    val commonMistakes: String,
    val alternativesCsv: String,
    val isCustom: Boolean = false,
    val isFavorite: Boolean = false,
    val isPopular: Boolean = false,
    val pinnedNote: String = "",
    val lastUsedAtMs: Long = 0L,
    val mediaUri: String = ""
) {
    val primaryMuscles: List<String>
        get() = primaryMusclesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    val secondaryMuscles: List<String>
        get() = secondaryMusclesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    val allMuscles: Set<String>
        get() = (primaryMuscles + secondaryMuscles).toSet()

    val alternatives: List<String>
        get() = alternativesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
}

@Entity(tableName = "routine_folders")
data class RoutineFolderEntity(
    @PrimaryKey val id: String,
    val name: String,
    val sortOrder: Int = 0,
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "routines",
    indices = [Index("folderId")]
)
data class RoutineEntity(
    @PrimaryKey val id: String,
    val name: String,
    val folderId: String? = null,
    val notes: String = "",
    val scheduledDaysCsv: String = "",
    val sortOrder: Int = 0,
    val createdAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = System.currentTimeMillis(),
    val lastPerformedAtMs: Long = 0L
)

@Entity(
    tableName = "routine_exercises",
    foreignKeys = [
        ForeignKey(
            entity = RoutineEntity::class,
            parentColumns = ["id"],
            childColumns = ["routineId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("routineId"), Index("exerciseId")]
)
data class RoutineExerciseEntity(
    @PrimaryKey val id: String,
    val routineId: String,
    val exerciseId: String,
    val orderIndex: Int,
    val targetSets: Int = 3,
    val targetReps: String = "8-12",
    val targetWeightKg: Double = 0.0,
    val restSeconds: Int = 90,
    val notes: String = "",
    val supersetGroupId: String? = null
)

// --- Crash-Safe Active Workout Tables ---
@Entity(tableName = "active_workout")
data class ActiveWorkoutEntity(
    @PrimaryKey val id: Int = 1,
    val sessionId: String,
    val routineId: String? = null,
    val title: String,
    val notes: String = "",
    val startedAtMs: Long,
    val isPaused: Boolean = false,
    val pausedAccumulatedMs: Long = 0L,
    val lastPausedAtMs: Long = 0L,
    val restTimerEndMs: Long = 0L,
    val restTimerTotalSeconds: Int = 0,
    val restTimerExerciseName: String = "",
    val updatedAtMs: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "active_exercises",
    indices = [Index("orderIndex")]
)
data class ActiveExerciseEntity(
    @PrimaryKey val id: String,
    val exerciseId: String,
    val exerciseName: String,
    val equipment: String,
    val trackingType: String,
    val orderIndex: Int,
    val notes: String = "",
    val restSeconds: Int = 90,
    val supersetGroupId: String? = null
)

@Entity(
    tableName = "active_sets",
    foreignKeys = [
        ForeignKey(
            entity = ActiveExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["activeExerciseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("activeExerciseId")]
)
data class ActiveSetEntity(
    @PrimaryKey val id: String,
    val activeExerciseId: String,
    val setOrder: Int,
    val setType: String = "NORMAL",
    val weightKg: Double = 0.0,
    val reps: Int = 0,
    val durationSeconds: Int = 0,
    val distanceMeters: Double = 0.0,
    val rpe: Double? = null,
    val rir: Int? = null,
    val isCompleted: Boolean = false,
    val isPr: Boolean = false,
    val previousSummary: String = "",
    val notes: String = "",
    val restSeconds: Int = 90
)

// --- Completed Workout History ---
@Entity(tableName = "workout_sessions")
data class WorkoutSessionEntity(
    @PrimaryKey val id: String,
    val routineId: String? = null,
    val title: String,
    val notes: String = "",
    val startedAtMs: Long,
    val finishedAtMs: Long,
    val durationSeconds: Long,
    val totalVolumeKg: Double,
    val totalSets: Int,
    val totalReps: Int,
    val prCount: Int,
    val visibility: String = "PUBLIC",
    val mediaUri: String = ""
)

@Entity(
    tableName = "workout_exercises",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId"), Index("exerciseId")]
)
data class WorkoutExerciseEntity(
    @PrimaryKey val id: String,
    val sessionId: String,
    val exerciseId: String,
    val exerciseName: String,
    val primaryMusclesCsv: String,
    val orderIndex: Int,
    val notes: String = "",
    val supersetGroupId: String? = null
)

@Entity(
    tableName = "workout_sets",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["workoutExerciseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("workoutExerciseId")]
)
data class WorkoutSetEntity(
    @PrimaryKey val id: String,
    val workoutExerciseId: String,
    val setOrder: Int,
    val setType: String = "NORMAL",
    val weightKg: Double = 0.0,
    val reps: Int = 0,
    val durationSeconds: Int = 0,
    val distanceMeters: Double = 0.0,
    val rpe: Double? = null,
    val rir: Int? = null,
    val isCompleted: Boolean = true,
    val isPr: Boolean = false,
    val notes: String = ""
)

@Entity(
    tableName = "personal_records",
    indices = [Index("exerciseId")]
)
data class PersonalRecordEntity(
    @PrimaryKey val id: String,
    val exerciseId: String,
    val exerciseName: String,
    val recordType: String,
    val value: Double,
    val secondaryValue: Double = 0.0,
    val isEstimated: Boolean = false,
    val workoutSessionId: String,
    val achievedAtMs: Long
)

@Entity(tableName = "body_measurements")
data class BodyMeasurementEntity(
    @PrimaryKey val id: String,
    val metric: String,
    val value: Double,
    val unit: String,
    val notes: String = "",
    val recordedAtMs: Long
)

@Entity(tableName = "progress_photos")
data class ProgressPhotoEntity(
    @PrimaryKey val id: String,
    val category: String,
    val uriString: String,
    val notes: String = "",
    val takenAtMs: Long
)

@Entity(tableName = "search_history")
data class SearchHistoryEntity(
    @PrimaryKey val query: String,
    val searchedAtMs: Long
)

@Entity(tableName = "app_notifications")
data class AppNotificationEntity(
    @PrimaryKey val id: String,
    val category: String,
    val title: String,
    val message: String,
    val isRead: Boolean = false,
    val createdAtMs: Long = System.currentTimeMillis()
)
