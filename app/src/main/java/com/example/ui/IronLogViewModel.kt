package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CompletedWorkoutSummary
import com.example.data.IronLogRepository
import com.example.data.local.*
import com.example.data.remote.*
import com.example.domain.*
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class MainTab(val label: String) {
    HOME("Home"),
    WORKOUT("Workout"),
    EXERCISES("Exercises"),
    PROGRESS("Progress"),
    SOCIAL("Social")
}

sealed class ModalRoute {
    data object ActiveWorkout : ModalRoute()
    data class ExerciseDetail(val exerciseId: String) : ModalRoute()
    data class CreateCustomExercise(val editingId: String? = null) : ModalRoute()
    data class RoutineEditor(val routineId: String? = null, val initialExerciseIds: List<String> = emptyList()) : ModalRoute()
    data object Calculators : ModalRoute()
    data object Programs : ModalRoute()
    data object Settings : ModalRoute()
    data object Notifications : ModalRoute()
    data class SessionDetail(val sessionId: String) : ModalRoute()
    data class WorkoutComplete(val summary: CompletedWorkoutSummary) : ModalRoute()
    data class PostComments(val post: SocialPostDto) : ModalRoute()
}

data class ExerciseFilterState(
    val query: String = "",
    val categoryTab: ExerciseCategoryTab = ExerciseCategoryTab.ALL,
    val selectedMuscles: Set<MuscleGroup> = emptySet(),
    val muscleRoleFilter: String = "BOTH", // BOTH, PRIMARY, SECONDARY
    val filterMode: MuscleFilterMode = MuscleFilterMode.OR,
    val selectedEquipment: Set<Equipment> = emptySet(),
    val selectionMode: Boolean = false,
    val selectedExerciseOrder: List<String> = emptyList(),
    val selectionPurpose: String = "GENERAL" // GENERAL, ACTIVE_WORKOUT, ROUTINE_EDITOR
)

class IronLogViewModel(
    private val repo: IronLogRepository,
    private val cloud: CloudRepository,
    private val prefsStore: UserPreferencesStore,
    val currentUserId: String,
    private val userDisplayName: String,
    private val userEmail: String,
    private val userPhotoUrl: String?
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(MainTab.HOME)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _modalStack = MutableStateFlow<List<ModalRoute>>(emptyList())
    val modalStack: StateFlow<List<ModalRoute>> = _modalStack.asStateFlow()

    private val _filterState = MutableStateFlow(ExerciseFilterState())
    val filterState: StateFlow<ExerciseFilterState> = _filterState.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _livePrAlert = MutableStateFlow<Pair<String, String>?>(null)
    val livePrAlert: StateFlow<Pair<String, String>?> = _livePrAlert.asStateFlow()

    private val _socialError = MutableStateFlow<String?>(null)
    val socialError: StateFlow<String?> = _socialError.asStateFlow()

    private val _backupExportJson = MutableStateFlow<String?>(null)
    val backupExportJson: StateFlow<String?> = _backupExportJson.asStateFlow()

    // Core reactive streams
    val prefs: StateFlow<AppPreferences> = prefsStore.prefsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppPreferences())

    val exercises: StateFlow<List<ExerciseEntity>> = repo.allExercises
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val searchHistory: StateFlow<List<SearchHistoryEntity>> = repo.searchHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val folders: StateFlow<List<RoutineFolderEntity>> = repo.folders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val routines: StateFlow<List<RoutineEntity>> = repo.routines
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val routineExercises: StateFlow<List<RoutineExerciseEntity>> = repo.routineExercises
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activeWorkout: StateFlow<ActiveWorkoutEntity?> = repo.activeWorkout
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val activeExercises: StateFlow<List<ActiveExerciseEntity>> = repo.activeExercises
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activeSets: StateFlow<List<ActiveSetEntity>> = repo.activeSets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val sessions: StateFlow<List<WorkoutSessionEntity>> = repo.workoutSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val workoutExercises: StateFlow<List<WorkoutExerciseEntity>> = repo.workoutExercises
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val workoutSets: StateFlow<List<WorkoutSetEntity>> = repo.workoutSets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val personalRecords: StateFlow<List<PersonalRecordEntity>> = repo.personalRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val measurements: StateFlow<List<BodyMeasurementEntity>> = repo.measurements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val photos: StateFlow<List<ProgressPhotoEntity>> = repo.photos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val notifications: StateFlow<List<AppNotificationEntity>> = repo.notifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    // Cloud Streams with two-tier Flow unwrapping
    val userProfile: StateFlow<UserProfileDto?> = cloud.observeUserProfile(currentUserId)
        .catch { err ->
            val fs = err.findFsError()
            if (fs == null && err is CancellationException) throw err
            Log.w("IronLogVM", "Profile stream error", fs ?: err)
            emit(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val socialFeed: StateFlow<List<SocialPostDto>> = cloud.observePublicFeed()
        .onEach { _socialError.value = null }
        .catch { err ->
            val fs = err.findFsError()
            if (fs == null && err is CancellationException) throw err
            _socialError.value = (fs ?: err).localizedMessage ?: "Unable to load social feed"
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val publicProfiles: StateFlow<List<PublicProfileDto>> = cloud.observePublicProfiles()
        .catch { err ->
            val fs = err.findFsError()
            if (fs == null && err is CancellationException) throw err
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val following: StateFlow<List<FollowEdgeDto>> = cloud.observeFollowing(currentUserId)
        .catch { err ->
            val fs = err.findFsError()
            if (fs == null && err is CancellationException) throw err
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    // Filtered Exercise List supporting accurate OR / AND multi-muscle & equipment filtering
    val filteredExercises: StateFlow<List<ExerciseEntity>> = combine(exercises, _filterState) { list, f ->
        list.filter { ex ->
            val tabOk = when (f.categoryTab) {
                ExerciseCategoryTab.ALL -> true
                ExerciseCategoryTab.FAVORITES -> ex.isFavorite
                ExerciseCategoryTab.RECENT -> ex.lastUsedAtMs > 0L
                ExerciseCategoryTab.CUSTOM -> ex.isCustom
                ExerciseCategoryTab.POPULAR -> ex.isPopular
            }
            if (!tabOk) return@filter false

            val queryOk = if (f.query.isBlank()) true else {
                val q = f.query.trim().lowercase()
                ex.name.lowercase().contains(q) ||
                    ex.equipment.lowercase().contains(q) ||
                    ex.primaryMuscles.any { MuscleGroup.fromNameSafe(it)?.displayName?.lowercase()?.contains(q) == true } ||
                    ex.secondaryMuscles.any { MuscleGroup.fromNameSafe(it)?.displayName?.lowercase()?.contains(q) == true }
            }
            if (!queryOk) return@filter false

            val equipOk = if (f.selectedEquipment.isEmpty()) true else {
                Equipment.fromNameSafe(ex.equipment) in f.selectedEquipment
            }
            if (!equipOk) return@filter false

            val muscleOk = if (f.selectedMuscles.isEmpty()) true else {
                val targetNames = f.selectedMuscles.map { it.name }.toSet()
                val exMuscles = when (f.muscleRoleFilter) {
                    "PRIMARY" -> ex.primaryMuscles.toSet()
                    "SECONDARY" -> ex.secondaryMuscles.toSet()
                    else -> ex.allMuscles
                }
                when (f.filterMode) {
                    MuscleFilterMode.OR -> targetNames.any { it in exMuscles }
                    MuscleFilterMode.AND -> targetNames.all { it in exMuscles }
                }
            }
            muscleOk
        }.let { filtered ->
            if (f.categoryTab == ExerciseCategoryTab.RECENT) filtered.sortedByDescending { it.lastUsedAtMs }
            else filtered.sortedBy { it.name }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
        }
        viewModelScope.launch {
            val emailPrefix = userEmail.substringBefore("@").ifBlank { "athlete" }
            cloud.ensureUserProfile(userDisplayName.ifBlank { "Athlete" }, emailPrefix, userPhotoUrl)
        }
    }

    // --- Navigation ---
    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
    }

    fun pushModal(route: ModalRoute) {
        _modalStack.value = _modalStack.value + route
    }

    fun popModal() {
        val cur = _modalStack.value
        if (cur.isNotEmpty()) _modalStack.value = cur.dropLast(1)
    }

    fun clearModals() {
        _modalStack.value = emptyList()
    }

    fun clearStatusMessage() { _statusMessage.value = null }
    fun clearLivePrAlert() { _livePrAlert.value = null }
    fun clearBackupExport() { _backupExportJson.value = null }

    // --- Exercise Filtering & Multi-Selection ---
    fun updateSearchQuery(query: String) {
        _filterState.update { it.copy(query = query) }
    }

    fun commitSearchHistory(query: String) {
        viewModelScope.launch { repo.saveSearchQuery(query) }
    }

    fun clearSearchHistory() {
        viewModelScope.launch { repo.clearSearchHistory() }
    }

    fun setExerciseTab(tab: ExerciseCategoryTab) {
        _filterState.update { it.copy(categoryTab = tab) }
    }

    fun toggleMuscleFilter(muscle: MuscleGroup) {
        _filterState.update { state ->
            val next = state.selectedMuscles.toMutableSet()
            if (muscle in next) next.remove(muscle) else next.add(muscle)
            state.copy(selectedMuscles = next)
        }
    }

    fun setMuscleRoleFilter(role: String) {
        _filterState.update { it.copy(muscleRoleFilter = role) }
    }

    fun setMuscleFilterMode(mode: MuscleFilterMode) {
        _filterState.update { it.copy(filterMode = mode) }
    }

    fun toggleEquipmentFilter(equip: Equipment) {
        _filterState.update { state ->
            val next = state.selectedEquipment.toMutableSet()
            if (equip in next) next.remove(equip) else next.add(equip)
            state.copy(selectedEquipment = next)
        }
    }

    fun clearAllFilters() {
        _filterState.update {
            it.copy(
                query = "",
                selectedMuscles = emptySet(),
                muscleRoleFilter = "BOTH",
                selectedEquipment = emptySet()
            )
        }
    }

    fun startSelectionMode(purpose: String = "GENERAL", initialId: String? = null) {
        _filterState.update { state ->
            val list = if (initialId != null && initialId !in state.selectedExerciseOrder) {
                state.selectedExerciseOrder + initialId
            } else state.selectedExerciseOrder
            state.copy(selectionMode = true, selectionPurpose = purpose, selectedExerciseOrder = list)
        }
    }

    fun toggleExerciseSelection(exerciseId: String) {
        _filterState.update { state ->
            val list = state.selectedExerciseOrder.toMutableList()
            if (exerciseId in list) list.remove(exerciseId) else list.add(exerciseId)
            state.copy(
                selectionMode = list.isNotEmpty() || state.selectionMode,
                selectedExerciseOrder = list
            )
        }
    }

    fun reorderSelectedExercise(exerciseId: String, direction: Int) {
        _filterState.update { state ->
            val list = state.selectedExerciseOrder.toMutableList()
            val idx = list.indexOf(exerciseId)
            val target = idx + direction
            if (idx >= 0 && target in list.indices) {
                val item = list.removeAt(idx)
                list.add(target, item)
            }
            state.copy(selectedExerciseOrder = list)
        }
    }

    fun clearSelection() {
        _filterState.update { it.copy(selectedExerciseOrder = emptyList(), selectionMode = false, selectionPurpose = "GENERAL") }
    }

    fun addSelectedToActiveWorkout() {
        val ids = _filterState.value.selectedExerciseOrder
        if (ids.isEmpty()) return
        viewModelScope.launch {
            repo.addExercisesToActiveWorkout(ids, prefs.value.defaultRestSeconds)
            clearSelection()
            _statusMessage.value = "Added ${ids.size} exercise(s) to workout"
            pushModal(ModalRoute.ActiveWorkout)
        }
    }

    fun addSelectedToNewRoutine() {
        val ids = _filterState.value.selectedExerciseOrder
        if (ids.isEmpty()) return
        clearSelection()
        pushModal(ModalRoute.RoutineEditor(routineId = null, initialExerciseIds = ids))
    }

    fun addSelectedToExistingRoutine(routineId: String) {
        val ids = _filterState.value.selectedExerciseOrder
        if (ids.isEmpty()) return
        viewModelScope.launch {
            repo.addExercisesToRoutine(routineId, ids, prefs.value.defaultRestSeconds)
            clearSelection()
            _statusMessage.value = "Added ${ids.size} exercise(s) to routine"
        }
    }

    fun toggleFavorite(id: String, current: Boolean) {
        viewModelScope.launch { repo.toggleFavorite(id, current) }
    }

    fun savePinnedNote(id: String, note: String) {
        viewModelScope.launch {
            repo.saveExercisePinnedNote(id, note)
            _statusMessage.value = "Note saved"
        }
    }

    fun saveCustomExercise(exercise: ExerciseEntity) {
        viewModelScope.launch {
            repo.saveCustomExercise(exercise)
            _statusMessage.value = "Saved ${exercise.name}"
            popModal()
        }
    }

    fun duplicateExercise(exercise: ExerciseEntity) {
        viewModelScope.launch {
            val copy = repo.duplicateExercise(exercise)
            _statusMessage.value = "Duplicated as ${copy.name}"
        }
    }

    fun deleteCustomExercise(id: String) {
        viewModelScope.launch {
            repo.deleteCustomExercise(id)
            _statusMessage.value = "Custom exercise deleted"
            popModal()
        }
    }

    // --- Routines & Folders ---
    fun createFolder(name: String) {
        viewModelScope.launch {
            repo.createFolder(name)
            _statusMessage.value = "Folder created"
        }
    }

    fun renameFolder(folder: RoutineFolderEntity, newName: String) {
        viewModelScope.launch { repo.renameFolder(folder, newName) }
    }

    fun deleteFolder(folderId: String) {
        viewModelScope.launch {
            repo.deleteFolder(folderId)
            _statusMessage.value = "Folder removed"
        }
    }

    fun saveRoutine(
        existingId: String?,
        name: String,
        folderId: String?,
        notes: String,
        scheduledDaysCsv: String,
        exercises: List<RoutineExerciseEntity>
    ) {
        viewModelScope.launch {
            repo.createOrUpdateRoutine(existingId, name, folderId, notes, scheduledDaysCsv, exercises)
            _statusMessage.value = "Routine saved"
            popModal()
        }
    }

    fun moveRoutineToFolder(routineId: String, folderId: String?) {
        viewModelScope.launch {
            repo.moveRoutineToFolder(routineId, folderId)
            _statusMessage.value = "Routine moved"
        }
    }

    fun duplicateRoutine(routine: RoutineEntity) {
        viewModelScope.launch {
            repo.duplicateRoutine(routine)
            _statusMessage.value = "Routine duplicated"
        }
    }

    fun deleteRoutine(routineId: String) {
        viewModelScope.launch {
            repo.deleteRoutine(routineId)
            _statusMessage.value = "Routine deleted"
        }
    }

    fun installProgram(program: TrainingProgramTemplate) {
        viewModelScope.launch {
            val count = repo.installProgramTemplate(program)
            _statusMessage.value = "Added $count routines from ${program.name}"
        }
    }

    fun createRoutineFromSession(session: WorkoutSessionEntity) {
        viewModelScope.launch {
            repo.createRoutineFromSession(session)
            _statusMessage.value = "Routine created from workout"
        }
    }

    // --- Active Workout ---
    fun startEmptyWorkout() {
        viewModelScope.launch {
            repo.startEmptyWorkout("Workout")
            pushModal(ModalRoute.ActiveWorkout)
        }
    }

    fun startRoutineWorkout(routine: RoutineEntity) {
        viewModelScope.launch {
            repo.startWorkoutFromRoutine(routine, prefs.value.defaultRestSeconds)
            pushModal(ModalRoute.ActiveWorkout)
        }
    }

    fun resumeActiveWorkout() {
        if (activeWorkout.value != null) {
            pushModal(ModalRoute.ActiveWorkout)
        }
    }

    fun updateActiveMeta(title: String? = null, notes: String? = null, isPaused: Boolean? = null) {
        viewModelScope.launch { repo.updateActiveWorkoutMeta(title, notes, isPaused) }
    }

    fun addSet(activeExercise: ActiveExerciseEntity) {
        viewModelScope.launch { repo.addSetToActiveExercise(activeExercise.id, activeExercise.restSeconds) }
    }

    fun duplicateSet(set: ActiveSetEntity) {
        viewModelScope.launch { repo.duplicateActiveSet(set) }
    }

    fun updateSet(set: ActiveSetEntity) {
        viewModelScope.launch { repo.updateActiveSet(set) }
    }

    fun toggleSetComplete(exercise: ActiveExerciseEntity, set: ActiveSetEntity) {
        viewModelScope.launch {
            val nowDone = !set.isCompleted
            var isPr = false
            if (nowDone && set.setType != "WARMUP" && set.reps > 0) {
                isPr = repo.checkLivePr(exercise.exerciseId, set.weightKg, set.reps, exercise.trackingType)
                if (isPr) {
                    val label = if (TrackingType.fromNameSafe(exercise.trackingType) == TrackingType.WEIGHT_AND_REPS) {
                        "${FitnessCalculators.formatWeight(set.weightKg, prefs.value.weightUnit)} × ${set.reps}"
                    } else {
                        "${set.reps} reps"
                    }
                    _livePrAlert.value = exercise.exerciseName to label
                }
            }
            val updatedSet = set.copy(isCompleted = nowDone, isPr = isPr)
            repo.updateActiveSet(updatedSet)
            if (nowDone && prefs.value.autoStartRestTimer && set.restSeconds > 0) {
                val groupId = exercise.supersetGroupId
                if (groupId?.startsWith("CIR") == true) {
                    val members = activeExercises.value.filter { it.supersetGroupId == groupId }
                    if (members.size >= 2) {
                        val currentSets = activeSets.value
                        val projectedSets = currentSets.map { if (it.id == updatedSet.id) updatedSet else it }
                        fun snapshot(member: ActiveExerciseEntity, sets: List<ActiveSetEntity>) =
                            CircuitMemberRoundState(
                                exerciseId = member.id,
                                exerciseName = member.exerciseName,
                                workingSetCount = sets.count {
                                    it.activeExerciseId == member.id && it.setType != "WARMUP"
                                },
                                completedWorkingSetCount = sets.count {
                                    it.activeExerciseId == member.id && it.setType != "WARMUP" && it.isCompleted
                                }
                            )
                        val before = members.map { snapshot(it, currentSets) }
                        val after = members.map { snapshot(it, projectedSets) }
                        if (CircuitProgressCalculator.didCompleteRound(before, after)) {
                            val roundNumber = CircuitProgressCalculator.calculate(after)?.roundsCompleted ?: 0
                            repo.startRestTimer(set.restSeconds, "Circuit ${groupId.removePrefix("CIR")} • Round $roundNumber")
                        }
                    } else {
                        repo.startRestTimer(set.restSeconds, exercise.exerciseName)
                    }
                } else {
                    repo.startRestTimer(set.restSeconds, exercise.exerciseName)
                }
            }
        }
    }

    fun deleteSet(setId: String) {
        viewModelScope.launch { repo.deleteActiveSet(setId) }
    }

    fun deleteActiveExercise(id: String) {
        viewModelScope.launch { repo.deleteActiveExercise(id) }
    }

    fun updateActiveExercise(exercise: ActiveExerciseEntity) {
        viewModelScope.launch { repo.updateActiveExercise(exercise) }
    }

    fun substituteActiveExercise(activeExerciseId: String, replacement: ExerciseEntity) {
        viewModelScope.launch {
            repo.substituteActiveExercise(activeExerciseId, replacement)
            _statusMessage.value = "Exercise replaced with ${replacement.name}; previous set entries were reset safely"
        }
    }

    fun moveActiveExercise(id: String, dir: Int) {
        viewModelScope.launch { repo.moveActiveExercise(id, dir) }
    }

    fun startManualRestTimer(seconds: Int, exerciseName: String = "Next Set") {
        viewModelScope.launch { repo.startRestTimer(seconds, exerciseName) }
    }

    fun adjustRestTimer(deltaSeconds: Int) {
        viewModelScope.launch { repo.adjustRestTimer(deltaSeconds) }
    }

    fun clearRestTimer() {
        viewModelScope.launch { repo.clearRestTimer() }
    }

    fun discardWorkout() {
        viewModelScope.launch {
            repo.discardActiveWorkout()
            popModal()
            _statusMessage.value = "Workout discarded"
        }
    }

    fun finishWorkout() {
        viewModelScope.launch {
            val summary = repo.finishActiveWorkout(prefs.value.defaultWorkoutVisibility)
            if (summary != null) {
                popModal()
                pushModal(ModalRoute.WorkoutComplete(summary))
            }
        }
    }

    // --- History ---
    fun updateSession(session: WorkoutSessionEntity, title: String, notes: String) {
        viewModelScope.launch {
            repo.updateSessionTitleAndNotes(session, title, notes)
            _statusMessage.value = "Workout updated"
        }
    }

    fun deleteSession(sessionId: String) {
        viewModelScope.launch {
            repo.deleteSession(sessionId)
            popModal()
            _statusMessage.value = "Workout deleted"
        }
    }

    fun updateHistorySet(set: WorkoutSetEntity) {
        viewModelScope.launch {
            repo.updateHistorySet(set)
            _statusMessage.value = "Set updated and workout stats recalculated"
        }
    }

    fun deleteHistorySet(set: WorkoutSetEntity) {
        viewModelScope.launch {
            repo.deleteHistorySet(set.id, set.workoutExerciseId)
            _statusMessage.value = "Set deleted and workout stats recalculated"
        }
    }

    fun duplicateSessionToWorkout(session: WorkoutSessionEntity) {
        viewModelScope.launch {
            repo.duplicateSessionToActive(session)
            clearModals()
            pushModal(ModalRoute.ActiveWorkout)
        }
    }

    // --- Body Tracking ---
    fun logMeasurement(metric: String, value: Double, unit: String, notes: String = "") {
        viewModelScope.launch {
            repo.addMeasurement(metric, value, unit, notes)
            _statusMessage.value = "$metric logged"
        }
    }

    fun deleteMeasurement(id: String) {
        viewModelScope.launch { repo.deleteMeasurement(id) }
    }

    fun addProgressPhoto(category: PhotoCategory, uriString: String, notes: String = "") {
        viewModelScope.launch {
            repo.addProgressPhoto(category.name, uriString, notes)
            _statusMessage.value = "Progress photo saved"
        }
    }

    fun deleteProgressPhoto(id: String) {
        viewModelScope.launch { repo.deleteProgressPhoto(id) }
    }

    // --- Social ---
    fun shareWorkoutPost(summary: CompletedWorkoutSummary, caption: String, visibility: String) {
        viewModelScope.launch {
            val prof = userProfile.value
            val result = cloud.publishSocialPost(
                postType = if (summary.newPrs.isNotEmpty()) "PR" else "WORKOUT",
                title = summary.title,
                summary = caption,
                exerciseSummary = summary.exerciseNamesSummary,
                totalVolumeKg = summary.totalVolumeKg,
                durationSeconds = summary.durationSeconds,
                totalSets = summary.totalSets,
                prCount = summary.newPrs.size,
                visibility = visibility,
                authorName = prof?.displayName ?: userDisplayName.ifBlank { "Athlete" },
                authorUsername = prof?.username ?: userEmail.substringBefore("@").ifBlank { "athlete" }
            )
            _statusMessage.value = if (result.isSuccess) "Shared to community feed!" else "Could not share: ${result.exceptionOrNull()?.localizedMessage}"
        }
    }

    fun shareQuickPost(postType: String, title: String, summary: String, visibility: String) {
        viewModelScope.launch {
            val prof = userProfile.value
            val result = cloud.publishSocialPost(
                postType = postType,
                title = title,
                summary = summary,
                exerciseSummary = "",
                totalVolumeKg = 0.0,
                durationSeconds = 0L,
                totalSets = 0,
                prCount = 0,
                visibility = visibility,
                authorName = prof?.displayName ?: userDisplayName.ifBlank { "Athlete" },
                authorUsername = prof?.username ?: userEmail.substringBefore("@").ifBlank { "athlete" }
            )
            _statusMessage.value = if (result.isSuccess) "Posted!" else "Failed to post: ${result.exceptionOrNull()?.localizedMessage}"
        }
    }

    fun togglePostLike(postId: String, reaction: String = "FIRE") {
        viewModelScope.launch {
            val res = cloud.toggleLike(postId, reaction)
            if (res.isFailure) _statusMessage.value = "Could not update reaction"
        }
    }

    fun observeComments(postId: String): Flow<List<PostCommentDto>> = cloud.observeComments(postId)
        .catch { err ->
            val fs = err.findFsError()
            if (fs == null && err is CancellationException) throw err
            emit(emptyList())
        }

    fun addComment(postId: String, text: String) {
        viewModelScope.launch {
            val prof = userProfile.value
            val res = cloud.addComment(
                postId = postId,
                text = text,
                authorName = prof?.displayName ?: userDisplayName.ifBlank { "Athlete" },
                authorUsername = prof?.username ?: userEmail.substringBefore("@").ifBlank { "athlete" }
            )
            if (res.isFailure) _statusMessage.value = "Could not post comment"
        }
    }

    fun deleteSocialPost(postId: String) {
        viewModelScope.launch {
            val res = cloud.deletePost(postId)
            _statusMessage.value = if (res.isSuccess) "Post deleted" else "Delete failed"
        }
    }

    fun toggleFollow(target: PublicProfileDto, isFollowing: Boolean) {
        viewModelScope.launch {
            val res = cloud.toggleFollow(target, isFollowing)
            _statusMessage.value = if (res.isSuccess) {
                if (isFollowing) "Unfollowed ${target.displayName}" else "Following ${target.displayName}"
            } else "Action failed"
        }
    }

    // --- Profile, Preferences & Backup ---
    fun updateProfile(displayName: String, username: String, bio: String) {
        viewModelScope.launch {
            val p = prefs.value
            val res = cloud.updateUserProfile(
                displayName = displayName,
                username = username,
                bio = bio,
                profileVisibility = p.profileVisibility,
                workoutVisibility = p.defaultWorkoutVisibility,
                weightUnit = p.weightUnit.name,
                distanceUnit = p.distanceUnit.name,
                barbellWeightKg = p.barbellWeightKg,
                defaultRestSeconds = p.defaultRestSeconds,
                themeMode = p.themeMode.name,
                totalWorkouts = sessions.value.size.toLong()
            )
            _statusMessage.value = if (res.isSuccess) "Profile updated" else "Failed to update profile"
        }
    }

    fun setWeightUnit(u: WeightUnit) { viewModelScope.launch { prefsStore.updateWeightUnit(u) } }
    fun setDistanceUnit(u: DistanceUnit) { viewModelScope.launch { prefsStore.updateDistanceUnit(u) } }
    fun setBarbellWeight(kg: Double) { viewModelScope.launch { prefsStore.updateBarbellWeight(kg) } }
    fun setDefaultRest(sec: Int) { viewModelScope.launch { prefsStore.updateDefaultRest(sec) } }
    fun setThemeMode(mode: ThemeMode) { viewModelScope.launch { prefsStore.updateThemeMode(mode) } }
    fun setAutoStartRest(enabled: Boolean) { viewModelScope.launch { prefsStore.updateAutoStartRest(enabled) } }
    fun setRestAlerts(enabled: Boolean) { viewModelScope.launch { prefsStore.updateRestAlerts(enabled) } }
    fun setReminders(enabled: Boolean, h: Int = 18, m: Int = 0) {
        viewModelScope.launch {
            prefsStore.updateReminders(enabled, h, m)
            if (enabled) repo.addLocalNotification("REMINDER", "Workout Reminder Active", "Daily training reminder set for %02d:%02d".format(h, m))
        }
    }
    fun setPrivacy(profileVis: String, workoutVis: String) {
        viewModelScope.launch {
            prefsStore.updatePrivacy(profileVis, workoutVis)
            val prof = userProfile.value ?: return@launch
            val p = prefs.value
            cloud.updateUserProfile(
                prof.displayName, prof.username, prof.bio,
                profileVis, workoutVis,
                p.weightUnit.name, p.distanceUnit.name,
                p.barbellWeightKg, p.defaultRestSeconds, p.themeMode.name,
                sessions.value.size.toLong()
            )
        }
    }
    fun setHomeWidgets(quick: Boolean, cal: Boolean, streak: Boolean) {
        viewModelScope.launch { prefsStore.updateHomeWidgets(quick, cal, streak) }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch { repo.markAllNotificationsRead() }
    }

    fun exportBackup() {
        viewModelScope.launch {
            val json = repo.exportBackupJson(
                routines = routines.value,
                routineExercises = routineExercises.value,
                sessions = sessions.value,
                workoutExercises = workoutExercises.value,
                workoutSets = workoutSets.value,
                personalRecords = personalRecords.value,
                measurements = measurements.value,
                folders = folders.value,
                customExercises = exercises.value.filter { it.isCustom },
                photos = photos.value,
                activeWorkout = activeWorkout.value,
                activeExercises = activeExercises.value,
                activeSets = activeSets.value
            )
            _backupExportJson.value = json
        }
    }

    fun importBackup(json: String) {
        viewModelScope.launch {
            val res = repo.importBackupJson(json)
            _statusMessage.value = if (res.isSuccess) "Imported ${res.getOrDefault(0)} record(s)" else "Invalid backup JSON"
        }
    }

    fun clearAllLocalData() {
        viewModelScope.launch {
            repo.clearAllLocalData()
            _statusMessage.value = "Local data reset"
        }
    }

    private fun Throwable.findFsError(): FirebaseFirestoreException? =
        generateSequence(this) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
}
