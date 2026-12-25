package com.example.data.remote

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class CloudRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    // --- User Profile ---
    fun observeUserProfile(userId: String): Flow<UserProfileDto?> {
        if (auth.currentUser?.uid != userId) return flowOf(null)
        return db.collection("users").document(userId)
            .snapshots()
            .map { snap -> snap.toObject(UserProfileDto::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                val fsErr = error.findFirestoreError()
                if (fsErr == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(fsErr ?: error, OperationType.GET, "users/$userId")
                }
                throw error
            }
    }

    suspend fun ensureUserProfile(
        displayName: String,
        emailPrefix: String,
        photoUrl: String?
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            val safeName = displayName.trim().ifBlank { "Athlete" }.take(80)
            val safeHandle = emailPrefix.lowercase().replace(Regex("[^a-z0-9_]"), "_").ifBlank { "athlete_${uid.take(4)}" }.take(32)
            if (!snap.exists()) {
                val profileMap = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "displayName" to safeName,
                    "username" to safeHandle,
                    "bio" to "",
                    "profileVisibility" to "PUBLIC",
                    "workoutVisibility" to "PUBLIC",
                    "weightUnit" to "KG",
                    "distanceUnit" to "KM",
                    "barbellWeightKg" to 20.0,
                    "defaultRestSeconds" to 90L,
                    "themeMode" to "DARK",
                    "totalWorkouts" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (!photoUrl.isNullOrBlank()) profileMap["photoUrl"] = photoUrl.take(500)
                docRef.set(profileMap).await()
            }
            // Mirror non-PII public profile card
            syncPublicProfile(uid, safeName, safeHandle, snap.getString("bio") ?: "", photoUrl ?: snap.getString("photoUrl") ?: "", snap.getString("profileVisibility") ?: "PUBLIC", (snap.getLong("totalWorkouts") ?: 0L))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(
        displayName: String,
        username: String,
        bio: String,
        profileVisibility: String,
        workoutVisibility: String,
        weightUnit: String,
        distanceUnit: String,
        barbellWeightKg: Double,
        defaultRestSeconds: Int,
        themeMode: String,
        totalWorkouts: Long
    ): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val cleanName = displayName.trim().ifBlank { "Athlete" }.take(80)
            val cleanUser = username.trim().lowercase().replace(Regex("[^a-z0-9_.]"), "").ifBlank { "athlete" }.take(40)
            val cleanBio = bio.trim().take(280)
            val pVis = if (profileVisibility == "PRIVATE") "PRIVATE" else "PUBLIC"
            val wVis = if (workoutVisibility == "PRIVATE") "PRIVATE" else "PUBLIC"

            db.collection("users").document(uid).update(
                mapOf(
                    "displayName" to cleanName,
                    "username" to cleanUser,
                    "bio" to cleanBio,
                    "profileVisibility" to pVis,
                    "workoutVisibility" to wVis,
                    "weightUnit" to if (weightUnit == "LB") "LB" else "KG",
                    "distanceUnit" to if (distanceUnit == "MI") "MI" else "KM",
                    "barbellWeightKg" to barbellWeightKg.coerceIn(0.0, 100.0),
                    "defaultRestSeconds" to defaultRestSeconds.coerceIn(10, 600).toLong(),
                    "themeMode" to if (themeMode in listOf("DARK", "LIGHT", "SYSTEM")) themeMode else "DARK",
                    "totalWorkouts" to totalWorkouts.coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            syncPublicProfile(uid, cleanName, cleanUser, cleanBio, auth.currentUser?.photoUrl?.toString().orEmpty(), pVis, totalWorkouts)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private suspend fun syncPublicProfile(
        uid: String,
        displayName: String,
        username: String,
        bio: String,
        photoUrl: String,
        visibility: String,
        totalWorkouts: Long
    ) {
        val ref = db.collection("public_profiles").document(uid)
        val snap = ref.get().await()
        val data = mutableMapOf<String, Any>(
            "userId" to uid,
            "displayName" to displayName.take(80),
            "username" to username.take(40),
            "bio" to bio.take(280),
            "visibility" to if (visibility == "PRIVATE") "PRIVATE" else "PUBLIC",
            "totalWorkouts" to totalWorkouts.coerceAtLeast(0L),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (photoUrl.isNotBlank()) data["photoUrl"] = photoUrl.take(500)
        if (snap.exists()) {
            ref.update(data.filterKeys { it != "userId" }).await()
        } else {
            ref.set(data).await()
        }
    }

    // --- Social Feed (Strictly Query-Aligned with Security Rules) ---
    fun observePublicFeed(): Flow<List<SocialPostDto>> {
        if (auth.currentUser == null) return flowOf(emptyList())
        return flow {
        requireUserId()
        emitAll(
            db.collection("social_posts")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(SocialPostDto::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsErr = error.findFirestoreError()
                    if (fsErr == null && error is CancellationException) throw error
                    handleFirestoreError(fsErr ?: error, OperationType.LIST, "social_posts")
                    throw error
                }
        )
        }
    }

    fun observePublicProfiles(): Flow<List<PublicProfileDto>> {
        if (auth.currentUser == null) return flowOf(emptyList())
        return flow {
        requireUserId()
        emitAll(
            db.collection("public_profiles")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(PublicProfileDto::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.totalWorkouts }
                }
                .catch { error ->
                    val fsErr = error.findFirestoreError()
                    if (fsErr == null && error is CancellationException) throw error
                    handleFirestoreError(fsErr ?: error, OperationType.LIST, "public_profiles")
                    throw error
                }
        )
        }
    }

    fun observeFollowing(userId: String): Flow<List<FollowEdgeDto>> {
        if (auth.currentUser?.uid != userId) return flowOf(emptyList())
        return db.collection("users").document(userId).collection("following")
            .snapshots()
            .map { snap ->
                snap.toObjects(FollowEdgeDto::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                val fsErr = error.findFirestoreError()
                if (fsErr == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(fsErr ?: error, OperationType.LIST, "users/$userId/following")
                }
                throw error
            }
    }

    suspend fun toggleFollow(target: PublicProfileDto, currentlyFollowing: Boolean): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            if (target.userId == uid) return Result.success(Unit)
            val docRef = db.collection("users").document(uid).collection("following").document(target.userId)
            path = docRef.path
            if (currentlyFollowing) {
                docRef.delete().await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "targetUserId" to target.userId,
                        "targetUsername" to target.username.take(40).ifBlank { "athlete" },
                        "targetDisplayName" to target.displayName.take(80).ifBlank { "Athlete" },
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun publishSocialPost(
        postType: String,
        title: String,
        summary: String,
        exerciseSummary: String,
        totalVolumeKg: Double,
        durationSeconds: Long,
        totalSets: Int,
        prCount: Int,
        visibility: String,
        authorName: String,
        authorUsername: String
    ): Result<Unit> {
        var path = "social_posts"
        return try {
            val uid = requireUserId()
            val postId = "post_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val docRef = db.collection("social_posts").document(postId)
            path = docRef.path
            val payload = mutableMapOf<String, Any>(
                "authorId" to uid,
                "authorName" to authorName.trim().ifBlank { "Athlete" }.take(80),
                "authorUsername" to authorUsername.trim().ifBlank { "athlete" }.take(40),
                "postType" to if (postType in listOf("WORKOUT", "ROUTINE", "PR", "PROGRESS")) postType else "WORKOUT",
                "title" to title.trim().ifBlank { "Workout Session" }.take(120),
                "summary" to summary.trim().take(1000),
                "exerciseSummary" to exerciseSummary.trim().take(2000),
                "totalVolumeKg" to totalVolumeKg.coerceIn(0.0, 10_000_000.0),
                "durationSeconds" to durationSeconds.coerceIn(0L, 86400L * 7L),
                "totalSets" to totalSets.coerceIn(0, 2000).toLong(),
                "prCount" to prCount.coerceIn(0, 500).toLong(),
                "likesCount" to 0L,
                "commentsCount" to 0L,
                "visibility" to if (visibility == "PRIVATE") "PRIVATE" else "PUBLIC",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            auth.currentUser?.photoUrl?.toString()?.takeIf { it.isNotBlank() }?.let {
                payload["authorPhotoUrl"] = it.take(500)
            }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleLike(postId: String, reaction: String = "FIRE"): Result<Boolean> {
        var path = "social_posts/$postId/likes"
        return try {
            val uid = requireUserId()
            val likeRef = db.collection("social_posts").document(postId).collection("likes").document(uid)
            val postRef = db.collection("social_posts").document(postId)
            path = likeRef.path
            val existing = likeRef.get().await()
            val nowLiked = !existing.exists()
            db.runBatch { batch ->
                if (nowLiked) {
                    batch.set(
                        likeRef,
                        mapOf(
                            "userId" to uid,
                            "reaction" to if (reaction in listOf("FIRE", "MUSCLE", "CLAP", "LIKE")) reaction else "FIRE",
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                    batch.update(
                        postRef,
                        mapOf(
                            "likesCount" to FieldValue.increment(1L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    batch.delete(likeRef)
                    batch.update(
                        postRef,
                        mapOf(
                            "likesCount" to FieldValue.increment(-1L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()
            Result.success(nowLiked)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeComments(postId: String): Flow<List<PostCommentDto>> {
        if (auth.currentUser == null) return flowOf(emptyList())
        return db.collection("social_posts").document(postId).collection("comments")
            .snapshots()
            .map { snap ->
                snap.toObjects(PostCommentDto::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                val fsErr = error.findFirestoreError()
                if (fsErr == null && error is CancellationException) throw error
                handleFirestoreError(fsErr ?: error, OperationType.LIST, "social_posts/$postId/comments")
                throw error
            }
    }

    suspend fun addComment(
        postId: String,
        text: String,
        authorName: String,
        authorUsername: String
    ): Result<Unit> {
        var path = "social_posts/$postId/comments"
        return try {
            val uid = requireUserId()
            val cleanText = text.trim().take(500)
            require(cleanText.isNotEmpty()) { "Comment cannot be empty" }
            val commentId = "c_${UUID.randomUUID().toString().replace("-", "").take(14)}"
            val commentRef = db.collection("social_posts").document(postId).collection("comments").document(commentId)
            val postRef = db.collection("social_posts").document(postId)
            path = commentRef.path
            db.runBatch { batch ->
                batch.set(
                    commentRef,
                    mapOf(
                        "authorId" to uid,
                        "authorName" to authorName.trim().ifBlank { "Athlete" }.take(80),
                        "authorUsername" to authorUsername.trim().ifBlank { "athlete" }.take(40),
                        "text" to cleanText,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    postRef,
                    mapOf(
                        "commentsCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deletePost(postId: String): Result<Unit> {
        val path = "social_posts/$postId"
        return try {
            requireUserId()
            db.collection("social_posts").document(postId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Cloud Sync for Workouts, Routines, Measurements ---
    suspend fun syncWorkoutToCloud(
        workoutId: String,
        title: String,
        notes: String,
        startedAtMs: Long,
        finishedAtMs: Long,
        durationSeconds: Long,
        totalVolumeKg: Double,
        totalSets: Int,
        totalReps: Int,
        prCount: Int,
        visibility: String,
        payloadJson: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeId = workoutId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100)
        val path = "users/$uid/workouts/$safeId"
        return try {
            val docRef = db.collection("users").document(uid).collection("workouts").document(safeId)
            val snap = docRef.get().await()
            val common = mapOf(
                "title" to title.trim().ifBlank { "Workout" }.take(120),
                "notes" to notes.trim().take(2000),
                "startedAtMs" to startedAtMs.coerceAtLeast(0L),
                "finishedAtMs" to finishedAtMs.coerceAtLeast(0L),
                "durationSeconds" to durationSeconds.coerceIn(0L, 86400L * 7L),
                "totalVolumeKg" to totalVolumeKg.coerceIn(0.0, 10_000_000.0),
                "totalSets" to totalSets.coerceIn(0, 2000).toLong(),
                "totalReps" to totalReps.coerceIn(0, 100_000).toLong(),
                "prCount" to prCount.coerceIn(0, 500).toLong(),
                "visibility" to if (visibility == "PRIVATE") "PRIVATE" else "PUBLIC",
                "payloadJson" to payloadJson.take(290_000),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (snap.exists()) {
                docRef.update(common).await()
            } else {
                docRef.set(common + mapOf("userId" to uid, "createdAt" to FieldValue.serverTimestamp())).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun syncRoutineToCloud(
        routineId: String,
        name: String,
        folderName: String,
        notes: String,
        exerciseCount: Int,
        scheduledDays: String,
        payloadJson: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeId = routineId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100)
        val path = "users/$uid/routines/$safeId"
        return try {
            val docRef = db.collection("users").document(uid).collection("routines").document(safeId)
            val snap = docRef.get().await()
            val common = mapOf(
                "name" to name.trim().ifBlank { "Routine" }.take(100),
                "folderName" to folderName.take(60),
                "notes" to notes.take(1000),
                "exerciseCount" to exerciseCount.coerceIn(0, 100).toLong(),
                "scheduledDays" to scheduledDays.take(100),
                "payloadJson" to payloadJson.take(190_000),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (snap.exists()) {
                docRef.update(common).await()
            } else {
                docRef.set(common + mapOf("userId" to uid, "createdAt" to FieldValue.serverTimestamp())).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun syncMeasurementToCloud(
        measurementId: String,
        metric: String,
        value: Double,
        unit: String,
        notes: String,
        recordedAtMs: Long
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeId = measurementId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100)
        val path = "users/$uid/measurements/$safeId"
        return try {
            val docRef = db.collection("users").document(uid).collection("measurements").document(safeId)
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "metric" to metric.take(60),
                        "value" to value.coerceIn(0.0, 2000.0),
                        "unit" to unit.take(20),
                        "notes" to notes.take(500),
                        "recordedAtMs" to recordedAtMs.coerceAtLeast(0L)
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "metric" to metric.take(60),
                        "value" to value.coerceIn(0.0, 2000.0),
                        "unit" to unit.take(20),
                        "notes" to notes.take(500),
                        "recordedAtMs" to recordedAtMs.coerceAtLeast(0L),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private fun Throwable.findFirestoreError(): FirebaseFirestoreException? =
        generateSequence(this) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
}
