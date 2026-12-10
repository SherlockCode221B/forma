package app.forma.domain.export

import app.forma.domain.model.BiologicalSex
import app.forma.domain.model.BodyStats
import app.forma.domain.model.Experience
import app.forma.domain.model.Goal
import app.forma.domain.model.SessionLog
import app.forma.domain.model.UserProfile
import java.time.LocalDate

/** Everything a backup file can bring back. */
data class RestoredBackup(
    val profile: UserProfile,
    val body: BodyStats?,
    val sessions: List<SessionLog>,
)

/**
 * Reads the JSON that [ProfileExport] writes. A hand-rolled reader keeps the app
 * dependency-free; anything malformed, unnamed, or from a future format is
 * rejected rather than trusted.
 */
object BackupImport {

    const val MaxChars: Int = 200_000

    private const val AppName = "Forma"
    private const val CurrentFormat = 1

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

            RestoredBackup(profile = profile, body = body, sessions = sessions)
        }.getOrNull()
    }

    private fun Map<*, *>.toProfile(): UserProfile? {
        val goal = string("goal")?.toEnum<Goal>() ?: return null
        val experience = string("experience")?.toEnum<Experience>() ?: return null
        val days = int("daysPerWeek")?.takeIf { it in 1..7 } ?: return null
        val minutes = int("minutesPerSession")?.takeIf { it in 5..180 } ?: return null
        return UserProfile(
            name = string("name").orEmpty().trim().take(60),
            goal = goal,
            experience = experience,
            daysPerWeek = days,
            minutesPerSession = minutes,
            createdAtEpochDay = date("startedOn")?.toEpochDay() ?: 0L,
        )
    }

    private fun Map<*, *>.toBody(): BodyStats? {
        val height = int("heightCm")?.takeIf { it in 90..260 } ?: return null
        val weight = int("weightKg")?.takeIf { it in 25..400 } ?: return null
        val age = int("age")?.takeIf { it in 13..110 } ?: return null
        val sex = string("sex")?.toEnum<BiologicalSex>() ?: return null
        return BodyStats(heightCm = height, weightKg = weight, age = age, sex = sex)
    }

    private fun Map<*, *>.toSession(): SessionLog? {
        val workoutId = string("workoutId")?.takeIf { it.isNotBlank() } ?: return null
        val epochDay = date("date")?.toEpochDay() ?: return null
        val sets = int("sets")?.takeIf { it >= 0 } ?: return null
        return SessionLog(
            workoutId = workoutId.take(80),
            epochDay = epochDay,
            loggedSets = sets,
        )
    }

    private fun Map<*, *>.string(key: String): String? = this[key] as? String

    private fun Map<*, *>.int(key: String): Int? {
        val value = this[key] as? Double ?: return null
        if (value % 1.0 != 0.0) return null
        if (value < Int.MIN_VALUE.toDouble() || value > Int.MAX_VALUE.toDouble()) return null
        return value.toInt()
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
private class JsonValue(private val source: String) {

    private var index = 0

    fun read(): Any? {
        val value = readValue()
        skipWhitespace()
        check(index == source.length) { "Trailing characters" }
        return value
    }

    private fun readValue(): Any? {
        skipWhitespace()
        check(index < source.length) { "Unexpected end" }
        return when (source[index]) {
            '{' -> readObject()
            '[' -> readArray()
            '"' -> readString()
            't' -> readLiteral("true", true)
            'f' -> readLiteral("false", false)
            'n' -> readLiteral("null", null)
            else -> readNumber()
        }
    }

    private fun readObject(): Map<String, Any?> {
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
            result[key] = readValue()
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

    private fun readArray(): List<Any?> {
        expect('[')
        val result = mutableListOf<Any?>()
        skipWhitespace()
        if (peek() == ']') {
            index++
            return result
        }
        while (true) {
            result += readValue()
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
