package app.forma.domain.history

import app.forma.domain.model.SessionLog
import java.time.LocalDate

/**
 * A streak stays alive until a whole day is missed, so a session yesterday
 * still counts this morning.
 */
object StreakCalculator {

    fun current(sessions: List<SessionLog>, today: LocalDate): Int {
        val days = sessions.mapTo(HashSet()) { it.epochDay }
        if (days.isEmpty()) return 0

        val start = when {
            days.contains(today.toEpochDay()) -> today
            days.contains(today.minusDays(1).toEpochDay()) -> today.minusDays(1)
            else -> return 0
        }

        var cursor = start
        var count = 0
        while (days.contains(cursor.toEpochDay())) {
            count += 1
            cursor = cursor.minusDays(1)
        }
        return count
    }
}
