package app.forma.domain.model

import java.time.DayOfWeek

enum class Movement {
    SQUAT,
    PUSH,
    PULL,
    HINGE,
    LUNGE,
    PLANK,
    CORE,
    MOBILITY,
    CARDIO,
}

data class Exercise(
    val id: String,
    val name: String,
    val movement: Movement,
    val sets: Int,
    val reps: String,
    val cue: String,
)

data class Workout(
    val id: String,
    val day: DayOfWeek,
    val title: String,
    val movements: List<Movement>,
    val exercises: List<Exercise>,
    val estimatedMinutes: Int,
    val warmUp: List<Exercise> = emptyList(),
)

data class TrainingPlan(
    val title: String,
    val subtitle: String,
    val weeks: Int,
    val workouts: List<Workout>,
)
