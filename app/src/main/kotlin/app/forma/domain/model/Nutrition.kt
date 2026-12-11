package app.forma.domain.model

enum class BiologicalSex {
    FEMALE,
    MALE,
}

/**
 * The minimum needed for a Mifflin-St Jeor estimate. Stored on device only.
 */
data class BodyStats(
    val heightCm: Int,
    val weightKg: Int,
    val age: Int,
    val sex: BiologicalSex,
) {
    companion object {
        // One source of truth for the editor and for backup validation, so a
        // restored body can always be stepped in either direction.
        val HeightCm: IntRange = 120..230
        val WeightKg: IntRange = 30..250
        val Age: IntRange = 13..100
    }
}

data class MacroTargets(
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
)
