package app.forma.domain.model

enum class Goal {
    STRENGTH,
    MOBILITY,
    FAT_LOSS,
    ENERGY,
}

enum class Experience {
    NEW,
    RETURNING,
    CONSISTENT,
    ADVANCED,
}

/** Equipment beyond a body and a floor. An empty set means bodyweight only. */
enum class Equipment {
    BANDS,
    DUMBBELLS,
    GYM,
}

/** How much noise the room around the training can take. */
enum class NoiseTolerance {
    QUIET,
    SOME,
}

data class UserProfile(
    val name: String = "",
    val goal: Goal = Goal.STRENGTH,
    val experience: Experience = Experience.NEW,
    val daysPerWeek: Int = 3,
    val minutesPerSession: Int = 25,
    val createdAtEpochDay: Long = 0L,
    val equipment: Set<Equipment> = emptySet(),
    val noise: NoiseTolerance = NoiseTolerance.SOME,
)
