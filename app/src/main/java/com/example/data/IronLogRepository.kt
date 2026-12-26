package com.example.data

import com.example.data.local.*
import com.example.data.remote.CloudRepository
import androidx.room.withTransaction
import com.example.domain.FitnessCalculators
import com.example.domain.RecordType
import com.example.domain.TrackingType
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class CompletedWorkoutSummary(
    val sessionId: String,
    val title: String,
    val durationSeconds: Long,
    val totalVolumeKg: Double,
    val totalSets: Int,
    val totalReps: Int,
    val newPrs: List<PersonalRecordEntity>,
    val exerciseNamesSummary: String
)

class IronLogRepository(
    private val db: IronLogDatabase,
    private val cloud: CloudRepository
) {
    private val exerciseDao = db.exerciseDao()
    private val routineDao = db.routineDao()
    private val activeDao = db.activeWorkoutDao()
    private val historyDao = db.historyDao()
    private val bodyDao = db.bodyAndNotifDao()

    // Reactive streams
    val allExercises: Flow<List<ExerciseEntity>> = exerciseDao.observeAllExercises()
    val searchHistory: Flow<List<SearchHistoryEntity>> = exerciseDao.observeSearchHistory()
    val folders: Flow<List<RoutineFolderEntity>> = routineDao.observeFolders()
    val routines: Flow<List<RoutineEntity>> = routineDao.observeRoutines()
    val routineExercises: Flow<List<RoutineExerciseEntity>> = routineDao.observeAllRoutineExercises()
    val activeWorkout: Flow<ActiveWorkoutEntity?> = activeDao.observeActiveWorkout()
    val activeExercises: Flow<List<ActiveExerciseEntity>> = activeDao.observeActiveExercises()
    val activeSets: Flow<List<ActiveSetEntity>> = activeDao.observeActiveSets()
    val workoutSessions: Flow<List<WorkoutSessionEntity>> = historyDao.observeSessions()
    val workoutExercises: Flow<List<WorkoutExerciseEntity>> = historyDao.observeAllWorkoutExercises()
    val workoutSets: Flow<List<WorkoutSetEntity>> = historyDao.observeAllWorkoutSets()
    val personalRecords: Flow<List<PersonalRecordEntity>> = historyDao.observePersonalRecords()
    val measurements: Flow<List<BodyMeasurementEntity>> = bodyDao.observeMeasurements()
    val photos: Flow<List<ProgressPhotoEntity>> = bodyDao.observePhotos()
    val notifications: Flow<List<AppNotificationEntity>> = bodyDao.observeNotifications()

    suspend fun ensureSeeded() {
        val count = exerciseDao.countExercises()
        if (count < ExerciseSeedData.allExercises.size) {
            exerciseDao.insertSeedExercises(ExerciseSeedData.allExercises)
        }
    }

    // --- Exercises ---
    suspend fun toggleFavorite(id: String, current: Boolean) =
        exerciseDao.setFavorite(id, !current)

    suspend fun saveExercisePinnedNote(id: String, note: String) =
        exerciseDao.updatePinnedNote(id, note.trim())

    suspend fun saveSearchQuery(query: String) {
        val clean = query.trim()
        if (clean.length >= 2) {
            exerciseDao.saveSearchQuery(SearchHistoryEntity(clean, System.currentTimeMillis()))
        }
    }

    suspend fun clearSearchHistory() = exerciseDao.clearSearchHistory()

    suspend fun saveCustomExercise(exercise: ExerciseEntity) {
        exerciseDao.upsertExercise(exercise.copy(isCustom = true))
    }

    suspend fun duplicateExercise(source: ExerciseEntity): ExerciseEntity {
        val copy = source.copy(
            id = "custom_${UUID.randomUUID().toString().take(12)}",
            name = "${source.name} (Copy)",
            isCustom = true,
            isFavorite = false
        )
        exerciseDao.upsertExercise(copy)
        return copy
    }

    suspend fun deleteCustomExercise(id: String) = exerciseDao.deleteCustomExercise(id)

    // --- Routines & Folders ---
    suspend fun createFolder(name: String): RoutineFolderEntity {
        val folder = RoutineFolderEntity(
            id = "fld_${UUID.randomUUID().toString().take(10)}",
            name = name.trim().ifBlank { "My Folder" }
        )
        routineDao.upsertFolder(folder)
        return folder
    }

    suspend fun renameFolder(folder: RoutineFolderEntity, newName: String) {
        routineDao.upsertFolder(folder.copy(name = newName.trim().ifBlank { folder.name }))
    }

    suspend fun deleteFolder(folderId: String) {
        routineDao.clearFolderFromRoutines(folderId)
        routineDao.deleteFolder(folderId)
    }

    suspend fun createOrUpdateRoutine(
        existingId: String? = null,
        name: String,
        folderId: String? = null,
        notes: String = "",
        scheduledDaysCsv: String = "",
        exercises: List<RoutineExerciseEntity>
    ): String {
        val id = existingId ?: "rtn_${UUID.randomUUID().toString().take(12)}"
        val now = System.currentTimeMillis()
        val existing = existingId?.let { routineDao.getRoutineById(it) }
        val entity = RoutineEntity(
            id = id,
            name = name.trim().ifBlank { "New Routine" },
            folderId = folderId,
            notes = notes.trim(),
            scheduledDaysCsv = scheduledDaysCsv,
            sortOrder = existing?.sortOrder ?: 0,
            createdAtMs = existing?.createdAtMs ?: now,
            updatedAtMs = now,
            lastPerformedAtMs = existing?.lastPerformedAtMs ?: 0L
        )
        routineDao.upsertRoutine(entity)
        routineDao.deleteRoutineExercises(id)
        val normalized = exercises.mapIndexed { idx, ex ->
            ex.copy(
                id = if (ex.id.isBlank()) "re_${UUID.randomUUID().toString().take(10)}" else ex.id,
                routineId = id,
                orderIndex = idx
            )
        }
        if (normalized.isNotEmpty()) routineDao.upsertRoutineExercises(normalized)
        cloud.syncRoutineToCloud(
            routineId = id,
            name = entity.name,
            folderName = folderId.orEmpty(),
            notes = entity.notes,
            exerciseCount = normalized.size,
            scheduledDays = entity.scheduledDaysCsv,
            payloadJson = encodeRoutineExercises(normalized)
        )
        return id
    }

    suspend fun addExercisesToRoutine(routineId: String, exerciseIds: List<String>, defaultRest: Int) {
        val existing = routineDao.getRoutineExercises(routineId)
        val startOrder = existing.size
        val toAdd = exerciseIds.mapIndexed { idx, exId ->
            RoutineExerciseEntity(
                id = "re_${UUID.randomUUID().toString().take(10)}",
                routineId = routineId,
                exerciseId = exId,
                orderIndex = startOrder + idx,
                targetSets = 3,
                targetReps = "8-12",
                restSeconds = defaultRest
            )
        }
        routineDao.upsertRoutineExercises(toAdd)
        val routine = routineDao.getRoutineById(routineId)
        if (routine != null) {
            routineDao.upsertRoutine(routine.copy(updatedAtMs = System.currentTimeMillis()))
        }
    }

    suspend fun moveRoutineToFolder(routineId: String, folderId: String?) =
        routineDao.moveRoutineToFolder(routineId, folderId)

    suspend fun duplicateRoutine(routine: RoutineEntity): String {
        val orig = routineDao.getRoutineExercises(routine.id)
        val copied = orig.map {
            it.copy(id = "re_${UUID.randomUUID().toString().take(10)}")
        }
        return createOrUpdateRoutine(
            name = "${routine.name} (Copy)",
            folderId = routine.folderId,
            notes = routine.notes,
            scheduledDaysCsv = routine.scheduledDaysCsv,
            exercises = copied
        )
    }

    suspend fun deleteRoutine(routineId: String) = routineDao.deleteRoutine(routineId)

    suspend fun installProgramTemplate(program: TrainingProgramTemplate): Int {
        val folder = createFolder(program.name)
        program.days.forEach { day ->
            val items = day.exercises.mapIndexed { idx, tpl ->
                RoutineExerciseEntity(
                    id = "re_${UUID.randomUUID().toString().take(10)}",
                    routineId = "",
                    exerciseId = tpl.exerciseId,
                    orderIndex = idx,
                    targetSets = tpl.sets,
                    targetReps = tpl.targetReps,
                    restSeconds = tpl.restSeconds,
                    supersetGroupId = tpl.supersetGroupId
                )
            }
            createOrUpdateRoutine(
                name = day.dayTitle,
                folderId = folder.id,
                notes = "${program.splitType} • ${program.difficulty}",
                exercises = items
            )
        }
        return program.days.size
    }

    suspend fun createRoutineFromSession(session: WorkoutSessionEntity): String {
        val exs = historyDao.getExercisesForSession(session.id)
        val items = exs.mapIndexed { idx, we ->
            val sets = historyDao.getSetsForWorkoutExercise(we.id)
            RoutineExerciseEntity(
                id = "re_${UUID.randomUUID().toString().take(10)}",
                routineId = "",
                exerciseId = we.exerciseId,
                orderIndex = idx,
                targetSets = sets.count { it.isCompleted }.coerceAtLeast(1),
                targetReps = sets.firstOrNull { it.reps > 0 }?.reps?.toString() ?: "8-12",
                targetWeightKg = sets.maxOfOrNull { it.weightKg } ?: 0.0,
                restSeconds = 90,
                supersetGroupId = we.supersetGroupId
            )
        }
        return createOrUpdateRoutine(
            name = "${session.title} Routine",
            notes = session.notes,
            exercises = items
        )
    }

    // --- Crash-Safe Active Workout Lifecycle ---
    suspend fun startEmptyWorkout(title: String = "Workout"): String {
        val sessionId = "wk_${UUID.randomUUID().toString().replace("-", "").take(14)}"
        activeDao.clearAllActive()
        activeDao.upsertWorkout(
            ActiveWorkoutEntity(
                sessionId = sessionId,
                title = title.ifBlank { "Workout" },
                startedAtMs = System.currentTimeMillis()
            )
        )
        return sessionId
    }

    private suspend fun previousPerformanceSummary(exerciseId: String, trackingType: String): String {
        val latestSessionById = historyDao.getAllSessions().associateBy { it.id }
        val previousExercise = historyDao.getAllWorkoutExercises()
            .asSequence()
            .filter { it.exerciseId == exerciseId }
            .filter { latestSessionById.containsKey(it.sessionId) }
            .maxByOrNull { latestSessionById[it.sessionId]?.finishedAtMs ?: 0L }
            ?: return ""
        val sets = historyDao.getSetsForWorkoutExercise(previousExercise.id)
            .filter { it.isCompleted && it.setType != "WARMUP" }
        if (sets.isEmpty()) return ""
        val tracking = TrackingType.fromNameSafe(trackingType)
        return sets.take(5).joinToString(" • ") { set ->
            when (tracking) {
                TrackingType.WEIGHT_AND_REPS -> "${"%.1f".format(java.util.Locale.US, set.weightKg)} kg × ${set.reps}"
                TrackingType.REPS_ONLY, TrackingType.BODYWEIGHT -> "${set.reps} reps"
                TrackingType.ASSISTED_BODYWEIGHT -> "Assist ${"%.1f".format(java.util.Locale.US, set.weightKg)} kg × ${set.reps}"
                TrackingType.DURATION -> "${set.durationSeconds}s"
                TrackingType.DISTANCE -> "${"%.0f".format(java.util.Locale.US, set.distanceMeters)} m"
                TrackingType.WEIGHT_AND_DURATION -> "${"%.1f".format(java.util.Locale.US, set.weightKg)} kg × ${set.durationSeconds}s"
                TrackingType.CARDIO -> "${set.durationSeconds}s / ${"%.0f".format(java.util.Locale.US, set.distanceMeters)}m"
            }
        }
    }

    suspend fun startWorkoutFromRoutine(routine: RoutineEntity, defaultRest: Int): String {
        val sessionId = "wk_${UUID.randomUUID().toString().replace("-", "").take(14)}"
        activeDao.clearAllActive()
        activeDao.upsertWorkout(
            ActiveWorkoutEntity(
                sessionId = sessionId,
                routineId = routine.id,
                title = routine.name,
                notes = routine.notes,
                startedAtMs = System.currentTimeMillis()
            )
        )
        val routineExs = routineDao.getRoutineExercises(routine.id)
        val activeExs = mutableListOf<ActiveExerciseEntity>()
        val activeSets = mutableListOf<ActiveSetEntity>()
        routineExs.forEachIndexed { idx, re ->
            val ex = exerciseDao.getExerciseById(re.exerciseId) ?: return@forEachIndexed
            val aeId = "ae_${UUID.randomUUID().toString().take(10)}"
            val previousSummary = previousPerformanceSummary(ex.id, ex.trackingType)
            activeExs.add(
                ActiveExerciseEntity(
                    id = aeId,
                    exerciseId = ex.id,
                    exerciseName = ex.name,
                    equipment = ex.equipment,
                    trackingType = ex.trackingType,
                    orderIndex = idx,
                    notes = re.notes,
                    restSeconds = re.restSeconds.takeIf { it > 0 } ?: defaultRest,
                    supersetGroupId = re.supersetGroupId
                )
            )
            repeat(re.targetSets.coerceIn(1, 12)) { sIdx ->
                activeSets.add(
                    ActiveSetEntity(
                        id = "as_${UUID.randomUUID().toString().take(10)}",
                        activeExerciseId = aeId,
                        setOrder = sIdx,
                        weightKg = re.targetWeightKg,
                        reps = re.targetReps.substringBefore("-").trim().toIntOrNull() ?: 10,
                        restSeconds = re.restSeconds.takeIf { it > 0 } ?: defaultRest,
                        previousSummary = previousSummary
                    )
                )
            }
        }
        if (activeExs.isNotEmpty()) activeDao.upsertExercises(activeExs)
        if (activeSets.isNotEmpty()) activeDao.upsertSets(activeSets)
        return sessionId
    }

    suspend fun addExercisesToActiveWorkout(exerciseIds: List<String>, defaultRest: Int) {
        val current = activeDao.getActiveWorkout() ?: run {
            startEmptyWorkout()
            activeDao.getActiveWorkout()!!
        }
        val existing = activeDao.getActiveExercises()
        val startOrder = existing.size
        val now = System.currentTimeMillis()
        exerciseIds.forEachIndexed { idx, exId ->
            val ex = exerciseDao.getExerciseById(exId) ?: return@forEachIndexed
            val aeId = "ae_${UUID.randomUUID().toString().take(10)}"
            val previousSummary = previousPerformanceSummary(ex.id, ex.trackingType)
            activeDao.upsertExercise(
                ActiveExerciseEntity(
                    id = aeId,
                    exerciseId = ex.id,
                    exerciseName = ex.name,
                    equipment = ex.equipment,
                    trackingType = ex.trackingType,
                    orderIndex = startOrder + idx,
                    notes = ex.pinnedNote,
                    restSeconds = defaultRest
                )
            )
            activeDao.upsertSet(
                ActiveSetEntity(
                    id = "as_${UUID.randomUUID().toString().take(10)}",
                    activeExerciseId = aeId,
                    setOrder = 0,
                    previousSummary = previousSummary,
                    restSeconds = defaultRest
                )
            )
            exerciseDao.updateLastUsed(ex.id, now)
        }
        activeDao.upsertWorkout(current.copy(updatedAtMs = now))
    }

    suspend fun updateActiveWorkoutMeta(title: String? = null, notes: String? = null, isPaused: Boolean? = null) {
        val w = activeDao.getActiveWorkout() ?: return
        val now = System.currentTimeMillis()
        var pausedAcc = w.pausedAccumulatedMs
        var lastPaused = w.lastPausedAtMs
        val newPaused = isPaused ?: w.isPaused
        if (isPaused != null && isPaused != w.isPaused) {
            if (isPaused) {
                lastPaused = now
            } else if (lastPaused > 0L) {
                pausedAcc += (now - lastPaused).coerceAtLeast(0L)
                lastPaused = 0L
            }
        }
        activeDao.upsertWorkout(
            w.copy(
                title = title ?: w.title,
                notes = notes ?: w.notes,
                isPaused = newPaused,
                pausedAccumulatedMs = pausedAcc,
                lastPausedAtMs = lastPaused,
                updatedAtMs = now
            )
        )
    }

    suspend fun startRestTimer(seconds: Int, exerciseName: String) {
        val w = activeDao.getActiveWorkout() ?: return
        val safeSec = seconds.coerceIn(5, 600)
        activeDao.upsertWorkout(
            w.copy(
                restTimerEndMs = System.currentTimeMillis() + safeSec * 1000L,
                restTimerTotalSeconds = safeSec,
                restTimerExerciseName = exerciseName,
                updatedAtMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun adjustRestTimer(deltaSeconds: Int) {
        val w = activeDao.getActiveWorkout() ?: return
        val newEnd = (w.restTimerEndMs + deltaSeconds * 1000L)
        if (newEnd <= System.currentTimeMillis()) {
            clearRestTimer()
        } else {
            activeDao.upsertWorkout(w.copy(restTimerEndMs = newEnd))
        }
    }

    suspend fun clearRestTimer() {
        val w = activeDao.getActiveWorkout() ?: return
        activeDao.upsertWorkout(w.copy(restTimerEndMs = 0L, restTimerTotalSeconds = 0, restTimerExerciseName = ""))
    }

    suspend fun addSetToActiveExercise(activeExerciseId: String, restSeconds: Int) {
        val existing = activeDao.getSetsForExercise(activeExerciseId)
        val prev = existing.lastOrNull()
        activeDao.upsertSet(
            ActiveSetEntity(
                id = "as_${UUID.randomUUID().toString().take(10)}",
                activeExerciseId = activeExerciseId,
                setOrder = existing.size,
                weightKg = prev?.weightKg ?: 0.0,
                reps = prev?.reps ?: 0,
                durationSeconds = prev?.durationSeconds ?: 0,
                distanceMeters = prev?.distanceMeters ?: 0.0,
                previousSummary = prev?.previousSummary ?: "",
                restSeconds = prev?.restSeconds ?: restSeconds
            )
        )
    }

    suspend fun duplicateActiveSet(set: ActiveSetEntity) {
        val existing = activeDao.getSetsForExercise(set.activeExerciseId)
        activeDao.upsertSet(
            set.copy(
                id = "as_${UUID.randomUUID().toString().take(10)}",
                setOrder = existing.size,
                isCompleted = false,
                isPr = false
            )
        )
    }

    suspend fun updateActiveSet(set: ActiveSetEntity) = activeDao.upsertSet(set)

    suspend fun deleteActiveSet(setId: String) = activeDao.deleteSet(setId)

    suspend fun deleteActiveExercise(activeExerciseId: String) = activeDao.deleteExercise(activeExerciseId)

    suspend fun updateActiveExercise(exercise: ActiveExerciseEntity) = activeDao.upsertExercise(exercise)

    suspend fun substituteActiveExercise(activeExerciseId: String, replacement: ExerciseEntity) {
        val current = activeDao.getActiveExercises().firstOrNull { it.id == activeExerciseId } ?: return
        val previousSummary = previousPerformanceSummary(replacement.id, replacement.trackingType)
        activeDao.upsertExercise(
            current.copy(
                exerciseId = replacement.id,
                exerciseName = replacement.name,
                equipment = replacement.equipment,
                trackingType = replacement.trackingType,
                notes = replacement.pinnedNote,
                supersetGroupId = current.supersetGroupId
            )
        )
        val existingSets = activeDao.getSetsForExercise(activeExerciseId)
        if (existingSets.isNotEmpty()) {
            activeDao.upsertSets(existingSets.map { set ->
                set.copy(
                    weightKg = 0.0,
                    reps = 0,
                    durationSeconds = 0,
                    distanceMeters = 0.0,
                    rpe = null,
                    rir = null,
                    isCompleted = false,
                    isPr = false,
                    previousSummary = previousSummary,
                    notes = ""
                )
            })
        } else {
            activeDao.upsertSet(
                ActiveSetEntity(
                    id = "as_${UUID.randomUUID().toString().take(10)}",
                    activeExerciseId = activeExerciseId,
                    setOrder = 0,
                    previousSummary = previousSummary,
                    restSeconds = current.restSeconds
                )
            )
        }
    }

    suspend fun moveActiveExercise(exerciseId: String, direction: Int) {
        val list = activeDao.getActiveExercises().toMutableList()
        val idx = list.indexOfFirst { it.id == exerciseId }
        val target = idx + direction
        if (idx < 0 || target !in list.indices) return
        val item = list.removeAt(idx)
        list.add(target, item)
        activeDao.upsertExercises(list.mapIndexed { i, e -> e.copy(orderIndex = i) })
    }

    suspend fun discardActiveWorkout() = activeDao.clearAllActive()

    /**
     * Checks live if a completed set beats existing PRs for that exercise.
     */
    suspend fun checkLivePr(exerciseId: String, weightKg: Double, reps: Int, trackingType: String): Boolean {
        val tracking = TrackingType.fromNameSafe(trackingType)
        if (reps <= 0) return false
        val supportsRepRecords = tracking == TrackingType.WEIGHT_AND_REPS ||
            tracking == TrackingType.REPS_ONLY ||
            tracking == TrackingType.BODYWEIGHT ||
            tracking == TrackingType.ASSISTED_BODYWEIGHT
        if (!supportsRepRecords) return false

        val existing = historyDao.getPrsForExercise(exerciseId)
        val bestReps = existing.filter { it.recordType == RecordType.MAX_REPS.name }.maxOfOrNull { it.value } ?: 0.0
        if (reps > bestReps) return true
        if (tracking != TrackingType.WEIGHT_AND_REPS || weightKg <= 0.0) return false

        val bestWeight = existing.filter { it.recordType == RecordType.HEAVIEST_WEIGHT.name }.maxOfOrNull { it.value } ?: 0.0
        val best1rm = existing.filter { it.recordType == RecordType.ESTIMATED_1RM.name }.maxOfOrNull { it.value } ?: 0.0
        val e1rm = FitnessCalculators.estimateOneRepMax(weightKg, reps)
        return weightKg > bestWeight || e1rm > best1rm
    }

    suspend fun finishActiveWorkout(visibility: String): CompletedWorkoutSummary? {
        val active = activeDao.getActiveWorkout() ?: return null
        val exercises = activeDao.getActiveExercises()
        val now = System.currentTimeMillis()
        val pausedTotal = active.pausedAccumulatedMs + if (active.isPaused && active.lastPausedAtMs > 0) (now - active.lastPausedAtMs) else 0L
        val durationSec = ((now - active.startedAtMs - pausedTotal) / 1000L).coerceAtLeast(1L)

        var totalVolume = 0.0
        var totalSets = 0
        var totalReps = 0
        val newPrs = mutableListOf<PersonalRecordEntity>()
        val workoutExEntities = mutableListOf<WorkoutExerciseEntity>()
        val workoutSetEntities = mutableListOf<WorkoutSetEntity>()

        for (ae in exercises) {
            val ex = exerciseDao.getExerciseById(ae.exerciseId)
            val sets = activeDao.getSetsForExercise(ae.id)
            val completedSets = sets.filter { it.isCompleted }
            if (completedSets.isEmpty() && sets.isEmpty()) continue

            val weId = "we_${UUID.randomUUID().toString().take(10)}"
            workoutExEntities.add(
                WorkoutExerciseEntity(
                    id = weId,
                    sessionId = active.sessionId,
                    exerciseId = ae.exerciseId,
                    exerciseName = ae.exerciseName,
                    primaryMusclesCsv = ex?.primaryMusclesCsv ?: "",
                    orderIndex = ae.orderIndex,
                    notes = ae.notes,
                    supersetGroupId = ae.supersetGroupId
                )
            )
            exerciseDao.updateLastUsed(ae.exerciseId, now)

            val tracking = TrackingType.fromNameSafe(ae.trackingType)
            val supportsLoadRecords = tracking == TrackingType.WEIGHT_AND_REPS
            val supportsRepRecords = tracking == TrackingType.WEIGHT_AND_REPS ||
                tracking == TrackingType.REPS_ONLY ||
                tracking == TrackingType.BODYWEIGHT ||
                tracking == TrackingType.ASSISTED_BODYWEIGHT
            val prevPrs = historyDao.getPrsForExercise(ae.exerciseId)
            var bestWeight = prevPrs.filter { it.recordType == RecordType.HEAVIEST_WEIGHT.name }.maxOfOrNull { it.value } ?: 0.0
            var bestReps = prevPrs.filter { it.recordType == RecordType.MAX_REPS.name }.maxOfOrNull { it.value }?.toInt() ?: 0
            var bestSetVol = prevPrs.filter { it.recordType == RecordType.BEST_SET_VOLUME.name }.maxOfOrNull { it.value } ?: 0.0
            var bestSessionVol = prevPrs.filter { it.recordType == RecordType.BEST_SESSION_VOLUME.name }.maxOfOrNull { it.value } ?: 0.0
            var best1rm = prevPrs.filter { it.recordType == RecordType.ESTIMATED_1RM.name }.maxOfOrNull { it.value } ?: 0.0

            var exSessionVol = 0.0
            val setsToSave = completedSets.ifEmpty { sets }
            for (s in setsToSave) {
                val vol = if (supportsLoadRecords && s.setType != "WARMUP") s.weightKg * s.reps else 0.0
                if (s.isCompleted) {
                    totalSets++
                    totalReps += s.reps
                    totalVolume += vol
                    exSessionVol += vol
                }
                var isSetPr = false
                if (s.isCompleted && s.setType != "WARMUP") {
                    if (supportsLoadRecords && s.weightKg > bestWeight && s.weightKg > 0.0) {
                        bestWeight = s.weightKg
                        isSetPr = true
                        newPrs.add(
                            PersonalRecordEntity(
                                id = "pr_${UUID.randomUUID().toString().take(10)}",
                                exerciseId = ae.exerciseId,
                                exerciseName = ae.exerciseName,
                                recordType = RecordType.HEAVIEST_WEIGHT.name,
                                value = s.weightKg,
                                secondaryValue = s.reps.toDouble(),
                                isEstimated = false,
                                workoutSessionId = active.sessionId,
                                achievedAtMs = now
                            )
                        )
                    }
                    if (supportsRepRecords && s.reps > bestReps && s.reps > 0) {
                        bestReps = s.reps
                        isSetPr = true
                        newPrs.add(
                            PersonalRecordEntity(
                                id = "pr_${UUID.randomUUID().toString().take(10)}",
                                exerciseId = ae.exerciseId,
                                exerciseName = ae.exerciseName,
                                recordType = RecordType.MAX_REPS.name,
                                value = s.reps.toDouble(),
                                secondaryValue = s.weightKg,
                                isEstimated = false,
                                workoutSessionId = active.sessionId,
                                achievedAtMs = now
                            )
                        )
                    }
                    if (supportsLoadRecords && vol > bestSetVol && vol > 0.0) {
                        bestSetVol = vol
                        newPrs.add(
                            PersonalRecordEntity(
                                id = "pr_${UUID.randomUUID().toString().take(10)}",
                                exerciseId = ae.exerciseId,
                                exerciseName = ae.exerciseName,
                                recordType = RecordType.BEST_SET_VOLUME.name,
                                value = vol,
                                secondaryValue = s.weightKg,
                                isEstimated = false,
                                workoutSessionId = active.sessionId,
                                achievedAtMs = now
                            )
                        )
                    }
                    val e1rm = if (supportsLoadRecords) FitnessCalculators.estimateOneRepMax(s.weightKg, s.reps) else 0.0
                    if (supportsLoadRecords && e1rm > best1rm && s.weightKg > 0.0 && s.reps > 0) {
                        best1rm = e1rm
                        isSetPr = true
                        newPrs.add(
                            PersonalRecordEntity(
                                id = "pr_${UUID.randomUUID().toString().take(10)}",
                                exerciseId = ae.exerciseId,
                                exerciseName = ae.exerciseName,
                                recordType = RecordType.ESTIMATED_1RM.name,
                                value = e1rm,
                                secondaryValue = s.weightKg,
                                isEstimated = true,
                                workoutSessionId = active.sessionId,
                                achievedAtMs = now
                            )
                        )
                    }
                }
                workoutSetEntities.add(
                    WorkoutSetEntity(
                        id = "ws_${UUID.randomUUID().toString().take(10)}",
                        workoutExerciseId = weId,
                        setOrder = s.setOrder,
                        setType = s.setType,
                        weightKg = s.weightKg,
                        reps = s.reps,
                        durationSeconds = s.durationSeconds,
                        distanceMeters = s.distanceMeters,
                        rpe = s.rpe,
                        rir = s.rir,
                        isCompleted = s.isCompleted,
                        isPr = isSetPr,
                        notes = s.notes
                    )
                )
            }
            if (exSessionVol > bestSessionVol && exSessionVol > 0.0) {
                newPrs.add(
                    PersonalRecordEntity(
                        id = "pr_${UUID.randomUUID().toString().take(10)}",
                        exerciseId = ae.exerciseId,
                        exerciseName = ae.exerciseName,
                        recordType = RecordType.BEST_SESSION_VOLUME.name,
                        value = exSessionVol,
                        isEstimated = false,
                        workoutSessionId = active.sessionId,
                        achievedAtMs = now
                    )
                )
            }
        }

        val session = WorkoutSessionEntity(
            id = active.sessionId,
            routineId = active.routineId,
            title = active.title,
            notes = active.notes,
            startedAtMs = active.startedAtMs,
            finishedAtMs = now,
            durationSeconds = durationSec,
            totalVolumeKg = totalVolume,
            totalSets = totalSets,
            totalReps = totalReps,
            prCount = newPrs.size,
            visibility = visibility
        )

        historyDao.upsertSession(session)
        if (workoutExEntities.isNotEmpty()) historyDao.upsertWorkoutExercises(workoutExEntities)
        if (workoutSetEntities.isNotEmpty()) historyDao.upsertWorkoutSets(workoutSetEntities)
        if (newPrs.isNotEmpty()) historyDao.upsertPersonalRecords(newPrs)
        active.routineId?.let { routineDao.markRoutinePerformed(it, now) }

        // Save in-app notification
        bodyDao.upsertNotification(
            AppNotificationEntity(
                id = "n_${UUID.randomUUID().toString().take(10)}",
                category = if (newPrs.isNotEmpty()) "PR" else "WORKOUT",
                title = if (newPrs.isNotEmpty()) "New PR in ${session.title}!" else "Workout Saved",
                message = "${session.totalSets} sets • ${newPrs.size} PRs • ${FitnessCalculators.formatDurationShort(durationSec)}"
            )
        )

        // Sync completed session to Firestore
        val summaryLines = workoutExEntities.joinToString("\n") { it.exerciseName }
        cloud.syncWorkoutToCloud(
            workoutId = session.id,
            title = session.title,
            notes = session.notes,
            startedAtMs = session.startedAtMs,
            finishedAtMs = session.finishedAtMs,
            durationSeconds = session.durationSeconds,
            totalVolumeKg = session.totalVolumeKg,
            totalSets = session.totalSets,
            totalReps = session.totalReps,
            prCount = session.prCount,
            visibility = session.visibility,
            payloadJson = summaryLines
        )

        activeDao.clearAllActive()

        return CompletedWorkoutSummary(
            sessionId = session.id,
            title = session.title,
            durationSeconds = durationSec,
            totalVolumeKg = totalVolume,
            totalSets = totalSets,
            totalReps = totalReps,
            newPrs = newPrs,
            exerciseNamesSummary = summaryLines
        )
    }

    // --- History ---
    suspend fun updateSessionTitleAndNotes(session: WorkoutSessionEntity, title: String, notes: String) {
        historyDao.upsertSession(session.copy(title = title.trim().ifBlank { session.title }, notes = notes.trim()))
    }

    suspend fun deleteSession(sessionId: String) {
        db.withTransaction {
            val affectedExerciseIds = historyDao.getExercisesForSession(sessionId).map { it.exerciseId }.distinct()
            historyDao.deletePrsForSession(sessionId)
            historyDao.deleteSession(sessionId)
            affectedExerciseIds.forEach { rebuildExerciseRecords(it) }
        }
    }

    suspend fun updateHistorySet(updatedSet: WorkoutSetEntity) {
        db.withTransaction {
            val owner = historyDao.getAllWorkoutExercises().firstOrNull { it.id == updatedSet.workoutExerciseId }
                ?: return@withTransaction
            historyDao.upsertWorkoutSet(updatedSet.copy(
                weightKg = updatedSet.weightKg.coerceAtLeast(0.0),
                reps = updatedSet.reps.coerceAtLeast(0),
                durationSeconds = updatedSet.durationSeconds.coerceAtLeast(0),
                distanceMeters = updatedSet.distanceMeters.coerceAtLeast(0.0),
                rpe = updatedSet.rpe?.coerceIn(1.0, 10.0),
                rir = updatedSet.rir?.coerceIn(0, 10)
            ))
            recalculateSessionTotals(owner.sessionId)
            rebuildExerciseRecords(owner.exerciseId)
        }
    }

    suspend fun deleteHistorySet(setId: String, workoutExerciseId: String) {
        db.withTransaction {
            val owner = historyDao.getAllWorkoutExercises().firstOrNull { it.id == workoutExerciseId }
                ?: return@withTransaction
            historyDao.deleteWorkoutSet(setId)
            recalculateSessionTotals(owner.sessionId)
            rebuildExerciseRecords(owner.exerciseId)
        }
    }

    private suspend fun recalculateSessionTotals(sessionId: String) {
        val session = historyDao.getSessionById(sessionId) ?: return
        val rows = historyDao.getExercisesForSession(sessionId)
        var totalSets = 0
        var totalReps = 0
        var totalVolumeKg = 0.0
        rows.forEach { row ->
            val tracking = TrackingType.fromNameSafe(exerciseDao.getExerciseById(row.exerciseId)?.trackingType ?: "WEIGHT_AND_REPS")
            val sets = historyDao.getSetsForWorkoutExercise(row.id).filter { it.isCompleted }
            totalSets += sets.size
            totalReps += sets.sumOf { it.reps.coerceAtLeast(0) }
            if (tracking == TrackingType.WEIGHT_AND_REPS) {
                totalVolumeKg += sets.filter { it.setType != "WARMUP" }
                    .sumOf { it.weightKg.coerceAtLeast(0.0) * it.reps.coerceAtLeast(0) }
            }
        }
        historyDao.upsertSession(
            session.copy(totalSets = totalSets, totalReps = totalReps, totalVolumeKg = totalVolumeKg)
        )
    }

    private suspend fun rebuildExerciseRecords(exerciseId: String) {
        val exercise = exerciseDao.getExerciseById(exerciseId) ?: return
        val tracking = TrackingType.fromNameSafe(exercise.trackingType)
        val supportsLoadRecords = tracking == TrackingType.WEIGHT_AND_REPS
        val supportsRepRecords = supportsLoadRecords || tracking == TrackingType.REPS_ONLY ||
            tracking == TrackingType.BODYWEIGHT || tracking == TrackingType.ASSISTED_BODYWEIGHT
        val rows = historyDao.getAllWorkoutExercises().filter { it.exerciseId == exerciseId }
        val sessionsById = historyDao.getAllSessions().associateBy { it.id }
        val allSetsByExerciseRow = historyDao.getAllWorkoutSets().groupBy { it.workoutExerciseId }
        historyDao.deletePrsForExercise(exerciseId)

        var bestWeight = 0.0
        var bestReps = 0
        var bestSetVolume = 0.0
        var bestSessionVolume = 0.0
        var bestOneRepMax = 0.0
        val rebuiltSets = mutableListOf<WorkoutSetEntity>()
        val rebuiltRecords = mutableListOf<PersonalRecordEntity>()

        fun addRecord(
            row: WorkoutExerciseEntity,
            session: WorkoutSessionEntity,
            type: RecordType,
            value: Double,
            secondary: Double = 0.0
        ) {
            rebuiltRecords.add(
                PersonalRecordEntity(
                    id = "pr_${UUID.randomUUID().toString().take(10)}",
                    exerciseId = exerciseId,
                    exerciseName = row.exerciseName,
                    recordType = type.name,
                    value = value,
                    secondaryValue = secondary,
                    isEstimated = type.isEstimated,
                    workoutSessionId = session.id,
                    achievedAtMs = session.finishedAtMs
                )
            )
        }

        rows.sortedWith(compareBy<WorkoutExerciseEntity> { sessionsById[it.sessionId]?.finishedAtMs ?: Long.MAX_VALUE }
            .thenBy { it.orderIndex }).forEach { row ->
            val session = sessionsById[row.sessionId] ?: return@forEach
            var sessionVolume = 0.0
            allSetsByExerciseRow[row.id].orEmpty().sortedBy { it.setOrder }.forEach { set ->
                var isPr = false
                if (set.isCompleted && set.setType != "WARMUP") {
                    val weight = set.weightKg.coerceAtLeast(0.0)
                    val reps = set.reps.coerceAtLeast(0)
                    val volume = if (supportsLoadRecords) weight * reps else 0.0
                    if (supportsLoadRecords && weight > bestWeight && weight > 0.0) {
                        bestWeight = weight
                        isPr = true
                        addRecord(row, session, RecordType.HEAVIEST_WEIGHT, weight, reps.toDouble())
                    }
                    if (supportsRepRecords && reps > bestReps && reps > 0) {
                        bestReps = reps
                        isPr = true
                        addRecord(row, session, RecordType.MAX_REPS, reps.toDouble(), weight)
                    }
                    if (supportsLoadRecords && volume > bestSetVolume && volume > 0.0) {
                        bestSetVolume = volume
                        isPr = true
                        addRecord(row, session, RecordType.BEST_SET_VOLUME, volume, weight)
                    }
                    if (supportsLoadRecords && weight > 0.0 && reps > 0) {
                        val estimate = FitnessCalculators.estimateOneRepMax(weight, reps)
                        if (estimate > bestOneRepMax) {
                            bestOneRepMax = estimate
                            isPr = true
                            addRecord(row, session, RecordType.ESTIMATED_1RM, estimate, weight)
                        }
                    }
                    sessionVolume += volume
                }
                rebuiltSets.add(set.copy(isPr = isPr))
            }
            if (supportsLoadRecords && sessionVolume > bestSessionVolume && sessionVolume > 0.0) {
                bestSessionVolume = sessionVolume
                addRecord(row, session, RecordType.BEST_SESSION_VOLUME, sessionVolume)
            }
        }

        if (rebuiltSets.isNotEmpty()) historyDao.upsertWorkoutSets(rebuiltSets)
        if (rebuiltRecords.isNotEmpty()) historyDao.upsertPersonalRecords(rebuiltRecords)
        val recordCounts = historyDao.getAllPersonalRecords().groupingBy { it.workoutSessionId }.eachCount()
        historyDao.getAllSessions().forEach { session ->
            val count = recordCounts[session.id] ?: 0
            if (session.prCount != count) historyDao.upsertSession(session.copy(prCount = count))
        }
    }

    suspend fun duplicateSessionToActive(session: WorkoutSessionEntity): String {
        val sessionId = "wk_${UUID.randomUUID().toString().replace("-", "").take(14)}"
        activeDao.clearAllActive()
        activeDao.upsertWorkout(
            ActiveWorkoutEntity(
                sessionId = sessionId,
                routineId = session.routineId,
                title = session.title,
                notes = session.notes,
                startedAtMs = System.currentTimeMillis()
            )
        )
        val exs = historyDao.getExercisesForSession(session.id)
        exs.forEachIndexed { idx, we ->
            val aeId = "ae_${UUID.randomUUID().toString().take(10)}"
            val refEx = exerciseDao.getExerciseById(we.exerciseId)
            activeDao.upsertExercise(
                ActiveExerciseEntity(
                    id = aeId,
                    exerciseId = we.exerciseId,
                    exerciseName = we.exerciseName,
                    equipment = refEx?.equipment ?: "OTHER",
                    trackingType = refEx?.trackingType ?: "WEIGHT_AND_REPS",
                    orderIndex = idx,
                    notes = we.notes,
                    supersetGroupId = we.supersetGroupId
                )
            )
            val sets = historyDao.getSetsForWorkoutExercise(we.id)
            activeDao.upsertSets(
                sets.mapIndexed { sIdx, ws ->
                    ActiveSetEntity(
                        id = "as_${UUID.randomUUID().toString().take(10)}",
                        activeExerciseId = aeId,
                        setOrder = sIdx,
                        setType = ws.setType,
                        weightKg = ws.weightKg,
                        reps = ws.reps,
                        durationSeconds = ws.durationSeconds,
                        distanceMeters = ws.distanceMeters,
                        rpe = ws.rpe,
                        rir = ws.rir,
                        isCompleted = false,
                        notes = ws.notes
                    )
                }
            )
        }
        return sessionId
    }

    // --- Body Tracking ---
    suspend fun addMeasurement(metric: String, value: Double, unit: String, notes: String = "") {
        val entity = BodyMeasurementEntity(
            id = "bm_${UUID.randomUUID().toString().take(10)}",
            metric = metric,
            value = value,
            unit = unit,
            notes = notes.trim(),
            recordedAtMs = System.currentTimeMillis()
        )
        bodyDao.upsertMeasurement(entity)
        cloud.syncMeasurementToCloud(entity.id, entity.metric, entity.value, entity.unit, entity.notes, entity.recordedAtMs)
    }

    suspend fun deleteMeasurement(id: String) = bodyDao.deleteMeasurement(id)

    suspend fun addProgressPhoto(category: String, uriString: String, notes: String = "") {
        bodyDao.upsertPhoto(
            ProgressPhotoEntity(
                id = "ph_${UUID.randomUUID().toString().take(10)}",
                category = category,
                uriString = uriString,
                notes = notes.trim(),
                takenAtMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteProgressPhoto(id: String) = bodyDao.deletePhoto(id)

    // --- Notifications ---
    suspend fun markAllNotificationsRead() = bodyDao.markAllRead()
    suspend fun addLocalNotification(category: String, title: String, message: String) {
        bodyDao.upsertNotification(
            AppNotificationEntity(
                id = "n_${UUID.randomUUID().toString().take(10)}",
                category = category,
                title = title,
                message = message
            )
        )
    }

    // --- Backup Export & Import (JSON) ---
    suspend fun exportBackupJson(
        routines: List<RoutineEntity>,
        routineExercises: List<RoutineExerciseEntity>,
        sessions: List<WorkoutSessionEntity>,
        measurements: List<BodyMeasurementEntity>
    ): String {
        val root = JSONObject()
        root.put("app", "IronLog")
        root.put("version", 1)
        root.put("exportedAtMs", System.currentTimeMillis())

        val routinesArr = JSONArray()
        routines.forEach { r ->
            val obj = JSONObject().apply {
                put("id", r.id)
                put("name", r.name)
                put("notes", r.notes)
                put("scheduledDays", r.scheduledDaysCsv)
                val exArr = JSONArray()
                routineExercises.filter { it.routineId == r.id }.sortedBy { it.orderIndex }.forEach { re ->
                    exArr.put(JSONObject().apply {
                        put("exerciseId", re.exerciseId)
                        put("targetSets", re.targetSets)
                        put("targetReps", re.targetReps)
                        put("targetWeightKg", re.targetWeightKg)
                        put("restSeconds", re.restSeconds)
                        put("supersetGroupId", re.supersetGroupId ?: "")
                    })
                }
                put("exercises", exArr)
            }
            routinesArr.put(obj)
        }
        root.put("routines", routinesArr)

        val measArr = JSONArray()
        measurements.forEach { m ->
            measArr.put(JSONObject().apply {
                put("metric", m.metric)
                put("value", m.value)
                put("unit", m.unit)
                put("notes", m.notes)
                put("recordedAtMs", m.recordedAtMs)
            })
        }
        root.put("measurements", measArr)
        root.put("workoutCount", sessions.size)
        return root.toString(2)
    }

    suspend fun importBackupJson(json: String): Result<Int> = try {
        val root = JSONObject(json)
        var imported = 0
        val routinesArr = root.optJSONArray("routines") ?: JSONArray()
        for (i in 0 until routinesArr.length()) {
            val r = routinesArr.getJSONObject(i)
            val exArr = r.optJSONArray("exercises") ?: JSONArray()
            val list = mutableListOf<RoutineExerciseEntity>()
            for (j in 0 until exArr.length()) {
                val e = exArr.getJSONObject(j)
                list.add(
                    RoutineExerciseEntity(
                        id = "re_${UUID.randomUUID().toString().take(10)}",
                        routineId = "",
                        exerciseId = e.optString("exerciseId"),
                        orderIndex = j,
                        targetSets = e.optInt("targetSets", 3),
                        targetReps = e.optString("targetReps", "8-12"),
                        targetWeightKg = e.optDouble("targetWeightKg", 0.0),
                        restSeconds = e.optInt("restSeconds", 90),
                        supersetGroupId = e.optString("supersetGroupId").ifBlank { null }
                    )
                )
            }
            createOrUpdateRoutine(
                name = r.optString("name", "Imported Routine"),
                notes = r.optString("notes", ""),
                scheduledDaysCsv = r.optString("scheduledDays", ""),
                exercises = list
            )
            imported++
        }
        val measArr = root.optJSONArray("measurements") ?: JSONArray()
        for (i in 0 until measArr.length()) {
            val m = measArr.getJSONObject(i)
            bodyDao.upsertMeasurement(
                BodyMeasurementEntity(
                    id = "bm_${UUID.randomUUID().toString().take(10)}",
                    metric = m.optString("metric", "Body Weight"),
                    value = m.optDouble("value", 0.0),
                    unit = m.optString("unit", "kg"),
                    notes = m.optString("notes", ""),
                    recordedAtMs = m.optLong("recordedAtMs", System.currentTimeMillis())
                )
            )
            imported++
        }
        Result.success(imported)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun clearAllLocalData() {
        db.clearAllTables()
        ensureSeeded()
    }

    private fun encodeRoutineExercises(list: List<RoutineExerciseEntity>): String {
        val arr = JSONArray()
        list.forEach {
            arr.put(JSONObject().apply {
                put("ex", it.exerciseId)
                put("s", it.targetSets)
                put("r", it.targetReps)
                put("w", it.targetWeightKg)
            })
        }
        return arr.toString()
    }
}
