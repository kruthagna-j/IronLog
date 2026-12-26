package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseDao {
    @Query("SELECT * FROM exercises ORDER BY name ASC")
    fun observeAllExercises(): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises WHERE id = :id")
    fun observeExercise(id: String): Flow<ExerciseEntity?>

    @Query("SELECT * FROM exercises WHERE id = :id")
    suspend fun getExerciseById(id: String): ExerciseEntity?

    @Query("SELECT COUNT(*) FROM exercises")
    suspend fun countExercises(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSeedExercises(exercises: List<ExerciseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExercise(exercise: ExerciseEntity)

    @Query("UPDATE exercises SET isFavorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: String, favorite: Boolean)

    @Query("UPDATE exercises SET pinnedNote = :note WHERE id = :id")
    suspend fun updatePinnedNote(id: String, note: String)

    @Query("UPDATE exercises SET lastUsedAtMs = :ts WHERE id = :id")
    suspend fun updateLastUsed(id: String, ts: Long)

    @Query("DELETE FROM exercises WHERE id = :id AND isCustom = 1")
    suspend fun deleteCustomExercise(id: String)

    @Query("SELECT * FROM search_history ORDER BY searchedAtMs DESC LIMIT 10")
    fun observeSearchHistory(): Flow<List<SearchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSearchQuery(item: SearchHistoryEntity)

    @Query("DELETE FROM search_history")
    suspend fun clearSearchHistory()
}

@Dao
interface RoutineDao {
    @Query("SELECT * FROM routine_folders ORDER BY sortOrder ASC, name ASC")
    fun observeFolders(): Flow<List<RoutineFolderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFolder(folder: RoutineFolderEntity)

    @Query("DELETE FROM routine_folders WHERE id = :folderId")
    suspend fun deleteFolder(folderId: String)

    @Query("UPDATE routines SET folderId = NULL WHERE folderId = :folderId")
    suspend fun clearFolderFromRoutines(folderId: String)

    @Query("SELECT * FROM routines ORDER BY sortOrder ASC, updatedAtMs DESC")
    fun observeRoutines(): Flow<List<RoutineEntity>>

    @Query("SELECT * FROM routines WHERE id = :id")
    suspend fun getRoutineById(id: String): RoutineEntity?

    @Query("SELECT * FROM routine_exercises ORDER BY orderIndex ASC")
    fun observeAllRoutineExercises(): Flow<List<RoutineExerciseEntity>>

    @Query("SELECT * FROM routine_exercises WHERE routineId = :routineId ORDER BY orderIndex ASC")
    suspend fun getRoutineExercises(routineId: String): List<RoutineExerciseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRoutine(routine: RoutineEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRoutineExercises(items: List<RoutineExerciseEntity>)

    @Query("DELETE FROM routine_exercises WHERE routineId = :routineId")
    suspend fun deleteRoutineExercises(routineId: String)

    @Query("DELETE FROM routines WHERE id = :routineId")
    suspend fun deleteRoutine(routineId: String)

    @Query("UPDATE routines SET folderId = :folderId, updatedAtMs = :now WHERE id = :routineId")
    suspend fun moveRoutineToFolder(routineId: String, folderId: String?, now: Long = System.currentTimeMillis())

    @Query("UPDATE routines SET lastPerformedAtMs = :ts, updatedAtMs = :ts WHERE id = :routineId")
    suspend fun markRoutinePerformed(routineId: String, ts: Long)
}

@Dao
interface ActiveWorkoutDao {
    @Query("SELECT * FROM active_workout WHERE id = 1")
    fun observeActiveWorkout(): Flow<ActiveWorkoutEntity?>

    @Query("SELECT * FROM active_workout WHERE id = 1")
    suspend fun getActiveWorkout(): ActiveWorkoutEntity?

    @Query("SELECT * FROM active_exercises ORDER BY orderIndex ASC")
    fun observeActiveExercises(): Flow<List<ActiveExerciseEntity>>

    @Query("SELECT * FROM active_exercises ORDER BY orderIndex ASC")
    suspend fun getActiveExercises(): List<ActiveExerciseEntity>

    @Query("SELECT * FROM active_sets ORDER BY setOrder ASC")
    fun observeActiveSets(): Flow<List<ActiveSetEntity>>

    @Query("SELECT * FROM active_sets WHERE activeExerciseId = :exId ORDER BY setOrder ASC")
    suspend fun getSetsForExercise(exId: String): List<ActiveSetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorkout(workout: ActiveWorkoutEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExercise(exercise: ActiveExerciseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExercises(exercises: List<ActiveExerciseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSet(set: ActiveSetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSets(sets: List<ActiveSetEntity>)

    @Update
    suspend fun updateSet(set: ActiveSetEntity)

    @Query("DELETE FROM active_sets WHERE id = :setId")
    suspend fun deleteSet(setId: String)

    @Query("DELETE FROM active_exercises WHERE id = :activeExerciseId")
    suspend fun deleteExercise(activeExerciseId: String)

    @Query("DELETE FROM active_workout")
    suspend fun clearWorkout()

    @Query("DELETE FROM active_exercises")
    suspend fun clearExercises()

    @Query("DELETE FROM active_sets")
    suspend fun clearSets()

    @Transaction
    suspend fun clearAllActive() {
        clearSets()
        clearExercises()
        clearWorkout()
    }
}

@Dao
interface HistoryDao {
    @Query("SELECT * FROM workout_sessions ORDER BY finishedAtMs DESC")
    fun observeSessions(): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM workout_sessions WHERE id = :sessionId")
    suspend fun getSessionById(sessionId: String): WorkoutSessionEntity?

    @Query("SELECT * FROM workout_sessions ORDER BY finishedAtMs ASC")
    suspend fun getAllSessions(): List<WorkoutSessionEntity>

    @Query("SELECT * FROM workout_exercises ORDER BY orderIndex ASC")
    fun observeAllWorkoutExercises(): Flow<List<WorkoutExerciseEntity>>

    @Query("SELECT * FROM workout_exercises WHERE sessionId = :sessionId ORDER BY orderIndex ASC")
    suspend fun getExercisesForSession(sessionId: String): List<WorkoutExerciseEntity>

    @Query("SELECT * FROM workout_exercises ORDER BY orderIndex ASC")
    suspend fun getAllWorkoutExercises(): List<WorkoutExerciseEntity>

    @Query("SELECT * FROM workout_exercises WHERE exerciseId = :exerciseId ORDER BY orderIndex ASC")
    fun observeHistoryForExercise(exerciseId: String): Flow<List<WorkoutExerciseEntity>>

    @Query("SELECT * FROM workout_sets ORDER BY setOrder ASC")
    fun observeAllWorkoutSets(): Flow<List<WorkoutSetEntity>>

    @Query("SELECT * FROM workout_sets WHERE workoutExerciseId = :weId ORDER BY setOrder ASC")
    suspend fun getSetsForWorkoutExercise(weId: String): List<WorkoutSetEntity>

    @Query("SELECT * FROM workout_sets ORDER BY setOrder ASC")
    suspend fun getAllWorkoutSets(): List<WorkoutSetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSession(session: WorkoutSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorkoutExercises(items: List<WorkoutExerciseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorkoutSets(items: List<WorkoutSetEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorkoutSet(item: WorkoutSetEntity)

    @Query("DELETE FROM workout_sets WHERE id = :setId")
    suspend fun deleteWorkoutSet(setId: String)

    @Query("DELETE FROM workout_sessions WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: String)

    @Query("SELECT * FROM personal_records ORDER BY achievedAtMs DESC")
    fun observePersonalRecords(): Flow<List<PersonalRecordEntity>>

    @Query("SELECT * FROM personal_records WHERE exerciseId = :exerciseId ORDER BY achievedAtMs DESC")
    fun observePrsForExercise(exerciseId: String): Flow<List<PersonalRecordEntity>>

    @Query("SELECT * FROM personal_records WHERE exerciseId = :exerciseId")
    suspend fun getPrsForExercise(exerciseId: String): List<PersonalRecordEntity>

    @Query("SELECT * FROM personal_records")
    suspend fun getAllPersonalRecords(): List<PersonalRecordEntity>

    @Query("DELETE FROM personal_records WHERE exerciseId = :exerciseId")
    suspend fun deletePrsForExercise(exerciseId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPersonalRecord(pr: PersonalRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPersonalRecords(prs: List<PersonalRecordEntity>)

    @Query("DELETE FROM personal_records WHERE workoutSessionId = :sessionId")
    suspend fun deletePrsForSession(sessionId: String)
}

@Dao
interface BodyAndNotifDao {
    @Query("SELECT * FROM body_measurements ORDER BY recordedAtMs DESC")
    fun observeMeasurements(): Flow<List<BodyMeasurementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMeasurement(item: BodyMeasurementEntity)

    @Query("DELETE FROM body_measurements WHERE id = :id")
    suspend fun deleteMeasurement(id: String)

    @Query("SELECT * FROM progress_photos ORDER BY takenAtMs DESC")
    fun observePhotos(): Flow<List<ProgressPhotoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPhoto(photo: ProgressPhotoEntity)

    @Query("DELETE FROM progress_photos WHERE id = :id")
    suspend fun deletePhoto(id: String)

    @Query("SELECT * FROM app_notifications ORDER BY createdAtMs DESC LIMIT 100")
    fun observeNotifications(): Flow<List<AppNotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNotification(item: AppNotificationEntity)

    @Query("UPDATE app_notifications SET isRead = 1")
    suspend fun markAllRead()

    @Query("DELETE FROM app_notifications WHERE id = :id")
    suspend fun deleteNotification(id: String)
}
