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
)

data class MacroTargets(
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
)
