package com.example

import com.example.domain.CircuitMemberRoundState
import com.example.domain.CircuitProgressCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CircuitProgressCalculatorTest {

    private fun member(
        id: String,
        sets: Int,
        completed: Int,
        name: String = id
    ) = CircuitMemberRoundState(id, name, sets, completed)

    @Test
    fun circuitRequiresAtLeastTwoMembers() {
        assertNull(CircuitProgressCalculator.calculate(listOf(member("a", 3, 0))))
    }

    @Test
    fun shortestExerciseDefinesNumberOfRounds() {
        val result = CircuitProgressCalculator.calculate(
            listOf(member("a", 4, 2), member("b", 3, 2), member("c", 5, 3))
        )!!
        assertEquals(3, result.roundsTotal)
        assertEquals(2, result.roundsCompleted)
        assertEquals(3, result.exercisesCompletedThisRound)
        assertEquals("a", result.nextExerciseId)
    }

    @Test
    fun roundDoesNotAdvanceUntilEveryMemberCompletesWorkingSet() {
        val before = listOf(member("a", 3, 1), member("b", 3, 0))
        val afterOneMember = listOf(member("a", 3, 1), member("b", 3, 0))
        val afterAllMembers = listOf(member("a", 3, 1), member("b", 3, 1))

        assertFalse(CircuitProgressCalculator.didCompleteRound(before, afterOneMember))
        assertTrue(CircuitProgressCalculator.didCompleteRound(before, afterAllMembers))
    }

    @Test
    fun nextExerciseIsFirstMemberMissingCurrentRound() {
        val result = CircuitProgressCalculator.calculate(
            listOf(
                member("a", 3, 1, "Squat"),
                member("b", 3, 2, "Row"),
                member("c", 3, 1, "Press")
            )
        )!!
        assertEquals("a", result.nextExerciseId)
        assertEquals("Squat", result.nextExerciseName)
        assertEquals(1, result.exercisesCompletedThisRound)
    }

    @Test
    fun completedRoundsAreCappedAtConfiguredRoundCount() {
        val result = CircuitProgressCalculator.calculate(
            listOf(member("a", 2, 4), member("b", 3, 3))
        )!!
        assertEquals(2, result.roundsTotal)
        assertEquals(2, result.roundsCompleted)
        assertNull(result.nextExerciseId)
        assertEquals(2, result.exercisesCompletedThisRound)
    }

    @Test
    fun incompleteWorkingSetCountsPreventPhantomRounds() {
        val result = CircuitProgressCalculator.calculate(
            listOf(member("a", 3, 2), member("b", 1, 1))
        )!!
        assertEquals(1, result.roundsTotal)
        assertEquals(1, result.roundsCompleted)
        assertNull(result.nextExerciseId)
    }
}
