package com.example

import com.example.domain.FitnessCalculators
import com.example.domain.WeightUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.TimeUnit

class FitnessCalculatorsTest {

    @Test
    fun plateCalculatorExactLoad() {
        val result = FitnessCalculators.calculatePlates(
            targetWeight = 100.0,
            barbellWeight = 20.0,
            unit = WeightUnit.KG,
            availablePlates = FitnessCalculators.defaultKgPlates
        )
        assertTrue(result.isExact)
        assertEquals(100.0, result.achievedTotalWeight, 0.01)
        assertEquals(40.0, result.weightPerSide, 0.01)
        assertEquals(25.0, result.platesPerSide.first().weight, 0.01)
    }

    @Test
    fun plateCalculatorInexactFallback() {
        val result = FitnessCalculators.calculatePlates(
            targetWeight = 103.0,
            barbellWeight = 20.0,
            unit = WeightUnit.KG,
            availablePlates = listOf(20.0, 10.0, 5.0, 2.5)
        )
        assertFalse(result.isExact)
        assertTrue(result.achievedTotalWeight <= 103.0)
    }

    @Test
    fun epleyOneRepMaxCalculation() {
        val oneRm = FitnessCalculators.estimateOneRepMax(100.0, 10)
        assertEquals(133.33, oneRm, 0.1)
        assertEquals(100.0, FitnessCalculators.estimateOneRepMax(100.0, 1), 0.01)
    }

    @Test
    fun warmUpPlanScalesUpToWorkingWeight() {
        val steps = FitnessCalculators.calculateWarmupSets(
            workingWeight = 100.0,
            targetReps = 8,
            setCount = 3,
            unit = WeightUnit.KG
        )
        assertEquals(3, steps.size)
        assertTrue(steps.first().weight < steps.last().weight)
        assertTrue(steps.last().weight < 100.0)
    }

    @Test
    fun streakCountsConsecutiveTrainingDays() {
        val now = 1_700_000_000_000L
        val day = TimeUnit.DAYS.toMillis(1)
        val timestamps = listOf(now, now - day, now - 2 * day)
        assertEquals(3, FitnessCalculators.computeCurrentStreakDays(timestamps, now))
    }

    @Test
    fun weightFormattingRespectsUnit() {
        val kg = FitnessCalculators.formatWeight(100.0, WeightUnit.KG)
        val lb = FitnessCalculators.formatWeight(100.0, WeightUnit.LB)
        assertTrue(kg.contains("kg"))
        assertTrue(lb.contains("lb"))
    }
}
