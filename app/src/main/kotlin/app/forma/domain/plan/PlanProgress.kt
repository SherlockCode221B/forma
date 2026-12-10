package app.forma.domain.plan

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * The plan runs four weeks from the day the interview was finished. Unknown
 * or missing start dates count as week one.
 */
object PlanProgress {

    const val Weeks: Int = 4

    fun weekIndex(createdAtEpochDay: Long, today: LocalDate): Int {
        if (createdAtEpochDay <= 0L) return 1
        val start = LocalDate.ofEpochDay(createdAtEpochDay)
        if (today.isBefore(start)) return 1
        val days = ChronoUnit.DAYS.between(start, today)
        return ((days / 7) + 1).toInt().coerceIn(1, Weeks)
    }

    /** True once every week of the initial block has been available. */
    fun isComplete(createdAtEpochDay: Long, today: LocalDate): Boolean {
        if (createdAtEpochDay <= 0L) return false
        val start = LocalDate.ofEpochDay(createdAtEpochDay)
        if (today.isBefore(start)) return false
        return ChronoUnit.DAYS.between(start, today) >= Weeks * 7L
    }

    /**
     * Editing a finished plan starts a fresh block from today. Editing during a
     * block keeps the original start so the week does not move backwards.
     */
    fun startForEditedPlan(
        previousStart: Long,
        submittedStart: Long,
        today: LocalDate,
    ): Long = if (isComplete(previousStart, today)) today.toEpochDay() else submittedStart
}
