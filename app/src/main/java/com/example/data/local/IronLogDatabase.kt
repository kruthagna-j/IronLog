package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ExerciseEntity::class,
        RoutineFolderEntity::class,
        RoutineEntity::class,
        RoutineExerciseEntity::class,
        ActiveWorkoutEntity::class,
        ActiveExerciseEntity::class,
        ActiveSetEntity::class,
        WorkoutSessionEntity::class,
        WorkoutExerciseEntity::class,
        WorkoutSetEntity::class,
        PersonalRecordEntity::class,
        BodyMeasurementEntity::class,
        ProgressPhotoEntity::class,
        SearchHistoryEntity::class,
        AppNotificationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class IronLogDatabase : RoomDatabase() {
    abstract fun exerciseDao(): ExerciseDao
    abstract fun routineDao(): RoutineDao
    abstract fun activeWorkoutDao(): ActiveWorkoutDao
    abstract fun historyDao(): HistoryDao
    abstract fun bodyAndNotifDao(): BodyAndNotifDao

    companion object {
        @Volatile
        private var INSTANCE: IronLogDatabase? = null

        fun getInstance(context: Context): IronLogDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    IronLogDatabase::class.java,
                    "ironlog_local.db"
                )
                    // Never delete a user's training history automatically on schema changes.
                    // Add an explicit Room Migration before incrementing the database version.
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
