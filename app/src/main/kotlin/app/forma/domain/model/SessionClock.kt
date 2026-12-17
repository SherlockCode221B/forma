package app.forma.domain.model

/**
 * Formats the live session stopwatch and turns a recorded duration into the
 * compact figures the completion screen and training log show.
 */
object SessionClock {

    fun elapsedSeconds(startedAtMs: Long, nowMs: Long): Int {
        if (startedAtMs <= 0L || nowMs <= startedAtMs) return 0
        val seconds = (nowMs - startedAtMs) / 1_000L
        return seconds.coerceIn(0L, SessionLog.MaxDurationSec.toLong()).toInt()
    }

    /** `MM:SS`, or `H:MM:SS` once a session passes an hour. */
    fun format(elapsedSec: Int): String {
        val safe = elapsedSec.coerceIn(0, SessionLog.MaxDurationSec)
        val hours = safe / 3_600
        val minutes = (safe % 3_600) / 60
        val seconds = safe % 60
        return if (hours > 0) {
            "$hours:${minutes.twoDigits()}:${seconds.twoDigits()}"
        } else {
            "${minutes.twoDigits()}:${seconds.twoDigits()}"
        }
    }

    /** Whole minutes, rounded to the nearest, for summaries and the diary. */
    fun minutes(elapsedSec: Int): Int {
        val safe = elapsedSec.coerceIn(0, SessionLog.MaxDurationSec)
        if (safe == 0) return 0
        return ((safe + 30) / 60).coerceAtLeast(1)
    }

    /** Short label for a kept session, e.g. `26 MIN` or `1H 05M`. */
    fun summary(elapsedSec: Int): String {
        if (elapsedSec <= 0) return ""
        val safe = elapsedSec.coerceIn(0, SessionLog.MaxDurationSec)
        val totalMinutes = ((safe + 30) / 60).coerceAtLeast(1)
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        return if (hours > 0) {
            "${hours}H ${minutes.toString().padStart(2, '0')}M"
        } else {
            "$totalMinutes MIN"
        }
    }

    private fun Int.twoDigits(): String = toString().padStart(2, '0')
}
