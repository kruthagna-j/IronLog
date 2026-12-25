package com.example.domain

import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.roundToLong

data class PlateBreakdown(
    val targetWeight: Double,
    val barbellWeight: Double,
    val unit: WeightUnit,
    val platesPerSide: List<PlateCount>,
    val weightPerSide: Double,
    val achievedTotalWeight: Double,
    val isExact: Boolean,
    val minimumAchievableWeight: Double,
    val remainingPerSide: Double
)

data class PlateCount(
    val weight: Double,
    val count: Int
)

data class WarmupSetPlan(
    val setNumber: Int,
    val percentage: Int,
    val weight: Double,
    val reps: Int,
    val label: String
)

object FitnessCalculators {

    val defaultKgPlates = listOf(25.0, 20.0, 15.0, 10.0, 5.0, 2.5, 1.25)
    val defaultLbPlates = listOf(45.0, 35.0, 25.0, 10.0, 5.0, 2.5)

    /**
     * Greedy plate loader with closest achievable weight reporting.
     */
    fun calculatePlates(
        targetWeight: Double,
        barbellWeight: Double,
        unit: WeightUnit,
        availablePlates: List<Double>,
        maxPairsPerPlate: Map<Double, Int> = emptyMap()
    ): PlateBreakdown {
        val sortedPlates = availablePlates.filter { it > 0.0 }.distinct().sortedDescending()
        val minPlate = sortedPlates.minOrNull() ?: 0.0
        val minWeight = barbellWeight

        if (targetWeight <= barbellWeight || sortedPlates.isEmpty()) {
            return PlateBreakdown(
                targetWeight = targetWeight,
                barbellWeight = barbellWeight,
                unit = unit,
                platesPerSide = emptyList(),
                weightPerSide = 0.0,
                achievedTotalWeight = barbellWeight,
                isExact = abs(targetWeight - barbellWeight) < 0.001,
                minimumAchievableWeight = minWeight,
                remainingPerSide = 0.0
            )
        }

        val targetPerSide = (targetWeight - barbellWeight) / 2.0
        var remaining = targetPerSide
        val result = mutableListOf<PlateCount>()

        for (plate in sortedPlates) {
            val maxPairs = maxPairsPerPlate[plate] ?: Int.MAX_VALUE
            var count = 0
            while (remaining + 0.0001 >= plate && count < maxPairs) {
                remaining -= plate
                count++
            }
            if (count > 0) {
                result.add(PlateCount(plate, count))
            }
        }

        val loadedPerSide = result.sumOf { it.weight * it.count }
        val achieved = barbellWeight + loadedPerSide * 2.0
        val isExact = abs(targetWeight - achieved) < 0.01

        return PlateBreakdown(
            targetWeight = targetWeight,
            barbellWeight = barbellWeight,
            unit = unit,
            platesPerSide = result,
            weightPerSide = loadedPerSide,
            achievedTotalWeight = achieved,
            isExact = isExact,
            minimumAchievableWeight = minWeight,
            remainingPerSide = remaining.coerceAtLeast(0.0)
        )
    }

    /**
     * Generates progressive warm-up sets ramping up to the working weight.
     */
    fun calculateWarmupSets(
        workingWeight: Double,
        targetReps: Int,
        setCount: Int,
        unit: WeightUnit,
        customPercentages: List<Int>? = null,
        barbellWeight: Double = if (unit == WeightUnit.KG) 20.0 else 45.0
    ): List<WarmupSetPlan> {
        if (workingWeight <= 0.0 || setCount <= 0) return emptyList()
        val roundStep = if (unit == WeightUnit.KG) 2.5 else 5.0

        val defaultScheme: List<Pair<Int, Int>> = when (setCount.coerceIn(1, 5)) {
            1 -> listOf(60 to 8)
            2 -> listOf(50 to 10, 75 to 5)
            3 -> listOf(40 to 10, 60 to 6, 80 to 3)
            4 -> listOf(40 to 10, 55 to 6, 70 to 4, 85 to 2)
            else -> listOf(35 to 12, 50 to 8, 65 to 5, 78 to 3, 90 to 1)
        }

        val scheme = if (customPercentages != null && customPercentages.isNotEmpty()) {
            customPercentages.mapIndexed { idx, pct ->
                val reps = when {
                    pct <= 50 -> 10
                    pct <= 65 -> 6
                    pct <= 80 -> 4
                    pct <= 88 -> 2
                    else -> 1
                }
                pct.coerceIn(20, 95) to reps
            }
        } else {
            defaultScheme
        }

        return scheme.mapIndexed { idx, (pct, reps) ->
            val raw = workingWeight * (pct / 100.0)
            val rounded = ((raw / roundStep).roundToInt() * roundStep)
                .coerceAtLeast(if (idx == 0 && workingWeight >= barbellWeight) barbellWeight else roundStep)
                .coerceAtMost(workingWeight)
            val label = when {
                idx == 0 && rounded <= barbellWeight -> "Empty Bar"
                pct >= 85 -> "Primer"
                else -> "Ramp"
            }
            WarmupSetPlan(
                setNumber = idx + 1,
                percentage = pct,
                weight = rounded,
                reps = reps.coerceAtMost(maxOf(reps, targetReps)),
                label = label
            )
        }
    }

    /**
     * Epley estimated 1RM formula (returns weight itself for 1 rep).
     */
    fun estimateOneRepMax(weightKg: Double, reps: Int): Double {
        if (weightKg <= 0.0 || reps <= 0) return 0.0
        if (reps == 1) return weightKg
        return weightKg * (1.0 + reps.toDouble() / 30.0)
    }

    fun formatWeight(weightKg: Double, unit: WeightUnit, includeUnit: Boolean = true): String {
        val converted = unit.fromKg(weightKg)
        val formatted = if (abs(converted - converted.roundToLong()) < 0.05) {
            converted.roundToLong().toString()
        } else {
            String.format(java.util.Locale.US, "%.1f", converted)
        }
        return if (includeUnit) "$formatted ${unit.label}" else formatted
    }

    fun formatVolume(volumeKg: Double, unit: WeightUnit): String {
        val converted = unit.fromKg(volumeKg)
        return when {
            converted >= 10000 -> String.format(java.util.Locale.US, "%.1fk %s", converted / 1000.0, unit.label)
            else -> "${converted.roundToLong()} ${unit.label}"
        }
    }

    fun formatDuration(seconds: Long): String {
        val clamped = seconds.coerceAtLeast(0L)
        val hours = clamped / 3600
        val mins = (clamped % 3600) / 60
        val secs = clamped % 60
        return if (hours > 0) {
            String.format(java.util.Locale.US, "%d:%02d:%02d", hours, mins, secs)
        } else {
            String.format(java.util.Locale.US, "%02d:%02d", mins, secs)
        }
    }

    fun formatDurationShort(seconds: Long): String {
        val mins = (seconds / 60).coerceAtLeast(0)
        val hours = mins / 60
        val remMins = mins % 60
        return when {
            hours > 0 && remMins > 0 -> "${hours}h ${remMins}m"
            hours > 0 -> "${hours}h"
            else -> "${mins}m"
        }
    }

    /**
     * Computes consecutive training-day streak (allowing today or yesterday as active anchor).
     */
    fun computeCurrentStreakDays(workoutTimestampsMs: List<Long>, nowMs: Long = System.currentTimeMillis()): Int {
        if (workoutTimestampsMs.isEmpty()) return 0
        val dayMs = 86_400_000L
        val cal = java.util.Calendar.getInstance()
        fun dayKey(ts: Long): Long {
            cal.timeInMillis = ts
            cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
            cal.set(java.util.Calendar.MINUTE, 0)
            cal.set(java.util.Calendar.SECOND, 0)
            cal.set(java.util.Calendar.MILLISECOND, 0)
            return cal.timeInMillis / dayMs
        }

        val uniqueDays = workoutTimestampsMs.map(::dayKey).toSet()
        val today = dayKey(nowMs)
        var cursor = when {
            uniqueDays.contains(today) -> today
            uniqueDays.contains(today - 1) -> today - 1
            else -> return 0
        }
        var streak = 0
        while (uniqueDays.contains(cursor)) {
            streak++
            cursor--
        }
        return streak
    }

    /**
     * Computes weekly training streak (consecutive calendar weeks with >= 1 workout).
     */
    fun computeWeeklyStreak(workoutTimestampsMs: List<Long>, nowMs: Long = System.currentTimeMillis()): Int {
        if (workoutTimestampsMs.isEmpty()) return 0
        val cal = java.util.Calendar.getInstance()
        fun weekKey(ts: Long): Int {
            cal.timeInMillis = ts
            val year = cal.get(java.util.Calendar.YEAR)
            val week = cal.get(java.util.Calendar.WEEK_OF_YEAR)
            return year * 100 + week
        }
        val weeks = workoutTimestampsMs.map(::weekKey).toSortedSet(compareByDescending { it })
        val thisWeek = weekKey(nowMs)
        cal.timeInMillis = nowMs - 7 * 86_400_000L
        val lastWeek = weekKey(cal.timeInMillis)
        if (!weeks.contains(thisWeek) && !weeks.contains(lastWeek)) return 0
        var streak = 0
        var checkMs = if (weeks.contains(thisWeek)) nowMs else nowMs - 7 * 86_400_000L
        while (weeks.contains(weekKey(checkMs))) {
            streak++
            checkMs -= 7 * 86_400_000L
        }
        return streak
    }
}
