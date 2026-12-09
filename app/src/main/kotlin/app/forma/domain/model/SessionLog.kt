package app.forma.domain.model

data class SessionLog(
    val workoutId: String,
    val epochDay: Long,
    val loggedSets: Int,
)
