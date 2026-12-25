package com.example.ui

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.R

object NotificationHelper {
    private const val CHANNEL_REST = "ironlog_rest_timer"
    private const val CHANNEL_WORKOUT = "ironlog_workouts"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val restChannel = NotificationChannel(
                CHANNEL_REST,
                "Rest Timer Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts when your rest timer between sets finishes."
                enableVibration(true)
            }
            val workoutChannel = NotificationChannel(
                CHANNEL_WORKOUT,
                "Workout & PR Updates",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Personal records, workout summaries, and training reminders."
            }
            nm.createNotificationChannel(restChannel)
            nm.createNotificationChannel(workoutChannel)
        }
    }

    fun hasPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else true
    }

    fun notifyRestComplete(context: Context, exerciseName: String) {
        if (!hasPermission(context)) return
        ensureChannels(context)
        val n = NotificationCompat.Builder(context, CHANNEL_REST)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Rest Complete")
            .setContentText("Ready for your next set of $exerciseName")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(1001, n)
        } catch (_: SecurityException) {}
    }

    fun notifyPrAchieved(context: Context, exerciseName: String, detail: String) {
        if (!hasPermission(context)) return
        ensureChannels(context)
        val n = NotificationCompat.Builder(context, CHANNEL_WORKOUT)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("New Personal Record!")
            .setContentText("$exerciseName — $detail")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify((System.currentTimeMillis() % 10000).toInt(), n)
        } catch (_: SecurityException) {}
    }
}
