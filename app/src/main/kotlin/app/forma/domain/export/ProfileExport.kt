package app.forma.domain.export

import app.forma.domain.model.BodyStats
import app.forma.domain.model.DayLog
import app.forma.domain.model.SessionLog
import app.forma.domain.model.UserProfile
import app.forma.domain.model.WeightEntry
import app.forma.domain.model.WeightTrend
import java.time.LocalDate

/**
 * A readable, portable copy of everything Forma stores. The app writes it
 * through the system document picker, so no storage permission and no network
 * are involved.
 */
object ProfileExport {

    const val Format: Int = 1

    fun encode(
        profile: UserProfile,
        body: BodyStats?,
        sessions: List<SessionLog>,
        today: LocalDate = LocalDate.now(),
        days: List<DayLog> = emptyList(),
        weights: List<WeightEntry> = emptyList(),
    ): String {
        val ordered = sessions.sortedByDescending { it.epochDay }
        val orderedDays = days
            .filter { it.meals.isNotEmpty() || it.waterMl > 0 }
            .sortedByDescending { it.epochDay }
        val orderedWeights = WeightTrend.normalize(weights)
        return buildString {
            append("{\n")
            append("  \"app\": \"Forma\",\n")
            append("  \"format\": $Format,\n")
            append("  \"exportedOn\": \"$today\",\n")
            append("  \"profile\": {\n")
            append("    \"name\": ${quote(profile.name)},\n")
            append("    \"goal\": ${quote(profile.goal.name)},\n")
            append("    \"experience\": ${quote(profile.experience.name)},\n")
            append("    \"daysPerWeek\": ${profile.daysPerWeek},\n")
            append("    \"minutesPerSession\": ${profile.minutesPerSession},\n")
            append("    \"equipment\": ")
            append(profile.equipment.joinToString(prefix = "[", postfix = "]") { quote(it.name) })
            append(",\n")
            append("    \"noise\": ${quote(profile.noise.name)}")
            if (profile.createdAtEpochDay > 0L) {
                val started = LocalDate.ofEpochDay(profile.createdAtEpochDay)
                append(",\n    \"startedOn\": \"$started\"")
            }
            append("\n  },\n")
            append("  \"body\": ")
            if (body == null) {
                append("null")
            } else {
                append("{\n")
                append("    \"heightCm\": ${body.heightCm},\n")
                append("    \"weightKg\": ${body.weightKg},\n")
                append("    \"age\": ${body.age},\n")
                append("    \"sex\": ${quote(body.sex.name)}\n")
                append("  }")
            }
            append(",\n")
            append("  \"weights\": ")
            if (orderedWeights.isEmpty()) {
                append("[]")
            } else {
                append("[\n")
                orderedWeights.forEachIndexed { index, entry ->
                    val date = LocalDate.ofEpochDay(entry.epochDay)
                    append("    {\"date\": \"$date\", \"weightKg\": ${entry.weightKg}}")
                    if (index != orderedWeights.lastIndex) append(',')
                    append('\n')
                }
                append("  ]")
            }
            append(",\n")
            append("  \"days\": ")
            if (orderedDays.isEmpty()) {
                append("[]")
            } else {
                append("[\n")
                orderedDays.forEachIndexed { index, day ->
                    val date = LocalDate.ofEpochDay(day.epochDay)
                    append("    {\"date\": \"$date\", \"waterMl\": ${day.waterMl}, \"meals\": [")
                    day.meals.forEachIndexed { mealIndex, meal ->
                        append("{\"id\": ${meal.id}, ")
                        append("\"name\": ${quote(meal.name)}, ")
                        append("\"kcal\": ${meal.calories}, ")
                        append("\"protein\": ${meal.proteinG}, ")
                        append("\"carbs\": ${meal.carbsG}, ")
                        append("\"fat\": ${meal.fatG}}")
                        if (mealIndex != day.meals.lastIndex) append(", ")
                    }
                    append("]}")
                    if (index != orderedDays.lastIndex) append(',')
                    append('\n')
                }
                append("  ]")
            }
            append(",\n")
            append("  \"sessions\": ")
            if (ordered.isEmpty()) {
                append("[]")
            } else {
                append("[\n")
                ordered.forEachIndexed { index, session ->
                    val date = LocalDate.ofEpochDay(session.epochDay)
                    append("    {\"date\": \"$date\", ")
                    append("\"workoutId\": ${quote(session.workoutId)}, ")
                    append("\"sets\": ${session.loggedSets}")
                    if (session.durationSec > 0) {
                        append(", \"durationSec\": ${session.durationSec.coerceIn(1, SessionLog.MaxDurationSec)}")
                    }
                    if (session.workoutTitle.isNotBlank()) {
                        append(", \"title\": ${quote(session.workoutTitle)}")
                    }
                    if (session.exercises.isNotEmpty()) {
                        append(", \"exercises\": [")
                        session.exercises.forEachIndexed { exerciseIndex, exercise ->
                            append("{\"name\": ${quote(exercise.name)}, ")
                            append("\"sets\": ${exercise.sets}, ")
                            append("\"reps\": ${quote(exercise.reps)}}")
                            if (exerciseIndex != session.exercises.lastIndex) append(", ")
                        }
                        append("]")
                    }
                    append("}")
                    if (index != ordered.lastIndex) append(',')
                    append('\n')
                }
                append("  ]")
            }
            append("\n}\n")
        }
    }

    private fun quote(value: String): String = buildString {
        append('"')
        value.forEach { character ->
            when (character) {
                '"' -> append("\\\"")
                '\\' -> append("\\\\")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> if (character.code < 0x20) {
                    append("\\u")
                    append(character.code.toString(16).padStart(4, '0'))
                } else {
                    append(character)
                }
            }
        }
        append('"')
    }
}
