package app.forma.data

import app.forma.domain.model.SessionLog

/**
 * Compact on-device encoding for session history: `workoutId|epochDay|sets`,
 * entries separated by semicolons. Malformed entries are skipped rather than
 * losing the whole log.
 */
object SessionLogCodec {

    const val MaxEntries: Int = 60

    private const val ENTRY = ';'
    private const val FIELD = '|'

    fun encode(sessions: List<SessionLog>): String =
        sessions.joinToString(ENTRY.toString()) { session ->
            "${session.workoutId}$FIELD${session.epochDay}$FIELD${session.loggedSets}"
        }

    fun decode(raw: String?): List<SessionLog> =
        raw.orEmpty()
            .split(ENTRY)
            .mapNotNull { entry ->
                val parts = entry.split(FIELD)
                if (parts.size != 3) return@mapNotNull null
                val epochDay = parts[1].toLongOrNull() ?: return@mapNotNull null
                val loggedSets = parts[2].toIntOrNull() ?: return@mapNotNull null
                if (parts[0].isBlank() || epochDay <= 0L || loggedSets < 0) return@mapNotNull null
                SessionLog(
                    workoutId = parts[0],
                    epochDay = epochDay,
                    loggedSets = loggedSets,
                )
            }
}
