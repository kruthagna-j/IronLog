package com.example.domain

/**
 * A read-only snapshot of one exercise's working-set progress in a circuit.
 * Warm-up sets must be excluded by the caller.
 */
data class CircuitMemberRoundState(
    val exerciseId: String,
    val exerciseName: String,
    val workingSetCount: Int,
    val completedWorkingSetCount: Int
)

data class CircuitRoundState(
    val roundsCompleted: Int,
    val roundsTotal: Int,
    val exercisesCompletedThisRound: Int,
    val exerciseCount: Int,
    val nextExerciseId: String?,
    val nextExerciseName: String?
)

object CircuitProgressCalculator {
    /**
     * A round is complete only when every member has completed one working set
     * for that round. The shortest member's set count defines total rounds.
     */
    fun calculate(members: List<CircuitMemberRoundState>): CircuitRoundState? {
        if (members.size < 2) return null

        val totalRounds = members.minOf { it.workingSetCount.coerceAtLeast(0) }
        val completedRounds = members.minOf { it.completedWorkingSetCount.coerceAtLeast(0) }
            .coerceAtMost(totalRounds)

        val nextMember = if (completedRounds >= totalRounds) {
            null
        } else {
            members.firstOrNull {
                it.completedWorkingSetCount.coerceAtLeast(0) <= completedRounds
            }
        }

        return CircuitRoundState(
            roundsCompleted = completedRounds,
            roundsTotal = totalRounds,
            exercisesCompletedThisRound = if (completedRounds >= totalRounds) {
                members.size
            } else {
                members.count { it.completedWorkingSetCount > completedRounds }
            },
            exerciseCount = members.size,
            nextExerciseId = nextMember?.exerciseId,
            nextExerciseName = nextMember?.exerciseName
        )
    }

    /** True only when completing this set advances the circuit's shared round. */
    fun didCompleteRound(
        before: List<CircuitMemberRoundState>,
        after: List<CircuitMemberRoundState>
    ): Boolean {
        val beforeProgress = calculate(before) ?: return false
        val afterProgress = calculate(after) ?: return false
        return afterProgress.roundsCompleted > beforeProgress.roundsCompleted
    }
}
