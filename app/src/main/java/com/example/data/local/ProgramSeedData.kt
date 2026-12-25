package com.example.data.local

data class ProgramExerciseTemplate(
    val exerciseId: String,
    val sets: Int,
    val targetReps: String,
    val restSeconds: Int = 90,
    val supersetGroupId: String? = null
)

data class ProgramDayTemplate(
    val dayTitle: String,
    val exercises: List<ProgramExerciseTemplate>
)

data class TrainingProgramTemplate(
    val id: String,
    val name: String,
    val splitType: String,
    val difficulty: String,
    val daysPerWeek: Int,
    val description: String,
    val days: List<ProgramDayTemplate>
)

object ProgramSeedData {
    val programs: List<TrainingProgramTemplate> = listOf(
        TrainingProgramTemplate(
            id = "prog_ppl_6",
            name = "Push / Pull / Legs",
            splitType = "Hypertrophy Split",
            difficulty = "Intermediate",
            daysPerWeek = 6,
            description = "Balanced 6-day hypertrophy split hitting every muscle group twice per week with progressive overload.",
            days = listOf(
                ProgramDayTemplate("Push A (Chest Focus)", listOf(
                    ProgramExerciseTemplate("barbell_bench_press", 4, "6-8", 150),
                    ProgramExerciseTemplate("incline_dumbbell_press", 3, "8-12", 90),
                    ProgramExerciseTemplate("overhead_press", 3, "8-10", 120),
                    ProgramExerciseTemplate("lateral_raise", 4, "12-15", 60, "S1"),
                    ProgramExerciseTemplate("tricep_pushdown", 3, "12-15", 60, "S1"),
                    ProgramExerciseTemplate("cable_crossover", 3, "12-15", 60)
                )),
                ProgramDayTemplate("Pull A (Back & Biceps)", listOf(
                    ProgramExerciseTemplate("pull_up", 4, "6-10", 120),
                    ProgramExerciseTemplate("barbell_row", 4, "8-10", 120),
                    ProgramExerciseTemplate("seated_cable_row", 3, "10-12", 90),
                    ProgramExerciseTemplate("face_pull", 3, "15-20", 60),
                    ProgramExerciseTemplate("barbell_curl", 3, "8-12", 60, "S2"),
                    ProgramExerciseTemplate("hammer_curl", 3, "10-12", 60, "S2")
                )),
                ProgramDayTemplate("Legs A (Quad Focus)", listOf(
                    ProgramExerciseTemplate("barbell_squat", 4, "6-8", 180),
                    ProgramExerciseTemplate("romanian_deadlift", 3, "8-10", 120),
                    ProgramExerciseTemplate("leg_press", 3, "10-12", 120),
                    ProgramExerciseTemplate("leg_extension", 3, "12-15", 60),
                    ProgramExerciseTemplate("lying_leg_curl", 3, "12-15", 60),
                    ProgramExerciseTemplate("standing_calf_raise", 4, "12-15", 60)
                ))
            )
        ),
        TrainingProgramTemplate(
            id = "prog_ul_4",
            name = "Upper / Lower Strength",
            splitType = "4-Day Split",
            difficulty = "Intermediate",
            daysPerWeek = 4,
            description = "Classic 4-day athletic split pairing compound strength work with targeted accessory volume.",
            days = listOf(
                ProgramDayTemplate("Upper Power", listOf(
                    ProgramExerciseTemplate("barbell_bench_press", 4, "5-6", 180),
                    ProgramExerciseTemplate("barbell_row", 4, "5-6", 150),
                    ProgramExerciseTemplate("dumbbell_shoulder_press", 3, "8-10", 90),
                    ProgramExerciseTemplate("lat_pulldown", 3, "8-12", 90),
                    ProgramExerciseTemplate("ez_bar_curl", 3, "10-12", 60, "S1"),
                    ProgramExerciseTemplate("overhead_tricep_extension", 3, "10-12", 60, "S1")
                )),
                ProgramDayTemplate("Lower Power", listOf(
                    ProgramExerciseTemplate("barbell_squat", 4, "5-6", 180),
                    ProgramExerciseTemplate("conventional_deadlift", 3, "5", 180),
                    ProgramExerciseTemplate("bulgarian_split_squat", 3, "8-10", 90),
                    ProgramExerciseTemplate("seated_leg_curl", 3, "10-12", 60),
                    ProgramExerciseTemplate("hanging_leg_raise", 3, "12-15", 60)
                )),
                ProgramDayTemplate("Upper Hypertrophy", listOf(
                    ProgramExerciseTemplate("incline_dumbbell_press", 4, "8-12", 90),
                    ProgramExerciseTemplate("chest_supported_row", 4, "10-12", 90),
                    ProgramExerciseTemplate("pec_deck_fly", 3, "12-15", 60),
                    ProgramExerciseTemplate("cable_lateral_raise", 4, "12-15", 60),
                    ProgramExerciseTemplate("reverse_pec_deck", 3, "15-20", 60)
                )),
                ProgramDayTemplate("Lower Hypertrophy", listOf(
                    ProgramExerciseTemplate("hack_squat", 4, "8-12", 120),
                    ProgramExerciseTemplate("hip_thrust", 4, "8-12", 120),
                    ProgramExerciseTemplate("dumbbell_rdl", 3, "10-12", 90),
                    ProgramExerciseTemplate("hip_abduction", 3, "15-20", 60),
                    ProgramExerciseTemplate("seated_calf_raise", 4, "12-15", 60)
                ))
            )
        ),
        TrainingProgramTemplate(
            id = "prog_fb_3",
            name = "Full Body Foundation",
            splitType = "Full Body",
            difficulty = "Beginner",
            daysPerWeek = 3,
            description = "Ideal 3-day full-body foundation for building strength, movement mastery, and consistent habits.",
            days = listOf(
                ProgramDayTemplate("Full Body A", listOf(
                    ProgramExerciseTemplate("barbell_squat", 3, "8-10", 120),
                    ProgramExerciseTemplate("dumbbell_bench_press", 3, "8-12", 90),
                    ProgramExerciseTemplate("dumbbell_row", 3, "10-12", 90),
                    ProgramExerciseTemplate("lateral_raise", 3, "12-15", 60),
                    ProgramExerciseTemplate("plank", 3, "45s", 60)
                )),
                ProgramDayTemplate("Full Body B", listOf(
                    ProgramExerciseTemplate("romanian_deadlift", 3, "8-10", 120),
                    ProgramExerciseTemplate("overhead_press", 3, "8-10", 120),
                    ProgramExerciseTemplate("lat_pulldown", 3, "10-12", 90),
                    ProgramExerciseTemplate("dumbbell_lunge", 3, "10-12", 90),
                    ProgramExerciseTemplate("cable_crunch", 3, "12-15", 60)
                )),
                ProgramDayTemplate("Full Body C", listOf(
                    ProgramExerciseTemplate("leg_press", 3, "10-12", 120),
                    ProgramExerciseTemplate("incline_dumbbell_press", 3, "10-12", 90),
                    ProgramExerciseTemplate("seated_cable_row", 3, "10-12", 90),
                    ProgramExerciseTemplate("dumbbell_curl", 2, "12-15", 60, "S1"),
                    ProgramExerciseTemplate("tricep_pushdown", 2, "12-15", 60, "S1")
                ))
            )
        ),
        TrainingProgramTemplate(
            id = "prog_db_home",
            name = "Dumbbell & Core Express",
            splitType = "Minimal Equipment",
            difficulty = "Beginner",
            daysPerWeek = 3,
            description = "Fast, effective 35-minute sessions requiring only dumbbells and a bench or floor space.",
            days = listOf(
                ProgramDayTemplate("DB Upper Body", listOf(
                    ProgramExerciseTemplate("dumbbell_bench_press", 3, "10-12", 75),
                    ProgramExerciseTemplate("dumbbell_row", 3, "10-12", 75),
                    ProgramExerciseTemplate("arnold_press", 3, "10-12", 75),
                    ProgramExerciseTemplate("hammer_curl", 3, "12-15", 60),
                    ProgramExerciseTemplate("dumbbell_overhead_ext", 3, "12-15", 60)
                )),
                ProgramDayTemplate("DB Lower & Core", listOf(
                    ProgramExerciseTemplate("goblet_squat", 4, "12-15", 75),
                    ProgramExerciseTemplate("dumbbell_rdl", 3, "10-12", 75),
                    ProgramExerciseTemplate("bulgarian_split_squat", 3, "10-12", 75),
                    ProgramExerciseTemplate("russian_twist", 3, "16-20", 45),
                    ProgramExerciseTemplate("side_plank", 3, "30s", 45)
                ))
            )
        )
    )
}
