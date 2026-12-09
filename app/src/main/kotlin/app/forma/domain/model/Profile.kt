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

data class UserProfile(
    val name: String = "",
    val goal: Goal = Goal.STRENGTH,
    val experience: Experience = Experience.NEW,
    val daysPerWeek: Int = 3,
    val minutesPerSession: Int = 25,
    val createdAtEpochDay: Long = 0L,
)
