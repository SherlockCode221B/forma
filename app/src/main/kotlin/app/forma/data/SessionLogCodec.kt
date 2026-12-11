package app.forma.data

import app.forma.domain.model.SessionExercise
import app.forma.domain.model.SessionLog

/**
 * Compact on-device encoding for session history. Fields are separated by
 * `|`, entries by `;`, exercise parts by `~` and exercises by `^`. Every
 * delimiter inside a value is percent-escaped, so a restored or hand-edited id
 * can never split its own row. Malformed entries are skipped rather than
 * losing the whole log.
 *
 * Layout: `id|epochDay|sets|title|name~sets~reps^...`
 * Rows written before snapshots existed have only the first three fields and
 * still decode. A literal `%` that is not a valid escape is kept as-is, which
 * keeps older ids such as `100% effort` intact.
 */
object SessionLogCodec {

    /**
     * Two years of daily sessions, so the log outlives any single training
     * block. The cap only exists to keep one preferences value from growing
     * without bound; it is not a retention policy.
     */
    const val MaxEntries: Int = 730
    const val MaxExercises: Int = 12
    const val MaxTitle: Int = 60
    const val MaxName: Int = 60
    const val MaxReps: Int = 40

    private const val ENTRY = ';'
    private const val FIELD = '|'
    private const val EXERCISE = '^'
    private const val PART = '~'
    private const val HEX = "0123456789ABCDEF"

    fun encode(sessions: List<SessionLog>): String =
        sessions.joinToString(ENTRY.toString()) { session ->
            buildString {
                append(escape(session.workoutId))
                append(FIELD)
                append(session.epochDay)
                append(FIELD)
                append(session.loggedSets)
                append(FIELD)
                append(escape(session.workoutTitle.take(MaxTitle)))
                append(FIELD)
                append(
                    session.exercises.take(MaxExercises).joinToString(EXERCISE.toString()) { exercise ->
                        "${escape(exercise.name.take(MaxName))}$PART${exercise.sets}" +
                            "$PART${escape(exercise.reps.take(MaxReps))}"
                    },
                )
            }
        }

    fun decode(raw: String?): List<SessionLog> =
        raw.orEmpty()
            .split(ENTRY)
            .mapNotNull(::decodeEntry)

    private fun decodeEntry(entry: String): SessionLog? {
        val parts = entry.split(FIELD)
        if (parts.size < 3) return null
        val workoutId = unescape(parts[0])
        val epochDay = parts[1].toLongOrNull() ?: return null
        val loggedSets = parts[2].toIntOrNull() ?: return null
        if (workoutId.isBlank() || epochDay <= 0L || loggedSets < 0) return null
        return SessionLog(
            workoutId = workoutId,
            epochDay = epochDay,
            loggedSets = loggedSets,
            workoutTitle = if (parts.size > 3) {
                unescape(parts[3]).take(MaxTitle)
            } else {
                ""
            },
            exercises = if (parts.size > 4) {
                decodeExercises(parts[4])
            } else {
                emptyList()
            },
        )
    }

    private fun decodeExercises(value: String): List<SessionExercise> {
        if (value.isBlank()) return emptyList()
        return value.split(EXERCISE)
            .mapNotNull { encoded ->
                val parts = encoded.split(PART)
                if (parts.size != 3) return@mapNotNull null
                val name = unescape(parts[0]).take(MaxName)
                val sets = parts[1].toIntOrNull() ?: return@mapNotNull null
                if (name.isBlank() || sets < 0) return@mapNotNull null
                SessionExercise(
                    name = name,
                    sets = sets,
                    reps = unescape(parts[2]).take(MaxReps),
                )
            }
            .take(MaxExercises)
    }

    private fun escape(value: String): String = buildString(value.length) {
        value.forEach { character ->
            when (character) {
                '%', FIELD, ENTRY, EXERCISE, PART -> {
                    append('%')
                    append(HEX[character.code shr 4])
                    append(HEX[character.code and 0x0F])
                }
                else -> append(character)
            }
        }
    }

    /** Lenient on purpose: an unknown escape keeps its `%` and moves on. */
    private fun unescape(value: String): String {
        val result = StringBuilder(value.length)
        var index = 0
        while (index < value.length) {
            val character = value[index++]
            if (character != '%' || index + 1 >= value.length) {
                result.append(character)
                continue
            }
            val high = hexValue(value[index])
            val low = hexValue(value[index + 1])
            if (high < 0 || low < 0) {
                result.append(character)
                continue
            }
            result.append(((high shl 4) or low).toChar())
            index += 2
        }
        return result.toString()
    }

    private fun hexValue(character: Char): Int = when (character) {
        in '0'..'9' -> character - '0'
        in 'a'..'f' -> character - 'a' + 10
        in 'A'..'F' -> character - 'A' + 10
        else -> -1
    }
}
