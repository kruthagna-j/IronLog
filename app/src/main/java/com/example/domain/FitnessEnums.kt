package com.example.domain

enum class MuscleGroup(
    val displayName: String,
    val shortName: String,
    val bodySide: BodySide,
    val parentGroup: String
) {
    // Chest
    CHEST("Chest", "Chest", BodySide.FRONT, "Chest"),
    UPPER_CHEST("Upper Chest", "Up. Chest", BodySide.FRONT, "Chest"),
    MIDDLE_CHEST("Middle Chest", "Mid. Chest", BodySide.FRONT, "Chest"),
    LOWER_CHEST("Lower Chest", "Low. Chest", BodySide.FRONT, "Chest"),

    // Back
    BACK("Back", "Back", BodySide.BACK, "Back"),
    LATS("Lats", "Lats", BodySide.BACK, "Back"),
    UPPER_BACK("Upper Back", "Up. Back", BodySide.BACK, "Back"),
    LOWER_BACK("Lower Back", "Low. Back", BodySide.BACK, "Back"),
    TRAPS("Traps", "Traps", BodySide.BOTH, "Back"),

    // Shoulders
    SHOULDERS("Shoulders", "Delts", BodySide.BOTH, "Shoulders"),
    FRONT_DELTS("Front Deltoids", "Front Delt", BodySide.FRONT, "Shoulders"),
    LATERAL_DELTS("Lateral Deltoids", "Side Delt", BodySide.BOTH, "Shoulders"),
    REAR_DELTS("Rear Deltoids", "Rear Delt", BodySide.BACK, "Shoulders"),

    // Arms
    BICEPS("Biceps", "Biceps", BodySide.FRONT, "Arms"),
    TRICEPS("Triceps", "Triceps", BodySide.BACK, "Arms"),
    FOREARMS("Forearms", "Forearms", BodySide.BOTH, "Arms"),

    // Core
    ABS("Abs", "Abs", BodySide.FRONT, "Core"),
    OBLIQUES("Obliques", "Obliques", BodySide.FRONT, "Core"),

    // Legs
    QUADRICEPS("Quadriceps", "Quads", BodySide.FRONT, "Legs"),
    HAMSTRINGS("Hamstrings", "Hams", BodySide.BACK, "Legs"),
    GLUTES("Glutes", "Glutes", BodySide.BACK, "Legs"),
    ADDUCTORS("Adductors", "Adductors", BodySide.FRONT, "Legs"),
    ABDUCTORS("Abductors", "Abductors", BodySide.BACK, "Legs"),
    CALVES("Calves", "Calves", BodySide.BOTH, "Legs"),

    // Other
    NECK("Neck", "Neck", BodySide.BOTH, "Other"),
    FULL_BODY("Full Body", "Full Body", BodySide.BOTH, "Other"),
    CARDIO("Cardio", "Cardio", BodySide.BOTH, "Other");

    companion object {
        fun fromNameSafe(name: String): MuscleGroup? =
            entries.firstOrNull { it.name.equals(name.trim(), ignoreCase = true) }
    }
}

enum class BodySide { FRONT, BACK, BOTH }

enum class Equipment(val displayName: String) {
    BARBELL("Barbell"),
    DUMBBELL("Dumbbell"),
    CABLE("Cable"),
    MACHINE("Machine"),
    SMITH_MACHINE("Smith Machine"),
    KETTLEBELL("Kettlebell"),
    RESISTANCE_BAND("Resistance Band"),
    BODYWEIGHT("Bodyweight"),
    PLATE_LOADED("Plate-Loaded"),
    SUSPENSION("Suspension"),
    OTHER("Other");

    companion object {
        fun fromNameSafe(name: String): Equipment =
            entries.firstOrNull { it.name.equals(name.trim(), ignoreCase = true) } ?: OTHER
    }
}

enum class TrackingType(val displayName: String) {
    WEIGHT_AND_REPS("Weight & Reps"),
    REPS_ONLY("Reps Only"),
    BODYWEIGHT("Bodyweight"),
    ASSISTED_BODYWEIGHT("Assisted Bodyweight"),
    DURATION("Duration"),
    DISTANCE("Distance"),
    WEIGHT_AND_DURATION("Weight & Duration"),
    CARDIO("Cardio");

    companion object {
        fun fromNameSafe(name: String): TrackingType =
            entries.firstOrNull { it.name.equals(name.trim(), ignoreCase = true) } ?: WEIGHT_AND_REPS
    }
}

enum class SetType(val code: String, val displayName: String) {
    NORMAL("N", "Normal"),
    WARMUP("W", "Warm-up"),
    FAILURE("F", "Failure"),
    DROP("D", "Drop Set"),
    BACK_OFF("B", "Back-off"),
    AMRAP("A", "AMRAP");

    companion object {
        fun fromNameSafe(name: String): SetType =
            entries.firstOrNull { it.name.equals(name.trim(), ignoreCase = true) } ?: NORMAL
    }
}

enum class Difficulty(val displayName: String) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced");

    companion object {
        fun fromNameSafe(name: String): Difficulty =
            entries.firstOrNull { it.name.equals(name.trim(), ignoreCase = true) } ?: INTERMEDIATE
    }
}

enum class MuscleFilterMode(val label: String) {
    OR("Any (OR)"),
    AND("All (AND)")
}

enum class ExerciseCategoryTab(val label: String) {
    ALL("All"),
    FAVORITES("Favorites"),
    RECENT("Recent"),
    CUSTOM("Custom"),
    POPULAR("Popular")
}

enum class WeightUnit(val label: String, val kgFactor: Double) {
    KG("kg", 1.0),
    LB("lb", 2.20462262185);

    fun fromKg(kg: Double): Double = kg * kgFactor
    fun toKg(value: Double): Double = value / kgFactor

    companion object {
        fun fromNameSafe(name: String): WeightUnit =
            entries.firstOrNull { it.name.equals(name.trim(), ignoreCase = true) } ?: KG
    }
}

enum class DistanceUnit(val label: String, val kmFactor: Double) {
    KM("km", 1.0),
    MI("mi", 0.621371);

    companion object {
        fun fromNameSafe(name: String): DistanceUnit =
            entries.firstOrNull { it.name.equals(name.trim(), ignoreCase = true) } ?: KM
    }
}

enum class ThemeMode(val label: String) {
    DARK("Dark"),
    LIGHT("Light"),
    SYSTEM("System");

    companion object {
        fun fromNameSafe(name: String): ThemeMode =
            entries.firstOrNull { it.name.equals(name.trim(), ignoreCase = true) } ?: DARK
    }
}

enum class RecordType(val label: String, val isEstimated: Boolean) {
    HEAVIEST_WEIGHT("Heaviest Weight", false),
    MAX_REPS("Max Reps", false),
    BEST_SET_VOLUME("Best Set Volume", false),
    BEST_SESSION_VOLUME("Best Session Volume", false),
    ESTIMATED_1RM("Estimated 1RM", true)
}

enum class PhotoCategory(val label: String) {
    FRONT("Front"),
    SIDE("Side"),
    BACK("Back")
}

enum class BodyMetricType(val displayName: String, val defaultUnit: String) {
    BODY_WEIGHT("Body Weight", "kg"),
    BODY_FAT("Body Fat", "%"),
    CHEST("Chest", "cm"),
    WAIST("Waist", "cm"),
    HIPS("Hips", "cm"),
    NECK("Neck", "cm"),
    LEFT_ARM("Left Arm", "cm"),
    RIGHT_ARM("Right Arm", "cm"),
    LEFT_FOREARM("Left Forearm", "cm"),
    RIGHT_FOREARM("Right Forearm", "cm"),
    LEFT_THIGH("Left Thigh", "cm"),
    RIGHT_THIGH("Right Thigh", "cm"),
    LEFT_CALF("Left Calf", "cm"),
    RIGHT_CALF("Right Calf", "cm")
}
