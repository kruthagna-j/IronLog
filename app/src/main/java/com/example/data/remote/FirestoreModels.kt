package com.example.data.remote

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfileDto(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Athlete",
    val username: String = "athlete",
    val bio: String = "",
    val photoUrl: String = "",
    val profileVisibility: String = "PUBLIC",
    val workoutVisibility: String = "PUBLIC",
    val weightUnit: String = "KG",
    val distanceUnit: String = "KM",
    val barbellWeightKg: Double = 20.0,
    val defaultRestSeconds: Long = 90L,
    val themeMode: String = "DARK",
    val totalWorkouts: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PublicProfileDto(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Athlete",
    val username: String = "athlete",
    val bio: String = "",
    val photoUrl: String = "",
    val visibility: String = "PUBLIC",
    val totalWorkouts: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SocialPostDto(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "Athlete",
    val authorUsername: String = "athlete",
    val authorPhotoUrl: String = "",
    val postType: String = "WORKOUT",
    val title: String = "",
    val summary: String = "",
    val exerciseSummary: String = "",
    val totalVolumeKg: Double = 0.0,
    val durationSeconds: Long = 0L,
    val totalSets: Long = 0L,
    val prCount: Long = 0L,
    val likesCount: Long = 0L,
    val commentsCount: Long = 0L,
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PostCommentDto(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorUsername: String = "",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FollowEdgeDto(
    @DocumentId val id: String = "",
    val userId: String = "",
    val targetUserId: String = "",
    val targetUsername: String = "",
    val targetDisplayName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserWorkoutDto(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val notes: String = "",
    val startedAtMs: Long = 0L,
    val finishedAtMs: Long = 0L,
    val durationSeconds: Long = 0L,
    val totalVolumeKg: Double = 0.0,
    val totalSets: Long = 0L,
    val totalReps: Long = 0L,
    val prCount: Long = 0L,
    val visibility: String = "PUBLIC",
    val payloadJson: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserRoutineDto(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val folderName: String = "",
    val notes: String = "",
    val exerciseCount: Long = 0L,
    val scheduledDays: String = "",
    val payloadJson: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BodyMeasurementDto(
    @DocumentId val id: String = "",
    val userId: String = "",
    val metric: String = "",
    val value: Double = 0.0,
    val unit: String = "",
    val notes: String = "",
    val recordedAtMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)
