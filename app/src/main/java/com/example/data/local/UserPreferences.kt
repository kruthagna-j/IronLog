package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.DistanceUnit
import com.example.domain.ThemeMode
import com.example.domain.WeightUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.ironLogPrefs: DataStore<Preferences> by preferencesDataStore(name = "ironlog_settings")

data class AppPreferences(
    val weightUnit: WeightUnit = WeightUnit.KG,
    val distanceUnit: DistanceUnit = DistanceUnit.KM,
    val barbellWeightKg: Double = 20.0,
    val defaultRestSeconds: Int = 90,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val autoStartRestTimer: Boolean = true,
    val restTimerAlerts: Boolean = true,
    val workoutRemindersEnabled: Boolean = false,
    val reminderHour: Int = 18,
    val reminderMinute: Int = 0,
    val defaultWorkoutVisibility: String = "PUBLIC",
    val profileVisibility: String = "PUBLIC",
    val showQuickActionsOnHome: Boolean = true,
    val showCalendarOnHome: Boolean = true,
    val showStreakOnHome: Boolean = true
)

class UserPreferencesStore(private val context: Context) {
    private object Keys {
        val WEIGHT_UNIT = stringPreferencesKey("weight_unit")
        val DISTANCE_UNIT = stringPreferencesKey("distance_unit")
        val BARBELL_WEIGHT_KG = doublePreferencesKey("barbell_weight_kg")
        val DEFAULT_REST = intPreferencesKey("default_rest_seconds")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val AUTO_REST = booleanPreferencesKey("auto_rest_timer")
        val REST_ALERTS = booleanPreferencesKey("rest_timer_alerts")
        val REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MIN = intPreferencesKey("reminder_min")
        val WORKOUT_VIS = stringPreferencesKey("workout_visibility")
        val PROFILE_VIS = stringPreferencesKey("profile_visibility")
        val HOME_QUICK = booleanPreferencesKey("home_show_quick")
        val HOME_CAL = booleanPreferencesKey("home_show_cal")
        val HOME_STREAK = booleanPreferencesKey("home_show_streak")
    }

    val prefsFlow: Flow<AppPreferences> = context.ironLogPrefs.data.map { p ->
        AppPreferences(
            weightUnit = WeightUnit.fromNameSafe(p[Keys.WEIGHT_UNIT] ?: "KG"),
            distanceUnit = DistanceUnit.fromNameSafe(p[Keys.DISTANCE_UNIT] ?: "KM"),
            barbellWeightKg = p[Keys.BARBELL_WEIGHT_KG] ?: 20.0,
            defaultRestSeconds = p[Keys.DEFAULT_REST] ?: 90,
            themeMode = ThemeMode.fromNameSafe(p[Keys.THEME_MODE] ?: "DARK"),
            autoStartRestTimer = p[Keys.AUTO_REST] ?: true,
            restTimerAlerts = p[Keys.REST_ALERTS] ?: true,
            workoutRemindersEnabled = p[Keys.REMINDERS_ENABLED] ?: false,
            reminderHour = p[Keys.REMINDER_HOUR] ?: 18,
            reminderMinute = p[Keys.REMINDER_MIN] ?: 0,
            defaultWorkoutVisibility = p[Keys.WORKOUT_VIS] ?: "PUBLIC",
            profileVisibility = p[Keys.PROFILE_VIS] ?: "PUBLIC",
            showQuickActionsOnHome = p[Keys.HOME_QUICK] ?: true,
            showCalendarOnHome = p[Keys.HOME_CAL] ?: true,
            showStreakOnHome = p[Keys.HOME_STREAK] ?: true
        )
    }

    suspend fun updateWeightUnit(unit: WeightUnit) {
        context.ironLogPrefs.edit { it[Keys.WEIGHT_UNIT] = unit.name }
    }

    suspend fun updateDistanceUnit(unit: DistanceUnit) {
        context.ironLogPrefs.edit { it[Keys.DISTANCE_UNIT] = unit.name }
    }

    suspend fun updateBarbellWeight(kg: Double) {
        context.ironLogPrefs.edit { it[Keys.BARBELL_WEIGHT_KG] = kg.coerceIn(0.0, 100.0) }
    }

    suspend fun updateDefaultRest(seconds: Int) {
        context.ironLogPrefs.edit { it[Keys.DEFAULT_REST] = seconds.coerceIn(10, 600) }
    }

    suspend fun updateThemeMode(mode: ThemeMode) {
        context.ironLogPrefs.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun updateAutoStartRest(enabled: Boolean) {
        context.ironLogPrefs.edit { it[Keys.AUTO_REST] = enabled }
    }

    suspend fun updateRestAlerts(enabled: Boolean) {
        context.ironLogPrefs.edit { it[Keys.REST_ALERTS] = enabled }
    }

    suspend fun updateReminders(enabled: Boolean, hour: Int = 18, minute: Int = 0) {
        context.ironLogPrefs.edit {
            it[Keys.REMINDERS_ENABLED] = enabled
            it[Keys.REMINDER_HOUR] = hour.coerceIn(0, 23)
            it[Keys.REMINDER_MIN] = minute.coerceIn(0, 59)
        }
    }

    suspend fun updatePrivacy(profileVis: String, workoutVis: String) {
        context.ironLogPrefs.edit {
            it[Keys.PROFILE_VIS] = if (profileVis == "PRIVATE") "PRIVATE" else "PUBLIC"
            it[Keys.WORKOUT_VIS] = if (workoutVis == "PRIVATE") "PRIVATE" else "PUBLIC"
        }
    }

    suspend fun updateHomeWidgets(showQuick: Boolean, showCal: Boolean, showStreak: Boolean) {
        context.ironLogPrefs.edit {
            it[Keys.HOME_QUICK] = showQuick
            it[Keys.HOME_CAL] = showCal
            it[Keys.HOME_STREAK] = showStreak
        }
    }
}
