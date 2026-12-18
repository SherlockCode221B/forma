package app.forma.domain.export

import app.forma.domain.model.BiologicalSex
import app.forma.domain.model.BodyStats
import app.forma.domain.model.DayLog
import app.forma.domain.model.Equipment
import app.forma.domain.model.Experience
import app.forma.domain.model.Goal
import app.forma.domain.model.MealEntry
import app.forma.domain.model.NoiseTolerance
import app.forma.domain.model.SessionExercise
import app.forma.domain.model.SessionLog
import app.forma.domain.model.UserProfile
import app.forma.domain.model.WeightEntry
import app.forma.domain.model.WeightTrend
import java.time.LocalDate

/** Everything a backup file can bring back. */
data class RestoredBackup(
    val profile: UserProfile,
    val body: BodyStats?,
    val sessions: List<SessionLog>,
    val days: List<DayLog> = emptyList(),
    val weightHistory: List<WeightEntry> = emptyList(),
)

/**
 * The day the current block began. Backups written before the start date was
 * stored have none; fall back to the oldest kept session so the plan keeps
 * moving instead of being pinned to week one. A start in the future is just as
 * unusable and takes the same fallback, and an empty log starts today.
 */
fun RestoredBackup.planStartEpochDay(today: LocalDate): Long {
    val todayEpoch = today.toEpochDay()
    val stored = profile.createdAtEpochDay
    if (stored > 0L && stored <= todayEpoch) return stored
    return sessions
        .mapNotNull { session ->
            session.epochDay.takeIf { it > 0L && it <= todayEpoch }
        }
        .minOrNull()
        ?: todayEpoch
}

/**
 * Reads the JSON that [ProfileExport] writes. A hand-rolled reader keeps the app
 * dependency-free; anything malformed or from a future format is rejected
 * rather than trusted. Sessions with bad rows are skipped so a single damaged
 * line cannot block the whole restore.
 */
object BackupImport {

    /**
     * A full log of snapshots stays well under this; the bound only rejects
     * files that could not plausibly be a Forma backup. Two years of sessions
     * with full exercise snapshots still fit comfortably.
     */
    const val MaxChars: Int = 2_500_000

    private const val AppName = "Forma"
    private const val CurrentFormat = 1
    private val PickerMinutes = setOf(15, 25, 40, 60)

    fun parse(text: String): RestoredBackup? {
        if (text.isBlank() || text.length > MaxChars) return null
        return runCatching {
            val root = JsonValue(text).read() as? Map<*, *> ?: return null
            if (root.string("app") != AppName) return null
            if (root.int("format") != CurrentFormat) return null

            val profileMap = root["profile"] as? Map<*, *> ?: return null
            val profile = profileMap.toProfile() ?: return null
            val body = (root["body"] as? Map<*, *>)?.toBody()
            val sessionValues = root["sessions"] as? List<*> ?: emptyList<Any?>()
            val sessions = sessionValues
                .mapNotNull { (it as? Map<*, *>)?.toSession() }
            val dayValues = root["days"] as? List<*> ?: emptyList<Any?>()
            val days = dayValues
                .mapNotNull { (it as? Map<*, *>)?.toDayLog() }
                .sortedByDescending { it.epochDay }
                .distinctBy { it.epochDay }
                .take(730)
            val weightValues = root["weights"] as? List<*> ?: emptyList<Any?>()
            val weights = WeightTrend.normalize(
                weightValues.mapNotNull { (it as? Map<*, *>)?.toWeightEntry() },
            )

            RestoredBackup(
                profile = profile,
                body = body,
                sessions = sessions,
                days = days,
                weightHistory = weights,
            )
        }.getOrNull()
    }

    private fun Map<*, *>.toProfile(): UserProfile? {
        val goal = string("goal")?.toEnum<Goal>() ?: return null
        val experience = string("experience")?.toEnum<Experience>() ?: return null
        // Only the values the interview can produce; anything else would show
        // a schedule the rest of the app does not actually build.
        val days = int("daysPerWeek")?.takeIf { it in 2..6 } ?: return null
        val minutes = int("minutesPerSession")?.takeIf { it in PickerMinutes } ?: return null
        return UserProfile(
            name = string("name").orEmpty().trim().take(60),
            goal = goal,
            experience = experience,
            daysPerWeek = days,
            minutesPerSession = minutes,
            createdAtEpochDay = date("startedOn")?.toEpochDay() ?: 0L,
            equipment = (this["equipment"] as? List<*>)
                .orEmpty()
                .mapNotNull { (it as? String)?.toEnum<Equipment>() }
                .toSet(),
            noise = string("noise")?.toEnum<NoiseTolerance>() ?: NoiseTolerance.SOME,
        )
    }

    private fun Map<*, *>.toBody(): BodyStats? {
        val height = int("heightCm")?.takeIf { it in BodyStats.HeightCm } ?: return null
        val weight = int("weightKg")?.takeIf { it in BodyStats.WeightKg } ?: return null
        val age = int("age")?.takeIf { it in BodyStats.Age } ?: return null
        val sex = string("sex")?.toEnum<BiologicalSex>() ?: return null
        return BodyStats(heightCm = height, weightKg = weight, age = age, sex = sex)
    }

    private fun Map<*, *>.toSession(): SessionLog? {
        val workoutId = string("workoutId")?.takeIf { it.isNotBlank() } ?: return null
        val epochDay = date("date")?.toEpochDay() ?: return null
        val sets = int("sets")?.takeIf { it in 1..99 } ?: return null
        val title = string("title")?.trim().orEmpty().take(60)
        val exercises = (this["exercises"] as? List<*>)
            .orEmpty()
            .mapNotNull { (it as? Map<*, *>)?.toSessionExercise() }
            .take(12)
        val durationSec = int("durationSec")
            ?.takeIf { it in 0..SessionLog.MaxDurationSec } ?: 0
        return SessionLog(
            workoutId = workoutId.take(80),
            epochDay = epochDay,
            loggedSets = sets,
            workoutTitle = title,
            exercises = exercises,
            durationSec = durationSec,
        )
    }

    private fun Map<*, *>.toWeightEntry(): WeightEntry? {
        val epochDay = date("date")?.toEpochDay()?.takeIf { it > 0L } ?: return null
        val weight = int("weightKg")?.takeIf { it in BodyStats.WeightKg } ?: return null
        return WeightEntry(epochDay = epochDay, weightKg = weight)
    }

    private fun Map<*, *>.toSessionExercise(): SessionExercise? {
        val name = string("name")?.trim().orEmpty().take(60).takeIf { it.isNotBlank() }
            ?: return null
        val sets = int("sets")?.takeIf { it in 1..99 } ?: return null
        val reps = string("reps").orEmpty().take(40)
        return SessionExercise(name = name, sets = sets, reps = reps)
    }

    private fun Map<*, *>.toDayLog(): DayLog? {
        val epochDay = date("date")?.toEpochDay()?.takeIf { it > 0L } ?: return null
        val water = int("waterMl")?.takeIf { it in 0..DayLog.MaxWaterMl } ?: return null
        val meals = (this["meals"] as? List<*>)
            .orEmpty()
            .mapNotNull { (it as? Map<*, *>)?.toMeal() }
            .distinctBy { it.id }
            .take(DayLog.MaxMeals)
        if (meals.isEmpty() && water == 0) return null
        return DayLog(epochDay = epochDay, meals = meals, waterMl = water)
    }

    private fun Map<*, *>.toMeal(): MealEntry? {
        val id = long("id")?.takeIf { it > 0L } ?: return null
        val name = string("name")?.trim().orEmpty()
            .take(DayLog.MaxNameLength)
            .takeIf { it.isNotBlank() } ?: return null
        val calories = int("kcal")?.takeIf { it in 0..DayLog.MaxMealCalories } ?: return null
        val protein = int("protein")?.takeIf { it in 0..DayLog.MaxMacroGrams } ?: 0
        val carbs = int("carbs")?.takeIf { it in 0..DayLog.MaxMacroGrams } ?: 0
        val fat = int("fat")?.takeIf { it in 0..DayLog.MaxMacroGrams } ?: 0
        return MealEntry(
            id = id,
            name = name,
            calories = calories,
            proteinG = protein,
            carbsG = carbs,
            fatG = fat,
        )
    }

    private fun Map<*, *>.string(key: String): String? = this[key] as? String

    private fun Map<*, *>.int(key: String): Int? {
        val value = this[key] as? Double ?: return null
        if (value % 1.0 != 0.0) return null
        if (value < Int.MIN_VALUE.toDouble() || value > Int.MAX_VALUE.toDouble()) return null
        return value.toInt()
    }

    private fun Map<*, *>.long(key: String): Long? {
        val value = this[key] as? Double ?: return null
        if (value % 1.0 != 0.0) return null
        if (value < Long.MIN_VALUE.toDouble() || value > Long.MAX_VALUE.toDouble()) return null
        return value.toLong()
    }

    private fun Map<*, *>.date(key: String): LocalDate? =
        string(key)?.let { runCatching { LocalDate.parse(it) }.getOrNull() }

    private inline fun <reified T : Enum<T>> String.toEnum(): T? =
        runCatching { enumValueOf<T>(this) }.getOrNull()
}

/**
 * A tiny JSON reader, just enough to trust a file this app wrote. Values are
 * `Map`, `List`, `String`, `Double`, `Boolean`, or `null`.
 */
private const val MaxDepth = 24

private class JsonValue(private val source: String) {

    private var index = 0

    fun read(): Any? {
        val value = readValue(0)
        skipWhitespace()
        check(index == source.length) { "Trailing characters" }
        return value
    }

    private fun readValue(depth: Int): Any? {
        skipWhitespace()
        check(index < source.length) { "Unexpected end" }
        check(depth <= MaxDepth) { "Nested too deeply" }
        return when (source[index]) {
            '{' -> readObject(depth)
            '[' -> readArray(depth)
            '"' -> readString()
            't' -> readLiteral("true", true)
            'f' -> readLiteral("false", false)
            'n' -> readLiteral("null", null)
            else -> readNumber()
        }
    }

    private fun readObject(depth: Int): Map<String, Any?> {
        expect('{')
        val result = LinkedHashMap<String, Any?>()
        skipWhitespace()
        if (peek() == '}') {
            index++
            return result
        }
        while (true) {
            skipWhitespace()
            val key = readString()
            skipWhitespace()
            expect(':')
            result[key] = readValue(depth + 1)
            skipWhitespace()
            when (peek()) {
                ',' -> index++
                '}' -> {
                    index++
                    return result
                }
                else -> error("Expected , or }")
            }
        }
    }

    private fun readArray(depth: Int): List<Any?> {
        expect('[')
        val result = mutableListOf<Any?>()
        skipWhitespace()
        if (peek() == ']') {
            index++
            return result
        }
        while (true) {
            result += readValue(depth + 1)
            skipWhitespace()
            when (peek()) {
                ',' -> index++
                ']' -> {
                    index++
                    return result
                }
                else -> error("Expected , or ]")
            }
        }
    }

    private fun readString(): String {
        expect('"')
        val builder = StringBuilder()
        while (index < source.length) {
            when (val character = source[index++]) {
                '"' -> return builder.toString()
                '\\' -> builder.append(readEscape())
                else -> builder.append(character)
            }
        }
        error("Unterminated string")
    }

    private fun readEscape(): Char {
        check(index < source.length) { "Bad escape" }
        return when (val escape = source[index++]) {
            '"', '\\', '/' -> escape
            'b' -> '\b'
            'f' -> '\u000C'
            'n' -> '\n'
            'r' -> '\r'
            't' -> '\t'
            'u' -> {
                check(index + 4 <= source.length) { "Bad unicode escape" }
                val hex = source.substring(index, index + 4)
                index += 4
                hex.toInt(16).toChar()
            }
            else -> error("Unknown escape")
        }
    }

    private fun readNumber(): Double {
        val start = index
        while (index < source.length) {
            val character = source[index]
            if (character.isDigit() || character in "-+.eE") index++ else break
        }
        return source.substring(start, index).toDouble()
    }

    private fun <T> readLiteral(literal: String, value: T): T {
        check(source.startsWith(literal, index)) { "Bad literal" }
        index += literal.length
        return value
    }

    private fun peek(): Char = if (index < source.length) source[index] else '\u0000'

    private fun expect(character: Char) {
        check(peek() == character) { "Expected $character" }
        index++
    }

    private fun skipWhitespace() {
        while (index < source.length && source[index].isWhitespace()) index++
    }
}
