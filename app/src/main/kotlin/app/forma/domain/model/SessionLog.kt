package app.forma.domain.model

/**
 * One finished session. The title and exercise list are copied in when the
 * session is logged, so the diary still tells the truth after the plan rolls
 * into a new week or the profile is edited.
 */
data class SessionLog(
    val workoutId: String,
    val epochDay: Long,
    val loggedSets: Int,
    val workoutTitle: String = "",
    val exercises: List<SessionExercise> = emptyList(),
)

data class SessionExercise(
    val name: String,
    val sets: Int,
    val reps: String,
)

/** The part of a workout worth keeping after it is done. */
fun Workout.snapshotExercises(): List<SessionExercise> = exercises.map { exercise ->
    SessionExercise(
        name = exercise.name,
        sets = exercise.sets,
        reps = exercise.reps,
    )
}
