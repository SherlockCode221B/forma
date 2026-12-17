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
 * Layout: `id|epochDay|sets|title|name~sets~reps^...|durationSec`
 * Rows written before snapshots or the stopwatch existed have only the first
 * three or five fields and still decode, with a zero duration.
 * A literal `%` that is not a valid escape is kept as-is, which keeps older
 * ids such as `100% effort` intact.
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

    fun encode(sessions: List<SessionLog>): String =
        sessions.joinToString(ENTRY.toString()) { session ->
            buildString {
                append(FieldCodec.escape(session.workoutId, ENTRY, FIELD, EXERCISE, PART))
                append(FIELD)
                append(session.epochDay)
                append(FIELD)
                append(session.loggedSets)
                append(FIELD)
                append(FieldCodec.escape(session.workoutTitle.take(MaxTitle), ENTRY, FIELD, EXERCISE, PART))
                append(FIELD)
                append(
                    session.exercises.take(MaxExercises).joinToString(EXERCISE.toString()) { exercise ->
                        "${FieldCodec.escape(exercise.name.take(MaxName), ENTRY, FIELD, EXERCISE, PART)}$PART${exercise.sets}" +
                            "$PART${FieldCodec.escape(exercise.reps.take(MaxReps), ENTRY, FIELD, EXERCISE, PART)}"
                    },
                )
                append(FIELD)
                append(session.durationSec.coerceIn(0, SessionLog.MaxDurationSec))
            }
        }

    fun decode(raw: String?): List<SessionLog> =
        raw.orEmpty()
            .split(ENTRY)
            .mapNotNull(::decodeEntry)

    private fun decodeEntry(entry: String): SessionLog? {
        val parts = entry.split(FIELD)
        if (parts.size < 3) return null
        val workoutId = FieldCodec.unescape(parts[0])
        val epochDay = parts[1].toLongOrNull() ?: return null
        val loggedSets = parts[2].toIntOrNull() ?: return null
        if (workoutId.isBlank() || epochDay <= 0L || loggedSets < 0) return null
        return SessionLog(
            workoutId = workoutId,
            epochDay = epochDay,
            loggedSets = loggedSets,
            workoutTitle = if (parts.size > 3) {
                FieldCodec.unescape(parts[3]).take(MaxTitle)
            } else {
                ""
            },
            exercises = if (parts.size > 4) {
                decodeExercises(parts[4])
            } else {
                emptyList()
            },
            durationSec = if (parts.size > 5) {
                parts[5].toIntOrNull()
                    ?.takeIf { it in 0..SessionLog.MaxDurationSec } ?: 0
            } else {
                0
            },
        )
    }

    private fun decodeExercises(value: String): List<SessionExercise> {
        if (value.isBlank()) return emptyList()
        return value.split(EXERCISE)
            .mapNotNull { encoded ->
                val parts = encoded.split(PART)
                if (parts.size != 3) return@mapNotNull null
                val name = FieldCodec.unescape(parts[0]).take(MaxName)
                val sets = parts[1].toIntOrNull() ?: return@mapNotNull null
                if (name.isBlank() || sets < 0) return@mapNotNull null
                SessionExercise(
                    name = name,
                    sets = sets,
                    reps = FieldCodec.unescape(parts[2]).take(MaxReps),
                )
            }
            .take(MaxExercises)
    }
}
